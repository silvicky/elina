package io.silvicky.elina.client;

import io.silvicky.elina.flybreak.FlyBreakSync;
import io.silvicky.elina.tabtps.ElinaTabTPSPlatform;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class ElinaClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        ClientPlayNetworking.registerGlobalReceiver(FlyBreakSync.TYPE, (payload, _) ->
                FlyBreakSync.clientEnabled = payload.enabled());
        Thread thread = new Thread(ElinaTabTPSPlatform::shutdownClient, "Elina-TabTPS-Client-Shutdown-Thread");
        Runtime.getRuntime().addShutdownHook(thread);
    }
}
