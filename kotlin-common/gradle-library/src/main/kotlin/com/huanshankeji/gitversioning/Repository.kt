package com.huanshankeji.gitversioning

import com.huanshankeji.GradleCommonExperimentalApi
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.artifacts.repositories.InclusiveRepositoryContentDescriptor
import org.gradle.api.artifacts.repositories.MavenArtifactRepository

/**
 * Configures [RepositoryHandler.exclusiveContent] with custom repository lists for the three version kinds
 * in [ConventionVersionRegexes]. All repositories must already be registered.
 * Each list selects eligible repositories. Gradle searches them in registration order, regardless of list order.
 *
 * [filterConfig] receives each pattern from [versionRegexes] in turn. Use it to match the same modules
 * with the supplied version pattern in each filter.
 */
@GradleCommonExperimentalApi
fun RepositoryHandler.configureConventionMavenExclusiveContentByVersion(
    snapshotMavenRepositories: List<MavenArtifactRepository>,
    devCommitMavenRepositories: List<MavenArtifactRepository>,
    releaseMavenRepositories: List<MavenArtifactRepository>,
    versionRegexes: ConventionVersionRegexes = ConventionVersionRegexes(),
    filterConfig: InclusiveRepositoryContentDescriptor.(versionRegex: String) -> Unit,
) {
    exclusiveContent {
        forRepositories(*snapshotMavenRepositories.toTypedArray())
        filter { filterConfig(versionRegexes.snapshotVersionRegex) }
    }
    exclusiveContent {
        forRepositories(*devCommitMavenRepositories.toTypedArray())
        filter { filterConfig(versionRegexes.devCommitVersionRegex) }
    }
    exclusiveContent {
        forRepositories(*releaseMavenRepositories.toTypedArray())
        filter { filterConfig(versionRegexes.releaseVersionRegex) }
    }
}

/**
 * Applies our Maven repository convention to the modules selected by [filterConfig].
 *
 * - Snapshots use only [mavenLocalRepository].
 * - Clean dev commits use [mavenLocalRepository] first, then [remoteDevCommitMavenRepository].
 * - Releases use only the remote [releaseMavenRepository], so a local build cannot shadow a published release.
 *
 * This overload only configures [RepositoryHandler.exclusiveContent]. Gradle searches repositories in registration
 * order, so callers must register [mavenLocalRepository] before [remoteDevCommitMavenRepository] for local-first lookup.
 * If one registry serves both dev commits and releases, pass the same instance for both remote arguments.
 */
@GradleCommonExperimentalApi
fun RepositoryHandler.configureConventionMavenExclusiveContentByVersion(
    mavenLocalRepository: MavenArtifactRepository,
    remoteDevCommitMavenRepository: MavenArtifactRepository,
    releaseMavenRepository: MavenArtifactRepository,
    versionRegexes: ConventionVersionRegexes = ConventionVersionRegexes(),
    filterConfig: InclusiveRepositoryContentDescriptor.(versionRegex: String) -> Unit,
) =
    configureConventionMavenExclusiveContentByVersion(
        listOf(mavenLocalRepository),
        listOf(mavenLocalRepository, remoteDevCommitMavenRepository),
        listOf(releaseMavenRepository),
        versionRegexes,
        filterConfig,
    )

/**
 * Registers Maven local, then calls [remoteMavenRepository] once to register the remote repository.
 * For modules selected by [filterConfig], Gradle looks up clean dev commits in Maven local first,
 * then in the remote repository.
 * Snapshots use only Maven local and releases use only the remote repository.
 *
 * @see configureConventionMavenExclusiveContentByVersion
 */
fun RepositoryHandler.conventionMavenRepositories(
    remoteMavenRepository: RepositoryHandler.(/*extraAction: MavenArtifactRepository.() -> Unit*/) -> MavenArtifactRepository,
    versionRegexes: ConventionVersionRegexes = ConventionVersionRegexes(),
    filterConfig: InclusiveRepositoryContentDescriptor.(versionRegex: String) -> Unit,
) {
    val local = mavenLocal()
    val remote = remoteMavenRepository()
    configureConventionMavenExclusiveContentByVersion(local, remote, remote, versionRegexes, filterConfig)
}

fun RepositoryHandler.conventionMavenRepositories(
    remoteMavenRepository: RepositoryHandler.(/*extraAction: MavenArtifactRepository.() -> Unit*/) -> MavenArtifactRepository,
    groupRegex: String,
    moduleRegex: String,
    versionRegexes: ConventionVersionRegexes = ConventionVersionRegexes(),
) =
    conventionMavenRepositories(remoteMavenRepository, versionRegexes) { versionRegex ->
        includeVersionByRegex(groupRegex, moduleRegex, versionRegex)
    }
