package com.tomasz.helkraft.CraftingTree;

import java.util.HashSet;

public interface Node {

    public void setNodeType(NODE_TYPE nodeType);

    public void setFrom(HashSet<?> from);

    public void setTo(HashSet<?> to);

    public NODE_TYPE getNodeType();
}
