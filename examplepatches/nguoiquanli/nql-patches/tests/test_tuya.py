"""Catalog and local APK checks. Pass APK/APKM paths to also exercise the settings assets."""
import io
import json
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path
from zipfile import ZipFile

root = Path(__file__).resolve().parents[1]
source = root / "patches/src/main/kotlin/cv/nguoiquanli/nqlpatches/patches/tuya"
extension = root / "extensions/extension/src/main/java/cv/nguoiquanli/nqlpatches/extension/tuya"


def test_catalog():
    patches = json.loads((root / "patches-list.json").read_text())["patches"]
    tuya = {p["name"]: p for p in patches if any(
        app["packageName"] == "com.tuya.smart" for app in p["compatiblePackages"] or []
    )}
    assert {"Device Inspector", "Hide ads", "Disable Tuya analytics", "Spoof signature"} <= tuya.keys()
    assert {"Hide app creation", "Liquid Glass navigation bar", "Liquid Glass cards"} <= tuya.keys()
    assert {o["key"]: o["default"] for o in tuya["Add extra languages"]["options"]} == {"vi": True}
    for patch in tuya.values():
        app, = patch["compatiblePackages"]
        assert app["apkFileType"] == "APKM"
        assert all(t["version"] is None and t["versionCodes"] is None for t in app["targets"])


def test_labels():
    constants = (source / "shared/Constants.kt").read_text()
    menu = (extension / "OptionsActivity.java").read_text()
    labels = set(re.findall(r'"([^"]+)"', constants[constants.index("val HIDE_PLUS"):]))
    translated = set(re.findall(r'case "([^"]+)":', menu))
    assert not {label for label in labels - translated if not label.startswith("nql_")}


def test_vietnamese():
    strings = ET.parse(root / "patches/src/main/resources/tuya/strings-vi.xml").getroot()
    labels = {element.attrib["name"]: element.text for element in strings}
    assert len(labels) == len(strings)
    assert all(label and label.strip() for label in labels.values())
    assert labels["scene_create_app"] == "Tạo ứng dụng"
    assert labels["scene_app_recom_template"] == "Mẫu ứng dụng đề xuất"
    assert labels["scene_my_apps_title"] == "Ứng dụng của tôi"


def check_settings(apk):
    kotlin = (source / "TuyaPatch.kt").read_text()
    network, group = re.findall(r'Regex\("""(.*?)"""', kotlin)
    cells = apk.read("assets/thingarchercell_config.json").decode()
    settings = apk.read("assets/personal_setting_config_list.json").decode()
    assert len(re.findall(network, cells)) == len(re.findall(group, settings)) == 1
    clone = re.sub(network, lambda m: m[0] + "," + m[0].replace("personal_setting_network", "nql_options"), cells)
    assert json.loads(clone) and clone.count("nql_options") == 1
    edited = json.loads(re.sub(group, lambda m: m[0][:-1] + ', {"cellType":"nql_options"}]', settings))
    assert edited[0]["items"].pop() == {"cellType": "nql_options"}
    assert edited == json.loads(settings)
    theme = json.loads(apk.read("assets/thingTheme/ui_theme_config.json"))
    for mode in (theme, theme["black_theme"]):
        assert {"B1", "B2", "M1"} <= mode["colors"].keys()


if __name__ == "__main__":
    test_catalog()
    test_labels()
    test_vietnamese()
    for path in sys.argv[1:]:
        with ZipFile(path) as archive:
            if "base.apk" in archive.namelist():
                with ZipFile(io.BytesIO(archive.read("base.apk"))) as base:
                    check_settings(base)
            else:
                check_settings(archive)
        print(path, "settings and themes OK")
