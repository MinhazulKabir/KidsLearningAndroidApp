package cse.sust.kidslearning.util;

import android.content.Context;
import android.speech.tts.TextToSpeech;

import androidx.annotation.NonNull;

import java.util.Locale;

/**
 * Safe wrapper around Android's built-in TextToSpeech for pronouncing flashcards.
 * Gracefully handles devices without a Bangla or English TTS voice installed.
 */
public final class SpeechHelper {

    private TextToSpeech tts;
    private boolean isReady;

    public SpeechHelper(@NonNull Context context, boolean useBangla) {
        Locale targetLocale = useBangla ? new Locale("bn", "BD") : Locale.US;
        tts = new TextToSpeech(context.getApplicationContext(), status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                int result = tts.setLanguage(targetLocale);
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    if (useBangla) {
                        // Try generic Bengali locale before falling back
                        tts.setLanguage(new Locale("bn"));
                    } else {
                        tts.setLanguage(Locale.getDefault());
                    }
                }
                tts.setSpeechRate(0.88f);
                isReady = true;
            }
        });
    }

    public void speak(@NonNull String text) {
        if (isReady && tts != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kids_learning_utterance");
        }
    }

    public void stop() {
        if (tts != null) {
            tts.stop();
        }
    }

    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
            isReady = false;
        }
    }
}
