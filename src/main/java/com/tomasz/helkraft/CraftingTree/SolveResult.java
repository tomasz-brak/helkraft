package com.tomasz.helkraft.CraftingTree;

import java.util.HashMap;
import java.util.Map;

public final class SolveResult {

    public final Map<RecipeGraph.ItemKey, Integer> leftovers;
    public final Map<String, Integer> sourceUsage = new HashMap<String, Integer>();
    public final Map<String, Integer> transformationRuns = new HashMap<String, Integer>();
    public final Map<String, String> sinkStatus = new HashMap<String, String>();

    public SolveResult(RecipeGraph g) {
        this.leftovers = g.getLeftovers();
        for (Source s : g.getSources()) sourceUsage.put(s.name, s.used);
        for (Transformation t : g.getTransformations()) transformationRuns.put(t.name, t.runs);
        for (Sink sk : g.getSinks()) sinkStatus
            .put(sk.name, "received=" + sk.received + ", demanded=" + sk.stack.stackSize + ", unmet=" + sk.getUnmet());
    }
}
