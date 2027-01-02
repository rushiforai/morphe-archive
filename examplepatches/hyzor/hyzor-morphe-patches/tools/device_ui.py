"""Drive an app's screens for `device_test.py` and record what the patches changed.

Two problems are kept apart, because they need different fixes:

  - a failed `check` means a patch no longer does its job
  - `FlowChanged` means a screen isn't where the flow expects it, so the flow needs an update
"""

from __future__ import annotations

import re
import shlex
import time
import xml.etree.ElementTree as ElementTree
from contextlib import AbstractContextManager
from dataclasses import dataclass, field
from pathlib import Path
from typing import Protocol

# Android's three-button navigation bar. A tap on a row underneath it hits Home instead.
NAVIGATION_BAR_DP = 48
# How long to wait for a screen that keeps moving, such as a video.
SETTLE_SECONDS = 1.5


class FlowChanged(Exception):
    """The app shows something else than the flow expects."""


class Shell(Protocol):
    def shell(self, *command: str) -> str: ...

    def screen_xml(self) -> str: ...

    def screenshot(self, path: Path) -> None: ...

    def screen_colors(self) -> set[str]: ...

    def cold_start(self, package: str, settle_seconds: int) -> str: ...

    def serve(self, name: str, content: str) -> AbstractContextManager[str]: ...


@dataclass(frozen=True)
class Node:
    text: str
    description: str
    id: str
    package: str
    bounds: tuple[int, int, int, int]
    focused: bool = False
    clickable: bool = False

    def matches(self, target: str) -> bool:
        """`#name` matches a resource ID. Anything else matches the whole text or description."""
        if target.startswith("#"):
            return self.id == target[1:]
        return target.casefold() in (self.text.casefold(), self.description.casefold())

    @property
    def center(self) -> tuple[int, int]:
        left, top, right, bottom = self.bounds
        return (left + right) // 2, (top + bottom) // 2

    def contains(self, other: Node) -> bool:
        left, top, right, bottom = self.bounds
        x, y = other.center
        return left <= x < right and top <= y < bottom


def parse_screen(xml: str) -> list[Node]:
    nodes = []
    for element in ElementTree.fromstring(xml).iter("node"):
        left, top, right, bottom = map(int, re.findall(r"-?\d+", element.get("bounds", "")))
        nodes.append(
            Node(
                text=element.get("text", ""),
                description=element.get("content-desc", ""),
                id=element.get("resource-id", "").rpartition("/")[2],
                package=element.get("package", ""),
                bounds=(left, top, right, bottom),
                focused=element.get("focused") == "true",
                clickable=element.get("clickable") == "true",
            )
        )
    return nodes


@dataclass
class Ui:
    device: Shell
    package: str
    screenshots: Path
    results: list[tuple[str, bool, str]] = field(default_factory=list)
    skipped: list[str] = field(default_factory=list)

    def screen(self) -> list[Node]:
        """The app's visible elements. Fails when another app is in front, so nothing taps it."""
        nodes = parse_screen(self.device.screen_xml())
        own = [node for node in nodes if node.package == self.package]
        if not own:
            raise FlowChanged(f"{nodes[0].package if nodes else 'nothing'} is in front of the app")
        return own

    def settle(self) -> None:
        """Wait until the screen stops changing, so a tap doesn't land where a button used to be."""
        deadline = time.monotonic() + SETTLE_SECONDS
        time.sleep(0.3)  # Gives the app time to react, or the old screen would count as settled.
        previous = None
        while (current := self.device.screen_xml()) != previous and time.monotonic() < deadline:
            previous = current

    def find(self, target: str, timeout: float = 10) -> Node | None:
        deadline = time.monotonic() + timeout
        while True:
            node = next((node for node in self.screen() if node.matches(target)), None)
            if node or time.monotonic() >= deadline:
                return node
            time.sleep(0.5)

    def require(self, target: str) -> Node:
        node = self.find(target)
        if not node:
            visible = [node.text or node.description for node in self.screen()]
            raise FlowChanged(f"no '{target}'; visible: {', '.join(filter(None, visible))[:300]}")
        return node

    def tap(self, target: str) -> None:
        node = self.require(target)
        height = self.display_size()[1]
        navigation_bar_top = height - NAVIGATION_BAR_DP * self.density() // 160
        if node.center[1] >= navigation_bar_top:
            # A label can sit in the navigation-bar inset while its clickable row is still above it
            # (the bottom tab bar does on Chess.com 4.10.42); tap the tightest clickable row's
            # centre instead of the whole bar or screen container.
            row_limit = 2 * NAVIGATION_BAR_DP * self.density() // 160
            rows = [
                candidate
                for candidate in self.screen()
                if candidate.clickable
                and candidate.center[1] < navigation_bar_top
                and candidate.bounds[3] - candidate.bounds[1] <= row_limit
                and candidate.contains(node)
            ]
            row = min(
                rows,
                key=lambda candidate: (candidate.bounds[2] - candidate.bounds[0])
                * (candidate.bounds[3] - candidate.bounds[1]),
                default=None,
            )
            if row is not None:
                node = row
        if node.center[1] >= navigation_bar_top:
            x = str(node.center[0])
            self.device.shell(
                "input", "swipe", x, str(int(height * 0.7)), x, str(int(height * 0.4)), "400"
            )
            self.settle()
            node = self.require(target)
            if node.center[1] >= navigation_bar_top:
                raise FlowChanged(f"'{target}' stays under the navigation bar after scrolling")
        self.device.shell("input", "tap", *map(str, node.center))
        self.settle()

    def tap_at(self, x: float, y: float) -> None:
        """Tap a point given as shares of the screen, for icons without a label or ID.

        Always `require` something on the next screen afterwards, or a moved icon goes unnoticed.
        """
        self.screen()
        width, height = self.display_size()
        self.device.shell("input", "tap", str(int(width * x)), str(int(height * y)))
        self.settle()

    def scroll_to(self, target: str) -> Node:
        """Scroll down until the target is visible."""
        width, height = self.display_size()
        x, start, end = (str(int(value)) for value in (width / 2, height * 0.7, height * 0.3))
        previous = None
        while (nodes := self.screen()) != previous:
            node = next((node for node in nodes if node.matches(target)), None)
            if node:
                return node
            previous = nodes
            self.device.shell("input", "swipe", x, start, x, end, "400")
            self.settle()
        raise FlowChanged(f"no '{target}' down to the end of the page")

    def back(self) -> None:
        self.press("BACK")

    def press(self, key: str) -> None:
        """Press a key by its Android name without `KEYCODE_`, such as `DPAD_LEFT`."""
        self.device.shell("input", "keyevent", f"KEYCODE_{key}")
        self.settle()

    def type(self, text: str) -> None:
        """Fill in the text field that has the focus and confirm it."""
        self.device.shell("input", "text", shlex.quote(text))
        self.press("ENTER")

    def select(self, target: str, key: str = "DPAD_DOWN") -> None:
        """On a TV, press `key` until the target has the focus, then press OK."""
        previous, stuck = None, 0
        # A remote sometimes needs a second press, but a focus that stays put has reached the end.
        while stuck < 3:
            nodes = self.screen()
            # The focus is often on a row or card, and the target is the label inside it.
            focused = [node for node in nodes if node.focused]
            if focused and any(node.matches(target) and focused[-1].contains(node) for node in nodes):
                self.press("DPAD_CENTER")
                return
            stuck = stuck + 1 if nodes == previous else 0
            previous = nodes
            self.press(key)
        raise FlowChanged(f"{key} never moved the focus to '{target}'")

    def display_size(self) -> tuple[int, int]:
        # An "Override size" line follows the physical one when the user changed the resolution.
        width, height = re.findall(r"(\d+)x(\d+)", self.device.shell("wm", "size"))[-1]
        return int(width), int(height)

    def density(self) -> int:
        return int(re.findall(r"density: (\d+)", self.device.shell("wm", "density"))[-1])

    def activity(self) -> str:
        activities = self.device.shell("dumpsys", "activity", "activities")
        match = re.search(r"topResumedActivity=\S+ \S+ [^/]+/(\S+)", activities)
        return match.group(1) if match else ""

    def screenshot(self, name: str) -> None:
        self.device.screenshot(self.screenshots / f"device-test-{name}.png")

    def restart(self) -> None:
        self.device.cold_start(self.package, 3)

    def check_removed_permissions(self, *permissions: str) -> None:
        dump = self.device.shell("dumpsys", "package", self.package)
        remaining = [name for name in permissions if re.search(rf"{re.escape(name)}\b", dump)]
        self.check("permissions removed", not remaining, ", ".join(remaining))

    def skip(self, reason: str) -> None:
        self.skipped.append(reason)

    def check(self, name: str, passed: object, problem: str) -> None:
        """Record whether a patch still has its effect. The flow continues either way."""
        self.results.append((name, bool(passed), problem))
