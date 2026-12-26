# SPDX-License-Identifier: AGPL-3.0-or-later
"""Load catalog/<app>.toml, check its shape, and give what each ecosystem's bundle must hold.

A catalog lists an app's patches once, for every ecosystem in its compatibility. See AGENTS.md, Catalog. Its keys:

[app]                   name, package
[app.compatibility]     per ecosystem: label ("Tested version" or "Compatible version"), versions, optional codes
[[patch]]               id, area (AREAS), name, description, default, reseam_id (iff the app is in reseam), and with options
                        options_text: Markdown that names each of them in backticks
[[patch.option]]        id, title, description, default (a string), keys (each ecosystem's option key)
[[note]]                title, text (Markdown)
[[known_issue]]         symptom, cause
"""

import re
import tomllib
from dataclasses import dataclass
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
CATALOG = ROOT / "catalog"
ECOSYSTEMS = ("morphe", "reseam")
LABELS = {"morphe": "Morphe", "reseam": "Reseam"}
AREAS = ("ads", "api", "media", "links", "layout", "features")
ID = re.compile(r"[a-z][a-z0-9]*")


class CatalogError(ValueError):
    pass


def require(condition: bool, problem: str) -> None:
    if not condition:
        raise CatalogError(problem)


@dataclass(frozen=True)
class Option:
    """An option as one ecosystem's bundle declares it: a required string."""

    id: str
    key: str
    title: str
    description: str
    default: str


@dataclass(frozen=True)
class Patch:
    """A patch as one ecosystem's bundle declares it."""

    id: str
    name: str
    description: str
    default: bool
    options: tuple[Option, ...]
    reseam_id: str | None


@dataclass(frozen=True)
class App:
    id: str
    data: dict

    @property
    def name(self) -> str:
        return self.data["app"]["name"]

    @property
    def package(self) -> str:
        return self.data["app"]["package"]

    @property
    def patches(self) -> list[dict]:
        return self.data.get("patch", [])

    def ecosystems(self) -> list[str]:
        return [ecosystem for ecosystem in ECOSYSTEMS if ecosystem in self.data["app"]["compatibility"]]

    def compatibility(self, ecosystem: str) -> dict:
        return self.data["app"]["compatibility"][ecosystem]

    def view(self, ecosystem: str) -> list[Patch]:
        """The patches this ecosystem's bundle must hold for the app."""
        return [
            Patch(
                id=patch["id"],
                name=patch["name"],
                description=patch["description"],
                default=patch["default"],
                options=tuple(
                    Option(
                        id=option["id"],
                        key=option["keys"][ecosystem],
                        title=option["title"],
                        description=option["description"],
                        default=option["default"],
                    )
                    for option in patch.get("option", [])
                ),
                reseam_id=patch.get("reseam_id"),
            )
            for patch in self.patches
        ]


def single_line(value: object) -> bool:
    return isinstance(value, str) and "\n" not in value and "\r" not in value


def one_line(value: str) -> bool:
    """Whether value has no other whitespace than single spaces between words, and nothing XML can't hold."""
    return value.isprintable() and value == " ".join(value.split())


def heading_slug(value: str) -> str:
    """Approximate GitHub's slug for the literal text shown in a heading."""
    value = " ".join(value.split())
    return re.sub(r"[^\w -]", "", value.lower()).replace(" ", "-")


def check(app: App) -> None:
    """Fail on a catalog that doesn't follow the schema."""
    where = f"catalog/{app.id}.toml"
    data = app.data
    require(set(data) <= {"app", "patch", "known_issue", "note"}, f"{where}: unknown top-level key")
    info = data.get("app", {})
    require(set(info) == {"name", "package", "compatibility"}, f"{where}: [app] needs name, package and compatibility")
    require(bool(app.ecosystems()) and set(info["compatibility"]) <= set(ECOSYSTEMS),
            f"{where}: [app.compatibility] needs ecosystems from {ECOSYSTEMS}")
    for ecosystem, versions in info["compatibility"].items():
        require(set(versions) <= {"label", "versions", "codes"} and versions.get("label") in
                ("Tested version", "Compatible version") and versions.get("versions"),
                f"{where}: {ecosystem} compatibility needs a label and versions")
    require(single_line(app.name) and bool(app.name.strip()), f"{where}: app.name must be non-empty single-line text")
    headings = {"app-versions", "patches"}
    # Check user-supplied headings once all optional sections have been discovered.
    titles = [(app.name, f"{where}: app.name")]
    ids, reseam_ids, names = set(), set(), set()
    for patch in app.patches:
        label = f'{where}: patch {patch.get("id")!r}'
        allowed = {"id", "area", "name", "description", "default", "reseam_id", "option", "options_text"}
        require(set(patch) <= allowed, f"{label}: unknown key {sorted(set(patch) - allowed)}")
        require(ID.fullmatch(patch.get("id", "")) is not None and patch["id"] not in ids, f"{label}: bad or repeated id")
        ids.add(patch["id"])
        require(patch.get("area") in AREAS, f"{label}: area must be one of {AREAS}")
        require(single_line(patch.get("name")) and bool(patch["name"].strip()), f"{label}: needs a name")
        require(isinstance(patch.get("description"), str) and patch["description"].endswith("."),
                f"{label}: description must be a sentence")
        require(type(patch.get("default")) is bool, f"{label}: default must be true or false")
        require(patch["name"] not in names, f"{label}: the app already has a patch named {patch['name']!r}")
        names.add(patch["name"])
        require(("reseam" in app.ecosystems()) == ("reseam_id" in patch), f"{label}: reseam_id iff the app is in reseam")
        if "reseam_id" in patch:
            require(isinstance(patch["reseam_id"], str) and patch["reseam_id"] not in reseam_ids,
                    f"{label}: bad or repeated reseam_id")
            # Reseam's patch id is the Kotlin package and property, so its package follows the catalog's area and id.
            prefix = f'app.edbfi.patches.{app.id}.{patch["area"]}.{patch["id"]}.'
            require(patch["reseam_id"].startswith(prefix) and patch["reseam_id"][len(prefix):].isidentifier(),
                    f"{label}: reseam_id must be {prefix}<property>")
            reseam_ids.add(patch["reseam_id"])
        options = {}
        for option in patch.get("option", []):
            require(set(option) <= {"id", "title", "description", "default", "keys"} and
                    ID.fullmatch(option.get("id", "")) is not None and option["id"] not in options and
                    option["id"] != "description",  # its generated name would be the patch's description's
                    f"{label}: bad option {option.get('id')!r}")
            options[option["id"]] = option
            require(all(isinstance(option.get(text), str) for text in ("title", "description", "default")),
                    f"{label}: option {option['id']} needs title, description and default, all text")
            require(set(option.get("keys", {})) == set(app.ecosystems()),
                    f"{label}: option {option['id']} needs a key per ecosystem")
        # Android collapses other whitespace in string resources, so the editions would show different texts.
        for text in (patch["name"], patch["description"],
                     *(option[field] for option in options.values() for field in ("title", "description"))):
            require(one_line(text), f"{label}: names, titles and descriptions must be one line, with single spaces "
                                    "and no invisible characters")
        for ecosystem in app.ecosystems():
            keys = [option["keys"][ecosystem] for option in options.values()]
            require(all(isinstance(key, str) and one_line(key) for key in keys),
                    f"{label}: {ecosystem} option keys must be one line, with single spaces and no invisible characters")
            require(len(set(keys)) == len(keys), f"{label}: two options share a {ecosystem} key")
        text = patch.get("options_text", "")
        require(isinstance(text, str), f"{label}: options_text must be text")
        require("options_text" not in patch or bool(options), f"{label}: options_text without options")
        for option in options.values():
            require(f"`{option['title']}`" in text, f"{label}: its options_text must name `{option['title']}` in backticks")
        if options:
            headings.add("options")
            titles.append((patch["name"], label))
    for kind in ("known_issue", "note"):
        entries = data.get(kind, [])
        require(isinstance(entries, list), f"{where}: {kind} must be an array of tables")
        for index, entry in enumerate(entries, 1):
            label = f"{where}: {kind} #{index}"
            fields = ("symptom", "cause") if kind == "known_issue" else ("title", "text")
            require(isinstance(entry, dict) and set(entry) == set(fields), f"{label} needs {fields[0]} and {fields[1]}")
            for field in fields:
                require(isinstance(entry[field], str) and bool(entry[field].strip()),
                        f"{label}: {field} must be non-empty text")
            require(single_line(entry[fields[0]]), f"{label}: {fields[0]} must be single-line text")
            if kind == "known_issue":
                headings.add("known-issues")
            else:
                titles.append((entry["title"], label))
    for title, label in titles:
        slug = heading_slug(title)
        require(bool(slug), f"{label}: heading {title!r} has an empty anchor")
        require(slug not in headings, f"{label}: title {title!r} repeats a page heading")
        headings.add(slug)


def load(path: Path) -> App:
    with path.open("rb") as file:
        app = App(path.stem, tomllib.load(file))
    check(app)
    return app


def apps() -> list[App]:
    found = sorted(CATALOG.glob("*.toml"))
    require(bool(found), "catalog/ has no apps")
    return [load(path) for path in found]
