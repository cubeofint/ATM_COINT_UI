package com.coint.economy.pricecalc.client;

import com.coint.economy.pricecalc.PriceCalcNetwork;
import com.coint.economy.pricecalc.PriceCalcResolver;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Recipe picker shown when one item has several crafting routes. */
public final class PriceRecipePickerScreen extends Screen {
    private static final int PANEL_W = 640;
    private static final int ROW_H = 28;
    private static final int MAX_ROWS = 10;

    private final Screen parent;
    private final String itemId;
    private final List<PriceCalcResolver.Choice> choices;

    public PriceRecipePickerScreen(Screen parent, String itemId,
                                   List<PriceCalcResolver.Choice> choices) {
        super(Component.literal("COINT Price"));
        this.parent = parent;
        this.itemId = itemId == null ? "" : itemId;
        this.choices = choices == null ? List.of() : choices;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        int x = (width - PANEL_W) / 2;
        int y = (height - (MAX_ROWS * ROW_H + 96)) / 2;

        int shown = Math.min(MAX_ROWS, choices.size());
        for (int i = 0; i < shown; i++) {
            PriceCalcResolver.Choice choice = choices.get(i);
            String label = trim(choice.recipeId(), 44) + " · "
                    + trim(choice.summary(), 64) + "  →  x" + choice.outputCount();
            addRenderableWidget(Button.builder(Component.literal(label), b -> pick(choice.recipeId()))
                    .bounds(x + 20, y + 62 + i * ROW_H, PANEL_W - 40, ROW_H - 4).build());
        }
    }

    private void pick(String recipeId) {
        PriceCalcNetwork.sendChoice(itemId, recipeId);
        Minecraft.getInstance().setScreen(null);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = (width - PANEL_W) / 2;
        int y = (height - (MAX_ROWS * ROW_H + 96)) / 2;
        int height = MAX_ROWS * ROW_H + 96;

        g.fill(0, 0, width, this.height, 0x99040A14);
        g.fill(x, y, x + PANEL_W, y + height, 0xFF071021);
        g.fill(x, y, x + PANEL_W, y + 1, 0xFF2F6BD8);
        g.fill(x, y + height - 1, x + PANEL_W, y + height, 0xFF2F6BD8);

        g.drawString(font, "Выбери рецепт для расчёта", x + 20, y + 16, 0xEAF6FF, false);
        g.drawString(font, itemId, x + 20, y + 32, 0x556680, false);
        g.drawString(font, "Enter/Esc — отмена", x + 20, y + height - 22, 0x556680, false);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            Minecraft.getInstance().setScreen(parent);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private static String trim(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }
}
