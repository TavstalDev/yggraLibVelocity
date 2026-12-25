package com.github.TavstalDev.yggraLib.bootstrap.services;

import com.github.TavstalDev.yggraLib.api.localization.ILanguageService;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Language service for Velocity.
 * It returns the player's language based on Velocity locale data.
 */
public class LanguageService implements ILanguageService {
    private final ProxyServer proxy;

    /**
     * Creates a new language service.
     *
     * @param proxy the Velocity proxy server
     */
    public LanguageService(ProxyServer proxy) {
        this.proxy = proxy;
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable String getLocale(UUID playerId) {
        Optional<Player> player = proxy.getPlayer(playerId);
        if (player.isEmpty())
            return null;
        Locale locale = player.get().getEffectiveLocale();
        if (locale == null)
            return null;
        return locale.getISO3Language();
    }
}
