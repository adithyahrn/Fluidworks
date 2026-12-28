package com.fluidmotion.app;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

public class ControlPanelView extends LinearLayout {
    public interface Callbacks {
        void onConfigChanged();
        void onApplyPreset(PresetStore.Preset preset);
        void onSaveCustomPreset(String name);
        void onDeleteCustomPreset(String name);
        void onStampTextRequested();
        void onUndoWall();
        void onStampDemoArena();
        void onTriggerFirework();
        void onClearWalls();
        void onClearFluid();
        void onClearFields();
        void onResetParticles();
        void onAddDemoObjects();
        void onApplyObjectFormation(int kind);
        void onAudioToggleRequested(boolean enable);
        void onLaunchLiveWallpaper();
        void onResetDefaults();
        void onClosePanel();
        void onRandomizePalette();
        void onExportPreset();
        void onImportPreset();
        void onAppearanceChanged();
    }

    public static final int TAB_PRESETS = 0;
    public static final int TAB_COLORS = 1;
    public static final int TAB_OPACITY = 2;
    public static final int TAB_FLUID = 3;
    public static final int TAB_PARTICLES = 4;
    public static final int TAB_TOUCH_OBJ = 5;
    public static final int TAB_STYLE = 6;
    public static final int TAB_FUN_FX = 7;

    private static final String[] TABS = {
            "Looks", "Color", "Depth", "Fluid", "Particles", "Objects", "Style", "More"
    };

    private static final String[] PRESET_CATEGORIES = {
            "All", "Calm", "Warm", "Oceanic", "Cosmic", "Paper", "Particles", "Custom"
    };

    private static final int[] ACCENT_SWATCHES = {
            0xFFE8E4DA, 0xFF9EB5A3, 0xFF8BA7B5, 0xFF9BA3C2,
            0xFFC9B6A2, 0xFFD8A29A, 0xFFB5A4C7, 0xFFCDB47B,
            0xFF7FA99B, 0xFFBC7B63, 0xFF96A0AB, 0xFF2B2E36
    };

    private static final String[] HOME_BACKDROPS = {
            "Midnight Zen", "Matcha Mist", "Kyoto Rain", "Moonlit Pond",
            "Terracotta Dusk", "Ocean", "Aurora Silk", "Bioluminescent",
            "Obsidian Gold", "Emerald Canopy", "Arctic Drift", "Nebula Veil",
            "Stardust", "Firefly Meadow", "Washi Ink", "Neon Smoke"
    };

    private final Context ctx;
    private final FluidConfig config;
    private final Callbacks cb;
    private final List<FieldObject> fields;
    private int activeTab = 0;
    private int presetCategory = 0;

    private final LinearLayout tabBar;
    private final LinearLayout contentContainer;
    private final ScrollView contentScroll;
    private final GradientDrawable panelBg;
    private final GradientDrawable handlePillBg;
    private final TextView doneBtn;
    private final View tabDivider;
    private View scrimView;
    private int bottomInsetPx = 0;
    private String audioStatusLabel = "Off";

    public void setAudioStatus(String status) {
        this.audioStatusLabel = (status == null || status.isEmpty()) ? "Off" : status;
        if (activeTab == TAB_FUN_FX) {
            rebuildContent();
        }
    }

    private float dragStartY = 0f;
    private float dragLastY = 0f;
    private long dragLastMs = 0L;
    private float dragVelY = 0f;
    private boolean draggingHandle = false;

    public ControlPanelView(Context ctx, FluidConfig config, List<FieldObject> fields, Callbacks cb) {
        super(ctx);
        this.ctx = ctx;
        this.config = config;
        this.fields = fields;
        this.cb = cb;

        setOrientation(VERTICAL);
        setClickable(true); // Never leak taps through the sheet onto the canvas behind it
        panelBg = new GradientDrawable();
        handlePillBg = new GradientDrawable();
        doneBtn = new TextView(ctx);
        tabDivider = new View(ctx);
        setBackground(panelBg);
        bottomInsetPx = dp(14);
        setPadding(dp(12), dp(2), dp(12), bottomInsetPx);

        // Generous 44dp Handle / drag bar (tap OR swipe down to close!) + Done button
        FrameLayout topHandle = new FrameLayout(ctx);
        topHandle.setMinimumHeight(dp(44));
        topHandle.setPadding(dp(4), 0, dp(4), 0);

        View pill = new View(ctx);
        handlePillBg.setCornerRadius(dp(3));
        pill.setBackground(handlePillBg);
        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(dp(46), dp(4));
        pillLp.gravity = Gravity.CENTER;
        topHandle.addView(pill, pillLp);

        doneBtn.setText("Done");
        doneBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        doneBtn.setPadding(dp(12), dp(8), dp(6), dp(8));
        doneBtn.setOnClickListener(v -> { Haptics.soft(v); cb.onClosePanel(); });
        FrameLayout.LayoutParams cr = new FrameLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        cr.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        topHandle.addView(doneBtn, cr);

        // Drag-down or tap anywhere on the handle bar to close the Tune sheet
        topHandle.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    animate().cancel();
                    dragStartY = ev.getRawY();
                    dragLastY = dragStartY;
                    dragLastMs = System.currentTimeMillis();
                    dragVelY = 0f;
                    draggingHandle = false;
                    return true;
                case android.view.MotionEvent.ACTION_MOVE: {
                    float rawY = ev.getRawY();
                    float dy = rawY - dragStartY;
                    long now = System.currentTimeMillis();
                    long dtMs = Math.max(1L, now - dragLastMs);
                    dragVelY = (rawY - dragLastY) / dtMs; // px/ms
                    dragLastY = rawY;
                    dragLastMs = now;
                    if (Math.abs(dy) > dp(6)) draggingHandle = true;
                    float ty = Math.max(0f, dy);
                    setTranslationY(ty);
                    if (scrimView != null) {
                        float h = Math.max(1f, getHeight());
                        scrimView.setAlpha(Math.max(0f, 1f - ty / h));
                    }
                    return true;
                }
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL: {
                    float dy = ev.getRawY() - dragStartY;
                    if (!draggingHandle || dy > dp(68) || dragVelY > 0.65f) {
                        Haptics.soft(v);
                        cb.onClosePanel();
                    } else {
                        animate().translationY(0f).setDuration(180).start();
                        if (scrimView != null) scrimView.animate().alpha(1f).setDuration(180).start();
                    }
                    draggingHandle = false;
                    return true;
                }
            }
            return false;
        });

        addView(topHandle, new LayoutParams(LayoutParams.MATCH_PARENT, dp(44)));

        // Tab Bar
        HorizontalScrollView tabScroll = new HorizontalScrollView(ctx);
        tabScroll.setHorizontalScrollBarEnabled(false);
        tabBar = new LinearLayout(ctx);
        tabBar.setOrientation(HORIZONTAL);
        tabBar.setPadding(0, dp(2), 0, dp(8));
        tabScroll.addView(tabBar);
        addView(tabScroll, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        LayoutParams divLp = new LayoutParams(LayoutParams.MATCH_PARENT, 1);
        divLp.bottomMargin = dp(4);
        addView(tabDivider, divLp);

        // Scrollable Tab Content
        contentScroll = new ScrollView(ctx);
        contentScroll.setVerticalScrollBarEnabled(false);
        contentContainer = new LinearLayout(ctx);
        contentContainer.setOrientation(VERTICAL);
        contentContainer.setPadding(dp(2), dp(4), dp(2), dp(14));
        contentScroll.addView(contentContainer);
        addView(contentScroll, new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));

        applyUiOpacity();
        rebuildTabs();
        rebuildContent();
    }

    public void setScrimView(View scrim) {
        this.scrimView = scrim;
    }

    public void setBottomInset(int insetPx) {
        this.bottomInsetPx = Math.max(dp(12), insetPx);
        setPadding(dp(12), dp(2), dp(12), bottomInsetPx);
    }

    public void applyUiOpacity() {
        int base = config.getUiSurfaceRgb();
        int r = (base >> 16) & 0xFF;
        int g = (base >> 8) & 0xFF;
        int b = base & 0xFF;
        int a = Math.round(Math.max(0.35f, Math.min(1f, config.uiOpacity)) * 238f);
        float rad = dp(22) * config.getCornerScale();
        panelBg.setCornerRadii(new float[]{rad, rad, rad, rad, 0, 0, 0, 0});
        panelBg.setColor(Color.argb(a, r, g, b));
        panelBg.setStroke(dp(1), config.getUiStrokeColor());
        boolean light = config.isLightUiTheme();
        handlePillBg.setColor(light ? 0x481A1B1E : 0x5CEFECE4);
        doneBtn.setTextColor(config.getUiInkColor());
        tabDivider.setBackgroundColor(light ? 0x181A1B1E : 0x16EFECE4);
    }

    public void setActiveTab(int tab) {
        activeTab = Math.max(0, Math.min(TABS.length - 1, tab));
        rebuildTabs();
        rebuildContent();
        if (contentScroll != null) contentScroll.scrollTo(0, 0);
    }

    public void refresh() {
        applyUiOpacity();
        rebuildTabs();
        rebuildContent();
    }

    private void rebuildTabs() {
        tabBar.removeAllViews();
        float cr = dp(18) * config.getCornerScale();
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            TextView tv = new TextView(ctx);
            tv.setText(TABS[i]);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
            boolean sel = (i == activeTab);
            tv.setTextColor(sel ? config.getAccentFgColor() : config.getUiMutedColor());
            tv.getPaint().setFakeBoldText(sel);
            tv.setPadding(dp(13), dp(7), dp(13), dp(7));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(sel ? config.uiAccentColor : config.getUiChipIdleBg());
            bg.setCornerRadius(cr);
            tv.setBackground(bg);
            LayoutParams lp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.leftMargin = dp(6);
            tv.setOnClickListener(v -> {
                Haptics.tick(v);
                activeTab = idx;
                rebuildTabs();
                rebuildContent();
                if (contentScroll != null) contentScroll.scrollTo(0, 0);
            });
            tabBar.addView(tv, lp);
        }
    }

    private void rebuildContent() {
        contentContainer.removeAllViews();
        switch (activeTab) {
            case 0: buildPresetsTab(); break;
            case 1: buildColorsTab(); break;
            case 2: buildOpacityTab(); break;
            case 3: buildFluidTab(); break;
            case 4: buildParticlesTab(); break;
            case 5: buildTouchAndObjectsTab(); break;
            case 6: buildStyleTab(); break;
            case 7: buildFxAndAudioTab(); break;
        }
    }

    // ---- TAB 0: PRESETS ----
    private void buildPresetsTab() {
        addSectionTitle("Simulation Mode");
        addChipRow("Choose Engine",
                new String[]{"Fluid Only", "Particles Only", "Fluid + Particles"},
                config.simMode,
                idx -> { config.simMode = idx; cb.onConfigChanged(); rebuildContent(); });

        addActionButton("Save Preset", config.uiAccentColor, config.getAccentFgColor(), v -> {
            EditText input = new EditText(ctx);
            input.setHint("Preset name (e.g. Mystic Swirl)");
            input.setTextColor(0xFFEFECE4);
            input.setHintTextColor(0xFF8E8C85);
            input.setSingleLine(true);
            int p = dp(16);
            LinearLayout wrap = new LinearLayout(ctx);
            wrap.setPadding(p, dp(8), p, dp(4));
            wrap.addView(input, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            new AlertDialog.Builder(ctx, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle("Save Custom Preset")
                    .setView(wrap)
                    .setPositiveButton("Save", (d, w) -> {
                        String name = input.getText().toString().trim();
                        if (!name.isEmpty()) {
                            cb.onSaveCustomPreset(name);
                            rebuildContent();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        LinearLayout toolRow = new LinearLayout(ctx);
        toolRow.setOrientation(HORIZONTAL);
        LayoutParams tlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        tlp.bottomMargin = dp(8);
        toolRow.addView(makeSmallBtn("Surprise Me!", config.getUiChipIdleBg(), config.getUiInkColor(), v -> {
            List<PresetStore.Preset> all = PresetStore.getBuiltInPresets();
            if (!all.isEmpty()) {
                int idx = (int) (Math.random() * all.size());
                cb.onApplyPreset(all.get(idx));
                refresh();
            }
        }), new LayoutParams(0, dp(36), 1.15f));
        toolRow.addView(new View(ctx), new LayoutParams(dp(5), 1));
        toolRow.addView(makeSmallBtn("Randomize", config.getUiChipIdleBg(), config.getUiInkColor(), v -> {
            cb.onRandomizePalette();
            refresh();
        }), new LayoutParams(0, dp(36), 1.0f));
        toolRow.addView(new View(ctx), new LayoutParams(dp(5), 1));
        toolRow.addView(makeSmallBtn("Export", config.getUiChipIdleBg(), config.getUiInkColor(), v -> cb.onExportPreset()),
                new LayoutParams(0, dp(36), 0.85f));
        toolRow.addView(new View(ctx), new LayoutParams(dp(5), 1));
        toolRow.addView(makeSmallBtn("Import", config.getUiChipIdleBg(), config.getUiInkColor(), v -> cb.onImportPreset()),
                new LayoutParams(0, dp(36), 0.85f));
        contentContainer.addView(toolRow, tlp);

        List<PresetStore.Preset> custom = PresetStore.loadCustomPresets(ctx);
        List<PresetStore.Preset> builtIn = PresetStore.getBuiltInPresets();

        addChipRow("Browse Mood (" + (builtIn.size() + custom.size()) + " total)",
                PRESET_CATEGORIES, presetCategory,
                idx -> { presetCategory = idx; rebuildContent(); });

        if ((presetCategory == 0 || presetCategory == 7) && !custom.isEmpty()) {
            addSectionTitle("Your Custom Presets");
            for (PresetStore.Preset p : custom) {
                addPresetRow(p);
            }
        }

        if (presetCategory == 7) {
            if (custom.isEmpty()) {
                TextView empty = new TextView(ctx);
                empty.setText("No custom presets yet. Tap Save Preset above to keep your look.");
                empty.setTextColor(config.getUiMutedColor());
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                empty.setPadding(dp(4), dp(8), dp(4), dp(8));
                contentContainer.addView(empty);
            }
            return;
        }

        java.util.ArrayList<PresetStore.Preset> filtered = new java.util.ArrayList<>();
        for (PresetStore.Preset p : builtIn) {
            if (matchesCategory(p, presetCategory)) filtered.add(p);
        }

        addSectionTitle(PRESET_CATEGORIES[presetCategory] + " Presets (" + filtered.size() + ")");
        for (int i = 0; i < filtered.size(); i += 2) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(HORIZONTAL);
            LayoutParams rlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(8);
            row.addView(makePresetCard(filtered.get(i)), new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            View gap = new View(ctx);
            row.addView(gap, new LayoutParams(dp(8), 1));
            if (i + 1 < filtered.size()) {
                row.addView(makePresetCard(filtered.get(i + 1)), new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            } else {
                row.addView(new View(ctx), new LayoutParams(0, 1, 1f));
            }
            contentContainer.addView(row, rlp);
        }
    }

    private boolean matchesCategory(PresetStore.Preset p, int cat) {
        if (cat == 0) return true;
        String n = p.name.toLowerCase(Locale.US);
        switch (cat) {
            case 1: // Calm
                return n.contains("zen") || n.contains("matcha") || n.contains("kyoto")
                        || n.contains("moonlit") || n.contains("emerald") || n.contains("aurora")
                        || n.contains("washi") || n.contains("snow");
            case 2: // Warm
                return n.contains("lava") || n.contains("gold") || n.contains("terracotta")
                        || n.contains("amber") || n.contains("saffron") || n.contains("ember")
                        || n.contains("cotton");
            case 3: // Oceanic
                return n.contains("ocean") || n.contains("bio") || n.contains("arctic")
                        || n.contains("moonlit") || n.contains("kyoto");
            case 4: // Cosmic
                return n.contains("neon") || n.contains("plasma") || n.contains("nebula")
                        || n.contains("stardust") || n.contains("oil") || n.contains("aurora");
            case 5: // Paper
                return n.contains("ink") || n.contains("washi") || n.contains("origami");
            case 6: // Particles
                return p.config.simMode == FluidConfig.SIM_PARTICLES_ONLY;
            default:
                return true;
        }
    }

    private View makePresetCard(PresetStore.Preset p) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(10), dp(10), dp(10), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(config.getUiChipIdleBg());
        bg.setCornerRadius(dp(14) * config.getCornerScale());
        bg.setStroke(dp(1), config.getUiStrokeColor());
        card.setBackground(bg);

        View swatch = new View(ctx);
        GradientDrawable sd = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{p.config.bgColor, p.config.fluidColor1, p.config.fluidColor2, p.config.fluidColor3});
        sd.setCornerRadius(dp(10) * config.getCornerScale());
        swatch.setBackground(sd);
        card.addView(swatch, new LayoutParams(dp(36), dp(36)));

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(VERTICAL);
        texts.setPadding(dp(10), 0, 0, 0);
        TextView n = new TextView(ctx);
        n.setText(p.name);
        n.setTextColor(config.getUiInkColor());
        n.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.6f);
        n.getPaint().setFakeBoldText(true);
        n.setSingleLine(true);
        TextView s = new TextView(ctx);
        s.setText(p.subtitle);
        s.setTextColor(config.getUiMutedColor());
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.6f);
        s.setSingleLine(true);
        texts.addView(n);
        texts.addView(s);
        card.addView(texts, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        card.setOnClickListener(v -> {
            cb.onApplyPreset(p);
            refresh();
        });
        return card;
    }

    private void addPresetRow(PresetStore.Preset p) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(8), dp(8), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(config.getUiChipIdleBg());
        bg.setCornerRadius(dp(12) * config.getCornerScale());
        row.setBackground(bg);
        LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);

        View sw = new View(ctx);
        GradientDrawable sd = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{p.config.fluidColor1, p.config.fluidColor2, p.config.fluidColor3});
        sd.setCornerRadius(dp(6) * config.getCornerScale());
        sw.setBackground(sd);
        row.addView(sw, new LayoutParams(dp(26), dp(26)));

        TextView tv = new TextView(ctx);
        tv.setText(p.name);
        tv.setTextColor(config.getUiInkColor());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setPadding(dp(10), 0, 0, 0);
        row.addView(tv, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        TextView del = new TextView(ctx);
        del.setText("Delete");
        del.setTextColor(config.isLightUiTheme() ? 0xFFA24D43 : 0xFFD8A29A);
        del.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        del.setPadding(dp(10), dp(6), dp(10), dp(6));
        del.setOnClickListener(v -> {
            cb.onDeleteCustomPreset(p.name);
            rebuildContent();
        });
        row.addView(del);
        row.setOnClickListener(v -> {
            cb.onApplyPreset(p);
            refresh();
        });
        contentContainer.addView(row, lp);
    }

    // ---- TAB 1: COLORS ----
    private void buildColorsTab() {
        addSectionTitle("Quick Palette Harmonies");
        addActionChipRow("Generate from current or mood",
                new String[]{"Analogous", "Complement", "Warm Earth", "Cool Mist", "Mono"},
                this::applyHarmony);

        addSectionTitle("Background");
        addColorRow("Background Color", config.bgColor, c -> { config.bgColor = c; cb.onConfigChanged(); rebuildContent(); });
        addSwitchRow("Background Gradient Glow", config.bgGradientEnabled, v -> { config.bgGradientEnabled = v; cb.onConfigChanged(); });
        if (config.bgGradientEnabled) {
            addColorRow("Center Gradient Color", config.bgColor2, c -> { config.bgColor2 = c; cb.onConfigChanged(); rebuildContent(); });
        }

        addSectionTitle("Fluid Color");
        addChipRow("Color Mode",
                new String[]{"Single", "Dual", "Tri", "Rainbow", "Speed"},
                config.fluidColorMode,
                idx -> { config.fluidColorMode = idx; cb.onConfigChanged(); rebuildContent(); });
        addColorRow("Fluid Primary Color", config.fluidColor1, c -> { config.fluidColor1 = c; cb.onConfigChanged(); rebuildContent(); });
        if (config.fluidColorMode == FluidConfig.COLOR_DUAL || config.fluidColorMode == FluidConfig.COLOR_TRI || config.fluidColorMode == FluidConfig.COLOR_SPEED) {
            addColorRow("Fluid Secondary Color", config.fluidColor2, c -> { config.fluidColor2 = c; cb.onConfigChanged(); rebuildContent(); });
        }
        if (config.fluidColorMode == FluidConfig.COLOR_TRI || config.fluidColorMode == FluidConfig.COLOR_SPEED) {
            addColorRow("Fluid Accent Color", config.fluidColor3, c -> { config.fluidColor3 = c; cb.onConfigChanged(); rebuildContent(); });
        }
        addChipRow("Blend Mode",
                new String[]{"Additive", "Normal", "Screen"},
                config.blendMode,
                idx -> { config.blendMode = idx; cb.onConfigChanged(); rebuildContent(); });

        addSectionTitle("Object & Particle Colors");
        addChipRow("Particle Color Mode",
                new String[]{"Object", "Fluid", "Speed", "Rainbow"},
                config.particleColorMode,
                idx -> { config.particleColorMode = idx; cb.onConfigChanged(); rebuildContent(); });
        addColorRow("Particle / Object Color", config.particleColor, c -> { config.particleColor = c; cb.onConfigChanged(); rebuildContent(); });
        addColorRow("Wall & Text Color", config.wallColor, c -> { config.wallColor = c; cb.onConfigChanged(); rebuildContent(); });
        addColorRow("Field Object Icon Tint", config.fieldColor, c -> { config.fieldColor = c; cb.onConfigChanged(); rebuildContent(); });
    }

    private void applyHarmony(int kind) {
        float[] hsv = new float[3];
        Color.colorToHSV(config.fluidColor1, hsv);
        float h = hsv[0];
        switch (kind) {
            case 0: // Analogous
                config.fluidColor1 = Color.HSVToColor(new float[]{h, 0.58f, 0.88f});
                config.fluidColor2 = Color.HSVToColor(new float[]{(h + 32f) % 360f, 0.55f, 0.86f});
                config.fluidColor3 = Color.HSVToColor(new float[]{(h + 328f) % 360f, 0.50f, 0.84f});
                config.particleColor = Color.HSVToColor(new float[]{(h + 18f) % 360f, 0.25f, 0.96f});
                break;
            case 1: // Complementary
                config.fluidColor1 = Color.HSVToColor(new float[]{h, 0.62f, 0.88f});
                config.fluidColor2 = Color.HSVToColor(new float[]{(h + 180f) % 360f, 0.58f, 0.85f});
                config.fluidColor3 = Color.HSVToColor(new float[]{(h + 150f) % 360f, 0.44f, 0.92f});
                config.particleColor = Color.HSVToColor(new float[]{(h + 180f) % 360f, 0.26f, 0.95f});
                break;
            case 2: // Warm Earth
                config.bgColor = 0xFF140D0B; config.bgColor2 = 0xFF281913;
                config.fluidColor1 = 0xFFC26A54; config.fluidColor2 = 0xFFD99B66; config.fluidColor3 = 0xFF8C6D5A;
                config.particleColor = 0xFFF2DFC4; config.wallColor = 0xFFC79B7E;
                config.blendMode = FluidConfig.BLEND_SCREEN;
                break;
            case 3: // Cool Mist
                config.bgColor = 0xFF060C12; config.bgColor2 = 0xFF10202C;
                config.fluidColor1 = 0xFF5D8EA6; config.fluidColor2 = 0xFF7FA99B; config.fluidColor3 = 0xFFD6E2E8;
                config.particleColor = 0xFFE8F1F5; config.wallColor = 0xFF96B0BC;
                config.blendMode = FluidConfig.BLEND_SCREEN;
                break;
            case 4: // Mono
                config.fluidColor1 = 0xFFE8E4DA; config.fluidColor2 = 0xFF9CA3AF; config.fluidColor3 = 0xFF52565E;
                config.particleColor = 0xFFF5F3EE; config.wallColor = 0xFFC7C4BC;
                config.blendMode = FluidConfig.BLEND_SCREEN;
                break;
        }
        config.fluidColorMode = FluidConfig.COLOR_TRI;
        cb.onConfigChanged();
        rebuildContent();
    }

    // ---- TAB 2: OPACITY ----
    private void buildOpacityTab() {
        addSectionTitle("Brightness Moods");
        addActionChipRow("One-tap lighting balance",
                new String[]{"Ultra Dim", "Evening", "Balanced", "Luminous"},
                idx -> {
                    switch (idx) {
                        case 0: // Ultra Dim
                            config.brightness = 0.24f; config.particleBrightness = 0.34f;
                            config.fluidOpacity = 0.56f; config.particleOpacity = 0.34f;
                            config.bloomIntensity = 0.08f; break;
                        case 1: // Evening
                            config.brightness = 0.42f; config.particleBrightness = 0.54f;
                            config.fluidOpacity = 0.76f; config.particleOpacity = 0.48f;
                            config.bloomIntensity = 0.16f; break;
                        case 2: // Balanced
                            config.brightness = 0.62f; config.particleBrightness = 0.72f;
                            config.fluidOpacity = 0.88f; config.particleOpacity = 0.62f;
                            config.bloomIntensity = 0.24f; break;
                        case 3: // Luminous
                            config.brightness = 0.96f; config.particleBrightness = 1.05f;
                            config.fluidOpacity = 0.96f; config.particleOpacity = 0.82f;
                            config.bloomIntensity = 0.45f; break;
                    }
                    cb.onConfigChanged();
                    rebuildContent();
                });

        addSectionTitle("Brightness & Opacity");
        addSlider("Fluid Brightness", config.brightness, 0.10f, 1.50f, "%.0f%%", 100f, v -> { config.brightness = v; cb.onConfigChanged(); });
        addSlider("Particle Brightness", config.particleBrightness, 0.10f, 1.50f, "%.0f%%", 100f, v -> { config.particleBrightness = v; cb.onConfigChanged(); });
        addSlider("Fluid Opacity", config.fluidOpacity, 0.05f, 1.0f, "%.0f%%", 100f, v -> { config.fluidOpacity = v; cb.onConfigChanged(); });
        addSlider("Particle Opacity", config.particleOpacity, 0.0f, 1.0f, "%.0f%%", 100f, v -> { config.particleOpacity = v; cb.onConfigChanged(); });
        addSlider("Wall & Text Opacity", config.wallOpacity, 0.0f, 1.0f, "%.0f%%", 100f, v -> { config.wallOpacity = v; cb.onConfigChanged(); });
        addSlider("Field Object Icons Opacity", config.fieldOpacity, 0.0f, 1.0f, "%.0f%%", 100f, v -> { config.fieldOpacity = v; cb.onConfigChanged(); });
        addSectionTitle("Interface");
        addSlider("Control Panel Opacity", config.uiOpacity, 0.35f, 1.0f, "%.0f%%", 100f, v -> {
            config.uiOpacity = v;
            applyUiOpacity();
            cb.onConfigChanged();
        });
    }

    // ---- TAB 3: FLUID PHYSICS ----
    private void buildFluidTab() {
        addSectionTitle("Quick Feel Presets");
        addActionChipRow("Instant fluid personality",
                new String[]{"Honey", "Water", "Silk", "Ink", "Plasma", "Zero-G"},
                idx -> {
                    switch (idx) {
                        case 0: // Honey
                            config.velocityDissipation = 0.938f; config.dyeDissipation = 0.988f;
                            config.vorticity = 10f; config.diffusion = 0.16f;
                            config.buoyancy = -0.10f; config.gravityY = -0.14f;
                            config.turbulence = 0.10f; config.timeScale = 0.72f; break;
                        case 1: // Water
                            config.velocityDissipation = 0.988f; config.dyeDissipation = 0.972f;
                            config.vorticity = 24f; config.diffusion = 0.12f;
                            config.buoyancy = 0.08f; config.gravityY = 0.0f;
                            config.turbulence = 0.34f; config.timeScale = 1.0f; break;
                        case 2: // Silk
                            config.velocityDissipation = 0.990f; config.dyeDissipation = 0.982f;
                            config.vorticity = 18f; config.diffusion = 0.08f;
                            config.buoyancy = 0.14f; config.gravityY = 0.0f;
                            config.turbulence = 0.22f; config.timeScale = 0.86f; break;
                        case 3: // Ink
                            config.velocityDissipation = 0.974f; config.dyeDissipation = 0.986f;
                            config.vorticity = 14f; config.diffusion = 0.34f;
                            config.buoyancy = -0.12f; config.gravityY = 0.0f;
                            config.turbulence = 0.14f; config.timeScale = 0.88f; break;
                        case 4: // Plasma
                            config.velocityDissipation = 0.986f; config.dyeDissipation = 0.964f;
                            config.vorticity = 44f; config.diffusion = 0.04f;
                            config.buoyancy = 0.28f; config.gravityY = 0.0f;
                            config.turbulence = 0.62f; config.timeScale = 1.24f; break;
                        case 5: // Zero-G
                            config.velocityDissipation = 0.995f; config.dyeDissipation = 0.988f;
                            config.vorticity = 16f; config.diffusion = 0.06f;
                            config.buoyancy = 0.0f; config.gravityX = 0.0f; config.gravityY = 0.0f;
                            config.turbulence = 0.16f; config.timeScale = 0.68f; break;
                    }
                    cb.onConfigChanged();
                    rebuildContent();
                });

        addSectionTitle("Core Fluid Properties");
        addSlider("Viscosity (Momentum)", config.velocityDissipation, 0.90f, 0.999f, "%.3f", 1f, v -> { config.velocityDissipation = v; cb.onConfigChanged(); });
        addSlider("Dye Persistence (Fade)", config.dyeDissipation, 0.90f, 0.9995f, "%.3f", 1f, v -> { config.dyeDissipation = v; cb.onConfigChanged(); });
        addSlider("Vorticity (Swirl)", config.vorticity, 0f, 65f, "%.0f", 1f, v -> { config.vorticity = v; cb.onConfigChanged(); });
        addSlider("Diffusion (Spread)", config.diffusion, 0f, 1.0f, "%.2f", 1f, v -> { config.diffusion = v; cb.onConfigChanged(); });
        addSlider("Pressure", config.pressure, 0f, 1.0f, "%.2f", 1f, v -> { config.pressure = v; cb.onConfigChanged(); });
        addSlider("Pressure Iterations", config.pressureIterations, 6f, 40f, "%.0f", 1f, v -> { config.pressureIterations = Math.round(v); cb.onConfigChanged(); });

        addSectionTitle("Forces & Environment");
        addSlider("Buoyancy (Rise / Sink)", config.buoyancy, -2.0f, 2.0f, "%.2f", 1f, v -> { config.buoyancy = v; cb.onConfigChanged(); });
        addSlider("Gravity X", config.gravityX, -2.0f, 2.0f, "%.2f", 1f, v -> { config.gravityX = v; cb.onConfigChanged(); });
        addSlider("Gravity Y", config.gravityY, -2.0f, 2.0f, "%.2f", 1f, v -> { config.gravityY = v; cb.onConfigChanged(); });
        addSlider("Turbulence (Curl Noise)", config.turbulence, 0f, 4.0f, "%.2f", 1f, v -> { config.turbulence = v; cb.onConfigChanged(); });
        addSlider("Turbulence Scale", config.turbulenceScale, 0.6f, 6.0f, "%.1f", 1f, v -> { config.turbulenceScale = v; cb.onConfigChanged(); });
        addSlider("Simulation Speed", config.timeScale, 0.1f, 2.2f, "%.2fx", 1f, v -> { config.timeScale = v; cb.onConfigChanged(); });

        addSectionTitle("Performance & Quality");
        addChipRow("Grid Resolution",
                new String[]{"Low", "Medium", "High", "Ultra"},
                config.simResolution,
                idx -> { config.simResolution = idx; cb.onConfigChanged(); rebuildContent(); });

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(HORIZONTAL);
        LayoutParams rlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(6);
        Button pauseBtn = makeSmallBtn(config.paused ? "Resume" : "Pause", config.getUiChipIdleBg(), config.getUiInkColor(), v -> {
            config.paused = !config.paused;
            cb.onConfigChanged();
            rebuildContent();
        });
        Button clearBtn = makeSmallBtn("Clear Fluid", 0x22D8A29A, config.isLightUiTheme() ? 0xFF9C3F33 : 0xFFE2B8B0, v -> cb.onClearFluid());
        row.addView(pauseBtn, new LayoutParams(0, dp(38), 1f));
        row.addView(new View(ctx), new LayoutParams(dp(8), 1));
        row.addView(clearBtn, new LayoutParams(0, dp(38), 1f));
        contentContainer.addView(row, rlp);
    }

    // ---- TAB 4: PARTICLES ----
    private void buildParticlesTab() {
        addSectionTitle("Particle Formations");
        addActionChipRow("Instant particle character",
                new String[]{"Calm Mist", "Fireflies", "Starfield", "Bubbles", "Meteors", "Confetti"},
                idx -> {
                    switch (idx) {
                        case 0: // Calm Mist
                            config.particleShape = FluidConfig.PSHAPE_DOT; config.particleCount = 1200;
                            config.particleSize = 2.6f; config.particleGlow = 0.24f;
                            config.particleDrag = 0.976f; config.particleGravity = 0.0f;
                            config.particleTrail = 0.42f; config.particleOpacity = 0.45f; break;
                        case 1: // Fireflies
                            config.particleShape = FluidConfig.PSHAPE_DOT; config.particleCount = 1400;
                            config.particleSize = 4.6f; config.particleGlow = 0.72f;
                            config.particleDrag = 0.985f; config.particleGravity = -0.05f;
                            config.particleTrail = 0.52f; config.particleOpacity = 0.76f; break;
                        case 2: // Starfield
                            config.particleShape = FluidConfig.PSHAPE_STAR; config.particleCount = 2600;
                            config.particleSize = 3.8f; config.particleGlow = 0.45f;
                            config.particleDrag = 0.982f; config.particleGravity = 0.0f;
                            config.particleTrail = 0.62f; config.particleOpacity = 0.70f; break;
                        case 3: // Bubbles
                            config.particleShape = FluidConfig.PSHAPE_BUBBLE; config.particleCount = 1100;
                            config.particleSize = 5.6f; config.particleGlow = 0.22f;
                            config.particleDrag = 0.968f; config.particleGravity = -0.14f;
                            config.particleBounce = 0.85f; config.particleOpacity = 0.62f; break;
                        case 4: // Meteors
                            config.particleShape = FluidConfig.PSHAPE_STREAK; config.particleCount = 1800;
                            config.particleSize = 4.0f; config.particleGlow = 0.48f;
                            config.particleDrag = 0.988f; config.particleGravity = 0.34f;
                            config.particleTrail = 0.84f; config.particleOpacity = 0.78f; break;
                        case 5: // Confetti
                            config.particleShape = FluidConfig.PSHAPE_TRIANGLE; config.particleCount = 2000;
                            config.particleSize = 5.0f; config.particleGlow = 0.14f;
                            config.particleDrag = 0.966f; config.particleGravity = 0.10f;
                            config.particleBounce = 0.82f; config.particleTrail = 0.18f;
                            config.particleOpacity = 0.82f; break;
                    }
                    config.particlesEnabled = true;
                    cb.onConfigChanged();
                    rebuildContent();
                });

        addChipRow("Mode (Particles Only = No Fluid Smoke)",
                new String[]{"Fluid Only", "Particles Only", "Hybrid"},
                config.simMode,
                idx -> { config.simMode = idx; cb.onConfigChanged(); rebuildContent(); });
        addSwitchRow("Enable Particles (in Hybrid Mode)", config.particlesEnabled, v -> { config.particlesEnabled = v; cb.onConfigChanged(); });
        addChipRow("Particle Shape",
                new String[]{"Dot", "Streak", "Bubble", "Diamond", "Star", "Tri"},
                config.particleShape,
                idx -> { config.particleShape = idx; cb.onConfigChanged(); rebuildContent(); });
        addSlider("Particle Count", config.particleCount, 100f, 6000f, "%.0f", 1f, v -> { config.particleCount = Math.round(v); cb.onConfigChanged(); });
        addSlider("Particle Size", config.particleSize, 1.0f, 12.0f, "%.1f", 1f, v -> { config.particleSize = v; cb.onConfigChanged(); });
        addSlider("Particle Brightness", config.particleBrightness, 0.10f, 1.50f, "%.0f%%", 100f, v -> { config.particleBrightness = v; cb.onConfigChanged(); });
        addSlider("Touch Force (Particles)", config.particleTouchForce, 1.0f, 12.0f, "%.1f", 1f, v -> { config.particleTouchForce = v; cb.onConfigChanged(); });
        addSlider("Wall Bounce", config.particleBounce, 0.10f, 0.98f, "%.0f%%", 100f, v -> { config.particleBounce = v; cb.onConfigChanged(); });
        addSlider("Fluid Coupling", config.particleFluidCoupling, 0f, 2.2f, "%.2f", 1f, v -> { config.particleFluidCoupling = v; cb.onConfigChanged(); });
        addSlider("Particle Drag", config.particleDrag, 0.85f, 0.995f, "%.3f", 1f, v -> { config.particleDrag = v; cb.onConfigChanged(); });
        addSlider("Particle Gravity", config.particleGravity, -1.0f, 1.0f, "%.2f", 1f, v -> { config.particleGravity = v; cb.onConfigChanged(); });
        addSlider("Particle Glow", config.particleGlow, 0f, 1.0f, "%.0f%%", 100f, v -> { config.particleGlow = v; cb.onConfigChanged(); });
        addSlider("Trail Persistence", config.particleTrail, 0.05f, 0.96f, "%.0f%%", 100f, v -> { config.particleTrail = v; cb.onConfigChanged(); });
        addActionButton("Reshuffle Particles", config.getUiChipIdleBg(), config.getUiInkColor(), v -> cb.onResetParticles());
    }

    // ---- TAB 5: WALLS & OBJECTS ----
    private void buildTouchAndObjectsTab() {
        addSectionTitle("Touch Controls");
        addChipRow("Touch Mode",
                new String[]{"Swirl", "Dye", "Attract", "Repel", "Vortex", "Wall", "Erase", "Object"},
                config.touchMode,
                idx -> { config.touchMode = idx; cb.onConfigChanged(); rebuildContent(); });
        addSlider("Brush / Splat Size", config.brushRadius, 0.002f, 0.04f, "%.4f", 1f, v -> { config.brushRadius = v; cb.onConfigChanged(); });
        addSlider("Force Strength", config.forceStrength, 0.5f, 20f, "%.1f", 1f, v -> { config.forceStrength = v; cb.onConfigChanged(); });
        addSlider("Dye Intensity", config.dyeIntensity, 0.10f, 2.0f, "%.2f", 1f, v -> { config.dyeIntensity = v; cb.onConfigChanged(); });

        addSectionTitle("Walls, Shapes & Custom Text");
        addChipRow("Wall Tool (in Wall mode)",
                new String[]{"Freehand", "Line", "Circle Bumper", "Rect Block"},
                config.wallTool,
                idx -> {
                    config.wallTool = idx;
                    config.touchMode = FluidConfig.TOUCH_WALL;
                    cb.onConfigChanged();
                    rebuildContent();
                });
        addChipRow("Wall Style",
                new String[]{"Solid Bevel", "Neon Glow", "Frosted Glass"},
                config.wallStyle,
                idx -> { config.wallStyle = idx; cb.onConfigChanged(); rebuildContent(); });

        LinearLayout wallRow = new LinearLayout(ctx);
        wallRow.setOrientation(HORIZONTAL);
        LayoutParams wlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        wlp.bottomMargin = dp(6);
        wallRow.addView(makeSmallBtn("Stamp Text", config.getUiChipIdleBg(), config.getUiInkColor(), v -> cb.onStampTextRequested()),
                new LayoutParams(0, dp(36), 1f));
        wallRow.addView(new View(ctx), new LayoutParams(dp(6), 1));
        wallRow.addView(makeSmallBtn("Arena", config.getUiChipIdleBg(), config.getUiInkColor(), v -> cb.onStampDemoArena()),
                new LayoutParams(0, dp(36), 1f));
        contentContainer.addView(wallRow, wlp);

        LinearLayout wallRow2 = new LinearLayout(ctx);
        wallRow2.setOrientation(HORIZONTAL);
        LayoutParams wlp2 = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        wlp2.bottomMargin = dp(8);
        wallRow2.addView(makeSmallBtn("Undo Wall", config.getUiChipIdleBg(), config.getUiInkColor(), v -> cb.onUndoWall()),
                new LayoutParams(0, dp(36), 1f));
        wallRow2.addView(new View(ctx), new LayoutParams(dp(6), 1));
        wallRow2.addView(makeSmallBtn("Clear Walls", 0x22D8A29A, config.isLightUiTheme() ? 0xFF9C3F33 : 0xFFE2B8B0, v -> cb.onClearWalls()),
                new LayoutParams(0, dp(36), 1f));
        contentContainer.addView(wallRow2, wlp2);

        addSectionTitle("Placeable Field Objects (" + fields.size() + "/16)");
        addChipRow("Tap to place • Tap object to select/edit",
                FieldObject.TYPE_SHORT,
                config.placeFieldType,
                idx -> {
                    config.placeFieldType = idx;
                    config.touchMode = FluidConfig.TOUCH_PLACE_OBJECT;
                    cb.onConfigChanged();
                    rebuildContent();
                });
        addSwitchRow("Show Object Icons", config.showFieldIcons, v -> { config.showFieldIcons = v; cb.onConfigChanged(); });

        addActionChipRow("Creative Object Formations",
                new String[]{"Sample", "Orbit", "Fountain", "Spiral"},
                idx -> {
                    if (idx == 0) cb.onAddDemoObjects();
                    else cb.onApplyObjectFormation(idx);
                    rebuildContent();
                });
        addActionButton("Clear Objects", config.getUiChipIdleBg(), config.getUiMutedColor(), v -> { cb.onClearFields(); rebuildContent(); });

        addSectionTitle("Motion & Idle Flow");
        addSwitchRow("Tilt Gravity (Accelerometer)", config.tiltEnabled, v -> { config.tiltEnabled = v; cb.onConfigChanged(); });
        if (config.tiltEnabled) {
            addSlider("Tilt Sensitivity", config.tiltSensitivity, 0.2f, 3.0f, "%.1fx", 1f, v -> { config.tiltSensitivity = v; cb.onConfigChanged(); });
        }
        addSwitchRow("Shake for Fluid Burst", config.shakeBurstEnabled, v -> { config.shakeBurstEnabled = v; cb.onConfigChanged(); });
        addSwitchRow("Auto-Motion (Off = Touch Only)", config.autoMotion, v -> { config.autoMotion = v; cb.onConfigChanged(); rebuildContent(); });
        if (config.autoMotion) {
            addSlider("Auto-Motion Intensity", config.autoMotionIntensity, 0.1f, 2.5f, "%.2f", 1f, v -> { config.autoMotionIntensity = v; cb.onConfigChanged(); });
            addSlider("Auto-Motion Speed", config.autoMotionSpeed, 0.2f, 2.5f, "%.2fx", 1f, v -> { config.autoMotionSpeed = v; cb.onConfigChanged(); });
        }
    }

    // ---- TAB 6: STYLE (INTERFACE, HOME & TIMER CUSTOMIZATION) ----
    private void buildStyleTab() {
        addSectionTitle("Interface & Theme");
        addChipRow("UI Surface",
                new String[]{"Charcoal", "Obsidian", "Midnight", "Frosted", "Paper", "Dusk", "Forest"},
                config.uiThemeStyle,
                idx -> {
                    config.uiThemeStyle = idx;
                    if (idx == FluidConfig.UI_PAPER && config.uiAccentColor == 0xFFE8E4DA) {
                        config.uiAccentColor = 0xFF2B2E36;
                    } else if (idx != FluidConfig.UI_PAPER && config.uiAccentColor == 0xFF2B2E36) {
                        config.uiAccentColor = 0xFFE8E4DA;
                    }
                    cb.onAppearanceChanged();
                    refresh();
                });

        // 12 curated zen accent swatches (horizontally scrollable so dots stay roomy)
        HorizontalScrollView swScroll = new HorizontalScrollView(ctx);
        swScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout swRow = new LinearLayout(ctx);
        swRow.setOrientation(HORIZONTAL);
        swRow.setGravity(Gravity.CENTER_VERTICAL);
        swRow.setPadding(dp(2), dp(2), dp(2), dp(2));
        for (int i = 0; i < ACCENT_SWATCHES.length; i++) {
            final int col = ACCENT_SWATCHES[i];
            View dot = new View(ctx);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(col);
            boolean active = (config.uiAccentColor & 0xFFFFFF) == (col & 0xFFFFFF);
            gd.setStroke(dp(active ? 2 : 1), active ? config.getUiInkColor() : config.getUiStrokeColor());
            dot.setBackground(gd);
            LayoutParams dlp = new LayoutParams(dp(28), dp(28));
            if (i > 0) dlp.leftMargin = dp(8);
            dot.setOnClickListener(v -> {
                Haptics.tick(v);
                config.uiAccentColor = col;
                cb.onAppearanceChanged();
                refresh();
            });
            swRow.addView(dot, dlp);
        }
        swScroll.addView(swRow);
        LayoutParams swLp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        swLp.bottomMargin = dp(8);
        contentContainer.addView(swScroll, swLp);

        addColorRow("Custom Accent Color", config.uiAccentColor, c -> {
            config.uiAccentColor = c;
            cb.onAppearanceChanged();
            refresh();
        });
        addChipRow("Display Font",
                new String[]{"Serif", "Sans", "Mono"},
                config.uiFontStyle,
                idx -> { config.uiFontStyle = idx; cb.onAppearanceChanged(); refresh(); });
        addChipRow("Corner Style",
                new String[]{"Sharp", "Soft", "Pill"},
                config.uiRadiusScale,
                idx -> { config.uiRadiusScale = idx; cb.onAppearanceChanged(); refresh(); });
        addSlider("Panel Height", config.panelHeightPct, 42f, 78f, "%.0f%%", 1f, v -> {
            config.panelHeightPct = Math.round(v);
            cb.onAppearanceChanged();
        });
        addSlider("Panel Opacity", config.uiOpacity, 0.35f, 1.0f, "%.0f%%", 100f, v -> {
            config.uiOpacity = v;
            applyUiOpacity();
            cb.onConfigChanged();
        });
        addSwitchRow("Show FPS Counter", config.showFps, v -> { config.showFps = v; cb.onAppearanceChanged(); });
        addSwitchRow("Show Bottom Mode Strip", config.showModeStrip, v -> { config.showModeStrip = v; cb.onAppearanceChanged(); });
        addSwitchRow("Keep Screen Awake", config.keepScreenOn, v -> { config.keepScreenOn = v; cb.onAppearanceChanged(); });

        addSectionTitle("Home Screen");
        addTextEditRow("Home Title", config.homeTitle, "Fluidworks", val -> {
            config.homeTitle = val.isEmpty() ? "Fluidworks" : val;
            cb.onAppearanceChanged();
            rebuildContent();
        });
        addChipRow("Stone Style",
                new String[]{"Glass", "Outline", "Minimal", "Frosted", "Solid", "Soft"},
                config.homeStoneStyle,
                idx -> { config.homeStoneStyle = idx; cb.onAppearanceChanged(); rebuildContent(); });

        int bdIdx = 0;
        for (int i = 0; i < HOME_BACKDROPS.length; i++) {
            if (HOME_BACKDROPS[i].equalsIgnoreCase(config.homeBackdropPreset)) { bdIdx = i; break; }
        }
        addChipRow("Home Backdrop", HOME_BACKDROPS, bdIdx, idx -> {
            config.homeBackdropPreset = HOME_BACKDROPS[idx];
            cb.onAppearanceChanged();
            rebuildContent();
        });
        addSlider("Wordmark Size", config.homeWordmarkScale, 0.75f, 1.35f, "%.0f%%", 100f, v -> {
            config.homeWordmarkScale = v;
            cb.onAppearanceChanged();
        });
        addSlider("Stone Drift Motion", config.homeMotionScale, 0f, 1.8f, "%.0f%%", 100f, v -> {
            config.homeMotionScale = v;
            cb.onAppearanceChanged();
        });
        addSlider("Ripple Strength", config.homeRippleScale, 0f, 1.8f, "%.0f%%", 100f, v -> {
            config.homeRippleScale = v;
            cb.onAppearanceChanged();
        });
        addSwitchRow("Poetic Labels (Flow / Light / Still)", config.homePoeticLabels, v -> { config.homePoeticLabels = v; cb.onAppearanceChanged(); });
        addSwitchRow("Show Stone Subtitles", config.homeShowSubtitles, v -> { config.homeShowSubtitles = v; cb.onAppearanceChanged(); });
        addSwitchRow("Wordmark Ambient Halo", config.homeShowHalo, v -> { config.homeShowHalo = v; cb.onAppearanceChanged(); });
        addSwitchRow("Home Tilt Response", config.homeTiltEnabled, v -> { config.homeTiltEnabled = v; cb.onAppearanceChanged(); });

        addSectionTitle("Timer & Focus");
        addChipRow("Dial Style",
                new String[]{"Ticks", "Ring", "Dots", "Arc", "Compass", "Orbit"},
                config.timerDialStyle,
                idx -> { config.timerDialStyle = idx; cb.onAppearanceChanged(); rebuildContent(); });
        addChipRow("Sub-Readout",
                new String[]{"Off", "Ends At", "Percent", "Both"},
                config.timerShowMeta,
                idx -> { config.timerShowMeta = idx; cb.onAppearanceChanged(); rebuildContent(); });
        addSlider("Time Text Size", config.timerTextScale, 0.80f, 1.25f, "%.0f%%", 100f, v -> { config.timerTextScale = v; cb.onAppearanceChanged(); });
        addSlider("Ring Thickness", config.timerRingWidth, 0.5f, 2.0f, "%.2fx", 1f, v -> { config.timerRingWidth = v; cb.onAppearanceChanged(); });
        addSlider("Ring Size", config.timerRingScale, 0.78f, 1.08f, "%.0f%%", 100f, v -> { config.timerRingScale = v; cb.onAppearanceChanged(); });
        addSlider("Vignette Darkness", config.timerVignetteAlpha, 0f, 1.0f, "%.0f%%", 100f, v -> { config.timerVignetteAlpha = v; cb.onAppearanceChanged(); });
        addSwitchRow("Glass Control Dock", config.timerGlassDock, v -> { config.timerGlassDock = v; cb.onAppearanceChanged(); });
        addSwitchRow("Arc Gradient Shimmer", config.timerArcGradient, v -> { config.timerArcGradient = v; cb.onAppearanceChanged(); });
        addSwitchRow("Show Intention Label", config.timerShowIntention, v -> { config.timerShowIntention = v; cb.onAppearanceChanged(); rebuildContent(); });
        if (config.timerShowIntention) {
            addTextEditRow("Custom Intention", config.timerCustomIntention, "Auto (tap to cycle)", val -> {
                config.timerCustomIntention = val;
                cb.onAppearanceChanged();
                rebuildContent();
            });
        }
        addSwitchRow("Show Progress Bead", config.timerShowBead, v -> { config.timerShowBead = v; cb.onAppearanceChanged(); });
        addSwitchRow("Show Echo Ripples", config.timerShowEchoes, v -> { config.timerShowEchoes = v; cb.onAppearanceChanged(); });
        addSwitchRow("Auto Quiet on Start", config.timerAutoQuiet, v -> { config.timerAutoQuiet = v; cb.onAppearanceChanged(); });
        addSwitchRow("Halfway Bell (≥ 2 min)", config.timerHalfwayBell, v -> { config.timerHalfwayBell = v; cb.onAppearanceChanged(); });
        addChipRow("Chime Tone",
                new String[]{"396Hz Soft", "528Hz Pure", "288Hz Bowl", "639Hz High"},
                config.timerChimeTone,
                idx -> { config.timerChimeTone = idx; cb.onAppearanceChanged(); rebuildContent(); });
        addSlider("Chime Volume", config.timerChimeVolume, 0.1f, 1.0f, "%.0f%%", 100f, v -> { config.timerChimeVolume = v; cb.onAppearanceChanged(); });

        addSectionTitle("Custom Breath Cadence");
        addSlider("Inhale Seconds", config.timerBreathInSec, 2f, 12f, "%.0fs", 1f, v -> { config.timerBreathInSec = Math.round(v); cb.onAppearanceChanged(); });
        addSlider("Hold After Inhale", config.timerBreathHold1Sec, 0f, 12f, "%.0fs", 1f, v -> { config.timerBreathHold1Sec = Math.round(v); cb.onAppearanceChanged(); });
        addSlider("Exhale Seconds", config.timerBreathOutSec, 2f, 16f, "%.0fs", 1f, v -> { config.timerBreathOutSec = Math.round(v); cb.onAppearanceChanged(); });
        addSlider("Hold After Exhale", config.timerBreathHold2Sec, 0f, 12f, "%.0fs", 1f, v -> { config.timerBreathHold2Sec = Math.round(v); cb.onAppearanceChanged(); });
    }

    // ---- TAB 7: FUN, FX & AUDIO ----
    private void buildFxAndAudioTab() {
        addSectionTitle("Play");
        addSwitchRow("Fireworks on Tap", config.funFireworks, v -> { config.funFireworks = v; cb.onConfigChanged(); });
        addSwitchRow("Rain / Drops", config.funRain, v -> { config.funRain = v; cb.onConfigChanged(); });
        addSwitchRow("Pulse Wave", config.funPulse, v -> { config.funPulse = v; cb.onConfigChanged(); });
        LinearLayout funRow = new LinearLayout(ctx);
        funRow.setOrientation(HORIZONTAL);
        LayoutParams flp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        flp.bottomMargin = dp(8);
        funRow.addView(makeSmallBtn("Burst", 0x28EFECE4, 0xFFF3F0E8, v -> cb.onTriggerFirework()),
                new LayoutParams(0, dp(36), 1f));
        funRow.addView(new View(ctx), new LayoutParams(dp(8), 1));
        funRow.addView(makeSmallBtn("Arena", 0x1EEFECE4, 0xFFEAE7DF, v -> cb.onStampDemoArena()),
                new LayoutParams(0, dp(36), 1f));
        contentContainer.addView(funRow, flp);

        addSectionTitle("Visual Effects");
        addSlider("Bloom / Glow Intensity", config.bloomIntensity, 0f, 1.5f, "%.2f", 1f, v -> { config.bloomIntensity = v; cb.onConfigChanged(); });
        addSwitchRow("3D Liquid Specular Shading", config.shadingEnabled, v -> { config.shadingEnabled = v; cb.onConfigChanged(); });
        if (config.shadingEnabled) {
            addSlider("Shading Depth", config.shadingStrength, 0.1f, 2.2f, "%.2f", 1f, v -> { config.shadingStrength = v; cb.onConfigChanged(); });
        }
        addSlider("Edge Contrast", config.edgeContrast, 0.5f, 2.0f, "%.2f", 1f, v -> { config.edgeContrast = v; cb.onConfigChanged(); });
        addChipRow("Mirror Symmetry",
                new String[]{"None", "Mirror X", "Mirror Y", "Quad", "Kaleido 6x"},
                config.symmetryMode,
                idx -> { config.symmetryMode = idx; cb.onConfigChanged(); rebuildContent(); });

        addSectionTitle("Music-Reactive (Spotify / Audio)");
        addSwitchRow("Enable Music-Reactive Mode", config.audioEnabled, v -> cb.onAudioToggleRequested(v));
        addChipRow("Audio Source (Auto tries Spotify/Output first)",
                new String[]{"Auto (Output → Mic)", "System Output", "Mic Only"},
                config.audioSource,
                idx -> {
                    config.audioSource = idx;
                    cb.onConfigChanged();
                    if (config.audioEnabled) cb.onAudioToggleRequested(true);
                    else rebuildContent();
                });
        TextView audioHint = new TextView(ctx);
        audioHint.setText("Status: " + audioStatusLabel + "\nAuto captures Spotify & media digitally (works with headphones) and falls back to Mic if blocked by Android/OEM policy.");
        audioHint.setTextColor(config.getUiMutedColor());
        audioHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.8f);
        audioHint.setLineSpacing(dp(2), 1.0f);
        LayoutParams ahLp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        ahLp.bottomMargin = dp(8);
        contentContainer.addView(audioHint, ahLp);
        addSwitchRow("Also React on Live Wallpaper", config.audioWallpaper, v -> { config.audioWallpaper = v; cb.onConfigChanged(); });
        addSlider("Audio Sensitivity", config.audioSensitivity, 0.2f, 3.0f, "%.2fx", 1f, v -> { config.audioSensitivity = v; cb.onConfigChanged(); });
        addChipRow("Waveform Style (Particles + Fluid)",
                new String[]{"Ribbon", "Circle", "Mirror", "Spectrum", "Drift"},
                config.audioWaveMode,
                idx -> { config.audioWaveMode = idx; cb.onConfigChanged(); rebuildContent(); });
        if (config.audioWaveMode != FluidConfig.AUDIO_WAVE_DRIFT) {
            addSlider("Waveform Lock", config.audioWaveStrength, 0.2f, 2.0f, "%.0f%%", 100f, v -> { config.audioWaveStrength = v; cb.onConfigChanged(); });
        }
        addSlider("Fluid Wave React", config.audioFluidReact, 0.2f, 2.5f, "%.0f%%", 100f, v -> { config.audioFluidReact = v; cb.onConfigChanged(); });
        addSwitchRow("Beat Triggers Dye Bursts", config.audioAffectsDye, v -> { config.audioAffectsDye = v; cb.onConfigChanged(); });
        addSwitchRow("Bass Boosts Force", config.audioAffectsForce, v -> { config.audioAffectsForce = v; cb.onConfigChanged(); });
        addSwitchRow("Music Pulses Particles", config.audioAffectsParticles, v -> { config.audioAffectsParticles = v; cb.onConfigChanged(); });
        addSwitchRow("Music Pulses Bloom Glow", config.audioAffectsGlow, v -> { config.audioAffectsGlow = v; cb.onConfigChanged(); });

        addSectionTitle("App");
        addSwitchRow("Haptic Feedback", config.hapticsEnabled, v -> {
            config.hapticsEnabled = v;
            Haptics.enabled = v;
            if (v) Haptics.soft(this);
            cb.onConfigChanged();
        });
        addActionButton("Set as Live Wallpaper", config.uiAccentColor, config.getAccentFgColor(), v -> { Haptics.firm(v); cb.onLaunchLiveWallpaper(); });
        addActionButton("Reset Defaults", config.getUiChipIdleBg(), config.getUiMutedColor(), v -> {
            Haptics.soft(v);
            cb.onResetDefaults();
            refresh();
        });
    }

    // ---- Reusable UI Builders ----
    private void addSectionTitle(String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text.toUpperCase(Locale.US));
        tv.setTextColor(config.getUiMutedColor());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.2f);
        tv.setLetterSpacing(0.11f);
        LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        lp.bottomMargin = dp(6);
        contentContainer.addView(tv, lp);
    }

    private interface FloatListener { void onChange(float v); }
    private interface BoolListener { void onChange(boolean v); }
    private interface IntListener { void onChange(int v); }
    private interface TextListener { void onChange(String v); }

    private void addTextEditRow(String label, String currentValue, String hint, TextListener l) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(9), dp(10), dp(9));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(config.getUiChipIdleBg());
        bg.setCornerRadius(dp(12) * config.getCornerScale());
        row.setBackground(bg);
        LayoutParams rlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = dp(6);

        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(config.getUiInkColor());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        row.addView(tv, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        TextView val = new TextView(ctx);
        String disp = (currentValue == null || currentValue.trim().isEmpty()) ? hint : currentValue;
        val.setText(disp);
        val.setTextColor((currentValue == null || currentValue.trim().isEmpty())
                ? config.getUiMutedColor() : config.getUiInkColor());
        val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        val.setPadding(dp(8), 0, dp(2), 0);
        row.addView(val);

        row.setOnClickListener(v -> {
            Haptics.soft(v);
            EditText in = new EditText(ctx);
            in.setText(currentValue != null ? currentValue : "");
            in.setHint(hint);
            in.setSingleLine(true);
            in.setTextColor(0xFFEFECE4);
            in.setHintTextColor(0xFF8E8C85);
            LinearLayout wrap = new LinearLayout(ctx);
            wrap.setPadding(dp(18), dp(10), dp(18), dp(4));
            wrap.addView(in, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            new AlertDialog.Builder(ctx, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(label)
                    .setView(wrap)
                    .setPositiveButton("Save", (d, w) -> l.onChange(in.getText().toString().trim()))
                    .setNeutralButton("Reset", (d, w) -> l.onChange(""))
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        contentContainer.addView(row, rlp);
    }

    private void addSlider(String label, float value, float min, float max, String fmt, float dispScale, FloatListener l) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(VERTICAL);
        LayoutParams blp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        blp.bottomMargin = dp(8);

        LinearLayout hdr = new LinearLayout(ctx);
        hdr.setOrientation(HORIZONTAL);
        TextView lbl = new TextView(ctx);
        lbl.setText(label);
        lbl.setTextColor(config.getUiInkColor());
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        TextView valTv = new TextView(ctx);
        valTv.setText(String.format(Locale.US, fmt, value * dispScale));
        valTv.setTextColor(config.getUiMutedColor());
        valTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        hdr.addView(lbl, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        hdr.addView(valTv);
        box.addView(hdr);

        SeekBar sb = new SeekBar(ctx);
        sb.setMax(1000);
        int prog = Math.round(((value - min) / Math.max(0.0001f, max - min)) * 1000f);
        sb.setProgress(Math.max(0, Math.min(1000, prog)));
        sb.setProgressTintList(ColorStateList.valueOf(config.uiAccentColor));
        sb.setThumbTintList(ColorStateList.valueOf(config.uiAccentColor));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(config.isLightUiTheme() ? 0x261A1B1E : 0x28EFECE4));
        final int[] lastBucket = {prog / 80};
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int p, boolean fromUser) {
                if (!fromUser) return;
                int b = p / 80;
                if (b != lastBucket[0]) { lastBucket[0] = b; Haptics.tick(seekBar); }
                float nv = min + (max - min) * (p / 1000f);
                valTv.setText(String.format(Locale.US, fmt, nv * dispScale));
                l.onChange(nv);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { Haptics.tick(seekBar); }
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        box.addView(sb, new LayoutParams(LayoutParams.MATCH_PARENT, dp(26)));
        contentContainer.addView(box, blp);
    }

    private void addSwitchRow(String label, boolean checked, BoolListener l) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LayoutParams rlp = new LayoutParams(LayoutParams.MATCH_PARENT, dp(38));
        rlp.bottomMargin = dp(4);
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(config.getUiInkColor());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        row.addView(tv, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(ctx);
        sw.setChecked(checked);
        int acc = config.uiAccentColor;
        int accTrack = Color.argb(96, (acc >> 16) & 0xFF, (acc >> 8) & 0xFF, acc & 0xFF);
        int offThumb = config.isLightUiTheme() ? 0xFF9C9A93 : 0xFF8E8C85;
        int offTrack = config.isLightUiTheme() ? 0x261A1B1E : 0x26EFECE4;
        sw.setThumbTintList(ColorStateList.valueOf(checked ? acc : offThumb));
        sw.setTrackTintList(ColorStateList.valueOf(checked ? accTrack : offTrack));
        sw.setOnCheckedChangeListener((b, isChecked) -> {
            Haptics.soft(b);
            sw.setThumbTintList(ColorStateList.valueOf(isChecked ? acc : offThumb));
            sw.setTrackTintList(ColorStateList.valueOf(isChecked ? accTrack : offTrack));
            l.onChange(isChecked);
        });
        row.addView(sw);
        row.setOnClickListener(v -> sw.toggle());
        contentContainer.addView(row, rlp);
    }

    private void addColorRow(String label, int color, IntListener l) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(7), dp(10), dp(7));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(config.getUiChipIdleBg());
        bg.setCornerRadius(dp(12) * config.getCornerScale());
        row.setBackground(bg);
        LayoutParams rlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = dp(6);

        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(config.getUiInkColor());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        row.addView(tv, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        TextView hex = new TextView(ctx);
        hex.setText(String.format("#%06X", color & 0xFFFFFF));
        hex.setTextColor(config.getUiMutedColor());
        hex.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        hex.setPadding(0, 0, dp(8), 0);
        row.addView(hex);

        View sw = new View(ctx);
        GradientDrawable sd = new GradientDrawable();
        sd.setColor(color | 0xFF000000);
        sd.setCornerRadius(dp(7) * config.getCornerScale());
        sd.setStroke(dp(1), config.getUiStrokeColor());
        sw.setBackground(sd);
        row.addView(sw, new LayoutParams(dp(36), dp(24)));

        row.setOnClickListener(v -> { Haptics.soft(v); ColorPickerDialog.show(ctx, label, color, l::onChange); });
        contentContainer.addView(row, rlp);
    }

    private void addChipRow(String label, String[] options, int selected, IntListener l) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(config.getUiMutedColor());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        LayoutParams tlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        tlp.bottomMargin = dp(4);
        tlp.topMargin = dp(2);
        contentContainer.addView(tv, tlp);

        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(HORIZONTAL);
        float cr = dp(14) * config.getCornerScale();
        for (int i = 0; i < options.length; i++) {
            final int idx = i;
            TextView chip = new TextView(ctx);
            chip.setText(options[i]);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            boolean sel = (i == selected);
            chip.setTextColor(sel ? config.getAccentFgColor() : config.getUiInkColor());
            chip.getPaint().setFakeBoldText(sel);
            chip.setPadding(dp(12), dp(6), dp(12), dp(6));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(sel ? config.uiAccentColor : config.getUiChipIdleBg());
            bg.setCornerRadius(cr);
            chip.setBackground(bg);
            LayoutParams clp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            if (i > 0) clp.leftMargin = dp(6);
            chip.setOnClickListener(v -> { Haptics.tick(v); l.onChange(idx); });
            row.addView(chip, clp);
        }
        hsv.addView(row);
        LayoutParams hlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = dp(8);
        contentContainer.addView(hsv, hlp);
    }

    private void addActionChipRow(String label, String[] options, IntListener l) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(config.getUiMutedColor());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        LayoutParams tlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        tlp.bottomMargin = dp(4);
        tlp.topMargin = dp(2);
        contentContainer.addView(tv, tlp);

        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(HORIZONTAL);
        float cr = dp(14) * config.getCornerScale();
        for (int i = 0; i < options.length; i++) {
            final int idx = i;
            TextView chip = new TextView(ctx);
            chip.setText(options[i]);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.8f);
            chip.setTextColor(config.getUiInkColor());
            chip.setPadding(dp(12), dp(6), dp(12), dp(6));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(config.getUiChipIdleBg());
            bg.setStroke(dp(1), config.getUiStrokeColor());
            bg.setCornerRadius(cr);
            chip.setBackground(bg);
            LayoutParams clp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            if (i > 0) clp.leftMargin = dp(6);
            chip.setOnClickListener(v -> { Haptics.soft(v); l.onChange(idx); });
            row.addView(chip, clp);
        }
        hsv.addView(row);
        LayoutParams hlp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = dp(8);
        contentContainer.addView(hsv, hlp);
    }

    private void addActionButton(String label, int bgColor, int fgColor, OnClickListener l) {
        Button b = makeSmallBtn(label, bgColor, fgColor, l);
        LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, dp(40));
        lp.bottomMargin = dp(8);
        contentContainer.addView(b, lp);
    }

    private Button makeSmallBtn(String label, int bgColor, int fgColor, OnClickListener l) {
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(fgColor);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(dp(12) * config.getCornerScale());
        b.setBackground(gd);
        b.setElevation(0f);
        b.setStateListAnimator(null);
        b.setOnClickListener(v -> { Haptics.soft(v); l.onClick(v); });
        b.setPadding(dp(8), 0, dp(8), 0);
        return b;
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics()));
    }
}
