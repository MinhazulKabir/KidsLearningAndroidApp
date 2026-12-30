package cse.sust.kidslearning.util;

import android.content.Context;
import android.graphics.Typeface;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Caches the bundled NikoshLight Bangla typeface so it is only loaded once per process.
 */
public final class FontHelper {

    private static volatile Typeface banglaTypeface;

    private FontHelper() {
        // Utility class
    }

    @Nullable
    public static Typeface getBanglaTypeface(@NonNull Context context) {
        if (banglaTypeface == null) {
            synchronized (FontHelper.class) {
                if (banglaTypeface == null) {
                    try {
                        banglaTypeface = Typeface.createFromAsset(
                                context.getApplicationContext().getAssets(),
                                "NikoshLight.ttf"
                        );
                    } catch (RuntimeException ignored) {
                        return null;
                    }
                }
            }
        }
        return banglaTypeface;
    }

    public static void applyBanglaFont(@NonNull TextView... views) {
        if (views.length == 0) {
            return;
        }
        Typeface tf = getBanglaTypeface(views[0].getContext());
        if (tf == null) {
            return;
        }
        for (TextView view : views) {
            view.setTypeface(tf, view.getTypeface() != null && view.getTypeface().isBold()
                    ? Typeface.BOLD
                    : Typeface.NORMAL);
        }
    }

    public static void resetToDefaultFont(@NonNull TextView... views) {
        for (TextView view : views) {
            int style = view.getTypeface() != null && view.getTypeface().isBold()
                    ? Typeface.BOLD
                    : Typeface.NORMAL;
            view.setTypeface(Typeface.SANS_SERIF, style);
        }
    }
}
