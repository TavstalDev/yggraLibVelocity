plugins {}

allprojects {
    group = "com.github.TavstalDev"
    version = "0.1.0"
}

val jetbrainsAnnotationsVersion = project.property("jetbrainsAnnotationsVersion") as String
val lombokVersion = project.property("lombokVersion") as String

subprojects {
    pluginManager.apply("java")

    repositories {
        mavenCentral()
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://jitpack.io")
        maven("https://repo.alessiodp.com/releases")
        maven("https://libraries.minecraft.net/")
        maven("https://repo.spongepowered.org/maven/")
    }

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
    }

    dependencies {
        "compileOnly"("org.jetbrains:annotations:$jetbrainsAnnotationsVersion")
        "compileOnly"("org.projectlombok:lombok:$lombokVersion")
        "annotationProcessor"("org.projectlombok:lombok:$lombokVersion")
    }

    configurations.configureEach {
        if (name.endsWith("RuntimeClasspath") || name.endsWith("TestRuntimeClasspath")) {
            attributes.attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 25)
        }
    }
}