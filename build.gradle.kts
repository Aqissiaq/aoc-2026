plugins {
    kotlin("jvm") version "2.2.21"
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks {
    wrapper {
        gradleVersion = "9.2.1"
    }
}

dependencies {
    implementation("io.ksmt:ksmt-core:0.6.7")
    implementation("io.ksmt:ksmt-z3:0.6.7")
}