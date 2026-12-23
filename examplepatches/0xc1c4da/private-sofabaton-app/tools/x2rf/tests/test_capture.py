import json
import threading
from pathlib import Path

import pytest

from x2rf import capture, cli, hub, spec
from x2rf.wire import Framer


def wire(family, payload=b""):
    body = b"\xa5\x5a" + bytes([len(payload), family]) + payload
    return body + bytes([sum(body) & 255])


def page(number, data, key=1):
    return wire(6, bytes([key]) + number.to_bytes(2, "big") + data)


def record(profile, button="stop"):
    _, signal = spec.generate(profile, button)
    return b"\x01\x00\x02\x00\x00\x1d" + bytes(66) + signal.pack() + b"\0"


@pytest.fixture
def pages(profile):
    data = record(profile)
    return page(1, data[:247]), page(2, data[247:])


def corrupt(frame):
    return frame[:-1] + bytes([frame[-1] ^ 1])


def attempt(data):
    return {"state": "learned", "overflow": False, "events": list(Framer().feed(data, final=True))}


def test_split_combined_and_resync(pages):
    first, second = pages
    framer = Framer()
    parts = [b"noise\xa5", first[1:3], first[3:] + corrupt(second) + second + first[:50]]
    events = [item for part in parts for item in framer.feed(part)]
    events.extend(framer.feed(b"", final=True))
    assert events[0] == {"kind": "junk", "bytes": 5}
    assert [e["integrity"] for e in events[1:]] == ["ok", "bad_sum", "ok", "truncated"]
    assert events[1]["total"] == 2
    assert events[2]["page"] == 2
    assert events[-1]["hex"] == first[:50].hex()


def test_malformed_length_does_not_leak_other_payload():
    raw = b"\xa5\x5a\xff\x06\x01\x00\x01" + wire(20, b"private")
    events = list(Framer().feed(raw, final=True))
    assert events[0]["integrity"] == "truncated"
    assert events[1]["kind"] == "other"
    assert b"private".hex() not in json.dumps(events)


def test_page_order_duplicates_conflicts_and_orphans(pages):
    first, second = pages
    (result,) = capture.analyze(attempt(second + first + first))
    assert result.clean and len(result.signal.durations) == 131
    (result,) = capture.analyze(attempt(first + second + page(2, b"other")))
    assert result.conflicts == [2] and not result.clean
    (result,) = capture.analyze(attempt(second))
    assert "missing page 1" in result.issues and not result.signal.durations
    (result,) = capture.analyze(attempt(page(1, b"\x01\xff\xff")))
    assert "invalid page count" in result.issues
    separate = capture.analyze(attempt(first + page(2, second[7:-1], key=2)))
    assert len(separate) == 2 and not any(r.clean for r in separate)


def test_never_skip_a_hole_or_drop_last_prefix_byte(profile):
    data = record(profile)
    first = page(1, b"\x01\x00\x03" + data[3:209])
    (result,) = capture.analyze(attempt(first + page(3, data[247:])))
    assert result.missing == [2]
    assert len(result.signal.durations) == 66  # exactly enough for 32 bits
    assert "dangling timing byte" not in result.issues


class FakeHub:
    hub_version = "X2"

    def __init__(self):
        self.transport = self
        self.actions = []
        self.chunks = []
        self.plays = []
        self.accepted = True
        self.cancelled = threading.Event()
        self.closed = False
        self.host = None

    def factory(self, host, **kwargs):
        assert kwargs == {
            "hub_version": "X2",
            "proxy_enabled": False,
            "diag_dump": False,
            "diag_parse": False,
        }
        self.host = host
        return self

    def on_hub_frame(self, callback):
        self.receive = callback

    def on_hub_state(self, callback):
        self.state = callback
        callback(False)  # the library reports its initial state immediately

    def start(self):
        if hasattr(self, "state"):
            self.state(True)

    def can_issue_commands(self):
        return True

    def rf_codes_supported(self):
        return True

    def cancel_ir_learn(self):
        self.cancelled.set()
        return True

    def rf_learn_command(self, *, band, timeout):
        assert band == 433
        self.actions.append(timeout)
        chunks, outcome = self.chunks.pop(0)
        for index, data in enumerate(chunks):
            self.receive(data, index)
        if outcome == "disconnect":
            self.state(False)
            self.receive(wire(6, b"late"), 10)
        if outcome in ("disconnect", "wait"):
            assert self.cancelled.wait(2)
            outcome = "cancelled"
        return {"state": outcome} if outcome else None

    def play_rf_blob(self, blob, *, band):
        self.plays.append((blob, band))
        return self.accepted

    def stop(self):
        self.closed = True


@pytest.fixture
def fake(monkeypatch, tmp_path):
    monkeypatch.chdir(tmp_path)
    monkeypatch.setenv("X2RF_HUB", "192.0.2.2")
    fake = FakeHub()
    monkeypatch.setattr(hub, "X1Proxy", fake.factory)
    monkeypatch.setattr(hub, "SETTLE", 0)
    monkeypatch.setattr(hub, "BACKOFF", 0)
    monkeypatch.setattr(hub, "DRAIN", 0)
    return fake


LEARN = ["learn", "--band", "433"]
DECODE = ["decode", "--protocol", "aok", "capture.json"]
MONITOR = ["monitor", "--band", "433", "--verbose"]


def test_capture_then_decode(fake, pages, capsys, monkeypatch):
    first, second = pages
    fake.chunks = [([wire(3, b"\0") + first[:30], first[30:] + second], "learned")]
    assert cli.main(LEARN) == 0
    assert fake.closed and not fake.plays
    assert Path("capture.json").stat().st_mode & 0o077 == 0
    monkeypatch.delenv("X2RF_HUB")
    assert cli.main(DECODE) == 0
    output = capsys.readouterr().out
    assert "VERIFIED bits=64" in output and "command=stop" in output
    assert "remote_id: 0x465016" in output and "channels: 0x0100" in output


def test_partial_learn_keeps_candidate_not_verified(fake, pages, capsys):
    fake.chunks = [([pages[0]], "timed_out")]
    assert cli.main(LEARN + ["--keep-partial"]) == 4
    row = json.loads(Path("capture.json").read_text())["attempts"][0]
    assert row["records"][0]["missing"] == [2]
    assert cli.main(DECODE) == 4
    output = capsys.readouterr().out
    assert "UNVERIFIED bits=41" in output and "remote_id=0x465016" in output
    assert "channels=" not in output and "Verified YAML" not in output


def test_bad_transport_not_promoted_by_json(fake, pages, capsys):
    first, second = pages
    fake.chunks = [([first, corrupt(second)], "timed_out")]
    assert cli.main(LEARN + ["--keep-partial"]) == 4
    path = Path("capture.json")
    path.write_text(path.read_text().replace("bad_sum", "ok"))
    assert cli.main(DECODE) == 4
    assert "UNVERIFIED bits=64" in capsys.readouterr().out


def test_no_capture_and_output_rules(fake, pages):
    fake.chunks = [([pages[0]], "failed"), ([], "timed_out"), ([wire(0x68)], "failed")]
    assert cli.main(LEARN) == 4
    path = Path("capture.json")
    assert not path.exists()
    assert cli.main(LEARN + ["--keep-partial"]) == 4
    assert cli.main(DECODE) == 4
    assert cli.main(LEARN) == 2 and len(fake.actions) == 2
    assert cli.main(LEARN + ["--keep-partial", "--force"]) == 4
    assert json.loads(path.read_text())["attempts"][0]["counts"] == {"failed": 1}


def test_expiry_splits_despite_engine_success(fake, pages):
    first, second = pages
    fake.chunks = [([first + wire(5) + second], "learned")]
    assert cli.main(LEARN + ["--keep-partial"]) == 4
    assert cli.main(DECODE) == 4
    rows = list(capture.read(Path("capture.json")))
    assert [a["state"] for a in rows] == ["expired", "learned"]


def test_monitor_ends_on_interruption_and_spools_separately(fake, pages, capsys):
    first, second = pages
    fake.chunks = [
        ([first], "failed"),
        ([second], "timed_out"),
        ([wire(9, b"private")], "interrupted"),
    ]
    assert cli.main(MONITOR + ["--output", "capture.json"]) == 3
    assert fake.closed and len(fake.actions) == 3 and not fake.plays
    assert first.hex() in capsys.readouterr().err
    assert b"private".hex() not in Path("capture.json").read_text()
    assert cli.main(DECODE) == 4


def test_monitor_deadline_no_file(fake):
    fake.chunks = [([], "wait")]
    assert cli.main(MONITOR + ["--timeout", "0.02"]) == 0
    assert fake.cancelled.is_set() and fake.closed
    assert not Path("capture.json").exists()


def test_ctrl_c_preserves_attempt(fake, pages, monkeypatch):
    fake.chunks = [([pages[0]], "wait")]
    original = hub.Window.feed

    def interrupt(window, when, data, **kwargs):
        original(window, when, data, **kwargs)
        if data:
            raise KeyboardInterrupt

    monkeypatch.setattr(hub.Window, "feed", interrupt)
    assert cli.main(LEARN + ["--keep-partial"]) == 130
    assert fake.cancelled.is_set() and fake.closed
    (row,) = capture.read(Path("capture.json"))
    assert row["state"] == "cancelled" and row["records"][0]["missing"] == [2]


def test_disconnect_stops_without_reconnecting(fake, pages):
    fake.chunks = [([pages[0]], "disconnect")]
    assert cli.main(LEARN + ["--keep-partial"]) == 3
    (row,) = capture.read(Path("capture.json"))
    assert row["state"] == "disconnected" and row["counts"] == {"page": 1}
    assert fake.closed


def test_monitor_overflow_is_explicit(fake):
    fake.chunks = [([wire(3, b"\0") * 4097], "failed")]
    assert cli.main(MONITOR + ["--output", "capture.json"]) == 3
    (row,) = capture.read(Path("capture.json"))
    assert row["overflow"] and row["state"] == "overflow"


@pytest.mark.parametrize("button", ["stop", "up", "down"])
def test_one_shot(fake, profile, button):
    assert cli.main(["test", "aok.yaml", button]) == 0
    assert fake.host == "192.0.2.2" and fake.closed and not fake.actions
    assert fake.plays == [(spec.generate(profile, button)[1].pack(), 433)]


def test_missing_ack_never_retries(fake, profile):
    fake.accepted = False
    assert cli.main(["test", str(profile), "up", "--hub", "192.0.2.3"]) == 3
    assert fake.host == "192.0.2.3" and fake.closed and len(fake.plays) == 1


def test_arm_refused(fake):
    fake.chunks = [([], None)]
    assert cli.main(LEARN + ["--keep-partial"]) == 3 and fake.closed
    assert not Path("capture.json").exists()


def test_multiple_ids_and_release(fake, profile, capsys):
    data = record(profile, "up")
    profile.write_text(profile.read_text().replace("0x465016", "0x123456"))
    other = record(profile, "down")
    fake.chunks = [
        ([page(1, data[:247]) + page(2, data[247:])], "learned"),
        ([page(1, other[:247]) + page(2, other[247:])], "learned"),
        ([], "interrupted"),
    ]
    assert cli.main(MONITOR + ["--output", "capture.json"]) == 3
    assert cli.main(DECODE) == 0
    out = capsys.readouterr().out
    assert "Multiple verified ID/mask" in out
    assert "0x465016" in out and "0x123456" in out and "Verified frames: 2" in out


def test_damaged_record_never_verified(fake, pages, capsys):
    first, second = pages
    fake.chunks = [([first, second[:-1]], "timed_out")]
    assert cli.main(LEARN + ["--keep-partial"]) == 4
    assert cli.main(DECODE) == 4
    assert "UNVERIFIED bits=64" in capsys.readouterr().out


def test_installed_transport_observer_and_engine(monkeypatch, pages):
    # Exercise the real callback order and learn state machine without start().
    proxy = hub.X1Proxy("127.0.0.1", hub_version="X2", proxy_enabled=False)
    observer = hub.Observer()
    proxy.transport.on_hub_state(observer.state)
    proxy.transport.on_hub_frame(observer.receive)
    assert not observer.disconnected.is_set()
    monkeypatch.setattr(proxy, "can_issue_commands", lambda: True)
    toggles = []

    def toggle(opcode, *, payload, ack_timeout):
        toggles.append((opcode, payload))
        if payload[0]:
            first, second = pages
            for i, chunk in enumerate([first[:70], first[70:] + second]):
                for callback in proxy.transport._hub_frame_cbs:
                    callback(chunk, i)
        return True

    monkeypatch.setattr(proxy, "_send_ir_learn_toggle", toggle)
    results = []

    def finish(row):
        assert row["state"] == "learned"
        results.extend(capture.analyze(row))
        return results[0].clean

    assert hub._listen(proxy, observer, hub.Window(False, finish), 1)
    assert toggles == [(0x0270, b"\0\0"), (0x0270, b"\1\0")]
    assert len(results[0].signal.durations) == 131


def test_invalid_inputs(tmp_path, monkeypatch):
    monkeypatch.chdir(tmp_path)
    assert cli.main(LEARN) == 2
    for content in ["[]", "not JSON", '{"schema":"unknown"}']:
        Path("capture.json").write_text(content)
        assert cli.main(DECODE) == 2
    with pytest.raises(SystemExit, match="2"):
        cli.main(["monitor", "--band", "315"])
