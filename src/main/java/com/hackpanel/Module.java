package com.hackpanel;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String name;
    public final String category;
    public boolean enabled;
    public final List<Setting> settings = new ArrayList<>();

    protected Module(String name, String category) {
        this.name = name;
        this.category = category;
    }

    protected Setting.Bool bool(String n, boolean def) {
        Setting.Bool s = new Setting.Bool(n, def);
        settings.add(s);
        return s;
    }

    protected Setting.Num num(String n, double def, double min, double max) {
        Setting.Num s = new Setting.Num(n, def, min, max);
        settings.add(s);
        return s;
    }

    public void toggle() {
        enabled = !enabled;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (enabled) onEnable(mc); else onDisable(mc);
    }

    public void onEnable(MinecraftClient mc) {}
    public void onTick(MinecraftClient mc) {}
    public void onDisable(MinecraftClient mc) {}
}
