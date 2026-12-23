"""
Optimiza las fotos y videos originales y los copia a app/src/main/assets/media/.

    python tools/optimize_media.py

Lee  : media-originales/   (en la raíz del proyecto; está en .gitignore)
Crea : app/src/main/assets/media/   con la MISMA estructura de carpetas.

Fotos  (.jpg .jpeg .png .webp .heic):
  - las endereza según el sensor del teléfono (EXIF),
  - las reduce a 2400 px en el lado largo (más que suficiente para un teléfono),
  - las guarda como .jpg calidad 85,
  - ELIMINA los metadatos (incluida la ubicación GPS que guardan los teléfonos).
Videos (.mp4 .mov .m4v .3gp):
  - con ffmpeg instalado: H.264 + AAC, lado corto máx. 1080 px, ~5 Mbps, sin metadatos.
  - sin ffmpeg: se copian tal cual (avisa si pesan mucho).

Los nombres se conservan; solo la extensión pasa a minúsculas (.jpg / .mp4).
Solo procesa lo nuevo o modificado: se puede ejecutar muchas veces.
No borra nada del destino.
"""

from __future__ import annotations

import shutil
import subprocess
import sys
from pathlib import Path

try:
    from PIL import Image, ImageOps
except ImportError:
    sys.exit("Falta Pillow. Instálalo con:  python -m pip install Pillow")

try:  # Fotos HEIC (formato "alta eficiencia" de algunos teléfonos). Opcional.
    from pillow_heif import register_heif_opener

    register_heif_opener()
    HEIC_OK = True
except ImportError:
    HEIC_OK = False

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "media-originales"
DST = ROOT / "app" / "src" / "main" / "assets" / "media"

PHOTO_EXT = {".jpg", ".jpeg", ".png", ".webp", ".heic", ".heif"}
VIDEO_EXT = {".mp4", ".mov", ".m4v", ".3gp"}
MAX_SIDE = 2400
JPEG_QUALITY = 85
VIDEO_WARN_SECONDS = 30
VIDEO_WARN_MB = 40

FFMPEG = shutil.which("ffmpeg")
FFPROBE = shutil.which("ffprobe")


def is_up_to_date(src: Path, dst: Path) -> bool:
    return dst.exists() and dst.stat().st_mtime >= src.stat().st_mtime


def optimize_photo(src: Path, dst: Path) -> None:
    with Image.open(src) as img:
        img = ImageOps.exif_transpose(img)  # gira según la orientación guardada por la cámara
        img = img.convert("RGB")  # quita transparencia (PNG) y perfiles raros
        img.thumbnail((MAX_SIDE, MAX_SIDE), Image.Resampling.LANCZOS)  # solo reduce, nunca amplía
        # Al no pasar exif=..., la foto se guarda SIN metadatos (ni GPS, ni modelo de teléfono).
        img.save(dst, "JPEG", quality=JPEG_QUALITY, optimize=True, progressive=True)


def video_seconds(src: Path) -> float | None:
    if not FFPROBE:
        return None
    out = subprocess.run(
        [FFPROBE, "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", str(src)],
        capture_output=True, text=True,
    )
    try:
        return float(out.stdout.strip())
    except ValueError:
        return None


def optimize_video(src: Path, dst: Path) -> None:
    if not FFMPEG:
        shutil.copy2(src, dst)
        return
    # Lado corto como máximo 1080 px, manteniendo proporción (y dimensiones pares, que H.264 exige).
    scale = "scale='if(gt(iw,ih),-2,min(1080,iw))':'if(gt(iw,ih),min(1080,ih),-2)'"
    subprocess.run(
        [
            FFMPEG, "-y", "-loglevel", "error", "-i", str(src),
            "-vf", scale,
            "-c:v", "libx264", "-preset", "slow", "-crf", "23", "-maxrate", "5M", "-bufsize", "10M",
            "-pix_fmt", "yuv420p",  # el formato de color que todos los teléfonos reproducen
            "-c:a", "aac", "-b:a", "128k",
            "-map_metadata", "-1",  # sin metadatos (ubicación, fecha, teléfono)
            "-movflags", "+faststart",  # empieza a reproducirse sin leer todo el archivo
            str(dst),
        ],
        check=True,
    )


def main() -> None:
    if not SRC.is_dir():
        SRC.mkdir()
        sys.exit(f"Creé la carpeta {SRC}\nCopia ahí tus originales (con subcarpetas como recuerdo-01/) y vuelve a ejecutar.")

    print(f"Origen : {SRC}\nDestino: {DST}")
    if not FFMPEG:
        print("AVISO: ffmpeg no está instalado; los videos se copiarán sin optimizar.")
    print()

    done = skipped = 0
    warnings: list[str] = []
    for src in sorted(p for p in SRC.rglob("*") if p.is_file()):
        rel = src.relative_to(SRC)
        ext = src.suffix.lower()
        if ext in PHOTO_EXT:
            dst = DST / rel.with_suffix(".jpg")
            if ext in {".heic", ".heif"} and not HEIC_OK:
                warnings.append(f"{rel}: HEIC necesita  python -m pip install pillow-heif  (o expórtala como JPG)")
                continue
            action = optimize_photo
        elif ext in VIDEO_EXT:
            dst = DST / rel.with_suffix(".mp4")
            if ext != ".mp4" and not FFMPEG:
                warnings.append(f"{rel}: para convertir {ext} a .mp4 hace falta ffmpeg")
                continue
            action = optimize_video
        else:
            warnings.append(f"{rel}: tipo de archivo no reconocido, se ignora")
            continue

        if " " in rel.as_posix():
            warnings.append(f"{rel}: tiene espacios en el nombre; funciona, pero es fácil equivocarse en el JSON")

        if is_up_to_date(src, dst):
            skipped += 1
            continue

        dst.parent.mkdir(parents=True, exist_ok=True)
        try:
            action(src, dst)
        except Exception as e:  # una foto dañada no debe detener todo el lote
            warnings.append(f"{rel}: ERROR {e}")
            continue
        done += 1
        before, after = src.stat().st_size / 1e6, dst.stat().st_size / 1e6
        print(f"  {rel.as_posix():45} {before:7.1f} MB -> {after:6.1f} MB   => {dst.relative_to(DST.parent).as_posix()}")

        if ext in VIDEO_EXT:
            secs = video_seconds(dst)
            if secs and secs > VIDEO_WARN_SECONDS:
                warnings.append(f"{rel}: dura {secs:.0f} s; recomendamos clips de {VIDEO_WARN_SECONDS} s o menos")
            if after > VIDEO_WARN_MB:
                warnings.append(f"{rel}: pesa {after:.0f} MB; recórtalo o instala ffmpeg para comprimirlo")

    total = sum(p.stat().st_size for p in DST.rglob("*") if p.is_file()) / 1e6 if DST.exists() else 0
    print(f"\nProcesados: {done}   Sin cambios: {skipped}   Peso total de media/: {total:.0f} MB")
    if warnings:
        print("\nRevisar:")
        for w in warnings:
            print("  - " + w)


if __name__ == "__main__":
    main()
