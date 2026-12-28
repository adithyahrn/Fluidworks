package com.fluidmotion.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class PresetStore {
    public static final String PREFS_NAME = "fluidia_prefs";
    public static final String KEY_ACTIVE_CONFIG = "active_config";
    public static final String KEY_ACTIVE_FIELDS = "active_fields";
    public static final String KEY_CUSTOM_PRESETS = "custom_presets";
    public static final String KEY_CONFIG_VERSION = "config_version";
    public static final String KEY_SCHEMA_VERSION = "schema_version";
    public static final int SCHEMA_VERSION = 3;

    public static class Preset {
        public final String name;
        public final String subtitle;
        public final FluidConfig config;
        public final List<FieldObject> fields;
        public final boolean isCustom;

        public Preset(String name, String subtitle, FluidConfig config, List<FieldObject> fields, boolean isCustom) {
            this.name = name;
            this.subtitle = subtitle;
            this.config = config;
            this.fields = fields != null ? fields : new ArrayList<>();
            this.isCustom = isCustom;
        }
    }

    public static List<Preset> getBuiltInPresets() {
        List<Preset> list = new ArrayList<>();

        // 1. Neon Smoke
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF04050B; c.bgColor2 = 0xFF0B0F20; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF00D4E6; c.fluidColor2 = 0xFF9333EA; c.fluidColor3 = 0xFFE11D74;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_ADDITIVE;
            c.particleColor = 0xFF67E8F9; c.particleColorMode = FluidConfig.PCOLOR_FLUID;
            c.particleShape = FluidConfig.PSHAPE_STREAK; c.particleCount = 1600; c.particleSize = 3.6f;
            c.brightness = 0.55f; c.fluidOpacity = 0.88f; c.particleOpacity = 0.55f; c.particleGlow = 0.30f;
            c.vorticity = 32f; c.velocityDissipation = 0.984f; c.dyeDissipation = 0.970f; c.dyeIntensity = 0.50f;
            c.buoyancy = 0.22f; c.turbulence = 0.25f; c.bloomIntensity = 0.28f;
            c.shadingEnabled = true; c.shadingStrength = 0.70f; c.edgeContrast = 1.18f;
            c.autoMotion = false;
            list.add(new Preset("Neon Smoke", "Touch silk trails", c, null, false));
        }

        // 2. Lava
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF0B0302; c.bgColor2 = 0xFF220704; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFFD92300; c.fluidColor2 = 0xFFE67300; c.fluidColor3 = 0xFFF5C542;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_ADDITIVE;
            c.particleColor = 0xFFF5B041; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.wallColor = 0xFF4A251B; c.particleShape = FluidConfig.PSHAPE_DOT;
            c.particleCount = 1500; c.particleSize = 4.2f; c.particleGlow = 0.38f; c.particleOpacity = 0.55f;
            c.brightness = 0.52f; c.fluidOpacity = 0.88f; c.dyeIntensity = 0.48f;
            c.velocityDissipation = 0.968f; c.dyeDissipation = 0.974f; c.vorticity = 20f;
            c.buoyancy = 0.65f; c.gravityY = -0.10f; c.turbulence = 0.45f; c.turbulenceScale = 3.0f;
            c.bloomIntensity = 0.35f; c.shadingEnabled = true; c.shadingStrength = 1.0f;
            c.edgeContrast = 1.28f; c.brushRadius = 0.011f; c.forceStrength = 5.0f;
            c.autoMotion = false;
            list.add(new Preset("Lava", "Molten magma", c, null, false));
        }

        // 3. Ocean
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF020B1A; c.bgColor2 = 0xFF052440; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF006BA6; c.fluidColor2 = 0xFF00B8AD; c.fluidColor3 = 0xFF99E8E0;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_SCREEN;
            c.particleColor = 0xFFB8F0F8; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.wallColor = 0xFF1E3A5F; c.particleShape = FluidConfig.PSHAPE_BUBBLE;
            c.particleCount = 1500; c.particleSize = 4.8f; c.particleGlow = 0.25f; c.particleOpacity = 0.50f;
            c.brightness = 0.58f; c.fluidOpacity = 0.86f; c.dyeIntensity = 0.50f;
            c.velocityDissipation = 0.988f; c.dyeDissipation = 0.972f; c.vorticity = 24f;
            c.buoyancy = 0.12f; c.turbulence = 0.40f; c.turbulenceScale = 2.0f;
            c.bloomIntensity = 0.18f; c.shadingEnabled = true; c.shadingStrength = 1.1f;
            c.edgeContrast = 1.08f; c.autoMotion = false;
            list.add(new Preset("Ocean", "Deep reef waves", c, null, false));
        }

        // 4. Ink in Water
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFFEDE8DF; c.bgColor2 = 0xFFDADFE6; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF132A6B; c.fluidColor2 = 0xFF0F766E; c.fluidColor3 = 0xFF9D174D;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_NORMAL;
            c.particleColor = 0xFF1E293B; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.wallColor = 0xFF334155; c.fieldColor = 0xFF0F172A;
            c.brightness = 0.82f; c.fluidOpacity = 0.85f; c.particleOpacity = 0.42f; c.dyeIntensity = 0.58f;
            c.particleShape = FluidConfig.PSHAPE_DOT; c.particleCount = 1200; c.particleSize = 2.8f;
            c.particleGlow = 0.05f; c.velocityDissipation = 0.978f; c.dyeDissipation = 0.980f;
            c.vorticity = 16f; c.diffusion = 0.24f; c.buoyancy = -0.15f; c.turbulence = 0.18f;
            c.bloomIntensity = 0.0f; c.shadingEnabled = true; c.shadingStrength = 0.55f;
            c.edgeContrast = 1.08f; c.autoMotion = false;
            list.add(new Preset("Ink in Water", "Paper & pigment", c, null, false));
        }

        // 5. Plasma
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF060213; c.bgColor2 = 0xFF160630; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFFDB0090; c.fluidColor2 = 0xFF4F1CE0; c.fluidColor3 = 0xFF00D696;
            c.fluidColorMode = FluidConfig.COLOR_RAINBOW; c.blendMode = FluidConfig.BLEND_ADDITIVE;
            c.particleColor = 0xFFD8D8F0; c.particleColorMode = FluidConfig.PCOLOR_RAINBOW;
            c.wallColor = 0xFFC084FC; c.particleShape = FluidConfig.PSHAPE_STAR;
            c.particleCount = 1700; c.particleSize = 4.2f; c.particleGlow = 0.38f; c.particleOpacity = 0.52f;
            c.brightness = 0.50f; c.fluidOpacity = 0.85f; c.dyeIntensity = 0.46f;
            c.vorticity = 38f; c.velocityDissipation = 0.985f; c.dyeDissipation = 0.968f;
            c.turbulence = 0.35f; c.bloomIntensity = 0.38f; c.shadingEnabled = false;
            c.edgeContrast = 1.25f; c.forceStrength = 7.5f; c.autoMotion = false;
            list.add(new Preset("Plasma", "Spectrum energy", c, null, false));
        }

        // 6. Oil Slick
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF08090C; c.bgColor2 = 0xFF11151D; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF0E9F72; c.fluidColor2 = 0xFF7C3AED; c.fluidColor3 = 0xFFD97706;
            c.fluidColorMode = FluidConfig.COLOR_SPEED; c.blendMode = FluidConfig.BLEND_SCREEN;
            c.particleColor = 0xFFA7F3D0; c.particleColorMode = FluidConfig.PCOLOR_VELOCITY;
            c.wallColor = 0xFF64748B; c.particleShape = FluidConfig.PSHAPE_BUBBLE;
            c.particleCount = 1300; c.particleSize = 3.8f; c.particleGlow = 0.22f; c.particleOpacity = 0.48f;
            c.brightness = 0.56f; c.fluidOpacity = 0.86f; c.dyeIntensity = 0.50f;
            c.velocityDissipation = 0.972f; c.dyeDissipation = 0.976f; c.vorticity = 26f;
            c.diffusion = 0.14f; c.buoyancy = 0.04f; c.turbulence = 0.22f;
            c.bloomIntensity = 0.15f; c.shadingEnabled = true; c.shadingStrength = 1.3f;
            c.edgeContrast = 1.22f; c.autoMotion = false;
            list.add(new Preset("Oil Slick", "Iridescent sheen", c, null, false));
        }

        // 7. Bioluminescent
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF01050A; c.bgColor2 = 0xFF02101C; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF00C2D9; c.fluidColor2 = 0xFF00D68A; c.fluidColor3 = 0xFF2563EB;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_ADDITIVE;
            c.particleColor = 0xFF5EEAD4; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.wallColor = 0xFF0D9488; c.particleShape = FluidConfig.PSHAPE_DOT;
            c.particleCount = 2200; c.particleSize = 3.2f; c.particleGlow = 0.42f; c.particleOpacity = 0.52f;
            c.brightness = 0.52f; c.fluidOpacity = 0.84f; c.dyeIntensity = 0.46f;
            c.velocityDissipation = 0.986f; c.dyeDissipation = 0.962f; c.vorticity = 28f;
            c.turbulence = 0.30f; c.bloomIntensity = 0.32f; c.shadingEnabled = false;
            c.edgeContrast = 1.12f; c.autoMotion = false;
            list.add(new Preset("Bioluminescent", "Abyssal plankton", c, null, false));
        }

        // 8. Aurora Silk
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF020612; c.bgColor2 = 0xFF08172D; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF2AB884; c.fluidColor2 = 0xFF2DA8E0; c.fluidColor3 = 0xFFA66CE0;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_ADDITIVE;
            c.particleColor = 0xFFD1FAE5; c.particleColorMode = FluidConfig.PCOLOR_FLUID;
            c.wallColor = 0xFF93C5FD; c.particleShape = FluidConfig.PSHAPE_STREAK;
            c.particleCount = 1500; c.particleSize = 3.0f; c.particleGlow = 0.30f; c.particleOpacity = 0.48f;
            c.brightness = 0.54f; c.fluidOpacity = 0.86f; c.dyeIntensity = 0.48f;
            c.velocityDissipation = 0.988f; c.dyeDissipation = 0.974f; c.vorticity = 18f;
            c.buoyancy = 0.55f; c.turbulence = 0.35f; c.turbulenceScale = 1.7f;
            c.bloomIntensity = 0.28f; c.shadingEnabled = true; c.shadingStrength = 0.45f;
            c.autoMotion = false;
            list.add(new Preset("Aurora Silk", "Northern lights", c, null, false));
        }

        // 9. Cotton Candy
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF1B132C; c.bgColor2 = 0xFF321A42; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFFE582BA; c.fluidColor2 = 0xFF60BBE8; c.fluidColor3 = 0xFFE5C96E;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_NORMAL;
            c.particleColor = 0xFFE2E8F0; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.wallColor = 0xFFF9A8D4; c.particleShape = FluidConfig.PSHAPE_DIAMOND;
            c.particleCount = 1400; c.particleSize = 3.8f; c.particleGlow = 0.25f; c.particleOpacity = 0.52f;
            c.brightness = 0.65f; c.fluidOpacity = 0.82f; c.dyeIntensity = 0.52f;
            c.velocityDissipation = 0.984f; c.dyeDissipation = 0.974f;
            c.vorticity = 22f; c.diffusion = 0.20f; c.buoyancy = 0.10f;
            c.bloomIntensity = 0.16f; c.shadingEnabled = true; c.shadingStrength = 0.65f;
            c.autoMotion = false;
            list.add(new Preset("Cotton Candy", "Soft pastel mist", c, null, false));
        }

        // 10. Obsidian Gold
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF040404; c.bgColor2 = 0xFF120E07; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFFD9B200; c.fluidColor2 = 0xFFB45E06; c.fluidColor3 = 0xFFE6D296;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_ADDITIVE;
            c.particleColor = 0xFFE6C870; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.wallColor = 0xFFC5A032; c.particleShape = FluidConfig.PSHAPE_DIAMOND;
            c.particleCount = 1700; c.particleSize = 3.5f; c.particleGlow = 0.34f; c.particleOpacity = 0.52f;
            c.brightness = 0.52f; c.fluidOpacity = 0.86f; c.dyeIntensity = 0.48f;
            c.velocityDissipation = 0.980f; c.dyeDissipation = 0.972f; c.vorticity = 28f;
            c.buoyancy = 0.12f; c.turbulence = 0.24f; c.bloomIntensity = 0.25f;
            c.shadingEnabled = true; c.shadingStrength = 1.15f; c.edgeContrast = 1.25f;
            c.autoMotion = false;
            list.add(new Preset("Obsidian Gold", "Luxury shimmer", c, null, false));
        }

        // 11. Stardust (Pure Particles Only!)
        {
            FluidConfig c = new FluidConfig();
            c.simMode = FluidConfig.SIM_PARTICLES_ONLY;
            c.bgColor = 0xFF03040A; c.bgColor2 = 0xFF0C1026; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF38BDF8; c.fluidColor2 = 0xFFC084FC; c.fluidColor3 = 0xFFF472B6;
            c.particleColor = 0xFF7DD3FC; c.particleColorMode = FluidConfig.PCOLOR_VELOCITY;
            c.particleShape = FluidConfig.PSHAPE_STAR;
            c.particleCount = 3200; c.particleSize = 4.2f; c.particleGlow = 0.45f;
            c.particleOpacity = 0.72f; c.particleBrightness = 0.72f; c.particleTrail = 0.65f;
            c.particleBounce = 0.78f; c.particleDrag = 0.978f; c.particleTouchForce = 6.0f;
            c.wallColor = 0xFF60A5FA; c.wallStyle = FluidConfig.WALL_STYLE_NEON;
            c.bloomIntensity = 0.15f; c.autoMotion = false;
            list.add(new Preset("Stardust", "Pure particles", c, null, false));
        }

        // 12. Midnight Zen (Ultra-calm timer backdrop)
        {
            FluidConfig c = new FluidConfig();
            c.simMode = FluidConfig.SIM_HYBRID;
            c.bgColor = 0xFF020408; c.bgColor2 = 0xFF07111F; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF1E6091; c.fluidColor2 = 0xFF168AAD; c.fluidColor3 = 0xFF52B69A;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_ADDITIVE;
            c.particleColor = 0xFF99E2B4; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.particleShape = FluidConfig.PSHAPE_DOT; c.particleCount = 900; c.particleSize = 2.8f;
            c.particleGlow = 0.28f; c.particleOpacity = 0.40f; c.particleBrightness = 0.55f;
            c.brightness = 0.40f; c.fluidOpacity = 0.65f; c.dyeIntensity = 0.35f;
            c.velocityDissipation = 0.990f; c.dyeDissipation = 0.978f; c.vorticity = 14f;
            c.buoyancy = 0.10f; c.turbulence = 0.22f; c.bloomIntensity = 0.14f;
            c.shadingEnabled = true; c.shadingStrength = 0.50f;
            c.autoMotion = true; c.autoMotionIntensity = 0.35f; c.autoMotionSpeed = 0.45f;
            list.add(new Preset("Midnight Zen", "Calm focus flow", c, null, false));
        }

        // 13. Matcha Mist (Tea ceremony zen)
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF0B110D; c.bgColor2 = 0xFF152019; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF5B8C5A; c.fluidColor2 = 0xFF9EB58F; c.fluidColor3 = 0xFFD9DCCB;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_SCREEN;
            c.particleColor = 0xFFE3EAD7; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.wallColor = 0xFF6B7F6E; c.particleShape = FluidConfig.PSHAPE_DOT;
            c.particleCount = 1100; c.particleSize = 2.6f; c.particleGlow = 0.18f; c.particleOpacity = 0.38f;
            c.brightness = 0.48f; c.fluidOpacity = 0.72f; c.dyeIntensity = 0.40f;
            c.velocityDissipation = 0.986f; c.dyeDissipation = 0.982f; c.vorticity = 12f;
            c.diffusion = 0.26f; c.buoyancy = 0.08f; c.turbulence = 0.16f;
            c.bloomIntensity = 0.08f; c.shadingEnabled = true; c.shadingStrength = 0.45f;
            list.add(new Preset("Matcha Mist", "Calm botanical tea", c, null, false));
        }

        // 14. Kyoto Rain (Moody lantern reflection)
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF090C11; c.bgColor2 = 0xFF171C24; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF4F6D7A; c.fluidColor2 = 0xFF9E5A51; c.fluidColor3 = 0xFFD6B98C;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_SCREEN;
            c.particleColor = 0xFFB8CAD4; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.wallColor = 0xFF8C9AA3; c.particleShape = FluidConfig.PSHAPE_STREAK;
            c.particleCount = 1500; c.particleSize = 3.2f; c.particleGlow = 0.22f; c.particleOpacity = 0.46f;
            c.particleGravity = 0.26f; c.funRain = true;
            c.brightness = 0.48f; c.fluidOpacity = 0.78f; c.dyeIntensity = 0.42f;
            c.velocityDissipation = 0.982f; c.dyeDissipation = 0.974f; c.vorticity = 18f;
            c.bloomIntensity = 0.14f; c.shadingEnabled = true; c.shadingStrength = 0.75f;
            list.add(new Preset("Kyoto Rain", "Soft lantern drops", c, null, false));
        }

        // 15. Washi Ink (Minimalist warm paper sumi-e)
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFFF0EAE0; c.bgColor2 = 0xFFE3DACB; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF1F2329; c.fluidColor2 = 0xFF4A4742; c.fluidColor3 = 0xFF9D4B3B;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_NORMAL;
            c.particleColor = 0xFF2B2E33; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.wallColor = 0xFF3F3D39; c.fieldColor = 0xFF1C1C1E;
            c.particleShape = FluidConfig.PSHAPE_DOT; c.particleCount = 900; c.particleSize = 2.2f;
            c.particleGlow = 0.0f; c.particleOpacity = 0.34f; c.particleBrightness = 0.70f;
            c.brightness = 0.85f; c.fluidOpacity = 0.82f; c.dyeIntensity = 0.56f;
            c.velocityDissipation = 0.976f; c.dyeDissipation = 0.986f; c.vorticity = 14f;
            c.diffusion = 0.32f; c.buoyancy = -0.05f; c.turbulence = 0.12f;
            c.bloomIntensity = 0.0f; c.shadingEnabled = true; c.shadingStrength = 0.35f;
            list.add(new Preset("Washi Ink", "Paper sumi-e", c, null, false));
        }

        // 16. Moonlit Pond (Silvery slate serenity)
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF070A10; c.bgColor2 = 0xFF141C2B; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF6B7F9E; c.fluidColor2 = 0xFF9FB4CC; c.fluidColor3 = 0xFFE6E3D8;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_SCREEN;
            c.particleColor = 0xFFEFECE4; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.particleShape = FluidConfig.PSHAPE_BUBBLE; c.particleCount = 1200; c.particleSize = 4.0f;
            c.particleGlow = 0.24f; c.particleOpacity = 0.42f;
            c.brightness = 0.44f; c.fluidOpacity = 0.72f; c.dyeIntensity = 0.36f;
            c.velocityDissipation = 0.991f; c.dyeDissipation = 0.978f; c.vorticity = 13f;
            c.turbulence = 0.18f; c.bloomIntensity = 0.16f;
            c.shadingEnabled = true; c.shadingStrength = 0.80f;
            c.autoMotion = true; c.autoMotionIntensity = 0.28f; c.autoMotionSpeed = 0.35f;
            list.add(new Preset("Moonlit Pond", "Quiet silver water", c, null, false));
        }

        // 17. Terracotta Dusk (Desert sunset clay)
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF140B0A; c.bgColor2 = 0xFF281612; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFFC26A54; c.fluidColor2 = 0xFFD99B66; c.fluidColor3 = 0xFF7D5A68;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_SCREEN;
            c.particleColor = 0xFFF2D4B6; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.wallColor = 0xFFC78F7D; c.particleShape = FluidConfig.PSHAPE_DOT;
            c.particleCount = 1400; c.particleSize = 3.0f; c.particleGlow = 0.28f; c.particleOpacity = 0.48f;
            c.brightness = 0.56f; c.fluidOpacity = 0.84f; c.dyeIntensity = 0.48f;
            c.velocityDissipation = 0.978f; c.dyeDissipation = 0.976f; c.vorticity = 20f;
            c.buoyancy = 0.24f; c.turbulence = 0.24f; c.bloomIntensity = 0.18f;
            c.shadingEnabled = true; c.shadingStrength = 0.85f;
            list.add(new Preset("Terracotta Dusk", "Warm desert clay", c, null, false));
        }

        // 18. Amber Honey (Thick liquid silk)
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF0E0803; c.bgColor2 = 0xFF231405; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFFCC7A12; c.fluidColor2 = 0xFFF0B43C; c.fluidColor3 = 0xFF8C4A08;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_ADDITIVE;
            c.particleColor = 0xFFFBE09B; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.particleShape = FluidConfig.PSHAPE_BUBBLE; c.particleCount = 1000; c.particleSize = 4.6f;
            c.particleGlow = 0.30f; c.particleOpacity = 0.46f;
            c.brightness = 0.50f; c.fluidOpacity = 0.86f; c.dyeIntensity = 0.50f;
            c.velocityDissipation = 0.942f; c.dyeDissipation = 0.985f; c.vorticity = 10f;
            c.diffusion = 0.18f; c.gravityY = -0.14f; c.buoyancy = -0.12f; c.turbulence = 0.14f;
            c.bloomIntensity = 0.20f; c.shadingEnabled = true; c.shadingStrength = 1.45f;
            c.edgeContrast = 1.32f; c.brushRadius = 0.012f;
            list.add(new Preset("Amber Honey", "Slow golden syrup", c, null, false));
        }

        // 19. Saffron Silk (Luminous spice drift)
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF12060B; c.bgColor2 = 0xFF2A0C16; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFFEA580C; c.fluidColor2 = 0xFFE11D48; c.fluidColor3 = 0xFFFACC15;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_ADDITIVE;
            c.particleColor = 0xFFFDE68A; c.particleColorMode = FluidConfig.PCOLOR_FLUID;
            c.particleShape = FluidConfig.PSHAPE_STREAK; c.particleCount = 1800; c.particleSize = 3.2f;
            c.particleGlow = 0.36f; c.particleOpacity = 0.54f;
            c.brightness = 0.52f; c.fluidOpacity = 0.86f; c.dyeIntensity = 0.48f;
            c.velocityDissipation = 0.986f; c.dyeDissipation = 0.972f; c.vorticity = 34f;
            c.turbulence = 0.30f; c.bloomIntensity = 0.28f;
            c.shadingEnabled = true; c.shadingStrength = 0.65f;
            list.add(new Preset("Saffron Silk", "Crimson marigold", c, null, false));
        }

        // 20. Ember & Ash (Smoldering hearth)
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF0A0807; c.bgColor2 = 0xFF19120E; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF78716C; c.fluidColor2 = 0xFFDC4C18; c.fluidColor3 = 0xFFF59E0B;
            c.fluidColorMode = FluidConfig.COLOR_SPEED; c.blendMode = FluidConfig.BLEND_SCREEN;
            c.particleColor = 0xFFFB923C; c.particleColorMode = FluidConfig.PCOLOR_VELOCITY;
            c.particleShape = FluidConfig.PSHAPE_DIAMOND; c.particleCount = 1900; c.particleSize = 2.8f;
            c.particleGlow = 0.44f; c.particleOpacity = 0.58f; c.particleGravity = -0.22f;
            c.brightness = 0.48f; c.fluidOpacity = 0.80f; c.dyeIntensity = 0.42f;
            c.velocityDissipation = 0.974f; c.dyeDissipation = 0.964f; c.vorticity = 30f;
            c.buoyancy = 0.88f; c.turbulence = 0.52f; c.bloomIntensity = 0.26f;
            c.shadingEnabled = false;
            list.add(new Preset("Ember & Ash", "Rising hearth sparks", c, null, false));
        }

        // 21. Arctic Drift (Glacial frost blue)
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF060E14; c.bgColor2 = 0xFF102430; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF7DD3FC; c.fluidColor2 = 0xFFBAE6FD; c.fluidColor3 = 0xFF38BDF8;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_SCREEN;
            c.particleColor = 0xFFF0F9FF; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.particleShape = FluidConfig.PSHAPE_DIAMOND; c.particleCount = 1800; c.particleSize = 3.0f;
            c.particleGlow = 0.30f; c.particleOpacity = 0.50f;
            c.brightness = 0.50f; c.fluidOpacity = 0.78f; c.dyeIntensity = 0.40f;
            c.velocityDissipation = 0.988f; c.dyeDissipation = 0.976f; c.vorticity = 20f;
            c.buoyancy = -0.06f; c.turbulence = 0.26f; c.bloomIntensity = 0.20f;
            c.shadingEnabled = true; c.shadingStrength = 0.90f;
            list.add(new Preset("Arctic Drift", "Glacial crystal", c, null, false));
        }

        // 22. Emerald Canopy (Sunlight through moss)
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF030B08; c.bgColor2 = 0xFF092118; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF059669; c.fluidColor2 = 0xFF34D399; c.fluidColor3 = 0xFFBEF264;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_ADDITIVE;
            c.particleColor = 0xFFECFCCB; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.particleShape = FluidConfig.PSHAPE_DOT; c.particleCount = 1600; c.particleSize = 3.0f;
            c.particleGlow = 0.34f; c.particleOpacity = 0.48f;
            c.brightness = 0.48f; c.fluidOpacity = 0.80f; c.dyeIntensity = 0.44f;
            c.velocityDissipation = 0.985f; c.dyeDissipation = 0.972f; c.vorticity = 22f;
            c.buoyancy = 0.30f; c.turbulence = 0.28f; c.bloomIntensity = 0.20f;
            c.shadingEnabled = true; c.shadingStrength = 0.72f;
            list.add(new Preset("Emerald Canopy", "Forest sunbeams", c, null, false));
        }

        // 23. Nebula Veil (Deep space orchid & teal)
        {
            FluidConfig c = new FluidConfig();
            c.bgColor = 0xFF05020C; c.bgColor2 = 0xFF140928; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF6366F1; c.fluidColor2 = 0xFFD946EF; c.fluidColor3 = 0xFF2DD4BF;
            c.fluidColorMode = FluidConfig.COLOR_TRI; c.blendMode = FluidConfig.BLEND_ADDITIVE;
            c.particleColor = 0xFFE9D5FF; c.particleColorMode = FluidConfig.PCOLOR_FLUID;
            c.particleShape = FluidConfig.PSHAPE_STAR; c.particleCount = 2400; c.particleSize = 3.4f;
            c.particleGlow = 0.42f; c.particleOpacity = 0.56f;
            c.brightness = 0.50f; c.fluidOpacity = 0.86f; c.dyeIntensity = 0.46f;
            c.velocityDissipation = 0.990f; c.dyeDissipation = 0.974f; c.vorticity = 26f;
            c.turbulence = 0.36f; c.turbulenceScale = 1.9f; c.bloomIntensity = 0.32f;
            c.shadingEnabled = false;
            list.add(new Preset("Nebula Veil", "Deep space dust", c, null, false));
        }

        // 24. Firefly Meadow (Pure Particles — warm drifting fireflies)
        {
            FluidConfig c = new FluidConfig();
            c.simMode = FluidConfig.SIM_PARTICLES_ONLY;
            c.bgColor = 0xFF040806; c.bgColor2 = 0xFF0C1810; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFF84CC16; c.fluidColor2 = 0xFFFACC15; c.fluidColor3 = 0xFF34D399;
            c.particleColor = 0xFFFEF08A; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.particleShape = FluidConfig.PSHAPE_DOT;
            c.particleCount = 1400; c.particleSize = 4.6f; c.particleGlow = 0.72f;
            c.particleOpacity = 0.76f; c.particleBrightness = 0.82f; c.particleTrail = 0.48f;
            c.particleBounce = 0.68f; c.particleDrag = 0.985f; c.particleTouchForce = 3.6f;
            c.particleGravity = -0.05f;
            c.bloomIntensity = 0.10f; c.autoMotion = false;
            list.add(new Preset("Firefly Meadow", "Pure warm glow", c, null, false));
        }

        // 25. Snowglobe (Pure Particles — soft falling winter flakes)
        {
            FluidConfig c = new FluidConfig();
            c.simMode = FluidConfig.SIM_PARTICLES_ONLY;
            c.bgColor = 0xFF0A1220; c.bgColor2 = 0xFF1A2A40; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFFCBD5E1; c.fluidColor2 = 0xFFE2E8F0; c.fluidColor3 = 0xFF93C5FD;
            c.particleColor = 0xFFF8FAFC; c.particleColorMode = FluidConfig.PCOLOR_OBJECT;
            c.particleShape = FluidConfig.PSHAPE_DOT;
            c.particleCount = 2200; c.particleSize = 3.4f; c.particleGlow = 0.36f;
            c.particleOpacity = 0.72f; c.particleBrightness = 0.78f; c.particleTrail = 0.30f;
            c.particleBounce = 0.32f; c.particleDrag = 0.972f; c.particleTouchForce = 5.2f;
            c.particleGravity = 0.24f; c.funRain = true;
            c.bloomIntensity = 0.08f; c.autoMotion = false;
            list.add(new Preset("Snowglobe", "Pure drifting snow", c, null, false));
        }

        // 26. Origami Confetti (Pure Particles — buoyant triangular shards)
        {
            FluidConfig c = new FluidConfig();
            c.simMode = FluidConfig.SIM_PARTICLES_ONLY;
            c.bgColor = 0xFF0E0D12; c.bgColor2 = 0xFF1B1922; c.bgGradientEnabled = true;
            c.fluidColor1 = 0xFFD8A29A; c.fluidColor2 = 0xFF8BA7B5; c.fluidColor3 = 0xFFC9B6A2;
            c.particleColor = 0xFFE8E4DA; c.particleColorMode = FluidConfig.PCOLOR_FLUID;
            c.particleShape = FluidConfig.PSHAPE_TRIANGLE;
            c.particleCount = 1900; c.particleSize = 5.0f; c.particleGlow = 0.14f;
            c.particleOpacity = 0.80f; c.particleBrightness = 0.85f; c.particleTrail = 0.18f;
            c.particleBounce = 0.82f; c.particleDrag = 0.968f; c.particleTouchForce = 6.8f;
            c.funFireworks = true;
            c.bloomIntensity = 0.0f; c.autoMotion = false;
            list.add(new Preset("Origami Shards", "Pure tactile shapes", c, null, false));
        }

        return list;
    }

    public static void saveActiveState(Context ctx, FluidConfig config, List<FieldObject> fields) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        JSONArray arr = new JSONArray();
        if (fields != null) {
            for (FieldObject f : fields) {
                arr.put(f.toJson());
            }
        }
        long ver = prefs.getLong(KEY_CONFIG_VERSION, 0L) + 1L;
        prefs.edit()
                .putString(KEY_ACTIVE_CONFIG, config.toJson().toString())
                .putString(KEY_ACTIVE_FIELDS, arr.toString())
                .putLong(KEY_CONFIG_VERSION, ver)
                .putInt(KEY_SCHEMA_VERSION, SCHEMA_VERSION)
                .apply();
    }

    public static FluidConfig loadActiveConfig(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int schema = prefs.getInt(KEY_SCHEMA_VERSION, 1);
        String raw = prefs.getString(KEY_ACTIVE_CONFIG, null);
        if (raw == null || schema < SCHEMA_VERSION) {
            FluidConfig def = getBuiltInPresets().get(0).config.copy();
            saveActiveState(ctx, def, loadActiveFields(ctx));
            return def;
        }
        try {
            return FluidConfig.fromJson(new JSONObject(raw));
        } catch (JSONException e) {
            return getBuiltInPresets().get(0).config.copy();
        }
    }

    public static List<FieldObject> loadActiveFields(Context ctx) {
        List<FieldObject> list = new ArrayList<>();
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_ACTIVE_FIELDS, null);
        if (raw == null) return list;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                list.add(FieldObject.fromJson(arr.getJSONObject(i)));
            }
        } catch (JSONException ignored) {}
        return list;
    }

    public static List<Preset> loadCustomPresets(Context ctx) {
        List<Preset> list = new ArrayList<>();
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_CUSTOM_PRESETS, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String name = o.optString("name", "Custom " + (i + 1));
                FluidConfig cfg = FluidConfig.fromJson(o.optJSONObject("config"));
                List<FieldObject> fields = new ArrayList<>();
                JSONArray farr = o.optJSONArray("fields");
                if (farr != null) {
                    for (int j = 0; j < farr.length(); j++) {
                        fields.add(FieldObject.fromJson(farr.getJSONObject(j)));
                    }
                }
                list.add(new Preset(name, "Custom preset", cfg, fields, true));
            }
        } catch (JSONException ignored) {}
        return list;
    }

    public static void saveCustomPreset(Context ctx, String name, FluidConfig config, List<FieldObject> fields) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        JSONArray arr;
        try {
            arr = new JSONArray(prefs.getString(KEY_CUSTOM_PRESETS, "[]"));
        } catch (JSONException e) {
            arr = new JSONArray();
        }
        // Replace if same name exists
        JSONArray out = new JSONArray();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject existing = arr.optJSONObject(i);
            if (existing != null && !existing.optString("name").equalsIgnoreCase(name)) {
                out.put(existing);
            }
        }
        try {
            JSONObject o = new JSONObject();
            o.put("name", name);
            o.put("config", config.toJson());
            JSONArray farr = new JSONArray();
            if (fields != null) {
                for (FieldObject f : fields) farr.put(f.toJson());
            }
            o.put("fields", farr);
            out.put(o);
        } catch (JSONException ignored) {}
        prefs.edit().putString(KEY_CUSTOM_PRESETS, out.toString()).apply();
    }

    public static void deleteCustomPreset(Context ctx, String name) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_CUSTOM_PRESETS, "[]"));
            JSONArray out = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject existing = arr.optJSONObject(i);
                if (existing != null && !existing.optString("name").equalsIgnoreCase(name)) {
                    out.put(existing);
                }
            }
            prefs.edit().putString(KEY_CUSTOM_PRESETS, out.toString()).apply();
        } catch (JSONException ignored) {}
    }
}
