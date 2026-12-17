rootProject.name = "T9Vietnamese"

include(":dawg-kotlin")
//include(":lib")
include(":lib:logging")
include(":common")
include(":common:ui")
include(":app")
include(":console")
include(":desktop")
include(":webDemo")
//include(":sharedJvmTest")

pluginManagement {
  repositories {
    gradlePluginPortal()
    mavenCentral()
    google()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
  }
  resolutionStrategy {
    eachPlugin {
      if (requested.id.id == "com.android.application" ||
          requested.id.id == "com.android.library"
      ) {
        useModule("com.android.tools.build:gradle:${requested.version}")
      }
    }
  }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
  repositories {
    //mavenLocal()
    mavenCentral()
    google()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
  }
  /*versionCatalogs {
    create("libs") {
      version("androidxTestExt", "1.1.5")
      version("androidxTestEspresso", "3.5.1")

      library("androidx-test-ext-junit", "androidx.test.ext", "junit").versionRef("androidxTestExt")
      library(
        "androidx-test-espresso-core",
        "androidx.test.espresso",
        "espresso-core"
      ).versionRef("androidxTestEspresso")
    }
  }*/
}
