package dev.carrionwake;

import net.minecraft.client.Minecraft;

/** Whether the player hid the HUD with F1, which also hides entity name tags. */
final class ClientHud {
    private ClientHud() {
    }

    static boolean hidden(Minecraft client) {
        //? if >=26.1 {
        /*return client.gui.hud.isHidden();
        *///?} else {
        return client.options.hideGui;
        //?}
    }
}
