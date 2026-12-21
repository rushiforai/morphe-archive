"""D1: every web address the extension's code names is on a host its registry lists, and none goes out in the clear.

The registry's destinations (Registry.kt, `Destination("host", …)`) are what the settings show as each feature's hosts,
what the README lists, and what a viewer reads before turning a feature on. A new address in the code that no feature
lists would talk to a host the viewer was never told of (QA 1.1.0, R1a). This reads the string literals of the
extension's sources (comments left out) for http(s) and ws(s) addresses, a regular expression's escaped dots read as
dots, and reports:

- an address over plain http or ws,
- a host that no feature lists, unless it is a page ViolaTV only opens (LINKS: the browser or Twitch shows it, ViolaTV
  fetches nothing from it).

Hosts an answer names at run time (the emote services' image hosts, Twitch's video hosts) are no literals: EmoteSets
holds the image hosts to the registry's, and gate T1 (netlog) compares what a device reached.

usage: hosts.py <java source root> <Registry.kt>
"""
import pathlib
import re
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from retry import strip  # noqa: E402

# Pages the code only opens (an Intent to view them), with where: no ViolaTV request goes to them.
LINKS = {
    "github.com": "the bug form and the release page, opened in the browser (core/Report, core/Update)",
    "status.cdn-perfprod.com": "PerfProd's public uptime page, opened in the browser from the proxy health card (ads/PlaylistProxy, ui/SettingsActivity)",
    "www.twitch.tv": "a channel's link, opened in this app (the icon's shortcuts, the notifications, the digest's card)",
    "clips.twitch.tv": "a clip's link, opened in this app (the digest's card)",
}
# The scheme in any case, then all up to the path: a host comes after a user's part ("listed.example:pw@elsewhere/") and
# before a port.
ADDRESS = re.compile(r"\b(https?|wss?)://((?:[A-Za-z0-9._~:/!$&'()*+,;=-]*@)?[A-Za-z0-9.-]*)", re.IGNORECASE)
DESTINATION = re.compile(r'Destination\(\s*"([^"]+)"')


def registry_hosts(text):
    return set(DESTINATION.findall(text))


def literals(src):
    """(line, text) of each string literal of [src], comments left out."""
    kept, blanked = strip(src)
    for match in re.finditer(r'"( *)"', blanked):
        yield src.count("\n", 0, match.start()) + 1, kept[match.start(1):match.end(1)]


def addresses(src):
    """(line, scheme, host) of each address in the string literals of [src]."""
    for line, text in literals(src):
        for match in ADDRESS.finditer(text.replace("\\\\.", ".")):
            yield line, match.group(1).lower(), match.group(2).rsplit("@", 1)[-1].lower().rstrip(".")


def problems(name, src, hosts):
    found = []
    for line, scheme, host in addresses(src):
        if not host:
            continue
        if scheme in ("http", "ws"):
            found.append(f"{name}:{line}: {scheme}://{host} goes out in the clear")
        elif host not in hosts and host not in LINKS:
            found.append(f"{name}:{line}: {host} is in no feature's destinations (Registry.kt)")
    return found


def findings(root, registry):
    hosts = registry_hosts(pathlib.Path(registry).read_text(encoding="utf-8"))
    found = []
    for path in sorted(pathlib.Path(root).rglob("*.java")):
        found += problems(path.relative_to(root).as_posix(), path.read_text(encoding="utf-8"), hosts)
    return found


def main(argv):
    if len(argv) != 3:
        print(__doc__)
        return 2
    files = sorted(pathlib.Path(argv[1]).rglob("*.java"))
    hosts = registry_hosts(pathlib.Path(argv[2]).read_text(encoding="utf-8"))
    if not files or not hosts:
        print(f"D1: nothing to check ({len(files)} Java files, {len(hosts)} registry hosts)")
        return 2
    found = findings(argv[1], argv[2])
    for problem in found:
        print(problem)
    print(f"D1: {len(found)} addresses off the registry or in the clear")
    return 1 if found else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
