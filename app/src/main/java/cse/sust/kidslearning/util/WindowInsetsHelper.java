package cse.sust.kidslearning.util;

import android.graphics.Color;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Enables edge-to-edge rendering with crisp light status bar icons over gradient headers
 * and safe system-bar/cutout padding across all Android devices (API 21–35+).
 */
public final class WindowInsetsHelper {

    private WindowInsetsHelper() {
        // Utility class
    }

    /**
     * Applies status bar inset to {@code topBar} (so gradient headers draw seamlessly behind the
     * status bar) and bottom/horizontal insets to {@code bottomContainer} or {@code rootView}.
     */
    public static void setupEdgeToEdge(
            @NonNull AppCompatActivity activity,
            @NonNull View rootView,
            @Nullable View topBar,
            @Nullable View bottomContainer
    ) {
        setupEdgeToEdge(activity, rootView, topBar, bottomContainer, false);
    }

    public static void setupEdgeToEdge(
            @NonNull AppCompatActivity activity,
            @NonNull View rootView,
            @Nullable View topBar,
            @Nullable View bottomContainer,
            boolean darkNavigationBar
    ) {
        SystemBarStyle statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT);
        SystemBarStyle navBarStyle = darkNavigationBar
                ? SystemBarStyle.dark(Color.TRANSPARENT)
                : SystemBarStyle.light(Color.TRANSPARENT, Color.argb(0x80, 0x1E, 0x1B, 0x4B));
        EdgeToEdge.enable(activity, statusBarStyle, navBarStyle);

        final int topPad = topBar != null ? topBar.getPaddingTop() : rootView.getPaddingTop();
        final int bottomPad = bottomContainer != null
                ? bottomContainer.getPaddingBottom()
                : rootView.getPaddingBottom();
        final int leftPad = rootView.getPaddingLeft();
        final int rightPad = rootView.getPaddingRight();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );

            if (topBar != null) {
                topBar.setPadding(
                        topBar.getPaddingLeft(),
                        topPad + bars.top,
                        topBar.getPaddingRight(),
                        topBar.getPaddingBottom()
                );
            }

            if (bottomContainer != null) {
                bottomContainer.setPadding(
                        bottomContainer.getPaddingLeft(),
                        bottomContainer.getPaddingTop(),
                        bottomContainer.getPaddingRight(),
                        bottomPad + bars.bottom
                );
            }

            v.setPadding(
                    leftPad + bars.left,
                    topBar == null ? topPad + bars.top : v.getPaddingTop(),
                    rightPad + bars.right,
                    bottomContainer == null ? bottomPad + bars.bottom : v.getPaddingBottom()
            );
            return windowInsets;
        });
    }
}
