// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
}

tasks.register<Delete>("clean").configure {
    delete(rootProject.buildDir)
}

// The modules published as libraries, each as <libraryGroup>:<module>:<libraryVersion>.
// ./gradlew publishReleasePublicationToDistRepository writes them to build/repo.
val libraryModules = setOf(
    "editor", "editor-treesitter", "piecetable", "treesitter", "lsp", "document", "treeview"
)

subprojects {
    if (name !in libraryModules) return@subprojects
    group = providers.gradleProperty("libraryGroup").get()
    version = providers.gradleProperty("libraryVersion").get()
    apply(plugin = "maven-publish")

    pluginManager.withPlugin("com.android.library") {
        extensions.configure<com.android.build.api.dsl.LibraryExtension> {
            publishing {
                singleVariant("release") { withSourcesJar() }
            }
        }
    }

    afterEvaluate {
        extensions.configure<PublishingExtension> {
            publications {
                register<MavenPublication>("release") {
                    from(components["release"])
                    pom {
                        name.set(project.name)
                        url.set("https://github.com/lzhiyong/xedit-app")
                        licenses {
                            license {
                                name.set("Apache License 2.0")
                                url.set("https://www.apache.org/licenses/LICENSE-2.0")
                            }
                        }
                    }
                }
            }
            repositories {
                maven {
                    name = "dist"
                    url = uri(rootProject.layout.buildDirectory.dir("repo"))
                }
            }
        }
    }
}
