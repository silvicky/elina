package io.silvicky.elina.common;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import com.mojang.brigadier.context.CommandContext;

import java.util.Collection;

public class Util
{
    public static <T> String collectionToString(Collection<T> list)
    {
        StringBuilder tot= new StringBuilder();
        boolean first=true;
        for(T t:list)
        {
            if(!first)tot.append(", ");
            first=false;
            tot.append(t.toString());
        }
        return tot.toString();
    }
    @SuppressWarnings("unchecked")
    public static ServerLevel suggestionLevel(MinecraftServer server, CommandContext<?> context, String argument)
    {
        ResourceKey<Level> key=(ResourceKey<Level>) context.getArgument(argument, ResourceKey.class);
        return key==null?null:server.getLevel(key);
    }
    public static final String OVERWORLD="overworld";
    public static final String NETHER="the_nether";
    public static final String END="the_end";
    public enum DimensionType
    {
        OVERWORLD_TYPE(OVERWORLD),
        NETHER_TYPE(NETHER),
        END_TYPE(END),
        SINGLET("");
        public final String name;
        DimensionType(String name){this.name=name;}
        public static DimensionType getDimensionType(String id)
        {
            if(id.endsWith(NETHER))return NETHER_TYPE;
            if(id.endsWith(END))return END_TYPE;
            if(id.endsWith(OVERWORLD))return OVERWORLD_TYPE;
            return SINGLET;
        }
        public static DimensionType getDimensionType(ServerLevel world)
        {
            return getDimensionType(world.dimension().identifier().getPath());
        }
    }
    public static Identifier getDimensionId(ServerLevel world, DimensionType type)
    {
        return getDimensionId(world.dimension().identifier(),type);
    }

    public static String getDimensionId(String id, DimensionType type)
    {
        if(id.endsWith(NETHER))return id.substring(0,id.length()- NETHER.length())+ type.name;
        if(id.endsWith(END))return id.substring(0,id.length()- END.length())+ type.name;
        if(id.endsWith(OVERWORLD))return id.substring(0,id.length()- OVERWORLD.length())+ type.name;
        return id;
    }
    public static Identifier getDimensionId(Identifier id, DimensionType type)
    {
        return Identifier.fromNamespaceAndPath(id.getNamespace(),getDimensionId(id.getPath(),type));
    }
    public static String getPlayerUuid(ServerPlayer player)
    {
        if(player==null)return "";
        return player.getStringUUID();
    }
}
