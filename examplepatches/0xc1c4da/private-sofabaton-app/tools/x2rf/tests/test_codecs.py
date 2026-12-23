import pytest

from x2rf import aok
from x2rf.timings import Signal, strict_unpack, unpack


def pulses(frame):
    result = [5000, 600]
    for bit in f"{int.from_bytes(frame, 'big'):064b}":
        result.extend([600, 285] if bit == "1" else [285, 600])
    return tuple(result + [600])


@pytest.mark.parametrize("code,check", [(0x0B, 0xB8), (0x43, 0xF0), (0x23, 0xD0), (0x24, 0xD1)])
def test_reference_frames(code, check):
    expected = bytes.fromhex("a3 46 50 16 01 00") + bytes([code, check])
    assert aok.encode(0x465016, 0x0100, code) == expected
    waveform = pulses(expected)
    jitter = tuple(round(x * (1.15 if i % 3 else 0.85)) for i, x in enumerate(waveform))
    (frame,) = aok.decode((300, 500) + jitter)
    assert frame.offset == 2 and frame.data == expected and frame.checksum_ok


@pytest.mark.parametrize("n", [0, 7, 31, 32, 47, 48, 55, 56, 63])
def test_truncated_fields(n):
    waveform = pulses(bytes.fromhex("a3465016010023d0"))
    (frame,) = aok.decode(waveform[: 2 + 2 * n])
    assert frame.bits == n and not frame.checksum_ok
    for field, threshold in [("remote_id=", 32), ("channels=", 48), ("command=", 56)]:
        assert (field in frame.fields()) == (n >= threshold)


def test_resync_and_invalid_data():
    good = pulses(bytes.fromhex("a3465016010023d0"))
    bad = pulses(bytes.fromhex("a3465016010023d1"))
    assert not list(aok.decode(good[2:]))
    frames = list(aok.decode(good[:10] + (300, 300) + bad + (5000,) + good))
    assert [frame.bits for frame in frames] == [4, 64, 64]
    assert [frame.checksum_ok for frame in frames] == [False, False, True]
    (wrong,) = aok.decode(pulses(bytes.fromhex("a4465016010023d0")))
    assert not wrong.header_ok and "remote_id" not in wrong.fields()


def test_timing_vector():
    blob = bytes.fromhex("00 09 03 E0 1E 5C 01 E4 03 5C 01")
    assert strict_unpack(blob) == Signal(7904, (348, 996, 348))
    assert strict_unpack(blob).pack() == blob
    prefix, issues = unpack(blob[:-1])
    assert prefix.durations == (348, 996)
    assert "dangling timing byte" in issues


@pytest.mark.parametrize(
    "blob",
    [
        "",
        "00050100001200",
        "00050101000000",
        "000700010001000200",
        "000501010001",
        "000501010001000200",
        "00070101000100",
    ],
)
def test_reject_malformed(blob):
    with pytest.raises(ValueError):
        strict_unpack(bytes.fromhex(blob))


@pytest.mark.parametrize("durations", [(), (1, 1), (0,), (65536,), (1,) * 257, (True,)])
def test_invalid_timings(durations):
    with pytest.raises(ValueError):
        Signal(5000, durations).pack()
