package com.tomasz.helkraft.ui;

import com.cleanroommc.modularui.api.drawable.IDrawable;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.drawable.GuiTextures;
import com.cleanroommc.modularui.widget.ScrollWidget;
import com.cleanroommc.modularui.widget.scroll.HorizontalScrollData;
import com.cleanroommc.modularui.widgets.PageButton;
import com.cleanroommc.modularui.widgets.PagedWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.layout.Column;
import com.cleanroommc.modularui.widgets.layout.Row;

import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class Tabs extends Column {
    HashSet<String> tabs = new HashSet<>();

    public Tabs(Set<String> tabs){

        PagedWidget.Controller tabController = new PagedWidget.Controller();

        var scrollData = new HorizontalScrollData();
        scrollData.setScrollSize(957);

        ScrollWidget<?> scrollableTabs = new ScrollWidget<>(scrollData)
            .sizeRel(1f, .1f);

        PagedWidget<?> pagedWidget = new PagedWidget<>()
            .controller(tabController)
            .addPage(IKey.str("Default1").asWidget())
            .sizeRel(1f, .9f);

        int i = 0;
        int previousWidths = 0;
        int totalTabs = tabs.size();
        for (String name : tabs) {
            // Determine tab position for the texture:
            // -1 = Start (leftmost), 0 = Middle, 1 = End (rightmost)
            int location;
            if (i == 0) {
                location = -1;
            } else if (i == totalTabs - 1) {
                location = 1;
            } else {
                location = 0;
            }

            // Add the button to the row
            IKey keyedName = IKey.str(name);
            scrollableTabs.child(new PageButton(i+1, tabController)
                .disableHoverBackground()
                .overlay(keyedName)
                .padding(5, 5, 0,0)
                .width(keyedName.getDefaultWidth()+10)
                .height(scrollableTabs.getDefaultHeight() - 6)
                .pos(previousWidths, 0)
            );

            previousWidths += keyedName.getDefaultWidth()+10;
            // Add the corresponding page to the paged widget
            pagedWidget.addPage(IKey.str("Content for " + name).asWidget());

            i++;
        }

        scrollData.setScrollSize(previousWidths);

        this.child(scrollableTabs);
        this.child(pagedWidget);
        this.sizeRel(1f, 1f);
        pagedWidget.setPage(1);
    }
}
