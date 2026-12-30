package cse.sust.kidslearning.util;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

import androidx.annotation.NonNull;

import cse.sust.kidslearning.R;

/**
 * Lightweight, lifecycle-safe game sound effects manager.
 */
public final class SoundPlayer {

    private final SoundPool soundPool;
    private final int hitSoundId;
    private final int overSoundId;
    private volatile boolean hitLoaded;
    private volatile boolean overLoaded;
    private volatile boolean released;

    public SoundPlayer(@NonNull Context context) {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setAudioAttributes(attributes)
                .setMaxStreams(2)
                .build();

        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            if (status == 0) {
                if (sampleId == hitSoundId) {
                    hitLoaded = true;
                } else if (sampleId == overSoundId) {
                    overLoaded = true;
                }
            }
        });

        hitSoundId = soundPool.load(context, R.raw.hit, 1);
        overSoundId = soundPool.load(context, R.raw.over, 1);
    }

    public void playHitSound() {
        if (!released && hitLoaded) {
            soundPool.play(hitSoundId, 1.0f, 1.0f, 1, 0, 1.0f);
        }
    }

    public void playOverSound() {
        if (!released && overLoaded) {
            soundPool.play(overSoundId, 1.0f, 1.0f, 1, 0, 1.0f);
        }
    }

    public void release() {
        if (!released) {
            released = true;
            hitLoaded = false;
            overLoaded = false;
            soundPool.release();
        }
    }
}
