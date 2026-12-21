plugins {
    java
    jacoco
    checkstyle
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
    alias(libs.plugins.sonarqube)
}

group = "com.onlinestore"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.java.get())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("org.springframework.boot:spring-boot-starter-kafka")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation(libs.springdoc.webmvc.ui)
    runtimeOnly("org.postgresql:postgresql")

    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}

tasks.test {
    useJUnitPlatform()
    // After tests run, build the coverage report
    finalizedBy(tasks.jacocoTestReport)
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

checkstyle {
    toolVersion = libs.versions.checkstyle.get()
    configFile = file("config/checkstyle/checkstyle.xml")
    maxWarnings = 0
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    // Count only business logic: services and Kafka listeners, without event records and exceptions
    classDirectories.setFrom(
        sourceSets.main.get().output.classesDirs.asFileTree.matching {
            include("com/onlinestore/user/service/**")
            exclude(
                "com/onlinestore/user/service/event/*Event.class",
                "com/onlinestore/user/service/exceptions/**",
            )
        }
    )
    reports {
        xml.required = true   // machine-readable, for SonarCloud
        html.required = true  // human-readable, open in a browser
    }
}

sonar {
    properties {
        property("sonar.host.url", "https://sonarcloud.io")
        property("sonar.organization", "ostrozhynskanoksana")
        property("sonar.projectKey", "OstrozhynskanOksana_os-user-service")
        // Keep in sync with the classes excluded from jacocoTestReport
        property(
            "sonar.coverage.exclusions",
            listOf(
                "src/main/java/com/onlinestore/user/*.java",
                "src/main/java/com/onlinestore/user/data/**",
                "src/main/java/com/onlinestore/user/web/**",
                "src/main/java/com/onlinestore/user/service/event/*Event.java",
                "src/main/java/com/onlinestore/user/service/exceptions/**",
            ).joinToString(","),
        )
    }
}

tasks.named("sonar") {
    // The coverage report must exist before the analysis starts
    dependsOn(tasks.jacocoTestReport)
}
