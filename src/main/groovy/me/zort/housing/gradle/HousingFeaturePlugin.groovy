package me.zort.housing.gradle

import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project

class HousingFeaturePlugin implements Plugin<Project> {

    @Override
    void apply(Project project) {
        def problems = HousingShading.findWronglyRelocated()
        if (!problems.isEmpty()) {
            throw new GradleException(
                    problems.collect { rule, pkgs -> "${rule}: ${pkgs}" }.join('\n')
            )
        }

        project.pluginManager.apply('com.gradleup.shadow')

        project.tasks.named('jar').configure { jar ->
            jar.archiveClassifier.set('thin')
        }

        project.tasks.named('shadowJar').configure { shadowJar ->
            shadowJar.archiveClassifier.set('')
            shadowJar.exclude(HousingShading.JAR_EXCLUSIONS)
            shadowJar.mergeServiceFiles()

            HousingShading.ABI_RELOCATIONS.each { from, to ->
                shadowJar.relocate(from, "${HousingShading.ABI_RELOCATION_BASE}.${to}")
            }
        }

        project.afterEvaluate {
            def privateBase = "${project.group}.${project.name.replace('-', '.')}.libs"

            project.tasks.named('shadowJar').configure { shadowJar ->
                HousingShading.INTERNAL_RELOCATIONS.each { from, to ->
                    shadowJar.relocate(from, "${privateBase}.${to}")
                }
            }
        }
    }
}