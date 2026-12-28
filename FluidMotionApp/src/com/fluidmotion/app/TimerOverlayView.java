package com.fluidmotion.app;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Refined horological zen Timer & Stopwatch screen (v2.8.0):
 * - Full-bleed edge-to-edge ambient vignette tuned to active UI theme surface
 * - FrameLayout top bar guaranteeing pixel-exact centered Timer | Stopwatch pill
 * - 6 Dial Styles: Watch Ticks, Minimal Ring, Dots, Arc Only, Compass, Orbit
 * - Optional luminous gradient arc, tip bead, breathing halo & ripple echoes
 * - Optional finish-time / percent micro-meta readout below the time
 * - Glassmorphic bottom control dock (toggleable) & full in-screen Style sheet
 * - Smooth vertical glide to true screen center in Quiet mode
 */
public class TimerOverlayView extends FrameLayout {
    public interface Callbacks {
        void onExitToHome();
        void onBackdropSelected(String presetName);
        void onTimerPulse();
    }

    private static final String[] INTENTIONS = {"stillness", "deep focus", "breathe", "rest", "read", "create"};
    private static final int[] PRESET_MINUTES = {1, 3, 5, 10, 15, 20, 25, 45, 60};
    private static final String[] BACKDROP_NAMES = {
            "Midnight Zen", "Matcha Mist", "Kyoto Rain", "Moonlit Pond",
            "Ocean", "Aurora Silk", "Terracotta Dusk", "Obsidian Gold", "Stardust"
    };
    private static final String[] BACKDROP_LABELS = {
            "Zen", "Matcha", "Kyoto", "Moonlit",
            "Ocean", "Aurora", "Clay", "Gold", "Stars"
    };
    private static final String[] DIAL_LABELS = {"Ticks", "Ring", "Dots", "Arc", "Compass", "Orbit"};
    private static final String[] META_LABELS = {"Off", "Ends At", "Percent", "Both"};
    private static final SimpleDateFormat END_TIME_FMT = new SimpleDateFormat("h:mm a", Locale.getDefault());

    private final Context ctx;
    private final Callbacks cb;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final DecelerateInterpolator decel = new DecelerateInterpolator(1.8f);
    private FluidConfig boundConfig;
    private Runnable onStyleChanged;

    private boolean isStopwatch = false;
    private boolean running = false;
    private boolean focusHidden = false;
    private boolean chimeEnabled = true;
    private boolean dimEnabled = true;
    private int breathMode = 0; // 0=Off, 1=4-4-4-4, 2=4-7-8, 3=5-5, 4=Custom
    private int intentionIdx = 0;
    private int selectedMinutes = 5;
    private String activeBackdrop = "Midnight Zen";
    private boolean halfwayChimeDone = false;

    // Live style customization from FluidConfig
    private int surfaceRgb = 0x0E0F13;
    private int accentColor = 0xFFE8E4DA;
    private int accentFgColor = 0xFF141518;
    private int inkColor = 0xFFEFECE4;
    private int mutedColor = 0xFF9C9A93;
    private int strokeColor = 0x22EFECE4;
    private boolean lightTheme = false;
    private float cornerScale = 1.0f;
    private int dialStyle = FluidConfig.DIAL_TICKS;
    private float ringWidthScale = 1.0f;
    private float ringSizeScale = 1.0f;
    private float textScale = 1.0f;
    private float vignetteMaxAlpha = 1.0f;
    private boolean showIntention = true;
    private String customIntention = "";
    private int showMeta = FluidConfig.TMETA_END_TIME;
    private boolean glassDock = true;
    private boolean arcGradient = true;
    private boolean showBead = true;
    private boolean showEchoes = true;
    private boolean autoQuiet = false;
    private boolean halfwayBellEnabled = true;
    private double chimeBaseFreq = 396.0;
    private float chimeVolume = 0.75f;
    private int breathInSec = 4;
    private int breathHold1Sec = 4;
    private int breathOutSec = 6;
    private int breathHold2Sec = 0;

    private int safeTopPx;
    private int safeBotPx;
    private int ringSizePx;

    // Timer state
    private long timerDurationMs = 5 * 60 * 1000L;
    private long timerRemainingMs = 5 * 60 * 1000L;
    private long lastTickMs = 0L;

    // Stopwatch state
    private long swElapsedMs = 0L;
    private final List<String[]> laps = new ArrayList<>();

    // UI elements
    private final View vignetteView;
    private final LinearLayout mainLayout;
    private final FrameLayout topBar;
    private final TextView homeBtn;
    private final LinearLayout segWrap;
    private final FrameLayout ringStage;
    private final FrameLayout clockBox;
    private RingView ringView;
    private final TextView intentionText;
    private final TextView timeText;
    private final TextView breathLabel;
    private final TextView metaLabel;
    private final TextView tabTimer;
    private final TextView tabStopwatch;
    private final TextView focusBtn;
    private final ScrollView controlsScroll;
    private final LinearLayout controlsWrap;
    private final GradientDrawable dockBg;
    private final HorizontalScrollView durScroll;
    private final LinearLayout presetDurRow;
    private final TextView resetBtn;
    private final TextView startPauseBtn;
    private final TextView auxBtn;
    private final TextView breathBtn;
    private final TextView chimeBtn;
    private final TextView dimBtn;
    private final TextView styleBtn;
    private final LinearLayout lapCard;
    private final TextView lapTitle;
    private final TextView lapCountText;
    private final LinearLayout lapList;
    private final View dockDivider;
    private final TextView ambienceHdr;
    private final LinearLayout backdropRow;
    private final TextView quietHint;

    private int lastVigColor = -1;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            long now = System.currentTimeMillis();
            if (running) {
                long dt = Math.max(0L, Math.min(250L, now - lastTickMs));
                lastTickMs = now;
                if (isStopwatch) {
                    swElapsedMs += dt;
                } else {
                    timerRemainingMs -= dt;
                    if (halfwayBellEnabled && !halfwayChimeDone && timerDurationMs >= 120_000L
                            && timerRemainingMs <= timerDurationMs / 2L && timerRemainingMs > 1000L) {
                        halfwayChimeDone = true;
                        ringView.triggerEcho(0.48f);
                        if (chimeEnabled) playCalmChime(chimeBaseFreq * 1.12, 0.34f * chimeVolume, 1.3f);
                    }
                    if (timerRemainingMs <= 0L) {
                        timerRemainingMs = 0L;
                        running = false;
                        Haptics.chime();
                        ringView.triggerEcho(0.95f);
                        ringView.triggerEcho(0.62f);
                        if (chimeEnabled) playCalmChime(chimeBaseFreq * 1.33, 0.85f * chimeVolume, 2.6f);
                        cb.onTimerPulse();
                        updateStartBtn();
                    }
                }
            } else {
                lastTickMs = now;
            }
            updateDisplay(now);
            handler.postDelayed(this, 33L);
        }
    };

    public TimerOverlayView(Context ctx, Callbacks cb) {
        super(ctx);
        this.ctx = ctx;
        this.cb = cb;

        setClipChildren(false);
        setClipToPadding(false);

        safeTopPx = dp(24);
        safeBotPx = dp(18);

        int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
        int screenH = ctx.getResources().getDisplayMetrics().heightPixels;
        ringSizePx = Math.min(dp(312), Math.min(Math.round(screenW * 0.85f), Math.round(screenH * 0.43f)));

        Typeface serif = Typeface.create(Typeface.SERIF, Typeface.NORMAL);

        // Full-bleed edge-to-edge radial vignette
        vignetteView = new View(ctx) {
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            int lastW = 0, lastH = 0;

            @Override
            protected void onDraw(Canvas c) {
                int w = getWidth(), h = getHeight();
                if (w <= 0 || h <= 0) return;
                if (w != lastW || h != lastH || lastVigColor != surfaceRgb) {
                    lastW = w;
                    lastH = h;
                    lastVigColor = surfaceRgb;
                    int r = (surfaceRgb >> 16) & 0xFF;
                    int g = (surfaceRgb >> 8) & 0xFF;
                    int b = surfaceRgb & 0xFF;
                    float rad = Math.max(w, h) * 0.72f;
                    p.setShader(new RadialGradient(
                            w * 0.5f, h * 0.45f, rad,
                            new int[]{Color.argb(24, r, g, b), Color.argb(92, r, g, b), Color.argb(192, r, g, b)},
                            new float[]{0.0f, 0.55f, 1.0f},
                            Shader.TileMode.CLAMP));
                }
                c.drawRect(0, 0, w, h, p);
            }
        };
        vignetteView.setAlpha(vignetteMaxAlpha);
        vignetteView.setOnClickListener(v -> {
            if (focusHidden) {
                Haptics.soft(v);
                setFocusHidden(false);
            }
        });
        addView(vignetteView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        // Main vertical container (safe insets applied here so vignette stays full-bleed)
        mainLayout = new LinearLayout(ctx);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER_HORIZONTAL);
        mainLayout.setClipChildren(false);
        mainLayout.setClipToPadding(false);
        mainLayout.setPadding(dp(16), safeTopPx, dp(16), safeBotPx);
        addView(mainLayout, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        // Top Bar: pixel-exact centered segmented control
        topBar = new FrameLayout(ctx);
        topBar.setClipChildren(false);
        topBar.setClipToPadding(false);

        homeBtn = makeCircleBtn("‹", v -> {
            Haptics.soft(v);
            stop();
            cb.onExitToHome();
        });
        FrameLayout.LayoutParams homeLp = new FrameLayout.LayoutParams(dp(38), dp(38));
        homeLp.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        topBar.addView(homeBtn, homeLp);

        segWrap = new LinearLayout(ctx);
        segWrap.setOrientation(LinearLayout.HORIZONTAL);
        segWrap.setGravity(Gravity.CENTER);
        segWrap.setPadding(dp(3), dp(3), dp(3), dp(3));
        GradientDrawable segBg = new GradientDrawable();
        segBg.setColor(0x520E1015);
        segBg.setCornerRadius(dp(20));
        segBg.setStroke(dp(1), strokeColor);
        segWrap.setBackground(segBg);

        tabTimer = makeSegTab("Timer", true, v -> { Haptics.tick(v); switchMode(false); });
        tabStopwatch = makeSegTab("Stopwatch", false, v -> { Haptics.tick(v); switchMode(true); });
        segWrap.addView(tabTimer);
        segWrap.addView(tabStopwatch);

        FrameLayout.LayoutParams segLp = new FrameLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        segLp.gravity = Gravity.CENTER;
        topBar.addView(segWrap, segLp);

        focusBtn = makeGlassPill("Quiet", 0x1AEFECE4, 0xFFE5E2D9, v -> {
            Haptics.soft(v);
            setFocusHidden(!focusHidden);
        });
        focusBtn.setMinWidth(dp(58));
        FrameLayout.LayoutParams focusLp = new FrameLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, dp(36));
        focusLp.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        topBar.addView(focusBtn, focusLp);

        LinearLayout.LayoutParams topBarLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(46));
        topBarLp.bottomMargin = dp(4);
        mainLayout.addView(topBar, topBarLp);

        // Center Dial Stage
        ringStage = new FrameLayout(ctx);
        ringStage.setClipChildren(false);
        ringStage.setClipToPadding(false);

        clockBox = new FrameLayout(ctx);
        clockBox.setClipChildren(false);
        clockBox.setClipToPadding(false);
        clockBox.setOnClickListener(v -> {
            Haptics.soft(v);
            ringView.triggerEcho(0.72f);
            if (focusHidden) setFocusHidden(false);
            else cb.onTimerPulse();
        });

        ringView = new RingView(ctx);
        clockBox.addView(ringView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        LinearLayout centerTexts = new LinearLayout(ctx);
        centerTexts.setOrientation(LinearLayout.VERTICAL);
        centerTexts.setGravity(Gravity.CENTER);
        centerTexts.setPadding(dp(26), dp(26), dp(26), dp(26));

        intentionText = new TextView(ctx);
        intentionText.setText(INTENTIONS[intentionIdx]);
        intentionText.setTextColor(0x94C9C5BC);
        intentionText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        intentionText.setLetterSpacing(0.20f);
        intentionText.setTypeface(serif);
        intentionText.setGravity(Gravity.CENTER);
        intentionText.setTextAlignment(TEXT_ALIGNMENT_CENTER);
        intentionText.setIncludeFontPadding(false);
        intentionText.setPadding(dp(12), dp(5), dp(12), dp(5));
        intentionText.setOnClickListener(v -> {
            if (!customIntention.isEmpty()) return;
            Haptics.tick(v);
            intentionIdx = (intentionIdx + 1) % INTENTIONS.length;
            intentionText.animate().alpha(0.25f).setDuration(90)
                    .withEndAction(() -> {
                        intentionText.setText(INTENTIONS[intentionIdx]);
                        intentionText.animate().alpha(1f).setDuration(220).start();
                    }).start();
        });
        LinearLayout.LayoutParams itLp = new LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        itLp.gravity = Gravity.CENTER_HORIZONTAL;
        itLp.bottomMargin = dp(2);
        centerTexts.addView(intentionText, itLp);

        timeText = new TextView(ctx);
        timeText.setText("05:00");
        timeText.setTextColor(0xFFF5F2EB);
        timeText.setTypeface(serif);
        timeText.setFontFeatureSettings("tnum");
        timeText.setGravity(Gravity.CENTER);
        timeText.setTextAlignment(TEXT_ALIGNMENT_CENTER);
        timeText.setIncludeFontPadding(false);
        timeText.setMaxLines(1);
        timeText.setLetterSpacing(0.025f);
        timeText.setShadowLayer(dp(16), 0, 0, 0x32EFECE4);
        LinearLayout.LayoutParams ttLp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        ttLp.gravity = Gravity.CENTER_HORIZONTAL;
        centerTexts.addView(timeText, ttLp);

        breathLabel = new TextView(ctx);
        breathLabel.setText("ready");
        breathLabel.setTextColor(0xC0B5B0A6);
        breathLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.2f);
        breathLabel.setLetterSpacing(0.16f);
        breathLabel.setGravity(Gravity.CENTER);
        breathLabel.setTextAlignment(TEXT_ALIGNMENT_CENTER);
        breathLabel.setIncludeFontPadding(false);
        LinearLayout.LayoutParams blLp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        blLp.gravity = Gravity.CENTER_HORIZONTAL;
        blLp.topMargin = dp(7);
        centerTexts.addView(breathLabel, blLp);

        metaLabel = new TextView(ctx);
        metaLabel.setText("");
        metaLabel.setTextColor(0x7CB8B5AC);
        metaLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.8f);
        metaLabel.setLetterSpacing(0.10f);
        metaLabel.setFontFeatureSettings("tnum");
        metaLabel.setGravity(Gravity.CENTER);
        metaLabel.setTextAlignment(TEXT_ALIGNMENT_CENTER);
        metaLabel.setIncludeFontPadding(false);
        LinearLayout.LayoutParams mlLp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        mlLp.gravity = Gravity.CENTER_HORIZONTAL;
        mlLp.topMargin = dp(4);
        centerTexts.addView(metaLabel, mlLp);

        LayoutParams ctLp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        ctLp.gravity = Gravity.CENTER;
        clockBox.addView(centerTexts, ctLp);

        LayoutParams cbLp = new LayoutParams(ringSizePx, ringSizePx);
        cbLp.gravity = Gravity.CENTER;
        ringStage.addView(clockBox, cbLp);

        LinearLayout.LayoutParams rsLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        mainLayout.addView(ringStage, rsLp);

        // Glassmorphic Bottom Controls Dock
        final int maxControlsH = Math.round(screenH * 0.48f);
        controlsScroll = new ScrollView(ctx) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int hMode = MeasureSpec.getMode(heightMeasureSpec);
                int hSize = MeasureSpec.getSize(heightMeasureSpec);
                int capped = (hMode == MeasureSpec.UNSPECIFIED) ? maxControlsH : Math.min(hSize, maxControlsH);
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(capped, MeasureSpec.AT_MOST));
            }
        };
        controlsScroll.setVerticalScrollBarEnabled(false);
        controlsScroll.setOverScrollMode(OVER_SCROLL_IF_CONTENT_SCROLLS);

        FrameLayout controlsCenterFrame = new FrameLayout(ctx);
        int maxDockW = Math.min(dp(424), screenW - dp(32));

        controlsWrap = new LinearLayout(ctx);
        controlsWrap.setOrientation(LinearLayout.VERTICAL);
        controlsWrap.setGravity(Gravity.CENTER_HORIZONTAL);
        controlsWrap.setPadding(dp(12), dp(14), dp(12), dp(12));
        dockBg = new GradientDrawable();
        controlsWrap.setBackground(dockBg);

        FrameLayout.LayoutParams cwLp = new FrameLayout.LayoutParams(maxDockW, LayoutParams.WRAP_CONTENT);
        cwLp.gravity = Gravity.CENTER_HORIZONTAL;
        controlsCenterFrame.addView(controlsWrap, cwLp);
        controlsScroll.addView(controlsCenterFrame, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        mainLayout.addView(controlsScroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // 1. Duration strip (hidden in Stopwatch mode)
        durScroll = new HorizontalScrollView(ctx);
        durScroll.setHorizontalScrollBarEnabled(false);
        durScroll.setFillViewport(true);
        presetDurRow = new LinearLayout(ctx);
        presetDurRow.setOrientation(LinearLayout.HORIZONTAL);
        presetDurRow.setGravity(Gravity.CENTER);
        durScroll.addView(presetDurRow, new HorizontalScrollView.LayoutParams(
                HorizontalScrollView.LayoutParams.WRAP_CONTENT, HorizontalScrollView.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams dsLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dsLp.bottomMargin = dp(12);
        controlsWrap.addView(durScroll, dsLp);

        // 2. Primary Action Row: Reset | Start/Pause | +1 min / Lap
        LinearLayout btns = new LinearLayout(ctx);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bLp.bottomMargin = dp(12);

        resetBtn = makeActionBtn("Reset", 0x1AEFECE4, 0xFFE2DFD6, true, v -> {
            Haptics.soft(v);
            running = false;
            halfwayChimeDone = false;
            if (isStopwatch) {
                swElapsedMs = 0L;
                laps.clear();
                rebuildLaps();
            } else {
                timerRemainingMs = timerDurationMs;
            }
            ringView.triggerEcho(0.38f);
            updateStartBtn();
            updateDisplay(System.currentTimeMillis());
        });
        startPauseBtn = makeActionBtn("Start", 0xFFE8E4DA, 0xFF141518, false, v -> {
            Haptics.firm(v);
            if (!isStopwatch && timerRemainingMs <= 0L) {
                timerRemainingMs = timerDurationMs;
                halfwayChimeDone = false;
            }
            running = !running;
            lastTickMs = System.currentTimeMillis();
            ringView.triggerEcho(running ? 0.85f : 0.45f);
            if (running && chimeEnabled && !isStopwatch) {
                playCalmChime(chimeBaseFreq, 0.24f * chimeVolume, 1.1f);
            }
            updateStartBtn();
            if (running && autoQuiet && !focusHidden) setFocusHidden(true);
            cb.onTimerPulse();
        });
        auxBtn = makeActionBtn("+1 min", 0x1AEFECE4, 0xFFE5E2D9, true, v -> {
            Haptics.tick(v);
            if (isStopwatch) {
                String tag = String.format(Locale.US, "Lap %02d", laps.size() + 1);
                laps.add(0, new String[]{tag, formatMs(swElapsedMs, true)});
                rebuildLaps();
                ringView.triggerEcho(0.45f);
            } else {
                timerDurationMs += 60_000L;
                timerRemainingMs += 60_000L;
                selectedMinutes = -1;
                for (int pm : PRESET_MINUTES) if (timerDurationMs == pm * 60_000L) selectedMinutes = pm;
                if (boundConfig != null) {
                    boundConfig.timerLastMinutes = Math.max(1, Math.min(240, Math.round(timerDurationMs / 60_000f)));
                    notifyStyleChanged();
                }
                rebuildDurationRow();
                ringView.triggerEcho(0.34f);
                updateDisplay(System.currentTimeMillis());
            }
        });
        btns.addView(resetBtn, new LinearLayout.LayoutParams(0, dp(48), 1f));
        btns.addView(new View(ctx), new LinearLayout.LayoutParams(dp(9), 1));
        btns.addView(startPauseBtn, new LinearLayout.LayoutParams(0, dp(48), 1.42f));
        btns.addView(new View(ctx), new LinearLayout.LayoutParams(dp(9), 1));
        btns.addView(auxBtn, new LinearLayout.LayoutParams(0, dp(48), 1f));
        controlsWrap.addView(btns, bLp);

        // 3. Utility Row: Breath | Chime | Dim | Style
        HorizontalScrollView optScroll = new HorizontalScrollView(ctx);
        optScroll.setHorizontalScrollBarEnabled(false);
        optScroll.setFillViewport(true);
        LinearLayout optRow = new LinearLayout(ctx);
        optRow.setOrientation(LinearLayout.HORIZONTAL);
        optRow.setGravity(Gravity.CENTER);

        breathBtn = makeGlassPill("Breath: Off", 0x18EFECE4, 0xFFCBC8BF, v -> {
            Haptics.tick(v);
            breathMode = (breathMode + 1) % 5;
            if (boundConfig != null) { boundConfig.timerBreathMode = breathMode; notifyStyleChanged(); }
            updateBreathBtn();
            ringView.triggerEcho(0.5f);
        });
        chimeBtn = makeGlassPill("Chime: On", 0x2CEFECE4, 0xFFEFECE4, v -> {
            Haptics.tick(v);
            chimeEnabled = !chimeEnabled;
            if (boundConfig != null) { boundConfig.timerChimeEnabled = chimeEnabled; notifyStyleChanged(); }
            updateTogglePills();
            if (chimeEnabled) playCalmChime(chimeBaseFreq * 1.33, 0.24f * chimeVolume, 0.9f);
        });
        dimBtn = makeGlassPill("Dim: On", 0x2CEFECE4, 0xFFEFECE4, v -> {
            Haptics.tick(v);
            dimEnabled = !dimEnabled;
            updateTogglePills();
            vignetteView.animate().alpha(dimEnabled ? vignetteMaxAlpha : vignetteMaxAlpha * 0.24f).setDuration(360).start();
        });
        styleBtn = makeGlassPill("Style", 0x18EFECE4, 0xFFDAD7CE, v -> {
            Haptics.soft(v);
            showQuickCustomizeDialog();
        });

        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(33));
        olp.leftMargin = dp(3);
        olp.rightMargin = dp(3);
        optRow.addView(breathBtn, olp);
        optRow.addView(chimeBtn, new LinearLayout.LayoutParams(olp));
        optRow.addView(dimBtn, new LinearLayout.LayoutParams(olp));
        optRow.addView(styleBtn, new LinearLayout.LayoutParams(olp));
        optScroll.addView(optRow, new HorizontalScrollView.LayoutParams(
                HorizontalScrollView.LayoutParams.WRAP_CONTENT, HorizontalScrollView.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams optWrapLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        optWrapLp.bottomMargin = dp(10);
        controlsWrap.addView(optScroll, optWrapLp);

        // 4. Stopwatch Laps Card
        lapCard = new LinearLayout(ctx);
        lapCard.setOrientation(LinearLayout.VERTICAL);
        lapCard.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable lcBg = new GradientDrawable();
        lcBg.setColor(0x280E1015);
        lcBg.setCornerRadius(dp(14));
        lcBg.setStroke(dp(1), 0x18EFECE4);
        lapCard.setBackground(lcBg);
        lapCard.setVisibility(GONE);

        LinearLayout lapHead = new LinearLayout(ctx);
        lapHead.setOrientation(LinearLayout.HORIZONTAL);
        lapHead.setGravity(Gravity.CENTER_VERTICAL);
        lapHead.setPadding(dp(2), 0, dp(2), dp(5));

        lapTitle = new TextView(ctx);
        lapTitle.setText("LAPS");
        lapTitle.setTextColor(0x88ACA9A0);
        lapTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
        lapTitle.setLetterSpacing(0.16f);
        lapHead.addView(lapTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        lapCountText = new TextView(ctx);
        lapCountText.setText("0");
        lapCountText.setTextColor(0x88ACA9A0);
        lapCountText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        lapCountText.setFontFeatureSettings("tnum");
        lapHead.addView(lapCountText);
        lapCard.addView(lapHead);

        ScrollView lapScroll = new ScrollView(ctx);
        lapScroll.setVerticalScrollBarEnabled(false);
        lapList = new LinearLayout(ctx);
        lapList.setOrientation(LinearLayout.VERTICAL);
        lapScroll.addView(lapList);
        lapCard.addView(lapScroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(72)));

        LinearLayout.LayoutParams lcLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lcLp.bottomMargin = dp(10);
        controlsWrap.addView(lapCard, lcLp);
        rebuildLaps();

        // 5. Hairline divider + Ambience row
        dockDivider = new View(ctx);
        dockDivider.setBackgroundColor(0x18EFECE4);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(56), 1);
        dlp.topMargin = dp(1);
        dlp.bottomMargin = dp(7);
        controlsWrap.addView(dockDivider, dlp);

        ambienceHdr = new TextView(ctx);
        ambienceHdr.setText("AMBIENCE");
        ambienceHdr.setTextColor(0x88ACA9A0);
        ambienceHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.2f);
        ambienceHdr.setLetterSpacing(0.20f);
        ambienceHdr.setGravity(Gravity.CENTER);
        ambienceHdr.setTextAlignment(TEXT_ALIGNMENT_CENTER);
        ambienceHdr.setIncludeFontPadding(false);
        LinearLayout.LayoutParams bhLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bhLp.bottomMargin = dp(7);
        controlsWrap.addView(ambienceHdr, bhLp);

        HorizontalScrollView bdScroll = new HorizontalScrollView(ctx);
        bdScroll.setHorizontalScrollBarEnabled(false);
        bdScroll.setFillViewport(true);
        backdropRow = new LinearLayout(ctx);
        backdropRow.setOrientation(LinearLayout.HORIZONTAL);
        backdropRow.setGravity(Gravity.CENTER);
        bdScroll.addView(backdropRow, new HorizontalScrollView.LayoutParams(
                HorizontalScrollView.LayoutParams.WRAP_CONTENT, HorizontalScrollView.LayoutParams.WRAP_CONTENT));
        controlsWrap.addView(bdScroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Floating Quiet-mode hint
        quietHint = new TextView(ctx);
        quietHint.setText("tap anywhere to return");
        quietHint.setTextColor(0x7AEFECE4);
        quietHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        quietHint.setLetterSpacing(0.14f);
        quietHint.setTypeface(serif);
        quietHint.setGravity(Gravity.CENTER);
        quietHint.setTextAlignment(TEXT_ALIGNMENT_CENTER);
        quietHint.setIncludeFontPadding(false);
        quietHint.setAlpha(0f);
        quietHint.setVisibility(GONE);
        LayoutParams qhLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        qhLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        qhLp.bottomMargin = safeBotPx + dp(18);
        addView(quietHint, qhLp);

        refreshDockStyle();
        rebuildDurationRow();
        rebuildBackdropRow();
        updateBreathBtn();
        updateTogglePills();
        updateDisplay(System.currentTimeMillis());
    }

    public void setSafeInsets(int topPx, int botPx) {
        this.safeTopPx = Math.max(dp(14), topPx);
        this.safeBotPx = Math.max(dp(14), botPx);
        mainLayout.setPadding(dp(16), safeTopPx, dp(16), safeBotPx);
        LayoutParams qhLp = (LayoutParams) quietHint.getLayoutParams();
        qhLp.bottomMargin = safeBotPx + dp(18);
        quietHint.setLayoutParams(qhLp);
        if (focusHidden) post(this::glideRingToScreenCenter);
    }

    public void setOnStyleChanged(Runnable r) {
        this.onStyleChanged = r;
    }

    private void notifyStyleChanged() {
        if (onStyleChanged != null) onStyleChanged.run();
    }

    public void applyStyle(FluidConfig cfg) {
        if (cfg == null) return;
        this.boundConfig = cfg;
        this.surfaceRgb = cfg.getUiSurfaceRgb();
        this.accentColor = cfg.uiAccentColor;
        this.accentFgColor = cfg.getAccentFgColor();
        this.inkColor = cfg.getUiInkColor();
        this.mutedColor = cfg.getUiMutedColor();
        this.strokeColor = cfg.getUiStrokeColor();
        this.lightTheme = cfg.isLightUiTheme();
        this.cornerScale = cfg.getCornerScale();
        this.dialStyle = cfg.timerDialStyle;
        this.ringWidthScale = Math.max(0.5f, Math.min(2.0f, cfg.timerRingWidth));
        this.ringSizeScale = Math.max(0.78f, Math.min(1.08f, cfg.timerRingScale));
        this.textScale = Math.max(0.80f, Math.min(1.25f, cfg.timerTextScale));
        this.vignetteMaxAlpha = Math.max(0f, Math.min(1f, cfg.timerVignetteAlpha));
        this.showIntention = cfg.timerShowIntention;
        this.customIntention = cfg.timerCustomIntention != null ? cfg.timerCustomIntention.trim() : "";
        this.showMeta = cfg.timerShowMeta;
        this.glassDock = cfg.timerGlassDock;
        this.arcGradient = cfg.timerArcGradient;
        this.showBead = cfg.timerShowBead;
        this.showEchoes = cfg.timerShowEchoes;
        this.autoQuiet = cfg.timerAutoQuiet;
        this.halfwayBellEnabled = cfg.timerHalfwayBell;
        this.chimeEnabled = cfg.timerChimeEnabled;
        this.chimeBaseFreq = cfg.getChimeBaseFreq();
        this.chimeVolume = Math.max(0.1f, Math.min(1f, cfg.timerChimeVolume));
        this.breathMode = Math.max(0, Math.min(4, cfg.timerBreathMode));
        this.breathInSec = Math.max(2, Math.min(12, cfg.timerBreathInSec));
        this.breathHold1Sec = Math.max(0, Math.min(12, cfg.timerBreathHold1Sec));
        this.breathOutSec = Math.max(2, Math.min(16, cfg.timerBreathOutSec));
        this.breathHold2Sec = Math.max(0, Math.min(12, cfg.timerBreathHold2Sec));

        if (!running && !isStopwatch) {
            int mins = Math.max(1, Math.min(240, cfg.timerLastMinutes));
            if (timerDurationMs != mins * 60_000L && timerRemainingMs == timerDurationMs) {
                timerDurationMs = mins * 60_000L;
                timerRemainingMs = timerDurationMs;
                selectedMinutes = -1;
                for (int pm : PRESET_MINUTES) if (pm == mins) selectedMinutes = pm;
            }
        }
        if (cfg.timerLastBackdrop != null && !cfg.timerLastBackdrop.isEmpty()) {
            activeBackdrop = cfg.timerLastBackdrop;
        }

        Typeface tf = cfg.getDisplayTypeface();
        timeText.setTypeface(tf);
        intentionText.setTypeface(tf);
        quietHint.setTypeface(tf);

        intentionText.setVisibility(showIntention ? VISIBLE : GONE);
        intentionText.setText(!customIntention.isEmpty() ? customIntention : INTENTIONS[intentionIdx]);

        vignetteView.setAlpha(dimEnabled ? vignetteMaxAlpha : vignetteMaxAlpha * 0.24f);
        vignetteView.invalidate();

        ringView.accentColor = accentColor;
        ringView.dialStyle = dialStyle;
        ringView.widthScale = ringWidthScale;
        ringView.sizeScale = ringSizeScale;
        ringView.showBead = showBead;
        ringView.echoesEnabled = showEchoes;
        ringView.arcGradient = arcGradient;
        ringView.invalidate();

        refreshDockStyle();
        updateTabStyles();
        updateStartBtn();
        updateBreathBtn();
        updateTogglePills();
        rebuildDurationRow();
        rebuildBackdropRow();
        updateDisplay(System.currentTimeMillis());
    }

    private void refreshDockStyle() {
        int r = (surfaceRgb >> 16) & 0xFF;
        int g = (surfaceRgb >> 8) & 0xFF;
        int b = surfaceRgb & 0xFF;
        float rad = dp(24) * cornerScale;
        dockBg.setCornerRadius(rad);
        if (glassDock) {
            dockBg.setColor(Color.argb(122, r, g, b));
            dockBg.setStroke(dp(1), Color.argb(30, 239, 236, 228));
            controlsWrap.setPadding(dp(12), dp(14), dp(12), dp(12));
        } else {
            dockBg.setColor(Color.TRANSPARENT);
            dockBg.setStroke(0, Color.TRANSPARENT);
            controlsWrap.setPadding(dp(2), dp(4), dp(2), dp(4));
        }
        GradientDrawable segBg = (GradientDrawable) segWrap.getBackground();
        segBg.setColor(Color.argb(118, r, g, b));
        segBg.setCornerRadius(dp(20) * cornerScale);
        segBg.setStroke(dp(1), strokeColor);

        GradientDrawable hb = (GradientDrawable) homeBtn.getBackground();
        hb.setColor(Color.argb(118, r, g, b));
        hb.setStroke(dp(1), strokeColor);

        GradientDrawable rb = (GradientDrawable) resetBtn.getBackground();
        rb.setColor(Color.argb(104, r, g, b));
        rb.setStroke(dp(1), strokeColor);
        rb.setCornerRadius(dp(24) * cornerScale);

        GradientDrawable ab = (GradientDrawable) auxBtn.getBackground();
        ab.setColor(Color.argb(104, r, g, b));
        ab.setStroke(dp(1), strokeColor);
        ab.setCornerRadius(dp(24) * cornerScale);

        GradientDrawable lb = (GradientDrawable) lapCard.getBackground();
        lb.setColor(Color.argb(92, r, g, b));
        lb.setCornerRadius(dp(14) * cornerScale);
        lb.setStroke(dp(1), strokeColor);

        dockDivider.setBackgroundColor(0x18EFECE4);
        ambienceHdr.setTextColor(0x90B5B1A8);
        lapTitle.setTextColor(0x90B5B1A8);
        lapCountText.setTextColor(0x90B5B1A8);
    }

    private void showQuickCustomizeDialog() {
        if (boundConfig == null) return;
        final FluidConfig c = boundConfig;
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(14), dp(18), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xF50E0F13);
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(1), 0x26EFECE4);
        box.setBackground(bg);

        TextView title = new TextView(ctx);
        title.setText("Timer Studio");
        title.setTextColor(0xFFEFECE4);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        title.getPaint().setFakeBoldText(true);
        box.addView(title);

        ScrollView sv = new ScrollView(ctx);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(0, dp(8), 0, dp(6));
        sv.addView(body);
        box.addView(sv, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.min(dp(420), Math.round(getHeight() * 0.60f))));

        addDialogChipRow(body, "Dial Style", DIAL_LABELS, c.timerDialStyle, idx -> {
            c.timerDialStyle = idx; applyStyle(c); notifyStyleChanged();
        });
        addDialogChipRow(body, "Sub-Readout", META_LABELS, c.timerShowMeta, idx -> {
            c.timerShowMeta = idx; applyStyle(c); notifyStyleChanged();
        });
        addDialogChipRow(body, "Chime Tone", new String[]{"396Hz", "528Hz", "288Hz", "639Hz"}, c.timerChimeTone, idx -> {
            c.timerChimeTone = idx; applyStyle(c); notifyStyleChanged();
            playCalmChime(c.getChimeBaseFreq(), 0.28f * c.timerChimeVolume, 1.0f);
        });
        addDialogSlider(body, "Dial Size", c.timerRingScale, 0.78f, 1.08f, "%.0f%%", 100f, v -> {
            c.timerRingScale = v; applyStyle(c); notifyStyleChanged();
        });
        addDialogSlider(body, "Time Text Size", c.timerTextScale, 0.80f, 1.25f, "%.0f%%", 100f, v -> {
            c.timerTextScale = v; applyStyle(c); notifyStyleChanged();
        });
        addDialogSlider(body, "Arc Thickness", c.timerRingWidth, 0.5f, 2.0f, "%.2fx", 1f, v -> {
            c.timerRingWidth = v; applyStyle(c); notifyStyleChanged();
        });
        addDialogSlider(body, "Vignette Darkness", c.timerVignetteAlpha, 0f, 1f, "%.0f%%", 100f, v -> {
            c.timerVignetteAlpha = v; applyStyle(c); notifyStyleChanged();
        });
        addDialogSlider(body, "Chime Volume", c.timerChimeVolume, 0.1f, 1f, "%.0f%%", 100f, v -> {
            c.timerChimeVolume = v; applyStyle(c); notifyStyleChanged();
        });
        addDialogToggle(body, "Glass Control Dock", c.timerGlassDock, v -> {
            c.timerGlassDock = v; applyStyle(c); notifyStyleChanged();
        });
        addDialogToggle(body, "Arc Gradient Shimmer", c.timerArcGradient, v -> {
            c.timerArcGradient = v; applyStyle(c); notifyStyleChanged();
        });
        addDialogToggle(body, "Show Intention Label", c.timerShowIntention, v -> {
            c.timerShowIntention = v; applyStyle(c); notifyStyleChanged();
        });
        addDialogToggle(body, "Show Progress Bead", c.timerShowBead, v -> {
            c.timerShowBead = v; applyStyle(c); notifyStyleChanged();
        });
        addDialogToggle(body, "Show Echo Ripples", c.timerShowEchoes, v -> {
            c.timerShowEchoes = v; applyStyle(c); notifyStyleChanged();
        });
        addDialogToggle(body, "Auto Quiet on Start", c.timerAutoQuiet, v -> {
            c.timerAutoQuiet = v; applyStyle(c); notifyStyleChanged();
        });
        addDialogToggle(body, "Halfway Bell (≥ 2m)", c.timerHalfwayBell, v -> {
            c.timerHalfwayBell = v; applyStyle(c); notifyStyleChanged();
        });

        AlertDialog d = new AlertDialog.Builder(ctx, android.R.style.Theme_Material_Dialog_Alert)
                .setView(box)
                .setPositiveButton("Done", null)
                .create();
        if (d.getWindow() != null) d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        d.show();
    }

    private void addDialogChipRow(LinearLayout parent, String label, String[] opts, int sel, java.util.function.IntConsumer cbIdx) {
        TextView lbl = new TextView(ctx);
        lbl.setText(label);
        lbl.setTextColor(0xFF9C9A93);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        lbl.setPadding(0, dp(6), 0, dp(4));
        parent.addView(lbl);

        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView[] pills = new TextView[opts.length];
        for (int i = 0; i < opts.length; i++) {
            final int idx = i;
            TextView p = makeGlassPill(opts[i], idx == sel ? accentColor : 0x18EFECE4,
                    idx == sel ? accentFgColor : 0xFFD4D1C8, null);
            p.setOnClickListener(v -> {
                Haptics.tick(v);
                cbIdx.accept(idx);
                for (int k = 0; k < pills.length; k++) {
                    setPillColor(pills[k], k == idx ? accentColor : 0x18EFECE4,
                            k == idx ? accentFgColor : 0xFFD4D1C8);
                }
            });
            pills[i] = p;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, dp(32));
            if (i > 0) lp.leftMargin = dp(5);
            row.addView(p, lp);
        }
        hsv.addView(row);
        parent.addView(hsv);
    }

    private void addDialogSlider(LinearLayout parent, String label, float val, float mn, float mx,
                                 String fmt, float scale, java.util.function.Consumer<Float> onCh) {
        LinearLayout hdr = new LinearLayout(ctx);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setPadding(0, dp(8), 0, dp(2));
        TextView l = new TextView(ctx);
        l.setText(label);
        l.setTextColor(0xFFEAE7DF);
        l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        TextView vt = new TextView(ctx);
        vt.setText(String.format(Locale.US, fmt, val * scale));
        vt.setTextColor(0xFF9C9A93);
        vt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        hdr.addView(l, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        hdr.addView(vt);
        parent.addView(hdr);

        SeekBar sb = new SeekBar(ctx);
        sb.setMax(1000);
        sb.setProgress(Math.round((val - mn) / Math.max(0.0001f, mx - mn) * 1000f));
        sb.setProgressTintList(ColorStateList.valueOf(accentColor));
        sb.setThumbTintList(ColorStateList.valueOf(accentColor));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (!fromUser) return;
                float nv = mn + (mx - mn) * (p / 1000f);
                vt.setText(String.format(Locale.US, fmt, nv * scale));
                onCh.accept(nv);
            }
            @Override public void onStartTrackingTouch(SeekBar s) { Haptics.tick(s); }
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        parent.addView(sb, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(26)));
    }

    private void addDialogToggle(LinearLayout parent, String label, boolean checked, java.util.function.Consumer<Boolean> onCh) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(3), 0, dp(3));
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(0xFFEAE7DF);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        row.addView(tv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(ctx);
        sw.setChecked(checked);
        sw.setThumbTintList(ColorStateList.valueOf(checked ? accentColor : 0xFF8E8C85));
        sw.setOnCheckedChangeListener((b, isOn) -> {
            Haptics.soft(b);
            sw.setThumbTintList(ColorStateList.valueOf(isOn ? accentColor : 0xFF8E8C85));
            onCh.accept(isOn);
        });
        row.addView(sw);
        row.setOnClickListener(v -> sw.toggle());
        parent.addView(row);
    }

    public void startLoop() {
        focusHidden = false;
        topBar.animate().cancel();
        controlsScroll.animate().cancel();
        clockBox.animate().cancel();
        quietHint.animate().cancel();

        topBar.setVisibility(VISIBLE);
        topBar.setAlpha(1f);
        topBar.setTranslationY(0f);
        controlsScroll.setVisibility(VISIBLE);
        controlsScroll.setAlpha(1f);
        controlsScroll.setTranslationY(0f);
        clockBox.setTranslationY(0f);
        quietHint.setVisibility(GONE);
        quietHint.setAlpha(0f);
        setPillColor(focusBtn, 0x1AEFECE4, 0xFFE5E2D9);
        focusBtn.setText("Quiet");

        lastTickMs = System.currentTimeMillis();
        handler.removeCallbacks(ticker);
        handler.post(ticker);
        cb.onBackdropSelected(activeBackdrop);

        setAlpha(0f);
        animate().alpha(1f).setDuration(260).setInterpolator(decel).start();
    }

    public void stop() {
        handler.removeCallbacks(ticker);
    }

    private void switchMode(boolean sw) {
        isStopwatch = sw;
        running = false;
        halfwayChimeDone = false;
        updateTabStyles();
        durScroll.setVisibility(sw ? GONE : VISIBLE);
        lapCard.setVisibility(sw ? VISIBLE : GONE);
        auxBtn.setText(sw ? "Lap" : "+1 min");
        updateStartBtn();
        ringView.triggerEcho(0.45f);
        updateDisplay(System.currentTimeMillis());
        if (focusHidden) clockBox.post(this::glideRingToScreenCenter);
    }

    private void updateTabStyles() {
        setSegTabStyle(tabTimer, !isStopwatch);
        setSegTabStyle(tabStopwatch, isStopwatch);
    }

    private void updateStartBtn() {
        String label = running ? "Pause" : ((!isStopwatch && timerRemainingMs <= 0L) ? "Again" : "Start");
        startPauseBtn.setText(label);
        GradientDrawable bg = (GradientDrawable) startPauseBtn.getBackground();
        bg.setCornerRadius(dp(24) * cornerScale);
        if (running) {
            bg.setColor(0x2EEFECE4);
            bg.setStroke(dp(1), Color.argb(96, (accentColor >> 16) & 0xFF, (accentColor >> 8) & 0xFF, accentColor & 0xFF));
            startPauseBtn.setTextColor(0xFFF5F2EB);
        } else {
            bg.setColor(accentColor);
            bg.setStroke(0, Color.TRANSPARENT);
            startPauseBtn.setTextColor(accentFgColor);
        }
    }

    private void updateBreathBtn() {
        String lbl = breathMode == 0 ? "Breath: Off"
                : (breathMode == 1 ? "4-4-4-4"
                : (breathMode == 2 ? "4-7-8"
                : (breathMode == 3 ? "5-5"
                : String.format(Locale.US, "%d-%d-%d", breathInSec, breathHold1Sec, breathOutSec))));
        breathBtn.setText(lbl);
        setPillColor(breathBtn, breathMode > 0 ? accentColor : 0x16EFECE4,
                breathMode > 0 ? accentFgColor : 0xFFC5C2B9);
    }

    private void updateTogglePills() {
        chimeBtn.setText(chimeEnabled ? "Chime" : "Muted");
        setPillColor(chimeBtn, chimeEnabled ? 0x2CEFECE4 : 0x14EFECE4,
                chimeEnabled ? 0xFFF3F0E8 : 0xFF9C9A93);
        dimBtn.setText(dimEnabled ? "Dim" : "Bright");
        setPillColor(dimBtn, dimEnabled ? 0x2CEFECE4 : 0x14EFECE4,
                dimEnabled ? 0xFFF3F0E8 : 0xFF9C9A93);
    }

    private void glideRingToScreenCenter() {
        int totalH = getHeight();
        if (totalH <= 0) return;
        float stageCenterInRoot = mainLayout.getTop() + ringStage.getTop() + ringStage.getHeight() * 0.5f;
        float dy = (totalH * 0.5f) - stageCenterInRoot;
        clockBox.animate().translationY(dy).setDuration(380).setInterpolator(decel).start();
    }

    private void setFocusHidden(boolean hide) {
        focusHidden = hide;
        if (hide) {
            focusBtn.setText("Show");
            setPillColor(focusBtn, 0x2CEFECE4, 0xFFF3F0E8);
            topBar.animate().alpha(0f).translationY(-dp(8)).setDuration(260).setInterpolator(decel)
                    .withEndAction(() -> { if (focusHidden) topBar.setVisibility(INVISIBLE); }).start();
            controlsScroll.animate().alpha(0f).translationY(dp(16)).setDuration(260).setInterpolator(decel)
                    .withEndAction(() -> { if (focusHidden) controlsScroll.setVisibility(INVISIBLE); }).start();
            glideRingToScreenCenter();
            quietHint.setVisibility(VISIBLE);
            quietHint.setAlpha(0f);
            quietHint.animate().alpha(1f).setStartDelay(180).setDuration(320).start();
            vignetteView.animate().alpha(dimEnabled ? vignetteMaxAlpha : Math.max(0.35f, vignetteMaxAlpha * 0.45f)).setDuration(420).start();
        } else {
            focusBtn.setText("Quiet");
            setPillColor(focusBtn, 0x1AEFECE4, 0xFFE5E2D9);
            topBar.setVisibility(VISIBLE);
            topBar.animate().alpha(1f).translationY(0f).setDuration(260).setInterpolator(decel).start();
            controlsScroll.setVisibility(VISIBLE);
            controlsScroll.animate().alpha(1f).translationY(0f).setDuration(280).setInterpolator(decel).start();
            clockBox.animate().translationY(0f).setDuration(340).setInterpolator(decel).start();
            quietHint.animate().alpha(0f).setDuration(160)
                    .withEndAction(() -> { if (!focusHidden) quietHint.setVisibility(GONE); }).start();
            vignetteView.animate().alpha(dimEnabled ? vignetteMaxAlpha : vignetteMaxAlpha * 0.24f).setDuration(360).start();
        }
    }

    private void rebuildDurationRow() {
        presetDurRow.removeAllViews();
        for (int m : PRESET_MINUTES) {
            final int mm = m;
            boolean sel = (selectedMinutes == mm);
            TextView p = makeGlassPill(m + "m",
                    sel ? accentColor : 0x18EFECE4,
                    sel ? accentFgColor : 0xFFDAD7CE,
                    v -> {
                        Haptics.tick(v);
                        selectedMinutes = mm;
                        timerDurationMs = mm * 60_000L;
                        timerRemainingMs = timerDurationMs;
                        running = false;
                        halfwayChimeDone = false;
                        if (boundConfig != null) { boundConfig.timerLastMinutes = mm; notifyStyleChanged(); }
                        rebuildDurationRow();
                        updateStartBtn();
                        ringView.triggerEcho(0.45f);
                        updateDisplay(System.currentTimeMillis());
                    });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, dp(33));
            lp.leftMargin = dp(3);
            lp.rightMargin = dp(3);
            presetDurRow.addView(p, lp);
        }
        boolean customSel = (selectedMinutes == -1);
        TextView customDur = makeGlassPill("Custom",
                customSel ? accentColor : 0x1CEFECE4,
                customSel ? accentFgColor : 0xFFEAE7DF,
                v -> { Haptics.soft(v); promptCustomMinutes(); });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(33));
        clp.leftMargin = dp(3);
        clp.rightMargin = dp(3);
        presetDurRow.addView(customDur, clp);
    }

    private void rebuildBackdropRow() {
        backdropRow.removeAllViews();
        for (int i = 0; i < BACKDROP_NAMES.length; i++) {
            final String nm = BACKDROP_NAMES[i];
            boolean sel = nm.equals(activeBackdrop);
            TextView p = makeGlassPill(BACKDROP_LABELS[i],
                    sel ? accentColor : 0x16EFECE4,
                    sel ? accentFgColor : 0xFFD4D1C8,
                    v -> {
                        Haptics.tick(v);
                        activeBackdrop = nm;
                        if (boundConfig != null) { boundConfig.timerLastBackdrop = nm; notifyStyleChanged(); }
                        cb.onBackdropSelected(nm);
                        ringView.triggerEcho(0.5f);
                        rebuildBackdropRow();
                    });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, dp(31));
            lp.leftMargin = dp(3);
            lp.rightMargin = dp(3);
            backdropRow.addView(p, lp);
        }
    }

    private void rebuildLaps() {
        lapCountText.setText(String.valueOf(laps.size()));
        lapList.removeAllViews();
        if (laps.isEmpty()) {
            TextView empty = new TextView(ctx);
            empty.setText("Tap Lap while running");
            empty.setTextColor(0x709C9A93);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            empty.setGravity(Gravity.CENTER);
            empty.setTextAlignment(TEXT_ALIGNMENT_CENTER);
            empty.setPadding(dp(8), dp(20), dp(8), dp(10));
            lapList.addView(empty, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            return;
        }
        for (int i = 0; i < laps.size(); i++) {
            String[] pair = laps.get(i);
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(2), dp(5), dp(2), dp(5));

            TextView tagTv = new TextView(ctx);
            tagTv.setText(pair[0]);
            tagTv.setTextColor(i == 0 ? 0xFFD9D5CC : 0xFF9C9A93);
            tagTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            row.addView(tagTv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView timeTv = new TextView(ctx);
            timeTv.setText(pair[1]);
            timeTv.setTextColor(i == 0 ? 0xFFF3F0E8 : 0xFFC5C2B9);
            timeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            timeTv.setFontFeatureSettings("tnum");
            timeTv.setGravity(Gravity.END);
            row.addView(timeTv);

            lapList.addView(row, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            if (i < laps.size() - 1) {
                View sep = new View(ctx);
                sep.setBackgroundColor(0x10EFECE4);
                lapList.addView(sep, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1));
            }
        }
    }

    private void promptCustomMinutes() {
        EditText in = new EditText(ctx);
        in.setInputType(InputType.TYPE_CLASS_NUMBER);
        in.setHint("Minutes (1–240)");
        in.setTextColor(0xFFEFECE4);
        in.setHintTextColor(0xFF8E8C85);
        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setPadding(dp(18), dp(8), dp(18), dp(4));
        wrap.addView(in, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(ctx, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("Custom Timer")
                .setView(wrap)
                .setPositiveButton("Set", (d, w) -> {
                    try {
                        int m = Integer.parseInt(in.getText().toString().trim());
                        if (m > 0 && m <= 240) {
                            selectedMinutes = -1;
                            for (int pm : PRESET_MINUTES) if (pm == m) selectedMinutes = m;
                            timerDurationMs = m * 60_000L;
                            timerRemainingMs = timerDurationMs;
                            running = false;
                            halfwayChimeDone = false;
                            if (boundConfig != null) { boundConfig.timerLastMinutes = m; notifyStyleChanged(); }
                            rebuildDurationRow();
                            updateStartBtn();
                            ringView.triggerEcho(0.4f);
                            updateDisplay(System.currentTimeMillis());
                        }
                    } catch (Exception ignored) {}
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateDisplay(long now) {
        float density = ctx.getResources().getDisplayMetrics().density;
        float ringDp = ringSizePx / Math.max(1f, density);
        float pr;
        if (isStopwatch) {
            timeText.setText(formatMs(swElapsedMs, true));
            float baseSp = swElapsedMs >= 3600_000L ? 32f : 38f;
            timeText.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.min(baseSp, ringDp * 0.145f) * textScale);
            pr = (swElapsedMs % 60_000L) / 60_000f;
            ringView.progress = pr;
        } else {
            timeText.setText(formatMs(timerRemainingMs, false));
            float baseSp = timerRemainingMs >= 3600_000L ? 34f : 48f;
            timeText.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.min(baseSp, ringDp * 0.175f) * textScale);
            pr = timerDurationMs > 0
                    ? Math.max(0f, Math.min(1f, timerRemainingMs / (float) timerDurationMs))
                    : 0f;
            ringView.progress = pr;
        }

        // Sub-meta readout (Finish time / % elapsed)
        if (showMeta == FluidConfig.TMETA_OFF || isStopwatch) {
            metaLabel.setVisibility(GONE);
        } else {
            metaLabel.setVisibility(VISIBLE);
            int pct = Math.round((1f - pr) * 100f);
            String endStr = END_TIME_FMT.format(new Date(now + Math.max(0L, timerRemainingMs)));
            if (showMeta == FluidConfig.TMETA_END_TIME) metaLabel.setText("ends " + endStr);
            else if (showMeta == FluidConfig.TMETA_PERCENT) metaLabel.setText(pct + "% complete");
            else metaLabel.setText(pct + "%  ·  " + endStr);
        }

        // Smooth breathing guide + ambient idle halo
        float halo = 0.24f;
        if (breathMode == 1) {
            float p = (now % 16000L) / 1000f;
            float e;
            if (p < 4f) { e = easeInOut(p / 4f); breathLabel.setText("inhale"); }
            else if (p < 8f) { e = 1f; breathLabel.setText("hold"); }
            else if (p < 12f) { e = 1f - easeInOut((p - 8f) / 4f); breathLabel.setText("exhale"); }
            else { e = 0f; breathLabel.setText("rest"); }
            ringView.breathScale = 0.90f + 0.10f * e;
            halo = 0.30f + 0.65f * e;
        } else if (breathMode == 2) {
            float p = (now % 19000L) / 1000f;
            float e;
            if (p < 4f) { e = easeInOut(p / 4f); breathLabel.setText("inhale"); }
            else if (p < 11f) { e = 1f; breathLabel.setText("hold gently"); }
            else { e = 1f - easeInOut((p - 11f) / 8f); breathLabel.setText("exhale slowly"); }
            ringView.breathScale = 0.90f + 0.10f * e;
            halo = 0.30f + 0.65f * e;
        } else if (breathMode == 3) {
            float p = (now % 10000L) / 1000f;
            float e = p < 5f ? easeInOut(p / 5f) : (1f - easeInOut((p - 5f) / 5f));
            breathLabel.setText(p < 5f ? "inhale" : "exhale");
            ringView.breathScale = 0.91f + 0.09f * e;
            halo = 0.28f + 0.62f * e;
        } else if (breathMode == 4) {
            float tIn = Math.max(2f, breathInSec);
            float tH1 = Math.max(0f, breathHold1Sec);
            float tOut = Math.max(2f, breathOutSec);
            float tH2 = Math.max(0f, breathHold2Sec);
            float total = Math.max(4f, tIn + tH1 + tOut + tH2);
            float p = ((now / 1000.0f) % total);
            float e;
            if (p < tIn) { e = easeInOut(p / tIn); breathLabel.setText("inhale"); }
            else if (p < tIn + tH1) { e = 1f; breathLabel.setText("hold"); }
            else if (p < tIn + tH1 + tOut) { e = 1f - easeInOut((p - tIn - tH1) / tOut); breathLabel.setText("exhale"); }
            else { e = 0f; breathLabel.setText("rest"); }
            ringView.breathScale = 0.90f + 0.10f * e;
            halo = 0.28f + 0.64f * e;
        } else {
            if (running) {
                float p = (now % 5400L) / 5400f;
                float wave = 0.5f - 0.5f * (float) Math.cos(p * Math.PI * 2.0);
                ringView.breathScale = 0.985f + 0.015f * wave;
                halo = 0.32f + 0.38f * wave;
                breathLabel.setText(isStopwatch ? "counting" : "focusing");
            } else {
                float p = (now % 7600L) / 7600f;
                float wave = 0.5f - 0.5f * (float) Math.cos(p * Math.PI * 2.0);
                ringView.breathScale = 0.994f + 0.006f * wave;
                halo = 0.18f + 0.14f * wave;
                breathLabel.setText(isStopwatch ? "stopwatch" : (timerRemainingMs == 0L ? "complete" : "ready"));
            }
        }
        ringView.haloStrength = halo;
        ringView.running = running;
        ringView.echoesEnabled = showEchoes;
        ringView.stepEchoes(now);
        ringView.invalidate();
    }

    private static float easeInOut(float t) {
        float c = Math.max(0f, Math.min(1f, t));
        return c * c * (3f - 2f * c);
    }

    private String formatMs(long ms, boolean showTenths) {
        long totalSec = Math.max(0L, ms / 1000L);
        long h = totalSec / 3600L;
        long m = (totalSec % 3600L) / 60L;
        long s = totalSec % 60L;
        if (showTenths) {
            long cs = (ms % 1000L) / 10L;
            if (h > 0) return String.format(Locale.US, "%d:%02d:%02d", h, m, s);
            return String.format(Locale.US, "%02d:%02d.%02d", m, s, cs);
        } else {
            if (h > 0) return String.format(Locale.US, "%d:%02d:%02d", h, m, s);
            return String.format(Locale.US, "%02d:%02d", m, s);
        }
    }

    private void playCalmChime(double baseFreq, float gain, float seconds) {
        new Thread(() -> {
            try {
                int sr = 22050;
                int dur = Math.round(sr * seconds);
                short[] pcm = new short[dur];
                for (int i = 0; i < dur; i++) {
                    double t = i / (double) sr;
                    double env = Math.exp(-t * (2.6 / Math.max(0.8f, seconds))) * Math.min(1.0, t * 48.0);
                    double sig = Math.sin(2.0 * Math.PI * baseFreq * t) * 0.58
                            + Math.sin(2.0 * Math.PI * (baseFreq * 1.5) * t) * 0.18
                            + Math.sin(2.0 * Math.PI * (baseFreq * 2.0) * t) * 0.24;
                    pcm[i] = (short) (sig * env * 14500.0 * gain);
                }
                AudioTrack track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sr)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(pcm.length * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build();
                track.write(pcm, 0, pcm.length);
                track.play();
                Thread.sleep((long) (seconds * 1000f) + 120L);
                track.release();
            } catch (Throwable ignored) {}
        }, "FluidiaChime").start();
    }

    /**
     * Horological zen dial view supporting 6 styles:
     * Ticks, Minimal Ring, Dots, Arc Only, Compass, and Orbit.
     */
    private static class RingView extends View {
        float progress = 1f;
        float breathScale = 1f;
        float haloStrength = 0.24f;
        boolean running = false;

        int accentColor = 0xFFE8E4DA;
        int dialStyle = FluidConfig.DIAL_TICKS;
        float widthScale = 1.0f;
        float sizeScale = 1.0f;
        boolean showBead = true;
        boolean echoesEnabled = true;
        boolean arcGradient = true;

        private static class Echo {
            final long startMs;
            final float alpha;
            Echo(long startMs, float alpha) { this.startMs = startMs; this.alpha = alpha; }
        }
        private final List<Echo> echoes = new ArrayList<>();

        final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint innerRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint arcGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint beadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint echoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final RadialGradient haloShader;
        final Matrix haloMatrix = new Matrix();
        final Matrix sweepMatrix = new Matrix();
        SweepGradient sweepShader;
        int lastSweepAccent = 0;
        final RectF rect = new RectF();
        final RectF orbitRect = new RectF();
        final float d;

        RingView(Context ctx) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;

            haloShader = new RadialGradient(
                    0f, 0f, 1f,
                    new int[]{0xFFEEEBE3, 0x55EEEBE3, 0x00EEEBE3},
                    new float[]{0.0f, 0.56f, 1.0f},
                    Shader.TileMode.CLAMP);
            haloPaint.setShader(haloShader);

            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(0x200A0C12);

            innerRingPaint.setStyle(Paint.Style.STROKE);
            innerRingPaint.setColor(0x18EFECE4);
            innerRingPaint.setStrokeWidth(0.9f * d);

            tickPaint.setStyle(Paint.Style.STROKE);
            tickPaint.setStrokeCap(Paint.Cap.ROUND);
            dotPaint.setStyle(Paint.Style.FILL);

            trackPaint.setStyle(Paint.Style.STROKE);
            trackPaint.setColor(0x24EFECE4);
            trackPaint.setStrokeWidth(1.6f * d);

            arcGlowPaint.setStyle(Paint.Style.STROKE);
            arcGlowPaint.setStrokeCap(Paint.Cap.ROUND);

            arcPaint.setStyle(Paint.Style.STROKE);
            arcPaint.setStrokeCap(Paint.Cap.ROUND);

            beadPaint.setStyle(Paint.Style.FILL);
            echoPaint.setStyle(Paint.Style.STROKE);
            echoPaint.setStrokeWidth(1.2f * d);
        }

        void triggerEcho(float strength) {
            if (!echoesEnabled) return;
            echoes.add(new Echo(System.currentTimeMillis(), Math.max(0.15f, Math.min(1f, strength))));
            if (echoes.size() > 5) echoes.remove(0);
        }

        void stepEchoes(long now) {
            for (int i = echoes.size() - 1; i >= 0; i--) {
                if (now - echoes.get(i).startMs > 1650L) echoes.remove(i);
            }
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            if (w <= 0f || h <= 0f) return;
            float cx = w * 0.5f, cy = h * 0.5f;
            float baseR = Math.min(w, h) * 0.365f * sizeScale;
            float r = baseR * breathScale;
            long now = System.currentTimeMillis();

            int accR = (accentColor >> 16) & 0xFF;
            int accG = (accentColor >> 8) & 0xFF;
            int accB = accentColor & 0xFF;

            // 1. Soft breathing radial halo
            float haloR = r * 1.32f;
            haloMatrix.reset();
            haloMatrix.setScale(haloR, haloR);
            haloMatrix.postTranslate(cx, cy);
            haloShader.setLocalMatrix(haloMatrix);
            haloPaint.setAlpha(Math.round((0.08f + 0.17f * haloStrength) * 255f));
            c.drawCircle(cx, cy, haloR, haloPaint);

            // 2. Expanding echo ripples
            if (echoesEnabled) {
                for (Echo ec : echoes) {
                    float t = (now - ec.startMs) / 1650f;
                    if (t < 0f || t > 1f) continue;
                    float ease = 1f - (1f - t) * (1f - t);
                    float er = r + baseR * 0.30f * ease;
                    int ea = Math.round(ec.alpha * (1f - ease) * 145f);
                    echoPaint.setColor(Color.argb(ea, accR, accG, accB));
                    c.drawCircle(cx, cy, er, echoPaint);
                }
            }

            // 3. Quiet center disc & inner dial bezel
            if (dialStyle != FluidConfig.DIAL_ARC) {
                c.drawCircle(cx, cy, r - 4f * d, fillPaint);
            }
            if (dialStyle == FluidConfig.DIAL_TICKS || dialStyle == FluidConfig.DIAL_RING
                    || dialStyle == FluidConfig.DIAL_COMPASS) {
                innerRingPaint.setColor(Color.argb(26, accR, accG, accB));
                c.drawCircle(cx, cy, r - 14f * d, innerRingPaint);
            }

            // 4. Dial markers per style
            if (dialStyle == FluidConfig.DIAL_TICKS) {
                float outerTick = r - 6f * d;
                for (int i = 0; i < 60; i++) {
                    boolean major = (i % 5 == 0);
                    double a = (i * 6.0 - 90.0) * Math.PI / 180.0;
                    float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                    float innerTick = outerTick - (major ? 6.2f : 3.0f) * d;
                    tickPaint.setStrokeWidth((major ? 1.25f : 0.75f) * d);
                    tickPaint.setColor(major ? Color.argb(92, accR, accG, accB) : 0x22EFECE4);
                    c.drawLine(cx + ca * innerTick, cy + sa * innerTick,
                            cx + ca * outerTick, cy + sa * outerTick, tickPaint);
                }
            } else if (dialStyle == FluidConfig.DIAL_DOTS) {
                float dotR = r - 10f * d;
                for (int i = 0; i < 12; i++) {
                    boolean q = (i % 3 == 0);
                    double a = (i * 30.0 - 90.0) * Math.PI / 180.0;
                    float dx = cx + (float) Math.cos(a) * dotR;
                    float dy = cy + (float) Math.sin(a) * dotR;
                    dotPaint.setColor(q ? Color.argb(145, accR, accG, accB) : Color.argb(60, accR, accG, accB));
                    c.drawCircle(dx, dy, (q ? 2.6f : 1.5f) * d, dotPaint);
                }
            } else if (dialStyle == FluidConfig.DIAL_COMPASS) {
                // Fine degree ticks + delicate cardinal ticks
                float outer = r - 5f * d;
                for (int i = 0; i < 24; i++) {
                    boolean card = (i % 6 == 0);
                    double a = (i * 15.0 - 90.0) * Math.PI / 180.0;
                    float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                    float inner = outer - (card ? 10.5f : 3.5f) * d;
                    tickPaint.setStrokeWidth((card ? 1.4f : 0.75f) * d);
                    tickPaint.setColor(card ? Color.argb(122, accR, accG, accB) : 0x24EFECE4);
                    c.drawLine(cx + ca * inner, cy + sa * inner, cx + ca * outer, cy + sa * outer, tickPaint);
                }
                // Faint outer compass bezel
                innerRingPaint.setColor(Color.argb(24, accR, accG, accB));
                c.drawCircle(cx, cy, r + 9f * d, innerRingPaint);
            } else if (dialStyle == FluidConfig.DIAL_ORBIT) {
                // Counter-rotating gentle orbital rings
                float rot1 = (now * (running ? 0.012f : 0.004f)) % 360f;
                float rot2 = (-now * (running ? 0.009f : 0.003f)) % 360f;
                c.save();
                c.rotate(rot1, cx, cy);
                orbitRect.set(cx - r * 1.07f, cy - r * 0.90f, cx + r * 1.07f, cy + r * 0.90f);
                innerRingPaint.setColor(Color.argb(46, accR, accG, accB));
                c.drawOval(orbitRect, innerRingPaint);
                c.restore();

                c.save();
                c.rotate(rot2, cx, cy);
                orbitRect.set(cx - r * 0.94f, cy - r * 1.08f, cx + r * 0.94f, cy + r * 1.08f);
                innerRingPaint.setColor(Color.argb(28, accR, accG, accB));
                c.drawOval(orbitRect, innerRingPaint);
                // Delicate orbiting moon dot
                double ma = Math.toRadians(rot2 * 1.5);
                float mx = cx + (float) Math.cos(ma) * r * 0.94f;
                float my = cy + (float) Math.sin(ma) * r * 1.08f;
                dotPaint.setColor(Color.argb(145, accR, accG, accB));
                c.drawCircle(mx, my, 2.2f * d, dotPaint);
                c.restore();
            }

            // 5. Base hairline track
            rect.set(cx - r, cy - r, cx + r, cy + r);
            if (dialStyle != FluidConfig.DIAL_ARC) {
                trackPaint.setStrokeWidth(1.5f * widthScale * d);
                c.drawArc(rect, 0f, 360f, false, trackPaint);
            }

            // 6. Luminous progress arc (with subtle alabaster-accent SweepGradient) + tip bead
            float sweep = Math.max(0f, Math.min(360f, progress * 360f));
            if (sweep > 0.5f) {
                arcGlowPaint.setStrokeWidth(8.4f * widthScale * d);
                arcGlowPaint.setColor(Color.argb(Math.round((0.14f + 0.14f * haloStrength) * 255f), accR, accG, accB));
                arcPaint.setStrokeWidth(2.6f * widthScale * d);
                if (arcGradient) {
                    if (sweepShader == null || lastSweepAccent != accentColor) {
                        lastSweepAccent = accentColor;
                        int softEnd = Color.argb(255,
                                Math.min(255, (accR + 255) / 2),
                                Math.min(255, (accG + 255) / 2),
                                Math.min(255, (accB + 255) / 2));
                        sweepShader = new SweepGradient(0f, 0f,
                                new int[]{Color.argb(150, accR, accG, accB), accentColor, softEnd, accentColor},
                                new float[]{0f, 0.45f, 0.85f, 1f});
                    }
                    sweepMatrix.reset();
                    sweepMatrix.setRotate(-90f);
                    sweepMatrix.postTranslate(cx, cy);
                    sweepShader.setLocalMatrix(sweepMatrix);
                    arcPaint.setShader(sweepShader);
                } else {
                    arcPaint.setShader(null);
                    arcPaint.setColor(Color.argb(238, accR, accG, accB));
                }
                c.drawArc(rect, -90f, sweep, false, arcGlowPaint);
                c.drawArc(rect, -90f, sweep, false, arcPaint);

                if (showBead && sweep < 358f) {
                    double tipRad = (-90.0 + sweep) * Math.PI / 180.0;
                    float bx = cx + (float) Math.cos(tipRad) * r;
                    float by = cy + (float) Math.sin(tipRad) * r;
                    beadPaint.setColor(Color.argb(92, accR, accG, accB));
                    c.drawCircle(bx, by, (running ? 6.6f : 5.0f) * Math.max(0.85f, widthScale * 0.9f) * d, beadPaint);
                    beadPaint.setColor(0xFFF8F6F0);
                    c.drawCircle(bx, by, (running ? 3.3f : 2.7f) * Math.max(0.85f, widthScale * 0.9f) * d, beadPaint);
                }
            }
        }
    }

    private TextView makeCircleBtn(String txt, OnClickListener l) {
        TextView tv = new TextView(ctx);
        tv.setText(txt);
        tv.setTextColor(0xFFEAE7DF);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        tv.setGravity(Gravity.CENTER);
        tv.setTextAlignment(TEXT_ALIGNMENT_CENTER);
        tv.setIncludeFontPadding(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(0x280E1015);
        bg.setStroke(dp(1), 0x22EFECE4);
        tv.setBackground(bg);
        tv.setOnClickListener(l);
        return tv;
    }

    private TextView makeSegTab(String txt, boolean active, OnClickListener l) {
        TextView tv = new TextView(ctx);
        tv.setText(txt);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
        tv.getPaint().setFakeBoldText(true);
        tv.setGravity(Gravity.CENTER);
        tv.setTextAlignment(TEXT_ALIGNMENT_CENTER);
        tv.setIncludeFontPadding(false);
        tv.setPadding(dp(15), dp(7), dp(15), dp(7));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(17));
        tv.setBackground(bg);
        setSegTabStyle(tv, active);
        tv.setOnClickListener(l);
        return tv;
    }

    private void setSegTabStyle(TextView tv, boolean active) {
        tv.setTextColor(active ? accentFgColor : 0xFFC5C2B9);
        GradientDrawable bg = (GradientDrawable) tv.getBackground();
        bg.setColor(active ? accentColor : 0x00000000);
        bg.setCornerRadius(dp(17) * cornerScale);
    }

    private TextView makeGlassPill(String txt, int bgCol, int fgCol, OnClickListener l) {
        TextView tv = new TextView(ctx);
        tv.setText(txt);
        tv.setTextColor(fgCol);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.6f);
        tv.getPaint().setFakeBoldText(true);
        tv.setGravity(Gravity.CENTER);
        tv.setTextAlignment(TEXT_ALIGNMENT_CENTER);
        tv.setIncludeFontPadding(false);
        tv.setPadding(dp(12), dp(6), dp(12), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgCol);
        bg.setCornerRadius(dp(17) * cornerScale);
        bg.setStroke(dp(1), 0x1EEFECE4);
        tv.setBackground(bg);
        if (l != null) tv.setOnClickListener(l);
        return tv;
    }

    private void setPillColor(TextView tv, int bgCol, int fgCol) {
        tv.setTextColor(fgCol);
        GradientDrawable bg = (GradientDrawable) tv.getBackground();
        bg.setColor(bgCol);
        bg.setCornerRadius(dp(17) * cornerScale);
    }

    private TextView makeActionBtn(String txt, int bgCol, int fgCol, boolean bordered, OnClickListener l) {
        TextView tv = new TextView(ctx);
        tv.setText(txt);
        tv.setTextColor(fgCol);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.8f);
        tv.getPaint().setFakeBoldText(true);
        tv.setGravity(Gravity.CENTER);
        tv.setTextAlignment(TEXT_ALIGNMENT_CENTER);
        tv.setIncludeFontPadding(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgCol);
        bg.setCornerRadius(dp(24) * cornerScale);
        if (bordered) bg.setStroke(dp(1), 0x22EFECE4);
        tv.setBackground(bg);
        tv.setOnClickListener(l);
        return tv;
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics()));
    }
}
