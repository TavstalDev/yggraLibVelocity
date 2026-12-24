package com.github.TavstalDev.yggraLib.api;

import org.bspfsystems.yamlconfiguration.configuration.ConfigurationSection;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Represents a simple configuration API for reading and writing values.
 * It is used to get values and to make sure default values or comments exist.
 */
public interface IYggraConfig {

    /**
     * Checks whether a value is stored at the given path.
     *
     * @param path the configuration path
     * @return {@code true} if a value exists at the path, {@code false} otherwise
     */
    boolean exists(String path);

    /**
     * Gets a string from the configuration.
     *
     * @param path the configuration path
     * @param def  the default value to return if the path is missing, may be {@code null}
     * @return the stored string, or the default value if nothing is found
     */
    @Nullable String getString(String path, @Nullable String def);

    /**
     * Gets an integer from the configuration.
     *
     * @param path the configuration path
     * @param def  the default value to return if the path is missing or not a number
     * @return the stored integer, or the default value if nothing is found
     */
    int getInt(String path, int def);

    /**
     * Gets a boolean from the configuration.
     *
     * @param path the configuration path
     * @param def  the default value to return if the path is missing or not a boolean
     * @return the stored boolean, or the default value if nothing is found
     */
    boolean getBoolean(String path, boolean def);

    /**
     * Gets a double from the configuration.
     *
     * @param path the configuration path
     * @param def  the default value to return if the path is missing or not a number
     * @return the stored double, or the default value if nothing is found
     */
    double getDouble(String path, double def);

    /**
     * Gets a long from the configuration.
     *
     * @param path the configuration path
     * @param def  the default value to return if the path is missing or not a number
     * @return the stored long, or the default value if nothing is found
     */
    long getLong(String path, long def);

    /**
     * Gets a list of strings from the configuration.
     *
     * @param path the configuration path
     * @return the stored strings, or an empty list if nothing is found
     */
    @Nullable List<String> getStringList(String path);

    /**
     * Gets a list of integers from the configuration.
     *
     * @param path the configuration path
     * @return the stored integers, or an empty list if nothing is found
     */
    @Nullable List<Integer> getIntList(String path);

    /**
     * Gets a value from the configuration.
     *
     * @param path  the configuration path
     * @param value the default value to return if the path is missing
     * @param <T>   the value type
     * @return the stored value, or the default value if nothing is found
     */
    <T> T get(String path, T value);

    /**
     * Gets a nested configuration section.
     *
     * @param path the configuration path
     * @return the section at the path, or {@code null} if the path is missing or not a section
     */
    ConfigurationSection getConfigSection(String path);

    /**
     * Sets a value in the configuration if it is missing or needs to be resolved.
     *
     * @param path  the configuration path
     * @param value the value to set
     */
    void resolve(String path, Object value);

    /**
     * Gets a value from the configuration and resolves a default value if needed.
     *
     * @param path  the configuration path
     * @param value the default value to use
     * @param <T>   the value type
     * @return the resolved or stored value
     */
    <T> T resolveGet(String path, T value);

    /**
     * Adds or updates a comment for a configuration path.
     *
     * @param path    the configuration path
     * @param comment the comment text
     */
    void resolveComment(String path, String comment);

    /**
     * Adds or updates multiple comments for a configuration path.
     *
     * @param path     the configuration path
     * @param comments the comment lines
     */
    void resolveComments(String path, String... comments);

    /**
     * Sets a value in the configuration, overwriting any existing value at the path.
     *
     * @param path  the configuration path
     * @param value the value to set
     * @param <T>   the value type
     */
    <T> void set(String path, T value);

    /**
     * Removes the value stored at the given path.
     * <p>
     * Does nothing if no value is stored at the path.
     *
     * @param path the configuration path
     */
    void remove(String path);
}
