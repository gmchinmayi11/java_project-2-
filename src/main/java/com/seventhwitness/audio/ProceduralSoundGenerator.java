package com.seventhwitness.audio;

import com.jme3.audio.AudioBuffer;
import com.jme3.util.BufferUtils;

import java.nio.ByteBuffer;
import java.util.Random;

/**
 * Synthesizes 16-bit mono PCM AudioBuffers directly in memory for footsteps,
 * doors, drawers, paper rustling, ambient room drone, suspense score, and
 * Elena's recorded chimes—requiring zero external audio downloads.
 */
public final class ProceduralSoundGenerator {
    private static final int SAMPLE_RATE = 22050;

    private ProceduralSoundGenerator() {}

    public static AudioBuffer createFootstep() {
        return createNoiseBurst(0.11, 140.0, 0.35);
    }

    public static AudioBuffer createDoorSound() {
        return createSweep(0.45, 160.0, 78.0, 0.40);
    }

    public static AudioBuffer createDrawerSound() {
        return createNoiseBurst(0.32, 260.0, 0.30);
    }

    public static AudioBuffer createPaperSound() {
        return createNoiseBurst(0.18, 950.0, 0.22);
    }

    public static AudioBuffer createClickSound() {
        return createTone(0.06, 620.0, 0.25, true);
    }

    public static AudioBuffer createPuzzleSolvedSound() {
        return createChord(0.75, new double[]{329.63, 440.0, 523.25}, 0.32);
    }

    public static AudioBuffer createErrorSound() {
        return createTone(0.24, 165.0, 0.32, true);
    }

    public static AudioBuffer createRecordingChime() {
        return createChord(1.6, new double[]{261.63, 329.63, 392.0, 493.88}, 0.28);
    }

    public static AudioBuffer createAmbientDrone(double baseHz) {
        int samples = SAMPLE_RATE * 6;
        ByteBuffer buf = BufferUtils.createByteBuffer(samples * 2);
        for (int i = 0; i < samples; i++) {
            double t = i / (double) SAMPLE_RATE;
            double loopFade = Math.sin(Math.PI * i / samples);
            double lfo = 0.65 + 0.35 * Math.sin(2.0 * Math.PI * 0.25 * t);
            double w = (Math.sin(2.0 * Math.PI * baseHz * t) * 0.55
                    + Math.sin(2.0 * Math.PI * (baseHz * 1.5) * t) * 0.28
                    + Math.sin(2.0 * Math.PI * (baseHz * 2.01) * t) * 0.17)
                    * lfo * (0.25 + 0.75 * loopFade);
            putSample(buf, w * 0.16);
        }
        return toBuffer(buf);
    }

    public static AudioBuffer createSuspenseMusicLoop() {
        int samples = SAMPLE_RATE * 8;
        ByteBuffer buf = BufferUtils.createByteBuffer(samples * 2);
        double[] notes = {220.0, 261.63, 246.94, 196.0};
        for (int i = 0; i < samples; i++) {
            double t = i / (double) SAMPLE_RATE;
            int bar = Math.min(notes.length - 1, (int) (t / 2.0));
            double localT = t - bar * 2.0;
            double env = Math.exp(-localT * 1.4) * Math.min(1.0, localT * 12.0);
            double note = notes[bar];
            double pad = Math.sin(2.0 * Math.PI * (note * 0.5) * t) * 0.35
                    + Math.sin(2.0 * Math.PI * note * t) * 0.45 * env
                    + Math.sin(2.0 * Math.PI * (note * 1.498) * t) * 0.20 * env;
            putSample(buf, pad * 0.18);
        }
        return toBuffer(buf);
    }

    private static AudioBuffer createTone(double duration, double freq, double gain, boolean decay) {
        int samples = (int) (SAMPLE_RATE * duration);
        ByteBuffer buf = BufferUtils.createByteBuffer(samples * 2);
        for (int i = 0; i < samples; i++) {
            double t = i / (double) SAMPLE_RATE;
            double env = decay ? Math.exp(-t * (6.0 / duration)) : 1.0;
            double w = Math.sin(2.0 * Math.PI * freq * t) * env;
            putSample(buf, w * gain);
        }
        return toBuffer(buf);
    }

    private static AudioBuffer createSweep(double duration, double startHz, double endHz, double gain) {
        int samples = (int) (SAMPLE_RATE * duration);
        ByteBuffer buf = BufferUtils.createByteBuffer(samples * 2);
        double phase = 0.0;
        for (int i = 0; i < samples; i++) {
            double progress = i / (double) samples;
            double freq = startHz + (endHz - startHz) * progress;
            phase += 2.0 * Math.PI * freq / SAMPLE_RATE;
            double env = Math.sin(Math.PI * progress);
            putSample(buf, Math.sin(phase) * env * gain);
        }
        return toBuffer(buf);
    }

    private static AudioBuffer createNoiseBurst(double duration, double bodyHz, double gain) {
        int samples = (int) (SAMPLE_RATE * duration);
        ByteBuffer buf = BufferUtils.createByteBuffer(samples * 2);
        Random rnd = new Random((long) (duration * 10000 + bodyHz));
        double lp = 0.0;
        for (int i = 0; i < samples; i++) {
            double t = i / (double) SAMPLE_RATE;
            double progress = i / (double) samples;
            double env = Math.sin(Math.PI * Math.pow(progress, 0.6));
            double white = rnd.nextDouble() * 2.0 - 1.0;
            lp = lp * 0.65 + white * 0.35;
            double body = Math.sin(2.0 * Math.PI * bodyHz * t) * 0.45;
            putSample(buf, (lp * 0.65 + body) * env * gain);
        }
        return toBuffer(buf);
    }

    private static AudioBuffer createChord(double duration, double[] freqs, double gain) {
        int samples = (int) (SAMPLE_RATE * duration);
        ByteBuffer buf = BufferUtils.createByteBuffer(samples * 2);
        for (int i = 0; i < samples; i++) {
            double t = i / (double) SAMPLE_RATE;
            double env = Math.min(1.0, t * 18.0) * Math.exp(-t * (2.6 / duration));
            double sum = 0.0;
            for (double f : freqs) {
                sum += Math.sin(2.0 * Math.PI * f * t);
            }
            putSample(buf, (sum / freqs.length) * env * gain);
        }
        return toBuffer(buf);
    }

    private static void putSample(ByteBuffer buf, double normalized) {
        double clamped = Math.max(-0.98, Math.min(0.98, normalized));
        short s = (short) (clamped * Short.MAX_VALUE);
        buf.put((byte) (s & 0xFF));
        buf.put((byte) ((s >> 8) & 0xFF));
    }

    private static AudioBuffer toBuffer(ByteBuffer buf) {
        buf.flip();
        AudioBuffer ab = new AudioBuffer();
        ab.setupFormat(1, 16, SAMPLE_RATE);
        ab.updateData(buf);
        return ab;
    }
}
