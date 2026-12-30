package cse.sust.kidslearning.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import cse.sust.kidslearning.data.LearningRepository.Category;
import cse.sust.kidslearning.model.LearningItem;

/** The displayed symbol, unlike a resource ID or list index, survives APK updates. */
public final class StudyProgress {
    private final SharedPreferences prefs;

    public StudyProgress(Context context) {
        prefs = LearningRepository.getPreferences(context);
    }

    public static final class Card {
        public final Category category;
        public final int index;
        public final LearningItem item;
        private final String key;

        public Card(Category category, int index) {
            this.category = category;
            this.index = index;
            this.item = LearningRepository.getLearningItems(category).get(index);
            this.key = category.name() + "/" + item.getSymbol();
        }

        public String label() {
            return item.getSymbol() + " · " + item.getWord();
        }
    }

    public void visit(Card card) {
        prefs.edit().putBoolean("seen/" + card.key, true).putString("last", card.key).apply();
    }

    public boolean isStarred(Card card) {
        return prefs.getBoolean("star/" + card.key, false);
    }

    public void toggleStar(Card card) {
        prefs.edit().putBoolean("star/" + card.key, !isStarred(card)).apply();
    }

    public static final class Summary {
        public final List<Card> stars = new ArrayList<>();
        public Card last;
        public int total;
        public int seen;
    }

    public Summary summary() {
        Summary result = new Summary();
        Map<String, ?> all = prefs.getAll();
        Object rawLast = all.get("last");
        String lastKey = rawLast instanceof String ? (String) rawLast : "";

        for (Category category : Category.values()) {
            List<LearningItem> items = LearningRepository.getLearningItems(category);
            int size = items.size();
            result.total += size;
            String prefix = category.name() + "/";
            for (int i = 0; i < size; i++) {
                String key = prefix + items.get(i).getSymbol();
                if (all.containsKey("seen/" + key)) {
                    result.seen++;
                }
                boolean starred = Boolean.TRUE.equals(all.get("star/" + key));
                boolean isLast = key.equals(lastKey);
                if (starred || isLast) {
                    Card card = new Card(category, i);
                    if (starred) result.stars.add(card);
                    if (isLast) result.last = card;
                }
            }
        }
        return result;
    }

    public void rememberPart(String storyId, int part) {
        prefs.edit().putInt("part/" + storyId, part).apply();
    }

    public int lastPart(String storyId, int count) {
        int part = prefs.getInt("part/" + storyId, 0);
        return part >= 0 && part < count ? part : 0;
    }
}
