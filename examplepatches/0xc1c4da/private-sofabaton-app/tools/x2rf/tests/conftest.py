from pathlib import Path

import pytest

from x2rf import hub


@pytest.fixture
def profile(tmp_path):
    template = Path(__file__).parents[1] / "examples/aok.yaml"
    text = template.read_text().replace("remote_id:", "remote_id: 0x465016")
    path = tmp_path / "aok.yaml"
    path.write_text(text.replace("channels:", "channels: 0x0100"))
    return path


@pytest.fixture(autouse=True)
def offline(monkeypatch):
    # No test should ever start the real LAN transport, even with X2RF_HUB set.
    def refuse(*args, **kwargs):
        pytest.fail("attempted live hub connection")

    monkeypatch.setattr(hub.X1Proxy, "start", refuse)
    monkeypatch.delenv("X2RF_HUB", raising=False)
