import com.gradleup.librarian.gradle.Librarian

plugins {
  alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
  jvm()
  macosArm64()
  iosArm64()
  iosSimulatorArm64()
  js {
    browser()
    nodejs()
    compilerOptions {
      target.set("es2015")
    }
  }

  sourceSets {
    commonTest {
      dependencies {
        implementation(kotlin("test"))
      }
    }
  }
}

Librarian.module(project)
