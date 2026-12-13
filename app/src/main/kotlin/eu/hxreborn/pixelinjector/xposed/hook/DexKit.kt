package eu.hxreborn.pixelinjector.xposed.hook

import android.os.SystemClock
import eu.hxreborn.pixelinjector.util.detail
import eu.hxreborn.pixelinjector.util.orNullIfMissing
import eu.hxreborn.pixelinjector.util.requiredMethod
import eu.hxreborn.pixelinjector.util.resolving
import eu.hxreborn.pixelinjector.xposed.Logger
import org.luckypray.dexkit.DexKitBridge
import org.luckypray.dexkit.result.MethodData
import org.luckypray.dexkit.result.MethodDataList
import java.lang.reflect.Method

private const val LIBRARY = "dexkit"
private const val ALREADY_OPENED = "already opened by ClassLoader"
private const val MAX_ALIASES = 32

private val UnsatisfiedLinkError.alreadyOpened: Boolean
    get() = message?.contains(ALREADY_OPENED) == true

internal object DexKit {
    private val nativeLib: Result<Unit> by lazy {
        try {
            System.loadLibrary(LIBRARY)
            Result.success(Unit)
        } catch (e: UnsatisfiedLinkError) {
            loadUnderAlias(e)
        } catch (e: Exception) {
            Result.failure(e)
        } catch (e: LinkageError) {
            Result.failure(e)
        }
    }

    private fun loadUnderAlias(first: UnsatisfiedLinkError): Result<Unit> {
        if (!first.alreadyOpened) return Result.failure(first)
        val path =
            orNullIfMissing {
                ClassLoader::class.java
                    .requiredMethod("findLibrary", String::class.java)
                    .invoke(DexKit::class.java.classLoader, LIBRARY) as? String
            } ?: return Result.failure(first)
        val root = path.indexOf('/', 1).takeIf { it > 0 } ?: return Result.failure(first)
        val head = path.substring(0, root)
        val tail = path.substring(root)
        for (depth in 1..MAX_ALIASES) {
            val alias = head + "/.".repeat(depth) + tail
            try {
                System.load(alias)
                Logger.info("dexkit library alias=$alias")
                return Result.success(Unit)
            } catch (e: UnsatisfiedLinkError) {
                if (!e.alreadyOpened) return Result.failure(e)
            }
        }
        return Result.failure(first)
    }

    @Volatile private var bridge: DexKitBridge? = null

    private val found = HashMap<String, List<Method>>()

    fun <T> query(
        cl: ClassLoader,
        query: (DexKitBridge) -> T,
    ): T {
        nativeLib.getOrThrow()
        val live = bridge ?: DexKitBridge.create(cl, false).also { bridge = it }
        return query(live)
    }

    fun methods(
        tweak: String,
        cl: ClassLoader,
        query: (DexKitBridge) -> MethodDataList,
    ): List<Method> {
        found[tweak]?.let {
            Logger.info("dexkit tweak=$tweak carried=true")
            return it
        }
        nativeLib.getOrThrow()
        val start = SystemClock.uptimeMillis()
        val live = bridge ?: DexKitBridge.create(cl, true).also { bridge = it }
        val methods = query(live).mapNotNull { methodInstance(it, cl) }
        Logger.info("dexkit tweak=$tweak durationMs=${SystemClock.uptimeMillis() - start}")
        if (methods.isNotEmpty()) found[tweak] = methods
        return methods
    }

    fun method(
        tweak: String,
        cl: ClassLoader,
        description: String,
        query: (DexKitBridge) -> MethodDataList,
    ): Method =
        methods(tweak, cl, query).singleOrNull()?.apply { isAccessible = true }
            ?: throw NoSuchMethodException(description)

    private fun methodInstance(
        data: MethodData,
        cl: ClassLoader,
    ): Method? =
        resolving { data.getMethodInstance(cl) }
            .onFailure {
                Logger.debug { "dexkit unresolved method=${data.descriptor} reason=${it.detail()}" }
            }.getOrNull()

    fun save(): HashMap<String, List<Method>> = HashMap(found)

    fun restore(saved: Any?) {
        (saved as? Map<*, *>)?.forEach { (tweak, methods) ->
            if (tweak is String &&
                methods is List<*>
            ) {
                found[tweak] = methods.filterIsInstance<Method>()
            }
        }
    }

    fun release() {
        val live = bridge
        bridge = null
        live?.close()
    }
}
