package io.silvicky.elina.tabtps;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import xyz.jpenilla.tabtps.common.service.UserService;

public final class ElinaUserService extends UserService<ServerPlayer, ElinaUser>
{
    private final ElinaTabTPSPlatform platform;

    public ElinaUserService(ElinaTabTPSPlatform platform)
    {
        super(platform);
        this.platform = platform;
    }

    @Override
    protected UUID uuid(ServerPlayer base)
    {
        return base.getUUID();
    }

    @Override
    protected ElinaUser create(ServerPlayer base)
    {
        return ElinaUser.from(this.platform, base);
    }

    @Override
    protected Collection<ServerPlayer> platformPlayers()
    {
        return Collections.unmodifiableCollection(this.platform.server().getPlayerList().getPlayers());
    }
}
