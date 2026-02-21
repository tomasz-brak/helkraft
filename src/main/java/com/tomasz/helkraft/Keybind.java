package com.tomasz.helkraft;

import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.client.registry.ClientRegistry;

public class Keybind {

    public static KeyBinding keyOpen;

    public static void init() {
        keyOpen = new KeyBinding("key.label.open", Keyboard.KEY_O, "key.categories.helkraft");

        ClientRegistry.registerKeyBinding(keyOpen);
    }
}
