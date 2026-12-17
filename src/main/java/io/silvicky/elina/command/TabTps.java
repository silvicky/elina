package io.silvicky.elina.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.silvicky.elina.tabtps.ElinaTabTPSPlatform;
import io.silvicky.elina.tabtps.FabricCommandAdapter;
import net.minecraft.commands.CommandSourceStack;

import java.util.List;

public class TabTps
{
    public static List<LiteralArgumentBuilder<CommandSourceStack>> argumentBuilders()
    {
        ElinaTabTPSPlatform platform = ElinaTabTPSPlatform.get();
        return FabricCommandAdapter.buildRoots(platform.tabTPS().commands().roots(), platform.userService()::user);
    }
}
