package com.upcpocket.app.update

/** Manual release assets, deliberately independent of the upstream signed OTA protocol. */
object CompatReleaseLinks {
    const val releases = "https://github.com/SPV233e6/UPCPocket-LowAndroid-Compat/releases"

    fun forVersion(versionName: String): OfficialReleaseLinks? {
        val version = Regex("^(\\d+\\.\\d+\\.\\d+)-api28$").matchEntire(versionName)?.groupValues?.get(1) ?: return null
        val base = "$releases/download/v$version-Android9"
        return OfficialReleaseLinks("$base/v$version-Android9.apk", "$base/SHA256SUMS.txt")
    }
}
