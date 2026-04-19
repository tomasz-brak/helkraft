package com.tomasz.helkraft.CraftingTree;

import net.minecraft.item.ItemStack;

public class Source {

    public final String name;
    public final ItemStack stack;
    public final int maxSupply; // -1 => infinite
    public int used = 0;

    public Source(String name, ItemStack stack, int maxSupply) {
        this.name = name;
        this.stack = stack;
        this.maxSupply = maxSupply;
    }

    public boolean matches(RecipeGraph.ItemKey key) {
        return RecipeGraph.ItemKey.of(stack)
            .equals(key);
    }

    public int take(int amount) {
        if (amount <= 0) return 0;
        if (maxSupply < 0) {
            used += amount;
            return amount;
        }
        int can = Math.min(amount, Math.max(0, maxSupply - used));
        used += can;
        return can;
    }
}
