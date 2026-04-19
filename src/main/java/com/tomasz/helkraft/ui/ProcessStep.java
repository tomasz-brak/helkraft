package com.tomasz.helkraft.ui;

import net.minecraft.item.ItemStack;

import com.cleanroommc.modularui.widgets.ItemDisplayWidget;
import com.cleanroommc.modularui.widgets.layout.Column;
import com.tomasz.helkraft.CraftingTree.Transformation;

public class ProcessStep extends Column {

    private final Transformation transformation;

    public ProcessStep(Transformation t, int runs) {
        super();
        this.transformation = t;
        int offset = 0;
        for (var stack : transformation.inputs) {
            var w = new ItemDisplayWidget();
            ItemStack copy = stack.copy();
            copy.stackSize *= runs;
            w.item(copy);
            w.pos(0, offset);
            this.child(w);
            offset += 20;
        }
        offset = 0;
        for (var stack : transformation.outputs) {
            var w = new ItemDisplayWidget();
            ItemStack copy = stack.copy();
            copy.stackSize *= runs;
            w.item(copy);
            w.pos(40, offset);
            this.child(w);
            offset += 20;
        }
    }
}
