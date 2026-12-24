# SPDX-License-Identifier: AGPL-3.0-or-later
"""mitmproxy addon for device_login.py: gives an app's login page a saved Reddit web session.

Reddit then skips its password form and only asks to allow access. The page gets the cookies with its own request and
answer, so an app that clears its cookies first has them too. They have no end date, so they are not for keeping. Prints
only that it is ready and whether the app got its token and its account.
"""

import json

with open("/session.json") as file:
    COOKIES = json.load(file)["cookies"]


def running():
    print("session ready", flush=True)


def is_login_page(flow):
    path = flow.request.path.split("?")[0].rstrip("/")
    return flow.request.pretty_host == "www.reddit.com" and path in ("/api/v1/authorize", "/api/v1/authorize.compact")


def request(flow):
    if is_login_page(flow):
        for name, cookie in COOKIES.items():
            flow.request.cookies[name] = cookie["value"]


def response(flow):
    path = flow.request.path.split("?")[0]
    if is_login_page(flow):
        for name, cookie in COOKIES.items():
            http_only = "; HttpOnly" if cookie["http_only"] else ""
            flow.response.headers.add("Set-Cookie", f"{name}={cookie['value']}; Domain=.reddit.com; Path=/; Secure{http_only}")
    elif path == "/api/v1/access_token" and "grant_type=authorization_code" in (flow.request.get_text() or ""):
        # Reddit also answers 200 with an error.
        granted = '"access_token"' in (flow.response.get_text() or "")
        print("token granted" if granted else f"token refused ({flow.response.status_code})", flush=True)
    elif path.rstrip("/") in ("/api/v1/me", "/api/v1/me.json") and flow.response.status_code == 200:
        print("account read", flush=True)
