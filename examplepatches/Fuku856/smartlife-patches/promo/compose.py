"""Joins the exported scenes (promo/out/clips) into the promo videos with crossfades.

Usage:
  python promo/compose.py          -> promo/out/smartlife-patches-promo.mp4 (main, 48.1s)
  python promo/compose.py reddit   -> promo/out/smartlife-patches-reddit.mp4 (short, about 20s)
1920x1080, 60fps, silent. Each scene is cut here (start and length in seconds), so a scene can be
trimmed without re-exporting it.
"""
import subprocess
import sys
from pathlib import Path

OUT = Path(__file__).resolve().parent / 'out'
FADE = 0.4  # seconds each cut overlaps the next
# (clip, start, length), in order.
CUTS = {
    'promo': [
        ('card_title', 0, 3.5),
        ('scene_glass', 0, 7.0),
        ('scene_ai', 0, 7.0),
        ('scene_ads', 0, 6.6),
        ('scene_telemetry', 0, 5.0),
        ('scene_tabs', 0, 4.2),
        ('scene_labels', 0, 4.0),
        ('scene_settings', 0, 7.0),
        ('card_end', 0, 7.0),
    ],
    # The feed version: the glass from the first frame (no title, its entrance already under
    # way), cut before the glass clip's last drag; the AI scene up to the glass bar settling; the
    # Smart tab once "Recommend" is gone; the end card once its text and phones have landed.
    'reddit': [
        ('scene_glass', 0.35, 4.55),
        ('scene_ai', 0, 6.5),
        ('scene_ads', 0, 5.4),
        ('card_end', 0, 4.5),
    ],
}


def main():
    name = sys.argv[1] if len(sys.argv) > 1 else 'promo'
    cuts = CUTS[name]
    args = ['ffmpeg', '-y', '-loglevel', 'error']
    for clip, start, dur in cuts:
        args += ['-ss', f'{start}', '-t', f'{dur}', '-i', str(OUT / 'clips' / f'{clip}.mp4')]
    chain, prev, offset = [], '[0:v]', 0.0
    for i in range(1, len(cuts)):
        offset += cuts[i - 1][2] - FADE
        label = f'[v{i}]'
        chain.append(f'{prev}[{i}:v]xfade=transition=fade:duration={FADE}:offset={offset:.3f}{label}')
        prev = label
    total = sum(c[2] for c in cuts) - FADE * (len(cuts) - 1)
    out = OUT / f'smartlife-patches-{name}.mp4'
    args += ['-filter_complex', ';'.join(chain) + f';{prev}format=yuv420p[out]', '-map', '[out]',
             '-r', '60', '-c:v', 'libx264', '-preset', 'slow', '-crf', '16',
             '-colorspace', 'bt709', '-color_primaries', 'bt709', '-color_trc', 'bt709',
             '-movflags', '+faststart', str(out)]
    subprocess.run(args, check=True)
    print(f'{out} ({total:.1f}s)')


if __name__ == '__main__':
    main()
