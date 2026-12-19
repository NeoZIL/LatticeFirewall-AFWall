package dev.ukanth.ufirewall.util;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.widget.CompoundButtonCompat;

import dev.ukanth.ufirewall.Api;
import dev.ukanth.ufirewall.R;
import dev.ukanth.ufirewall.log.Log;

public final class ThemeHelper {

    private ThemeHelper() {}

    public static void applyTheme(Activity activity) {
        apply(activity);
    }

    public static void apply(Activity activity) {
        if (activity == null) return;
        activity.setTheme(G.getSelectedThemeStyle(activity));
        try {
            applyCustomColors(activity);
        } catch (Exception e) {
            Log.e(G.TAG, "Unable to apply custom theme colors", e);
            Api.toast(activity, activity.getText(R.string.theme_apply_error), Toast.LENGTH_LONG);
        }
    }

    public static Drawable defaultAndroidIcon(Context context) {
        if (context == null) return null;
        Drawable drawable = ContextCompat.getDrawable(context, R.drawable.ic_unknown);
        if (drawable == null) return null;
        drawable = DrawableCompat.wrap(drawable.mutate());
        DrawableCompat.setTint(drawable, G.defaultIconColor(context));
        return drawable;
    }

    private static void applyCustomColors(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) return;

        applySystemBars(activity, window);

        if (!G.isCustomThemeActive(activity)) return;

        View content = window.getDecorView().findViewById(android.R.id.content);
        if (content instanceof ViewGroup) {
            ViewGroup root = (ViewGroup) content;
            if (root.getChildCount() > 0) {
                root.getChildAt(0).setBackgroundColor(G.backgroundColor(activity));
            } else {
                root.setBackgroundColor(G.backgroundColor(activity));
            }
            applyToChildren(root, activity);
        }
        Log.i(G.TAG, "Applied custom theme colors");
    }

    private static void applySystemBars(Context context, Window window) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            int systemBarColor = G.backgroundColor(context);
            window.setStatusBarColor(systemBarColor);
            window.setNavigationBarColor(systemBarColor);
            int systemUiVisibility = window.getDecorView().getSystemUiVisibility();
            systemUiVisibility &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                systemUiVisibility &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            if (ColorUtils.calculateLuminance(systemBarColor) > 0.5d) {
                systemUiVisibility |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    systemUiVisibility |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
            }
            window.getDecorView().setSystemUiVisibility(systemUiVisibility);
        }
    }

    private static void applyToChildren(ViewGroup parent, Context context) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            applyToView(child, context);
            if (child instanceof ViewGroup) {
                applyToChildren((ViewGroup) child, context);
            }
        }
    }

    private static int resolveThemeColor(Context context, int attribute, int fallback) {
        TypedValue value = new TypedValue();
        if (!context.getTheme().resolveAttribute(attribute, value, true)) {
            return fallback;
        }
        if (value.resourceId != 0) {
            return ContextCompat.getColor(context, value.resourceId);
        }
        return value.data;
    }

    private static void applyToView(View view, Context context) {
        int surfaceColor = resolveThemeColor(
                context,
                com.google.android.material.R.attr.colorSurface,
                G.backgroundColor(context));
        int onSurfaceColor = resolveThemeColor(
                context,
                com.google.android.material.R.attr.colorOnSurface,
                G.textPrimaryColor(context));

        if (view instanceof Toolbar) {
            Toolbar toolbar = (Toolbar) view;
            toolbar.setBackgroundColor(surfaceColor);
            toolbar.setTitleTextColor(onSurfaceColor);
            toolbar.setSubtitleTextColor(G.textSecondaryColor(context));
        } else if (view instanceof CardView) {
            ((CardView) view).setCardBackgroundColor(surfaceColor);
        } else if (view instanceof ListView) {
            view.setBackgroundColor(G.backgroundColor(context));
        } else if (view instanceof TextView) {
            ((TextView) view).setTextColor(onSurfaceColor);
        }

        if (view instanceof CompoundButton) {
            CompoundButtonCompat.setButtonTintList((CompoundButton) view, controlTint(context));
        }
    }

    static ColorStateList controlTint(Context context) {
        return new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{
                        G.accentColor(context),
                        G.textSecondaryColor(context)
                });
    }
}
