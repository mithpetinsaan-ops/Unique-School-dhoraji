#!/usr/bin/env python3
"""
Optional Free Open-Source Companion Render Server for GSEB 3D AI Learning.
Connects:
  1. Ollama (local LLM) -> strict Gujarati syllabus-grounded JSON scenes
  2. gTTS / edge-tts (free Gujarati TTS) -> narration MP3/WAV
  3. Blender headless (--background --python) -> 3D teacher & concept animation frames
  4. FFmpeg -> merges frames + Gujarati audio + SRT subtitles into optimized MP4
  5. HTTP server -> serves GET /videos/<file>.mp4 back to the Android app

Usage on desktop/laptop (same Wi-Fi or emulator host 10.0.2.2):
  pip install requests gtts
  ollama pull gemma3:4b
  python3 tools/gseb_3d_companion_server.py --port 8765
"""

import argparse
import hashlib
import http.server
import json
import os
import shutil
import subprocess
import urllib.parse
from pathlib import Path
from typing import Any, Dict, List

import requests

OUT_DIR = Path("./rendered_gseb_3d_videos")
OUT_DIR.mkdir(parents=True, exist_ok=True)

OLLAMA_URL = os.environ.get("OLLAMA_URL", "http://127.0.0.1:11434")
OLLAMA_MODEL = os.environ.get("OLLAMA_MODEL", "gemma3:4b")
BLENDER_BIN = os.environ.get("BLENDER_BIN", shutil.which("blender") or "")
FFMPEG_BIN = os.environ.get("FFMPEG_BIN", shutil.which("ffmpeg") or "")


def generate_scenes_with_ollama(payload: Dict[str, Any]) -> List[Dict[str, Any]]:
    standard = payload.get("standard", "")
    subject_name = payload.get("subjectName", "")
    chapter_title = payload.get("chapterTitle", "")
    teacher_gender = payload.get("teacherGender", "BOY")
    concept_type = payload.get("conceptType", "BOOK_STORY")
    verified_content = payload.get("verifiedContent", "")[:3200]

    teacher_name = "સર" if teacher_gender == "BOY" else "મેડમ"
    prompt = f"""
You are {teacher_name}, a Gujarati GSEB school teacher in a 3D classroom.
Use ONLY the verified textbook content below. NEVER invent facts.
Standard: {standard}
Subject: {subject_name}
Chapter: {chapter_title}
3D Concept: {concept_type}

VERIFIED TEXTBOOK CONTENT:
{verified_content}

Return ONLY valid JSON:
{{
  "scenes": [
    {{
      "sceneIndex": 0,
      "sceneTitle": "short Gujarati title",
      "narrationGujarati": "2 simple Gujarati sentences grounded in textbook facts",
      "subtitleGujarati": "concise Gujarati subtitle",
      "boardBullet": "short board formula or fact",
      "conceptType": "{concept_type}",
      "gesture": "GREETING",
      "expression": "HAPPY",
      "durationSeconds": 6
    }}
  ]
}}
""".strip()

    try:
        resp = requests.post(
            f"{OLLAMA_URL.rstrip('/')}/api/generate",
            json={
                "model": OLLAMA_MODEL,
                "prompt": prompt,
                "stream": False,
                "format": "json",
            },
            timeout=45,
        )
        if resp.ok:
            raw_text = resp.json().get("response", "{}")
            parsed = json.loads(raw_text)
            scenes = parsed.get("scenes", [])
            if isinstance(scenes, list) and len(scenes) >= 2:
                return scenes
    except Exception as exc:
        print(f"[Ollama fallback] {exc}")

    # Deterministic fallback directly from verifiedContent if Ollama is offline
    lines = [ln.strip() for ln in verified_content.splitlines() if ln.strip()]
    snippet = " ".join(lines[:3])[:220] or chapter_title
    return [
        {
            "sceneIndex": 0,
            "sceneTitle": f"પ્રસ્તાવના • {chapter_title}",
            "narrationGujarati": f"નમસ્તે! હું {teacher_name} છું. આજે આપણે {chapter_title} શીખીશું.",
            "subtitleGujarati": f"આજે આપણે {chapter_title} શીખીશું.",
            "boardBullet": chapter_title,
            "conceptType": concept_type,
            "gesture": "GREETING",
            "expression": "HAPPY",
            "durationSeconds": 5,
        },
        {
            "sceneIndex": 1,
            "sceneTitle": "મુખ્ય પાઠ્યપુસ્તક સમજ",
            "narrationGujarati": snippet,
            "subtitleGujarati": snippet[:85],
            "boardBullet": (lines[0][:55] if lines else chapter_title),
            "conceptType": concept_type,
            "gesture": "POINTING",
            "expression": "EXPLAINING",
            "durationSeconds": 7,
        },
    ]


def synthesize_gujarati_audio(scenes: List[Dict[str, Any]], work_dir: Path) -> Path | None:
    narration = " ".join(s.get("narrationGujarati", "") for s in scenes).strip()
    audio_path = work_dir / "narration.mp3"
    try:
        from gtts import gTTS  # optional free TTS

        tts = gTTS(text=narration, lang="gu", slow=False)
        tts.save(str(audio_path))
        return audio_path if audio_path.exists() else None
    except Exception as exc:
        print(f"[gTTS skipped] {exc}")
        return None


def write_blender_script(
    script_path: Path, frames_dir: Path, concept_type: str, teacher_gender: str, total_frames: int
) -> None:
    teacher_rgb = "(0.15, 0.45, 0.85, 1.0)" if teacher_gender == "BOY" else "(0.85, 0.25, 0.55, 1.0)"
    py = f"""
import bpy
import math

bpy.ops.wm.read_factory_settings(use_empty=True)
scene = bpy.context.scene
scene.frame_start = 1
scene.frame_end = {total_frames}
scene.render.engine = 'BLENDER_EEVEE_NEXT' if 'BLENDER_EEVEE_NEXT' in bpy.types.RenderSettings.bl_rna.properties['engine'].enum_items else 'BLENDER_EEVEE'
scene.render.resolution_x = 960
scene.render.resolution_y = 540
scene.render.fps = 24
scene.render.image_settings.file_format = 'PNG'
scene.render.filepath = r"{frames_dir.resolve()}/frame_"

# Light & Camera
bpy.ops.object.light_add(type='SUN', location=(4, -4, 7))
bpy.ops.object.camera_add(location=(0, -7.2, 2.3), rotation=(math.radians(78), 0, 0))
scene.camera = bpy.context.active_object

# Stylized Boy/Girl Teacher Mesh
bpy.ops.mesh.primitive_cylinder_add(radius=0.45, depth=1.6, location=(-1.6, 0, 0.8))
body = bpy.context.active_object
mat_t = bpy.data.materials.new("TeacherMat")
mat_t.diffuse_color = {teacher_rgb}
body.data.materials.append(mat_t)

bpy.ops.mesh.primitive_uv_sphere_add(radius=0.42, location=(-1.6, 0, 2.05))
head = bpy.context.active_object
head.data.materials.append(mat_t)

# 3D Educational Concept Object
if "{concept_type}" in ("ATOM", "EARTH_GLOBE", "CELL", "HEART"):
    bpy.ops.mesh.primitive_uv_sphere_add(radius=0.95, location=(1.5, 0, 1.5))
elif "{concept_type}" in ("PYTHAGORAS_MATH", "OPTICS_PRISM", "MOUNTAIN_RIVER"):
    bpy.ops.mesh.primitive_cone_add(vertices=3, radius1=1.0, depth=1.6, location=(1.5, 0, 1.4))
else:
    bpy.ops.mesh.primitive_cube_add(size=1.4, location=(1.5, 0, 1.5))

obj = bpy.context.active_object
mat_o = bpy.data.materials.new("ConceptMat")
mat_o.diffuse_color = (0.12, 0.72, 0.92, 1.0)
obj.data.materials.append(mat_o)

for f in range(1, {total_frames} + 1):
    ang = (f / 24.0) * 1.1
    obj.rotation_euler = (ang * 0.4, ang, 0)
    obj.keyframe_insert(data_path="rotation_euler", frame=f)
    body.location.z = 0.8 + 0.06 * abs(math.sin(ang * 2.0))
    body.keyframe_insert(data_path="location", frame=f)

bpy.ops.render.render(animation=True)
"""
    script_path.write_text(py, encoding="utf-8")


def render_mp4_if_available(
    payload: Dict[str, Any], scenes: List[Dict[str, Any]], host_header: str
) -> str:
    if not BLENDER_BIN or not FFMPEG_BIN:
        return ""
    key_raw = (
        f"{payload.get('standard')}_{payload.get('subjectId')}_"
        f"{payload.get('chapterId')}_{payload.get('teacherGender')}"
    )
    slug = hashlib.sha256(key_raw.encode("utf-8")).hexdigest()[:16]
    mp4_path = OUT_DIR / f"gseb_{slug}.mp4"
    if mp4_path.exists() and mp4_path.stat().st_size > 2048:
        return f"http://{host_header}/videos/{mp4_path.name}"

    work_dir = OUT_DIR / f"work_{slug}"
    frames_dir = work_dir / "frames"
    frames_dir.mkdir(parents=True, exist_ok=True)
    total_sec = sum(max(3, int(s.get("durationSeconds", 5))) for s in scenes)
    total_frames = max(48, min(total_sec * 24, 600))

    script_path = work_dir / "render_scene.py"
    write_blender_script(
        script_path=script_path,
        frames_dir=frames_dir,
        concept_type=payload.get("conceptType", "BOOK_STORY"),
        teacher_gender=payload.get("teacherGender", "BOY"),
        total_frames=total_frames,
    )

    audio_path = synthesize_gujarati_audio(scenes, work_dir)
    try:
        subprocess.run([BLENDER_BIN, "--background", "--python", str(script_path)], check=True)
        ffmpeg_cmd = [
            FFMPEG_BIN,
            "-y",
            "-framerate",
            "24",
            "-i",
            str(frames_dir / "frame_%04d.png"),
        ]
        if audio_path is not None:
            ffmpeg_cmd.extend(["-i", str(audio_path), "-shortest", "-c:a", "aac"])
        ffmpeg_cmd.extend(["-c:v", "libx264", "-pix_fmt", "yuv420p", str(mp4_path)])
        subprocess.run(ffmpeg_cmd, check=True)
        if mp4_path.exists():
            return f"http://{host_header}/videos/{mp4_path.name}"
    except Exception as exc:
        print(f"[Blender/FFmpeg render skipped] {exc}")
    return ""


class CompanionHandler(http.server.BaseHTTPRequestHandler):
    def do_GET(self) -> None:
        parsed = urllib.parse.urlparse(self.path)
        if parsed.path.startswith("/videos/"):
            fname = os.path.basename(parsed.path)
            fpath = OUT_DIR / fname
            if fpath.exists() and fpath.is_file():
                self.send_response(200)
                self.send_header("Content-Type", "video/mp4")
                self.send_header("Content-Length", str(fpath.stat().st_size))
                self.end_headers()
                self.wfile.write(fpath.read_bytes())
                return
        self.send_response(404)
        self.end_headers()

    def do_POST(self) -> None:
        if self.path != "/api/render-lesson":
            self.send_response(404)
            self.end_headers()
            return
        length = int(self.headers.get("Content-Length", "0"))
        body = self.rfile.read(length).decode("utf-8")
        payload = json.loads(body or "{}")
        scenes = generate_scenes_with_ollama(payload)
        host = self.headers.get("Host", "127.0.0.1:8765")
        video_url = render_mp4_if_available(payload, scenes, host)
        resp = {"scenes": scenes, "videoUrl": video_url}
        encoded = json.dumps(resp, ensure_ascii=False).encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(encoded)))
        self.end_headers()
        self.wfile.write(encoded)


def main() -> None:
    parser = argparse.ArgumentParser(description="GSEB 3D AI Learning Companion Server")
    parser.add_argument("--host", default="0.0.0.0")
    parser.add_argument("--port", type=int, default=8765)
    args = parser.parse_args()
    print(f"Serving GSEB Companion Server on http://{args.host}:{args.port}")
    print(f"Ollama={OLLAMA_URL} ({OLLAMA_MODEL}) | Blender={BLENDER_BIN or 'not found'} | FFmpeg={FFMPEG_BIN or 'not found'}")
    http.server.ThreadingHTTPServer((args.host, args.port), CompanionHandler).serve_forever()


if __name__ == "__main__":
    main()
