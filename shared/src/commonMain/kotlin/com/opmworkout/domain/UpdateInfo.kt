package com.opmworkout.domain

const val APP_VERSION: String = "1.1.0"
const val GITHUB_REPO_OWNER: String = "danielbolivar"
const val GITHUB_REPO_NAME: String = "opm-workout"
const val GITHUB_LATEST_RELEASE_URL: String =
    "https://api.github.com/repos/$GITHUB_REPO_OWNER/$GITHUB_REPO_NAME/releases/latest"
const val GITHUB_RELEASES_PAGE_URL: String =
    "https://github.com/$GITHUB_REPO_OWNER/$GITHUB_REPO_NAME/releases"

/**
 * Pure semantic version parser and comparator supporting tags like "v1.2.0", "1.2.3-beta.1", "1.0".
 */
data class SemVer(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val preRelease: String? = null,
) : Comparable<SemVer> {

    override fun compareTo(other: SemVer): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        if (patch != other.patch) return patch.compareTo(other.patch)
        // Stable release (preRelease == null) is greater than pre-release of the same core version
        return when {
            preRelease == null && other.preRelease == null -> 0
            preRelease == null -> 1
            other.preRelease == null -> -1
            else -> preRelease.compareTo(other.preRelease)
        }
    }

    override fun toString(): String = buildString {
        append("$major.$minor.$patch")
        if (!preRelease.isNullOrBlank()) {
            append("-$preRelease")
        }
    }

    companion object {
        private val SEMVER_REGEX =
            Regex("""^[vV]?(\d+)\.(\d+)(?:\.(\d+))?(?:-([0-9A-Za-z.-]+))?(?:\+[0-9A-Za-z.-]+)?$""")

        fun parse(raw: String): SemVer? {
            val match = SEMVER_REGEX.matchEntire(raw.trim()) ?: return null
            val major = match.groupValues[1].toIntOrNull() ?: return null
            val minor = match.groupValues[2].toIntOrNull() ?: return null
            val patch = match.groupValues[3].takeIf { it.isNotEmpty() }?.toIntOrNull() ?: 0
            val pre = match.groupValues[4].takeIf { it.isNotEmpty() }
            return SemVer(major = major, minor = minor, patch = patch, preRelease = pre)
        }

        fun isNewer(candidate: String, current: String): Boolean {
            val candVer = parse(candidate) ?: return false
            val currVer = parse(current) ?: return false
            return candVer > currVer
        }
    }
}

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpToDate(
        val currentVersion: String,
        val checkedAtMillis: Long,
    ) : UpdateCheckState

    data class UpdateAvailable(
        val currentVersion: String,
        val latestVersion: String,
        val releaseTitle: String,
        val releaseNotes: String,
        val htmlUrl: String,
    ) : UpdateCheckState

    data class NoReleasesYet(
        val currentVersion: String,
    ) : UpdateCheckState

    data class Error(
        val message: String,
    ) : UpdateCheckState
}
