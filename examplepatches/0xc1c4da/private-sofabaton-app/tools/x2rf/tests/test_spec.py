import pytest

from x2rf import aok, cli, hub, spec


@pytest.mark.parametrize("button,ending", [("stop", "23 d0"), ("up", "0b b8"), ("down", "43 f0")])
def test_preview(profile, button, ending, capsys):
    assert cli.main(["test", str(profile), button, "--dry-run"]) == 0
    summary, hex_text = capsys.readouterr().out.splitlines()
    assert f"frame=a3 46 50 16 01 00 {ending}" in summary
    assert "durations=131 gap=5000us period=67840us blob=267B" in summary
    assert hex_text.startswith("01 09 83 88 13 88 13 58 02 58 02 1d 01")
    assert len(bytes.fromhex(hex_text)) == 267
    frame, signal = spec.generate(profile, button)
    (decoded,) = aok.decode(signal.durations)
    assert decoded.data == frame


@pytest.mark.parametrize(
    "old,new",
    [
        ("0x465016", "0x1000000"),
        ("0x465016", ""),
        ("0x0100", "true"),
        ("0x0100", "0"),
        ("433.92", "315"),
        ("OOK", "GFSK"),
        ("msb", "lsb"),
        ("0xA3", "0xA4"),
        ("sum8_excluding_header", "xor"),
        ("0x23", "0x43"),
        ("0x43", "67.0"),
        ("[5000, 600]", "[5000]"),
        ("[600]", "[false]"),
        ("gap: 5000", "gap: 65536"),
        ("gap: 5000", "gap: 1\n  gap: 2"),
        ("[285, 600]", "[600, 285]"),
        ("commands:", "other:"),
        ("0x23", "!!python/object:bogus {}"),
    ],
)
def test_invalid_spec_before_connect(profile, old, new, monkeypatch):
    profile.write_text(profile.read_text().replace(old, new))
    monkeypatch.setenv("X2RF_HUB", "192.0.2.1")
    assert cli.main(["test", str(profile), "stop"]) == 2


def test_editable_timings(profile):
    profile.write_text(profile.read_text().replace("285", "270").replace("5000", "5100"))
    _, signal = spec.generate(profile, "stop")
    assert signal.durations[:4] == (5100, 600, 600, 270)
    assert signal.gap == 5100


def test_installed_library_packetization(profile, monkeypatch):
    _, signal = spec.generate(profile, "up")
    proxy = hub.X1Proxy("127.0.0.1", hub_version="X2", proxy_enabled=False)
    sent = []
    assert callable(proxy.transport.on_hub_frame) and callable(proxy.transport.on_hub_state)
    assert callable(proxy.rf_learn_command) and callable(proxy.cancel_ir_learn)
    monkeypatch.setattr(proxy, "can_issue_commands", lambda: True)
    monkeypatch.setattr(proxy, "_send_cmd_frame", lambda op, body: sent.append((op, body)))
    monkeypatch.setattr(proxy, "wait_for_ack_any", lambda *a, **kw: (0x0103, b"\x00"))
    monkeypatch.setattr(proxy, "_wait_for_ack_any_impl", lambda *a, **kw: None)
    assert proxy.play_rf_blob(signal.pack(), band=433)
    assert [op & 255 for op, _ in sent] == [15, 15]
    assert [data[:3] for _, data in sent] == [b"\x01\x00\x01", b"\x01\x00\x02"]
    assert [len(data) - 3 for _, data in sent] == [247, 33]
    body = b"".join(data[3:] for _, data in sent)
    assert body[5] == 0x1D and body[12:-1] == signal.pack()
    assert body[-1] == sum(body[:-1]) & 255
