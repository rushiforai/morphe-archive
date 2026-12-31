"""Which Forsigh version each channel gets: prints "stable <commit> <version>" and "dev <commit> <version>".

dev is always Forsigh's newest version, stable or not. stable waits until a version has proved itself: out for
3 days, and not replaced within a day unless it is one of Forsigh's own stable releases. It never goes back to
an older version than the one it has.

Arguments: a full clone of Forsigh/waze-patches, the version stable has now ("" for none), then "now" to give
stable the newest one at once, or "hold" to leave it where it is.
"""
import re, subprocess, sys, time

DAY = 86400


def key(version):
    """0.30.80 is newer than 0.30.80-dev.4, which is newer than 0.30.79. () for anything else."""
    m = re.fullmatch(r"(\d+(?:\.\d+)*)(?:-[A-Za-z]+\.?(\d+)?)?", version)
    if not m:
        return ()
    return tuple(int(n) for n in m.group(1).split(".")), "-" not in version, int(m.group(2) or 0)


def choose(history, current, now, mode=""):
    """history: version -> (commit, first seen, replaced at or None). Returns the versions for stable and dev."""
    newest = max(history, key=key)
    if mode == "now" or not history:
        return newest, newest

    def proved(v):
        _, since, until = history[v]
        return now - since >= 3 * DAY and ("-" not in v or (until or now) - since >= DAY)

    if mode == "hold" and current in history:
        return current, newest
    settled = max((v for v in history if proved(v)), key=key, default=None)
    if current in history:
        return (settled if settled and key(settled) > key(current) else current), newest
    return settled or newest, newest


def reset(found):
    """Where the numbers last started again from lower: versions from before that are not newer ones."""
    return max((i for i in range(1, len(found)) if key(found[i][2]) < key(found[i - 1][2])), default=0)


def read(clone):
    def git(*args):
        return subprocess.run(["git", "-C", clone, *args], check=True, capture_output=True, text=True).stdout

    def version_at(commit):
        m = re.search(r"^version *= *(\S+)", git("show", commit + ":gradle.properties"), re.M)
        return m.group(1) if m else ""

    history = {}
    for branch in ("origin/dev", "origin/main"):
        found = []  # oldest first: commit, time, version
        for line in reversed(git("log", "-n", "200", "--format=%H %ct", branch, "--", "gradle.properties").splitlines()):
            commit, at = line.split()
            version = version_at(commit)
            if key(version) and (not found or found[-1][2] != version):
                found.append((commit, int(at), version))
        found = found[reset(found):]
        for i, (commit, at, version) in enumerate(found):
            after = found[i + 1] if i + 1 < len(found) else None
            # The last commit that still has this version, with its late fixes. The next version may come in by a
            # merge, whose first parent can be a much older one: only a parent with this very version will do.
            ends = git("rev-parse", after[0] + "^@").split() if after else [git("rev-parse", branch).strip()]
            last = next((c for c in ends if version_at(c) == version), commit)
            history[version] = (last, at, after[1] if after else None)
    return history


if __name__ == "__main__":
    versions = read(sys.argv[1])
    for channel, v in zip(("stable", "dev"), choose(versions, sys.argv[2], time.time(), *sys.argv[3:4])):
        print(channel, versions[v][0], v)
