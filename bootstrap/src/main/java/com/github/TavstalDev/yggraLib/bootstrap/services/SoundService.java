package com.github.TavstalDev.yggraLib.bootstrap.services;

import com.github.TavstalDev.yggraLib.bootstrap.services.abstraction.ISoundService;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.sound.Sound;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Sound service for Velocity.
 * It creates and plays Adventure sounds.
 */
public class SoundService implements ISoundService {

    /** {@inheritDoc} */
    public Optional<Sound> get(@NotNull @KeyPattern String name, Sound.Source source, float volume, float pitch) {
        String key = name.toLowerCase(Locale.ROOT);
        try {
            if ("none".equalsIgnoreCase(key))
                return Optional.empty();

            Key finalKey = Key.key(name);
            return Optional.of(Sound.sound(finalKey, source, volume, pitch));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    /** {@inheritDoc} */
    public void play(Player player, Sound sound) {
        if (sound == null)
            return;
        player.playSound(sound);
    }

    /** {@inheritDoc} */
    public void play(List<Player> players, Sound sound) {
        if (sound == null)
            return;
        players.forEach(x -> x.playSound(sound));
    }

    /** {@inheritDoc} */
    public void stop(Player player, Sound sound) {
        if (sound == null)
            return;
        player.stopSound(sound);
    }

    /** {@inheritDoc} */
    public void stop(List<Player> players, Sound sound) {
        if (sound == null)
            return;
        players.forEach(x -> x.stopSound(sound));
    }
}
