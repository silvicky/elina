package io.silvicky.elina.tabtps;

import io.silvicky.elina.Elina;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import xyz.jpenilla.tabtps.common.TabTPS;
import xyz.jpenilla.tabtps.common.TabTPSPlatform;
import xyz.jpenilla.tabtps.common.command.commands.TickInfoCommand;
import xyz.jpenilla.tabtps.common.service.TickTimeService;
import xyz.jpenilla.tabtps.common.util.Constants;
import xyz.jpenilla.tabtps.common.util.UpdateChecker;
import xyz.jpenilla.tabtps.fabric.command.FabricTickInfoCommandFormatter;

/**
 * Elina glue for the bundled TabTPS copy.
 */
public final class ElinaTabTPSPlatform implements TabTPSPlatform<ServerPlayer, ElinaUser>
{
    private static ElinaTabTPSPlatform instance;

    private final Path configDirectory = FabricLoader.getInstance().getConfigDir().resolve("TabTPS");
    private final ElinaUserService userService;
    private final TabTPS tabTPS;
    private MinecraftServer server;

    private ElinaTabTPSPlatform()
    {
        try
        {
            Files.createDirectories(this.configDirectory);
        }
        catch (IOException ex)
        {
            throw new UncheckedIOException("Failed to create TabTPS config directory", ex);
        }
        this.userService = new ElinaUserService(this);
        this.tabTPS = new TabTPS(this);
        TickInfoCommand.withFormatter(this.tabTPS, this.tabTPS.commands(), new FabricTickInfoCommandFormatter(this::server)).register();
    }

    public static void initialize()
    {
        if (instance != null)
        {
            throw new IllegalStateException("Cannot create a second instance of " + ElinaTabTPSPlatform.class.getName());
        }
        final ElinaTabTPSPlatform platform = new ElinaTabTPSPlatform();
        instance = platform;

        ServerLifecycleEvents.SERVER_STARTED.register(minecraftServer -> {
            platform.server = minecraftServer;
            if (platform.tabTPS.configManager().pluginSettings().updateChecker())
            {
                CompletableFuture.runAsync(() -> UpdateChecker.checkVersion(Constants.TABTPS_VERSION).forEach(Elina.LOGGER::info));
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(minecraftServer -> {
            if (minecraftServer.isDedicatedServer())
            {
                platform.tabTPS.shutdown();
            }
            else
            {
                platform.userService.flush();
            }
            platform.server = null;
        });

        Elina.LOGGER.info("Done initializing TabTPS.");
    }

    public static ElinaTabTPSPlatform get()
    {
        return Objects.requireNonNull(instance, "TabTPS module is not initialized");
    }

    public static void shutdownClient()
    {
        if (instance != null)
        {
            instance.tabTPS.shutdown();
        }
    }

    public MinecraftServer server()
    {
        return Objects.requireNonNull(this.server, "server is null");
    }

    @Override
    public ElinaUserService userService()
    {
        return this.userService;
    }

    @Override
    public Path dataDirectory()
    {
        return this.configDirectory;
    }

    @Override
    public TabTPS tabTPS()
    {
        return this.tabTPS;
    }

    @Override
    public TickTimeService tickTimeService()
    {
        return (TickTimeService)this.server();
    }

    @Override
    public int maxPlayers()
    {
        return this.server().getMaxPlayers();
    }

    @Override
    public void shutdown()
    {
    }

    @Override
    public void onReload()
    {
        this.server().getPlayerList().getPlayers().forEach(player ->
                this.server().getCommands().sendCommands(player));
    }

    @Override
    public Logger logger()
    {
        return Elina.LOGGER;
    }
}
