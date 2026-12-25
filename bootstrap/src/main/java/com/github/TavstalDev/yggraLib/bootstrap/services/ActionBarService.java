package com.github.TavstalDev.yggraLib.bootstrap.services;

import com.github.TavstalDev.yggraLib.bootstrap.services.abstraction.IActionBarService;
import com.github.TavstalDev.yggraLib.bootstrap.utils.AdventureUtils;
import com.github.TavstalDev.yggraLib.api.utils.ArgumentUtils;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * Action bar service for Velocity.
 * It sends action bar messages to players.
 */
public class ActionBarService implements IActionBarService {
    /** {@inheritDoc} */
    @Override
    public void send(@NotNull Player player, @NotNull Component component) {
        player.sendActionBar(component);
    }

    /** {@inheritDoc} */
    @Override
    public void send(@NotNull Player player, @NotNull String message) {
        send(player, message, new HashMap<>());
    }

    /** {@inheritDoc} */
    @Override
    public void send(@NotNull Player player, @NotNull String message, @NotNull Map<String, Object> parameters) {
        String msg = ArgumentUtils.apply(message, parameters);
        Component component = AdventureUtils.parse(msg);
        send(player, component);
    }
}
