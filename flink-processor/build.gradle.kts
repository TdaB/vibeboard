plugins {
    application
    alias(libs.plugins.shadow)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

val flinkVersion = libs.versions.flink.get()

dependencies {
    implementation(project(":common"))
    implementation("org.apache.flink:flink-streaming-java:$flinkVersion")
    implementation("org.apache.flink:flink-clients:$flinkVersion")
    implementation("org.apache.flink:flink-connector-kafka:3.3.0-1.20")
    implementation("org.apache.flink:flink-connector-base:$flinkVersion")
    implementation("org.apache.flink:flink-json:$flinkVersion")
    implementation(libs.kafka.clients)
    implementation("io.lettuce:lettuce-core:${libs.versions.lettuce.get()}")
    implementation(libs.jackson.databind)
    implementation(libs.jackson.jsr310)
    implementation("org.slf4j:slf4j-simple:2.0.16")

    testImplementation(libs.junit.jupiter)
    testImplementation("org.apache.flink:flink-test-utils:$flinkVersion")
}

application {
    mainClass.set("com.vibeboard.flink.HighScoreLeaderboardJob")
}

tasks.shadowJar {
    archiveClassifier.set("")
    archiveFileName.set("flink-processor.jar")
    mergeServiceFiles()
    dependencies {
        exclude(dependency("org.apache.flink:flink-shaded-force-shading"))
    }
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

tasks.test {
    useJUnitPlatform()
    
    // Flink requires these modules opened for deep reflection on JDK 17+
    jvmArgs(
        "--add-opens=java.base/java.util=ALL-UNNAMED",
        "--add-opens=java.base/java.lang=ALL-UNNAMED",
        "--add-opens=java.base/java.time=ALL-UNNAMED",
        "--add-opens=java.base/java.util.concurrent=ALL-UNNAMED"
    )
}