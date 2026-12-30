package cse.sust.kidslearning.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import cse.sust.kidslearning.model.LearningItem;

/** A seed recreates every choice in the same order after rotation or process death. */
public final class PictureRound {
    public static final int SIZE = 5;
    private final List<LearningItem> targets = new ArrayList<>();
    private final List<List<LearningItem>> choices = new ArrayList<>();

    public PictureRound(LearningRepository.Category category, long seed) {
        Random random = new Random(seed);
        List<LearningItem> pool = new ArrayList<>(LearningRepository.getLearningItems(category));
        Collections.shuffle(pool, random);
        for (LearningItem item : pool) {
            if (distinct(targets, item)) targets.add(item);
            if (targets.size() == SIZE) break;
        }
        for (LearningItem target : targets) {
            List<LearningItem> options = new ArrayList<>();
            options.add(target);
            Collections.shuffle(pool, random);
            for (LearningItem option : pool) {
                if (distinct(options, option)) options.add(option);
                if (options.size() == 3) break;
            }
            Collections.shuffle(options, random);
            choices.add(Collections.unmodifiableList(options));
        }
    }

    // Some Bangla cards illustrate different letters with the same animal.
    private static boolean distinct(List<LearningItem> items, LearningItem next) {
        for (LearningItem item : items) {
            if (item.getWord().equals(next.getWord()) || item.getImageRes() == next.getImageRes()) {
                return false;
            }
        }
        return true;
    }

    public LearningItem target(int index) {
        return targets.get(index);
    }

    public List<LearningItem> options(int index) {
        return choices.get(index);
    }
}
