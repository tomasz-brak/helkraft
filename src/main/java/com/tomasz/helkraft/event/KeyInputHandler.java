package com.tomasz.helkraft.event;

import net.minecraft.client.Minecraft;

import com.tomasz.helkraft.Keybind;
import com.tomasz.helkraft.ui.MainPanel;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class KeyInputHandler {

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        // Ensure we are in the "START" phase of the tick and a player exists
        if (event.phase == TickEvent.Phase.START && Minecraft.getMinecraft().thePlayer != null) {
            // Check if our key was pressed
            if (Keybind.keyOpen.isPressed()) {
                MainPanel panel = new MainPanel();
                panel.open();
            }
        }
    }
}
