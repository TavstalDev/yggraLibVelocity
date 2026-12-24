package com.github.TavstalDev.yggraLib.bootstrap.services.abstraction;

import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.sound.Sound;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * Provides methods to resolve and play sounds for players or locations.
 */
public interface ISoundService {

    /**
     * Resolves a Bukkit sound by name.
     *
     * @param name the sound name
     * @param source the source of the sound
     * @param volume the volume of the sound
     * @param pitch the pitch of the sound
     * @return an optional containing the sound if found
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
