"""Drive an app's screens for `device_test.py` and record what the patches changed.

Two problems are kept apart, because they need different fixes:

  - a failed `check` means a patch no longer does its job
  - `FlowChanged` means a screen isn't where the flow expects it, so the flow needs an update
"""

from __future__ import annotations

import re
import time
import xml.etree.ElementTree as ElementTree
from dataclasses import dataclass, field
from pathlib import Path
from typing import Protocol

DUMP_PATH = "/sdcard/device-test-ui.xml"
# Android's three-button navigation bar. A tap on a row underneath it hits Home instead.
NAVIGATION_BAR_DP = 48


class FlowChanged(Exception):
    """The app shows something else than the flow expects."""


class Shell(Protocol):
    def shell(self, *command: str) -> str: ...

    def screenshot(self, path: Path) -> None: ...


@dataclass(frozen=True)
class Node:
    text: str
    description: str
    id: str
    package: str
    bounds: tuple[int, int, int, int]

    def matches(self, target: str) -> bool:
        """`#name` matches a resource ID. Anything else matches the whole text or description."""
        if target.startswith("#"):
            return self.id == target[1:]
        return target.casefold() in (self.text.casefold(), self.description.casefold())

    @property
    def center(self) -> tuple[int, int]:
        left, top, right, bottom = self.bounds
        return (left + right) // 2, (top + bottom) // 2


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
        for _ in range(3):
            # uiautomator gives up while a screen is still animating, so try again.
            if "dumped to" in self.device.shell("uiautomator", "dump", DUMP_PATH):
                break
            time.sleep(1)
        else:
            raise FlowChanged("the screen never became idle, so it could not be read")
        nodes = parse_screen(self.device.shell("cat", DUMP_PATH, ";", "rm", DUMP_PATH))
        own = [node for node in nodes if node.package == self.package]
        if not own:
            raise FlowChanged(f"{nodes[0].package if nodes else 'nothing'} is in front of the app")
        return own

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
            x = str(node.center[0])
            self.device.shell(
                "input", "swipe", x, str(int(height * 0.7)), x, str(int(height * 0.4)), "400"
            )
            time.sleep(1)
            node = self.require(target)
            if node.center[1] >= navigation_bar_top:
                raise FlowChanged(f"'{target}' stays under the navigation bar after scrolling")
        self.device.shell("input", "tap", *map(str, node.center))
        time.sleep(1.5)

    def tap_at(self, x: float, y: float) -> None:
        """Tap a point given as shares of the screen, for icons without a label or ID.

        Always `require` something on the next screen afterwards, or a moved icon goes unnoticed.
        """
        self.screen()
        width, height = self.display_size()
        self.device.shell("input", "tap", str(int(width * x)), str(int(height * y)))
        time.sleep(1.5)

    def back(self) -> None:
        self.device.shell("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.5)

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

    def skip(self, reason: str) -> None:
        self.skipped.append(reason)

    def check(self, name: str, passed: object, problem: str) -> None:
        """Record whether a patch still has its effect. The flow continues either way."""
        self.results.append((name, bool(passed), problem))
