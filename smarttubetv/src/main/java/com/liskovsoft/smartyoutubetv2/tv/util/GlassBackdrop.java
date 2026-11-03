package com.liskovsoft.smartyoutubetv2.tv.util;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import androidx.annotation.NonNull;
import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool;
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Glass theme: the focused video's thumbnail as the screen's background, heavily blurred and darkened, like the
 * Apple TV app (and Free My TV's home screen, whose Backdrop does the same with its picks). Runs on Glide's
 * thread. The blur is a few box passes on a tiny copy (BLUR_W×BLUR_H); the result is small (OUT_W×OUT_H) and
 * BackgroundManager scales it to the screen with bilinear filtering, which keeps it smooth and cheap.
 */
public final class GlassBackdrop extends BitmapTransformation {
    private static final String ID = "io.smartertube.GlassBackdrop.v2";
    private static final byte[] ID_BYTES = ID.getBytes(StandardCharsets.UTF_8);
    private static final int BLUR_W = 64, BLUR_H = 36, MID_W = 160, MID_H = 90, OUT_W = 480, OUT_H = 270;
    private static final int BLUR_RADIUS = 3, BLUR_PASSES = 3;
    /** Darkens the whole picture, so white text stays readable on any thumbnail. */
    private static final int DIM = 0x59000000;

    @Override
    protected Bitmap transform(@NonNull BitmapPool pool, @NonNull Bitmap source, int outWidth, int outHeight) {
        Paint filter = new Paint(Paint.FILTER_BITMAP_FLAG);

        Bitmap tiny = pool.get(BLUR_W, BLUR_H, Bitmap.Config.ARGB_8888);
        new Canvas(tiny).drawBitmap(source, centerCrop(source.getWidth(), source.getHeight()),
                new Rect(0, 0, BLUR_W, BLUR_H), filter);
        int[] px = new int[BLUR_W * BLUR_H];
        tiny.getPixels(px, 0, BLUR_W, 0, 0, BLUR_W, BLUR_H);
        int[] tmp = new int[px.length];
        for (int i = 0; i < BLUR_PASSES; i++) {
            boxBlur(px, tmp, BLUR_W, BLUR_H, BLUR_RADIUS, true);
            boxBlur(tmp, px, BLUR_W, BLUR_H, BLUR_RADIUS, false);
        }
        tiny.setPixels(px, 0, BLUR_W, 0, 0, BLUR_W, BLUR_H);

        // Two filtered steps up: one big bilinear jump shows a grid
        Bitmap mid = pool.get(MID_W, MID_H, Bitmap.Config.ARGB_8888);
        new Canvas(mid).drawBitmap(tiny, null, new Rect(0, 0, MID_W, MID_H), filter);
        pool.put(tiny);

        Bitmap out = pool.get(OUT_W, OUT_H, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        canvas.drawBitmap(mid, null, new Rect(0, 0, OUT_W, OUT_H), filter);
        pool.put(mid);

        canvas.drawColor(DIM);
        // Darker towards the bottom, where the rows of cards and their titles are
        Paint shade = new Paint();
        shade.setShader(new LinearGradient(0, OUT_H * 0.35f, 0, OUT_H, 0x00000000, 0x73000000, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, OUT_W, OUT_H, shade);
        return out;
    }

    /** The 16:9 middle of the source (thumbnails often carry black bars at the top and bottom). */
    private static Rect centerCrop(int w, int h) {
        int cropH = Math.min(h, w * 9 / 16);
        int cropW = Math.min(w, h * 16 / 9);
        int left = (w - cropW) / 2, top = (h - cropH) / 2;
        return new Rect(left, top, left + cropW, top + cropH);
    }

    /** One box-blur pass along rows (horizontal) or columns, from `in` into `out`, edges clamped. */
    private static void boxBlur(int[] in, int[] out, int w, int h, int r, boolean horizontal) {
        int len = horizontal ? w : h, lines = horizontal ? h : w;
        int step = horizontal ? 1 : w, lineStep = horizontal ? w : 1;
        int div = 2 * r + 1;
        for (int line = 0; line < lines; line++) {
            int base = line * lineStep;
            int sr = 0, sg = 0, sb = 0;
            for (int k = -r; k <= r; k++) {
                int c = in[base + clamp(k, len) * step];
                sr += (c >> 16) & 0xFF;
                sg += (c >> 8) & 0xFF;
                sb += c & 0xFF;
            }
            for (int i = 0; i < len; i++) {
                out[base + i * step] = 0xFF000000 | ((sr / div) << 16) | ((sg / div) << 8) | (sb / div);
                int add = in[base + clamp(i + r + 1, len) * step];
                int sub = in[base + clamp(i - r, len) * step];
                sr += ((add >> 16) & 0xFF) - ((sub >> 16) & 0xFF);
                sg += ((add >> 8) & 0xFF) - ((sub >> 8) & 0xFF);
                sb += (add & 0xFF) - (sub & 0xFF);
            }
        }
    }

    private static int clamp(int i, int len) {
        return i < 0 ? 0 : i >= len ? len - 1 : i;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof GlassBackdrop;
    }

    @Override
    public int hashCode() {
        return ID.hashCode();
    }

    @Override
    public void updateDiskCacheKey(@NonNull MessageDigest messageDigest) {
        messageDigest.update(ID_BYTES);
    }
}
