package com.huanshankeji.gitversioning.githubpackages

import com.huanshankeji.GradleCommonExperimentalApi
import com.huanshankeji.artifacts.MavenRepositoryHandlerContext
import com.huanshankeji.github.packages.maven.githubPackagesMavenRegistry
import com.huanshankeji.gitversioning.ConventionVersionRegexes
import com.huanshankeji.gitversioning.conventionMavenRepositories
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.artifacts.repositories.InclusiveRepositoryContentDescriptor
import org.gradle.api.provider.ProviderFactory
import java.net.URI

/**
 * For modules selected by [filterConfig], Gradle checks Maven local before GitHub Packages
 * for clean dev commits. Snapshots use only Maven local and releases use only GitHub Packages.
 */
context(providers: ProviderFactory, _: (path: Any) -> URI)
fun RepositoryHandler.githubPackagesSingleProjectConventionMavenRepositories(
    githubOwner: String,
    githubRepository: String,
    versionRegexes: ConventionVersionRegexes = ConventionVersionRegexes(),
    filterConfig: InclusiveRepositoryContentDescriptor.(versionRegex: String) -> Unit,
) =
    conventionMavenRepositories(
        {
            githubPackagesMavenRegistry(
                providers.present(githubOwner),
                providers.present(githubRepository),
            )
        },
        versionRegexes,
        filterConfig,
    )

@GradleCommonExperimentalApi
fun MavenRepositoryHandlerContext.githubPackagesSingleProjectConventionMavenRepositories(
    githubOwner: String,
    githubRepository: String,
    versionRegexes: ConventionVersionRegexes = ConventionVersionRegexes(),
    filterConfig: InclusiveRepositoryContentDescriptor.(versionRegex: String) -> Unit,
) =
    context(providers, uri) {
        repositories.githubPackagesSingleProjectConventionMavenRepositories(
            githubOwner, githubRepository, versionRegexes, filterConfig
        )
    }

@GradleCommonExperimentalApi
context(providers: ProviderFactory, _: (path: Any) -> URI)
fun RepositoryHandler.githubPackagesSingleProjectConventionMavenRepositories(
    githubOwner: String,
    githubRepository: String,
    groupRegex: String,
    moduleRegex: String,
    versionRegexes: ConventionVersionRegexes = ConventionVersionRegexes(),
) =
    githubPackagesSingleProjectConventionMavenRepositories(
        githubOwner, githubRepository, versionRegexes
    ) { versionRegex ->
        includeVersionByRegex(groupRegex, moduleRegex, versionRegex)
    }

@GradleCommonExperimentalApi
fun MavenRepositoryHandlerContext.githubPackagesSingleProjectConventionMavenRepositories(
    githubOwner: String,
    githubRepository: String,
    groupRegex: String,
    moduleRegex: String,
    versionRegexes: ConventionVersionRegexes = ConventionVersionRegexes(),
) =
    context(providers, uri) {
        repositories.githubPackagesSingleProjectConventionMavenRepositories(
            githubOwner, githubRepository, groupRegex, moduleRegex, versionRegexes
        )
    }
