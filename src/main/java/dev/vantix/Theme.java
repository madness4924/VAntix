package dev.vantix;

final class Theme {
    static final int PANEL = 0xD0101018;
    static final int ROW = 0xD01A1A26;
    static final int TEXT = 0xFFEDEDF7;
    static final int DIM = 0xFF8A8AA0;

    /** Violet to cyan wave; offset shifts the phase. */
    static int accent(int offset) {
        double t = (Math.sin((System.currentTimeMillis() % 3000) / 3000.0 * Math.PI * 2 + offset * 0.35) + 1) / 2;
        int r = (int) (150 - 110 * t);
        int g = (int) (80 + 140 * t);
        return 0xFF000000 | r << 16 | g << 8 | 0xFF;
    }
}
