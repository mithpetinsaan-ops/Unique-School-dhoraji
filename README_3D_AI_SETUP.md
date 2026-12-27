# 🎬 GSEB Gujarati AI 3D Learning — Architecture, Honest Limitations & Build Setup

This guide explains how **AI 3D Learning** is integrated into the existing Sarthi GSEB Learning App (`Std 1–12`), what runs **100% natively on Android**, and how to connect optional **free desktop tools (Ollama + Blender + FFmpeg)** over LAN/localhost.

---

## 1. Honest Software & Hardware Reality

- **Android APK Standalone Mode (Works 100% on-device with no PC required):**
  - **Syllabus Grounding:** Reads verified Std 1–12 textbook topics & formula notes from `StudyRepository` and `GujaratiStudyMaterialRepository`. Never invents fake chapter facts.
  - **3D Cartoon Teachers & Concept Models:** `Stage3DRenderer` + `Chapter3DObjectRenderer` draw full-body **Boy Teacher (`સર`)** and **Girl Teacher (`મેડમ`)** (eye blinking, walking, hand gestures, pointing, facial expressions, lip-sync) alongside 13 depth-sorted 3D educational concepts (Atom, Cell, Human Heart, Photosynthesis Plant, Electric Circuit, Optics Prism, Pythagoras Proof, 3D Geometry Solids, Algebra Parabola Graph, Earth Globe, Mountain/River Water Cycle, Heritage Monument, Smart Book).
  - **Free Local Gujarati Voice:** `GujaratiTtsController` uses Android's built-in `TextToSpeech` (`gu-IN` with `hi-IN` fallback and Boy/Girl pitch profiles). *(Requires the device/emulator to have Google Speech Services Gujarati voice pack for spoken audio; otherwise silent classroom ambient chimes are still synthesized.)*
  - **MP4 Video Export & Media3 Playback:** `Ai3dVideoExporter` encodes real `.mp4` (`H.264 YUV420Flexible + AAC audio`) using Android's hardware `MediaCodec` + `MediaMuxer`, caches metadata + file paths in **Room (`ai_3d_lessons`)**, and plays back via **AndroidX Media3 (`ExoPlayer` + `PlayerView`)**.

- **Desktop Tools Limitation (Why Blender / Ollama / FFmpeg cannot run directly inside an Android APK):**
  - Desktop `Ollama` (multi-GB LLM weights), `Blender` (x86_64/ARM64 desktop 3D suite), and GPL `FFmpeg` desktop binaries cannot be embedded inside a standard Play-compatible Android APK.
  - Therefore, inside **AI 3D Learning → Settings (`Tune` icon)**, the app optionally accepts:
    1. **Local Ollama URL** (e.g. `http://10.0.2.2:11434` on emulator, `http://<PC-IP>:11434` on real phone) for free local script generation (`gemma3:4b`).
    2. **Companion Blender + FFmpeg Render Server URL** (e.g. `http://10.0.2.2:8765`) running `tools/gseb_3d_companion_server.py` on a PC.

---

## 2. Optional Free PC Setup (Ollama + Blender + FFmpeg)

1. Install **Ollama** (`https://ollama.com`) and pull a free model:
   ```bash
   ollama pull gemma3:4b
   OLLAMA_HOST=0.0.0.0 ollama serve
   ```
2. Install **Blender** (`>= 3.6`) and **FFmpeg** on your PC and make sure `blender` and `ffmpeg` are on your `PATH`.
3. Install Python dependency and start the companion server included in this repository:
   ```bash
   pip install requests gtts
   python3 tools/gseb_3d_companion_server.py --port 8765
   ```
4. In the Android app:
   - Open **🎬 AI 3D Learning** → tap the top-right **Tune (`⚙️`)** icon.
   - Enter `http://10.0.2.2:11434` (or your LAN PC IP) for Ollama and/or `http://10.0.2.2:8765` for the Blender+FFmpeg Companion Server.

---

## 3. Building & Testing the Android App

- **Build APK:**
  ```bash
  ./gradlew :app:assembleDebug
  ```
- **Run Unit Tests:**
  ```bash
  ./gradlew :app:testDebugUnitTest --tests com.example.Ai3dLearningUnitTest
  ```
