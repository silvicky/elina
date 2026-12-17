package io.silvicky.elina.flybreak;

import io.netty.buffer.ByteBuf;
import io.silvicky.elina.Elina;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import static io.silvicky.elina.StateSaver.getServerState;

public final class FlyBreakSync
{
    public static final CustomPacketPayload.Type<Payload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(Elina.MOD_ID, "flybreak_sync"));
    public static final StreamCodec<ByteBuf, Payload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, Payload::enabled, Payload::new);
    public static volatile boolean clientEnabled = false;

    public record Payload(boolean enabled) implements CustomPacketPayload
    {
        @Override
        public Type<? extends CustomPacketPayload> type()
        {
            return TYPE;
        }
    }

    private FlyBreakSync()
    {
    }

    public static void register()
    {
        PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                sender.sendPacket(new Payload(getServerState(server).flyBreak)));
    }

    public static void broadcast(MinecraftServer server, boolean enabled)
    {
        Payload payload = new Payload(enabled);
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (ServerPlayNetworking.canSend(player, TYPE))
            {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }
}
