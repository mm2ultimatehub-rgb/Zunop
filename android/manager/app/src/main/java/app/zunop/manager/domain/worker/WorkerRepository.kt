package app.zunop.manager.domain.worker

import android.app.Application
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class WorkerRepository(app: Application) {
    val workManager = WorkManager.getInstance(app)

    /**
     * The standard WorkManager communication APIs use [androidx.work.Data], which has too many limitations.
     * We can get around those limits by passing inputs using global variables instead.
     */
    // WorkManager starts workers on a background executor while requests can be
    // enqueued from the UI thread. Use an atomic remove so concurrent access is safe
    // and a worker input can only be claimed once.
    data class PendingInput(val uniqueWorkName: String, val value: Any)

    val workerInputs = ConcurrentHashMap<UUID, PendingInput>()

    @Suppress("UNCHECKED_CAST")
    fun <A : Any, W : Worker<A>> claimInput(worker: W): A {
        val data = workerInputs.remove(worker.id)?.value
            ?: throw IllegalStateException("Worker was not launched via WorkerRepository")

        return data as A
    }

    inline fun <reified W : Worker<A>, A : Any> launchExpedited(name: String, input: A): UUID {
        val request =
            OneTimeWorkRequest.Builder(W::class.java) // create Worker
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .build()
        workerInputs[request.id] = PendingInput(name, input)
        try {
            workManager.enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)
        } catch (error: Exception) {
            // Do not retain an argument payload when WorkManager rejects enqueueing.
            workerInputs.remove(request.id)
            throw error
        }

        // REPLACE cancels the previous request with this unique name. Remove any
        // arguments that its Worker never claimed, without touching other work names.
        workerInputs.forEach { (id, pending) ->
            if (id != request.id && pending.uniqueWorkName == name) {
                workerInputs.remove(id, pending)
            }
        }
        return request.id
    }
}