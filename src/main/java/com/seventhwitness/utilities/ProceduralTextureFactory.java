package com.seventhwitness.utilities;

import com.jme3.texture.Image;
import com.jme3.texture.Texture;
import com.jme3.texture.Texture2D;
import com.jme3.texture.image.ColorSpace;
import com.jme3.util.BufferUtils;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Generates crisp procedural textures in memory so the game runs out-of-the-box
 * with zero missing external image assets while supporting subtle grain, wood,
 * concrete, documents, CCTV feeds, and key photographs.
 */
public final class ProceduralTextureFactory {
    private static final Map<String, Texture2D> CACHE = new HashMap<>();

    private ProceduralTextureFactory() {}

    public static void clearCache() {
        CACHE.clear();
    }

    public static Texture2D getWoodTexture(String key, int baseR, int baseG, int baseB) {
        return CACHE.computeIfAbsent("wood_" + key, k -> buildWoodTexture(256, 256, baseR, baseG, baseB));
    }

    public static Texture2D getConcreteTexture(String key, int baseR, int baseG, int baseB, boolean tiled) {
        return CACHE.computeIfAbsent("conc_" + key + "_" + tiled, k -> buildConcreteTexture(256, 256, baseR, baseG, baseB, tiled));
    }

    public static Texture2D getBrushedMetalTexture(String key, int baseR, int baseG, int baseB) {
        return CACHE.computeIfAbsent("metal_" + key, k -> buildMetalTexture(128, 128, baseR, baseG, baseB));
    }

    public static Texture2D getPlasterTexture(String key, int baseR, int baseG, int baseB) {
        return CACHE.computeIfAbsent("plaster_" + key, k -> buildPlasterTexture(256, 256, baseR, baseG, baseB));
    }

    public static Texture2D getDocumentTexture(String key) {
        return CACHE.computeIfAbsent("doc_" + key, k -> buildDocumentTexture(256, 256, key));
    }

    public static Texture2D getCctvMonitorTexture(int camIndex, boolean offline) {
        return CACHE.computeIfAbsent("cctv_" + camIndex + "_" + offline, k -> buildCctvTexture(256, 192, camIndex, offline));
    }

    public static Texture2D getAshwoodPhotoTexture(boolean finalMemoryPhoto) {
        return CACHE.computeIfAbsent("photo_" + finalMemoryPhoto, k -> buildAshwoodPhoto(320, 220, finalMemoryPhoto));
    }

    public static Texture2D getUmbrellaPhotoTexture(int variant) {
        return CACHE.computeIfAbsent("umbrella_" + variant, k -> buildUmbrellaPhoto(256, 192, variant));
    }

    private static Texture2D buildWoodTexture(int w, int h, int baseR, int baseG, int baseB) {
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        Random rnd = new Random(baseR * 31L + baseG * 17L + baseB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double grain = Math.sin(x * 0.09 + Math.sin(y * 0.04) * 2.5) * 14.0;
                double fine = (rnd.nextDouble() - 0.5) * 8.0;
                int r = clampByte((int) (baseR + grain + fine));
                int g = clampByte((int) (baseG + grain * 0.75 + fine * 0.8));
                int b = clampByte((int) (baseB + grain * 0.5 + fine * 0.6));
                putPixel(buf, r, g, b, 255);
            }
        }
        return finishTexture(buf, w, h, true);
    }

    private static Texture2D buildConcreteTexture(int w, int h, int baseR, int baseG, int baseB, boolean tiled) {
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        Random rnd = new Random(baseR * 97L + (tiled ? 7 : 1));
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int noise = (int) ((rnd.nextDouble() - 0.5) * 18.0);
                boolean seam = tiled && (x % 64 == 0 || y % 64 == 0);
                int delta = seam ? -22 : noise;
                putPixel(buf, clampByte(baseR + delta), clampByte(baseG + delta), clampByte(baseB + delta), 255);
            }
        }
        return finishTexture(buf, w, h, true);
    }

    private static Texture2D buildMetalTexture(int w, int h, int baseR, int baseG, int baseB) {
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        Random rnd = new Random(baseR * 13L + baseB);
        for (int y = 0; y < h; y++) {
            int streak = (int) ((rnd.nextDouble() - 0.5) * 12.0);
            for (int x = 0; x < w; x++) {
                int fine = (int) ((rnd.nextDouble() - 0.5) * 6.0);
                putPixel(buf, clampByte(baseR + streak + fine), clampByte(baseG + streak + fine), clampByte(baseB + streak + fine), 255);
            }
        }
        return finishTexture(buf, w, h, true);
    }

    private static Texture2D buildPlasterTexture(int w, int h, int baseR, int baseG, int baseB) {
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        Random rnd = new Random(baseR * 53L + baseG);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double blotch = Math.sin(x * 0.05) * Math.cos(y * 0.05) * 7.0;
                double grain = (rnd.nextDouble() - 0.5) * 10.0;
                int d = (int) (blotch + grain);
                putPixel(buf, clampByte(baseR + d), clampByte(baseG + d), clampByte(baseB + d), 255);
            }
        }
        return finishTexture(buf, w, h, true);
    }

    private static Texture2D buildDocumentTexture(int w, int h, String key) {
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        int hash = key.hashCode();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int r = 234;
                int g = 224;
                int b = 200;
                boolean border = x < 8 || x >= w - 8 || y < 8 || y >= h - 8;
                boolean header = y > h - 42 && y < h - 22 && x > 22 && x < w - 22;
                boolean textLine = y > 26 && y < h - 55 && (y % 14 >= 0 && y % 14 <= 2)
                        && x > 22 && x < w - 28 - ((y * 17 + hash) & 31);
                boolean stamp = ((x - w + 56) * (x - w + 56) + (y - 44) * (y - 44)) < 26 * 26
                        && ((x - w + 56) * (x - w + 56) + (y - 44) * (y - 44)) > 20 * 20;
                if (border) {
                    r = 180; g = 166; b = 140;
                } else if (header) {
                    r = 120; g = 34; b = 38;
                } else if (stamp) {
                    r = 145; g = 38; b = 42;
                } else if (textLine) {
                    r = 55; g = 52; b = 48;
                }
                putPixel(buf, r, g, b, 255);
            }
        }
        return finishTexture(buf, w, h, false);
    }

    private static Texture2D buildCctvTexture(int w, int h, int camIndex, boolean offline) {
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        Random rnd = new Random(camIndex * 409L + (offline ? 99 : 1));
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int scanline = (y % 3 == 0) ? -14 : 6;
                int noise = (int) ((rnd.nextDouble() - 0.5) * (offline ? 85 : 22));
                if (offline) {
                    int v = clampByte(38 + noise + scanline);
                    boolean cross = Math.abs(x - w / 2 - (y - h / 2)) < 4 || Math.abs(x - w / 2 + (y - h / 2)) < 4;
                    if (cross && Math.abs(x - w / 2) < 36) {
                        putPixel(buf, 175, 42, 42, 255);
                    } else {
                        putPixel(buf, v + 8, v, v, 255);
                    }
                } else {
                    int base = (y < h / 2) ? 48 : 74;
                    if (x > 60 && x < 190 && y > 30 && y < 150) {
                        base += 20;
                    }
                    int g = clampByte(base + 35 + scanline + noise);
                    int rb = clampByte(base + scanline + noise / 2);
                    putPixel(buf, rb, g, rb + 6, 255);
                }
            }
        }
        return finishTexture(buf, w, h, false);
    }

    private static Texture2D buildAshwoodPhoto(int w, int h, boolean finalMemoryPhoto) {
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                boolean frame = x < 10 || x >= w - 10 || y < 16 || y >= h - 10;
                if (frame) {
                    putPixel(buf, 232, 226, 212, 255);
                    continue;
                }
                // Warm sepia/slate evening sky + Ashwood apartment silhouette
                int skyR = finalMemoryPhoto ? 68 : 54;
                int skyG = finalMemoryPhoto ? 74 : 58;
                int skyB = finalMemoryPhoto ? 92 : 70;
                int r = skyR + y / 6;
                int g = skyG + y / 7;
                int b = skyB + y / 8;

                // Building facade
                if (x > 55 && x < w - 55 && y > 28 && y < h - 38) {
                    r = 88; g = 74; b = 64;
                    // Lit windows
                    int wx = (x - 70) % 36;
                    int wy = (y - 45) % 34;
                    if (wx > 6 && wx < 22 && wy > 6 && wy < 22) {
                        r = 212; g = 178; b = 112;
                    }
                }
                // Sidewalk
                if (y <= 34) {
                    r = 58; g = 56; b = 54;
                }
                // Silhouettes of Alex & Elena in the final memory photograph
                if (finalMemoryPhoto) {
                    boolean figure1 = Math.abs(x - 128) < 12 && y > 26 && y < 92;
                    boolean head1 = ((x - 128) * (x - 128) + (y - 102) * (y - 102)) < 90;
                    boolean figure2 = Math.abs(x - 166) < 11 && y > 26 && y < 86;
                    boolean head2 = ((x - 166) * (x - 166) + (y - 96) * (y - 96)) < 80;
                    if (figure1 || head1) {
                        r = 36; g = 42; b = 52;
                    } else if (figure2 || head2) {
                        r = 95; g = 34; b = 42;
                    }
                }
                putPixel(buf, clampByte(r), clampByte(g), clampByte(b), 255);
            }
        }
        return finishTexture(buf, w, h, false);
    }

    private static Texture2D buildUmbrellaPhoto(int w, int h, int variant) {
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                boolean frame = x < 8 || x >= w - 8 || y < 8 || y >= h - 8;
                if (frame) {
                    putPixel(buf, 224, 218, 206, 255);
                    continue;
                }
                int r = 42 + y / 8;
                int g = 46 + y / 8;
                int b = 52 + y / 8;

                // Umbrella canopy
                int dx = x - w / 2;
                int dy = y - (h / 2 + 12);
                if (dy > 0 && (dx * dx) / 2.2 + dy * dy < 2200) {
                    if (variant == 1) {
                        r = 32; g = 68; b = 128; // Blue umbrella (Elena's!)
                    } else if (variant == 0) {
                        r = 38; g = 40; b = 44; // Black umbrella
                    } else {
                        r = 44; g = 86; b = 132; // Blue umbrella without triangle mark
                    }
                }
                // Handle shaft
                if (Math.abs(dx) < 3 && y > 28 && y < h / 2 + 14) {
                    r = 120; g = 92; b = 64;
                }
                // White triangular mark on handle in variant 1 (Photo 2)
                if (variant == 1 && y >= 32 && y <= 50) {
                    int halfW = (y - 32) / 2;
                    if (Math.abs(dx) <= halfW && halfW > 0) {
                        r = 245; g = 245; b = 240;
                    }
                }
                putPixel(buf, clampByte(r), clampByte(g), clampByte(b), 255);
            }
        }
        return finishTexture(buf, w, h, false);
    }

    private static Texture2D finishTexture(ByteBuffer buf, int w, int h, boolean repeat) {
        buf.flip();
        Image image = new Image(Image.Format.RGBA8, w, h, buf, ColorSpace.sRGB);
        Texture2D tex = new Texture2D(image);
        if (repeat) {
            tex.setWrap(Texture.WrapMode.Repeat);
        }
        return tex;
    }

    private static void putPixel(ByteBuffer buf, int r, int g, int b, int a) {
        buf.put((byte) r);
        buf.put((byte) g);
        buf.put((byte) b);
        buf.put((byte) a);
    }

    private static int clampByte(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
