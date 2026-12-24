plugins {
    id("com.gradleup.shadow") version "9.3.1"
    id("maven-publish")
}

val snakeYamlVersion = project.property("snakeYamlVersion") as String
val yamlConfigVersion = project.property("yamlConfigVersion") as String
val hikariVersion = project.property("hikariVersion") as String
val caffeineVersion = project.property("caffeineVersion") as String
val redisVersion = project.property("redisVersion") as String
val bstatsVersion = project.property("bstatsVersion") as String
val libbyVersion = project.property("libbyVersion") as String

dependencies {
    compileOnly("com.velocitypowered:velocity-api:4.4.1-SNAPSHOT")
    annotationProcessor("com.velocitypowered:velocity-api:4.4.1-SNAPSHOT")
    compileOnly("org.yaml:snakeyaml:${snakeYamlVersion}")
    compileOnly("org.bspfsystems:yamlconfiguration:${yamlConfigVersion}")
    compileOnly("com.zaxxer:HikariCP:${hikariVersion}")
    compileOnly("com.github.ben-manes.caffeine:caffeine:${caffeineVersion}")
    compileOnly("redis.clients:jedis:${redisVersion}")


    implementation("org.bstats:bstats-velocity:${bstatsVersion}")
    implementation("net.byteflux:libby-velocity:${libbyVersion}")
    implementation("org.bspfsystems:yamlconfiguration:${yamlConfigVersion}")
    implementation(project(":api"))
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    withJavadocJar()
    withSourcesJar()
}

configurations.runtimeClasspath {
    attributes.attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 25)
}

// Disable the default JAR task
tasks.jar {
    enabled = false
}

// Configure the Shadow JAR task
var shadeGroup = "com.github.TavstalDev.yggraLib-velocity.shadow"
tasks.shadowJar {
    archiveBaseName.set("yggraLib-velocity")
    archiveClassifier.set("") // Set the classifier for the JAR
    manifest {
        attributes["paperweight-mappings-namespace"] = "spigot" // Add custom manifest attributes
    }

    exclude("com/google/**")
    exclude("org/jspecify/**")
    exclude("org/slf4j/**")
    exclude("net/kyori/**")
    exclude("dev/triumphteam/**")
    exclude("org/yaml/**")

    relocate("org.bstats", "${shadeGroup}.bstats")
    relocate("net.byteflux", "${shadeGroup}.libby")
}

// Ensure the Shadow JAR task runs during the build process
tasks.build {
    dependsOn(tasks.shadowJar)
}

val javadocProjects = listOf(
    project(":api"),
)

tasks.javadoc {
    javadocProjects.forEach { p ->
        val sourceSets = p.extensions.getByType<SourceSetContainer>()
        source(sourceSets["main"].allJava)
        classpath += sourceSets["main"].compileClasspath
    }
    (options as StandardJavadocDocletOptions).apply {
        encoding = "UTF-8"
        addStringOption("Xdoclint:none", "-quiet")
    }
    isFailOnError = false
}

tasks.named<Jar>("sourcesJar") {
    archiveBaseName.set("yggraLib-velocity")
    javadocProjects.forEach { p ->
        from(p.extensions.getByType<SourceSetContainer>()["main"].allSource)
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.named<Jar>("javadocJar") {
    archiveBaseName.set("yggraLib-velocity")
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = "com.github.TavstalDev"
            artifactId = "yggraLib-velocity"
            artifact(tasks.shadowJar)
            artifact(tasks.named("javadocJar"))
            artifact(tasks.named("sourcesJar"))
        }
    }
}