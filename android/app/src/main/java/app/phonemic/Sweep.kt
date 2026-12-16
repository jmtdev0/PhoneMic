package app.phonemic

import java.util.concurrent.Callable
import java.util.concurrent.ExecutorCompletionService
import java.util.concurrent.Executors

/** Probes many addresses in parallel; no Android classes so it can be unit tested. */
object Sweep {
    /**
     * Runs [probe] over every candidate, once per entry of [timeoutsMs], and returns the first hit or null.
     *
     * The first contact with a sleeping device, or through a Wi-Fi repeater, can take most of a second. Later passes
     * wait longer, and the earlier ones have usually woken up the path to the device by then.
     */
    fun firstMatch(
        candidates: List<String>,
        timeoutsMs: List<Int>,
        threads: Int,
        cancelled: () -> Boolean,
        probe: (ip: String, timeoutMs: Int) -> Boolean,
    ): String? {
        val pool = Executors.newFixedThreadPool(threads)
        try {
            for (timeout in timeoutsMs) {
                val completion = ExecutorCompletionService<String?>(pool)
                candidates.forEach { ip -> completion.submit(Callable { if (probe(ip, timeout)) ip else null }) }
                repeat(candidates.size) {
                    if (cancelled()) return null
                    completion.take().get()?.let { return it }
                }
            }
            return null
        } finally {
            pool.shutdownNow()
        }
    }
}
