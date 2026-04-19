package com.tomasz.helkraft.ui.tabs;

import java.util.ArrayList;
import java.util.Set;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.widget.ScrollWidget;
import com.cleanroommc.modularui.widget.scroll.HorizontalScrollData;
import com.cleanroommc.modularui.widgets.PageButton;
import com.cleanroommc.modularui.widgets.PagedWidget;
import com.cleanroommc.modularui.widgets.layout.Column;

public class Tabs extends Column {

    private ArrayList<Tab> tabs;

    public Tabs() {
        PagedWidget.Controller tabController = new PagedWidget.Controller();

        var scrollData = new HorizontalScrollData();
        scrollData.setScrollSize(0);

        ScrollWidget<?> scrollableTabs = new ScrollWidget<>(scrollData).sizeRel(1f, .05f);

        PagedWidget<?> pagedWidget = new PagedWidget<>().controller(tabController)
            .addPage(
                IKey.str("Default1")
                    .asWidget())
            .sizeRel(1f, .9f);

        pagedWidget.onPageChange(page -> {
            tabs.get(page - 1)
                .onClick();
            this.onTabChange(page - 1);
        });

        int i = 0;
        int previousWidths = 0;
        for (Tab tab : tabs) {
            IKey keyedName = IKey.str(tab.getName());
            scrollableTabs.child(
                new PageButton(i + 1, tabController).disableHoverBackground()
                    .overlay(keyedName)
                    .padding(5, 5, 0, 0)
                    .width(keyedName.getDefaultWidth() + 10)
                    .heightRel(1f)
                    .pos(previousWidths, 0));

            previousWidths += keyedName.getDefaultWidth() + 10;
            pagedWidget.addPage(tab.getContent());

            i++;
        }

        scrollData.setScrollSize(previousWidths);

        this.child(scrollableTabs);
        this.child(pagedWidget);
        this.sizeRel(1f, 1f);
        pagedWidget.setPage(1);
    }

    public Tabs(Set<String> tabs) {
        this.tabs = new ArrayList<>(
            tabs.stream()
                .map(Tab::new)
                .toList());
        this();
    }

    public Tabs(ArrayList<Tab> tabs) {
        this.tabs = tabs;
        this();
    }

    public void onTabChange(int index) {}
}
