# Fluidworks

A calm, touch-sensitive fluid motion and particle simulation app for **Android** (Java + OpenGL ES 3.0 + Live Wallpaper) with an offline **iOS / Web PWA** companion.

> Formerly **Fluidia** (`Fluids`). Android package ID (`com.fluidmotion.app`) and preference keys remain stable so existing installs upgrade seamlessly in place.

## What's New in v3.0.0

- **Rebranded to Fluidworks** across Android, Live Wallpaper, iOS/Web PWA, screenshots, and preset exports.
- **Music-Reactive Waveform Mode (v2.9–v3.0):**
  - Live 64-sample waveform capture from **Spotify / System Output (`Visualizer(0)`)** with automatic **Microphone** fallback on Android, and `getByteTimeDomainData` Mic capture on iOS/Web.
  - **5 Waveform Styles:** `Ribbon`, `Circle`, `Mirror`, `Spectrum` (32 dancing columns), and `Drift` (classic).
  - **Fluid Wave Currents:** Fluid billows, sweeps, and ripples continuously along active wave crests and beats — even with *Auto-Motion* off.
  - Dedicated `Waveform Lock` and `Fluid Wave React` sliders (plus Live Wallpaper reactivity).
- **Horological Zen Timer (v2.8):** 6 dial styles (`Ticks`, `Ring`, `Dots`, `Arc`, `Compass`, `Orbit`), optional `Glass Control Dock`, `Arc Gradient Shimmer`, finish-time / percent sub-readout, `Time Text Size` slider, 9 ambience chips, and custom breath cadence.
- **26 Creative Built-In Presets:** Including *Matcha Mist*, *Kyoto Rain*, *Washi Ink*, *Moonlit Pond*, *Terracotta Dusk*, *Amber Honey*, *Saffron Silk*, *Ember & Ash*, *Arctic Drift*, *Emerald Canopy*, *Nebula Veil*, *Firefly Meadow*, *Snowglobe*, and *Origami Shards*, with mood category filters and **Surprise Me!**.
- **Deep Customization:** 7 UI surfaces (`Charcoal`, `Obsidian`, `Midnight`, `Frosted`, `Paper`, `Dusk`, `Forest`), 12 curated accents + custom color picker, 6 Home stone styles (`Glass`, `Outline`, `Minimal`, `Frosted`, `Solid`, `Soft`), Poetic Home labels, Palette Harmonies, Brightness Moods, Fluid Feel Presets, Particle Formations, Creative Object Formations (`Sample`, `Orbit`, `Fountain`, `Spiral`), and JSON preset export/import.

## Features

- **Dual-Mode Engine:** Switch between **Fluid Only**, **Particles Only**, and **Fluid + Particles (Hybrid)**.
- **Touch & Multi-Touch Physics:** Particles spawn right under your finger on tap/drag and follow swipe velocity. Supports `Swirl`, `Dye`, `Pull`, `Push`, `Spin`, `Wall`, `Erase`, and `Place` modes.
- **CPU/VBO Particle Engine:** Up to 6,000 particles (`Dot`, `Streak`, `Bubble`, `Diamond`, `Star`, `Triangle`) with curl-noise drift, wall/text bounce, symmetry mirrors (`X`, `Y`, `Quad`, `6x Kaleido`), and automatic fallback from `GL_RGBA16F` to `GL_RGBA8` to VBO-only particles.
- **Walls & Field Objects:** Draw freehand walls, lines, circles, rectangles, custom text obstacles, or a pinball arena. Place up to 16 field objects (Emitter, Fan, Vortex CW/CCW, Attractor, Repulsor, Black Hole).
- **Android Live Wallpaper:** Interactive live wallpaper sharing your active preset, with multi-touch particle spawning, music reactivity, and tilt/shake support.

## Controls

- **Tune menu:** Tap **Tune** to open the 8-tab sheet (`Looks`, `Color`, `Depth`, `Fluid`, `Particles`, `Objects`, `Style`, `More`). Swipe down on the handle, tap the handle, tap **Done**, tap outside the sheet, or press **Back** to close.
- **Zen / Hide UI:** Tap **Hide** in the top bar. Double-tap anywhere or tap the **UI** dot in the top-right to restore controls.

## Build (Android)

Requires JDK 17+ and Android SDK Build-Tools `35.0.0` + Platform `android-35` (no Gradle wrapper required):

```bash
cd FluidMotionApp
# Optional: set ANDROID_HOME if your SDK is not at /opt/android-sdk
bash build_apk.sh
```

Debug GL / shader / FBO logs on a connected device:

```bash
adb logcat -s FluidiaGL FluidiaAudio
```

## iOS / Web PWA

Host `Fluidworks-iOS-Web/` on any `https://` static host (e.g. GitHub Pages or Netlify Drop), open it in Safari, and tap **Share → Add to Home Screen** for offline use.

> Note: The Android edition uses OpenGL ES 3.0 Navier-Stokes fluid shaders; the Web/iOS edition uses a lightweight 2D canvas approximation while sharing the same UI layout, presets, waveform mode, and color system.
