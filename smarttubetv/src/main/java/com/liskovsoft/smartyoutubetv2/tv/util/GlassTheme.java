package com.liskovsoft.smartyoutubetv2.tv.util;

import android.content.Context;
import androidx.core.content.ContextCompat;
import android.graphics.Outline;
import android.os.Build.VERSION;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * SmarterTube's Glass color scheme (Apple TV style, after Free My TV's home screen): what the theme alone can't do.
 * The cards' images get rounded corners and lift with a soft shadow when focused (instead of Leanback's shadow
 * around the whole card, which would also fall behind the transparent title area).
 */
public final class GlassTheme {
    private static final float CORNER_DP = 12;
    private static final float LIFT_DP = 14;
    private static final int LIFT_MS = 150;

    private GlassTheme() {
    }

    public static boolean isOn(Context context) {
        if (context == null) {
            return false;
        }
        TypedValue value = new TypedValue();
        return context.getTheme().resolveAttribute(R.attr.isGlassTheme, value, true)
                && value.type == TypedValue.TYPE_INT_BOOLEAN && value.data != 0;
    }

    /** Rounds the card's image (with its badge and progress) and lets its shadow fall outside the card. */
    public static void styleCard(ViewGroup card, View image) {
        if (image == null) {
            return;
        }
        final float radius = dp(image.getContext(), CORNER_DP);
        image.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        image.setClipToOutline(true);
        card.setClipChildren(false);
        card.setClipToPadding(false);
        if (VERSION.SDK_INT >= 28) {
            image.setOutlineAmbientShadowColor(0xFF000000);
            image.setOutlineSpotShadowColor(0xFF000000);
        }
    }

    /** The focused card's image lifts; the others rest flat. */
    public static void setLifted(View image, boolean lifted) {
        if (image == null) {
            return;
        }
        float z = lifted ? dp(image.getContext(), LIFT_DP) : 0;
        if (image.getTranslationZ() != z) {
            image.animate().translationZ(z).setDuration(LIFT_MS).start();
        }
    }

    /** The text color of a focused card: dark on the light card of most schemes, white on Glass's clear one. */
    public static int selectedTextColor(Context context) {
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(R.attr.cardSelectedTextColor, value, true) && value.resourceId != 0) {
            return ContextCompat.getColor(context, value.resourceId);
        }
        return ContextCompat.getColor(context, R.color.card_selected_text_grey);
    }

    /** A player button: a frosted circle; focused, white with a dark icon, slightly bigger. */
    public static void styleControlButton(View button, final android.widget.ImageView icon, boolean primary) {
        if (button == null) {
            return;
        }
        if (button instanceof android.widget.ImageView) {
            ((android.widget.ImageView) button).setImageResource(primary
                    ? R.drawable.glass_control_button_primary : R.drawable.glass_control_button_secondary);
        }
        final int dark = ContextCompat.getColor(button.getContext(), R.color.glass_icon_on_white);
        final View parent = (View) button.getParent();
        View.OnFocusChangeListener listener = (v, hasFocus) -> {
            if (icon != null) {
                if (hasFocus) {
                    icon.setColorFilter(dark, android.graphics.PorterDuff.Mode.SRC_IN);
                } else {
                    icon.clearColorFilter();
                }
            }
            View label = v.getRootView().findViewById(R.id.glass_focused_label);
            if (label instanceof android.widget.TextView) {
                ((android.widget.TextView) label).setText(hasFocus ? v.getContentDescription() : null);
            }
            if (parent != null) {
                float scale = hasFocus ? 1.12f : 1f;
                parent.animate().scaleX(scale).scaleY(scale).setDuration(LIFT_MS).start();
            }
        };
        // Kept in a tag too: the tooltips take over the focus listener and call this one (TooltipCompatHandler)
        button.setTag(R.id.glass_focus_listener, listener);
        button.setOnFocusChangeListener(listener);
    }

    /** The Glass focus effect of a player button, or null. */
    public static View.OnFocusChangeListener focusListener(View button) {
        Object tag = button != null ? button.getTag(R.id.glass_focus_listener) : null;
        return tag instanceof View.OnFocusChangeListener ? (View.OnFocusChangeListener) tag : null;
    }

    private static float dp(Context context, float dp) {
        return dp * context.getResources().getDisplayMetrics().density;
    }
}
