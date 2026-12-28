package com.fluidmotion.app;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.media.audiofx.Visualizer;
import android.util.Log;

/**
 * Dual-source Music & Audio Reactor for Fluidia:
 *
 * 1. System Output Mix via Visualizer(0):
 *    Captures the actual digital FFT/waveform of Spotify, YouTube Music, or any
 *    playing media — even with Bluetooth/wired headphones in a quiet room.
 * 2. Microphone via AudioRecord(MIC):
 *    Universal fallback when a device ROM or audio session blocks Visualizer(0).
 *
 * In AUDIO_SRC_AUTO mode, Fluidia tries Visualizer(0) first and automatically
 * switches to Microphone if Visualizer fails to initialize or outputs pure
 * silence while AudioManager.isMusicActive() is true.
 */
public class AudioReactor {
    private static final String TAG = "FluidiaAudio";

    public interface Listener {
        void onLevels(float bass, float mid, float treble, float energy, boolean beat);
    }

    public interface SourceListener {
        void onSourceChanged(String statusLabel);
    }

    public static final int WAVE_SAMPLES = 64;

    private final Context appCtx;
    private final Listener listener;
    private SourceListener sourceListener;

    private volatile boolean running = false;
    private volatile int requestedMode = FluidConfig.AUDIO_SRC_AUTO;
    private volatile String activeSourceLabel = "Off";

    // Thread-safe 64-sample live waveform [-1..1] + smoothed FFT/band envelope
    private final Object waveLock = new Object();
    private final float[] sharedWave = new float[WAVE_SAMPLES];
    private final float[] visWave = new float[WAVE_SAMPLES];
    private final float[] micWave = new float[WAVE_SAMPLES];

    // System Output Visualizer
    private Visualizer visualizer;
    private volatile long visStartMs = 0L;
    private volatile long lastNonZeroVisMs = 0L;
    private float visSmoothBass = 0f, visSmoothMid = 0f, visSmoothTreble = 0f, visSmoothEnergy = 0f;
    private float visAvgEnergy = 0.06f;
    private long visLastBeatMs = 0L;

    // Microphone AudioRecord fallback
    private Thread micThread;
    private AudioRecord recorder;

    public AudioReactor(Listener listener) {
        this(null, listener);
    }

    public AudioReactor(Context ctx, Listener listener) {
        this.appCtx = ctx != null ? ctx.getApplicationContext() : null;
        this.listener = listener;
    }

    public void setSourceListener(SourceListener sl) {
        this.sourceListener = sl;
    }

    public boolean isRunning() {
        return running;
    }

    public String getActiveSourceLabel() {
        return activeSourceLabel;
    }

    /** Copy latest smoothed 64-sample waveform [-1..1] into dst (zero allocation). */
    public void copyWaveform(float[] dst) {
        if (dst == null || dst.length == 0) return;
        int n = Math.min(WAVE_SAMPLES, dst.length);
        synchronized (waveLock) {
            System.arraycopy(sharedWave, 0, dst, 0, n);
        }
    }

    private void publishWave(float[] src) {
        synchronized (waveLock) {
            System.arraycopy(src, 0, sharedWave, 0, WAVE_SAMPLES);
        }
    }

    private void clearWave() {
        synchronized (waveLock) {
            for (int i = 0; i < WAVE_SAMPLES; i++) {
                sharedWave[i] = 0f;
                visWave[i] = 0f;
                micWave[i] = 0f;
            }
        }
    }

    private void setStatus(String label) {
        activeSourceLabel = label;
        SourceListener sl = sourceListener;
        if (sl != null) sl.onSourceChanged(label);
    }

    public synchronized boolean start() {
        return start(requestedMode);
    }

    public synchronized boolean start(int sourceMode) {
        stop();
        requestedMode = sourceMode;
        running = true;

        if (sourceMode == FluidConfig.AUDIO_SRC_MIC) {
            if (startMic()) {
                setStatus("Microphone");
                return true;
            }
            running = false;
            setStatus("Unavailable");
            return false;
        }

        // Try System Output Visualizer(0) first (Spotify / Bluetooth / Media)
        if (startVisualizer()) {
            setStatus(sourceMode == FluidConfig.AUDIO_SRC_AUTO
                    ? "Spotify / System Output (Auto)"
                    : "Spotify / System Output");
            return true;
        }

        if (sourceMode == FluidConfig.AUDIO_SRC_AUTO) {
            Log.i(TAG, "Visualizer(0) unavailable; falling back to Microphone");
            if (startMic()) {
                setStatus("Microphone (fallback)");
                return true;
            }
        }

        running = false;
        setStatus("Blocked on this device");
        return false;
    }

    private boolean startVisualizer() {
        try {
            Visualizer v = new Visualizer(0);
            int[] range = Visualizer.getCaptureSizeRange();
            int captureSize = 512;
            if (range != null && range.length == 2) {
                captureSize = Math.max(range[0], Math.min(range[1], captureSize));
            }
            v.setCaptureSize(captureSize);
            try {
                v.setScalingMode(Visualizer.SCALING_MODE_NORMALIZED);
            } catch (Throwable ignored) {}

            visSmoothBass = 0f;
            visSmoothMid = 0f;
            visSmoothTreble = 0f;
            visSmoothEnergy = 0f;
            visAvgEnergy = 0.06f;
            visLastBeatMs = 0L;
            visStartMs = System.currentTimeMillis();
            lastNonZeroVisMs = visStartMs;

            int rate = Math.min(Visualizer.getMaxCaptureRate(), 20000);
            v.setDataCaptureListener(new Visualizer.OnDataCaptureListener() {
                @Override
                public void onWaveFormDataCapture(Visualizer vis, byte[] waveform, int samplingRate) {
                    if (!running || waveform == null || waveform.length < WAVE_SAMPLES) return;
                    processWaveform(waveform);
                }

                @Override
                public void onFftDataCapture(Visualizer vis, byte[] fft, int samplingRate) {
                    if (!running || fft == null || fft.length < 16) return;
                    processFft(fft, samplingRate);
                }
            }, rate, true, true);

            int rc = v.setEnabled(true);
            if (rc != Visualizer.SUCCESS) {
                Log.w(TAG, "Visualizer.setEnabled failed rc=" + rc);
                try { v.release(); } catch (Throwable ignored) {}
                return false;
            }
            visualizer = v;
            Log.i(TAG, "Visualizer(0) active captureSize=" + captureSize + " rate=" + rate + "mHz");
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Visualizer(0) init error: " + t.getClass().getSimpleName() + ": " + t.getMessage());
            return false;
        }
    }

    private void processWaveform(byte[] waveform) {
        int len = waveform.length;
        int nonZero = 0;
        for (int i = 0; i < WAVE_SAMPLES; i++) {
            int start = (i * len) / WAVE_SAMPLES;
            int end = Math.max(start + 1, ((i + 1) * len) / WAVE_SAMPLES);
            float sum = 0f;
            for (int j = start; j < end && j < len; j++) {
                int centered = (waveform[j] & 0xFF) - 128;
                if (centered != 0) nonZero++;
                sum += centered / 128f;
            }
            float sample = sum / Math.max(1, end - start);
            // Gentle gain + clamp so quiet tracks still form a graceful curve
            sample = Math.max(-1f, Math.min(1f, sample * 1.45f));
            visWave[i] = visWave[i] * 0.44f + sample * 0.56f;
        }
        if (nonZero > 0) {
            lastNonZeroVisMs = System.currentTimeMillis();
        }
        publishWave(visWave);
    }

    private void processFft(byte[] fft, int samplingRateHz) {
        int bins = fft.length / 2;
        if (bins < 8) return;

        // Sampling rate from Visualizer is in milliHz (e.g. 44100000), fallback 44100Hz
        float sr = (samplingRateHz > 100000) ? (samplingRateHz / 1000f)
                : (samplingRateHz > 1000 ? samplingRateHz : 44100f);
        float binHz = sr / (float) fft.length;

        float bassSum = 0f; int bassN = 0;
        float midSum = 0f; int midN = 0;
        float trebSum = 0f; int trebN = 0;
        int nonZero = 0;

        for (int i = 1; i < bins; i++) {
            float re = fft[2 * i];
            float im = fft[2 * i + 1];
            if (re != 0f || im != 0f) nonZero++;
            float mag = (float) Math.hypot(re, im) / 128f;
            float hz = i * binHz;
            if (hz < 180f) {
                bassSum += mag * mag;
                bassN++;
            } else if (hz < 2200f) {
                midSum += mag * mag;
                midN++;
            } else if (hz < 11000f) {
                trebSum += mag * mag;
                trebN++;
            }
        }

        long now = System.currentTimeMillis();
        if (nonZero > 0) {
            lastNonZeroVisMs = now;
        } else if (requestedMode == FluidConfig.AUDIO_SRC_AUTO && appCtx != null
                && (now - lastNonZeroVisMs) > 2600L && (now - visStartMs) > 2600L) {
            // If music IS actively playing but session-0 FFT is blocked to zeros, fall back to Mic!
            try {
                AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
                if (am != null && am.isMusicActive()) {
                    Log.w(TAG, "Visualizer(0) returned silence while music active; falling back to Mic");
                    new Thread(() -> {
                        synchronized (AudioReactor.this) {
                            if (!running || visualizer == null) return;
                            releaseVisualizer();
                            if (startMic()) {
                                setStatus("Microphone (auto-fallback)");
                            } else {
                                running = false;
                                setStatus("Blocked by device/Spotify");
                            }
                        }
                    }, "FluidiaAudioFallback").start();
                    return;
                }
            } catch (Throwable ignored) {}
        }

        float bass = bassN > 0 ? (float) Math.sqrt(bassSum / bassN) * 3.8f : 0f;
        float mid = midN > 0 ? (float) Math.sqrt(midSum / midN) * 4.2f : 0f;
        float treble = trebN > 0 ? (float) Math.sqrt(trebSum / trebN) * 5.2f : 0f;
        float energy = bass * 0.50f + mid * 0.34f + treble * 0.16f;

        visSmoothBass = visSmoothBass * 0.58f + Math.min(2f, bass) * 0.42f;
        visSmoothMid = visSmoothMid * 0.62f + Math.min(2f, mid) * 0.38f;
        visSmoothTreble = visSmoothTreble * 0.62f + Math.min(2f, treble) * 0.38f;
        visSmoothEnergy = visSmoothEnergy * 0.60f + Math.min(2f, energy) * 0.40f;

        visAvgEnergy = visAvgEnergy * 0.95f + visSmoothEnergy * 0.05f;
        boolean beat = false;
        if (visSmoothBass > visAvgEnergy * 1.42f && visSmoothBass > 0.22f && (now - visLastBeatMs) > 210L) {
            beat = true;
            visLastBeatMs = now;
        }

        if (listener != null) {
            listener.onLevels(visSmoothBass, visSmoothMid, visSmoothTreble, visSmoothEnergy, beat);
        }
    }

    @SuppressLint("MissingPermission")
    private boolean startMic() {
        int sampleRate = 22050;
        int minBuf = AudioRecord.getMinBufferSize(sampleRate,
                AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        if (minBuf <= 0) {
            sampleRate = 44100;
            minBuf = AudioRecord.getMinBufferSize(sampleRate,
                    AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        }
        if (minBuf <= 0) return false;

        int bufSize = Math.max(minBuf, 2048);
        try {
            recorder = new AudioRecord(MediaRecorder.AudioSource.MIC,
                    sampleRate, AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, bufSize);
            if (recorder.getState() != AudioRecord.STATE_INITIALIZED) {
                recorder.release();
                recorder = null;
                return false;
            }
            recorder.startRecording();
        } catch (Throwable t) {
            Log.w(TAG, "AudioRecord(MIC) init error: " + t.getMessage());
            if (recorder != null) {
                try { recorder.release(); } catch (Throwable ignored) {}
                recorder = null;
            }
            return false;
        }

        final int readSize = 512;
        micThread = new Thread(() -> {
            short[] buf = new short[readSize];
            float smoothBass = 0f, smoothMid = 0f, smoothTreble = 0f, smoothEnergy = 0f;
            float avgEnergy = 0.05f;
            long lastBeatMs = 0L;
            float prevLp = 0f, prevHp = 0f;

            while (running) {
                AudioRecord rec = recorder;
                if (rec == null) break;
                int n = rec.read(buf, 0, buf.length);
                if (n <= 0) continue;

                float sumSq = 0f;
                float bassSq = 0f;
                float trebleSq = 0f;
                float lp = prevLp;
                for (int i = 0; i < n; i++) {
                    float s = buf[i] / 32768f;
                    sumSq += s * s;
                    lp += 0.08f * (s - lp);
                    bassSq += lp * lp;
                    float hp = s - prevHp;
                    prevHp = s;
                    trebleSq += hp * hp;
                }
                prevLp = lp;

                // Downsample live PCM into 64 smoothed waveform samples
                for (int i = 0; i < WAVE_SAMPLES; i++) {
                    int start = (i * n) / WAVE_SAMPLES;
                    int end = Math.max(start + 1, ((i + 1) * n) / WAVE_SAMPLES);
                    float avg = 0f;
                    for (int j = start; j < end && j < n; j++) {
                        avg += buf[j] / 32768f;
                    }
                    float sample = (avg / Math.max(1, end - start)) * 3.0f;
                    sample = Math.max(-1f, Math.min(1f, sample));
                    micWave[i] = micWave[i] * 0.45f + sample * 0.55f;
                }
                publishWave(micWave);

                float energy = (float) Math.sqrt(sumSq / n) * 4.2f;
                float bass = (float) Math.sqrt(bassSq / n) * 5.6f;
                float treble = (float) Math.sqrt(trebleSq / n) * 2.8f;
                float mid = Math.max(0f, energy - bass * 0.45f - treble * 0.25f);

                smoothBass = smoothBass * 0.65f + Math.min(2f, bass) * 0.35f;
                smoothMid = smoothMid * 0.65f + Math.min(2f, mid) * 0.35f;
                smoothTreble = smoothTreble * 0.65f + Math.min(2f, treble) * 0.35f;
                smoothEnergy = smoothEnergy * 0.65f + Math.min(2f, energy) * 0.35f;

                avgEnergy = avgEnergy * 0.96f + smoothEnergy * 0.04f;
                long now = System.currentTimeMillis();
                boolean beat = false;
                if (smoothBass > avgEnergy * 1.48f && smoothBass > 0.24f && (now - lastBeatMs) > 220L) {
                    beat = true;
                    lastBeatMs = now;
                }

                if (listener != null) {
                    listener.onLevels(smoothBass, smoothMid, smoothTreble, smoothEnergy, beat);
                }
            }
        }, "FluidiaAudioMic");
        micThread.setDaemon(true);
        micThread.start();
        Log.i(TAG, "AudioRecord(MIC) active sampleRate=" + sampleRate);
        return true;
    }

    private void releaseVisualizer() {
        Visualizer v = visualizer;
        visualizer = null;
        if (v != null) {
            try { v.setEnabled(false); } catch (Throwable ignored) {}
            try { v.release(); } catch (Throwable ignored) {}
        }
    }

    public synchronized void stop() {
        running = false;
        releaseVisualizer();
        if (recorder != null) {
            try { recorder.stop(); } catch (Throwable ignored) {}
            try { recorder.release(); } catch (Throwable ignored) {}
            recorder = null;
        }
        if (micThread != null) {
            try { micThread.join(200); } catch (InterruptedException ignored) {}
            micThread = null;
        }
        clearWave();
        activeSourceLabel = "Off";
        if (listener != null) {
            listener.onLevels(0f, 0f, 0f, 0f, false);
        }
    }
}
