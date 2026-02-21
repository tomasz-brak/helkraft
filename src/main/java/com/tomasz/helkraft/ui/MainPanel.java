package com.tomasz.helkraft.ui;

import static com.tomasz.helkraft.Helkraft.MODID;

import com.cleanroommc.modularui.factory.ClientGUI;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;

import java.util.Arrays;
import java.util.HashSet;

public class MainPanel extends ModularPanel {

    public MainPanel() {
        super("Helkraft");
    }

    public static ModularScreen createGui() {
        ModularPanel panel = new MainPanel()
            .child(new Tabs(new HashSet<>(Arrays.asList("a", "b", "c", "d", "e", "f", "very very long pice of text that is long"))).sizeRel(1f));
        return new ModularScreen(MODID, panel);
    }

    public void open() {
        ClientGUI.open(createGui());
    }
}
