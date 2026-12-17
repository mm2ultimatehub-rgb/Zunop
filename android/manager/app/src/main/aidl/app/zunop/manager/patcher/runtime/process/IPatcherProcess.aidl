// IPatcherProcess.aidl
package app.zunop.manager.patcher.runtime.process;

import app.zunop.manager.patcher.runtime.process.Parameters;
import app.zunop.manager.patcher.runtime.process.IPatcherEvents;

interface IPatcherProcess {
    // Makes the patcher process exit with code 0
    oneway void exit();
    // Starts patching.
    oneway void start(in Parameters parameters, IPatcherEvents events);
}