package com.github.TavstalDev.yggraLib.bootstrap;

import com.github.TavstalDev.yggraLib.api.IYggraConfig;
import com.github.TavstalDev.yggraLib.api.IYggraPlugin;
import com.github.TavstalDev.yggraLib.api.utils.ListUtil;
import org.bspfsystems.yamlconfiguration.configuration.ConfigurationSection;
import org.bspfsystems.yamlconfiguration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Base configuration class for plugins that use YAML files.
 * <p>
 * This class handles loading, saving, and reading configuration values.
 */
public abstract class YggraConfig implements IYggraConfig {
    private final IYggraPlugin plugin;
    private final YamlConfiguration _yaml;
    private final File _file;

    /**
     * Creates a new configuration instance.
     * <p>
     * If the file does not exist, this constructor tries to create it.
     * It can copy a resource file or create a new file with default values.
     *
     * @param plugin the plugin that owns this configuration
     * @param relativePath the path of the configuration file relative to the plugin data folder
     * @param resourcePath an optional resource path hint, or {@code null} if not used
     */
    public YggraConfig(IYggraPlugin plugin, String relativePath, @Nullable String resourcePath) {
        this.plugin = plugin;
        Path filePath = Paths.get(plugin.dataFolder().getPath(), relativePath);
        _file = filePath.toFile();
        _yaml = new YamlConfiguration();
        if (!_file.exists()) {
            try {
                if (resourcePath != null) {
                    java.nio.file.Path resourceP = plugin.saveResource(resourcePath);
                    if (resourceP == null) {
                        if (!_file.isDirectory()) {
                            //noinspection ResultOfMethodCallIgnored
                            _file.getParentFile().mkdirs();
                        }
                        //noinspection ResultOfMethodCallIgnored
                        _file.createNewFile();
                        loadDefaults();
                        save();
                    }
                } else {
                    if (!_file.isDirectory()) {
                        //noinspection ResultOfMethodCallIgnored
                        _file.getParentFile().mkdirs();
                    }
                    //noinspection ResultOfMethodCallIgnored
                    _file.createNewFile();
                    loadDefaults();
                    save();
                }
            } catch (Exception ex) {
                plugin.logger().error("Could not create configuration file: " + filePath);
                plugin.logger().error(ex.getMessage());
            }
        }
        else
            load();
    }

    /**
     * Creates a new configuration instance without a resource path.
     *
     * @param plugin the plugin that owns this configuration
     * @param relativePath the path of the configuration file relative to the plugin data folder
     */
    public YggraConfig(IYggraPlugin plugin, String relativePath) {
        this(plugin, relativePath, null);
    }

    /**
     * Defines the default configuration values.
     * <p>
     * Implementations should use this method to set or resolve required values.
     */
    protected abstract void loadDefaults();

    /**
     * Loads the configuration file from disk and applies default values.
     * <p>
     * After loading, the configuration is saved to keep missing values in the file.
     */
    public void load() {
        try {
            _yaml.load(_file);
        } catch (Exception ex) {
            plugin.logger().error("Could not load configuration file: " + _file.getPath(), ex);
        }
        loadDefaults();
        save();
    }

    /**
     * Saves the current configuration values to disk.
     */
    public void save() {
        try {
            _yaml.save(_file);
        } catch (Exception ex) {
            plugin.logger().error("Could not save configuration file: " + _file.getPath(), ex);
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean exists(String path) {
        try {
            return _yaml.contains(path);
        } catch (Exception ignored) {
            return false;
        }
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable String getString(String path, @Nullable String def) {
        return _yaml.getString(path, def);
    }

    /** {@inheritDoc} */
    @Override
    public int getInt(String path, int def) {
       return _yaml.getInt(path, def);
    }

    /** {@inheritDoc} */
    @Override
    public boolean getBoolean(String path, boolean def) {
        return _yaml.getBoolean(path, def);
    }

    /** {@inheritDoc} */
    @Override
    public double getDouble(String path, double def) {
        return _yaml.getDouble(path, def);
    }

    /** {@inheritDoc} */
    @Override
    public long getLong(String path, long def) {
        return _yaml.getLong(path, def);
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable List<String> getStringList(String path) {
        return _yaml.getStringList(path);
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable List<Integer> getIntList(String path) {
        return _yaml.getIntList(path);
    }

    /** {@inheritDoc} */
    @Override
    public <T> T get(String path, T value) {
        try {
            @SuppressWarnings("unchecked") T local = (T) _yaml.get(path);
            if (local == null) {
                return value;
            }
            return local;
        } catch (Exception ignored) {
            return value;
        }
    }

    /** {@inheritDoc} */
    @Override
    public ConfigurationSection getConfigSection(String path) {
        return _yaml.getConfigurationSection(path);
    }

    /** {@inheritDoc} */
    @Override
    public void resolve(String path, Object value) {
        if (!_yaml.contains(path)) {
            _yaml.set(path, value);
        }
    }

    /** {@inheritDoc} */
    @Override
    public <T> T resolveGet(String path, T value) {
        try {
            @SuppressWarnings("unchecked") T local = (T) _yaml.get(path);
            if (local == null) {
                _yaml.set(path, value);
                return value;
            }
            return local;
        } catch (Exception ignored) {
            return value;
        }
    }

    /** {@inheritDoc} */
    @Override
    public void resolveComment(String path, String comment) {
        if (_yaml.getComments(path).isEmpty()) {
            List<String> c = new ArrayList<>();
            c.add(comment);
            _yaml.setComments(path, c);
        }
    }

    /** {@inheritDoc} */
    @Override
    public void resolveComments(String path, String... comments) {
        if (_yaml.getComments(path).isEmpty())
            _yaml.setComments(path, ListUtil.of(comments));
    }

    /** {@inheritDoc} */
    @Override
    public <T> void set(String path, T value) {
        _yaml.set(path, value);
    }

    /** {@inheritDoc} */
    @Override
    public void remove(String path) {
        _yaml.set(path, null);
    }
}
