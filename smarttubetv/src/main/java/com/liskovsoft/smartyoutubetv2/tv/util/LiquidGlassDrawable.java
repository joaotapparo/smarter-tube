package com.liskovsoft.smartyoutubetv2.tv.util;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Glass theme: a piece of Liquid Glass (iOS 26 style), drawn with gradients: a translucent body, a sheen over its
 * upper part, a specular rim bright at the top left and fading towards the bottom right, and a faint light along
 * the bottom edge (the light coming through the glass). It doesn't blur what's behind it: this TV's compositor has
 * background blur off; where the background is the app's own (the home screen), it is already blurred.
 * Allocates only when the bounds change, never in draw().
 */
public final class LiquidGlassDrawable extends Drawable {
    private final Paint mFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mSheen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mRim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mRect = new RectF();
    private final float mRadius; // < 0: a circle (or a capsule: half the height)
    private final int mSheenColor, mGlowColor, mRimTop, mRimBottom;
    private final int mSize; // intrinsic size, 0 for none
    private final int mFillAlpha;
    private int mAlpha = 255;

    public LiquidGlassDrawable(int fill, int sheen, int glow, int rimTop, int rimBottom,
                               float rimWidth, float radius, int size) {
        mFill.setColor(fill);
        mFillAlpha = fill >>> 24;
        mSheenColor = sheen;
        mGlowColor = glow;
        mRimTop = rimTop;
        mRimBottom = rimBottom;
        mRim.setStyle(Paint.Style.STROKE);
        mRim.setStrokeWidth(rimWidth);
        mRadius = radius;
        mSize = size;
    }

    @Override
    protected void onBoundsChange(@NonNull Rect bounds) {
        super.onBoundsChange(bounds);
        float inset = mRim.getStrokeWidth() / 2f;
        if (mSize > 0) {
            // Centered at its own size (an ImageView with scaleType center may give more room)
            float cx = bounds.exactCenterX(), cy = bounds.exactCenterY(), half = mSize / 2f;
            mRect.set(cx - half + inset, cy - half + inset, cx + half - inset, cy + half - inset);
        } else {
            mRect.set(bounds.left + inset, bounds.top + inset, bounds.right - inset, bounds.bottom - inset);
        }
        float top = mRect.top, h = mRect.height();
        mSheen.setShader(new LinearGradient(0, top, 0, top + h * 0.55f, mSheenColor, mSheenColor & 0x00FFFFFF, Shader.TileMode.CLAMP));
        mGlow.setShader(new LinearGradient(0, top + h * 0.7f, 0, mRect.bottom, mGlowColor & 0x00FFFFFF, mGlowColor, Shader.TileMode.CLAMP));
        mRim.setShader(new LinearGradient(mRect.left, mRect.top, mRect.right, mRect.bottom, mRimTop, mRimBottom, Shader.TileMode.CLAMP));
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        float r = mRadius < 0 ? mRect.height() / 2f : mRadius;
        canvas.drawRoundRect(mRect, r, r, mFill);
        canvas.drawRoundRect(mRect, r, r, mSheen);
        canvas.drawRoundRect(mRect, r, r, mGlow);
        canvas.drawRoundRect(mRect, r, r, mRim);
    }

    @Override
    public int getIntrinsicWidth() {
        return mSize > 0 ? mSize : -1;
    }

    @Override
    public int getIntrinsicHeight() {
        return mSize > 0 ? mSize : -1;
    }

    @Override
    public void setAlpha(int alpha) {
        if (alpha != mAlpha) {
            mAlpha = alpha;
            mFill.setAlpha(mFillAlpha * alpha / 255); // keep the body's own translucency
            mSheen.setAlpha(alpha);
            mGlow.setAlpha(alpha);
            mRim.setAlpha(alpha);
            invalidateSelf();
        }
    }

    @Override
    public int getAlpha() {
        return mAlpha;
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        mFill.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
