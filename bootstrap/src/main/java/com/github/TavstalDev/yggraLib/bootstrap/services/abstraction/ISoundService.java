package com.github.TavstalDev.yggraLib.bootstrap.services.abstraction;

import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.sound.Sound;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * Provides methods to create and play sounds for players.
 */
public interface ISoundService {

    /**
     * Creates a sound from a sound key.
     *
     * @param name the sound key name
     * @param source the sound source
     * @param volume the sound volume
     * @param pitch the sound pitch
     * @return an optional with the sound, or empty if it could not be created
     */
    Optional<Sound> get(@NotNull @KeyPattern String name, Sound.Source source, float volume, float pitch);

    /**
     * Plays a sound for a player.
     *
     * @param player the player
     * @param sound  the sound to play
     */
    void play(Player player, Sound sound);

    /**
     * Plays a sound for multiple players.
     *
     * @param players the players
     * @param sound   the sound to play
     */
    void play(List<Player> players, Sound sound);

    /**
     * Stops a sound for a player.
     *
     * @param player the player
     * @param sound  the sound to stop
     */
    void stop(Player player, Sound sound);

    /**
     * Stops a sound for multiple players.
     *
     * @param players the players
     * @param sound   the sound to stop
     */
    void stop(List<Player> players, Sound sound);
}
