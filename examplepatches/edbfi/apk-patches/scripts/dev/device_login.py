# SPDX-License-Identifier: AGPL-3.0-or-later
"""Signs a patched app in to Reddit on the guest, with the test account's saved web session.

Reddit refuses its password form when a script fills it in. With the web session of an earlier login by hand, it only
asks to allow access, and the rest is the app's own login: the page, the code and the token request.

    device_login.py login <rif|sync>   signs the installed app in with it
    device_login.py save               saves the session of a login just made by hand in rif (Sync keeps none)

Only for the guest: it never touches the shared device. Prints no account names, cookies or tokens.
"""

import fcntl
import json
import os
import re
import signal
import sqlite3
import subprocess
import sys
import tempfile
import time
import xml.etree.ElementTree as ET
from pathlib import Path

GUEST = "apk-patches-guest"
SERIAL = "127.0.0.1:5601"
PROXY = "apk-patches-login-proxy"
ADDRESS = ("127.0.0.1", "8093")
IMAGE = "mitmproxy/mitmproxy:12.2.1@sha256:743b6cdc817211d64bc269f5defacca8d14e76e647fc474e5c7244dbcb645141"
SCREEN = "/data/local/tmp/login.xml"
PACKAGES = {"rif": "com.andrewshu.android.reddit", "sync": "com.laurencedawson.reddit_sync"}
DATA = Path(os.environ.get("XDG_DATA_HOME") or Path.home() / ".local/share") / "apk-patches"
SESSION = DATA / "accounts/reddit-test/web-session.json"
# The session, what Reddit tells browsers apart by, and the answer to its cookie banner.
COOKIES = ("reddit_session", "loid", "edgebucket", "eu_cookie_opted")
BY_HAND = "Log in by hand in rif on the guest, through scrcpy, and run just device-login-save while rif is open"

# Shell functions for the guest. Apps are forked from the zygotes, each of which sees its own mounts.
CERTIFICATES = """
store=/apex/com.android.conscrypt/cacerts own=/data/local/tmp/login-certificates
everywhere() {
  sh -c "$1" || return 1
  for zygote in $(pidof zygote64 zygote); do nsenter -t $zygote -m -- sh -c "$1" || return 1; done
}
# A process started while the certificates were mounted has mounts of its own, which keep them.
holders() { grep -l "login-certificates[^ ]* $store " /proc/[0-9]*/mountinfo 2>/dev/null; }
# Unmounts them in every process, and deletes them only once none shows them, which would leave it without any.
# One left by a run that was killed may end in //deleted.
distrust() {
  unmount="while grep -q 'login-certificates[^ ]* $store ' /proc/self/mountinfo; do umount -l $store || exit 1; done"
  for attempt in 1 2 3; do
    # One that has ended, or whose mounts another one shared, fails or has nothing left to do.
    for mounts in $(holders); do
      pid=${mounts#/proc/}
      nsenter -t ${pid%/mountinfo} -m -- sh -c "$unmount" 2>/dev/null
    done
    [ -z "$(holders)" ] && break
  done
  left=$(holders)
  [ -z "$left" ] || { echo still mounted: $left >&2; return 1; }
  rm -rf $own
}
"""


class LoginError(Exception):
    """Why the login didn't happen, for whoever runs this."""


def run(*command, data=None, check=True, stderr=subprocess.PIPE):
    result = subprocess.run(command, input=data, stdout=subprocess.PIPE, stderr=stderr)
    if check and result.returncode:
        problem = (result.stderr or b"").decode(errors="replace").strip()[:300]
        raise LoginError(f"{' '.join(command)[:120]} failed: {problem}")
    return result.stdout


def shell(command, check=True):
    return run("adb", "-s", SERIAL, "shell", command, check=check).decode(errors="replace").replace("\r", "")


def as_root(script):
    run("docker", "exec", "-i", GUEST, "sh", "-s", data=(CERTIFICATES + script).encode())


def proxy_output():
    return run("docker", "logs", PROXY, check=False, stderr=subprocess.STDOUT).decode(errors="replace")


def screen():
    """The texts on screen, each with its bounds, or none while the screen moves."""
    dump = shell(f"rm -f {SCREEN}; uiautomator dump {SCREEN} >/dev/null 2>&1 && cat {SCREEN}; rm -f {SCREEN}", check=False)
    try:
        root = ET.fromstring(dump)
    except ET.ParseError:
        return []
    texts = []
    for node in root.iter("node"):
        text = f"{node.get('text') or ''} {node.get('content-desc') or ''}".strip()
        if text:
            texts.append((text, tuple(map(int, re.findall(r"\d+", node.get("bounds"))))))
    return texts


def find(texts, pattern):
    """The bounds of the first text that matches in full and is visible: one scrolled out of view has no height."""
    return next((b for text, b in texts if re.fullmatch(pattern, text) and b[3] - b[1] >= 40), None)


def tap(bounds):
    shell(f"input tap {(bounds[0] + bounds[2]) // 2} {(bounds[1] + bounds[3]) // 2}")


def wait(pattern, what, seconds=12):
    """The texts on screen once one of them matches."""
    end = time.monotonic() + seconds
    while time.monotonic() < end:
        texts = screen()
        if find(texts, pattern):
            return texts
        time.sleep(0.3)
    raise LoginError(f"{what} didn't show")


def tap_when_shown(pattern, what):
    tap(find(wait(pattern, what), pattern))


def check_guest(package):
    label = run("docker", "inspect", "-f", '{{index .Config.Labels "app.edbfi.apk-patches.guest"}}', GUEST, check=False)
    if label.strip() != b"true":
        raise LoginError("The guest isn't running: just device-guest")
    run("adb", "connect", SERIAL)
    if f"package:{package}\n" not in shell(f"pm list packages {package}"):
        raise LoginError(f"{package} isn't installed on the guest")


def saved_session():
    return json.loads(SESSION.read_text()) if SESSION.is_file() else None


def web_cookies(package):
    """The Reddit cookies the app's WebView has stored, with a value and an end date."""
    with tempfile.TemporaryDirectory() as scratch:
        database = Path(scratch, "Cookies")
        database.write_bytes(run("docker", "exec", GUEST, "cat", f"/data/data/{package}/app_webview/Default/Cookies", check=False))
        try:
            rows = sqlite3.connect(database).execute(
                "SELECT name, value, is_httponly, expires_utc FROM cookies"
                " WHERE host_key IN ('.reddit.com', 'www.reddit.com') AND value != '' AND expires_utc > 0"
            ).fetchall()
        except sqlite3.DatabaseError:
            return {}, 0
    cookies = {name: {"value": value, "http_only": bool(http_only)} for name, value, http_only, _ in rows if name in COOKIES}
    # Chromium counts microseconds from 1601.
    return cookies, next((int(end / 1_000_000 - 11_644_473_600) for name, _, _, end in rows if name == "reddit_session"), 0)


def save(package):
    before = (saved_session() or {"cookies": {}})["cookies"].get("reddit_session")
    # The WebView stores its cookies up to half a minute after a login, as long as the app runs. Until then an earlier
    # login's may be there.
    end = time.monotonic() + 40
    cookies, expires = web_cookies(package)
    while cookies.get("reddit_session") in (None, before) and time.monotonic() < end:
        time.sleep(2)
        cookies, expires = web_cookies(package)
    if "reddit_session" not in cookies:
        raise LoginError(f"rif has no Reddit login to save. {BY_HAND}")
    if cookies["reddit_session"] == before:
        raise LoginError("rif still has the session that is saved already")
    SESSION.parent.mkdir(mode=0o700, parents=True, exist_ok=True)
    SESSION.parent.chmod(0o700)
    # Made anew, readable by its owner alone, and put in place whole.
    descriptor, new = tempfile.mkstemp(dir=SESSION.parent)
    with open(descriptor, "w") as file:
        json.dump({"cookies": cookies, "expires": expires}, file)
    Path(new).replace(SESSION)
    print(f"Saved a session that lasts until {time.strftime('%Y-%m-%d', time.localtime(expires))}.")


def check_session():
    session = saved_session()
    if session is None:
        raise LoginError(f"There is no saved session. {BY_HAND}")
    days = (session["expires"] - time.time()) / 86400
    if days <= 0:
        raise LoginError(f"The saved session has ended. {BY_HAND}")
    if days < 14:
        print(f"The saved session ends in {days:.0f} days. {BY_HAND}")


def start_proxy():
    """Starts a proxy in the guest's network that reads Reddit's website and API alone, and makes Android trust it."""
    addon = Path(__file__).resolve().with_name("reddit_session.py")
    run("docker", "run", "-d", "--name", PROXY, "--network", f"container:{GUEST}", "--user", f"{os.getuid()}:{os.getgid()}",
        "-e", "HOME=/tmp", "-v", f"{SESSION}:/session.json:ro", "-v", f"{addon}:/addon.py:ro", "--entrypoint", "mitmdump", IMAGE,
        "-q", "--set", "confdir=/tmp/mitmproxy", "--listen-host", ADDRESS[0], "--listen-port", ADDRESS[1],
        "--allow-hosts", r"^(www|oauth)\.reddit\.com:443$", "-s", "/addon.py")
    for _ in range(40):
        if "session ready" in proxy_output():
            break
        time.sleep(0.25)
    else:
        raise LoginError(f"The login proxy didn't start: {proxy_output()[-300:]}")
    certificate = run("docker", "exec", PROXY, "cat", "/tmp/mitmproxy/mitmproxy-ca-cert.pem")
    name = run("openssl", "x509", "-subject_hash_old", "-noout", data=certificate).decode().strip()
    as_root(f"""set -e
mkdir $own; cp $store/* $own/
cat > $own/{name}.0 <<'PEM'
{certificate.decode()}PEM
chmod 755 $own; chmod 644 $own/*; chcon -R u:object_r:system_security_cacerts_file:s0 $own
everywhere "mount --bind $own $store"
""")
    shell(f"settings put global http_proxy {':'.join(ADDRESS)}")


def clean_up(package, proxy):
    """Puts the guest back, each step whatever became of the others, and returns what didn't work."""
    # Not deleted when there was none: Android would go on using the last one.
    settings = f"am force-stop {package}; rm -f {SCREEN}; settings put global http_proxy {proxy}; settings get global http_proxy"
    steps = {
        "removing the login proxy": lambda: run("docker", "rm", "-f", PROXY),
        "restoring Android's proxy": lambda: shell(settings).strip() == proxy or fail(),
        "removing the login proxy's certificate": lambda: as_root("distrust"),
    }

    def fail():
        raise LoginError("Android kept another one")

    problems = []
    for what, step in steps.items():
        try:
            step()
        except (LoginError, OSError) as problem:
            problems.append(f"{what}: {problem}")
    return problems


def pass_first_start(ready, button):
    """Taps this button of the introductions and news an app shows at its first start, until it has been ready for a moment."""
    end = time.monotonic() + 40
    was_ready = False
    while time.monotonic() < end:
        texts = screen()
        if shown := find(texts, button):
            tap(shown)
            was_ready = False
        elif find(texts, ready):
            if was_ready:
                return
            was_ready = True
        time.sleep(0.7)
    raise LoginError(f"The app's first start didn't reach {ready}")


def open_login(app, package):
    shell(f"am force-stop {package}")
    # In a new task: a dialog of Android's, such as its account list, would stay on top of the old one.
    start = "am start --activity-clear-task -n"
    if app == "rif":
        shell(f"{start} {package}/.MainActivity")
        pass_first_start("More options", "DONE")
        tap_when_shown("More options", "rif's menu")
        tap_when_shown("Login", "Login in rif's menu, which a signed-in rif lacks,")
        texts = wait("AGREE|Add account", "rif's login warning")
        # Android offers the accounts rif has, also after its data is cleared.
        if another := find(texts, "Add account"):
            tap(another)
            tap_when_shown("OK", "OK in the account list")
        tap_when_shown("AGREE", "rif's login warning")
    else:
        shell(f"{start} {package}/.ui.activities.HomeActivity.Default")
        pass_first_start("Posts", "Next|Accept|Finish")
        # Opens the drawer, on the 1080x2400 screen that device.sh sets.
        shell("input tap 70 146")
        tap_when_shown("Add account", "Add account in Sync's drawer")


def allow_access():
    before = None
    end = time.monotonic() + 45
    while time.monotonic() < end:
        texts = screen()
        accept = find(texts, "Accept")
        if banner := find(texts, "Reject Optional Cookies"):
            tap(banner)
        elif accept and accept == before:
            # Only once the page holds still.
            tap(accept)
            return
        elif find(texts, "Log In"):
            raise LoginError(f"Reddit asks for the password: the saved session has ended. {BY_HAND}")
        elif not accept and any("would like to connect" in text for text, _ in texts):
            # Scrolls down to the button, on the same screen.
            shell("input swipe 540 1700 540 900 250")
        before = accept
        time.sleep(0.4)
    raise LoginError("Reddit's page to allow access didn't show")


def wait_for_account(package):
    """Waits until the app has its token and has read its account with it, which it then stores."""
    end = time.monotonic() + 30
    while time.monotonic() < end:
        output = proxy_output()
        if refused := re.search(r"token refused \(\d+\)", output):
            raise LoginError(f"Reddit didn't take the app's login: {refused[0]}")
        if "token granted" in output and "account read" in output.split("token granted", 1)[1]:
            time.sleep(3)
            if not shell(f"pidof {package}", check=False).strip():
                raise LoginError("The app closed as it stored the account")
            return
        time.sleep(0.5)
    raise LoginError("The app didn't get its token and account after access was allowed")


def login(app, package):
    # A proxy someone else set in Android is put back afterwards.
    proxy = shell("settings get global http_proxy").strip()
    if proxy in ("", "null", ":".join(ADDRESS)):
        proxy = ":0"
    try:
        # What a run that was killed may have left.
        run("docker", "rm", "-f", PROXY, check=False)
        as_root("distrust")
        check_session()
        start_proxy()
        open_login(app, package)
        allow_access()
        wait_for_account(package)
    finally:
        for number in (signal.SIGINT, signal.SIGTERM, signal.SIGHUP):
            signal.signal(number, signal.SIG_IGN)
        problems = clean_up(package, proxy)
        for problem in problems:
            print(f"The guest isn't as it was, {problem}", file=sys.stderr)
    if problems:
        raise LoginError(f"{app} is signed in, but run just device-guest-remove before other checks")
    print(f"{app} is signed in on the guest.")


def main():
    arguments = sys.argv[1:]
    if arguments != ["save"] and not (len(arguments) == 2 and arguments[0] == "login" and arguments[1] in PACKAGES):
        sys.exit("Usage: device_login.py login <rif|sync>, or save")
    app = "rif" if arguments == ["save"] else arguments[1]
    # Python skips its clean-up when it is ended by these.
    for number in (signal.SIGTERM, signal.SIGHUP):
        signal.signal(number, lambda *_: sys.exit("Stopped"))
    DATA.mkdir(mode=0o700, parents=True, exist_ok=True)
    with open(DATA / "device-login.lock", "w") as lock:
        try:
            fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        except BlockingIOError:
            sys.exit("Another device login is running")
        try:
            check_guest(PACKAGES[app])
            if arguments == ["save"]:
                save(PACKAGES[app])
            else:
                login(app, PACKAGES[app])
        except LoginError as problem:
            sys.exit(str(problem))
        except KeyboardInterrupt:
            sys.exit("Stopped")


if __name__ == "__main__":
    main()
