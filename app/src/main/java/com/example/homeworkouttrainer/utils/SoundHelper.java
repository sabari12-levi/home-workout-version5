package com.example.homeworkouttrainer.utils;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;

/**
 * Plays short confirmation tones during a workout. Gated by the user's
 * Sound setting. Uses ToneGenerator — no audio files or permissions needed.
 */
public class SoundHelper {

    private static ToneGenerator toneGenerator;

    private static ToneGenerator getToneGenerator() {
        if (toneGenerator == null) {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80);
        }
        return toneGenerator;
    }

    public static void playConfirmTone(Context context) {
        if (!new SettingsPreferences(context).isSoundEnabled()) return;
        getToneGenerator().startTone(ToneGenerator.TONE_PROP_BEEP, 150);
    }

    public static void playFinishTone(Context context) {
        if (!new SettingsPreferences(context).isSoundEnabled()) return;
        getToneGenerator().startTone(ToneGenerator.TONE_PROP_ACK, 300);
    }
}
