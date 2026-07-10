import com.gradleup.librarian.gradle.Librarian

plugins {
  alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
  jvm()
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
