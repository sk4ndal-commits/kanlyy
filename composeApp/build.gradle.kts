import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
}

kotlin {
    jvm()
    
    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
            // SQLite JDBC driver for database operations
            implementation("org.xerial:sqlite-jdbc:3.43.0.0")
        }
    }
}


compose.desktop {
    application {
        mainClass = "org.example.project.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Tasklyy"
            packageVersion = "1.0.0"
            
            // Windows specific configuration
            windows {
                // Add application to Start menu
                menuGroup = "Tasklyy"
                
                // Add shortcut to desktop
                shortcut = true
                
                // Customize MSI settings
                msiPackageVersion = "1.0.0"
                
                // Set JVM options if needed
                // jvmArgs("--add-opens", "java.base/java.lang=ALL-UNNAMED")
            }
            
            // Include additional files in the distribution
            appResourcesRootDir.set(project.layout.projectDirectory.dir("src/jvmMain/resources"))
        }
    }
}
