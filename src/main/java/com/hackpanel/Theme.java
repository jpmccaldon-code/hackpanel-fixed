package com.hackpanel;

public final class Theme {
    public enum Accent {
        GREEN(0xFF2ECC71), BLUE(0xFF3498DB), RED(0xFFE74C3C),
        WHITE(0xFFFFFFFF), GREY(0xFF95A5A6), PURPLE(0xFF9B59B6);

        public final int argb;
        Accent(int argb) { this.argb = argb; }
        public String label() { return name().charAt(0) + name().substring(1).toLowerCase(); }
    }

    public static Accent current = Accent.GREEN;

    private Theme() {}

    public static int accent() { return current.argb; }

    public static int dim(int c, float f) {
        int r = (int) (((c >> 16) & 255) * f);
        int g = (int) (((c >> 8) & 255) * f);
        int b = (int) ((c & 255) * f);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
