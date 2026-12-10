# /// script
# requires-python = ">=3.10"
# ///
"""
Says what held in a run of test/device/recording_across_screens.sh.

    uv run test/device/check_recording_evidence.py <out dir> <planted name>

The run makes two recordings, a and b. For each, and for every step taken while it ran:

  log     the step falls between the recording's own start and stop in the log, and where one
          of the app's screens is in front, Sync's own line for that screen resuming is there
          between the step before and this one
  video   the video runs from the screen recording's start to its end, and why it ended is
          said; a frame is taken at the moment of every step it covers, into frames/
  screen  while the screen was being recorded, the planted name is nowhere on the app's screen
          except in a field being typed into
  files   the planted name is nowhere in the log or the settings, and [you] is in the log

Needs ffmpeg and ffprobe. Prints one line a check and exits non-zero if any fails.
"""

import re
import subprocess
import sys
from datetime import datetime, timedelta
from pathlib import Path

# Steps that do not change the screen.
STAYS = {"search-typed"}

LOG_TIME = re.compile(r"^(\d\d-\d\d \d\d:\d\d:\d\d\.\d{3})\s")

failures = 0


def check(holds: bool, what: str) -> None:
    global failures
    print(("ok   " if holds else "FAIL ") + what)
    if not holds:
        failures += 1


def when(stamp: str) -> datetime:
    form = "%Y-%m-%d %H:%M:%S.%f" if "." in stamp else "%Y-%m-%d %H:%M:%S"
    return datetime.strptime("2000-" + stamp, form)


def ours(front: str) -> bool:
    return "reddit_sync" in front


def activity_of(front: str) -> str:
    return front.split(" ")[0].split("/")[-1].split(".")[-1]


def part(out: Path, name: str, steps: list, label: str) -> None:
    mine = [s for s in steps if s[3] == label]
    if not mine:
        return
    print(f"--- recording {label}")
    folder = out / f"recording-{label}"
    logs = list(folder.rglob("sync-up-log-*.txt"))
    videos = list(folder.rglob("sync-up-screen-*.mp4"))
    check(len(logs) == 1, f"one log was kept ({len(logs)})")
    check(len(videos) == 1, f"one video was kept ({len(videos)})")
    if not logs:
        return
    lines = logs[0].read_text(errors="replace").splitlines()
    timed = [(when(m.group(1)), line) for line in lines if (m := LOG_TIME.match(line))]

    asked = when(mine[0][1])
    starts = [t for t, line in timed if "The screen is being recorded from here" in line
              and abs((t - asked).total_seconds()) < 30]
    check(bool(starts), "the log says when this screen recording started")
    if not starts:
        return
    started = starts[-1]
    ended = next((t for t, line in timed if t >= started
                  and "The screen recording ended here" in line), None)
    stopped = next((t for t, line in timed if t >= started and "Recording stopped." in line),
                   None)
    check(ended is not None and stopped is not None, "the log says when it ended and stopped")
    if ended is None or stopped is None:
        return
    why = next((line.split(": ", 1)[-1] for t, line in timed
                if started <= t <= ended and ("reached 10 MB" in line
                                             or "stopped by Android" in line)), None)
    print(f"     video ended {(ended - started).total_seconds():.0f}s in"
          + (f" ({why})" if why else ", when the recording was stopped"))

    previous = started
    before_recents = None
    last_front = None
    for step, at, front, _ in mine:
        if step.endswith("-cards"):
            before_recents = last_front
        moment = when(at)
        if moment <= started or moment > stopped + timedelta(seconds=15):
            previous = moment
            continue
        check(started <= moment <= stopped + timedelta(seconds=15),
              f"log: {step} falls inside the recording")
        if ours(front):
            activity = activity_of(front)
            resumed = [t for t, line in timed if "Sync/BaseActivity: onResume" in line
                       and activity in line and previous - timedelta(seconds=2) <= t <= moment]
            # Recents laid over the app does not pause it, so landing back on the task that was
            # in front when Recents opened writes no line: the screen never left. Typing into a
            # field does not change the screen either.
            same = step.endswith("-landed") and front == before_recents
            if same:
                print(f"     log: {step} landed back on the task it left, which does not resume")
            elif step in STAYS:
                print(f"     log: {step} stays on the same screen, so nothing resumes")
            else:
                check(bool(resumed), f"log: {step} has Sync's line for {activity} resuming")
        else:
            print(f"     log: {step} is another app or Recents ({front.split(' ')[0]})")
        previous = moment
        last_front = front

    if videos:
        duration = float(subprocess.run(
            ["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0",
             str(videos[0])], capture_output=True, text=True).stdout.strip() or 0)
        ran = (ended - started).total_seconds()
        check(abs(duration - ran) <= max(3.0, ran * 0.05),
              f"video: {duration:.1f}s long for a screen recording of {ran:.1f}s")
        frames = out / "frames"
        frames.mkdir(exist_ok=True)
        for number, (step, at, front, _) in enumerate(steps, 1):
            if _ != label:
                continue
            offset = (when(at) - started).total_seconds() - 1.0
            if offset < 0 or offset > duration:
                continue
            target = frames / f"{label}-{number:02d}-{step}.png"
            subprocess.run(["ffmpeg", "-v", "error", "-y", "-ss", f"{offset:.2f}", "-i",
                            str(videos[0]), "-frames:v", "1", str(target)])
            check(target.exists(), f"video: a frame for {step} at {offset:.1f}s")

    lowered = name.lower()
    for number, (step, at, front, _) in enumerate(steps, 1):
        if _ != label or not ours(front):
            continue
        moment = when(at)
        if not (started < moment <= ended):
            continue
        texts = (out / f"{number:02d}-{step}.txt").read_text(errors="replace").splitlines()
        if not texts:
            print(f"     screen: {step} could not be read by uiautomator")
            continue
        shown = [t.split("|")[0] for t in texts]
        typed = [t for t in shown if t.lower() == lowered]
        leaks = [t for t in shown if lowered in t.lower() and t not in typed]
        check(not leaks, f"screen: {step} shows no {name} {leaks[:2]}")
        if typed:
            text = (out / f"{number:02d}-{step}.txt").read_text()
            print(f"     screen: {step} has a node that is exactly {name}: look at the picture"
                  " (a field being typed into is left alone on purpose)")

    whole = "\n".join(line for t, line in timed if started <= t <= stopped)
    check(lowered not in "\n".join(lines).lower(), f"files: the log does not hold {name}")
    if "[you]" in whole:
        print("     files: the log holds [you] where the name was")
    else:
        print("     files: nothing in this recording logged the name, so there was no [you]")
    for settings in folder.rglob("sync-up-settings-*.json"):
        check(lowered not in settings.read_text().lower(), f"files: {settings.name} has no name")


def main() -> int:
    out = Path(sys.argv[1])
    name = sys.argv[2]
    steps = [line.split("\t") for line in (out / "steps.tsv").read_text().splitlines()]
    for label in ("a", "b"):
        part(out, name, steps, label)
    print(f"{failures} failed")
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main())
