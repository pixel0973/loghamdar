package com.daubauto.client;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns a loaded image into an ordered list of pixels for the easel.
 * The image is fitted (aspect ratio kept, centered) into a square canvas,
 * then pixels are grouped by palette color so the painter switches colors
 * as rarely as possible.
 */
public final class DaubPlan {
    /** Canvas pixels per easel side. Placeholder: calibrate against the real Daub canvas. */
    public static final int PIXELS_PER_EASEL = 16;

    public record Pixel(int x, int y, int colorIndex) {}

    private final List<Pixel> pixels;
    private final int canvasSize;

    private DaubPlan(List<Pixel> pixels, int canvasSize) {
        this.pixels = pixels;
        this.canvasSize = canvasSize;
    }

    public static DaubPlan build(DaubImage image, int easelSize) {
        int canvas = easelSize * PIXELS_PER_EASEL;
        int iw = image.width();
        int ih = image.height();
        double scale = Math.min((double) canvas / iw, (double) canvas / ih);
        int tw = Math.max(1, (int) Math.round(iw * scale));
        int th = Math.max(1, (int) Math.round(ih * scale));
        int ox = (canvas - tw) / 2;
        int oy = (canvas - th) / 2;

        List<List<Pixel>> byColor = new ArrayList<>();
        for (int i = 0; i < DaubPalette.RGB.length; i++) byColor.add(new ArrayList<>());

        for (int py = 0; py < th; py++) {
            int sy = Math.min(ih - 1, (int) (py / scale));
            for (int px = 0; px < tw; px++) {
                int sx = Math.min(iw - 1, (int) (px / scale));
                int c = image.colorAt(sx, sy);
                if (c == DaubImage.TRANSPARENT) continue;
                byColor.get(c).add(new Pixel(ox + px, oy + py, c));
            }
        }

        List<Pixel> ordered = new ArrayList<>();
        for (List<Pixel> bucket : byColor) ordered.addAll(bucket);
        return new DaubPlan(ordered, canvas);
    }

    public int size() { return pixels.size(); }
    public Pixel get(int index) { return pixels.get(index); }
    public int canvasSize() { return canvasSize; }
}
