package com.daubauto.client;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public final class DaubImage {
    /** Marker for pixels that must not be painted (transparent in the source). */
    public static final int TRANSPARENT = -1;
    public static final int MAX_SIDE = 2048;
    private static final int ALPHA_THRESHOLD = 16;

    private final BufferedImage source;
    private final int[][] paletteIndices;

    private DaubImage(BufferedImage source) {
        this.source = source;
        this.paletteIndices = new int[source.getHeight()][source.getWidth()];
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int argb = source.getRGB(x, y);
                int alpha = (argb >>> 24) & 255;
                paletteIndices[y][x] = alpha < ALPHA_THRESHOLD
                    ? TRANSPARENT
                    : DaubPalette.nearestIndex(argb & 0xFFFFFF);
            }
        }
    }

    /** Loads PNG, JPG, BMP or GIF (first frame). */
    public static DaubImage load(File file) throws IOException {
        BufferedImage image = ImageIO.read(file);
        if (image == null) throw new IOException("Файл не является поддерживаемым изображением.");
        if (image.getWidth() > MAX_SIDE || image.getHeight() > MAX_SIDE) {
            throw new IOException("Слишком большое изображение. Максимум — " + MAX_SIDE + " × " + MAX_SIDE + ".");
        }
        return new DaubImage(image);
    }

    public int width() { return source.getWidth(); }
    public int height() { return source.getHeight(); }
    /** Palette index for the pixel, or {@link #TRANSPARENT}. */
    public int colorAt(int x, int y) { return paletteIndices[y][x]; }
    public BufferedImage source() { return source; }
}
