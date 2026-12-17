package io.silvicky.elina.tabtps;

import me.lucko.fabric.api.permissions.v0.Permissions;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.kyori.adventure.text.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.tabtps.common.AbstractUser;

@NullMarked
public final class ElinaUser extends AbstractUser<ServerPlayer>
{
    private final ElinaTabTPSPlatform platform;

    private ElinaUser(ElinaTabTPSPlatform platform, ServerPlayer player)
    {
        super(platform.tabTPS(), player, player.getUUID());
        this.platform = platform;
    }

    public static ElinaUser from(ElinaTabTPSPlatform platform, ServerPlayer player)
    {
        return new ElinaUser(platform, player);
    }

    @Override
    public Component displayName()
    {
        return MinecraftServerAudiences.of(this.base().level().getServer()).asAdventure(this.base().getDisplayName());
    }

    @Override
    public boolean online()
    {
        return this.platform.server().getPlayerList().getPlayer(this.uuid()) == this.base();
    }

    @Override
    public int ping()
    {
        return this.base().connection.latency();
    }

    @Override
    public boolean hasPermission(String permissionString)
    {
        return Permissions.check(this.base(), permissionString, this.base().level().getServer().operatorUserPermissions().level());
    }

    @Override
    public Audience audience()
    {
        return this.base();
    }
}
