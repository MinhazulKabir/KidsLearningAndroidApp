package cse.sust.kidslearning.ui;

import android.content.Intent;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import cse.sust.kidslearning.R;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {29, 35})
public class WordCatchGameTest {

    @Test
    public void wrongWordSwitchesLaneOnRespawn() {
        Intent intent = WordCatchGameActivity.createIntent(RuntimeEnvironment.getApplication(), false);
        try (var controller = Robolectric.buildActivity(WordCatchGameActivity.class, intent).setup()) {
            WordCatchGameActivity activity = controller.get();
            activity.findViewById(R.id.btnStartGame).performClick();

            int initialLane = activity.getWrongWordLaneForTest();
            assertTrue(initialLane >= 0 && initialLane < WordCatchGameActivity.LANE_COUNT);

            activity.triggerWrongWordRespawnForTest();
            int nextLane = activity.getWrongWordLaneForTest();
            assertTrue(nextLane >= 0 && nextLane < WordCatchGameActivity.LANE_COUNT);
            assertNotEquals("Wrong word should move to a different lane on respawn", initialLane, nextLane);
        }
    }
}
