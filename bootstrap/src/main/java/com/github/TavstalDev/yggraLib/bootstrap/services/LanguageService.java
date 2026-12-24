package com.github.TavstalDev.yggraLib.bootstrap.services;

import com.github.TavstalDev.yggraLib.api.localization.ILanguageService;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/** {@inheritDoc} */
public class LanguageService implements ILanguageService {
    private final ProxyServer proxy;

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
