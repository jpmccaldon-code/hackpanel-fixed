package com.hackpanel;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class FlatSlider extends SliderWidget {
    private final Setting.Num setting;

    public FlatSlider(int x, int y, int w, int h, Setting.Num setting) {
        super(x, y, w, h, Text.empty(), (setting.value - setting.min) / (setting.max - setting.min));
        this.setting = setting;
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        setMessage(Text.literal(setting.name + ": " + setting.display()));
    }

    @Override
    protected void applyValue() {
        setting.set(setting.min + value * (setting.max - setting.min));
    }

    @Override
    public void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        c.fill(x, y, x + w, y + h, isHovered() ? 0xFF2A313A : 0xFF1C2128);
        c.fill(x, y, x + (int) (w * value), y + h, Theme.dim(Theme.accent(), 0.45f));
        c.fill(x, y, x + 2, y + h, Theme.accent());
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, getMessage(),
            x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }
}
