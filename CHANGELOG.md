# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.1.0]

### Added

- Initial release of **yggraLibVelocity**, a shared library for Velocity plugins.
- **Plugin base**
  - `YggraPlugin` base class with startup and shutdown hooks (`onPrePluginEnable`, `onPluginEnable`, `onPrePluginDisable`, `onPluginDisable`).
  - Simple service container for registering and getting plugin services.
  - Built-in logger support.
  - Automatic cleanup for registered cache, database, and boss bar services on shutdown.
- **Configuration**
  - `YggraConfig` base class for YAML configuration files.
  - Easy loading and saving of config files.
  - Helper methods for default values and config comments (`resolve`, `resolveGet`, `resolveComment`, `resolveComments`).
- **Localization**
  - Language and translation services for plugin messages.
  - Support for translated chat messages and message lists.
- **Commands**
  - `YggraCommand` and `ICommand` base for Velocity commands.
  - Support for aliases, permissions, subcommands, and syntax text.
  - Built-in paginated help output.
- **Services**
  - Chat service with Adventure message support.
  - Action bar, boss bar, title, and sound services.
  - Scheduler service for async tasks (run now, later, or repeatedly).
- **Data and storage**
  - Cache API with memory and Redis implementations.
  - Database API and repository helpers for SQLite, MySQL, and PostgreSQL.
- **Utilities and integrations**
  - Common utility classes for arguments, maps, lists, I/O, and type conversion.
  - Runtime dependency loading with Libby.
  - bStats metrics support.
  - GitHub-based update check using the latest release `tag_name`.
