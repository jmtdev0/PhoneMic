package app.phonemic

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import java.net.Inet4Address
import java.net.InetSocketAddress
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * Finds the PC again after its IP address changed.
 *
 * It tries the other addresses of the Wi-Fi network and keeps the one whose TLS handshake proves it owns the pinned
 * key. A plain sweep needs no multicast (often dropped by routers) and nothing extra on the PC's firewall.
 */
object Discovery {
    /** A quick pass, then a patient one for slow first contacts. */
    private val CONNECT_TIMEOUTS_MS = listOf(1000, 2500)
    private const val HANDSHAKE_TIMEOUT_MS = 3000
    private const val THREADS = 64

    /** "ip:port" of the PC, or null. Tries [lastHost] first. Blocking; call from a background thread. */
    fun find(context: Context, lastHost: String, port: Int, pinHex: String, cancelled: () -> Boolean): String? {
        val network = LocalNetwork.current(context) ?: return null
        val manager = context.getSystemService(ConnectivityManager::class.java)
        val properties = manager.getLinkProperties(network) ?: return null
        val own = properties.linkAddresses.firstOrNull { it.address is Inet4Address } ?: return null
        val candidates = Subnet.startingWith(
            lastHost.substringBeforeLast(':'),
            Subnet.candidates((own.address as Inet4Address).address, own.prefixLength),
        )
        val factory = PinnedTls.sslContext(SpkiPinTrustManager(pinHex)).socketFactory
        return Sweep.firstMatch(candidates, CONNECT_TIMEOUTS_MS, THREADS, cancelled) { ip, timeout ->
            probe(network, ip, port, timeout, factory)
        }?.let { "$it:$port" }
    }

    private fun probe(network: Network, ip: String, port: Int, timeoutMs: Int, factory: SSLSocketFactory): Boolean = try {
        network.socketFactory.createSocket().use { plain ->
            plain.connect(InetSocketAddress(ip, port), timeoutMs)
            plain.soTimeout = HANDSHAKE_TIMEOUT_MS
            (factory.createSocket(plain, ip, port, false) as SSLSocket).use { it.startHandshake() }
        }
        true
    } catch (_: Exception) {
        false
    }
}
