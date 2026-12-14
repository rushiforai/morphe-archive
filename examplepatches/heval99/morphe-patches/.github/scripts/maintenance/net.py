"""Small HTTP client: timeouts, bounded retries with jitter, Retry-After, ETag revalidation, request accounting."""
import json
import random
import time
import urllib.error
import urllib.request

USER_AGENT = "heval-morphe-maintenance/1 (+https://github.com/heval99/Heval-Morphe-Patches)"
RETRY_STATUS = {429, 500, 502, 503, 504}


class HttpError(Exception):
    def __init__(self, status, message):
        super().__init__(f"HTTP {status}: {message}")
        self.status = status


class Client:
    """One per run. `etags` is a persisted {url: {"etag": .., "body": ..}} map (304s are free on the GitHub API)."""

    def __init__(self, token=None, etags=None, sleep=time.sleep, opener=None, retries=3, timeout=30,
                 max_wait=60):
        self.token = token
        self.etags = etags if etags is not None else {}
        self.sleep = sleep
        self.opener = opener or urllib.request.urlopen
        self.retries = retries
        self.timeout = timeout
        self.max_wait = max_wait
        self.requests = {}  # host -> count, for the run report

    def _count(self, url):
        host = url.split("/")[2] if "://" in url else url
        self.requests[host] = self.requests.get(host, 0) + 1

    def request(self, url, *, method="GET", data=None, headers=None, cache=False, accept="application/json"):
        hdrs = {"User-Agent": USER_AGENT, "Accept": accept}
        if self.token and url.startswith("https://api.github.com/"):
            hdrs["Authorization"] = f"Bearer {self.token}"
            hdrs["X-GitHub-Api-Version"] = "2022-11-28"
        cached = self.etags.get(url) if cache and method == "GET" else None
        if cached and cached.get("etag"):
            hdrs["If-None-Match"] = cached["etag"]
        hdrs.update(headers or {})
        body = json.dumps(data).encode() if data is not None else None
        if body is not None:
            hdrs["Content-Type"] = "application/json"
        attempt = 0
        while True:
            attempt += 1
            self._count(url)
            req = urllib.request.Request(url, data=body, headers=hdrs, method=method)
            try:
                with self.opener(req, timeout=self.timeout) as resp:
                    text = resp.read().decode("utf-8", errors="replace")
                    etag = resp.headers.get("ETag") if hasattr(resp, "headers") else None
                    if cache and method == "GET" and etag:
                        self.etags[url] = {"etag": etag, "body": text}
                    return text
            except urllib.error.HTTPError as e:
                detail = ""
                try:
                    detail = " ".join(e.read().decode("utf-8", errors="replace").split())[:200]
                except Exception:  # noqa: BLE001 - best effort detail only
                    pass
                finally:
                    e.close()
                if e.code == 304 and cached:
                    return cached["body"]
                if e.code in RETRY_STATUS and attempt <= self.retries:
                    wait = _retry_after(e) or min(self.max_wait, 2 ** attempt + random.uniform(0, 1))
                    self.sleep(min(wait, self.max_wait))
                    continue
                raise HttpError(e.code, detail or e.reason) from None
            except (urllib.error.URLError, TimeoutError, ConnectionError, OSError) as e:
                if attempt <= self.retries:
                    self.sleep(min(self.max_wait, 2 ** attempt + random.uniform(0, 1)))
                    continue
                raise HttpError(0, str(e)) from None

    def json(self, url, **kw):
        text = self.request(url, **kw)
        return json.loads(text) if text else None


def _retry_after(err):
    try:
        value = err.headers.get("Retry-After") if err.headers else None
        return float(value) if value else None
    except (TypeError, ValueError):
        return None
