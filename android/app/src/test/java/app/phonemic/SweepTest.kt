package app.phonemic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.ConcurrentLinkedQueue

class SweepTest {
    private val hosts = (1..253).map { "10.73.41.$it" }

    @Test
    fun aPcThatAnswersSlowlyIsFoundByTheLongerPass() {
        val found = Sweep.firstMatch(hosts, listOf(1000, 2500), 16, { false }) { ip, timeout ->
            ip == "10.73.41.120" && timeout >= 2000
        }
        assertEquals("10.73.41.120", found)
    }

    @Test
    fun theLongerPassIsSkippedWhenTheQuickOneFindsThePc() {
        val timeouts = ConcurrentLinkedQueue<Int>()
        val found = Sweep.firstMatch(hosts, listOf(1000, 2500), 16, { false }) { ip, timeout ->
            timeouts += timeout
            ip == "10.73.41.120"
        }
        assertEquals("10.73.41.120", found)
        assertTrue(timeouts.all { it == 1000 })
    }

    @Test
    fun everyAddressIsTriedInEveryPassBeforeGivingUp() {
        val tried = ConcurrentLinkedQueue<Pair<String, Int>>()
        assertNull(Sweep.firstMatch(hosts, listOf(1000, 2500), 16, { false }) { ip, timeout ->
            tried += ip to timeout
            false
        })
        assertEquals(hosts.size * 2, tried.toSet().size)
    }

    @Test
    fun itStopsWhenCancelled() {
        assertNull(Sweep.firstMatch(hosts, listOf(1000), 4, { true }) { _, _ -> true })
    }
}
