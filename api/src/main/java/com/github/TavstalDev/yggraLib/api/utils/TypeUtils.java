package com.github.TavstalDev.yggraLib.api.utils;

import com.github.TavstalDev.yggraLib.api.logger.YggraLogger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Utility methods for safe type casting and conversion.
 */
@SuppressWarnings("unused")
public final class TypeUtils {

    /**
     * Tries to cast an object to the given class.
     *
     * @param obj            the object to cast
     * @param targetClass    the target class
     * @param optionalLogger an optional logger for warnings or errors
     * @param <T>            the target type
     * @return the cast object, or {@code null} if the cast fails
     */
    public static <T> @Nullable T cast(@NotNull Object obj, @NotNull Class<T> targetClass, @Nullable YggraLogger optionalLogger) {
        boolean hasLogger = optionalLogger != null;

        try {
            if (targetClass.isInstance(obj)) {
                return targetClass.cast(obj);
            } else {
                if (hasLogger) {
                    optionalLogger.error(String.format("Cannot cast object of type %s to %s",
                            obj.getClass().getName(),
                            targetClass.getName()
                    ));
                }
                return null; // returning null to indicate failure
            }
        } catch (Exception ex) {
            if (hasLogger) {
                optionalLogger.error(String.format("Error casting object: %s", ex.getMessage()));
            }
            return null; // returning null to indicate failure
        }
    }

    /**
     * Tries to cast an object to a list.
     *
     * @param obj            the object to cast
     * @param optionalLogger an optional logger for warnings or errors
     * @param <T>            the list element type
     * @return the typed list, or {@code null} if the cast fails
     */
    public static <T> @Nullable List<T> castAsList(@NotNull Object obj, @Nullable YggraLogger optionalLogger) {
        boolean hasLogger = optionalLogger != null;
        if (!(obj instanceof List<?>)) {
            if (hasLogger) {
                optionalLogger.warn("Expected List, but found: " + obj.getClass().getName());
            }
            return null; // returning null to indicate failure
        }
        List<?> rawList = (List<?>)obj;
        List<T> resultList = new ArrayList<>();
        try {
            for (Object item : rawList) {
                if (item == null) {
                    if (hasLogger) {
                        optionalLogger.warn("Found null item in list, skipping.");
                    }
                    continue; // skip null items
                }
                @SuppressWarnings("unchecked")
                T typedItem = (T) item; // Potential for inner warning
                resultList.add(typedItem);
            }
        } catch (Exception ex) {
            if (hasLogger) {
                optionalLogger.error(String.format("Error casting object to List<T>: %s", ex.getMessage()));
            }
            return null;
        }
        return resultList;
    }

    /**
     * Tries to cast an object to a map.
     *
     * @param obj            the object to cast
     * @param optionalLogger an optional logger for warnings or errors
     * @param <K>            the key type
     * @param <V>            the value type
     * @return the typed map, or {@code null} if the cast fails
     */
    public static <K, V> @Nullable Map<K, V> castAsMap(@NotNull Object obj, @Nullable YggraLogger optionalLogger) {
        boolean hasLogger = optionalLogger != null;

        if (!(obj instanceof Map<?, ?>)) {
            if (hasLogger) {
                optionalLogger.warn("Expected Map, but found: " + obj.getClass().getName());
            }
            return null; // returning null to indicate failure
        }

        Map<?, ?> rawMap = (Map<?, ?>)obj;
        try {
            @SuppressWarnings("unchecked")
            Map<K, V> typedMap = (Map<K, V>) rawMap; // Potential for inner warning
            return typedMap;
        } catch (Exception ex) {
            if (hasLogger) {
                optionalLogger.error(String.format("Error casting object to Map<K, V>: %s", ex.getMessage()));
            }
            return null; // returning null to indicate failure
        }
    }

    /**
     * Tries to cast an object to a list of maps.
     *
     * @param obj            the object to cast
     * @param optionalLogger an optional logger for warnings or errors
     * @param <K>            the key type
     * @param <V>            the value type
     * @return the typed list of maps, or {@code null} if the cast fails
     */
    public static <K, V> @Nullable List<Map<K, V>> castAsListOfMaps(@NotNull Object obj, @Nullable YggraLogger optionalLogger) {
        boolean hasLogger = optionalLogger != null;

        if (!(obj instanceof List<?>)) {
            if (hasLogger) {
                optionalLogger.warn("Expected List, but found: " + obj.getClass().getName());
            }
            return null; // returning null to indicate failure
        }
        List<?> rawList = (List<?>)obj;
        List<Map<K, V>> resultList = new ArrayList<>();
        for (Object item : rawList) {
            if (item == null) {
                if (hasLogger) {
                    optionalLogger.warn("Found null item in list, skipping.");
                }
                continue; // skip null items
            }

            if (item instanceof Map<?, ?>) {
                @SuppressWarnings("unchecked")
                Map<K, V> typedMap = (Map<K, V>) item; // Potential for inner warning
                resultList.add(typedMap);
            } else {
                if (hasLogger) {
                    optionalLogger.warn("Expected Map in list, but found: " + item.getClass().getName());
                }
            }
        }
        return resultList;
    }
}