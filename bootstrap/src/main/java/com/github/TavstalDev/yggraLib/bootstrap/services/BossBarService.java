package com.github.TavstalDev.yggraLib.bootstrap.services;

import com.github.TavstalDev.yggraLib.bootstrap.services.abstraction.IBossBarService;
import com.github.TavstalDev.yggraLib.bootstrap.utils.AdventureUtils;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;

import java.util.HashMap;
import java.util.List;

/**
 * Boss bar service for Velocity.
 * It creates, shows, updates, and hides Adventure boss bars.
 */
public class BossBarService implements IBossBarService {
    /** Bars managed by this implementation, keyed by caller-chosen identifier. */
    private final HashMap<String, BossBar> bossBars = new HashMap<>();

    /** {@inheritDoc} */
    @Override
    public void hideAll() {
        for (net.kyori.adventure.bossbar.BossBar bossBar : bossBars.values()) {
            bossBar.viewers().forEach(x -> {
                if (x instanceof Audience)
                    bossBar.removeViewer((Audience)x);
            });
        }
    }

    /** {@inheritDoc} */
    @Override
    public void clearAll() {
        hideAll();
        bossBars.clear();
    }

    /** {@inheritDoc} */
    @Override
    public void showFor(String id, Player player) {
        net.kyori.adventure.bossbar.BossBar bossBar = ensureExists(id);
        player.showBossBar(bossBar);
    }

    /** {@inheritDoc} */
    @Override
    public void showFor(String id, List<Player> players) {
        for (Player player : players)
            showFor(id, player);
    }

    /** {@inheritDoc} */
    @Override
    public void hideFor(String id, Player player) {
        net.kyori.adventure.bossbar.BossBar bossBar = ensureExists(id);
        player.hideBossBar(bossBar);
    }

    /** {@inheritDoc} */
    @Override
    public void hideFor(String id, List<Player> players) {
        for (Player player : players)
            hideFor(id, player);
    }

    /** {@inheritDoc} */
    @Override
    public void updateProgress(String id, float progress) {
        net.kyori.adventure.bossbar.BossBar bossBar = ensureExists(id);
        bossBar.progress(progress);
    }

    /** {@inheritDoc} */
    @Override
    public void updateTitle(String id, String title) {
        net.kyori.adventure.bossbar.BossBar bossBar = ensureExists(id);
        bossBar.name(AdventureUtils.parse(title, true));
    }

    /**
     * Returns the bar for the given identifier, creating a default blue bar with full
     * progress if it does not exist yet.
     *
     * @param id the bar identifier
     * @return the existing or newly created bar
     */
    private net.kyori.adventure.bossbar.BossBar ensureExists(String id) {
        if (!bossBars.containsKey(id)) {
            net.kyori.adventure.bossbar.BossBar bossBar = net.kyori.adventure.bossbar.BossBar.bossBar(
                    Component.text(""),
                    1.0f,
                    net.kyori.adventure.bossbar.BossBar.Color.BLUE,
                    net.kyori.adventure.bossbar.BossBar.Overlay.PROGRESS
            );
            bossBars.put(id, bossBar);
            return bossBar;
        }
        return bossBars.get(id);
    }
}
