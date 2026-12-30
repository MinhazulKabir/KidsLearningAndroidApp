package cse.sust.kidslearning;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import cse.sust.kidslearning.data.LearningRepository;
import cse.sust.kidslearning.data.LearningRepository.Category;
import cse.sust.kidslearning.data.PictureRound;
import cse.sust.kidslearning.model.LearningItem;

import static org.junit.Assert.*;

public class PictureRoundTest {
    @Test
    public void everyRoundHasFiveUniqueTargetsAndOneUnambiguousAnswerPerQuestion() {
        for (Category category : Category.values()) {
            for (int seed = 0; seed < 100; seed++) {
                PictureRound round = new PictureRound(category, seed);
                PictureRound restored = new PictureRound(category, seed);
                Set<String> targets = new HashSet<>();
                for (int i = 0; i < PictureRound.SIZE; i++) {
                    assertTrue(targets.add(round.target(i).getWord()));
                    assertEquals(round.target(i), restored.target(i));
                    List<LearningItem> options = round.options(i);
                    assertEquals(options, restored.options(i));
                    assertTrue(options.contains(round.target(i)));
                    assertEquals(3, options.size());
                    assertEquals(3, options.stream().map(LearningItem::getWord).distinct().count());
                    assertEquals(3, options.stream().map(LearningItem::getImageRes).distinct().count());
                }
            }
        }
    }

    @Test
    public void correctionPairsDoNotOverlapAndCannotBeMutatedByCallers() {
        for (boolean bangla : new boolean[]{true, false}) {
            String[] good = LearningRepository.getQuizCorrectWords(bangla);
            String[] bad = LearningRepository.getQuizWrongWords(bangla);
            for (String wrong : bad) assertFalse(java.util.Arrays.asList(good).contains(wrong));
            good[0] = bad[0];
            assertNotEquals(bad[0], LearningRepository.getQuizCorrectWords(bangla)[0]);
        }
    }
}
