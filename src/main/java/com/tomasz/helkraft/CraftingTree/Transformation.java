package com.tomasz.helkraft.CraftingTree;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

public class Transformation {

    public final String name;
    public final List<ItemStack> inputs = new ArrayList<ItemStack>();
    public final List<ItemStack> outputs = new ArrayList<ItemStack>();
    public int runs = 0;

    public Transformation(String name) {
        this.name = name;
    }

    public Transformation in(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) throw new IllegalArgumentException("input amount must be > 0");
        inputs.add(stack);
        return this;
    }

    public Transformation out(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) throw new IllegalArgumentException("output amount must be > 0");
        outputs.add(stack);
        return this;
    }

    public int maxRunnable(RecipeGraph graph) {
        int m = Integer.MAX_VALUE;
        for (ItemStack in : inputs) {
            int have = graph.getInventory(in);
            int can = have / in.stackSize;
            if (can < m) m = can;
        }
        return m == Integer.MAX_VALUE ? 0 : m;
    }

    public int run(RecipeGraph graph, int desiredBatches) {
        if (desiredBatches <= 0) return 0;
        int can = maxRunnable(graph);
        int doBatches = Math.min(can, desiredBatches);
        if (doBatches <= 0) return 0;

        for (ItemStack in : inputs) {
            graph.removeFromInventory(RecipeGraph.ItemKey.of(in), in.stackSize * doBatches);
        }
        for (ItemStack out : outputs) {
            ItemStack resultStack = out.copy();
            resultStack.stackSize *= doBatches;
            graph.prime(resultStack);
        }

        runs += doBatches;
        return doBatches;
    }
}
