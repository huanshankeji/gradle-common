package com.huanshankeji.gitversioning

import com.huanshankeji.gitversioning.opensourceconvention.openSourceConventionMavenRepositories
import org.gradle.api.artifacts.ArtifactRepositoryContainer.DEFAULT_MAVEN_CENTRAL_REPO_NAME
import org.gradle.api.artifacts.ArtifactRepositoryContainer.DEFAULT_MAVEN_LOCAL_REPO_NAME
import org.gradle.testfixtures.ProjectBuilder
import kotlin.test.Test
import kotlin.test.assertEquals

// Written entirely by Codex. These tests have not been carefully reviewed.
class RepositoryTest {
    private val repositories = ProjectBuilder.builder().build().repositories

    @Test
    fun `single registry is registered once after Maven local`() {
        repositories.conventionMavenRepositories({ maven { name = "registry" } }, "example", "library")

        assertEquals(listOf(DEFAULT_MAVEN_LOCAL_REPO_NAME, "registry"), repositories.map { it.name })
    }

    @Test
    fun `open source convention registers Maven local before the development registry`() {
        repositories.openSourceConventionMavenRepositories({ maven { name = "dev" } }, "example", "library")

        assertEquals(
            listOf(DEFAULT_MAVEN_LOCAL_REPO_NAME, "dev", DEFAULT_MAVEN_CENTRAL_REPO_NAME),
            repositories.map { it.name }
        )
    }

    @Test
    fun `filtering existing repositories preserves the caller's registration order`() {
        val remote = repositories.maven { name = "registry" }
        val local = repositories.mavenLocal()
        repositories.configureConventionMavenExclusiveContentByVersion(local, remote, remote) { version ->
            includeVersionByRegex("example", "library", version)
        }

        assertEquals(listOf(remote, local), repositories.toList())
    }
}
