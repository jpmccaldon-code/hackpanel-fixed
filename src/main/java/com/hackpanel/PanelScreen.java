package com.hackpanel;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class PanelScreen extends Screen {
    private static final String[] TABS = {"Combat", "Movement", "Player", "Render", "Vehicles", "Settings"};
    private static final int PW = 420, PH = 270;
    private static int tab = 0;
    private static Module open = null;
    private int px, py;

    public PanelScreen() { super(Text.literal("Hack Panel")); }

    private static Text label(Module m) {
        return Text.literal(m.name + "  " + (m.enabled ? "ON" : "OFF"));
    }

    private static Text boolLabel(Setting.Bool b) {
        return Text.literal(b.name + ": " + (b.value ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        px = (width - PW) / 2;
        py = (height - PH) / 2;

        int tw = 66;
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            addDrawableChild(new FlatButton(px + 10 + i * (tw + 4), py + 28, tw, 18, Text.literal(TABS[i]),
                b -> { tab = idx; open = null; clearAndInit(); }, () -> tab == idx && open == null));
        }

        if (open != null) buildSettingsView();
        else if (tab <= 3) buildModuleList(TABS[tab]);
        else if (tab == 4) buildVehicles();
        else buildSettingsTab();
    }

    private void buildModuleList(String category) {
        int i = 0;
        for (Module m : Modules.ALL) {
            if (!m.category.equals(category)) continue;
            int x = px + 12 + (i % 2) * 200;
            int y = py + 58 + (i / 2) * 26;
            addDrawableChild(new FlatButton(x, y, 166, 20, label(m),
                b -> { m.toggle(); b.setMessage(label(m)); }, () -> m.enabled));
            addDrawableChild(new FlatButton(x + 170, y, 22, 20, Text.literal(">"),
                b -> { open = m; clearAndInit(); }, () -> false));
            i++;
        }
    }

    private void buildSettingsView() {
        final Module m = open;
        addDrawableChild(new FlatButton(px + 12, py + 54, 60, 18, Text.literal("< Back"),
            b -> { open = null; clearAndInit(); }, () -> false));
        addDrawableChild(new FlatButton(px + 80, py + 54, 150, 18, label(m),
            b -> { m.toggle(); b.setMessage(label(m)); }, () -> m.enabled));
        int y = py + 82;
        for (Setting s : m.settings) {
            if (s instanceof Setting.Bool bs) {
                addDrawableChild(new FlatButton(px + 12, y, 396, 20, boolLabel(bs),
                    btn -> { bs.value = !bs.value; btn.setMessage(boolLabel(bs)); }, () -> bs.value));
            } else if (s instanceof Setting.Num ns) {
                addDrawableChild(new FlatSlider(px + 12, y, 396, 20, ns));
            }
            y += 26;
        }
    }

    private void buildVehicles() {
        int i = 0;
        for (Vehicles.Vehicle v : Vehicles.ALL) {
            int x = px + 12 + (i % 2) * 200;
            int y = py + 58 + (i / 2) * 26;
            addDrawableChild(new FlatButton(x, y, 192, 20, Text.literal("Spawn " + v.name()),
                b -> Vehicles.spawn(client, v), () -> false));
            i++;
        }
    }

    private void buildSettingsTab() {
        int i = 0;
        for (Theme.Accent a : Theme.Accent.values()) {
            addDrawableChild(new FlatButton(px + 12 + i * 66, py + 72, 62, 20, Text.literal(a.label()),
                b -> { Theme.current = a; Config.save(); }, () -> Theme.current == a));
            i++;
        }
        addDrawableChild(new FlatButton(px + 12, py + 112, 396, 20, Text.literal("Disable all modules"),
            b -> {
                for (Module m : Modules.ALL) if (m.enabled) m.toggle();
            }, () -> false));
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        super.renderBackground(c, mouseX, mouseY, delta);
        c.fill(px, py, px + PW, py + PH, 0xF00D1117);
        c.fill(px, py, px + PW, py + 2, Theme.accent());
        c.fill(px, py + 22, px + PW, py + 23, 0xFF1F262E);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.drawTextWithShadow(textRenderer, Text.literal("HACK PANEL"), px + 10, py + 9, Theme.accent());
        c.drawTextWithShadow(textRenderer, Text.literal("Right Shift / Esc to close"),
            px + PW - 10 - textRenderer.getWidth("Right Shift / Esc to close"), py + 9, 0xFF7A8794);
        if (open == null && tab == 4) {
            c.drawTextWithShadow(textRenderer, Text.literal("Builds the vehicle from blocks in front of you. Needs cheats / op."),
                px + 12, py + PH - 20, 0xFF7A8794);
        }
        if (open == null && tab == 5) {
            c.drawTextWithShadow(textRenderer, Text.literal("Accent colour"), px + 12, py + 58, 0xFFFFFFFF);
        }
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
