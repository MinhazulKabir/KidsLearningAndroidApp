package cse.sust.kidslearning.util;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Locale;

import cse.sust.kidslearning.R;

/** Thread-safe Text-to-Speech helper with transient AudioFocus and regional Bangla fallbacks. */
public final class SpeechHelper {
    private final Context appContext;
    private final WeakReference<Context> uiContextRef;
    private final AudioManager audioManager;
    private final AudioFocusRequest audioFocusRequest;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private TextToSpeech tts;
    private boolean initializing = true;
    private boolean ready;
    private String pending;

    public SpeechHelper(Context context, boolean bangla) {
        this.appContext = context.getApplicationContext();
        this.uiContextRef = new WeakReference<>(context);
        this.audioManager = (AudioManager) this.appContext.getSystemService(Context.AUDIO_SERVICE);
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build();
        this.audioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attributes)
                .build();

        tts = new TextToSpeech(this.appContext, status -> {
            String queued;
            synchronized (SpeechHelper.this) {
                initializing = false;
                if (tts == null) {
                    pending = null;
                    return;
                }
                if (status == TextToSpeech.SUCCESS) {
                    ready = selectLanguage(tts, bangla);
                    if (ready) {
                        tts.setSpeechRate(0.88f);
                        tts.setAudioAttributes(attributes);
                        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                            @Override
                            public void onStart(String utteranceId) {}

                            @Override
                            public void onDone(String utteranceId) {
                                abandonAudioFocus();
                            }

                            @Override
                            @Deprecated
                            public void onError(String utteranceId) {
                                abandonAudioFocus();
                            }

                            @Override
                            public void onError(String utteranceId, int errorCode) {
                                abandonAudioFocus();
                            }
                        });
                    }
                }
                queued = pending;
                pending = null;
            }
            if (queued != null) {
                mainHandler.post(() -> speak(queued));
            }
        });
    }

    private static boolean selectLanguage(TextToSpeech engine, boolean bangla) {
        if (bangla) {
            return isAvailable(engine.setLanguage(Locale.forLanguageTag("bn-BD")))
                    || isAvailable(engine.setLanguage(Locale.forLanguageTag("bn-IN")))
                    || isAvailable(engine.setLanguage(Locale.forLanguageTag("bn")));
        }
        return isAvailable(engine.setLanguage(Locale.US))
                || isAvailable(engine.setLanguage(Locale.ENGLISH));
    }

    private static boolean isAvailable(int result) {
        return result >= TextToSpeech.LANG_AVAILABLE;
    }

    private void requestAudioFocus() {
        if (audioManager != null) {
            audioManager.requestAudioFocus(audioFocusRequest);
        }
    }

    private void abandonAudioFocus() {
        if (audioManager != null) {
            audioManager.abandonAudioFocusRequest(audioFocusRequest);
        }
    }

    private void showVoiceErrorToast() {
        mainHandler.post(() -> {
            Context toastContext = uiContextRef.get();
            if (toastContext == null) {
                toastContext = appContext;
            }
            Toast.makeText(toastContext, R.string.voice_error, Toast.LENGTH_SHORT).show();
        });
    }

    public synchronized void speak(String text) {
        if (tts == null) return;
        if (initializing) {
            pending = text;
            return;
        }
        if (!ready) {
            showVoiceErrorToast();
            return;
        }
        requestAudioFocus();
        if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "card") == TextToSpeech.ERROR) {
            abandonAudioFocus();
            showVoiceErrorToast();
        }
    }

    public synchronized void stop() {
        pending = null;
        if (ready && tts != null) {
            tts.stop();
        }
        abandonAudioFocus();
    }

    public synchronized void shutdown() {
        stop();
        ready = false;
        initializing = false;
        if (tts != null) {
            tts.shutdown();
            tts = null;
        }
    }
}
