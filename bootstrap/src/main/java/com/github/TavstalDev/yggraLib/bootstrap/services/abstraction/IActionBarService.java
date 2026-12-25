package com.github.TavstalDev.yggraLib.bootstrap.services.abstraction;

import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Map;


/**
 * Provides methods to send action bar messages to players.
 */
@SuppressWarnings("unused")
public interface IActionBarService {

    /**
     * Sends a pre-built Adventure component to the player's action bar.
     *
     * @param player    the player who should receive the message; must not be {@code null}
     * @param component the component to display; must not be {@code null}
     */
    void send(@NotNull Player player, @NotNull Component component);

    /**
     * Sends a formatted message to the player's action bar without any placeholders.
     *
     * @param player  the player who should receive the message; must not be {@code null}
     * @param message the message to display; must not be {@code null}
     */
    void send(@NotNull Player player, @NotNull String message);

    /**
     * Sends a formatted message to the player's action bar, replacing the supplied placeholders.
     *
     * @param player     the player who should receive the message; must not be {@code null}
     * @param message    the message template to display; must not be {@code null}
     * @param parameters placeholder names mapped to their replacement values; must not be {@code null}
     */
    void send(@NotNull Player player, @NotNull String message, @NotNull Map<String, Object> parameters);
}
