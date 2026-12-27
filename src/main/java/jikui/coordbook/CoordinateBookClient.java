package jikui.coordbook;

import jikui.coordbook.net.TeamSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

/** Client entry point: pause-menu button plus the receiver that keeps the team board up to date. */
public class CoordinateBookClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientTeamCache.loadFromDisk();

        ClientPlayNetworking.registerGlobalReceiver(TeamSyncPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientTeamCache.replace(payload.blob())));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof PauseScreen) {
                Button entry = Button.builder(
                        Component.translatable("coordbook.pause_button"),
                        b -> client.setScreenAndShow(new CoordBookScreen()))
                        .bounds(6, scaledHeight - 26, 120, 20)
                        .build();
                Screens.getWidgets(screen).add(entry);
            }
        });
    }
}
