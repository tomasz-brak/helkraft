package com.tomasz.helkraft.ui;

import static com.tomasz.helkraft.Helkraft.MODID;

import com.cleanroommc.modularui.factory.ClientGUI;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.widgets.layout.Column;

public class MainPanel extends ModularPanel {

    public MainPanel() {
        super("Helkraft");
    }

    public static ModularScreen createGui() {
        ModularPanel panel = new MainPanel().child(
            new InfiniteCanvas().sizeRel(.9f)
                .pos(0, 0)
                .addCanvasChild(
                    new GraphRenderer().size(200, 200)
                        .pos(0, 0))
        );
        panel.resizer()
            .heightRel(.9f);
        panel.resizer()
            .widthRel(.9f);
        return new ModularScreen(MODID, panel);
    }

    public void open() {
        ClientGUI.open(createGui());
    }
}
