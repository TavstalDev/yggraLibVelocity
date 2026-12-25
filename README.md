# yggraLibVelocity

![Workflow](https://img.shields.io/github/actions/workflow/status/TavstalDev/yggraLibVelocity/release.yml?branch=stable&label=build&style=plastic-square)
![CodeFactor](https://www.codefactor.io/repository/github/TavstalDev/yggraLibVelocity/badge)
![Release](https://img.shields.io/github/v/release/TavstalDev/yggraLibVelocity?style=plastic-square)
![Downloads](https://img.shields.io/github/downloads/TavstalDev/yggraLibVelocity/total?style=plastic-square)
![Issues](https://img.shields.io/github/issues/TavstalDev/yggraLibVelocity?style=plastic-square)
![Code Size](https://img.shields.io/github/languages/code-size/TavstalDev/yggraLibVelocity)
![License](https://img.shields.io/github/license/TavstalDev/yggraLibVelocity)


A small Java library for building Velocity plugins with shared tools.

yggraLibVelocity gives you a common base for the things many Velocity plugins need. It helps with configuration, messages, commands, scheduling, services, caching, and databases. The goal is to keep plugin code simple and reuse the same helpers in different projects.

## Features

- **Plugin base class** - Extend `YggraPlugin` to get a ready setup with common services, a logger, config loading, update checks, and cleanup on shutdown.
- **YAML configuration** - `YggraConfig` helps you load, save, and read YAML files. It can also add default values and comments.
- **Localization** - Use translation services to get messages for a player or for the whole server.
- **Commands** - `YggraCommand` and `ICommand` give you a simple base for Velocity commands, subcommands, permissions, and help pages.
- **Scheduler helper** - Run async tasks now, later, or on a repeating schedule.
- **Chat and UI services** - Send chat messages, action bars, boss bars, titles, and sounds through service interfaces.
- **Caching and database helpers** - Use memory or Redis cache support and repository classes for SQLite, MySQL, and PostgreSQL.
- **Runtime dependency loading** - The library uses [Libby](https://github.com/AlessioDP/libby) to load some dependencies at runtime.
- **Update checks and metrics** - Check for newer releases and enable bStats with a plugin ID.

## Project structure

| Module | Purpose |
| --- | --- |
| `api` | Interfaces, models, cache, database, scheduler, localization, and utility classes. |
| `bootstrap` | The Velocity plugin base class, config base, command base, services, and the shaded library jar. |

## Requirements

- A Velocity proxy server.
- Java 25 to build this project.
- The `api` module is compiled for Java 8, and the `bootstrap` module uses Java 25.

## Build from source

Clone the repository and build with the Gradle wrapper:

```bash
git clone https://github.com/TavstalDev/yggraLibVelocity.git
cd yggraLibVelocity
./gradlew build
```

The main library jar is created by the `bootstrap` module:

```bash
./gradlew :bootstrap:shadowJar
```

You can find it at:

```text
bootstrap/build/libs/yggraLib-velocity-0.1.0.jar
```

The build also creates source and Javadoc jars.

## Add the library to your plugin

### From JitPack

Add JitPack to your repositories and use the `bootstrap` artifact.

Gradle (Kotlin DSL):

```kotlin
repositories {
    mavenCentral()
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("com.velocitypowered:velocity-api:4.0.0-SNAPSHOT")
    annotationProcessor("com.velocitypowered:velocity-api:4.0.0-SNAPSHOT")

    implementation("com.github.TavstalDev:yggraLib-velocity:v0.1.0")
}
```

Gradle (Groovy DSL):

```groovy
repositories {
    mavenCentral()
    maven { url 'https://jitpack.io' }
}

dependencies {
    compileOnly 'com.velocitypowered:velocity-api:4.0.0-SNAPSHOT'
    annotationProcessor 'com.velocitypowered:velocity-api:4.0.0-SNAPSHOT'

    implementation 'com.github.TavstalDev:yggraLib-velocity:v0.1.0'
}
```

Maven:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.github.TavstalDev</groupId>
        <artifactId>yggraLib-velocity</artifactId>
        <version>v0.1.0</version>
    </dependency>
</dependencies>
```

> [!NOTE]
> Use the Velocity API version that matches your proxy setup.

### Local jar

If you build from source, you can add the jar as a local dependency:

```kotlin
dependencies {
    compileOnly(files("libs/yggraLib-velocity-0.1.0.jar"))
}
```

## Quick start

### 1. Create your plugin class

Extend `YggraPlugin` and add your Velocity plugin annotation. The base class handles common setup during proxy initialization and shutdown.

```java
package com.example.plugin;

import com.github.TavstalDev.yggraLib.bootstrap.YggraPlugin;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;

@Plugin(
        id = "exampleplugin",
        name = "ExamplePlugin",
        version = "1.0.0",
        authors = {"YourName"}
)
public class ExamplePlugin extends YggraPlugin<ExampleConfig> {

    @Override
    public String name() {
        return "ExamplePlugin";
    }

    @Override
    public String version() {
        return "1.0.0";
    }

    @Override
    public boolean onPrePluginEnable(ProxyInitializeEvent event) {
        _config = new ExampleConfig(this);
        _config.load();
        return true;
    }

    @Override
    public void onPluginEnable(ProxyInitializeEvent event) {
        logger().info("ExamplePlugin is ready.");
    }

    @Override
    public String downloadUrl() {
        // Return a JSON endpoint that contains a "tag_name" field.
        return "https://api.github.com/repos/you/your-plugin/releases/latest";
    }
}
```

If `onPrePluginEnable(...)` returns `false`, the plugin stops the normal setup.

### 2. Create a config class

Extend `YggraConfig` and define your default values in `loadDefaults()`.

```java
package com.example.plugin;

import com.github.TavstalDev.yggraLib.api.IYggraPlugin;
import com.github.TavstalDev.yggraLib.bootstrap.YggraConfig;

public class ExampleConfig extends YggraConfig {

    public ExampleConfig(IYggraPlugin plugin) {
        super(plugin, "config.yml");
    }

    @Override
    protected void loadDefaults() {
        resolveComment("general.prefix", "The prefix used in plugin messages.");
        resolve("general.prefix", "&8[&bExample&8] &7»");

        resolve("general.check-for-updates", true);
    }
}
```

### 3. Use a service

The base plugin registers common services for you. You can get them with `getService(...)` or `getRequiredService(...)`.

```java
IChatService chatService = getRequiredService(IChatService.class);
chatService.send(source, "&aHello from yggraLibVelocity!");
```

## Notes

- `YggraPlugin` loads some runtime libraries with Libby during startup. The proxy needs internet access on the first start, unless those libraries are already available.
- Registered cache, database, and boss bar services are cleaned up automatically when the proxy shuts down.
- The API and behavior may still change while the project is in early development.

## License

This project is licensed under the **MIT License**. See the [LICENSE](LICENSE) file for more details.

## Contact

For issues or feature requests, use the
[GitHub issue tracker](https://github.com/TavstalDev/yggraLibVelocity/issues).