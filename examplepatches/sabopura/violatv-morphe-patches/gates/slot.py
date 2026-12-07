"""Slots: things one run at a time may use, across every worktree on this computer (each emulator the gates
drive, by serial, and the test phone). A slot is a lock file in VIOLATV_TOOLS/locks naming who holds it and since
when. run.py waits for its emulator's slot and takes the phone's only when it is free; gates/ads_probe.py holds
the phone's while it measures. A slot whose holder's process has ended is free at once. A slot held by hand (no
process) for longer than STALE is taken as left behind; a slot whose process still runs is kept for it up to LONGEST
(the gates before a release run 8 hours: at 4 hours the watchdog took their emulator and restarted it under them,
DEV-17), after which the process number is taken as another program's.
usage: python -I gates/slot.py list
"""
import contextlib
import json
import os
import pathlib
import sys
import time

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "gates"))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)

LOCKS = pathlib.Path(os.environ.get("VIOLATV_TOOLS", ROOT.parent / "violatv-tools")) / "locks"
STALE = 4 * 60 * 60
LONGEST = 24 * 60 * 60
PHONE = "phone"
TOUCH = 30  # seconds: how often a waiter touches its ticket
TICKET_LIFE = 3 * TOUCH + 10  # a ticket untouched for longer belongs to a waiter that died


def path(name):
    return LOCKS / f"{name}.lock"


def holder(name):
    """Who holds [name] ({"owner", "pid", "since"}), or None while it is free."""
    try:
        return json.loads(path(name).read_text(encoding="utf-8"))
    except (OSError, ValueError):
        return None


def take(name, owner, wait=True, poll=30, say=print):
    """Takes [name] for [owner]; with [wait], waits until it is free, else returns False when it is held.
    Waiters take turns in the order they came: each keeps a ticket in the slot's queue, touched at every
    poll, and takes the slot only when its ticket is the oldest live one (a run once waited 90 minutes
    while later runs took the slot each time it came free). A ticket not touched for three polls belongs
    to a waiter that died and no longer counts. Without [wait], the slot is taken only when no one waits."""
    LOCKS.mkdir(parents=True, exist_ok=True)
    ticket = None
    try:
        while True:
            if ticket is not None:
                os.utime(ticket)
            if first_in_line(name, ticket):
                try:
                    handle = os.open(path(name), os.O_CREAT | os.O_EXCL | os.O_WRONLY)
                except FileExistsError:
                    held = holder(name)
                    if held is None or left_behind(held):
                        with contextlib.suppress(FileNotFoundError):
                            path(name).unlink()
                        continue
                else:
                    with os.fdopen(handle, "w", encoding="utf-8") as out:
                        json.dump({"owner": owner, "pid": os.getpid(), "since": time.time()}, out)
                    return True
            if not wait:
                return False
            if ticket is None:
                ticket = queue(name) / f"{time.time_ns():020d}-{os.getpid()}"
                ticket.parent.mkdir(parents=True, exist_ok=True)
                ticket.write_text(owner, encoding="utf-8")
                continue
            held = holder(name) or {}
            say(f"waiting for {name}: held by {held.get('owner')} since {time.strftime('%H:%M', time.localtime(held.get('since', 0)))}")
            left = poll
            while left > 0:  # the ticket is touched at least every TOUCH seconds, whatever the poll
                time.sleep(min(TOUCH, left))
                left -= TOUCH
                os.utime(ticket)
    finally:
        if ticket is not None:
            with contextlib.suppress(FileNotFoundError):
                ticket.unlink()


def left_behind(held):
    """Whether the run that took a slot ([held], its lock) no longer uses it."""
    pid, age = held.get("pid", 0), time.time() - held.get("since", 0)
    return gone(pid) or age > (LONGEST if pid else STALE)


def gone(pid):
    """Whether process [pid] has ended, so a slot it held was left behind (a run that was stopped never gives
    its slot back). 0 is a holder by hand with no process to watch: it is never taken as gone."""
    if not pid or pid == os.getpid():
        return False
    if os.name != "nt":
        try:
            os.kill(pid, 0)
        except ProcessLookupError:
            return True
        except PermissionError:
            return False
        return False
    import ctypes
    kernel = ctypes.windll.kernel32
    handle = kernel.OpenProcess(0x1000, False, int(pid))  # PROCESS_QUERY_LIMITED_INFORMATION
    if not handle:
        return kernel.GetLastError() == 87  # ERROR_INVALID_PARAMETER: no such process
    try:
        code = ctypes.c_ulong()
        if not kernel.GetExitCodeProcess(handle, ctypes.byref(code)):
            return False
        return code.value != 259  # STILL_ACTIVE
    finally:
        kernel.CloseHandle(handle)


def queue(name):
    return LOCKS / f"{name}.queue"


def first_in_line(name, ticket):
    """Whether no live ticket in [name]'s queue is older than [ticket] (with no ticket: whether no one waits)."""
    live = []
    for other in queue(name).glob("*") if queue(name).exists() else []:
        try:
            if time.time() - other.stat().st_mtime <= TICKET_LIFE:
                live.append(other.name)
        except FileNotFoundError:
            pass
    if ticket is None:
        return not live
    return not any(other < ticket.name for other in live)


def give(name):
    """Frees [name] if this process holds it."""
    held = holder(name)
    if held is not None and held.get("pid") == os.getpid():
        with contextlib.suppress(FileNotFoundError):
            path(name).unlink()


@contextlib.contextmanager
def held(name, owner):
    take(name, owner)
    try:
        yield
    finally:
        give(name)


class Turns:
    """A long run by hand that holds [name] a turn at a time: each piece of work runs inside turn(), which takes the
    slot when it is not held and gives it back once [budget] seconds have passed since it was taken, so others get the
    emulator between turns (gates/pairwise.py --slot). turn() yields True when the slot was just taken: someone else may
    have used the emulator since, so what the run set up there must be set up again. Without [name] it holds nothing
    (run.py holds the slot itself)."""

    def __init__(self, name, owner, budget=3 * 60):
        self.name, self.owner, self.budget = name, owner, budget
        self.since = None

    @contextlib.contextmanager
    def turn(self):
        fresh = False
        if self.name and self.since is None:
            take(self.name, self.owner)
            self.since, fresh = time.time(), True
        try:
            yield fresh
        finally:
            if self.since is not None and time.time() - self.since >= self.budget:
                self.close()

    def close(self):
        if self.since is not None:
            give(self.name)
            self.since = None


def main(argv):
    if argv[1:] != ["list"]:
        sys.exit(__doc__)
    for lock in sorted(LOCKS.glob("*.lock")) if LOCKS.exists() else []:
        print(lock.stem, holder(lock.stem))
    for line in sorted(LOCKS.glob("*.queue")) if LOCKS.exists() else []:
        for ticket in sorted(line.glob("*")):
            print(f"  waiting for {line.stem}: {ticket.read_text(encoding='utf-8', errors='replace')}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
