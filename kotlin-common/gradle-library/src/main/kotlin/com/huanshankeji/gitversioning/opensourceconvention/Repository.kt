package com.huanshankeji.gitversioning.opensourceconvention

import com.huanshankeji.GradleCommonExperimentalApi
import com.huanshankeji.gitversioning.ConventionVersionRegexes
import com.huanshankeji.gitversioning.configureConventionMavenExclusiveContentByVersion
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.artifacts.repositories.InclusiveRepositoryContentDescriptor
import org.gradle.api.artifacts.repositories.MavenArtifactRepository

/**
 * Registers Maven local, the repository created by [devMavenRepository], and Maven Central in that order.
 * For modules selected by [filterConfig], Gradle looks up clean dev commits in Maven local first,
 * then in the development registry.
 * Snapshots use only Maven local and releases use only Maven Central.
 *
 * @see configureConventionMavenExclusiveContentByVersion
 */
@GradleCommonExperimentalApi
fun RepositoryHandler.openSourceConventionMavenRepositories(
    devMavenRepository: RepositoryHandler.(/*extraAction: MavenArtifactRepository.() -> Unit*/) -> MavenArtifactRepository,
    versionRegexes: ConventionVersionRegexes = ConventionVersionRegexes(),
    filterConfig: InclusiveRepositoryContentDescriptor.(versionRegex: String) -> Unit,
) =
    configureConventionMavenExclusiveContentByVersion(
        mavenLocal(), devMavenRepository(), mavenCentral(), versionRegexes, filterConfig
    )

@GradleCommonExperimentalApi
fun RepositoryHandler.openSourceConventionMavenRepositories(
    devMavenRepository: RepositoryHandler.(/*extraAction: MavenArtifactRepository.() -> Unit*/) -> MavenArtifactRepository,
    groupRegex: String,
    moduleRegex: String,
    versionRegexes: ConventionVersionRegexes = ConventionVersionRegexes(),
) =
    openSourceConventionMavenRepositories(devMavenRepository, versionRegexes) { versionRegex ->
        includeVersionByRegex(groupRegex, moduleRegex, versionRegex)
    }
