package com.tomasz.helkraft.ui;

import static com.tomasz.helkraft.Helkraft.LOG;
import static com.tomasz.helkraft.Helkraft.MODID;
import static com.tomasz.helkraft.ui.NEIRecipie.getRecipeHandlerFor;

import codechicken.nei.recipe.GuiCraftingRecipe;
import com.cleanroommc.modularui.factory.ClientGUI;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class MainPanel extends ModularPanel {

    public MainPanel() {
        super("Helkraft");
    }

    public static ModularScreen createGui() {
        ModularPanel panel = new MainPanel().child(
            new InfiniteCanvas().sizeRel(.3f)
                .pos(0, 0)
//                .addCanvasChild(
//                    new GraphRenderer().size(200, 200)
//                        .pos(0, 0))
                .addCanvasChild(new ButtonWidget<>().onMousePressed(mouseButton -> {
                    LOG.info("Clicked");
                    GuiCraftingRecipe.openRecipeGui("item", new ItemStack(Items.fire_charge));
                    return true;
                }))
                .addCanvasChild(new NEIRecipie(getRecipeHandlerFor(new ItemStack(Items.stick))))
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
