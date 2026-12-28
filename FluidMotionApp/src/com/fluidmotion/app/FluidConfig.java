package com.fluidmotion.app;

import org.json.JSONException;
import org.json.JSONObject;

public class FluidConfig {
    // Simulation modes
    public static final int SIM_FLUID_ONLY = 0;
    public static final int SIM_PARTICLES_ONLY = 1;
    public static final int SIM_HYBRID = 2;

    // Touch modes
    public static final int TOUCH_SWIRL = 0;
    public static final int TOUCH_DYE = 1;
    public static final int TOUCH_ATTRACT = 2;
    public static final int TOUCH_REPEL = 3;
    public static final int TOUCH_VORTEX = 4;
    public static final int TOUCH_WALL = 5;
    public static final int TOUCH_ERASE = 6;
    public static final int TOUCH_PLACE_OBJECT = 7;

    // Wall drawing tools
    public static final int WALL_FREEHAND = 0;
    public static final int WALL_LINE = 1;
    public static final int WALL_CIRCLE = 2;
    public static final int WALL_RECT = 3;

    // Wall visual styles
    public static final int WALL_STYLE_BEVEL = 0;
    public static final int WALL_STYLE_NEON = 1;
    public static final int WALL_STYLE_GLASS = 2;

    // Fluid color modes
    public static final int COLOR_SINGLE = 0;
    public static final int COLOR_DUAL = 1;
    public static final int COLOR_TRI = 2;
    public static final int COLOR_RAINBOW = 3;
    public static final int COLOR_SPEED = 4;

    // Blend modes
    public static final int BLEND_ADDITIVE = 0;
    public static final int BLEND_NORMAL = 1;
    public static final int BLEND_SCREEN = 2;

    // Particle color modes
    public static final int PCOLOR_OBJECT = 0;
    public static final int PCOLOR_FLUID = 1;
    public static final int PCOLOR_VELOCITY = 2;
    public static final int PCOLOR_RAINBOW = 3;

    // Particle shapes
    public static final int PSHAPE_DOT = 0;
    public static final int PSHAPE_STREAK = 1;
    public static final int PSHAPE_BUBBLE = 2;
    public static final int PSHAPE_DIAMOND = 3;
    public static final int PSHAPE_STAR = 4;
    public static final int PSHAPE_TRIANGLE = 5;

    // Symmetry modes
    public static final int SYM_NONE = 0;
    public static final int SYM_X = 1;
    public static final int SYM_Y = 2;
    public static final int SYM_QUAD = 3;
    public static final int SYM_KALEIDO = 4;

    // UI theme surfaces
    public static final int UI_CHARCOAL = 0;
    public static final int UI_OBSIDIAN = 1;
    public static final int UI_MIDNIGHT = 2;
    public static final int UI_FROSTED = 3;
    public static final int UI_PAPER = 4;
    public static final int UI_DUSK = 5;
    public static final int UI_FOREST = 6;

    // Typography styles
    public static final int FONT_SERIF = 0;
    public static final int FONT_SANS = 1;
    public static final int FONT_MONO = 2;

    // Corner styles
    public static final int RADIUS_SHARP = 0;
    public static final int RADIUS_SOFT = 1;
    public static final int RADIUS_PILL = 2;

    // Home stone styles
    public static final int STONE_GLASS = 0;
    public static final int STONE_OUTLINE = 1;
    public static final int STONE_MINIMAL = 2;
    public static final int STONE_FROSTED = 3;
    public static final int STONE_SOLID = 4;
    public static final int STONE_SOFT = 5;

    // Timer dial styles
    public static final int DIAL_TICKS = 0;
    public static final int DIAL_RING = 1;
    public static final int DIAL_DOTS = 2;
    public static final int DIAL_ARC = 3;
    public static final int DIAL_COMPASS = 4;
    public static final int DIAL_ORBIT = 5;

    // Timer meta readout modes
    public static final int TMETA_OFF = 0;
    public static final int TMETA_END_TIME = 1;
    public static final int TMETA_PERCENT = 2;
    public static final int TMETA_BOTH = 3;

    // ---- Simulation Mode ----
    public int simMode = SIM_HYBRID;

    // ---- Colors ----
    public int bgColor = 0xFF04050B;
    public int bgColor2 = 0xFF0B0F20;
    public boolean bgGradientEnabled = true;

    public int fluidColor1 = 0xFF00D4E6;
    public int fluidColor2 = 0xFF9333EA;
    public int fluidColor3 = 0xFFE11D74;
    public int fluidColorMode = COLOR_TRI;
    public int blendMode = BLEND_ADDITIVE;

    public int particleColor = 0xFF67E8F9;
    public int particleColorMode = PCOLOR_FLUID;
    public int wallColor = 0xFF38BDF8;
    public int fieldColor = 0xFFFFFFFF;

    // ---- Opacity & Brightness ----
    public float brightness = 0.55f;           // Master fluid brightness (0.1..1.5)
    public float particleBrightness = 0.68f;   // Particle brightness (0.1..1.5)
    public float fluidOpacity = 0.88f;
    public float particleOpacity = 0.58f;
    public float wallOpacity = 0.90f;
    public float fieldOpacity = 0.80f;
    public float uiOpacity = 0.90f;

    // ---- Fluid Physics ----
    public float velocityDissipation = 0.982f;
    public float dyeDissipation = 0.970f;
    public float vorticity = 28.0f;
    public float pressure = 0.80f;
    public int pressureIterations = 20;
    public float diffusion = 0.10f;
    public float gravityX = 0.0f;
    public float gravityY = 0.0f;
    public float buoyancy = 0.20f;
    public float turbulence = 0.28f;
    public float turbulenceScale = 2.6f;
    public float timeScale = 1.0f;
    public int simResolution = 1;              // 0=96, 1=144, 2=192, 3=256
    public boolean paused = false;

    // ---- Touch & Motion ----
    public int touchMode = TOUCH_SWIRL;
    public int placeFieldType = FieldObject.TYPE_EMITTER;
    public float brushRadius = 0.0075f;
    public float forceStrength = 6.0f;
    public float dyeIntensity = 0.52f;
    public boolean tiltEnabled = false;
    public float tiltSensitivity = 1.0f;
    public boolean shakeBurstEnabled = true;
    public boolean autoMotion = false;         // Touch-only by default
    public float autoMotionIntensity = 0.55f;
    public float autoMotionSpeed = 0.85f;

    // ---- Walls & Obstacles ----
    public int wallTool = WALL_FREEHAND;
    public int wallStyle = WALL_STYLE_NEON;

    // ---- Particles ----
    public boolean particlesEnabled = true;
    public int particleCount = 1800;
    public float particleSize = 3.8f;
    public int particleShape = PSHAPE_STREAK;
    public float particleDrag = 0.962f;
    public float particleFluidCoupling = 1.10f;
    public float particleGravity = 0.0f;
    public float particleGlow = 0.34f;
    public float particleTrail = 0.55f;        // Trail persistence for Particles Only mode
    public float particleBounce = 0.62f;       // Wall bounce restitution (0.1..0.98)
    public float particleTouchForce = 4.5f;    // Direct particle touch push/pull force

    // ---- Fun Elements ----
    public boolean funRain = false;            // Falling drops/meteors hitting walls
    public boolean funFireworks = false;       // Tap bursts sparkling fireworks
    public boolean funPulse = false;           // Rhythmic gentle radial wave pulse

    // ---- Visual FX ----
    public float bloomIntensity = 0.25f;
    public boolean shadingEnabled = true;
    public float shadingStrength = 0.70f;
    public float edgeContrast = 1.15f;
    public int symmetryMode = SYM_NONE;
    public boolean showFieldIcons = true;
    public boolean hapticsEnabled = true;

    // ---- Audio Reactivity ----
    public static final int AUDIO_SRC_AUTO = 0;      // System Output (Spotify/Media) → Mic fallback
    public static final int AUDIO_SRC_OUTPUT = 1;    // Global output mix via Visualizer(0) (headphones ok)
    public static final int AUDIO_SRC_MIC = 2;       // Microphone capture (always works on speakers)

    public static final int AUDIO_WAVE_RIBBON = 0;   // Horizontal oscilloscope silk ribbon
    public static final int AUDIO_WAVE_CIRCLE = 1;   // Radial zen acoustic ring
    public static final int AUDIO_WAVE_MIRROR = 2;   // Symmetric dual wave curtains
    public static final int AUDIO_WAVE_SPECTRUM = 3; // Vertical fluid equalizer bars
    public static final int AUDIO_WAVE_DRIFT = 4;    // Free-floating drift (classic)

    public boolean audioEnabled = false;
    public int audioSource = AUDIO_SRC_AUTO;
    public boolean audioWallpaper = true;
    public float audioSensitivity = 1.25f;
    public int audioWaveMode = AUDIO_WAVE_RIBBON;
    public float audioWaveStrength = 1.0f;           // 0.2..2.0 particle waveform spring lock
    public float audioFluidReact = 1.15f;            // 0.2..2.5 continuous fluid wave current strength
    public boolean audioAffectsDye = true;
    public boolean audioAffectsForce = true;
    public boolean audioAffectsParticles = true;
    public boolean audioAffectsGlow = true;

    // ---- App / Interface Customization ----
    public int uiThemeStyle = UI_CHARCOAL;
    public int uiAccentColor = 0xFFE8E4DA;
    public int uiFontStyle = FONT_SERIF;
    public int uiRadiusScale = RADIUS_PILL;
    public int panelHeightPct = 54;
    public boolean showFps = true;
    public boolean showModeStrip = true;
    public boolean keepScreenOn = true;

    // ---- Home Screen Customization ----
    public String homeTitle = "Fluidworks";
    public int homeStoneStyle = STONE_GLASS;
    public float homeMotionScale = 1.0f;
    public boolean homeShowSubtitles = true;
    public boolean homeShowHalo = true;
    public boolean homeTiltEnabled = true;
    public String homeBackdropPreset = "Midnight Zen";
    public float homeWordmarkScale = 1.0f;
    public float homeRippleScale = 1.0f;
    public boolean homePoeticLabels = false;

    // ---- Timer & Stopwatch Customization ----
    public int timerDialStyle = DIAL_TICKS;
    public float timerRingWidth = 1.0f;
    public float timerRingScale = 1.0f;
    public float timerVignetteAlpha = 1.0f;
    public boolean timerShowIntention = true;
    public String timerCustomIntention = "";
    public boolean timerShowBead = true;
    public boolean timerShowEchoes = true;
    public boolean timerAutoQuiet = false;
    public boolean timerHalfwayBell = true;
    public boolean timerChimeEnabled = true;
    public int timerChimeTone = 0;             // 0=396, 1=528, 2=288, 3=639
    public float timerChimeVolume = 0.75f;
    public int timerLastMinutes = 5;
    public String timerLastBackdrop = "Midnight Zen";
    public int timerBreathMode = 0;            // 0=Off, 1=4-4-4-4, 2=4-7-8, 3=5-5, 4=Custom
    public int timerBreathInSec = 4;
    public int timerBreathHold1Sec = 4;
    public int timerBreathOutSec = 6;
    public int timerBreathHold2Sec = 0;
    public int timerShowMeta = TMETA_END_TIME; // 0=Off, 1=End Time, 2=Percent, 3=Both
    public float timerTextScale = 1.0f;        // 0.80..1.25
    public boolean timerGlassDock = true;
    public boolean timerArcGradient = true;

    public int getGridSize() {
        switch (simResolution) {
            case 0: return 96;
            case 2: return 192;
            case 3: return 256;
            default: return 144;
        }
    }

    public boolean renderFluid() {
        return simMode != SIM_PARTICLES_ONLY;
    }

    public boolean renderParticles() {
        if (simMode == SIM_PARTICLES_ONLY) return true;
        if (simMode == SIM_FLUID_ONLY) return false;
        return particlesEnabled;
    }

    public android.graphics.Typeface getDisplayTypeface() {
        switch (uiFontStyle) {
            case FONT_SANS: return android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.NORMAL);
            case FONT_MONO: return android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.NORMAL);
            default: return android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.NORMAL);
        }
    }

    public boolean isLightUiTheme() {
        return uiThemeStyle == UI_PAPER;
    }

    public int getUiSurfaceRgb() {
        switch (uiThemeStyle) {
            case UI_OBSIDIAN: return 0x050507;
            case UI_MIDNIGHT: return 0x0B1222;
            case UI_FROSTED: return 0x222630;
            case UI_PAPER: return 0xEDE8DF;
            case UI_DUSK: return 0x16121C;
            case UI_FOREST: return 0x0D1513;
            default: return 0x0E0F13;
        }
    }

    public int getUiInkColor() {
        return isLightUiTheme() ? 0xFF1A1B1E : 0xFFEFECE4;
    }

    public int getUiMutedColor() {
        return isLightUiTheme() ? 0xFF5D5B55 : 0xFF9C9A93;
    }

    public int getUiStrokeColor() {
        return isLightUiTheme() ? 0x281A1B1E : 0x22EFECE4;
    }

    public int getUiChipIdleBg() {
        return isLightUiTheme() ? 0x161A1B1E : 0x18EFECE4;
    }

    public int getAccentFgColor() {
        int r = (uiAccentColor >> 16) & 0xFF;
        int g = (uiAccentColor >> 8) & 0xFF;
        int b = uiAccentColor & 0xFF;
        double lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
        return lum > 0.56 ? 0xFF141518 : 0xFFF5F2EB;
    }

    public float getCornerScale() {
        switch (uiRadiusScale) {
            case RADIUS_SHARP: return 0.35f;
            case RADIUS_SOFT: return 0.68f;
            default: return 1.0f;
        }
    }

    public double getChimeBaseFreq() {
        switch (timerChimeTone) {
            case 1: return 528.0;
            case 2: return 288.0;
            case 3: return 639.0;
            default: return 396.0;
        }
    }

    public void copyPersonalPreferencesFrom(FluidConfig src) {
        if (src == null) return;
        uiThemeStyle = src.uiThemeStyle;
        uiAccentColor = src.uiAccentColor;
        uiFontStyle = src.uiFontStyle;
        uiRadiusScale = src.uiRadiusScale;
        uiOpacity = src.uiOpacity;
        panelHeightPct = src.panelHeightPct;
        showFps = src.showFps;
        showModeStrip = src.showModeStrip;
        keepScreenOn = src.keepScreenOn;
        hapticsEnabled = src.hapticsEnabled;
        audioSource = src.audioSource;
        audioWallpaper = src.audioWallpaper;
        audioWaveMode = src.audioWaveMode;
        audioWaveStrength = src.audioWaveStrength;
        audioFluidReact = src.audioFluidReact;

        homeTitle = src.homeTitle;
        homeStoneStyle = src.homeStoneStyle;
        homeMotionScale = src.homeMotionScale;
        homeShowSubtitles = src.homeShowSubtitles;
        homeShowHalo = src.homeShowHalo;
        homeTiltEnabled = src.homeTiltEnabled;
        homeBackdropPreset = src.homeBackdropPreset;
        homeWordmarkScale = src.homeWordmarkScale;
        homeRippleScale = src.homeRippleScale;
        homePoeticLabels = src.homePoeticLabels;

        timerDialStyle = src.timerDialStyle;
        timerRingWidth = src.timerRingWidth;
        timerRingScale = src.timerRingScale;
        timerVignetteAlpha = src.timerVignetteAlpha;
        timerShowIntention = src.timerShowIntention;
        timerCustomIntention = src.timerCustomIntention;
        timerShowBead = src.timerShowBead;
        timerShowEchoes = src.timerShowEchoes;
        timerAutoQuiet = src.timerAutoQuiet;
        timerHalfwayBell = src.timerHalfwayBell;
        timerChimeEnabled = src.timerChimeEnabled;
        timerChimeTone = src.timerChimeTone;
        timerChimeVolume = src.timerChimeVolume;
        timerLastMinutes = src.timerLastMinutes;
        timerLastBackdrop = src.timerLastBackdrop;
        timerBreathMode = src.timerBreathMode;
        timerBreathInSec = src.timerBreathInSec;
        timerBreathHold1Sec = src.timerBreathHold1Sec;
        timerBreathOutSec = src.timerBreathOutSec;
        timerBreathHold2Sec = src.timerBreathHold2Sec;
        timerShowMeta = src.timerShowMeta;
        timerTextScale = src.timerTextScale;
        timerGlassDock = src.timerGlassDock;
        timerArcGradient = src.timerArcGradient;
    }

    public FluidConfig copy() {
        return fromJson(toJson());
    }

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("simMode", simMode);
            o.put("bgColor", bgColor);
            o.put("bgColor2", bgColor2);
            o.put("bgGradientEnabled", bgGradientEnabled);
            o.put("fluidColor1", fluidColor1);
            o.put("fluidColor2", fluidColor2);
            o.put("fluidColor3", fluidColor3);
            o.put("fluidColorMode", fluidColorMode);
            o.put("blendMode", blendMode);
            o.put("particleColor", particleColor);
            o.put("particleColorMode", particleColorMode);
            o.put("wallColor", wallColor);
            o.put("fieldColor", fieldColor);

            o.put("brightness", brightness);
            o.put("particleBrightness", particleBrightness);
            o.put("fluidOpacity", fluidOpacity);
            o.put("particleOpacity", particleOpacity);
            o.put("wallOpacity", wallOpacity);
            o.put("fieldOpacity", fieldOpacity);
            o.put("uiOpacity", uiOpacity);

            o.put("velocityDissipation", velocityDissipation);
            o.put("dyeDissipation", dyeDissipation);
            o.put("vorticity", vorticity);
            o.put("pressure", pressure);
            o.put("pressureIterations", pressureIterations);
            o.put("diffusion", diffusion);
            o.put("gravityX", gravityX);
            o.put("gravityY", gravityY);
            o.put("buoyancy", buoyancy);
            o.put("turbulence", turbulence);
            o.put("turbulenceScale", turbulenceScale);
            o.put("timeScale", timeScale);
            o.put("simResolution", simResolution);
            o.put("paused", paused);

            o.put("touchMode", touchMode);
            o.put("placeFieldType", placeFieldType);
            o.put("brushRadius", brushRadius);
            o.put("forceStrength", forceStrength);
            o.put("dyeIntensity", dyeIntensity);
            o.put("tiltEnabled", tiltEnabled);
            o.put("tiltSensitivity", tiltSensitivity);
            o.put("shakeBurstEnabled", shakeBurstEnabled);
            o.put("autoMotion", autoMotion);
            o.put("autoMotionIntensity", autoMotionIntensity);
            o.put("autoMotionSpeed", autoMotionSpeed);

            o.put("wallTool", wallTool);
            o.put("wallStyle", wallStyle);

            o.put("particlesEnabled", particlesEnabled);
            o.put("particleCount", particleCount);
            o.put("particleSize", particleSize);
            o.put("particleShape", particleShape);
            o.put("particleDrag", particleDrag);
            o.put("particleFluidCoupling", particleFluidCoupling);
            o.put("particleGravity", particleGravity);
            o.put("particleGlow", particleGlow);
            o.put("particleTrail", particleTrail);
            o.put("particleBounce", particleBounce);
            o.put("particleTouchForce", particleTouchForce);

            o.put("funRain", funRain);
            o.put("funFireworks", funFireworks);
            o.put("funPulse", funPulse);

            o.put("bloomIntensity", bloomIntensity);
            o.put("shadingEnabled", shadingEnabled);
            o.put("shadingStrength", shadingStrength);
            o.put("edgeContrast", edgeContrast);
            o.put("symmetryMode", symmetryMode);
            o.put("showFieldIcons", showFieldIcons);
            o.put("hapticsEnabled", hapticsEnabled);

            o.put("audioEnabled", audioEnabled);
            o.put("audioSource", audioSource);
            o.put("audioWallpaper", audioWallpaper);
            o.put("audioSensitivity", audioSensitivity);
            o.put("audioWaveMode", audioWaveMode);
            o.put("audioWaveStrength", audioWaveStrength);
            o.put("audioFluidReact", audioFluidReact);
            o.put("audioAffectsDye", audioAffectsDye);
            o.put("audioAffectsForce", audioAffectsForce);
            o.put("audioAffectsParticles", audioAffectsParticles);
            o.put("audioAffectsGlow", audioAffectsGlow);

            o.put("uiThemeStyle", uiThemeStyle);
            o.put("uiAccentColor", uiAccentColor);
            o.put("uiFontStyle", uiFontStyle);
            o.put("uiRadiusScale", uiRadiusScale);
            o.put("panelHeightPct", panelHeightPct);
            o.put("showFps", showFps);
            o.put("showModeStrip", showModeStrip);
            o.put("keepScreenOn", keepScreenOn);

            o.put("homeTitle", homeTitle != null ? homeTitle : "Fluidworks");
            o.put("homeStoneStyle", homeStoneStyle);
            o.put("homeMotionScale", homeMotionScale);
            o.put("homeShowSubtitles", homeShowSubtitles);
            o.put("homeShowHalo", homeShowHalo);
            o.put("homeTiltEnabled", homeTiltEnabled);
            o.put("homeBackdropPreset", homeBackdropPreset != null ? homeBackdropPreset : "Midnight Zen");
            o.put("homeWordmarkScale", homeWordmarkScale);
            o.put("homeRippleScale", homeRippleScale);
            o.put("homePoeticLabels", homePoeticLabels);

            o.put("timerDialStyle", timerDialStyle);
            o.put("timerRingWidth", timerRingWidth);
            o.put("timerRingScale", timerRingScale);
            o.put("timerVignetteAlpha", timerVignetteAlpha);
            o.put("timerShowIntention", timerShowIntention);
            o.put("timerCustomIntention", timerCustomIntention != null ? timerCustomIntention : "");
            o.put("timerShowBead", timerShowBead);
            o.put("timerShowEchoes", timerShowEchoes);
            o.put("timerAutoQuiet", timerAutoQuiet);
            o.put("timerHalfwayBell", timerHalfwayBell);
            o.put("timerChimeEnabled", timerChimeEnabled);
            o.put("timerChimeTone", timerChimeTone);
            o.put("timerChimeVolume", timerChimeVolume);
            o.put("timerLastMinutes", timerLastMinutes);
            o.put("timerLastBackdrop", timerLastBackdrop != null ? timerLastBackdrop : "Midnight Zen");
            o.put("timerBreathMode", timerBreathMode);
            o.put("timerBreathInSec", timerBreathInSec);
            o.put("timerBreathHold1Sec", timerBreathHold1Sec);
            o.put("timerBreathOutSec", timerBreathOutSec);
            o.put("timerBreathHold2Sec", timerBreathHold2Sec);
            o.put("timerShowMeta", timerShowMeta);
            o.put("timerTextScale", timerTextScale);
            o.put("timerGlassDock", timerGlassDock);
            o.put("timerArcGradient", timerArcGradient);
        } catch (JSONException ignored) {}
        return o;
    }

    public static FluidConfig fromJson(JSONObject o) {
        FluidConfig c = new FluidConfig();
        if (o == null) return c;
        c.simMode = o.optInt("simMode", c.simMode);
        c.bgColor = o.optInt("bgColor", c.bgColor);
        c.bgColor2 = o.optInt("bgColor2", c.bgColor2);
        c.bgGradientEnabled = o.optBoolean("bgGradientEnabled", c.bgGradientEnabled);
        c.fluidColor1 = o.optInt("fluidColor1", c.fluidColor1);
        c.fluidColor2 = o.optInt("fluidColor2", c.fluidColor2);
        c.fluidColor3 = o.optInt("fluidColor3", c.fluidColor3);
        c.fluidColorMode = o.optInt("fluidColorMode", c.fluidColorMode);
        c.blendMode = o.optInt("blendMode", c.blendMode);
        c.particleColor = o.optInt("particleColor", c.particleColor);
        c.particleColorMode = o.optInt("particleColorMode", c.particleColorMode);
        c.wallColor = o.optInt("wallColor", c.wallColor);
        c.fieldColor = o.optInt("fieldColor", c.fieldColor);

        c.brightness = (float) o.optDouble("brightness", c.brightness);
        c.particleBrightness = (float) o.optDouble("particleBrightness", c.particleBrightness);
        c.fluidOpacity = (float) o.optDouble("fluidOpacity", c.fluidOpacity);
        c.particleOpacity = (float) o.optDouble("particleOpacity", c.particleOpacity);
        c.wallOpacity = (float) o.optDouble("wallOpacity", c.wallOpacity);
        c.fieldOpacity = (float) o.optDouble("fieldOpacity", c.fieldOpacity);
        c.uiOpacity = (float) o.optDouble("uiOpacity", c.uiOpacity);

        c.velocityDissipation = (float) o.optDouble("velocityDissipation", c.velocityDissipation);
        c.dyeDissipation = (float) o.optDouble("dyeDissipation", c.dyeDissipation);
        c.vorticity = (float) o.optDouble("vorticity", c.vorticity);
        c.pressure = (float) o.optDouble("pressure", c.pressure);
        c.pressureIterations = o.optInt("pressureIterations", c.pressureIterations);
        c.diffusion = (float) o.optDouble("diffusion", c.diffusion);
        c.gravityX = (float) o.optDouble("gravityX", c.gravityX);
        c.gravityY = (float) o.optDouble("gravityY", c.gravityY);
        c.buoyancy = (float) o.optDouble("buoyancy", c.buoyancy);
        c.turbulence = (float) o.optDouble("turbulence", c.turbulence);
        c.turbulenceScale = (float) o.optDouble("turbulenceScale", c.turbulenceScale);
        c.timeScale = (float) o.optDouble("timeScale", c.timeScale);
        c.simResolution = o.optInt("simResolution", c.simResolution);
        c.paused = o.optBoolean("paused", c.paused);

        c.touchMode = o.optInt("touchMode", c.touchMode);
        c.placeFieldType = o.optInt("placeFieldType", c.placeFieldType);
        c.brushRadius = (float) o.optDouble("brushRadius", c.brushRadius);
        c.forceStrength = (float) o.optDouble("forceStrength", c.forceStrength);
        c.dyeIntensity = (float) o.optDouble("dyeIntensity", c.dyeIntensity);
        c.tiltEnabled = o.optBoolean("tiltEnabled", c.tiltEnabled);
        c.tiltSensitivity = (float) o.optDouble("tiltSensitivity", c.tiltSensitivity);
        c.shakeBurstEnabled = o.optBoolean("shakeBurstEnabled", c.shakeBurstEnabled);
        c.autoMotion = o.optBoolean("autoMotion", c.autoMotion);
        c.autoMotionIntensity = (float) o.optDouble("autoMotionIntensity", c.autoMotionIntensity);
        c.autoMotionSpeed = (float) o.optDouble("autoMotionSpeed", c.autoMotionSpeed);

        c.wallTool = o.optInt("wallTool", c.wallTool);
        c.wallStyle = o.optInt("wallStyle", c.wallStyle);

        c.particlesEnabled = o.optBoolean("particlesEnabled", c.particlesEnabled);
        c.particleCount = o.optInt("particleCount", c.particleCount);
        c.particleSize = (float) o.optDouble("particleSize", c.particleSize);
        c.particleShape = o.optInt("particleShape", c.particleShape);
        c.particleDrag = (float) o.optDouble("particleDrag", c.particleDrag);
        c.particleFluidCoupling = (float) o.optDouble("particleFluidCoupling", c.particleFluidCoupling);
        c.particleGravity = (float) o.optDouble("particleGravity", c.particleGravity);
        c.particleGlow = (float) o.optDouble("particleGlow", c.particleGlow);
        c.particleTrail = (float) o.optDouble("particleTrail", c.particleTrail);
        c.particleBounce = (float) o.optDouble("particleBounce", c.particleBounce);
        c.particleTouchForce = (float) o.optDouble("particleTouchForce", c.particleTouchForce);

        c.funRain = o.optBoolean("funRain", c.funRain);
        c.funFireworks = o.optBoolean("funFireworks", c.funFireworks);
        c.funPulse = o.optBoolean("funPulse", c.funPulse);

        c.bloomIntensity = (float) o.optDouble("bloomIntensity", c.bloomIntensity);
        c.shadingEnabled = o.optBoolean("shadingEnabled", c.shadingEnabled);
        c.shadingStrength = (float) o.optDouble("shadingStrength", c.shadingStrength);
        c.edgeContrast = (float) o.optDouble("edgeContrast", c.edgeContrast);
        c.symmetryMode = o.optInt("symmetryMode", c.symmetryMode);
        c.showFieldIcons = o.optBoolean("showFieldIcons", c.showFieldIcons);
        c.hapticsEnabled = o.optBoolean("hapticsEnabled", c.hapticsEnabled);

        c.audioEnabled = o.optBoolean("audioEnabled", c.audioEnabled);
        c.audioSource = Math.max(0, Math.min(2, o.optInt("audioSource", c.audioSource)));
        c.audioWallpaper = o.optBoolean("audioWallpaper", c.audioWallpaper);
        c.audioSensitivity = (float) o.optDouble("audioSensitivity", c.audioSensitivity);
        c.audioWaveMode = Math.max(0, Math.min(4, o.optInt("audioWaveMode", c.audioWaveMode)));
        c.audioWaveStrength = Math.max(0.2f, Math.min(2.0f, (float) o.optDouble("audioWaveStrength", c.audioWaveStrength)));
        c.audioFluidReact = Math.max(0.2f, Math.min(2.5f, (float) o.optDouble("audioFluidReact", c.audioFluidReact)));
        c.audioAffectsDye = o.optBoolean("audioAffectsDye", c.audioAffectsDye);
        c.audioAffectsForce = o.optBoolean("audioAffectsForce", c.audioAffectsForce);
        c.audioAffectsParticles = o.optBoolean("audioAffectsParticles", c.audioAffectsParticles);
        c.audioAffectsGlow = o.optBoolean("audioAffectsGlow", c.audioAffectsGlow);

        c.uiThemeStyle = o.optInt("uiThemeStyle", c.uiThemeStyle);
        c.uiAccentColor = o.optInt("uiAccentColor", c.uiAccentColor);
        c.uiFontStyle = o.optInt("uiFontStyle", c.uiFontStyle);
        c.uiRadiusScale = o.optInt("uiRadiusScale", c.uiRadiusScale);
        c.panelHeightPct = Math.max(42, Math.min(78, o.optInt("panelHeightPct", c.panelHeightPct)));
        c.showFps = o.optBoolean("showFps", c.showFps);
        c.showModeStrip = o.optBoolean("showModeStrip", c.showModeStrip);
        c.keepScreenOn = o.optBoolean("keepScreenOn", c.keepScreenOn);

        c.homeTitle = o.optString("homeTitle", c.homeTitle);
        if ("Fluidia".equals(c.homeTitle)) c.homeTitle = "Fluidworks";
        c.homeStoneStyle = o.optInt("homeStoneStyle", c.homeStoneStyle);
        c.homeMotionScale = Math.max(0f, Math.min(1.8f, (float) o.optDouble("homeMotionScale", c.homeMotionScale)));
        c.homeShowSubtitles = o.optBoolean("homeShowSubtitles", c.homeShowSubtitles);
        c.homeShowHalo = o.optBoolean("homeShowHalo", c.homeShowHalo);
        c.homeTiltEnabled = o.optBoolean("homeTiltEnabled", c.homeTiltEnabled);
        c.homeBackdropPreset = o.optString("homeBackdropPreset", c.homeBackdropPreset);
        c.homeWordmarkScale = Math.max(0.75f, Math.min(1.35f, (float) o.optDouble("homeWordmarkScale", c.homeWordmarkScale)));
        c.homeRippleScale = Math.max(0f, Math.min(1.8f, (float) o.optDouble("homeRippleScale", c.homeRippleScale)));
        c.homePoeticLabels = o.optBoolean("homePoeticLabels", c.homePoeticLabels);

        c.timerDialStyle = Math.max(0, Math.min(5, o.optInt("timerDialStyle", c.timerDialStyle)));
        c.timerRingWidth = Math.max(0.5f, Math.min(2.0f, (float) o.optDouble("timerRingWidth", c.timerRingWidth)));
        c.timerRingScale = Math.max(0.78f, Math.min(1.08f, (float) o.optDouble("timerRingScale", c.timerRingScale)));
        c.timerVignetteAlpha = Math.max(0f, Math.min(1f, (float) o.optDouble("timerVignetteAlpha", c.timerVignetteAlpha)));
        c.timerShowIntention = o.optBoolean("timerShowIntention", c.timerShowIntention);
        c.timerCustomIntention = o.optString("timerCustomIntention", c.timerCustomIntention);
        c.timerShowBead = o.optBoolean("timerShowBead", c.timerShowBead);
        c.timerShowEchoes = o.optBoolean("timerShowEchoes", c.timerShowEchoes);
        c.timerAutoQuiet = o.optBoolean("timerAutoQuiet", c.timerAutoQuiet);
        c.timerHalfwayBell = o.optBoolean("timerHalfwayBell", c.timerHalfwayBell);
        c.timerChimeEnabled = o.optBoolean("timerChimeEnabled", c.timerChimeEnabled);
        c.timerChimeTone = o.optInt("timerChimeTone", c.timerChimeTone);
        c.timerChimeVolume = Math.max(0.1f, Math.min(1f, (float) o.optDouble("timerChimeVolume", c.timerChimeVolume)));
        c.timerLastMinutes = Math.max(1, Math.min(240, o.optInt("timerLastMinutes", c.timerLastMinutes)));
        c.timerLastBackdrop = o.optString("timerLastBackdrop", c.timerLastBackdrop);
        c.timerBreathMode = Math.max(0, Math.min(4, o.optInt("timerBreathMode", c.timerBreathMode)));
        c.timerBreathInSec = Math.max(2, Math.min(12, o.optInt("timerBreathInSec", c.timerBreathInSec)));
        c.timerBreathHold1Sec = Math.max(0, Math.min(12, o.optInt("timerBreathHold1Sec", c.timerBreathHold1Sec)));
        c.timerBreathOutSec = Math.max(2, Math.min(16, o.optInt("timerBreathOutSec", c.timerBreathOutSec)));
        c.timerBreathHold2Sec = Math.max(0, Math.min(12, o.optInt("timerBreathHold2Sec", c.timerBreathHold2Sec)));
        c.timerShowMeta = Math.max(0, Math.min(3, o.optInt("timerShowMeta", c.timerShowMeta)));
        c.timerTextScale = Math.max(0.80f, Math.min(1.25f, (float) o.optDouble("timerTextScale", c.timerTextScale)));
        c.timerGlassDock = o.optBoolean("timerGlassDock", c.timerGlassDock);
        c.timerArcGradient = o.optBoolean("timerArcGradient", c.timerArcGradient);
        return c;
    }
}
