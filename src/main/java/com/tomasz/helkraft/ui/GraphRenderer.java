package com.tomasz.helkraft.ui;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.cleanroommc.modularui.widgets.layout.Column;
import com.tomasz.helkraft.CraftingTree.RecipeGraph;
import com.tomasz.helkraft.CraftingTree.Sink;
import com.tomasz.helkraft.CraftingTree.SolveResult;
import com.tomasz.helkraft.CraftingTree.Source;
import com.tomasz.helkraft.CraftingTree.Transformation;

public class GraphRenderer extends Column {

    private RecipeGraph recipie;

    public GraphRenderer() {
        super();
        generateExampleGraph();
        SolveResult result = recipie.solve(new ItemStack(Blocks.torch, 1, 0), 4, false, 200);

        int xOffset = 0;
        for (Transformation t : recipie.getTransformations()) {
            if (t.runs > 0) {
                ProcessStep step = new ProcessStep(t, t.runs);
                step.pos(xOffset, 0);
                this.child(step);
                xOffset += 100;
            }
        }
    }

    public void generateExampleGraph() {
        RecipeGraph g = new RecipeGraph();
        g.addSource(new Source("forest", new ItemStack(Blocks.log, 1, 0), 100));
        g.addSource(new Source("mine", new ItemStack(Items.coal, 1, 0), 100));

        // Define transformations
        Transformation logToPlanks = new Transformation("log_to_planks").in(new ItemStack(Blocks.log, 1, 0))
            .out(new ItemStack(Blocks.planks, 4, 0));

        Transformation planksToSticks = new Transformation("planks_to_sticks").in(new ItemStack(Blocks.planks, 2, 0))
            .out(new ItemStack(Items.stick, 4, 0));

        Transformation torchRecipe = new Transformation("torch_recipe").in(new ItemStack(Items.stick, 1, 0))
            .in(new ItemStack(Items.coal, 1, 0))
            .out(new ItemStack(Blocks.torch, 4, 0));

        g.addTransformation(logToPlanks);
        g.addTransformation(planksToSticks);
        g.addTransformation(torchRecipe);
        g.addSink(new Sink("torch_sink", new ItemStack(Blocks.torch, 1, 0)));

        recipie = g;
    }
}
