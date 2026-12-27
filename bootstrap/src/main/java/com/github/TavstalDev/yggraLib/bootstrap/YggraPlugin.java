package com.github.TavstalDev.yggraLib.bootstrap;

import com.github.TavstalDev.yggraLib.api.IYggraConfig;
import com.github.TavstalDev.yggraLib.api.IYggraPlugin;
import com.github.TavstalDev.yggraLib.api.cache.ICache;
import com.github.TavstalDev.yggraLib.api.database.IDatabase;
import com.github.TavstalDev.yggraLib.api.localization.ILanguageService;
import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.localization.TranslationService;
import com.github.TavstalDev.yggraLib.api.logger.YggraLogger;
import com.github.TavstalDev.yggraLib.api.scheduler.IScheduler;
import com.github.TavstalDev.yggraLib.bootstrap.models.LibraryInfo;
import com.github.TavstalDev.yggraLib.bootstrap.services.*;
import com.github.TavstalDev.yggraLib.bootstrap.services.abstraction.*;
import com.github.TavstalDev.yggraLib.bootstrap.utils.VersionUtils;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import net.byteflux.libby.Library;
import net.byteflux.libby.VelocityLibraryManager;
import org.bstats.velocity.Metrics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Base plugin class for plugins that use the Yggra library.
 * <p>
 * This class loads dependencies, prepares the platform implementation,
 * and provides common plugin features.
 *
 * @param <TConfig> the configuration type used by the plugin
 */
public abstract class YggraPlugin<TConfig extends IYggraConfig> implements IYggraPlugin {
    protected final ProxyServer proxyServer;

    @DataDirectory
    private final Path dataDirectory;

    private final Metrics.Factory metricsFactory;

    /**
     * Stores registered services by their class type.
     */
    protected final HashMap<Class<?>, Object> _serviceCollection = new HashMap<>();

    /**
     * The logger used by this plugin.
     */
    protected final YggraLogger logger;

    /**
     * The optional bStats plugin ID.
     */
    protected final @Nullable Integer pluginId;

    /**
     * The library manager used to load external dependencies at runtime.
     */
    protected VelocityLibraryManager<IYggraPlugin> libraryManager;

    private final Logger slf4Logger;
    private final String[] repositories;
    private final LibraryInfo[] libraries;

    /**
     * The plugin configuration instance.
     */
    protected TConfig config;

    /** {@inheritDoc} */
    @Override
    public TConfig config() { return config; }

    /** {@inheritDoc} */
    @Override
    public YggraLogger logger() {
        return logger;
    }


    /** {@inheritDoc} */
    @Override
    public @Nullable <T> T getService(Class<T> clazz) {
        Object obj = _serviceCollection.get(clazz);
        if (obj == null)
            return null;
        return clazz.cast(obj);
    }

    /** {@inheritDoc} */
    @Override
    public <T> T getRequiredService(Class<T> clazz) throws Exception {
        Object obj = _serviceCollection.get(clazz);
        if (obj == null)
            throw new Exception("Failed to get required service for: " + clazz.getName());

        return clazz.cast(obj);
    }

    /** {@inheritDoc} */
    @Override
    public File dataFolder() {
        return dataDirectory.toFile();
    }

    /** {@inheritDoc} */
    @Override
    public Object getProxyServer() {
        return proxyServer;
    }

    /**
     * Creates a new plugin instance and prepares runtime library loading.
     *
     * @param pluginId the optional bStats plugin ID
     * @param repositories additional Maven repositories to register, or {@code null}
     * @param libraries additional libraries to load, or {@code null}
     */
    public YggraPlugin(ProxyServer proxyServer, Logger slf4Logger, @DataDirectory Path dataDirectory,
                       Metrics.Factory metricsFactory, @Nullable Integer pluginId,
                       @Nullable String[] repositories, @Nullable LibraryInfo[] libraries) {
        this.proxyServer = proxyServer;
        this.slf4Logger = slf4Logger;
        this.dataDirectory = dataDirectory;
        this.metricsFactory = metricsFactory;
        this.pluginId = pluginId;
        this.repositories = repositories;
        this.libraries = libraries;
        logger = new YggraLogger(this);
    }

    /**
     * Creates a new plugin instance with additional libraries.
     *
     * @param pluginId the optional bStats plugin ID
     * @param libraries additional libraries to load, or {@code null}
     */
    @SuppressWarnings("unused")
    public YggraPlugin(ProxyServer proxyServer, Logger slfLogger, @DataDirectory Path dataDirectory,
                       Metrics.Factory metricsFactory, @Nullable Integer pluginId,
                       @Nullable LibraryInfo[] libraries) {
        this(proxyServer, slfLogger, dataDirectory, metricsFactory, pluginId, null, libraries);
    }

    /**
     * Creates a new plugin instance with an optional bStats plugin ID.
     *
     * @param pluginId the optional bStats plugin ID
     */
    @SuppressWarnings("unused")
    public YggraPlugin(ProxyServer proxyServer, Logger slfLogger, @DataDirectory Path dataDirectory,
                       Metrics.Factory metricsFactory, @Nullable Integer pluginId) {
        this(proxyServer, slfLogger, dataDirectory, metricsFactory, pluginId, null, null);
    }

    /**
     * Creates a new plugin instance with default settings.
     */
    public YggraPlugin(ProxyServer proxyServer, Logger slfLogger, @DataDirectory Path dataDirectory,
                       Metrics.Factory metricsFactory) {
        this(proxyServer, slfLogger, dataDirectory, metricsFactory,null, null);
    }

    /**
     * Loads the core libraries required by YggraLib.
     */
    protected void loadDependencies() {
        String self = YggraPlugin.class.getName();
        String root = self.substring(0, self.lastIndexOf(".bootstrap."));
        String dependencyShadeGroup = root + ".shadow";

        // org.yaml:snakeyaml
        libraryManager.loadLibrary(Library.builder()
                .groupId("org{}yaml")
                .artifactId("snakeyaml")
                .version("2.7")
                .relocate("org{}yaml", dependencyShadeGroup + ".yaml")
                .build());

        // com.github.ben-manes.caffeine - Required for caching
        libraryManager.loadLibrary(Library.builder()
                .groupId("com{}github{}ben-manes{}caffeine")
                .artifactId("caffeine")
                .version("2.9.3")
                .build());
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        libraryManager = new VelocityLibraryManager<>(slf4Logger, this.dataDirectory, proxyServer.getPluginManager(), this);
        libraryManager.addMavenCentral();
        libraryManager.addSonatype();
        libraryManager.addRepository("https://jitpack.io");
        if (repositories != null) {
            for (String repository : repositories) {
                if (repository == null || repository.isEmpty())
                    continue;

                libraryManager.addRepository(repository);
            }
        }
        if (libraries != null) {
            for (LibraryInfo library : libraries) {
                if (library == null)
                    continue;

                try {
                    Library.Builder builder = Library.builder()
                            .groupId(library.groupId)
                            .artifactId(library.artifactId)
                            .version(library.version);
                    if (library.relocationInfo != null) {
                        builder.relocate(library.relocationInfo.pattern, library.relocationInfo.relocatedPattern);
                    }
                    libraryManager.loadLibrary(builder.build());
                }
                catch (Exception ex) {
                    logger.error(String.format("Failed to load %s.%s v%s",
                            library.groupId,
                            library.artifactId,
                            library.version
                    ), ex);
                }
            }
        }

        loadDependencies();

        if (!onPrePluginEnable(event))
            return;
        String phase = "creating platform implementation";
        try {
            // Register services
            _serviceCollection.put(ILanguageService.class, new LanguageService(proxyServer));
            ITranslationService translationService = new TranslationService(this);
            _serviceCollection.put(ITranslationService.class, translationService);

            _serviceCollection.put(IActionBarService.class, new ActionBarService());
            _serviceCollection.put(IChatService.class, new ChatService(this, translationService));
            _serviceCollection.put(IBossBarService.class, new BossBarService());
            _serviceCollection.put(ITitleService.class, new TitleService());
            _serviceCollection.put(ISoundService.class, new SoundService());
            _serviceCollection.put(IScheduler.class, new SchedulerService(this, proxyServer));

            if (pluginId != null) {
                try {
                    metricsFactory.make(this, pluginId);
                }
                catch (Exception ex)
                {
                    logger.error("Failed to initialize metrics.", ex);
                }
            }
        }
        catch (Exception ex) {
            logger.error("Failed to initialize the plugin while " + phase + ".", ex);
            return;
        }
        onPluginEnable(event);
    }

    /**
     * Runs before the platform setup is completed.
     * <p>
     * Subclasses can override this method to add custom startup logic.
     */
    public boolean onPrePluginEnable(final ProxyInitializeEvent event) {
        // To be overridden by subclasses
        return true;
    }

    /**
     * Runs after the platform setup is completed successfully.
     * <p>
     * Subclasses can override this method to add custom startup logic.
     */
    public void onPluginEnable(final ProxyInitializeEvent event) {
        // To be overridden by subclasses
    }

    @Subscribe
    public void onProxyShutdown(ProxyShutdownEvent event) {
        onPrePluginDisable(event);
        ICache cache = getService(ICache.class);
        if (cache != null)
            cache.evictAll();

        IDatabase database = getService(IDatabase.class);
        if (database != null)
            database.unload();

        IBossBarService bossBar = getService(IBossBarService.class);
        if (bossBar != null)
            bossBar.clearAll();

        _serviceCollection.clear();
        onPluginDisable();
    }

    /**
     * Runs before registered services are cleaned up during plugin disable.
     * <p>
     * Subclasses can override this method to add custom shutdown logic.
     */
    public void onPrePluginDisable(final ProxyShutdownEvent event) {
        // To be overridden by subclasses
    }

    /**
     * Runs when the plugin is being disabled.
     * <p>
     * Subclasses can override this method to add custom shutdown logic.
     */
    public void onPluginDisable() {
        // To be overridden by subclasses
    }

    /** {@inheritDoc} */
    @Override
    public @NotNull String replacePlaceholders(@NotNull String message) {
        return message.replace("%prefix%", Objects.requireNonNull(config().get("general.prefix", "")));
    }

    /**
     * Checks whether the current plugin version is at least the latest available version.
     * <p>
     * The check is performed asynchronously using the configured download URL.
     *
     * @return a future that resolves to {@code true} if the plugin is up to date,
     * {@code false} if it is not, or {@code null} if the check fails
     */
    @Override
    public CompletableFuture<@Nullable Boolean> isUpToDate() {
        return CompletableFuture.supplyAsync(() -> {
            logger.debug("Checking for updates...");
            String downloadUrl = downloadUrl();
            URL url;
            try
            {
                url = new URL(downloadUrl);
            }
            catch (Exception ex) {
                logger.error("Failed to get downloadURL.", ex);
                return null;
            }

            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000); // 5 seconds timeout
                connection.setReadTimeout(5000);

                int responseCode = connection.getResponseCode();
                if (responseCode != 200) {
                    logger.error("Up to date check failed with " + responseCode + " status code.");
                    return null;
                }

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {

                    JsonElement jsonElement = new Gson().fromJson(reader, JsonElement.class);
                    if (jsonElement == null || !jsonElement.isJsonObject()) {
                        logger.warn("Unexpected response from " + downloadUrl);
                        return null;
                    }

                    JsonObject jsonObject = jsonElement.getAsJsonObject();
                    if (!jsonObject.has("tag_name") || jsonObject.get("tag_name").isJsonNull()) {
                        logger.warn("Response from " + downloadUrl + " has no tag_name.");
                        return null;
                    }

                    String latestVersion = jsonObject.get("tag_name").getAsString();
                    String currentVersion = version();
                    return !VersionUtils.isANewer(latestVersion, currentVersion);
                }
            }
            catch (Exception ex) {
                logger.error("Failed to send up to date check.", ex);
                return null;
            }
            finally {
                if (connection != null)
                    connection.disconnect();
            }
        });
    }

    /** {@inheritDoc} */
    public @Nullable Path saveResource(String name) {
        Path target = dataDirectory.resolve(name);
        if (Files.exists(target))
            return target;

        try (InputStream in = getClass().getClassLoader().getResourceAsStream(name)) {
            if (in == null) {
                throw new IllegalArgumentException("Missing resource: " + name);
            }
            Files.createDirectories(target.getParent());
            Files.copy(in, target);
            return target;
        } catch (IOException ex) {
            logger.error(String.format("Failed to get '%s' resource file.", name), ex);
            return null;
        }
    }
}
