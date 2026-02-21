package com.tomasz.helkraft;

import com.tomasz.helkraft.event.KeyInputHandler;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.EventBus;

public class ClientProxy extends CommonProxy {

    private static EventBus FMLEventBus = FMLCommonHandler.instance()
        .bus();

    // Override CommonProxy methods here, if you want a different behaviour on the client (e.g. registering renders).
    // Don't forget to call the super methods as well.
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        Keybind.init();
        FMLEventBus.register(new KeyInputHandler());

        super.init(event);
    }
}
