package com.tomasz.helkraft.ui;

import com.cleanroommc.modularui.api.UpOrDown;
import com.cleanroommc.modularui.api.layout.IViewport;
import com.cleanroommc.modularui.api.layout.IViewportStack;
import com.cleanroommc.modularui.api.widget.IParentWidget;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.api.widget.Interactable;
import com.cleanroommc.modularui.drawable.Stencil;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widget.Widget;
import com.cleanroommc.modularui.widget.sizer.Area;
import com.cleanroommc.modularui.widget.sizer.StandardResizer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class InfiniteCanvas extends ParentWidget<InfiniteCanvas> implements IViewport, Interactable, IParentWidget<IWidget, InfiniteCanvas> {

    private static final float MIN_SCALE = 0.1f;
    private static final float MAX_SCALE = 5.0f;
    private float offsetX = 0;
    private float offsetY = 0;
    private float scale = 1.0f;
    private int lastMouseX;
    private int lastMouseY;
    private boolean isDragging = false;

    public InfiniteCanvas() {
    }

    @NotNull
    @Override
    public Result onMousePressed(int mouseButton) {
        if (mouseButton == 0 || mouseButton == 2) {
            isDragging = true;
            updateLastMousePos();
            return Result.SUCCESS;
        }
        return Result.ACCEPT;
    }

    @Override
    public boolean onMouseRelease(int mouseButton) {
        if (mouseButton == 0 || mouseButton == 2) {
            isDragging = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean onMouseScroll(UpOrDown direction, int dWheel) {
        if (direction.isUp()) {
            scale = Math.min(MAX_SCALE, scale * 1.1f);
        } else if (direction.isDown()) {
            scale = Math.max(MIN_SCALE, scale / 1.1f);
        }

        return true;
    }

    private void updateLastMousePos() {
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution res = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        this.lastMouseX = Mouse.getX() * res.getScaledWidth() / mc.displayWidth;
        this.lastMouseY = res.getScaledHeight() - Mouse.getY() * res.getScaledHeight() / mc.displayHeight - 1;
    }

    private void drag(int x, int y) {
        offsetX += x / scale;
        offsetY += y / scale;
    }

    private void fenceCursor(int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution res = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);

        float areaX = getArea().x;
        float areaY = getArea().y;
        float areaW = getArea().width;
        float areaH = getArea().height;

        boolean relocated = false;
        int nextX = mouseX;
        int nextY = mouseY;

        if (mouseX < areaX - 1) {
            nextX = (int) (areaX + areaW - 1);
            relocated = true;
        } else if (mouseX >= areaX + areaW + 1) {
            nextX = (int) areaX;
            relocated = true;
        }

        if (mouseY < areaY - 1) {
            nextY = (int) (areaY + areaH - 1);
            relocated = true;
        } else if (mouseY >= areaY + areaH + 1) {
            nextY = (int) areaY;
            relocated = true;
        }

        if (relocated) {
            int pixelX = nextX * mc.displayWidth / res.getScaledWidth();
            int pixelY = nextY * mc.displayHeight / res.getScaledHeight();

            Mouse.setCursorPosition(pixelX, pixelY);
            this.lastMouseX = nextX;
            this.lastMouseY = nextY;
        }
    }

    @Override
    public ModularScreen getScreen() {
        return super.getScreen();
    }

    @Override
    public @NotNull IWidget getParent() {
        return super.getParent();
    }

    @Override
    public ModularGuiContext getContext() {
        return super.getContext();
    }

    @Override
    public @NotNull ModularPanel getPanel() {
        return super.getPanel();
    }

    @Override
    public Area getArea() {
        return super.getArea();
    }

    @Override
    public void dispose() {
        super.dispose();
    }

    @Override
    public boolean isValid() {
        return super.isValid();
    }

    @Override
    public void transformChildren(IViewportStack stack) {
        stack.translate(offsetX, offsetY);
        stack.scale(scale, scale);
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        if (isDragging) {
            Minecraft mc = Minecraft.getMinecraft();
            ScaledResolution res = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
            int currentX = Mouse.getX() * res.getScaledWidth() / mc.displayWidth;
            int currentY = res.getScaledHeight() - Mouse.getY() * res.getScaledHeight() / mc.displayHeight - 1;

            drag(currentX - lastMouseX, currentY - lastMouseY);

            lastMouseX = currentX;
            lastMouseY = currentY;
            fenceCursor(currentX, currentY);
        }

        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
//        GL11.glScissor(0, 0, getArea().width, getArea().height);
//        Stencil.apply(0, 0, getArea().width, getArea().height, context);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GL11.glPopMatrix();
    }

    @Override
    public @NotNull StandardResizer resizer() {
        return super.resizer();
    }

    @Override
    public boolean isEnabled() {
        return super.isEnabled();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
    }

    @Override
    public @Nullable String getName() {
        return super.getName();
    }

    public InfiniteCanvas addCanvasChild(Widget<?> child) {
        this.child(child);
        return this;
    }
}
