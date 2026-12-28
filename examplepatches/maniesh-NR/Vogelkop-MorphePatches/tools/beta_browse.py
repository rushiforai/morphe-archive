"""Test an installed, onboarded Beta on a dedicated Android device over USB.

Force-stops Opera twice and opens two localhost tabs. No install, data reset,
screenshots or persistent logs. Requires an unlocked test device and adb.
"""
import argparse
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import re
import secrets
import subprocess
import threading
import time

from check_beta_startup import BETA, VERSION, check_device


class Page(BaseHTTPRequestHandler):
    def log_message(self, *args):
        pass

    def do_GET(self):
        token, rendered = self.server.challenge
        if self.path == '/' + token:
            body = f"""<!doctype html><title>Opera test</title>
                <h1>Opera Beta test</h1><p>{token}</p>
                <script>
                requestAnimationFrame(() => requestAnimationFrame(() => {{
                    if (document.visibilityState === 'visible' &&
                        document.querySelector('h1').offsetWidth > 0)
                        fetch('/rendered/{token}');
                }}));
                </script>""".encode()
            self.send_response(200)
            self.send_header('Cache-Control', 'no-store')
            self.send_header('Content-Type', 'text/html')
            self.end_headers()
            self.wfile.write(body)
        elif self.path == '/rendered/' + token:
            rendered.set()
            self.send_response(204)
            self.end_headers()
        else:
            self.send_error(404)


def check_installed(shell):
    check_device(shell('getprop', 'ro.product.cpu.abi'),
                 shell('getprop', 'ro.product.cpu.abilist32'),
                 int(shell('getprop', 'ro.build.version.sdk')))
    info = shell('dumpsys', 'package', BETA).split()
    if not {'versionName=' + VERSION, 'versionCode=1910506306'} <= set(info):
        raise RuntimeError('Install the exact Beta 105.1.5290.91889 test build first')


def foreground(shell, pid):
    if not pid or shell('pidof', BETA) != pid:
        raise RuntimeError('Opera process exited or restarted')
    if not any(BETA + '/' in line and 'ResumedActivity' in line
               for line in shell('dumpsys', 'activity', 'activities').splitlines()):
        raise RuntimeError('Opera is not foreground')


def run(serial):
    def adb(*args):
        return subprocess.run(['adb', '-s', serial, *args], text=True, check=True,
                              timeout=45, stdout=subprocess.PIPE).stdout.strip()

    def shell(*args):
        return adb('shell', *args)

    check_installed(shell)
    with ThreadingHTTPServer(('127.0.0.1', 0), Page) as server:
        server.challenge = secrets.token_hex(16), threading.Event()
        port = adb('reverse', '--no-rebind', 'tcp:0', f'tcp:{server.server_port}')
        if not re.fullmatch('[0-9]{1,5}', port):
            raise RuntimeError('adb did not return an allocated port')
        threading.Thread(target=server.serve_forever, daemon=True).start()
        try:
            for attempt in ('startup', 'restart'):
                shell('am', 'force-stop', BETA)
                shell('am', 'start', '-W', '-a', 'android.intent.action.MAIN',
                      '-c', 'android.intent.category.LAUNCHER', '-p', BETA)
                time.sleep(8)
                pid = shell('pidof', BETA)
                foreground(shell, pid)
                token, rendered = server.challenge = secrets.token_hex(16), threading.Event()
                shell('am', 'start', '-W', '-a', 'android.intent.action.VIEW',
                      '-d', f'http://127.0.0.1:{port}/{token}', '-p', BETA)
                if not rendered.wait(45):
                    raise RuntimeError(f'{attempt} failed to confirm a visible test page')
                time.sleep(2)
                foreground(shell, pid)
                print(f'PASS {attempt} and localhost page rendering')
        finally:
            server.shutdown()
            adb('reverse', '--remove', 'tcp:' + port)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('serial', help='Dedicated test device with completed onboarding')
    run(parser.parse_args().serial)
