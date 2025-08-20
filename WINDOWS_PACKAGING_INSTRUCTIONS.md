# How to Create a Windows Executable for Tasklyy

This guide explains how to create a Windows executable (MSI installer) for the Tasklyy application.

## Prerequisites

To build a Windows executable, you'll need:

1. A Windows machine, or a machine where you can run Windows tools
2. WiX Toolset 3.11 or newer (required for MSI generation)
3. Java Development Kit (JDK) 11 or newer
4. Gradle (included in the project as Gradle wrapper)

## Installing WiX Toolset (Windows only)

The Windows Installer XML (WiX) Toolset is required to create MSI packages:

1. Download WiX Toolset from [https://wixtoolset.org/releases/](https://wixtoolset.org/releases/)
2. Install the toolset
3. Ensure that the WiX tools are available in your PATH

## Building the Windows Executable

### Method 1: On Windows

If you're on a Windows machine:

1. Open a terminal/command prompt
2. Navigate to the project root directory
3. Run the following command:

```
./gradlew packageMsi
```

This will create an MSI installer in the `composeApp/build/compose/binaries/main/msi/` directory.

### Method 2: Cross-platform with packageDistributionForCurrentOS

If you want to create a distribution for your current operating system:

```
./gradlew packageDistributionForCurrentOS
```

This will create a distribution package appropriate for your current OS in the `composeApp/build/compose/binaries/main/` directory.

### Method 3: Using createDistributable

If you just want the application folder without an installer:

```
./gradlew createDistributable
```

This will create a distributable directory structure in `composeApp/build/compose/binaries/main/app/` that can be copied and run on a Windows system.

## Release Build

For a release (production) build with optimizations:

```
./gradlew packageReleaseMsi
```

This will create an optimized MSI installer in the `composeApp/build/compose/binaries/main/msi/` directory.

## Customizing the Windows Executable

The `nativeDistributions` block in `composeApp/build.gradle.kts` has already been configured with the following Windows-specific settings:

```kotlin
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
    }
    
    // Include additional files in the distribution
    appResourcesRootDir.set(project.layout.projectDirectory.dir("src/jvmMain/resources"))
}
```

You can further customize this configuration by adding:

```kotlin
windows {
    // The current settings plus:
    
    // Custom application icon (create an .ico file first)
    iconFile.set(project.file("path/to/your/icon.ico"))
    
    // For application upgrades (generate a UUID for your application)
    upgradeUuid = "12345678-1234-1234-1234-123456789012"
    
    // Direct desktop shortcut to a specific executable
    dirChooser = true
    
    // Add JVM arguments if needed
    jvmArgs("--add-opens", "java.base/java.lang=ALL-UNNAMED")
}
```

## Important Notes

1. The MSI package will include a bundled JRE, so users don't need to install Java separately
2. The application will be installed in the user's Program Files directory
3. By default, the application name in Windows will be based on the `packageName` property
4. Make sure the database file path in the application is relative to the application directory or uses a proper user directory path to ensure it works correctly when installed