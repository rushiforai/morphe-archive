#!/usr/bin/env python3
"""Verify the icon pack tables and selected vectors in a patched WebNovel APK."""

import argparse
import re
import subprocess
import zipfile


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk")
    parser.add_argument("--aapt2", default="aapt2")
    args = parser.parse_args()

    def dump(kind, *options):
        return subprocess.check_output([args.aapt2, "dump", kind, args.apk, *options], text=True)

    resources = dump("resources")

    def table(pack):
        pattern = rf"(?m)^    resource \S+ array/saketh_icons_{pack}\n      \(\) \(array\) size=(\d+)\n\s*\[([^\]]+)\]"
        match = re.search(pattern, resources)
        assert match, f"Missing icon table: {pack}"
        names = re.findall(r"@drawable/(\w+)", match[2])
        assert len(names) == len(set(names)) == int(match[1]), f"Invalid icon entries: {pack}"
        return names

    def vector(name):
        xml = dump("xmltree", "--file", f"res/drawable/{name}.xml")
        return dict(re.findall(r":(\w+)\(0x[0-9a-f]+\)=(\"[^\"]*\"|\S+)", xml))

    stock = table("stock")
    assert {"s_c_search_fill", "s_c_setting", "s_c_chapter_comment", "s_c_arrow_left", "s_c_image"} <= set(stock)
    assert not {"s_c_logo", "s_c_level", "s_c_star_fill", "s_c_fastpass_color", "aep_nav_library"} & set(stock)
    reader = {"s_c_sun_fill", "s_c_font", "s_c_font_size_up", "s_c_font_size_down", "s_c_autoscrolling",
              "s_c_brighterness_low", "s_c_brighterness_high", "s_c_read_page", "s_c_read_page_fill",
              "s_c_read_scroll", "s_c_read_scroll_fill", "s_c_fast", "s_c_slow", "s_c_checkbox",
              "s_c_checkbox_checked", "s_c_correction", "s_c_side_story"}
    profile = {"s_c_pickbook", "s_c_privilege", "s_c_shop", "s_c_redeem", "s_c_forum", "s_c_service"}
    assert (reader | profile) <= set(stock), f"Missing Reader or Profile icons: {sorted((reader | profile) - set(stock))}"
    assert not {"s_c_unlock_batch", "s_c_voucher", "s_c_fastpass_2"} & set(stock)
    with zipfile.ZipFile(args.apk) as apk:
        files = set(apk.namelist())
    search_paths = set()
    for pack in ("parchment", "midnight", "moss", "catppuccin"):
        prefix = f"saketh_icon_{pack}_"
        names = table(pack)
        assert names == [prefix + name for name in stock], f"Icon indices differ from stock: {pack}"
        assert {f"res/drawable/{name}.xml" for name in names} <= files
        back = vector(prefix + "s_c_arrow_left")
        assert back["autoMirrored"] == "true" and back["width"] == back["height"] == "24.000000dp"
        chevron = vector(prefix + "ic_chevron_right")
        assert chevron["width"] == "16.000000dp" and chevron["strokeAlpha"] == "0.9"
        assert "strokeColor" in vector(prefix + "s_c_bookmark")
        assert "fillColor" in vector(prefix + "s_c_bookmark_fill")
        for state in ("sun", "read_page", "read_scroll"):
            assert "strokeColor" in vector(prefix + f"s_c_{state}")
            assert "fillColor" in vector(prefix + f"s_c_{state}_fill")
        assert vector(prefix + "s_c_checkbox")["pathData"] != vector(prefix + "s_c_checkbox_checked")["pathData"]
        search = vector(prefix + "s_c_search_fill")
        search_paths.add((search["pathData"], search["strokeWidth"], search["strokeLineCap"]))
    assert len(search_paths) == 4, "The four packs must give search a distinct appearance"
    print(f"PASS: four icon packs replace {len(stock)} stock resources and preserve size, RTL, alpha, and bookmark state")


if __name__ == "__main__":
    main()
