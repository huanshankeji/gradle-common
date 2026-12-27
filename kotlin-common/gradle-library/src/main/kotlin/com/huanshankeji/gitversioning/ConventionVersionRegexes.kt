package com.huanshankeji.gitversioning

import com.huanshankeji.SNAPSHOT_VERSION_REGEX
import com.huanshankeji.STANDARD_RELEASE_VERSION_REGEX
import com.huanshankeji.snapshotVersionRegexOf

/**
 * Patterns used by [configureConventionMavenExclusiveContentByVersion] to distinguish snapshots,
 * clean `*-dev-commit-*` versions and releases. Use disjoint patterns for the three version kinds.
 *
 * The default instance is actually equivalent to `ConventionVersionRegexes.forReleaseVersionRegex(STANDARD_RELEASE_VERSION_REGEX)`.
 */
data class ConventionVersionRegexes(
    val snapshotVersionRegex: String = SNAPSHOT_VERSION_REGEX,
    val devCommitVersionRegex: String = STANDARD_DEV_COMMIT_VERSION_REGEX,
    val releaseVersionRegex: String = STANDARD_RELEASE_VERSION_REGEX,
) {
    companion object {
        fun forReleaseVersionRegex(
            releaseVersionRegex: String,
            includeReleaseVersionRegexInSnapshotVersion: Boolean = false
        ) =
            ConventionVersionRegexes(
                if (includeReleaseVersionRegexInSnapshotVersion) snapshotVersionRegexOf(releaseVersionRegex)
                else SNAPSHOT_VERSION_REGEX,
                devCommitVersionRegexOf(releaseVersionRegex),
                releaseVersionRegex
            )
    }
}
