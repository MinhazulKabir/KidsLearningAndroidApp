package cse.sust.kidslearning.util;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;

import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cse.sust.kidslearning.R;

/**
 * Decode bundled nodpi images off the UI thread with downsampling to prevent OOM.
 * Cache keys include size buckets so small thumbnails never degrade full-screen images.
 */
public final class Illustrations {
    private static final int THUMBNAIL_BUCKET_PX = 256;
    private static final int MAX_DECODE_DIMENSION = 1024;
    private static final ExecutorService DECODER = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(8 * 1024 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap image) {
            return image.getAllocationByteCount();
        }
    };

    private Illustrations() {}

    public static void clear(ImageView view) {
        view.setTag(R.id.tag_illustration_request, null);
        view.setImageBitmap(null);
    }

    public static void show(ImageView view, @DrawableRes int resource) {
        show(view, resource, false);
    }

    public static void show(ImageView view, @DrawableRes int resource, boolean thumbnail) {
        Object request = new Object();
        view.setTag(R.id.tag_illustration_request, request);

        int bucket = resolveBucket(view, thumbnail);
        String cacheKey = resource + "@" + bucket;

        Bitmap cached = CACHE.get(cacheKey);
        if (cached == null && bucket == THUMBNAIL_BUCKET_PX) {
            cached = CACHE.get(resource + "@" + MAX_DECODE_DIMENSION);
        }
        view.setImageBitmap(cached);
        if (cached != null) return;

        Resources resources = view.getResources();
        int decodeLimit = bucket;
        WeakReference<ImageView> target = new WeakReference<>(view);

        DECODER.execute(() -> {
            ImageView preCheck = target.get();
            if (preCheck == null || preCheck.getTag(R.id.tag_illustration_request) != request) return;

            Bitmap image = CACHE.get(cacheKey);
            if (image == null) {
                image = decodeSampledBitmap(resources, resource, decodeLimit, decodeLimit);
                if (image == null) return;
                CACHE.put(cacheKey, image);
            }
            Bitmap result = image;
            MAIN.post(() -> {
                ImageView current = target.get();
                if (current != null && current.getTag(R.id.tag_illustration_request) == request) {
                    current.setImageBitmap(result);
                }
            });
        });
    }

    private static int resolveBucket(ImageView view, boolean thumbnail) {
        if (thumbnail) {
            return THUMBNAIL_BUCKET_PX;
        }
        int viewW = view.getWidth();
        int viewH = view.getHeight();
        if (viewW <= 0 || viewH <= 0) {
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (params != null) {
                if (viewW <= 0 && params.width > 0) viewW = params.width;
                if (viewH <= 0 && params.height > 0) viewH = params.height;
            }
        }
        int targetW = viewW > 0 ? Math.min(viewW, MAX_DECODE_DIMENSION) : MAX_DECODE_DIMENSION;
        int targetH = viewH > 0 ? Math.min(viewH, MAX_DECODE_DIMENSION) : MAX_DECODE_DIMENSION;
        return Math.max(targetW, targetH) <= THUMBNAIL_BUCKET_PX
                ? THUMBNAIL_BUCKET_PX
                : MAX_DECODE_DIMENSION;
    }

    private static Bitmap decodeSampledBitmap(Resources resources, @DrawableRes int resource, int reqWidth, int reqHeight) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeResource(resources, resource, options);

        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
        options.inJustDecodeBounds = false;
        try {
            return BitmapFactory.decodeResource(resources, resource, options);
        } catch (OutOfMemoryError ignored) {
            options.inSampleSize = Math.max(2, options.inSampleSize * 2);
            try {
                return BitmapFactory.decodeResource(resources, resource, options);
            } catch (OutOfMemoryError ignoredRetry) {
                return null;
            }
        }
    }

    private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;
        if (height > reqHeight || width > reqWidth) {
            int halfHeight = height / 2;
            int halfWidth = width / 2;
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }
}
