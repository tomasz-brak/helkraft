package com.tomasz.helkraft.ui;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.widget.Widget;

public class Text extends Widget<Text> {

    private IKey text;

    public Text(String text) {
        this.text = IKey.str(text);
        this.size(this.text.getDefaultWidth(), 10);
    }

    public Text(IKey text) {
        this.text = text;
        this.size(this.text.getDefaultWidth(), 10);
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry widgetTheme) {
        super.draw(context, widgetTheme);
        var area = getArea();
        area.x = 0;
        area.y = 0;
        this.text.draw(context, area, widgetTheme.getTheme());
    }
}
