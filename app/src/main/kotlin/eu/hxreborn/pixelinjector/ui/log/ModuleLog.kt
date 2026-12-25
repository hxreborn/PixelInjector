package eu.hxreborn.pixelinjector.ui.log

import eu.hxreborn.pixelinjector.BuildConfig
import eu.hxreborn.pixelinjector.InstallDiagnostics
import eu.hxreborn.pixelinjector.ModuleConstants
import eu.hxreborn.pixelinjector.isInstallFailure

data class LogEntry(
    val time: String,
    val pid: Int,
    val level: Char,
    val tweak: String?,
    val process: String,
    val body: String,
    val raw: String,
)

data class ModuleLogState(
    val loading: Boolean = true,
    val denied: Boolean = false,
    val entries: List<LogEntry> = emptyList(),
) {
    val tweaks: List<String> get() = entries.mapNotNull { it.tweak }.distinct().sorted()
}

private val logcatHead = Regex("""^(?:\d\d-\d\d )?(\d\d:\d\d:\d\d)\.\d+\s+(\d+)\s+\d+\s+([VDIWEF])\s""")
private val fileHead = Regex("""(\d\d:\d\d:\d\d)\.\d+\s+\d+:\s*(\d+):\s*\d+\s+([VDIWEF])/""")
private val fileTag = Regex("""\bPixelInjector,[^]]*]\s""")
private val tweakRegex = Regex("""\btweak=(\w+)""")
private val rootSleepFailureMarkers = listOf("Cannot run program \"su\"", "No such file or directory", "denied", "su timeout")

private fun shortProcess(name: String): String =
    when (name) {
        "system_server" -> "system"
        BuildConfig.APPLICATION_ID -> "app"
        else -> name.substringAfterLast('.')
    }

fun parseModuleLog(
    lines: List<String>,
    processes: Map<Int, String> = emptyMap(),
): List<LogEntry> {
    val procByPid = processes.mapValuesTo(mutableMapOf()) { shortProcess(it.value) }
    return lines.mapNotNull { line ->
        val entry = parseModuleLogLine(line) ?: return@mapNotNull null
        val id = entry.pid
        val body = entry.body
        when {
            body.startsWith("reload ") || body.startsWith("service bound") -> {
                procByPid[id] = "app"
            }

            body.startsWith("install proc=") || body.startsWith("prefs reloaded proc=") -> {
                field(body, "proc")?.let { procByPid[id] = it.substringAfterLast('.') }
            }
        }
        entry.copy(process = procByPid[id] ?: entry.process)
    }
}

internal fun parseModuleLogLine(line: String): LogEntry? {
    val head = logcatHead.find(line) ?: fileHead.find(line) ?: return null
    val (time, pid, level) = head.destructured
    val body =
        fileTag.find(line)?.let { line.substring(it.range.last + 1) }
            ?: line.substringAfter("PixelInjector").substringAfter(": ").removePrefix("${BuildConfig.APPLICATION_ID}: ")
    return LogEntry(time, pid.toInt(), level[0], tweakRegex.find(body)?.groupValues?.get(1), pid, body, line)
}

private fun field(
    body: String,
    key: String,
): String? = Regex("""\b$key=(\S+)""").find(body)?.groupValues?.get(1)

internal class InstallLog(
    val start: LogEntry,
    val failures: MutableMap<String, LogEntry> = mutableMapOf(),
)

internal fun latestInstallLogs(entries: Sequence<LogEntry>): Map<String, InstallLog> {
    val procByPid = mutableMapOf<Int, String>()
    val installs = mutableMapOf<String, InstallLog>()
    for (entry in entries) {
        val (_, pid, _, tweak, _, body) = entry
        when {
            body.startsWith("install proc=") -> {
                val proc = field(body, "proc") ?: continue
                procByPid[pid] = proc
                installs[proc] = InstallLog(entry)
            }

            isInstallFailure(body) -> {
                val install = installs[procByPid[pid]] ?: continue
                if (install.start.pid == pid && tweak != null) install.failures[tweak] = entry
            }
        }
    }
    return installs
}

internal fun installFailureBodies(
    entries: List<LogEntry>,
    diagnostics: Map<String, InstallDiagnostics>,
): Map<String, Map<String, String>> {
    val installs = latestInstallLogs(entries.asSequence())
    val failures = mutableMapOf<String, Map<String, String>>()
    for ((process, install) in installs) {
        if (field(install.start.body, "version") != BuildConfig.VERSION_CODE.toString()) continue
        val stored = diagnostics[process]
        if (stored != null && field(install.start.body, "generation") != stored.generation) continue
        failures[process] = install.failures.mapValues { it.value.body }
    }
    for ((process, stored) in diagnostics) {
        failures[process] = stored.failures + failures[process].orEmpty()
    }
    return failures
}

enum class InstallErrorKind(
    val isSkip: Boolean,
    val isUnavailable: Boolean,
) {
    TARGET_NOT_FOUND(isSkip = false, isUnavailable = true),
    INSTALL_FAILED(isSkip = false, isUnavailable = true),
    SAFE_MODE(isSkip = true, isUnavailable = false),
    EXTERNAL_FINGERPRINT_ICON(isSkip = true, isUnavailable = true),
}

data class InstallError(
    val build: String,
    val kind: InstallErrorKind,
)

private fun isExternalFingerprintIcon(body: String): Boolean =
    body.startsWith("target not found tweak=FingerprintIcon ") &&
        field(body, "reason") in externalFingerprintReasons

private val externalFingerprintReasons =
    setOf(
        ModuleConstants.SAMSUNG_FINGERPRINT_REASON,
        ModuleConstants.TRANSSION_FINGERPRINT_REASON,
        ModuleConstants.XIAOMI_FINGERPRINT_REASON,
    )

internal fun isReportableMissingTarget(body: String): Boolean = installErrorKind(body) == InstallErrorKind.TARGET_NOT_FOUND

internal fun deriveErrors(failures: Map<String, Map<String, String>>): Map<String, InstallError> =
    buildMap {
        failures.forEach { (proc, failuresByTweak) ->
            failuresByTweak.forEach { (tweak, body) ->
                val error = InstallError(field(body, "build") ?: "?", installErrorKind(body))
                if (!error.kind.isSkip || tweak !in this) put(tweak, error)
                put(processKey(tweak, proc), error)
            }
        }
    }

private fun isSafeModeSkip(body: String): Boolean =
    body.startsWith("install failed tweak=") && field(body, "reason") == ModuleConstants.SAFE_MODE_REASON

private fun installErrorKind(body: String): InstallErrorKind =
    when {
        isExternalFingerprintIcon(body) -> InstallErrorKind.EXTERNAL_FINGERPRINT_ICON
        isSafeModeSkip(body) -> InstallErrorKind.SAFE_MODE
        body.startsWith("target not found tweak=") -> InstallErrorKind.TARGET_NOT_FOUND
        else -> InstallErrorKind.INSTALL_FAILED
    }

private fun isSkippedInstall(body: String): Boolean = installErrorKind(body).isSkip

internal fun skippedInstalls(failures: Map<String, Map<String, String>>): Set<String> =
    failures.values
        .flatMap { it.entries }
        .groupBy({ it.key }, { it.value })
        .filterValues { outcomes -> outcomes.all(::isSkippedInstall) }
        .keys

fun processKey(
    tweak: String,
    process: String,
): String = "$tweak@$process"

fun isRootSleepFailure(line: String): Boolean = "path=root" in line && rootSleepFailureMarkers.any { line.contains(it, ignoreCase = true) }

fun deriveErrorLines(
    entries: List<LogEntry>,
    livePids: Set<Int>,
): Map<String, String> {
    val currentVersionPids = mutableSetOf<Int>()
    val errorLinesByPid = mutableMapOf<Int, MutableMap<String, String>>()
    val procByPid = mutableMapOf<Int, String>()
    for ((_, pid, level, tweak, _, body) in entries) {
        when {
            body.startsWith("install proc=") -> {
                errorLinesByPid.remove(pid)
                field(body, "proc")?.let { procByPid[pid] = it }
                if (field(body, "version") == BuildConfig.VERSION_CODE.toString()) {
                    currentVersionPids += pid
                } else {
                    currentVersionPids -= pid
                }
            }

            tweak == null || pid !in currentVersionPids || isSkippedInstall(body) -> {}

            level == 'E' -> {
                errorLinesByPid.getOrPut(pid) { mutableMapOf() }[tweak] = body
            }

            else -> {
                errorLinesByPid[pid]?.remove(tweak)
            }
        }
    }
    return buildMap {
        errorLinesByPid.filterKeys { it in livePids }.forEach { (pid, lines) ->
            putAll(lines)
            procByPid[pid]?.let { proc -> lines.forEach { (tweak, line) -> put(processKey(tweak, proc), line) } }
        }
    }
}
