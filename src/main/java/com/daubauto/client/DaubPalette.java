package com.daubauto.client;

import java.awt.Color;

/** Approximate 24-color palette sampled visually from the supplied Daub screenshot.
 * Exact RGB values should be calibrated against the live server palette before automation.
 */
public final class DaubPalette {
    public static final int[] RGB = {
        0x171717, 0x777777, 0xF4F4F4, 0x86502E, 0xB77C4C, 0xD4B77A, 0xE6D94F, 0xD6D36A,
        0x9D2929, 0xD04A27, 0xE88B2D, 0xF0D426, 0xA9D51F, 0x55A52F, 0x17896A, 0x168B79,
        0x3BC9BD, 0x23AA9D, 0x2878C7, 0x493C9E, 0x8042A4, 0xBD5D9B, 0xE58DAA, 0xE8B9C8
    };

    private DaubPalette() {}

    public static int nearestIndex(int rgb) {
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        int best = 0;
        long bestDistance = Long.MAX_VALUE;
        for (int i = 0; i < RGB.length; i++) {
            int pr = (RGB[i] >> 16) & 255;
            int pg = (RGB[i] >> 8) & 255;
            int pb = RGB[i] & 255;
            long dr = r - pr, dg = g - pg, db = b - pb;
            long distance = 3 * dr * dr + 4 * dg * dg + 2 * db * db;
            if (distance < bestDistance) {
                bestDistance = distance;
                best = i;
            }
        }
        return best;
    }

    public static Color color(int index) {
        return new Color(RGB[index]);
    }
}
