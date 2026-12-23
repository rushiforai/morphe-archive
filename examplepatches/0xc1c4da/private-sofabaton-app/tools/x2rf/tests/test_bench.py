import sys
from contextlib import nullcontext
from unittest.mock import Mock

import pytest

np = pytest.importorskip("numpy")
from x2rf import bench


def pulse_train(case, repeats=6, preamble=False):
    widths = [8000]
    if preamble:
        widths.extend([285, 600] * 7)
    widths.extend([*case.signal.durations, case.signal.gap] * repeats)
    edges = np.rint(np.cumsum([0, *widths]) / 10).astype(int)
    return np.repeat(np.arange(len(widths)) % 2 * 1000 + 1, np.diff(edges))


def test_sweep_boundaries_and_allowlist(profile):
    controls = bench.cases(profile, (56, 57, 63, 64, 65))
    assert [len(c.signal.pack()) for c in controls] == [135, 231, 235, 259, 263, 267, 135]
    assert [c.name for c in bench.cases(profile)] == [
        "control-32",
        "stop",
        "up",
        "down",
        "release",
        "final-32",
    ]
    for case in controls:
        power = pulse_train(case, repeats=8)
        assert bench.measure(power, case, 1)["matches"] == 8


def test_reference_repeats_and_follow_up(profile):
    _, stop, up, down, release, _ = bench.cases(profile)
    power = np.concatenate([pulse_train(up, preamble=True), pulse_train(release)])
    for case in (up, release):
        result = bench.measure(power, case, 1)
        assert result["matches"] == 6
        assert result["period_us"] == pytest.approx(67840, abs=10)
    for case in (stop, down):
        assert bench.measure(power, case, 1)["status"] == "unmatched burst"
    assert bench.measure(np.ones(100), up, 1)["status"] == "no strong burst"
    assert bench.measure(pulse_train(stop, 1)[:-5000], stop, 1)["matches"] == 0


def test_short_tap_requires_the_expected_follow_up(profile):
    _, stop, up, down, release, _ = bench.cases(profile)
    for button in (stop, up, down):
        widths = [10000] + [285, 600] * 7 + [*button.signal.durations, button.signal.gap] * 6
        if button != stop:
            widths.extend([*release.signal.durations, release.signal.gap] * 6)
        widths[-1] += 500000
        edges = np.rint(np.cumsum([0, *widths]) / 10).astype(int)
        power = np.repeat(np.arange(len(widths)) % 2 * 1000 + 1, np.diff(edges))
        assert bench.reference(power, button, release)["verified"]
        assert not bench.reference(power, button, down)["verified"] or button == stop
    assert not bench.reference(pulse_train(up, preamble=True), up, release)["verified"]


def test_no_retry_after_missing_ack(monkeypatch, profile, tmp_path):
    proxy, receiver = Mock(), Mock()
    proxy.play_rf_blob.return_value = False
    receiver.wait.side_effect = bench.subprocess.TimeoutExpired("airspy_rx", 1)
    receiver.poll.return_value = None
    monkeypatch.setattr(bench.shutil, "which", lambda name: name)
    monkeypatch.setattr(bench.shutil, "disk_usage", lambda folder: Mock(free=10**10))
    monkeypatch.setattr(bench.hub, "connection", lambda host: nullcontext(proxy))
    monkeypatch.setattr(bench.subprocess, "Popen", lambda args: nullcontext(receiver))
    monkeypatch.setattr(bench, "check_receiver", lambda *args: None)
    with pytest.raises(RuntimeError, match="missing ACK"):
        bench.record(tmp_path / "run", "192.0.2.1", bench.cases(profile))
    proxy.play_rf_blob.assert_called_once()
    receiver.terminate.assert_called_once()


def test_iq_bins_discard_incomplete_tail():
    raw = np.array([3, 4] * 30 + [30000] * 59, dtype="<i2")
    assert bench.envelope(raw).tolist() == [12.5]


@pytest.mark.parametrize("options", [["--hub", "192.0.2.1"], ["--screen-off"]])
def test_live_requires_both_flags(monkeypatch, profile, tmp_path, options):
    monkeypatch.setattr(sys, "argv", ["bench", str(profile), str(tmp_path), *options])
    with pytest.raises(SystemExit) as error:
        bench.main()
    assert error.value.code == 2
