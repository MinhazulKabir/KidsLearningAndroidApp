package cse.sust.kidslearning.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import java.util.Collections;
import java.util.List;

/**
 * Represents a complete illustrated Bangla short story with audio narration.
 */
public final class Story {

    @NonNull
    private final String id;
    @NonNull
    private final String titleBangla;
    @NonNull
    private final String titleEnglish;
    @DrawableRes
    private final int coverImageRes;
    @DrawableRes
    private final int gradientRes;
    @NonNull
    private final List<StoryPage> pages;

    public Story(
            @NonNull String id,
            @NonNull String titleBangla,
            @NonNull String titleEnglish,
            @DrawableRes int coverImageRes,
            @DrawableRes int gradientRes,
            @NonNull List<StoryPage> pages
    ) {
        this.id = id;
        this.titleBangla = titleBangla;
        this.titleEnglish = titleEnglish;
        this.coverImageRes = coverImageRes;
        this.gradientRes = gradientRes;
        this.pages = Collections.unmodifiableList(pages);
    }

    @NonNull
    public String getId() {
        return id;
    }

    @NonNull
    public String getTitleBangla() {
        return titleBangla;
    }

    @NonNull
    public String getTitleEnglish() {
        return titleEnglish;
    }

    @DrawableRes
    public int getCoverImageRes() {
        return coverImageRes;
    }

    @DrawableRes
    public int getGradientRes() {
        return gradientRes;
    }

    @NonNull
    public List<StoryPage> getPages() {
        return pages;
    }
}
