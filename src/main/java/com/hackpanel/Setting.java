package com.hackpanel;

public abstract class Setting {
    public final String name;
    protected Setting(String name) { this.name = name; }

    public static class Bool extends Setting {
        public boolean value;
        public Bool(String name, boolean def) { super(name); this.value = def; }
        public boolean get() { return value; }
    }

    public static class Num extends Setting {
        public double value;
        public final double min, max;
        public Num(String name, double def, double min, double max) {
            super(name); this.value = def; this.min = min; this.max = max;
        }
        public double get() { return value; }
        public void set(double v) { value = Math.max(min, Math.min(max, v)); }
        public String display() { return String.format("%.2f", value); }
    }
}
