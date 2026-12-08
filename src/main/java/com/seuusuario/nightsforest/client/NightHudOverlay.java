package com.seuusuario.nightsforest.client;

import com.seuusuario.nightsforest.data.NightsData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** HUD: "Noite X / 99" no canto superior direito. */
public final class NightHudOverlay {

    public static final IGuiOverlay NIGHT_COUNTER = (gui, graphics, partialTick, width, height) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) {
            return;
        }
        Component text = ClientNightData.isCompleted()
                ? Component.translatable("hud.nightsforest.survived")
                : Component.translatable("hud.nightsforest.night", ClientNightData.getNights(), NightsData.MAX_NIGHTS);
        int x = width - mc.font.width(text) - 8;
        graphics.drawString(mc.font, text, x, 8, 0xFFFFD27F, true);
    };

    private NightHudOverlay() {}
}
