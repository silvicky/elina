package io.silvicky.elina.tabtps;

import me.lucko.fabric.api.permissions.v0.Permissions;
import net.kyori.adventure.audience.Audience;
import net.minecraft.commands.CommandSourceStack;
import org.jspecify.annotations.NullMarked;
import xyz.jpenilla.tabtps.common.command.ConsoleCommander;

@NullMarked
public record ElinaConsoleCommander(CommandSourceStack commandSourceStack) implements ConsoleCommander
{
    @Override
    public boolean hasPermission(String permissionString)
    {
        return Permissions.check(this.commandSourceStack, permissionString, this.commandSourceStack.getServer().operatorUserPermissions().level());
    }

    @Override
    public Audience audience()
    {
        return this.commandSourceStack;
    }
}
