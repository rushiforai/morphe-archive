"""The page: template.html with Leaflet, the borders and the points put into it, so that it opens by a double click."""
import json
import pathlib

HERE = pathlib.Path(__file__).resolve().parent


def html(data, borders):
    def embed(text):  # as JSON in a script element
        return text.replace("<", "\\u003c").replace("\u2028", "\\u2028").replace("\u2029", "\\u2029")

    parts = {
        "LEAFLET_CSS": (HERE / "leaflet/leaflet.css").read_text("utf-8"),
        "LEAFLET_JS": (HERE / "leaflet/leaflet.js").read_text("utf-8").replace("//# sourceMappingURL=leaflet.js.map", ""),
        "LEAFLET_LICENCE": (HERE / "leaflet/LICENSE").read_text("utf-8").replace("&", "&amp;").replace("<", "&lt;"),
        "BORDERS": embed(borders.read_text("utf-8")),
        "POINTS": embed(json.dumps(data, ensure_ascii=False, separators=(",", ":"))),
    }
    out = (HERE / "template.html").read_text("utf-8")
    for name, text in parts.items():
        before, after = out.split("{{" + name + "}}")
        out = before + text + after
    return out
