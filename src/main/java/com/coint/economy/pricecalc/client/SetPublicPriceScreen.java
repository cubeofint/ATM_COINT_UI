package com.coint.economy.pricecalc.client;

import com.coint.economy.economy.GluonMath;
import com.coint.economy.pricecalc.PriceCalcNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Small editor for the public minimum price of one item (the "O" key). */
public final class SetPublicPriceScreen extends Screen {
    private static final int PANEL_W = 430;
    private static final int PANEL_H = 176;

    private final Screen parent;
    private final String itemId;
    private final String itemName;
    private final long currentUnits;
    private EditBox priceField;
    private String error = "";

    public SetPublicPriceScreen(Screen parent, String itemId, String itemName, long currentUnits) {
        super(Component.literal("COINT Price"));
        this.parent = parent;
        this.itemId = itemId == null ? "" : itemId;
        this.itemName = itemName == null ? itemId : itemName;
        this.currentUnits = currentUnits;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        int x = (width - PANEL_W) / 2;
        int y = (height - PANEL_H) / 2;

        priceField = new EditBox(font, x + 24, y + 74, PANEL_W - 48, 20,
                Component.literal("Цена"));
        priceField.setMaxLength(24);
        priceField.setHint(Component.literal("0.00"));
        if (currentUnits > 0L) priceField.setValue(GluonMath.formatPlain(currentUnits));
        addRenderableWidget(priceField);

        addRenderableWidget(Button.builder(Component.literal("Сохранить"), b -> save())
                .bounds(x + 24, y + 126, (PANEL_W - 60) / 2, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Отмена"), b -> cancel())
                .bounds(x + 24 + (PANEL_W - 60) / 2 + 12, y + 126, (PANEL_W - 60) / 2, 24).build());
    }

    private void save() {
        String text = priceField.getValue() == null ? "" : priceField.getValue().trim();
        if (text.isEmpty()) {
            PriceCalcNetwork.sendPublicPrice(itemId, 0L);
            Minecraft.getInstance().setScreen(parent);
            return;
        }
        long units;
        try {
            units = GluonMath.parse(text);
        } catch (Throwable t) {
            error = "Некорректная цена";
            return;
        }
        if (units < 0L) {
            error = "Цена не может быть отрицательной";
            return;
        }
        PriceCalcNetwork.sendPublicPrice(itemId, units);
        Minecraft.getInstance().setScreen(parent);
    }

    private void cancel() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = (width - PANEL_W) / 2;
        int y = (height - PANEL_H) / 2;

        g.fill(0, 0, width, height, 0x99040A14);
        g.fill(x, y, x + PANEL_W, y + PANEL_H, 0xFF071021);
        g.fill(x, y, x + PANEL_W, y + 1, 0xFF2F6BD8);
        g.fill(x, y + PANEL_H - 1, x + PANEL_W, y + PANEL_H, 0xFF2F6BD8);

        g.drawString(font, "Минимальная цена", x + 24, y + 16, 0xEAF6FF, false);
        g.drawString(font, trim(itemName, 48), x + 24, y + 34, 0x8FA4C8, false);
        g.drawString(font, itemId, x + 24, y + 48, 0x556680, false);
        g.drawString(font, "Цена в глюонах", x + 24, y + 62, 0x8FA4C8, false);
        if (!error.isEmpty()) {
            g.drawString(font, error, x + 24, y + 104, 0xFFFF5C6C, false);
        }
        g.drawString(font, "Enter — сохранить · Esc — отмена", x + 24, y + 156, 0x556680, false);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            cancel();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            save();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private static String trim(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }
}
