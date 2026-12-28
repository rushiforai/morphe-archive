"""Presses watch buttons and takes screenshots while the phone app is connected to the watch emulator.

Usage: watch.py up select:900 wait:1 shot:/tmp/screen.ppm
select:900 holds the button for 900 ms. Needs the relay that start.sh runs.
"""
import json
import pathlib
import socket
import sys
import time

BUTTONS = {"back": 1, "up": 2, "select": 4, "down": 8}
BUTTON_PORT = 8789
platform = (pathlib.Path(__file__).parent / "build" / "platform").read_text().strip()


def press(name, milliseconds):
    with socket.create_connection(("127.0.0.1", BUTTON_PORT)) as relay:
        relay.sendall(f"{BUTTONS[name]} {milliseconds}\n".encode())
        if relay.recv(16) != b"ok\n":
            sys.exit("The watch isn't connected to the phone app.")
    time.sleep(0.35)


def screenshot(path):
    with open("/tmp/pb-emulator.json") as file:
        emulator = next(iter(json.load(file)[platform].values()))
    with socket.create_connection(("127.0.0.1", emulator["qemu"]["monitor"])) as monitor:
        monitor.sendall(f"screendump {path}\n".encode())
        time.sleep(0.5)


for action in sys.argv[1:]:
    name, _, value = action.partition(":")
    if name == "shot":
        screenshot(value)
    elif name == "wait":
        time.sleep(float(value))
    else:
        press(name, int(value or 100))
