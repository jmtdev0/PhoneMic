package app.phonemic

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities

/** The network the PC is on. */
object LocalNetwork {
    /**
     * The Wi-Fi (or Ethernet) network even when Android prefers another one, for example mobile data or a VPN.
     * Falls back to the active network; null when there is none.
     */
    @Suppress("DEPRECATION") // allNetworks is the only way to ask for this without keeping a callback registered
    fun current(context: Context): Network? {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        return manager.allNetworks.firstOrNull { network ->
            val capabilities = manager.getNetworkCapabilities(network) ?: return@firstOrNull false
            !capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) && (
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                )
        } ?: manager.activeNetwork
    }
}
