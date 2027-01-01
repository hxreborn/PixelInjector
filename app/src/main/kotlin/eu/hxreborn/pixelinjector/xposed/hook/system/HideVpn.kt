package eu.hxreborn.pixelinjector.xposed.hook.system

import android.net.NetworkCapabilities
import android.net.TransportInfo
import android.os.Build
import eu.hxreborn.pixelinjector.Target
import eu.hxreborn.pixelinjector.prefs.Prefs
import eu.hxreborn.pixelinjector.util.detail
import eu.hxreborn.pixelinjector.util.member
import eu.hxreborn.pixelinjector.util.orNullIfMissing
import eu.hxreborn.pixelinjector.util.reason
import eu.hxreborn.pixelinjector.util.requiredMethod
import eu.hxreborn.pixelinjector.util.resolving
import eu.hxreborn.pixelinjector.util.signature
import eu.hxreborn.pixelinjector.xposed.Logger
import eu.hxreborn.pixelinjector.xposed.Switch
import eu.hxreborn.pixelinjector.xposed.Tweak
import eu.hxreborn.pixelinjector.xposed.Value
import eu.hxreborn.pixelinjector.xposed.module
import io.github.libxposed.api.XposedModule
import java.lang.reflect.Method
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

private const val TWEAK = "HideVpn"
private const val CONNECTIVITY_SERVICE_CLASS =
    "android.net.connectivity.com.android.server.ConnectivityService"
private const val SYSTEM_SERVICE_MANAGER = "com.android.server.SystemServiceManager"
private const val SERVICE_MANAGER = "android.os.ServiceManager"
private const val CONNECTIVITY_BINDER = "connectivity"
private const val SANITIZER_METHOD = "createWithSensitiveInfoSanitizedIfNecessaryWhenParceled"
private const val CALLING_PACKAGE_ARG = 4

private val switch = Switch(Prefs.HIDE_VPN)
private val selectedApps = Value(Prefs.HIDE_VPN_APPS) { HashSet(it) }
private val sanitizerHooked = AtomicBoolean(false)
private val loggedPackages = ConcurrentHashMap.newKeySet<String>()

internal val hideVpn =
    Tweak(
        key = TWEAK,
        targets = setOf(Target.SYSTEM),
        prefs = listOf(switch, selectedApps),
        install = XposedModule::installHideVpn,
    )

private class SanitizerBindings(
    val sanitize: Method,
    val removeTransportType: Method,
    val addCapability: Method,
    val setTransportInfo: Method,
) {
    val all get() = listOf(sanitize, removeTransportType, addCapability, setTransportInfo)

    companion object {
        fun resolve(connectivity: ClassLoader): SanitizerBindings {
            val capabilities = NetworkCapabilities::class.java
            val int = Int::class.javaPrimitiveType
            return SanitizerBindings(
                sanitize =
                    connectivity.loadClass(CONNECTIVITY_SERVICE_CLASS).requiredMethod(
                        SANITIZER_METHOD,
                        capabilities,
                        Boolean::class.javaPrimitiveType,
                        int,
                        int,
                        String::class.java,
                        String::class.java,
                    ),
                removeTransportType = capabilities.requiredMethod("removeTransportType", int),
                addCapability = capabilities.requiredMethod("addCapability", int),
                setTransportInfo =
                    capabilities.requiredMethod(
                        "setTransportInfo",
                        TransportInfo::class.java,
                    ),
            )
        }
    }
}

private fun runningConnectivityLoader(): ClassLoader? =
    resolving {
        Class
            .forName(SERVICE_MANAGER)
            .getMethod("checkService", String::class.java)
            .invoke(null, CONNECTIVITY_BINDER)
            ?.javaClass
            ?.classLoader
    }.getOrNull()

private fun hasConnectivityService(loader: ClassLoader): Boolean =
    orNullIfMissing { loader.loadClass(CONNECTIVITY_SERVICE_CLASS) } != null

private fun copyWithoutVpn(
    bindings: SanitizerBindings,
    capabilities: NetworkCapabilities,
): NetworkCapabilities {
    val copy = NetworkCapabilities(capabilities)
    bindings.removeTransportType.invoke(copy, NetworkCapabilities.TRANSPORT_VPN)
    bindings.addCapability.invoke(copy, NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
    bindings.setTransportInfo.invoke(copy, null)
    return copy
}

private fun XposedModule.hookSanitizer(
    connectivity: ClassLoader,
    origin: String,
): Boolean {
    if (!sanitizerHooked.compareAndSet(false, true)) return true
    val bindings =
        resolving { SanitizerBindings.resolve(connectivity) }.getOrElse {
            sanitizerHooked.set(false)
            Logger.error(
                "target not found tweak=$TWEAK member=${it.member()} build=${Build.ID} reason=${it.reason()}",
            )
            return false
        }
    Logger.info(
        "resolved tweak=$TWEAK origin=$origin members=${bindings.all.joinToString(
            ",",
        ) { it.signature() }}",
    )
    hook(bindings.sanitize).intercept { chain ->
        val result = chain.proceed()
        if (!switch.enabled) return@intercept result
        val capabilities = result as? NetworkCapabilities ?: return@intercept result
        val caller = chain.getArg(CALLING_PACKAGE_ARG) as? String
        if (caller == null || caller !in selectedApps.value ||
            !capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        ) {
            return@intercept result
        }
        val withoutVpn =
            resolving { copyWithoutVpn(bindings, capabilities) }.getOrElse {
                Logger.error("hide failed tweak=$TWEAK pkg=$caller reason=${it.detail()}", it)
                return@intercept result
            }
        if (loggedPackages.add(caller)) Logger.info("vpn hidden tweak=$TWEAK pkg=$caller")
        withoutVpn
    }
    return true
}

private fun XposedModule.installHideVpn(cl: ClassLoader): Boolean {
    runningConnectivityLoader()?.let { return hookSanitizer(it, "running") }
    val loadClassFromLoader =
        resolving {
            cl
                .loadClass(
                    SYSTEM_SERVICE_MANAGER,
                ).requiredMethod("loadClassFromLoader", String::class.java, ClassLoader::class.java)
        }.getOrElse {
            Logger.error(
                "target not found tweak=$TWEAK member=${it.member()} build=${Build.ID} reason=${it.reason()}",
            )
            return false
        }
    Logger.info("resolved tweak=$TWEAK origin=deferred members=${loadClassFromLoader.signature()}")
    hook(loadClassFromLoader).intercept { chain ->
        val result = chain.proceed()
        val loader = chain.getArg(1) as? ClassLoader
        if (!sanitizerHooked.get() && loader != null && hasConnectivityService(loader) &&
            !hookSanitizer(loader, "deferred")
        ) {
            module.recordDeferredInstallFailure(
                TWEAK,
                "target not found tweak=$TWEAK member=$SANITIZER_METHOD build=${Build.ID}",
            )
        }
        result
    }
    return true
}
