package com.opmworkout.data

import com.opmworkout.domain.APP_VERSION
import com.opmworkout.domain.GITHUB_LATEST_RELEASE_URL
import com.opmworkout.domain.GITHUB_RELEASES_PAGE_URL
import com.opmworkout.domain.SemVer
import com.opmworkout.domain.UpdateCheckState
import com.opmworkout.platform.AppClock
import com.opmworkout.platform.HttpPlatformClient
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String = "",
    @SerialName("name") val name: String? = null,
    @SerialName("body") val body: String? = null,
    @SerialName("html_url") val htmlUrl: String? = null,
)

/**
 * Checks GitHub Releases for `danielbolivar/opm-workout` and compares against [currentVersion].
 * Handles offline errors and HTTP 404 (no releases published yet) gracefully.
 */
class GitHubUpdateChecker(
    private val httpClient: HttpPlatformClient,
    private val clock: AppClock,
    private val currentVersion: String = APP_VERSION,
    private val endpointUrl: String = GITHUB_LATEST_RELEASE_URL,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun checkForUpdate(): UpdateCheckState {
        return try {
            val response = httpClient.get(
                url = endpointUrl,
                headers = mapOf(
                    "Accept" to "application/vnd.github+json",
                    "User-Agent" to "opm-workout-app/$currentVersion",
                ),
            )
            when (response.statusCode) {
                200 -> parseReleaseResponse(response.body)
                404 -> UpdateCheckState.NoReleasesYet(currentVersion = currentVersion)
                403 -> UpdateCheckState.Error("GitHub rate limit reached. Try again in a few minutes.")
                else -> UpdateCheckState.Error("Unable to check updates right now (HTTP ${response.statusCode}).")
            }
        } catch (t: Throwable) {
            UpdateCheckState.Error(
                message = "Could not reach GitHub Releases. Check your connection and try again.",
            )
        }
    }

    internal fun parseReleaseResponse(body: String): UpdateCheckState {
        val dto = runCatching {
            json.decodeFromString(GitHubReleaseDto.serializer(), body)
        }.getOrNull() ?: return UpdateCheckState.Error("Received an unexpected release payload.")

        val latestTag = dto.tagName.trim()
        val parsedLatest = SemVer.parse(latestTag)
            ?: return UpdateCheckState.Error("Latest release tag '$latestTag' is not a valid version.")
        val parsedCurrent = SemVer.parse(currentVersion)
            ?: return UpdateCheckState.UpToDate(currentVersion, clock.currentTimeMillis())

        return if (parsedLatest > parsedCurrent) {
            UpdateCheckState.UpdateAvailable(
                currentVersion = currentVersion,
                latestVersion = parsedLatest.toString(),
                releaseTitle = dto.name?.takeIf { it.isNotBlank() } ?: "OPM Workout v$parsedLatest",
                releaseNotes = dto.body?.trim().orEmpty(),
                htmlUrl = dto.htmlUrl?.takeIf { it.isNotBlank() } ?: GITHUB_RELEASES_PAGE_URL,
            )
        } else {
            UpdateCheckState.UpToDate(
                currentVersion = currentVersion,
                checkedAtMillis = clock.currentTimeMillis(),
            )
        }
    }
}
