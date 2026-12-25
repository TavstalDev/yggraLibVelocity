package com.github.TavstalDev.yggraLib.bootstrap.services;

import com.github.TavstalDev.yggraLib.api.utils.ArgumentUtils;
import com.github.TavstalDev.yggraLib.bootstrap.services.abstraction.ITitleService;
import com.github.TavstalDev.yggraLib.bootstrap.utils.AdventureUtils;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Title service for Velocity.
 * It shows title and subtitle messages to players.
 */
public class TitleService implements ITitleService {
    private static final net.kyori.adventure.title.Title.Times defaultTimes = net.kyori.adventure.title.Title.Times.times(
            Duration.ofMillis(500),   // Fade In: 0.5 seconds
            Duration.ofSeconds(2),    // Stay: 2 seconds
            Duration.ofSeconds(1)     // Fade Out: 1 second
    );

    /** {@inheritDoc} */
    @Override
    public void send(@NotNull Player player, @NotNull String title, @NotNull String subTitle) {
        send(player, title, subTitle, new HashMap<>(), defaultTimes);
    }

    /** {@inheritDoc} */
    @Override
    public void send(@NotNull Player player, @NotNull String title, @NotNull String subTitle, @NotNull Map<String, Object> arguments) {
        send(player, title, subTitle, arguments, defaultTimes);
    }

    /** {@inheritDoc} */
    @Override
    public void send(@NotNull Player player, @NotNull String title, @NotNull String subTitle, @NotNull net.kyori.adventure.title.Title.Times times) {
        send(player, title, subTitle, new HashMap<>(), times);
    }

    /** {@inheritDoc} */
    @Override
    public void send(@NotNull Player player, @NotNull String title, @NotNull String subTitle, @NotNull Map<String, Object> arguments, @NotNull net.kyori.adventure.title.Title.Times times) {
        String t = ArgumentUtils.apply(title, arguments);
        String s = ArgumentUtils.apply(subTitle, arguments);
        send(player, AdventureUtils.parse(t), AdventureUtils.parse(s), times);
    }

    /** {@inheritDoc} */
    @Override
    public void send(@NotNull Player player, @NotNull Component title, @NotNull Component subTitle) {
        send(player, title, subTitle, defaultTimes);
    }

    /** {@inheritDoc} */
    @Override
    public void send(@NotNull Player player, @NotNull Component title, @NotNull Component subTitle, @NotNull net.kyori.adventure.title.Title.Times times) {
        int fadeIn = Math.round((float) times.fadeIn().toMillis() / 50);
        int stay = Math.round((float) times.stay().toMillis() / 50);
        int fadeOut = Math.round((float) times.fadeOut().toMillis() / 50);
        player.showTitle(Title.title(title, subTitle, fadeIn, stay, fadeOut));
    }
}
