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

    /** The player is on screen (started), so a menu opened now opens over the video (PlaybackFragment). */
    private static boolean sPlayerVisible;
    /** The player's title and details: they fade out while a menu is open over the video. */
    private static java.lang.ref.WeakReference<View> sPlayerInfo;

    public static void setPlayerInfo(View info) {
        sPlayerInfo = new java.lang.ref.WeakReference<>(info);
    }

    private static void fadePlayerInfo(boolean hidden) {
        View info = sPlayerInfo != null ? sPlayerInfo.get() : null;
        if (info != null) {
            info.animate().alpha(hidden ? 0f : 1f).setDuration(LIFT_MS).start();
        }
    }

    private GlassTheme() {
    }

    public static void setPlayerVisible(boolean visible) {
        sPlayerVisible = visible;
    }

    /**
     * A menu panel (main_frame) as Liquid Glass. Over the player it is compact and floats above the buttons, at the
     * bottom right (tvOS); elsewhere it keeps the full height, for the long settings lists.
     */
    public static void styleMenuPanel(View frame) {
        frame.setBackground(liquidPanel(frame.getContext()));
        clearMenuContainer(frame);
        if (!sPlayerVisible) {
            return;
        }
        if (!(frame.getLayoutParams() instanceof android.widget.FrameLayout.LayoutParams)) {
            // Not attached yet (the fragment's view was just created): once it is
            if (frame.getParent() == null) {
                frame.post(() -> {
                    if (frame.getLayoutParams() instanceof android.widget.FrameLayout.LayoutParams) {
                        styleMenuPanel(frame);
                    }
                });
            }
            return;
        }
        int screen = frame.getResources().getDisplayMetrics().heightPixels;
        android.widget.FrameLayout.LayoutParams lp = (android.widget.FrameLayout.LayoutParams) frame.getLayoutParams();
        lp.height = Math.round(screen * 0.56f);
        lp.gravity = android.view.Gravity.BOTTOM;
        lp.bottomMargin = Math.round(screen * 0.355f); // just above the capsule of buttons
        frame.setLayoutParams(lp);

        // Only the video behind the glass: the title and details step aside until the menu closes
        fadePlayerInfo(true);
        frame.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                fadePlayerInfo(true);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                fadePlayerInfo(false);
            }
        });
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
            int size = button.getResources().getDimensionPixelSize(primary
                    ? R.dimen.glass_control_button_size : R.dimen.glass_control_button_secondary_size);
            android.graphics.drawable.StateListDrawable states = new android.graphics.drawable.StateListDrawable();
            states.setEnterFadeDuration(LIFT_MS);
            states.setExitFadeDuration(LIFT_MS);
            states.addState(new int[] {android.R.attr.state_focused}, liquidButtonFocused(button.getContext(), size));
            states.addState(new int[0], new android.graphics.drawable.ColorDrawable(0));
            ((android.widget.ImageView) button).setImageDrawable(states);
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

    /**
     * Glass player: the current time sits under the playhead and moves with it (tvOS), kept inside the row and
     * clear of the remaining time on the right.
     */
    public static void followPlayhead(final View label, final View bar, final View end, final float ratio) {
        if (label == null || bar == null) {
            return;
        }
        View row = (View) label.getParent();
        int width = label.getWidth();
        if (width == 0 || row == null || row.getWidth() == 0) {
            label.post(() -> {
                if (label.getWidth() > 0) {
                    followPlayhead(label, bar, end, ratio);
                }
            });
            return;
        }
        float x = Math.max(0f, Math.min(1f, ratio)) * bar.getWidth() - width / 2f;
        float max = row.getWidth() - width;
        if (end != null && end.getVisibility() == View.VISIBLE && end.getWidth() > 0) {
            max -= end.getWidth() + dp(label.getContext(), 24);
        }
        label.setTranslationX(Math.max(0f, Math.min(max, x)));
    }

    /** The Glass focus effect of a player button, or null. */
    public static View.OnFocusChangeListener focusListener(View button) {
        Object tag = button != null ? button.getTag(R.id.glass_focus_listener) : null;
        return tag instanceof View.OnFocusChangeListener ? (View.OnFocusChangeListener) tag : null;
    }

    // Liquid Glass pieces (LiquidGlassDrawable)

    /** The capsule the player's buttons sit in. */
    public static LiquidGlassDrawable liquidCapsule(Context context) {
        return new LiquidGlassDrawable(0x2E1C1F26, 0x29FFFFFF, 0x14FFFFFF, 0x99FFFFFF, 0x1FFFFFFF,
                dp(context, 1.2f), -1, 0);
    }

    /** A focused player button: bright glass, almost white. */
    public static LiquidGlassDrawable liquidButtonFocused(Context context, int size) {
        return new LiquidGlassDrawable(0xF2FFFFFF, 0x00FFFFFF, 0x00FFFFFF, 0xFFFFFFFF, 0xB3FFFFFF,
                dp(context, 1), -1, size);
    }

    /** The side menu's focused item. */
    public static android.graphics.drawable.Drawable liquidPill(Context context) {
        android.graphics.drawable.StateListDrawable states = new android.graphics.drawable.StateListDrawable();
        states.setEnterFadeDuration(150);
        states.setExitFadeDuration(150);
        states.addState(new int[] {android.R.attr.state_focused}, new LiquidGlassDrawable(0x33FFFFFF, 0x33FFFFFF,
                0x1AFFFFFF, 0xB3FFFFFF, 0x26FFFFFF, dp(context, 1.2f), dp(context, 22), 0));
        states.addState(new int[0], new android.graphics.drawable.ColorDrawable(0));
        return states;
    }

    /** The menus' panel (subtitles, quality, the gear…). */
    public static LiquidGlassDrawable liquidPanel(Context context) {
        // Mostly clear: a light dark tint for the text, a strong sheen and rim (the player's own text fades out
        // behind it, see styleMenuPanel)
        return new LiquidGlassDrawable(0x7A0E1014, 0x38FFFFFF, 0x24FFFFFF, 0xD9FFFFFF, 0x2EFFFFFF,
                dp(context, 1.5f), dp(context, 26), 0);
    }

    /**
     * The menu sits in Leanback's side-panel container, which has its own background and shadow: they showed as a
     * square frame around the rounded glass. Glass makes it invisible (now, or once attached).
     */
    private static void clearMenuContainer(View frame) {
        android.view.ViewParent parent = frame.getParent();
        if (parent instanceof View) {
            View container = (View) parent;
            container.setBackground(null);
            container.setElevation(0);
            container.setTranslationZ(0);
            // Not null: Leanback's OutlineOnlyWithChildrenFrameLayout delegates to it. An empty outline casts no shadow.
            container.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setEmpty();
                }
            });
        } else {
            frame.post(() -> {
                if (frame.getParent() instanceof View) {
                    clearMenuContainer(frame);
                }
            });
        }
    }

    private static float dp(Context context, float dp) {
        return dp * context.getResources().getDisplayMetrics().density;
    }
}
