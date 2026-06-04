package com.example.cypherlink.network

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AndroidNetworkDiscovery(context: Context) : NetworkDiscovery {

    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private val _discoveredServices = MutableStateFlow<List<DiscoveredService>>(emptyList())
    override val discoveredServices: StateFlow<List<DiscoveredService>> = _discoveredServices.asStateFlow()

    private val serviceType = "_cypherlink._tcp" // Removed trailing dot for better compatibility
    private var registrationListener: NsdManager.RegistrationListener? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null

    override fun startDiscovery() {
        stopDiscovery()
        _discoveredServices.update { emptyList() }
        
        discoveryListener = object : NsdManager.DiscoveryListener {
            override fun onStartDiscoveryFailed(serviceType: String?, errorCode: Int) {
                Napier.e("Discovery: Start failed with code $errorCode")
                nsdManager.stopServiceDiscovery(this)
            }

            override fun onStopDiscoveryFailed(serviceType: String?, errorCode: Int) {
                nsdManager.stopServiceDiscovery(this)
            }

            override fun onDiscoveryStarted(serviceType: String?) {
                Napier.d("Discovery: Started successfully for $serviceType")
            }

            override fun onDiscoveryStopped(serviceType: String?) {
                Napier.d("Discovery: Stopped")
            }

            override fun onServiceFound(serviceInfo: NsdServiceInfo?) {
                Napier.d("Discovery: Found service ${serviceInfo?.serviceName} Type: ${serviceInfo?.serviceType}")
                // Using .contains to be safe across different Android versions which might append dots
                if (serviceInfo?.serviceType?.contains("cypherlink") == true) {
                    nsdManager.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                        override fun onResolveFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {
                            Napier.e("Discovery: Resolve failed for ${serviceInfo?.serviceName} (Code: $errorCode)")
                        }

                        override fun onServiceResolved(resolvedInfo: NsdServiceInfo?) {
                            resolvedInfo?.let { info ->
                                val service = DiscoveredService(
                                    name = info.serviceName,
                                    host = info.host?.hostAddress ?: "",
                                    port = info.port
                                )
                                Napier.d("Discovery: Resolved ${service.name} at ${service.host}")
                                _discoveredServices.update { (it + service).distinctBy { s -> s.host + s.port } }
                            }
                        }
                    })
                }
            }

            override fun onServiceLost(serviceInfo: NsdServiceInfo?) {
                serviceInfo?.let { info ->
                    Napier.w("Discovery: Lost service ${info.serviceName}")
                    _discoveredServices.update { services ->
                        services.filterNot { it.name == info.serviceName }
                    }
                }
            }
        }
        nsdManager.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, discoveryListener)
    }

    override fun stopDiscovery() {
        discoveryListener?.let {
            try {
                nsdManager.stopServiceDiscovery(it)
            } catch (e: Exception) {
                Napier.e("Discovery: Error stopping", e)
            }
            discoveryListener = null
        }
    }

    override fun registerService(name: String, port: Int) {
        unregisterService()
        val serviceInfo = NsdServiceInfo().apply {
            serviceName = name
            serviceType = this@AndroidNetworkDiscovery.serviceType
            setPort(port)
        }

        registrationListener = object : NsdManager.RegistrationListener {
            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {
                Napier.e("Discovery: Registration failed for $name (Code: $errorCode)")
            }
            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {}
            override fun onServiceRegistered(serviceInfo: NsdServiceInfo?) {
                Napier.d("Discovery: Service $name registered successfully")
            }
            override fun onServiceUnregistered(serviceInfo: NsdServiceInfo?) {
                Napier.d("Discovery: Service unregistered")
            }
        }

        nsdManager.registerService(serviceInfo, NsdManager.PROTOCOL_DNS_SD, registrationListener)
    }

    override fun unregisterService() {
        registrationListener?.let {
            try {
                nsdManager.unregisterService(it)
            } catch (e: Exception) {
                Napier.e("Discovery: Error unregistering", e)
            }
            registrationListener = null
        }
    }
}
