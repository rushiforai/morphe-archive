# SPDX-License-Identifier: AGPL-3.0-or-later
"""Load catalog/<app>.toml, check its shape, and resolve what each ecosystem's bundle must hold.

A catalog lists an app's patches once. Each value holds for every ecosystem the patch is in unless a
[[patch.difference]] gives that ecosystem another one. See AGENTS.md, Catalog. Its keys:

[app]                   name, package
[app.compatibility]     per ecosystem: label ("Tested version" or "Compatible version"), versions, optional codes
[[patch]]               id, area (AREAS), name, description, default, ecosystems, reseam_id (iff in reseam)
[[patch.option]]        id, title, type (TYPES), required, optional default, keys (each ecosystem's option key)
[[patch.difference]]    ecosystem, field (PATCH_FIELDS), value; or with option = <id>, field (OPTION_FIELDS) and
                        value, or field = "default" and absent = true for an option without a default
[patch.options_text]    "all" or an ecosystem: Markdown that names each of the patch's options in backticks
[[note]]                ecosystems, title, text (Markdown)
[[known_issue]]         ecosystems, symptom, cause
"""

import re
import tomllib
from dataclasses import dataclass, field
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
CATALOG = ROOT / "catalog"
ECOSYSTEMS = ("morphe", "reseam")
LABELS = {"morphe": "Morphe", "reseam": "Reseam"}
AREAS = ("ads", "api", "media", "links", "layout", "features")
PATCH_FIELDS = ("name", "description", "default")
OPTION_FIELDS = ("title", "type", "default", "required")
TYPES = ("string", "boolean", "int")
ID = re.compile(r"[a-z][a-z0-9]*")


class CatalogError(ValueError):
    pass


def require(condition: bool, problem: str) -> None:
    if not condition:
        raise CatalogError(problem)


@dataclass(frozen=True)
class Option:
    """An option as one ecosystem's bundle declares it. A missing default is None."""

    id: str
    key: str
    title: str
    type: str
    default: object
    required: bool


@dataclass(frozen=True)
class Patch:
    """A patch as one ecosystem's bundle declares it."""

    id: str
    area: str
    name: str
    description: str
    default: bool
    options: tuple[Option, ...]
    reseam_id: str | None
    differs: frozenset[str] = field(default_factory=frozenset)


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
        """The patches this ecosystem's bundle must hold for the app, with its differences applied."""
        return [resolve(patch, ecosystem) for patch in self.patches if ecosystem in patch["ecosystems"]]


def resolve(patch: dict, ecosystem: str) -> Patch:
    values = {name: patch[name] for name in PATCH_FIELDS}
    options = {option["id"]: dict(option) for option in patch.get("option", [])}
    differs = set()
    for difference in patch.get("difference", []):
        if difference["ecosystem"] != ecosystem:
            continue
        value = None if difference.get("absent") else difference["value"]
        if "option" in difference:
            options[difference["option"]][difference["field"]] = value
            differs.add(f'option.{difference["option"]}.{difference["field"]}')
        else:
            values[difference["field"]] = value
            differs.add(difference["field"])
    return Patch(
        id=patch["id"],
        area=patch["area"],
        name=values["name"],
        description=values["description"],
        default=values["default"],
        options=tuple(
            Option(
                id=option["id"],
                key=option["keys"][ecosystem],
                title=option["title"],
                type=option["type"],
                default=option.get("default"),
                required=option["required"],
            )
            for option in options.values()
        ),
        reseam_id=patch.get("reseam_id"),
        differs=frozenset(differs),
    )


PYTHON_TYPES = {"string": str, "boolean": bool, "int": int}


def typed(value, kind: str) -> bool:
    """Whether value is of the option type kind. A bool is no int here, though Python says so."""
    return type(value) is PYTHON_TYPES[kind]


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
    ids, reseam_ids = set(), set()
    names = {ecosystem: set() for ecosystem in ECOSYSTEMS}
    for patch in app.patches:
        label = f'{where}: patch {patch.get("id")!r}'
        allowed = {"id", "area", "name", "description", "default", "ecosystems", "reseam_id", "option", "difference",
                   "options_text"}
        require(set(patch) <= allowed, f"{label}: unknown key {sorted(set(patch) - allowed)}")
        require(ID.fullmatch(patch.get("id", "")) is not None and patch["id"] not in ids, f"{label}: bad or repeated id")
        ids.add(patch["id"])
        require(patch.get("area") in AREAS, f"{label}: area must be one of {AREAS}")
        require(isinstance(patch.get("name"), str) and bool(patch["name"]), f"{label}: needs a name")
        require(isinstance(patch.get("description"), str) and patch["description"].endswith("."),
                f"{label}: description must be a sentence")
        require(type(patch.get("default")) is bool, f"{label}: default must be true or false")
        ecosystems = patch.get("ecosystems", [])
        require(bool(ecosystems) and len(set(ecosystems)) == len(ecosystems) and set(ecosystems) <= set(app.ecosystems()),
                f"{label}: bad ecosystems")
        require(("reseam" in ecosystems) == ("reseam_id" in patch), f"{label}: reseam_id iff in reseam")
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
            require(set(option) <= {"id", "title", "type", "default", "required", "keys"} and
                    ID.fullmatch(option.get("id", "")) is not None and option["id"] not in options,
                    f"{label}: bad option {option.get('id')!r}")
            options[option["id"]] = option
            require(option.get("type") in TYPES and type(option.get("required")) is bool and
                    isinstance(option.get("title"), str), f"{label}: option {option['id']} needs title, type, required")
            require("default" not in option or typed(option["default"], option["type"]),
                    f"{label}: option {option['id']} default must be a {option['type']}")
            require(set(option.get("keys", {})) == set(ecosystems), f"{label}: option {option['id']} needs a key per ecosystem")
        for ecosystem in ecosystems:
            keys = [option["keys"][ecosystem] for option in options.values()]
            require(len(set(keys)) == len(keys), f"{label}: two options share a {ecosystem} key")
        declared = set()
        # A patch in one edition holds that edition's values already.
        require(not patch.get("difference") or len(ecosystems) > 1, f"{label}: differences need a patch in two editions")
        for difference in patch.get("difference", []):
            require(set(difference) <= {"ecosystem", "field", "option", "value", "absent"}, f"{label}: unknown difference key")
            require(difference.get("ecosystem") in ecosystems, f"{label}: difference for an ecosystem it isn't in")
            option = options.get(difference.get("option")) if "option" in difference else None
            require("option" not in difference or option is not None, f"{label}: difference for an unknown option")
            field = difference.get("field")
            require(field in (OPTION_FIELDS if option else PATCH_FIELDS), f"{label}: bad difference field {field!r}")
            key = (difference["ecosystem"], difference.get("option"), field)
            require(key not in declared, f"{label}: difference {key} declared twice")
            declared.add(key)
            if difference.get("absent"):
                require(difference["absent"] is True and "value" not in difference and option is not None and
                        field == "default", f"{label}: only an option's default can be absent")
                require("default" in option, f"{label}: option {option['id']} has no default to leave out")
                continue
            require("value" in difference, f"{label}: difference needs value or absent")
            value = difference["value"]
            if option is None:
                expected = bool if field == "default" else str
                shared = patch[field]
            else:
                expected = {"title": str, "type": str, "required": bool}.get(field)
                shared = option.get(field)
            require(typed(value, option["type"]) if option is not None and field == "default" else type(value) is expected,
                    f"{label}: difference {key} has a value of the wrong type")
            require(value != shared or type(value) is not type(shared), f"{label}: difference {key} repeats the shared value")
        for ecosystem in ecosystems:
            name = resolve(patch, ecosystem).name
            require(name not in names[ecosystem], f"{label}: {ecosystem} already has a patch named {name!r}")
            names[ecosystem].add(name)
        texts = patch.get("options_text", {})
        require(not texts or options, f"{label}: options_text without options")
        require("all" not in texts or set(ecosystems) == set(app.ecosystems()),
                f"{label}: options_text.all only for patches in every ecosystem; use the ecosystem's key")
        for ecosystem, text in texts.items():
            require(ecosystem in ("all", *ecosystems) and isinstance(text, str), f"{label}: options_text keys are all or ecosystems")
        for ecosystem in ecosystems:
            text = texts.get("all", "") + texts.get(ecosystem, "")
            for option in resolve(patch, ecosystem).options:
                require(f"`{option.title}`" in text,
                        f"{label}: its {ecosystem} options text must name `{option.title}` in backticks")
    for kind in ("known_issue", "note"):
        for entry in data.get(kind, []):
            keys = {"ecosystems", "symptom", "cause"} if kind == "known_issue" else {"ecosystems", "title", "text"}
            require(set(entry) == keys and bool(entry["ecosystems"]) and set(entry["ecosystems"]) <= set(app.ecosystems())
                    and len(set(entry["ecosystems"])) == len(entry["ecosystems"]),
                    f"{where}: {kind} needs exactly {sorted(keys)}")


def load(path: Path) -> App:
    with path.open("rb") as file:
        app = App(path.stem, tomllib.load(file))
    check(app)
    return app


def apps() -> list[App]:
    found = sorted(CATALOG.glob("*.toml"))
    require(bool(found), "catalog/ has no apps")
    return [load(path) for path in found]
