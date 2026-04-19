package com.tomasz.helkraft.CraftingTree;

import net.minecraft.item.ItemStack;

public class Sink {

    public final String name;
    public final ItemStack stack;
    public int received = 0;

    public Sink(String name, ItemStack stack) {
        this.name = name;
        this.stack = stack;
    }

    public int getUnmet() {
        return Math.max(0, stack.stackSize - received);
    }

    public void addDemand(int amount) {
        if (amount > 0) stack.stackSize += amount;
    }
}
