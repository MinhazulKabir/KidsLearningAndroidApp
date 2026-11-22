package cse.sust.kidslearning.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Represents a single flashcard item for alphabets or numbers.
 */
public final class LearningItem {

    @NonNull
    private final String symbol;
    @NonNull
    private final String word;
    @Nullable
    private final String subtitle;
    @DrawableRes
    private final int imageRes;
    @NonNull
    private final String speechText;

    public LearningItem(
            @NonNull String symbol,
            @NonNull String word,
            @Nullable String subtitle,
            @DrawableRes int imageRes,
            @NonNull String speechText
    ) {
        this.symbol = symbol;
        this.word = word;
        this.subtitle = subtitle;
        this.imageRes = imageRes;
        this.speechText = speechText;
    }

    @NonNull
    public String getSymbol() {
        return symbol;
    }

    @NonNull
    public String getWord() {
        return word;
    }

    @Nullable
    public String getSubtitle() {
        return subtitle;
    }

    @DrawableRes
    public int getImageRes() {
        return imageRes;
    }

    @NonNull
    public String getSpeechText() {
        return speechText;
    }
}
