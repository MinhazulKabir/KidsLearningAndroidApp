package cse.sust.kidslearning.util;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;

import java.util.Locale;

import cse.sust.kidslearning.R;

/** Queue one tap during initialization. Never read a card in the wrong language. */
public final class SpeechHelper {
    private final Context context;
    private TextToSpeech tts;
    private boolean initializing = true;
    private boolean ready;
    private String pending;

    public SpeechHelper(Context context, boolean bangla) {
        this.context = context.getApplicationContext();
        tts = new TextToSpeech(this.context, status -> {
            initializing = false;
            if (tts == null) return;
            if (status == TextToSpeech.SUCCESS) {
                Locale locale = bangla ? new Locale("bn", "BD") : Locale.US;
                ready = tts.setLanguage(locale) >= 0
                        || tts.setLanguage(new Locale(locale.getLanguage())) >= 0;
                if (ready) tts.setSpeechRate(0.88f);
            }
            if (pending != null) speak(pending);
            pending = null;
        });
    }

    public void speak(String text) {
        if (initializing) {
            pending = text;
        } else if (!ready || tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "card") == TextToSpeech.ERROR) {
            Toast.makeText(context, R.string.voice_error, Toast.LENGTH_SHORT).show();
        }
    }

    public void stop() {
        pending = null;
        if (ready) tts.stop();
    }

    public void shutdown() {
        stop();
        ready = false;
        tts.shutdown();
        tts = null;
    }
}
