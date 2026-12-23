#!/usr/bin/env python3
"""Opens live channels in Twitch's native theatre over and over, on a device changed between rounds (issue 142).

Usage (through bin/test-twitch-theatre): theatre_loop.py [--rounds N] [--serial SERIAL] [--package ID]
The patched app has to be installed, with Use native player on (its default). Each round changes something that differs
between phones (screen size, density, font size, dark mode, a notch, the navigation bar, animations, activities that
aren't kept), opens a live channel signed out, turns the screen, leaves for picture-in-picture, comes back and closes it.
Fails when the app's process died, Android recorded a crash, or Lurk skipped something of its own that failed.
Everything changed on the device is put back.
"""
import argparse
import json
import re
import subprocess
import sys
import time
import urllib.request

CLIENT = 'kd1unb4b3q4t58fwlpcbzcbnm76a8fp'  # Twitch's own app
THEATRE = re.compile(r'app:id/(theatre_root_container|player_and_chat_vertical_container|chat_wrapper)\b')
SHAPES = [
    ('as it is', []),
    ('1080x2246, 440 dpi, with a notch', ['wm size 1080x2246', 'wm density 440', 'cmd overlay enable --user 0 {tall}']),
    ('large text and dark mode', ['settings put system font_scale 2.0', 'cmd uimode night yes']),
    ('small 720x1280 screen', ['wm size 720x1280', 'wm density 320', 'settings put system font_scale 0.85']),
    ('activities not kept, no animations', ['settings put global always_finish_activities 1',
        'settings put global animator_duration_scale 0', 'settings put global transition_animation_scale 0']),
    ('largest display size, three buttons', ['wm density 560', 'cmd overlay enable-exclusive --category {buttons}']),
]
TALL = 'com.android.internal.display.cutout.emulation.tall'
BUTTONS = 'com.android.internal.systemui.navbar.threebutton'
GESTURES = 'com.android.internal.systemui.navbar.gestural'
RESTORE = ['wm size reset', 'wm density reset', 'settings put system font_scale 1.0', 'cmd uimode night no',
           'settings put global always_finish_activities 0', 'settings put global animator_duration_scale 1',
           'settings put global transition_animation_scale 1', 'settings put system user_rotation 0',
           'settings put system accelerometer_rotation 1', f'cmd overlay disable --user 0 {TALL}']


class Device:
    def __init__(self, serial, package):
        self.serial, self.package = serial, package

    def shell(self, command, timeout=40):
        done = subprocess.run(['adb', '-s', self.serial, 'shell', command], capture_output=True, text=True,
                              errors='replace', timeout=timeout)
        return done.stdout + done.stderr

    def pid(self):
        return self.shell(f'pidof {self.package}').strip()

    def theatre(self):
        return bool(THEATRE.search(self.shell('dumpsys activity top')))

    def wait(self, wanted, seconds):
        end = time.time() + seconds
        while time.time() < end:
            if wanted():
                return True
            time.sleep(1)
        return False


def channels(count):
    body = json.dumps({'query': 'query { streams(first: %d) { edges { node { broadcaster { login } } } } }' % count})
    request = urllib.request.Request('https://gql.twitch.tv/gql', data=body.encode(),
                                     headers={'Client-ID': CLIENT, 'Content-Type': 'application/json'})
    with urllib.request.urlopen(request, timeout=20) as answer:
        edges = json.load(answer)['data']['streams']['edges']
    return [edge['node']['broadcaster']['login'] for edge in edges if edge['node'].get('broadcaster')]


def play(device, channel):
    """One visit: portrait, landscape, picture-in-picture, back, close. Returns what went wrong."""
    device.shell('settings put system accelerometer_rotation 0; settings put system user_rotation 0')
    device.shell(f'am start -W -a android.intent.action.VIEW -d https://www.twitch.tv/{channel} {device.package}')
    if not device.wait(device.theatre, 40):
        return 'the native theatre did not open'
    pid = device.pid()
    steps = [('playing', 'true', 6), ('landscape', 'settings put system user_rotation 1', 5),
             ('chat hidden or shown again', 'input keyevent KEYCODE_BACK', 3), ('portrait', 'settings put system user_rotation 0', 4),
             ('left for home', 'input keyevent KEYCODE_HOME', 5),
             ('opened again', f'am start -W -a android.intent.action.VIEW -d https://www.twitch.tv/{channel} {device.package}', 6),
             ('closed', 'input keyevent KEYCODE_BACK', 2)]
    for name, command, seconds in steps:
        device.shell(command)
        time.sleep(seconds)
        now = device.pid()
        if now != pid:
            return f'the app\'s process ended: {name} ({pid} to {now or "none"})'
    return None


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--rounds', type=int, default=len(SHAPES))
    parser.add_argument('--serial', default='emulator-5580')
    parser.add_argument('--package', default='tv.twitch.android.app')
    options = parser.parse_args()
    device = Device(options.serial, options.package)
    if not device.shell(f'pm path {options.package}').startswith('package:'):
        sys.exit(f'error: {options.package} is not installed on {options.serial}')
    navigation = GESTURES if f'[x] {GESTURES}' in device.shell('cmd overlay list --user 0') else BUTTONS
    live, failures = channels(30), []
    try:
        for number in range(options.rounds):
            name, commands = SHAPES[number % len(SHAPES)]
            for command in RESTORE + commands:
                device.shell(command.format(tall=TALL, buttons=BUTTONS))
            device.shell(f'am force-stop {options.package}; logcat -c; logcat -b crash -c')
            for channel in (live[number % len(live)], live[(number + 7) % len(live)]):
                wrong = play(device, channel)
                crash = re.search(r'FATAL EXCEPTION.*?(?=\n\S+ \S+ +\d+ +\d+ E AndroidRuntime: \tat )', device.shell('logcat -b crash -d'), re.S)
                skipped = [line.split('lurk')[-1].strip(' :') for line in device.shell('logcat -d -s lurk:W').splitlines()
                           if 'failed and was skipped' in line]
                if crash:
                    wrong = f'{wrong or "crash"}: ' + ' | '.join(line.split('AndroidRuntime: ')[-1] for line in crash.group().splitlines())
                for each in skipped + ([wrong] if wrong else []):
                    failures.append(f'{name}, {channel}: {each}')
                print(f'  {"FAIL" if wrong or skipped else "ok  "} {name}: {channel}{": " + str(wrong or skipped) if wrong or skipped else ""}', flush=True)
                if wrong:
                    break
    finally:
        for command in RESTORE + [f'cmd overlay enable-exclusive --category {navigation}']:
            device.shell(command)
    if failures:
        sys.exit('FAILED:\n  ' + '\n  '.join(failures))
    print(f'PASS: {options.rounds} rounds in the native theatre without a crash or a skipped hook')


if __name__ == '__main__':
    main()
