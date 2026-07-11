rootProject.name = "klibregexdsl-root"

pluginManagement {
  repositories {
    mavenCentral()
    gradlePluginPortal()
    maven("https://central.sonatype.com/repository/maven-snapshots/")
    google()
  }
}

dependencyResolutionManagement {
  @Suppress("UnstableApiUsage")
  repositories {
    mavenCentral()
    maven("https://central.sonatype.com/repository/maven-snapshots/")
    google()
  }
}

plugins {
  // See https://splitties.github.io/refreshVersions/setup/
  id("de.fayard.refreshVersions") version "0.60.6"
}


include(":library", ":sample")

project(":library").name = "klibregexdsl"
