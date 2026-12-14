"""GitHub issue reads and writes. In dry-run every write is recorded as a planned action and nothing is sent."""
from urllib.parse import quote

API = "https://api.github.com"


class GitHub:
    def __init__(self, client, repo, live=False):
        self.client = client
        self.repo = repo
        self.live = live
        self.planned = []  # writes, in order; in live mode they were also sent

    # ---------------------------------------------------------------- reads
    def _paged(self, path, limit=500):
        out, page = [], 1
        while len(out) < limit:
            sep = "&" if "?" in path else "?"
            batch = self.client.json(f"{API}/repos/{self.repo}/{path}{sep}per_page=100&page={page}")
            if not batch:
                break
            out.extend(batch)
            if len(batch) < 100:
                break
            page += 1
        return out[:limit]

    def open_issues(self):
        """Open issues (pull requests filtered out)."""
        return [i for i in self._paged("issues?state=open") if "pull_request" not in i]

    def bot_issues(self, creator="github-actions[bot]"):
        return [i for i in self._paged(f"issues?state=all&creator={quote(creator)}", limit=200)
                if "pull_request" not in i]

    def comments(self, number):
        return self._paged(f"issues/{number}/comments", limit=300)

    def pulls(self, head=None):
        owner = self.repo.split("/")[0]
        q = f"pulls?state=open&head={quote(owner + ':' + head)}" if head else "pulls?state=open"
        return self._paged(q, limit=100)

    # ---------------------------------------------------------------- writes
    def _write(self, action, method, path, data):
        rec = {"action": action, "path": path, **{k: v for k, v in data.items() if k != "body"},
               "body_chars": len(data.get("body", "") or "")}
        if action == "comment":
            rec["text"] = data.get("body")  # short; shown in the dry-run summary for review
        self.planned.append(rec)
        if not self.live:
            return None
        return self.client.json(f"{API}/repos/{self.repo}/{path}", method=method, data=data)

    def create_issue(self, title, body, labels=()):
        return self._write("create_issue", "POST", "issues", {"title": title, "body": body, "labels": list(labels)})

    def edit_issue(self, number, body):
        return self._write("edit_issue", "PATCH", f"issues/{number}", {"body": body})

    def comment(self, number, body):
        return self._write("comment", "POST", f"issues/{number}/comments", {"body": body})

    def add_labels(self, number, labels):
        return self._write("add_labels", "POST", f"issues/{number}/labels", {"labels": list(labels)})
