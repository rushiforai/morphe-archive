"""Single-controller, non-persistent access to the X2's RF operations."""

import sys
import threading
import time
from collections.abc import Callable, Iterator
from concurrent.futures import Future
from contextlib import contextmanager
from queue import Empty, Full, Queue

from sofabaton.x1_proxy import X1Proxy

from .wire import Framer, describe

SETTLE = 2.0
BACKOFF = 0.4
DRAIN = 0.1
BUSY = "X2 unavailable or busy. Close the SofaBaton app and pause other hub integrations."


class HubError(Exception):
    pass


class Observer:
    """Callbacks run on the bridge thread; keep I/O and parsing off that thread."""

    def __init__(self):
        self.queue = Queue(maxsize=256)
        self.overflow = threading.Event()
        self.disconnected = threading.Event()
        self.was_connected = False

    def receive(self, data: bytes, cid: int) -> None:
        if self.disconnected.is_set() or self.overflow.is_set():
            return  # never splice chunks from different streams or across data loss
        try:
            self.queue.put_nowait((time.monotonic(), bytes(data)))
        except Full:
            self.overflow.set()

    def state(self, connected: bool) -> None:
        # Registration immediately calls us with the current (usually down)
        # state. Only a transition from up to down ends a capture.
        if connected:
            self.was_connected = True
        elif self.was_connected:
            self.disconnected.set()


@contextmanager
def connection(host: str, observer: Observer | None = None) -> Iterator[X1Proxy]:
    proxy = X1Proxy(host, hub_version="X2", proxy_enabled=False, diag_dump=False, diag_parse=False)
    if observer:
        proxy.transport.on_hub_frame(observer.receive)
        proxy.transport.on_hub_state(observer.state)
    try:
        try:
            proxy.start()
        except OSError as exc:
            raise HubError(f"Cannot start X2 connection: {exc}. {BUSY}") from exc
        deadline = time.monotonic() + 30
        while not proxy.can_issue_commands():
            if time.monotonic() >= deadline:
                raise HubError(BUSY)
            time.sleep(0.1)
        time.sleep(SETTLE)
        if not proxy.can_issue_commands():
            raise HubError(BUSY)
        if proxy.hub_version != "X2" or not proxy.rf_codes_supported():
            raise HubError("Expected an RF-capable X2.")
        yield proxy
    finally:
        proxy.stop()


def play(host: str, blob: bytes) -> None:
    try:
        with connection(host) as proxy:
            accepted = proxy.play_rf_blob(blob, band=433)
    except (OSError, RuntimeError) as exc:
        raise HubError(f"X2 connection/play error: {exc}; outcome uncertain, not retrying") from exc
    if not accepted:
        raise HubError("Play rejected or ACK missing; outcome uncertain, not retrying.")


class Window:
    """Keep the wire evidence separate from the library's all-or-nothing result."""

    def __init__(self, verbose: bool, finish: Callable[[dict], bool]):
        self.start = time.monotonic()
        self.verbose = verbose
        self.finish = finish
        self.events = []
        self.framer = Framer()
        self.lost = False

    def close(self, when: float, state: str) -> bool:
        result = self.finish(
            {
                "state": state,
                "elapsed_ms": round((when - self.start) * 1000),
                "events": self.events,
                "overflow": self.lost,
            }
        )
        self.start = when
        self.events = []
        return result

    def feed(self, when: float, data: bytes, *, final: bool = False) -> None:
        for item in self.framer.feed(data, final=final):
            if len(self.events) >= 4096:
                self.lost = True
                return
            item["at_ms"] = max(0, round((when - self.start) * 1000))
            self.events.append(item)
            print(describe(item, self.verbose), file=sys.stderr, flush=True)
            if item["kind"] == "expired" and item["integrity"] == "ok":
                # The engine may re-arm inside rf_learn_command. Never join
                # evidence across that boundary, even if the engine did.
                self.close(when, "expired")


def _listen(proxy, observer, window, seconds):
    result = Future()

    def worker():
        try:
            result.set_result(proxy.rf_learn_command(band=433, timeout=seconds))
        except Exception as exc:  # noqa: BLE001 - propagate worker errors to the CLI thread
            result.set_exception(exc)

    print(f"Requesting 433 MHz learn window ({seconds:g}s)", file=sys.stderr, flush=True)
    thread = threading.Thread(target=worker, daemon=True)
    thread.start()
    deadline = window.start + seconds
    reason = None
    try:
        while not result.done():
            if observer.disconnected.is_set() or not proxy.can_issue_commands():
                reason = "disconnected"
                break
            if observer.overflow.is_set() or window.lost:
                reason = "overflow"
                break
            if time.monotonic() >= deadline:
                reason = "timed_out"
                break
            try:
                window.feed(*observer.queue.get(timeout=0.05))
            except Empty:
                pass
    except KeyboardInterrupt:
        reason = "cancelled"
    finally:
        # cancel_ir_learn wakes the waiting worker, which sends EXIT. It can
        # briefly be unavailable during initial arm or expiry/re-arm.
        limit = time.monotonic() + 7
        while not result.done() and time.monotonic() < limit:
            if proxy.cancel_ir_learn():
                break
            thread.join(0.05)
        thread.join(max(0, limit - time.monotonic()))
        # The engine's own transport callback runs before ours and can wake
        # the worker before the final chunk has reached our queue.
        time.sleep(DRAIN)
        for _ in range(observer.queue.qsize()):
            window.feed(*observer.queue.get_nowait())
        window.feed(time.monotonic(), b"", final=True)

    window.lost |= observer.overflow.is_set()
    if window.lost:
        reason = "overflow"
    elif observer.disconnected.is_set():
        reason = "disconnected"
    if not result.done() or result.exception():
        reason = "worker_error"
    response = result.result() if result.done() and not result.exception() else None
    state = reason or (response or {}).get("state", "arm_failed")
    complete = window.close(time.monotonic(), state)
    if state == "cancelled":
        raise KeyboardInterrupt
    if state not in {"learned", "timed_out", "failed"}:
        detail = result.exception() if result.done() else "worker did not stop"
        raise HubError(f"Learning stopped: {state}. {detail or BUSY}")
    return complete


def observe(
    host: str, monitor: bool, timeout: float | None, verbose: bool, finish: Callable[[dict], bool]
) -> bool:
    observer = Observer()
    try:
        with connection(host, observer) as proxy:
            deadline = time.monotonic() + timeout if timeout else None
            while True:
                # Ignore initialization traffic and anything between windows.
                if observer.disconnected.is_set() or not proxy.can_issue_commands():
                    raise HubError(BUSY)
                for _ in range(observer.queue.qsize()):
                    observer.queue.get_nowait()
                observer.overflow.clear()
                window = Window(verbose, finish)
                remaining = deadline - window.start if deadline else 60
                if monitor and remaining <= 0:
                    return True
                seconds = min(remaining, 60) if monitor else timeout
                complete = _listen(proxy, observer, window, seconds)
                if not monitor:
                    return complete
                time.sleep(
                    min(BACKOFF, max(0, deadline - time.monotonic())) if deadline else BACKOFF
                )
    except (ConnectionError, TimeoutError, RuntimeError) as exc:
        raise HubError(f"X2 connection error: {exc}. {BUSY}") from exc
