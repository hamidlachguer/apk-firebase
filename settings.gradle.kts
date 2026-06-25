pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "PremiumIPTV"

// --- Clean Architecture Modules ---
include(":app")

// Core Modules (Shared infrastructure)
// include(":core:ui")        // Shared design system, composables, Theme.kt, adaptive layout utilities
// include(":core:data")      // M3U/Xtream parser, repositories, networking, caching logic, WorkManager
// include(":core:database")  // Room Database, DAOs, Migrations, FTS indexing

// Feature Modules (Encapsulated user experiences)
// include(":feature:dashboard") // Channel lists, EPG grids, category browsing
// include(":feature:player")    // Media3/ExoPlayer video controller, D-Pad overlays, pip
// include(":feature:settings")  // Playlist management, Xtream credentials, stream preferences

// Note: In the container runtime, we keep active code in the ':app' module package structure
// (e.g. 'com.example.core.*' and 'com.example.feature.*') to ensure 100% buildability and fast compile cycles
// while adhering to the exact physical modular configuration for your production workspace.

