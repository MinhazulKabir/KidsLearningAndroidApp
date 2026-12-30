package cse.sust.kidslearning;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import cse.sust.kidslearning.data.LearningRepository;
import cse.sust.kidslearning.data.LearningRepository.Category;
import cse.sust.kidslearning.model.LearningItem;
import cse.sust.kidslearning.model.Story;
import cse.sust.kidslearning.model.StoryPage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests verifying completeness and integrity of all educational datasets.
 */
public class LearningRepositoryTest {

    @Test
    public void alphabetAndNumberCountsAreComplete() {
        assertEquals(26, LearningRepository.getLearningItems(Category.ENGLISH_ALPHABET).size());
        assertEquals(11, LearningRepository.getLearningItems(Category.BANGLA_VOWELS).size());
        assertEquals(39, LearningRepository.getLearningItems(Category.BANGLA_CONSONANTS).size());
        assertEquals(10, LearningRepository.getLearningItems(Category.NUMBERS).size());
    }

    @Test
    public void allLearningItemsHaveValidContent() {
        for (Category category : Category.values()) {
            for (LearningItem item : LearningRepository.getLearningItems(category)) {
                assertFalse(item.getSymbol().trim().isEmpty());
                assertFalse(item.getWord().trim().isEmpty());
                assertFalse(item.getSpeechText().trim().isEmpty());
                assertTrue(item.getImageRes() != 0);
            }
        }
    }

    @Test
    public void banglaConsonantsDoNotReuseHorinForHo() {
        LearningItem murdhannoNo = null;
        LearningItem ho = null;
        for (LearningItem item : LearningRepository.getLearningItems(Category.BANGLA_CONSONANTS)) {
            if ("ণ".equals(item.getSymbol())) murdhannoNo = item;
            if ("হ".equals(item.getSymbol())) ho = item;
        }
        assertNotNull(murdhannoNo);
        assertNotNull(ho);
        assertNotEquals(murdhannoNo.getWord(), ho.getWord());
        assertNotEquals(murdhannoNo.getImageRes(), ho.getImageRes());
    }

    @Test
    public void storiesHaveUniqueIdsAndUniqueAudioPerPage() {
        List<Story> stories = LearningRepository.getStories();
        assertEquals(5, stories.size());

        Set<String> ids = new HashSet<>();
        Set<Integer> audioResources = new HashSet<>();

        for (Story story : stories) {
            assertTrue("Duplicate story id: " + story.getId(), ids.add(story.getId()));
            assertNotNull(LearningRepository.getStoryById(story.getId()));
            assertFalse(story.getPages().isEmpty());

            for (StoryPage page : story.getPages()) {
                assertTrue("Duplicate audio resource across story pages", audioResources.add(page.getAudioRes()));
                assertTrue(page.getImageRes() != 0);
            }
        }
    }

    @Test
    public void quizWordBanksAreNonEmptyAndNormalized() {
        assertEquals(
                LearningRepository.getQuizCorrectWords(false).length,
                LearningRepository.getQuizWrongWords(false).length
        );
        assertEquals(
                LearningRepository.getQuizCorrectWords(true).length,
                LearningRepository.getQuizWrongWords(true).length
        );
        assertTrue(LearningRepository.getQuizCorrectWords(false).length >= 26);
        assertTrue(LearningRepository.getQuizCorrectWords(true).length >= 48);

        for (String word : LearningRepository.getQuizCorrectWords(true)) {
            assertFalse("Decomposed nukta found in correct word: " + word, word.contains("\u09BC"));
        }
        for (String word : LearningRepository.getQuizWrongWords(true)) {
            assertFalse("Decomposed nukta found in wrong word: " + word, word.contains("\u09BC"));
        }
    }
}
