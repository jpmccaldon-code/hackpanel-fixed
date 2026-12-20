package com.hackpanel;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class FlatButton extends ClickableWidget {
    public interface PressAction { void onPress(FlatButton button); }

    private final PressAction action;
    private final BooleanSupplier active;

    public FlatButton(int x, int y, int w, int h, Text label, PressAction action, BooleanSupplier active) {
        super(x, y, w, h, label);
        this.action = action;
        this.active = active;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        action.onPress(this);
    }

    @Override
    protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
        boolean on = active.getAsBoolean();
        boolean hov = isHovered();
        int acc = Theme.accent();
        int bg = on ? Theme.dim(acc, hov ? 0.55f : 0.40f) : (hov ? 0xFF2A313A : 0xFF1C2128);
        c.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), bg);
        c.fill(getX(), getY(), getX() + 2, getY() + getHeight(), on ? acc : 0xFF3A424C);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, getMessage(),
            getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2, 0xFFFFFFFF);
    }
}
