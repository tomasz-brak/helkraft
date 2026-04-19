package com.tomasz.helkraft.CraftingTree;

import java.util.*;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import lombok.Getter;

/**
 * 1.7.10-friendly recipe graph solver using ItemStack keys by (item, meta).
 */
public class RecipeGraph {

    // ---------- Key helper ----------
    public static class ItemKey {

        public final Item item;
        public final int meta;

        public ItemKey(Item item, int meta) {
            this.item = item;
            this.meta = meta;
        }

        public static ItemKey of(ItemStack stack) {
            if (stack == null || stack.getItem() == null) {
                throw new IllegalArgumentException("Stack or item is null");
            }
            return new ItemKey(stack.getItem(), stack.getItemDamage());
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ItemKey)) return false;
            ItemKey other = (ItemKey) o;
            return this.item == other.item && this.meta == other.meta;
        }

        @Override
        public int hashCode() {
            return Objects.hash(item, meta);
        }

        @Override
        public String toString() {
            return item.getUnlocalizedName() + "@" + meta;
        }
    }

    // ---------- Inventory (integer counts by ItemKey) ----------
    private final Map<ItemKey, Integer> inventory = new HashMap<ItemKey, Integer>();
    @Getter
    private final List<Source> sources = new ArrayList<Source>();
    @Getter
    private final List<Sink> sinks = new ArrayList<Sink>();
    @Getter
    private final List<Transformation> transformations = new ArrayList<Transformation>();

    public void addSource(Source s) {
        sources.add(s);
    }

    public void addSink(Sink s) {
        sinks.add(s);
    }

    public void addTransformation(Transformation t) {
        transformations.add(t);
    }

    public void prime(ItemStack stack) {
        addToInventory(ItemKey.of(stack), stack.stackSize);
    }

    public int getInventory(ItemStack stack) {
        return getInventory(ItemKey.of(stack));
    }

    public int getInventory(ItemKey key) {
        Integer v = inventory.get(key);
        return v == null ? 0 : v;
    }

    private void addToInventory(ItemKey key, int amount) {
        if (amount <= 0) return;
        int now = getInventory(key);
        inventory.put(key, now + amount);
    }

    int removeFromInventory(ItemKey key, int amount) {
        if (amount <= 0) return 0;
        int now = getInventory(key);
        int take = Math.min(now, amount);
        if (take <= 0) return 0;
        int left = now - take;
        if (left <= 0) inventory.remove(key);
        else inventory.put(key, left);
        return take;
    }

    private List<Transformation> producersFor(ItemKey key) {
        List<Transformation> result = new ArrayList<Transformation>();
        for (Transformation t : transformations) {
            for (ItemStack out : t.outputs) {
                if (ItemKey.of(out)
                    .equals(key)) {
                    result.add(t);
                    break;
                }
            }
        }
        result.sort(new Comparator<Transformation>() {

            @Override
            public int compare(Transformation a, Transformation b) {
                int oa = 0, ob = 0;
                for (ItemStack out : a.outputs) if (ItemKey.of(out)
                    .equals(key)) oa = out.stackSize;
                for (ItemStack out : b.outputs) if (ItemKey.of(out)
                    .equals(key)) ob = out.stackSize;
                return Integer.compare(ob, oa); // larger output first
            }
        });
        return result;
    }

    private int pullFromSources(ItemKey key, int need) {
        if (need <= 0) return 0;
        int got = 0;
        for (Source s : sources) {
            if (s.matches(key) && need > 0) {
                int g = s.take(need);
                if (g > 0) {
                    addToInventory(key, g);
                    got += g;
                    need -= g;
                }
            }
        }
        return got;
    }

    private void feedSinks() {
        for (Sink sk : sinks) {
            int unmet = sk.getUnmet();
            if (unmet <= 0) continue;
            int taken = removeFromInventory(ItemKey.of(sk.stack), unmet);
            sk.received += taken;
        }
    }

    /**
     * Recursive request with loop protection.
     * Returns true if at least target amount is available in inventory at the end.
     */
    public void request(ItemStack target, int amount) {
        requestInternal(ItemKey.of(target), amount, new HashSet<ItemKey>(), 0, 128);
    }

    private boolean requestInternal(ItemKey target, int amount, Set<ItemKey> callPath, int depth, int maxDepth) {
        if (amount <= 0) return true;
        if (depth > maxDepth) return false;

        int have = getInventory(target);
        if (have >= amount) return true;

        int need = amount - have;

        // Pull direct from source first
        int pulled = pullFromSources(target, need);
        need -= pulled;
        if (need <= 0) return true;

        // Loop protection: if target already in current request path, abort this branch
        if (callPath.contains(target)) {
            return false;
        }

        Set<ItemKey> nextPath = new HashSet<ItemKey>(callPath);
        nextPath.add(target);

        // Produce via transformations
        List<Transformation> producers = producersFor(target);
        for (Transformation t : producers) {
            int outPerBatch = 0;
            for (ItemStack out : t.outputs) if (ItemKey.of(out)
                .equals(target)) outPerBatch = out.stackSize;
            if (outPerBatch <= 0) continue;

            int batchesNeeded = (need + outPerBatch - 1) / outPerBatch;

            // Ensure inputs
            boolean inputsReady = true;
            for (ItemStack in : t.inputs) {
                ItemKey inKey = ItemKey.of(in);
                int reqPerBatch = in.stackSize;
                int totalReq = reqPerBatch * batchesNeeded;
                int haveIn = getInventory(inKey);
                if (haveIn < totalReq) {
                    boolean ok = requestInternal(inKey, totalReq - haveIn, nextPath, depth + 1, maxDepth);
                    if (!ok && getInventory(inKey) < totalReq) {
                        inputsReady = false;
                        break;
                    }
                }
            }

            if (!inputsReady) continue;

            int ran = t.run(this, batchesNeeded);
            if (ran > 0) {
                have = getInventory(target);
                if (have >= amount) return true;
                need = amount - have;
            }
        }

        return getInventory(target) >= amount;
    }

    /**
     * Solve for sink demands and/or explicit target.
     */
    public SolveResult solve(ItemStack explicitTarget, int explicitAmount, boolean maximizePasses, int maxIterations) {
        if (explicitTarget != null && explicitAmount > 0) {
            request(explicitTarget, explicitAmount);
        }

        // Fixed-point style iterations
        int stable = 0;
        String prevState = null;

        for (int i = 0; i < maxIterations; i++) {
            feedSinks();

            for (Sink sk : sinks) {
                int unmet = sk.getUnmet();
                if (unmet > 0) {
                    requestInternal(ItemKey.of(sk.stack), unmet, new HashSet<ItemKey>(), 0, 128);
                }
            }

            feedSinks();

            if (maximizePasses) {
                boolean progressed = true;
                while (progressed) {
                    progressed = false;
                    for (Transformation t : transformations) {
                        int ran = t.run(this, Integer.MAX_VALUE / 4);
                        if (ran > 0) progressed = true;
                    }
                    feedSinks();
                }
            }

            String state = snapshot();
            if (state.equals(prevState)) {
                stable++;
                if (stable >= 2) break;
            } else {
                stable = 0;
                prevState = state;
            }
        }

        return new SolveResult(this);
    }

    private String snapshot() {
        StringBuilder sb = new StringBuilder();

        List<Map.Entry<ItemKey, Integer>> inv = new ArrayList<Map.Entry<ItemKey, Integer>>(inventory.entrySet());
        inv.sort(new Comparator<Map.Entry<ItemKey, Integer>>() {

            @Override
            public int compare(Map.Entry<ItemKey, Integer> a, Map.Entry<ItemKey, Integer> b) {
                return a.getKey()
                    .toString()
                    .compareTo(
                        b.getKey()
                            .toString());
            }
        });
        for (Map.Entry<ItemKey, Integer> e : inv) {
            sb.append(e.getKey())
                .append("=")
                .append(e.getValue())
                .append(";");
        }

        for (Source s : sources) sb.append("S[")
            .append(s.name)
            .append("]=")
            .append(s.used)
            .append(";");
        for (Transformation t : transformations) sb.append("T[")
            .append(t.name)
            .append("]=")
            .append(t.runs)
            .append(";");
        for (Sink sk : sinks) sb.append("K[")
            .append(sk.name)
            .append("]=")
            .append(sk.received)
            .append("/")
            .append(sk.stack.stackSize)
            .append(";");

        return sb.toString();
    }

    public Map<ItemKey, Integer> getLeftovers() {
        Map<ItemKey, Integer> out = new HashMap<ItemKey, Integer>();
        for (Map.Entry<ItemKey, Integer> e : inventory.entrySet()) {
            if (e.getValue() != null && e.getValue() > 0) {
                out.put(e.getKey(), e.getValue());
            }
        }
        return out;
    }
}
