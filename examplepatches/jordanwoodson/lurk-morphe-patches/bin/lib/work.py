"""The work directory of this checkout for the Python scripts, as bin/lib/common.sh decides it."""
import os
import subprocess
from pathlib import Path


def work_dir():
    """$MORPHE_WORK when set, a git worktree's own directory in one, else ~/build/lurk-morphe-patches."""
    if os.environ.get("MORPHE_WORK"):
        return Path(os.environ["MORPHE_WORK"])
    common = Path(__file__).resolve().with_name("common.sh")
    # The trailing echo is the only line on stdout; what common.sh says goes to stderr.
    return Path(subprocess.run(["bash", "-c", 'source "$1" >&2; echo "$WORK"', "bash", str(common)],
                               check=True, capture_output=True, text=True).stdout.strip())
