package cse.sust.kidslearning.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.RawRes;

/**
 * Represents a single illustrated audio page inside a short story.
 */
public final class StoryPage {

    @NonNull
    private final String partLabel;
    @DrawableRes
    private final int imageRes;
    @RawRes
    private final int audioRes;

    public StoryPage(
            @NonNull String partLabel,
            @DrawableRes int imageRes,
            @RawRes int audioRes
    ) {
        this.partLabel = partLabel;
        this.imageRes = imageRes;
        this.audioRes = audioRes;
    }

    @NonNull
    public String getPartLabel() {
        return partLabel;
    }

    @DrawableRes
    public int getImageRes() {
        return imageRes;
    }

    @RawRes
    public int getAudioRes() {
        return audioRes;
    }
}
