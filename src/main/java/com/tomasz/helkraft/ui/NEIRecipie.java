package com.tomasz.helkraft.ui;

import codechicken.nei.PositionedStack;
import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.recipe.GuiCraftingRecipe;
import codechicken.nei.recipe.ICraftingHandler;
import codechicken.nei.recipe.TemplateRecipeHandler;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.widget.Widget;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import static com.tomasz.helkraft.Helkraft.LOG;

public class NEIRecipie extends Widget<NEIRecipie> {

    private final TemplateRecipeHandler handler;

    public NEIRecipie(TemplateRecipeHandler handler) {
        this.handler = handler;
        if (handler != null) {
            int width = 166;
            int height = 131;

            try {
                net.minecraft.client.Minecraft.getMinecraft().renderEngine.bindTexture(new net.minecraft.util.ResourceLocation(handler.getGuiTexture()));

                int texWidth = org.lwjgl.opengl.GL11.glGetTexLevelParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, org.lwjgl.opengl.GL11.GL_TEXTURE_WIDTH);
                int texHeight = org.lwjgl.opengl.GL11.glGetTexLevelParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, org.lwjgl.opengl.GL11.GL_TEXTURE_HEIGHT);

                if (texWidth > 0 && texHeight > 0) {
                    width = texWidth;
                    height = texHeight;
                }
                LOG.info("NEI Recipe: Using texture {} with size {}x{}", handler.getGuiTexture(), texWidth, texHeight);
            } catch (Exception ignored) {
            }

            size(width, height);
        }
    }


    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        super.draw(context, widgetTheme);

        if (handler == null || handler.numRecipes() == 0) return;

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glColor4f(1, 1, 1, 1);

        handler.drawBackground(0);
        handler.drawForeground(0);

        RenderHelper.enableGUIStandardItemLighting();

        for (PositionedStack stack : handler.getIngredientStacks(0)) {
            GuiContainerManager.drawItem(stack.relx, stack.rely, stack.item);
        }
        PositionedStack result = handler.getResultStack(0);
        if (result != null) {
            GuiContainerManager.drawItem(result.relx, result.rely, result.item);
        }

        GL11.glPopAttrib();
    }

    static TemplateRecipeHandler getRecipeHandlerFor(ItemStack itemStack) {
        for (ICraftingHandler handler : GuiCraftingRecipe.craftinghandlers) {
            TemplateRecipeHandler copy = (TemplateRecipeHandler) handler.getRecipeHandler("item", itemStack);
            if (copy != null && copy.numRecipes() > 0) {
                return copy;
            }
        }
        return null;
    }
}
