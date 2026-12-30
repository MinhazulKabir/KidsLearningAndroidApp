package cse.sust.kidslearning.util;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;

import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Decode bundled nodpi images off the UI thread. Only the latest bind may update a recycled view. */
public final class Illustrations {
    private static final ExecutorService DECODER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<Integer, Bitmap> CACHE = new LruCache<>(8 * 1024 * 1024) {
        @Override
        protected int sizeOf(Integer key, Bitmap image) {
            return image.getAllocationByteCount();
        }
    };

    private Illustrations() {}

    public static void show(ImageView view, @DrawableRes int resource) {
        Object request = new Object();
        view.setTag(request);
        Bitmap cached = CACHE.get(resource);
        view.setImageBitmap(cached);
        if (cached != null) return;

        Resources resources = view.getResources();
        WeakReference<ImageView> target = new WeakReference<>(view);
        DECODER.execute(() -> {
            Bitmap image = CACHE.get(resource);
            if (image == null) {
                image = BitmapFactory.decodeResource(resources, resource);
                if (image == null) return;
                CACHE.put(resource, image);
            }
            Bitmap result = image;
            MAIN.post(() -> {
                ImageView current = target.get();
                if (current != null && current.getTag() == request) current.setImageBitmap(result);
            });
        });
    }
}
