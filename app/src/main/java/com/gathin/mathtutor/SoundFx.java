package com.gathin.mathtutor;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lightweight procedural PCM chime synthesizer using Android AudioTrack.
 * Zero audio asset files; runs off the UI thread.
 */
final class SoundFx {

    private static final int SAMPLE_RATE = 22050;
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();

    private SoundFx() {}

    static void playCorrect(boolean enabled) {
        if (!enabled) return;
        playNotes(new double[]{523.25, 659.25, 783.99}, 95, 0.22f); // C5-E5-G5
    }

    static void playUnlock(boolean enabled) {
        if (!enabled) return;
        playNotes(new double[]{523.25, 659.25, 783.99, 1046.50}, 115, 0.25f); // C5-E5-G5-C6
    }

    static void playEncourage(boolean enabled) {
        if (!enabled) return;
        playNotes(new double[]{392.00, 440.00}, 110, 0.16f); // Gentle G4-A4 nudge
    }

    static void playClick(boolean enabled) {
        if (!enabled) return;
        playNotes(new double[]{660.0}, 35, 0.10f);
    }

    private static void playNotes(double[] freqs, int noteMs, float gain) {
        EXEC.execute(() -> {
            try {
                int samplesPerNote = (SAMPLE_RATE * noteMs) / 1000;
                int totalSamples = samplesPerNote * freqs.length;
                short[] pcm = new short[totalSamples];

                for (int n = 0; n < freqs.length; n++) {
                    double freq = freqs[n];
                    int offset = n * samplesPerNote;
                    for (int i = 0; i < samplesPerNote; i++) {
                        double t = i / (double) SAMPLE_RATE;
                        double env = Math.sin(Math.PI * i / samplesPerNote);
                        double sample = Math.sin(2.0 * Math.PI * freq * t) * env * gain;
                        pcm[offset + i] = (short) (sample * Short.MAX_VALUE);
                    }
                }

                AudioTrack track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(SAMPLE_RATE)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(pcm.length * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build();
                track.write(pcm, 0, pcm.length);
                track.play();
                Thread.sleep((long) freqs.length * noteMs + 40L);
                track.release();
            } catch (Throwable ignored) {
                // Ignore audio errors on headless/test devices
            }
        });
    }
}
