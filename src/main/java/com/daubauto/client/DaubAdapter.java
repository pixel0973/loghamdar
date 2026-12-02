package com.daubauto.client;

/**
 * Bridge between the automation and the real Daub easel.
 */
public interface DaubAdapter {
    /** True when an easel is in reach and the Daub interface is usable. */
    boolean isReady();

    /** Human-readable reason shown to the player when not ready. */
    String describe();

    /** Select a color from the 24-color palette (index into DaubPalette.RGB). */
    void selectColor(int paletteIndex);

    /**
     * Paint one canvas pixel at (x, y) on a canvas of canvasSize x canvasSize pixels.
     * Holds the use button down while aimed at the pixel.
     */
    void paint(int x, int y, int canvasSize, int brushSize);

    /** Stop painting: release the use button. Safe to call at any time. */
    default void release() {}

    DaubAdapter NOT_CONFIGURED = new DaubAdapter() {
        @Override public boolean isReady() { return false; }
        @Override public String describe() { return "адаптер Daub не настроен"; }
        @Override public void selectColor(int paletteIndex) {
            throw new IllegalStateException("адаптер Daub не настроен");
        }
        @Override public void paint(int x, int y, int canvasSize, int brushSize) {
            throw new IllegalStateException("адаптер Daub не настроен");
        }
    };
}
