"""Check repository-relative links and anchors in project Markdown without network access."""
from functools import lru_cache
from pathlib import Path
import re
import sys
from urllib.parse import unquote, urlsplit

ROOT = Path(__file__).resolve().parents[1]
LINK = re.compile(r"""\]\(\s*<?([^>\s)]+)|(?:href|src|srcset)=["']([^"']+)["']""")
FENCE = re.compile(r"^\s*(?:\x60{3,}|~{3,})")


def prose(path):
    in_code = False
    for number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        if FENCE.match(line):
            in_code = not in_code
        elif not in_code:
            yield number, line


@lru_cache(maxsize=None)
def anchors(path):
    ids = set()
    for _, line in prose(path):
        ids.update(re.findall(r"""<a\s+(?:id|name)=["']([^"']+)""", line))
        header = re.match(r"^#{1,6}\s+(.+)", line)
        if header:
            title = re.sub(r"\[([^]]+)\]\([^)]+\)", r"\1", header[1])
            base = re.sub(r"[^\w\- ]", "", title.strip().lower()).replace(" ", "-")
            slug, i = base, 0
            while slug in ids:
                i += 1
                slug = f"{base}-{i}"
            ids.add(slug)
    return ids


def problems(path, root=ROOT):
    for number, line in prose(path):
        for match in LINK.finditer(line):
            link = match[1] or match[2]
            url = urlsplit(link)
            if url.scheme or url.netloc:
                continue
            rel = unquote(url.path)
            target = path if not rel else (
                root / rel.lstrip("/") if rel.startswith("/") else path.parent / rel
            ).resolve()
            if not target.is_relative_to(root) or not target.exists():
                yield f"{path.relative_to(root)}:{number}: missing target {link}"
            elif url.fragment and target.suffix.lower() == ".md" and target.is_file():
                if unquote(url.fragment) not in anchors(target):
                    yield f"{path.relative_to(root)}:{number}: missing anchor {link}"


if __name__ == "__main__":
    files = sorted(ROOT.glob("*.md"))
    for folder in (".github", "docs", "engineering"):
        files.extend(sorted((ROOT / folder).rglob("*.md")))
    errors = [problem for path in files for problem in problems(path)]
    print(f"Checked {len(files)} Markdown files, {len(errors)} broken local links")
    if errors:
        sys.exit("\n".join(errors))
