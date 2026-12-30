package cse.sust.kidslearning;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AlertDialog;
import androidx.viewpager2.widget.ViewPager2;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import cse.sust.kidslearning.data.LearningRepository.Category;
import cse.sust.kidslearning.data.StudyProgress;
import cse.sust.kidslearning.ui.GameResultActivity;
import cse.sust.kidslearning.ui.LearningPagerActivity;
import cse.sust.kidslearning.ui.MainActivity;
import cse.sust.kidslearning.ui.PictureQuizActivity;
import cse.sust.kidslearning.ui.StoryReaderActivity;
import cse.sust.kidslearning.ui.WordCatchGameActivity;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {29, 35})
public class ScreenTest {
    @Test
    @Config(qualifiers = "bn-w320dp-h568dp-port-mdpi")
    public void compactBanglaDashboard() {
        verifyDashboard();
    }

    @Test
    @Config(qualifiers = "w800dp-h1100dp-port-mdpi")
    public void tabletDashboard() {
        verifyDashboard();
    }

    private void verifyDashboard() {
        try (var controller = Robolectric.buildActivity(MainActivity.class).setup()) {
            MainActivity activity = controller.get();
            for (int id : new int[]{R.id.cardAlphabet, R.id.cardNumbers, R.id.cardStories, R.id.cardQuiz}) {
                View card = activity.findViewById(id);
                assertTrue(card.isClickable());
                assertTrue(card.getHeight() >= 48);
                assertTrue(card.getWidth() >= 48);
            }
            View numbers = activity.findViewById(R.id.cardNumbers);
            assertTrue(activity.findViewById(R.id.cardAlphabet).getRight() <= numbers.getLeft());
            View firstRow = (View) numbers.getParent();
            View secondRow = (View) activity.findViewById(R.id.cardQuiz).getParent();
            assertTrue(firstRow.getBottom() <= secondRow.getTop());
        }
    }

    @Test
    public void cardsKeepUniqueProgressAndStars() {
        Intent intent = LearningPagerActivity.createIntent(RuntimeEnvironment.getApplication(), Category.NUMBERS);
        try (var controller = Robolectric.buildActivity(LearningPagerActivity.class, intent).setup()) {
            LearningPagerActivity activity = controller.get();
            ViewPager2 pager = activity.findViewById(R.id.viewPager);
            StudyProgress progress = new StudyProgress(activity);
            pager.setCurrentItem(3, false);
            activity.findViewById(R.id.btnStar).performClick();
            assertEquals(3, progress.summary().stars.get(0).index);
            pager.setCurrentItem(4, false);
            int seen = progress.summary().seen;
            pager.setCurrentItem(3, false);
            assertEquals(seen, progress.summary().seen);
            assertEquals(3, progress.summary().last.index);
            activity.findViewById(R.id.btnStar).performClick();
            assertTrue(progress.summary().stars.isEmpty());
        }
    }

    @Test
    @Config(qualifiers = "w640dp-h320dp-land-mdpi")
    public void shortLandscapeReaderKeepsPictureBesidePlayerAndRemembersPart() {
        Intent intent = StoryReaderActivity.createIntent(RuntimeEnvironment.getApplication(), "thirsty_crow");
        try (var controller = Robolectric.buildActivity(StoryReaderActivity.class, intent).setup()) {
            StoryReaderActivity activity = controller.get();
            ViewPager2 pager = activity.findViewById(R.id.viewPager);
            assertTrue(pager.getHeight() > 100);
            assertTrue(pager.getRight() <= activity.findViewById(R.id.audioControlsCard).getLeft());
            pager.setCurrentItem(2, false);
        }
        try (var controller = Robolectric.buildActivity(StoryReaderActivity.class, intent).setup()) {
            ViewPager2 pager = controller.get().findViewById(R.id.viewPager);
            assertEquals(2, pager.getCurrentItem());
        }
    }

    @Test
    public void storyReaderDoesNotAutoPlayAfterPauseResumeAndSaveState() {
        Intent intent = StoryReaderActivity.createIntent(RuntimeEnvironment.getApplication(), "thirsty_crow");
        try (var controller = Robolectric.buildActivity(StoryReaderActivity.class, intent).setup()) {
            controller.pause().resume();
            Bundle saved = new Bundle();
            controller.saveInstanceState(saved);
            assertFalse(saved.getBoolean("was_playing", false));
        }
    }

    @Test
    public void pictureQuizRequiresAnAnswerAndFinishesAfterFiveQuestions() {
        try (var controller = Robolectric.buildActivity(PictureQuizActivity.class).setup()) {
            PictureQuizActivity activity = controller.get();
            AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
            dialog.getListView().performItemClick(null, 0, 0);
            View first = activity.findViewById(R.id.first);
            View next = activity.findViewById(R.id.next);
            for (int question = 0; question < 5; question++) {
                assertTrue(first.isEnabled());
                assertEquals(View.INVISIBLE, next.getVisibility());
                first.performClick();
                assertFalse(first.isEnabled());
                assertEquals(View.VISIBLE, next.getVisibility());
                next.performClick();
            }
            assertEquals(View.GONE, first.getVisibility());
            assertEquals(activity.getString(R.string.again),
                    ((android.widget.TextView) next).getText().toString());
        }
    }

    @Test
    public void gameCanPauseAndMute() {
        Intent intent = WordCatchGameActivity.createIntent(RuntimeEnvironment.getApplication(), true);
        try (var controller = Robolectric.buildActivity(WordCatchGameActivity.class, intent).setup()) {
            WordCatchGameActivity activity = controller.get();
            View overlay = activity.findViewById(R.id.startOverlay);
            activity.findViewById(R.id.btnStartGame).performClick();
            assertEquals(View.GONE, overlay.getVisibility());
            activity.findViewById(R.id.btnPauseGame).performClick();
            assertEquals(View.VISIBLE, overlay.getVisibility());
            ImageButton sound = activity.findViewById(R.id.btnSound);
            sound.performClick();
            assertEquals(activity.getString(R.string.unmute), sound.getContentDescription());
        }
    }

    @Test
    public void gameResultHidesEmptyCorrection() {
        Intent intent = GameResultActivity.createIntent(RuntimeEnvironment.getApplication(), 25, false, "");
        try (var controller = Robolectric.buildActivity(GameResultActivity.class, intent).setup()) {
            GameResultActivity activity = controller.get();
            assertEquals(View.GONE, activity.findViewById(R.id.tvCorrection).getVisibility());
        }
    }

    @Test
    @Config(qualifiers = "bn-w360dp-h640dp-port-mdpi")
    public void pictureQuizShowsBanglaNumbersAndCanMute() {
        try (var controller = Robolectric.buildActivity(PictureQuizActivity.class).setup()) {
            PictureQuizActivity activity = controller.get();
            AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
            dialog.getListView().performItemClick(null, 3, 0);
            android.widget.TextView first = activity.findViewById(R.id.first);
            assertTrue(first.getText().toString().contains("পাখি"));
            ImageButton sound = activity.findViewById(R.id.btnSound);
            sound.performClick();
            assertEquals(activity.getString(R.string.unmute), sound.getContentDescription());
        }
    }
}
