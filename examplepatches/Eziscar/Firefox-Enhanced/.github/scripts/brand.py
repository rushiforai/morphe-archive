"""Collects regular Firefox's icon and logo files from Mozilla's source for the branding patch."""
import pathlib, re, shutil, sys

app = pathlib.Path(sys.argv[1]) / "mobile/android/fenix/app/src"
out = pathlib.Path("patches/src/main/resources/firefoxbrand")
files = {}
for f in (app / "release/res").rglob("*"):
    if f.is_file() and f.parent.name.split("-")[0] in ("drawable", "mipmap"):
        files[f"{f.parent.name}/{f.name}"] = f
files["drawable/ic_firefox.xml"] = app / "main/res/drawable/ic_firefox.xml"

listing = []
def save(path, data):
    (out / path).parent.mkdir(parents=True, exist_ok=True)
    (out / path).write_bytes(data)
    listing.append(path)

for path, source in files.items():
    if not path.endswith(".xml"):
        save(path, source.read_bytes())
        continue
    text = source.read_text()
    count = 0
    # Move inline gradients into their own color files, which every resource compiler accepts.
    def extract(match):
        global count
        count += 1
        name = f"ffbrand_{pathlib.Path(path).stem}_{count}"
        gradient = match.group(2).strip().replace(
            "<gradient", '<gradient xmlns:android="http://schemas.android.com/apk/res/android"', 1)
        save(f"color/{name}.xml", gradient.encode())
        return f"\0{match.group(1)}=@color/{name}\0"
    text = re.sub(r'<aapt:attr name="(android:\w+)">(.*?)</aapt:attr>', extract, text, flags=re.S)
    # Turn each marker into an attribute of the tag that contained it.
    def attach(match):
        attrs = re.findall(r"\0(android:\w+)=(@color/\w+)\0", match.group(3))
        body = re.sub(r"\s*\0[^\0]*\0", "", match.group(3))
        added = "".join(f' {k}="{v}"' for k, v in attrs)
        return f"<path{match.group(1)}{added}>{body}</path>"
    text = re.sub(r"<path\b([^>]*?)(?<!/)(>)(.*?)</path>", attach, text, flags=re.S)
    if "\0" in text or "aapt:attr" in text:
        sys.exit(f"Could not convert {path}")
    save(path, text.encode())

(out / "files.txt").write_text("\n".join(listing))
print(len(listing), "branding files")
