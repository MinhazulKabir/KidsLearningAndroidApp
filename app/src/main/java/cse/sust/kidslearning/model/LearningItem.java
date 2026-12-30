package cse.sust.kidslearning.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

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
    @Nullable
    private final String speechTextBangla;

    public LearningItem(
            @NonNull String symbol,
            @NonNull String word,
            @Nullable String subtitle,
            @DrawableRes int imageRes,
            @NonNull String speechText
    ) {
        this(symbol, word, subtitle, imageRes, speechText, null);
    }

    public LearningItem(
            @NonNull String symbol,
            @NonNull String word,
            @Nullable String subtitle,
            @DrawableRes int imageRes,
            @NonNull String speechText,
            @Nullable String speechTextBangla
    ) {
        this.symbol = symbol;
        this.word = word;
        this.subtitle = subtitle;
        this.imageRes = imageRes;
        this.speechText = speechText;
        this.speechTextBangla = speechTextBangla;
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

    @NonNull
    public String getSpeechText(boolean preferBangla) {
        if (preferBangla && speechTextBangla != null && !speechTextBangla.isEmpty()) {
            return speechTextBangla;
        }
        return speechText;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof LearningItem)) return false;
        LearningItem other = (LearningItem) obj;
        return imageRes == other.imageRes
                && symbol.equals(other.symbol)
                && word.equals(other.word)
                && Objects.equals(subtitle, other.subtitle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(symbol, word, subtitle, imageRes);
    }
}
