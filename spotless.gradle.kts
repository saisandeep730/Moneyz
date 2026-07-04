// Spotless configuration for Moneyz
// Apply in root build.gradle.kts: apply(from = "spotless.gradle.kts")

allprojects {
    apply(plugin = "com.diffplug.spotless")

    spotless {
        kotlin {
            target("**/*.kt")
            targetExclude("**/build/**")
            ktlint()
                .setEditorConfigPath(rootProject.file(".editorconfig"))
            trimTrailingWhitespace()
            indentWithSpaces(2)
            endWithNewline()
        }

        kotlinGradle {
            target("**/*.gradle.kts")
            ktlint()
            trimTrailingWhitespace()
            indentWithSpaces(4)
            endWithNewline()
        }

        format("xml") {
            target("**/*.xml")
            trimTrailingWhitespace()
            indentWithSpaces(4)
            endWithNewline()
        }
    }
}
