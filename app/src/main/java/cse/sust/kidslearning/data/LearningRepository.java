package cse.sust.kidslearning.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import cse.sust.kidslearning.R;
import cse.sust.kidslearning.model.LearningItem;
import cse.sust.kidslearning.model.Story;
import cse.sust.kidslearning.model.StoryPage;

/**
 * Single source of truth for all learning content, stories, quiz word banks, and user preferences.
 */
public final class LearningRepository {

    public static final String PREFS_NAME = "kids_learning_prefs";

    public enum Category {
        ENGLISH_ALPHABET,
        BANGLA_VOWELS,
        BANGLA_CONSONANTS,
        NUMBERS
    }

    private static final String KEY_HIGH_SCORE_EN = "high_score_en";
    private static final String KEY_HIGH_SCORE_BN = "high_score_bn";
    private static final String KEY_HIGH_SCORE_PICTURE = "high_score_picture";
    private static final String KEY_HIGH_SCORE_PICTURE_PREFIX = "high_score_picture_";
    private static final String KEY_GAME_MUTED = "game_muted";

    private static final List<LearningItem> ENGLISH_ALPHABET = Collections.unmodifiableList(Arrays.asList(
            new LearningItem("Aa", "Apple", null, R.drawable.apple, "A for Apple"),
            new LearningItem("Bb", "Ball", null, R.drawable.boll, "B for Ball"),
            new LearningItem("Cc", "Car", null, R.drawable.car, "C for Car"),
            new LearningItem("Dd", "Doll", null, R.drawable.doll, "D for Doll"),
            new LearningItem("Ee", "Elephant", null, R.drawable.oirabot, "E for Elephant"),
            new LearningItem("Ff", "Fish", null, R.drawable.fish2, "F for Fish"),
            new LearningItem("Gg", "Girl", null, R.drawable.girl2, "G for Girl"),
            new LearningItem("Hh", "Hare", null, R.drawable.hare_tortoise1, "H for Hare"),
            new LearningItem("Ii", "Ice Cream", null, R.drawable.icecream, "I for Ice Cream"),
            new LearningItem("Jj", "Jacket", null, R.drawable.jacket, "J for Jacket"),
            new LearningItem("Kk", "Kite", null, R.drawable.kite, "K for Kite"),
            new LearningItem("Ll", "Light", null, R.drawable.light, "L for Light"),
            new LearningItem("Mm", "Mango", null, R.drawable.banglavowelimg02, "M for Mango"),
            new LearningItem("Nn", "Nurse", null, R.drawable.nurse, "N for Nurse"),
            new LearningItem("Oo", "Orange", null, R.drawable.oranges, "O for Orange"),
            new LearningItem("Pp", "Plate", null, R.drawable.plate, "P for Plate"),
            new LearningItem("Qq", "Queen", null, R.drawable.queen, "Q for Queen"),
            new LearningItem("Rr", "Rat", null, R.drawable.rat, "R for Rat"),
            new LearningItem("Ss", "Star", null, R.drawable.star, "S for Star"),
            new LearningItem("Tt", "Tree", null, R.drawable.tree, "T for Tree"),
            new LearningItem("Uu", "Umbrella", null, R.drawable.umbrella, "U for Umbrella"),
            new LearningItem("Vv", "Vegetables", null, R.drawable.vegetables, "V for Vegetables"),
            new LearningItem("Ww", "Window", null, R.drawable.janala, "W for Window"),
            new LearningItem("Xx", "X-ray", null, R.drawable.xray2, "X for X-ray"),
            new LearningItem("Yy", "Yo-yo", null, R.drawable.yoyo, "Y for Yo-yo"),
            new LearningItem("Zz", "Zebra", null, R.drawable.zebra, "Z for Zebra")
    ));

    private static final List<LearningItem> BANGLA_VOWELS = Collections.unmodifiableList(Arrays.asList(
            new LearningItem("অ", "অজগর", null, R.drawable.banglavowelimg01, "অজগর"),
            new LearningItem("আ", "আম", null, R.drawable.banglavowelimg02, "আম"),
            new LearningItem("ই", "ইঁদুর", null, R.drawable.rat, "ইঁদুর"),
            new LearningItem("ঈ", "ঈগল", null, R.drawable.eagle, "ঈগল"),
            new LearningItem("উ", "উট", null, R.drawable.banglavowelimg05, "উট"),
            new LearningItem("ঊ", "ঊষা", null, R.drawable.usha, "ঊষা"),
            new LearningItem("ঋ", "ঋষি", null, R.drawable.banglavowelimg07, "ঋষি"),
            new LearningItem("এ", "একতারা", null, R.drawable.banglavowelimg08, "একতারা"),
            new LearningItem("ঐ", "ঐরাবত", null, R.drawable.banglavowelimg09, "ঐরাবত"),
            new LearningItem("ও", "ওজন", null, R.drawable.banglavowelimg10, "ওজন"),
            new LearningItem("ঔ", "ঔষধ", null, R.drawable.banglavowelimg11, "ঔষধ")
    ));

    private static final List<LearningItem> BANGLA_CONSONANTS = Collections.unmodifiableList(Arrays.asList(
            new LearningItem("ক", "কলম", null, R.drawable.kolom, "কলম"),
            new LearningItem("খ", "খাতা", null, R.drawable.khata, "খাতা"),
            new LearningItem("গ", "গাড়ি", null, R.drawable.car, "গাড়ি"),
            new LearningItem("ঘ", "ঘোড়া", null, R.drawable.ghora, "ঘোড়া"),
            new LearningItem("ঙ", "ব্যাঙ", null, R.drawable.bang, "ব্যাঙ"),
            new LearningItem("চ", "চাঁদ", null, R.drawable.chad, "চাঁদ"),
            new LearningItem("ছ", "ছাতা", null, R.drawable.umbrella, "ছাতা"),
            new LearningItem("জ", "জানালা", null, R.drawable.janala, "জানালা"),
            new LearningItem("ঝ", "ঝাড়ু", null, R.drawable.jharu, "ঝাড়ু"),
            new LearningItem("ঞ", "মিঞা", null, R.drawable.miyah, "মিঞা"),
            new LearningItem("ট", "টিয়া", null, R.drawable.tiya, "টিয়া"),
            new LearningItem("ঠ", "ঠেলা", null, R.drawable.thela, "ঠেলা"),
            new LearningItem("ড", "ডালিম", null, R.drawable.dalim, "ডালিম"),
            new LearningItem("ঢ", "ঢোল", null, R.drawable.dhol, "ঢোল"),
            new LearningItem("ণ", "হরিণ", null, R.drawable.horin, "হরিণ"),
            new LearningItem("ত", "তারা", null, R.drawable.star, "তারা"),
            new LearningItem("থ", "থালা", null, R.drawable.plate, "থালা"),
            new LearningItem("দ", "দরজা", null, R.drawable.door, "দরজা"),
            new LearningItem("ধ", "ধনুক", null, R.drawable.dhonuk, "ধনুক"),
            new LearningItem("ন", "নৌকা", null, R.drawable.nouka, "নৌকা"),
            new LearningItem("প", "পেঁপে", null, R.drawable.papaya, "পেঁপে"),
            new LearningItem("ফ", "ফল", null, R.drawable.fol, "ফল"),
            new LearningItem("ব", "বল", null, R.drawable.boll, "বল"),
            new LearningItem("ভ", "ভালুক", null, R.drawable.valuk, "ভালুক"),
            new LearningItem("ম", "মাছ", null, R.drawable.fish2, "মাছ"),
            new LearningItem("য", "যমজ", null, R.drawable.jomoj, "যমজ"),
            new LearningItem("র", "রানি", null, R.drawable.queen, "রানি"),
            new LearningItem("ল", "লাটিম", null, R.drawable.latim, "লাটিম"),
            new LearningItem("শ", "শাকসবজি", null, R.drawable.vegetables, "শাকসবজি"),
            new LearningItem("ষ", "ষাঁড়", null, R.drawable.shar, "ষাঁড়"),
            new LearningItem("স", "সিংহ", null, R.drawable.singho, "সিংহ"),
            new LearningItem("হ", "হাতি", null, R.drawable.oirabot, "হাতি"),
            new LearningItem("ড়", "ঘুড়ি", null, R.drawable.kite, "ঘুড়ি"),
            new LearningItem("ঢ়", "আষাঢ়", null, R.drawable.ashar, "আষাঢ়"),
            new LearningItem("য়", "ময়না", null, R.drawable.moyna, "ময়না"),
            new LearningItem("ৎ", "বিদ্যুৎ", null, R.drawable.light, "বিদ্যুৎ"),
            new LearningItem("ং", "সিংহ", null, R.drawable.singho, "সিংহ"),
            new LearningItem("ঃ", "প্রাতঃকাল", null, R.drawable.usha, "প্রাতঃকাল"),
            new LearningItem("ঁ", "চাঁদ", null, R.drawable.chad, "চাঁদ")
    ));

    private static final List<LearningItem> NUMBERS = Collections.unmodifiableList(Arrays.asList(
            new LearningItem("1 • ১", "One Bird", "একটি পাখি", R.drawable.one, "1, One Bird", "এক, একটি পাখি"),
            new LearningItem("2 • ২", "Two Birds", "দুইটি পাখি", R.drawable.two, "2, Two Birds", "দুই, দুইটি পাখি"),
            new LearningItem("3 • ৩", "Three Birds", "তিনটি পাখি", R.drawable.three, "3, Three Birds", "তিন, তিনটি পাখি"),
            new LearningItem("4 • ৪", "Four Birds", "চারটি পাখি", R.drawable.four, "4, Four Birds", "চার, চারটি পাখি"),
            new LearningItem("5 • ৫", "Five Birds", "পাঁচটি পাখি", R.drawable.five, "5, Five Birds", "পাঁচ, পাঁচটি পাখি"),
            new LearningItem("6 • ৬", "Six Birds", "ছয়টি পাখি", R.drawable.six, "6, Six Birds", "ছয়, ছয়টি পাখি"),
            new LearningItem("7 • ৭", "Seven Birds", "সাতটি পাখি", R.drawable.seven, "7, Seven Birds", "সাত, সাতটি পাখি"),
            new LearningItem("8 • ৮", "Eight Birds", "আটটি পাখি", R.drawable.eight, "8, Eight Birds", "আট, আটটি পাখি"),
            new LearningItem("9 • ৯", "Nine Birds", "নয়টি পাখি", R.drawable.nine, "9, Nine Birds", "নয়, নয়টি পাখি"),
            new LearningItem("10 • ১০", "Ten Birds", "দশটি পাখি", R.drawable.ten, "10, Ten Birds", "দশ, দশটি পাখি")
    ));

    private static final List<Story> STORIES = Collections.unmodifiableList(Arrays.asList(
            new Story(
                    "lion_and_mouse",
                    "সিংহ ও ইঁদুর",
                    "The Lion and the Mouse",
                    R.drawable.lionmouse111,
                    R.drawable.bg_grad_alphabet,
                    Arrays.asList(
                            new StoryPage("প্রথম অংশ", R.drawable.lionmouse111, R.raw.lion_mouse_one),
                            new StoryPage("দ্বিতীয় অংশ", R.drawable.lionmouse222, R.raw.lion_mouse_two),
                            new StoryPage("তৃতীয় অংশ", R.drawable.lionmouse333, R.raw.lion_mouse_three)
                    )
            ),
            new Story(
                    "fox_and_crow",
                    "কাক ও শিয়াল",
                    "The Fox and the Crow",
                    R.drawable.fox_crow_one,
                    R.drawable.bg_grad_quiz,
                    Arrays.asList(
                            new StoryPage("প্রথম অংশ", R.drawable.fox_crow_one, R.raw.foxncrow_one),
                            new StoryPage("দ্বিতীয় অংশ", R.drawable.fox_crow_two, R.raw.foxncrow_two),
                            new StoryPage("তৃতীয় অংশ", R.drawable.fox_crow_three, R.raw.foxncrow_three),
                            new StoryPage("চতুর্থ অংশ", R.drawable.fox_crow_four, R.raw.foxncrow_four),
                            new StoryPage("পঞ্চম অংশ", R.drawable.fox_crow_five, R.raw.foxncrow_five)
                    )
            ),
            new Story(
                    "hare_and_tortoise",
                    "খরগোশ ও কচ্ছপ",
                    "The Hare and the Tortoise",
                    R.drawable.hare_tortoise1,
                    R.drawable.bg_grad_bangla_vowel,
                    Arrays.asList(
                            new StoryPage("প্রথম অংশ", R.drawable.hare_tortoise1, R.raw.hare_tortoise_one),
                            new StoryPage("দ্বিতীয় অংশ", R.drawable.hare_tortoise2, R.raw.hare_tortoise_two),
                            new StoryPage("তৃতীয় অংশ", R.drawable.hare_tortoise3, R.raw.hare_tortoise_three)
                    )
            ),
            new Story(
                    "fox_and_stork",
                    "শিয়াল ও বক",
                    "The Fox and the Stork",
                    R.drawable.foxstork_one,
                    R.drawable.bg_grad_stories,
                    Arrays.asList(
                            new StoryPage("প্রথম অংশ", R.drawable.foxstork_one, R.raw.fox_stork_one),
                            new StoryPage("দ্বিতীয় অংশ", R.drawable.foxstork_two, R.raw.fox_stork_two),
                            new StoryPage("তৃতীয় অংশ", R.drawable.foxstork_three, R.raw.fox_stork_three),
                            new StoryPage("চতুর্থ অংশ", R.drawable.foxstork_four, R.raw.fox_stork_four),
                            new StoryPage("পঞ্চম অংশ", R.drawable.foxstork_five, R.raw.fox_stork_five)
                    )
            ),
            new Story(
                    "thirsty_crow",
                    "তৃষ্ণার্ত কাক",
                    "The Thirsty Crow",
                    R.drawable.crow1,
                    R.drawable.bg_grad_english,
                    Arrays.asList(
                            new StoryPage("প্রথম অংশ", R.drawable.crow1, R.raw.thirsty_crow_one),
                            new StoryPage("দ্বিতীয় অংশ", R.drawable.crow2, R.raw.thirsty_crow_two),
                            new StoryPage("তৃতীয় অংশ", R.drawable.crow3, R.raw.thirsty_crow_three),
                            new StoryPage("চতুর্থ অংশ", R.drawable.crow4, R.raw.thirsty_crow_four)
                    )
            )
    ));

    // Aligned directly with ENGLISH_ALPHABET flashcards so kids are quizzed on words they learned.
    private static final String[] ENGLISH_CORRECT_WORDS = {
            "Apple", "Ball", "Car", "Doll", "Elephant", "Fish",
            "Girl", "Hare", "Ice Cream", "Jacket", "Kite", "Light",
            "Mango", "Nurse", "Orange", "Plate", "Queen", "Rat",
            "Star", "Tree", "Umbrella", "Vegetables", "Window", "X-ray",
            "Yo-yo", "Zebra"
    };

    private static final String[] ENGLISH_WRONG_WORDS = {
            "Apel", "Balll", "Caal", "Dolll", "Elifant", "Fis",
            "Garl", "Haire", "Is-creame", "Jaket", "Kait", "Lait",
            "Manggo", "Nars", "Orenge", "Plait", "Queeen", "Raaat",
            "Staaar", "Trei", "Umbrela", "Vegitebols", "Windous", "X-re",
            "Yi-yi", "Zibra"
    };

    // Aligned with BANGLA_VOWELS and BANGLA_CONSONANTS flashcards (using precomposed Unicode).
    private static final String[] BANGLA_CORRECT_WORDS = {
            "অজগর", "আম", "ইঁদুর", "ঈগল", "উট", "ঊষা", "ঋষি", "একতারা", "ঐরাবত", "ওজন", "ঔষধ",
            "কলম", "খাতা", "গাড়ি", "ঘোড়া", "ব্যাঙ", "চাঁদ", "ছাতা", "জানালা", "ঝাড়ু", "মিঞা", "টিয়া",
            "ঠেলা", "ডালিম", "ঢোল", "হরিণ", "তারা", "থালা", "দরজা", "ধনুক", "নৌকা", "পেঁপে", "ফল",
            "বল", "ভালুক", "মাছ", "যমজ", "রানি", "লাটিম", "শাকসবজি", "ষাঁড়", "সিংহ", "হাতি", "ঘুড়ি",
            "আষাঢ়", "ময়না", "বিদ্যুৎ", "প্রাতঃকাল"
    };

    private static final String[] BANGLA_WRONG_WORDS = {
            "অজাগর", "আমম", "ইডুর", "ঈগোল", "উটট", "ঊশা", "ঋশি", "একটারা", "ঐরাবট", "ওজন্ন", "ঔষদ",
            "কলোম", "খাত্তা", "গারি", "ঘোড়ড়া", "ব্যাঙঙ", "চাঁধ", "ছাত্তা", "জানাল্লা", "ঝারু", "মিআ", "টিআ",
            "ঠেল্লা", "দালিম", "ঢোলল", "হরীন", "টারা", "থাল্লা", "দরঝা", "ধনোক", "নৌক", "পেঁপ", "ফলল",
            "বল্লল", "ভালল্লুক", "মাছছ", "যমোজ", "রানই", "লাতিম", "শাকসবঝি", "ষাঁড়ড়", "সিংঘ", "হাতী", "ঘুরি",
            "আষাঢ়ঢ়", "ময়োনা", "বিদদদ্যুৎ", "প্রাতকাল"
    };

    private LearningRepository() {
        // Utility class
    }

    @NonNull
    public static SharedPreferences getPreferences(@NonNull Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @NonNull
    public static List<LearningItem> getLearningItems(@NonNull Category category) {
        switch (category) {
            case BANGLA_VOWELS:
                return BANGLA_VOWELS;
            case BANGLA_CONSONANTS:
                return BANGLA_CONSONANTS;
            case NUMBERS:
                return NUMBERS;
            case ENGLISH_ALPHABET:
            default:
                return ENGLISH_ALPHABET;
        }
    }

    @NonNull
    public static List<Story> getStories() {
        return STORIES;
    }

    @Nullable
    public static Story getStoryById(@Nullable String storyId) {
        if (storyId == null) {
            return null;
        }
        for (Story story : STORIES) {
            if (story.getId().equals(storyId)) {
                return story;
            }
        }
        return null;
    }

    @NonNull
    public static String[] getQuizCorrectWords(boolean isBangla) {
        return (isBangla ? BANGLA_CORRECT_WORDS : ENGLISH_CORRECT_WORDS).clone();
    }

    @NonNull
    public static String[] getQuizWrongWords(boolean isBangla) {
        return (isBangla ? BANGLA_WRONG_WORDS : ENGLISH_WRONG_WORDS).clone();
    }

    public static int getHighScore(@NonNull Context context, boolean isBangla) {
        return getPreferences(context).getInt(isBangla ? KEY_HIGH_SCORE_BN : KEY_HIGH_SCORE_EN, 0);
    }

    /**
     * Saves the score if it beats the stored high score for the chosen language.
     *
     * @return {@code true} if a new high score was set.
     */
    public static boolean saveHighScoreIfBetter(@NonNull Context context, boolean isBangla, int score) {
        SharedPreferences prefs = getPreferences(context);
        String key = isBangla ? KEY_HIGH_SCORE_BN : KEY_HIGH_SCORE_EN;
        int currentBest = prefs.getInt(key, 0);
        if (score > currentBest) {
            prefs.edit().putInt(key, score).apply();
            return true;
        }
        return false;
    }

    public static boolean isGameMuted(@NonNull Context context) {
        return getPreferences(context).getBoolean(KEY_GAME_MUTED, false);
    }

    public static void setGameMuted(@NonNull Context context, boolean muted) {
        getPreferences(context).edit().putBoolean(KEY_GAME_MUTED, muted).apply();
    }

    public static int getPictureHighScore(@NonNull Context context) {
        return getPreferences(context).getInt(KEY_HIGH_SCORE_PICTURE, 0);
    }

    public static int getPictureHighScore(@NonNull Context context, @NonNull Category category) {
        return getPreferences(context).getInt(KEY_HIGH_SCORE_PICTURE_PREFIX + category.name(), 0);
    }

    public static boolean savePictureHighScoreIfBetter(@NonNull Context context, int score) {
        SharedPreferences prefs = getPreferences(context);
        int currentBest = prefs.getInt(KEY_HIGH_SCORE_PICTURE, 0);
        if (score > currentBest) {
            prefs.edit().putInt(KEY_HIGH_SCORE_PICTURE, score).apply();
            return true;
        }
        return false;
    }

    public static boolean savePictureHighScoreIfBetter(
            @NonNull Context context,
            @NonNull Category category,
            int score
    ) {
        SharedPreferences prefs = getPreferences(context);
        String key = KEY_HIGH_SCORE_PICTURE_PREFIX + category.name();
        int currentCategoryBest = prefs.getInt(key, 0);
        int currentOverallBest = prefs.getInt(KEY_HIGH_SCORE_PICTURE, 0);
        SharedPreferences.Editor editor = null;
        boolean newCategoryBest = false;
        if (score > currentCategoryBest) {
            editor = prefs.edit().putInt(key, score);
            newCategoryBest = true;
        }
        if (score > currentOverallBest) {
            if (editor == null) editor = prefs.edit();
            editor.putInt(KEY_HIGH_SCORE_PICTURE, score);
        }
        if (editor != null) {
            editor.apply();
        }
        return newCategoryBest;
    }
}
