package app.zunop.manager.domain.worker

import android.app.Application
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.WorkInfo
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executor
import java.util.concurrent.ForkJoinPool

class WorkerRepository(app: Application) {
    val workManager = WorkManager.getInstance(app)

    /**
     * The standard WorkManager communication APIs use [androidx.work.Data], which has too many limitations.
     * We can get around those limits by passing inputs using global variables instead.
     */
    // WorkManager starts workers on a background executor while requests can be
    // enqueued from the UI thread. Use an atomic remove so concurrent access is safe
    // and a worker input can only be claimed once.
    val workerInputs = ConcurrentHashMap<UUID, Any>()

    @Suppress("UNCHECKED_CAST")
    fun <A : Any, W : Worker<A>> claimInput(worker: W): A {
        val data = workerInputs.remove(worker.id)
            ?: throw IllegalStateException("Worker was not launched via WorkerRepository")

        return data as A
    }

    inline fun <reified W : Worker<A>, A : Any> launchExpedited(name: String, input: A): UUID {
        val request =
            OneTimeWorkRequest.Builder(W::class.java) // create Worker
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .build()
        workerInputs[request.id] = input
        val operation = try {
            workManager.enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)
        } catch (error: Exception) {
            workerInputs.remove(request.id)
            throw error
        }

        // REPLACE can cancel a previous request before its Worker claims the in-memory
        // arguments. Prune inputs for completed/cancelled work after WorkManager commits
        // the new request, and discard this entry if enqueueing itself fails.
        operation.result.addListener({
            // Do the follow-up WorkManager query off its own task executor to avoid
            // blocking the executor that is completing the enqueue operation.
            ForkJoinPool.commonPool().execute {
                try {
                    operation.result.get()
                    workManager.getWorkInfosForUniqueWork(name).get()
                        .filter { info ->
                            info.state == WorkInfo.State.CANCELLED ||
                                info.state == WorkInfo.State.FAILED ||
                                info.state == WorkInfo.State.SUCCEEDED
                        }
                        .forEach { info -> workerInputs.remove(info.id) }
                } catch (error: Exception) {
                    workerInputs.remove(request.id)
                }
            }
        }, Executor { command -> command.run() })

        return request.id
    }
}