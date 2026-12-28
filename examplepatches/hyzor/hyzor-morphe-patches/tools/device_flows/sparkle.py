from device_ui import FlowChanged, Ui

DISABLES_ANALYTICS = True
PLAYLIST = """#EXTM3U
#EXTINF:-1,Test channel
http://127.0.0.1/test.ts
"""
EPG = '<tv><channel id="test"><display-name>Test channel</display-name></channel></tv>'


def run(ui: Ui) -> None:
    ui.skip("live TV, timeshift, recordings, Movies and Series, which need a real source")
    if not ui.find("Setup input sources", timeout=5):
        ui.skip("the setup wizard, because the app is already set up")
        return
    open_source_list(ui)
    ui.select("Playlist (m3u)")
    ui.select("Next", key="DPAD_RIGHT")
    # The app loads the playlist before it goes on. The setup is never finished, so nothing is saved.
    with ui.device.serve("test.m3u", PLAYLIST) as address:
        ui.select("Enter address")
        ui.type(address)
        ui.select("Next", key="DPAD_RIGHT")
        ui.require("Add epg sources")

    # One EPG source is free. The unpatched app then shows "Add XMLTV epg (Purchase Sparkle TV Plus)".
    ui.select("Add XMLTV epg", key="DPAD_LEFT")
    with ui.device.serve("test.xml", EPG) as address:
        ui.select("Enter address")
        ui.type(address)
        ui.select("Done", key="DPAD_RIGHT")
        ui.require(address)
    ui.screenshot("epg-sources")
    unlocked = ui.find("Add XMLTV epg", timeout=1)
    ui.check("second EPG source unlocked", unlocked, "Add XMLTV epg asks for Plus")


def open_source_list(ui: Ui) -> None:
    """The unpatched app ignores the button until Google Play has answered."""
    for _ in range(5):
        ui.select("Add new source")
        if ui.find("Playlist (m3u)", timeout=3):
            return
    raise FlowChanged("Add new source doesn't open the list of source types")
