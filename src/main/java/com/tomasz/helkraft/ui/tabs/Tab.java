package com.tomasz.helkraft.ui.tabs;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;

import lombok.Getter;
import lombok.Setter;

public class Tab {

    @Getter
    private String name = "";

    @Getter
    @Setter
    private boolean isOpened = false;

    @Getter
    @Setter
    private IWidget content = IKey.str("Empty Tab " + name)
        .asWidget();

    Tab(String name) {
        this.name = name;
    }

    public Tab(String name, IWidget content) {
        this.name = name;
        this.content = content;
    }

    public void onClick() {}
}
