"""Reject an unapproved semantic-release decision before prepare."""
import os
import re
import sys

expected = os.environ.get("EXPECTED_RELEASE_VERSION", "")
actual = sys.argv[1]
if not re.fullmatch(r"(?:0|[1-9][0-9]*)(?:[.](?:0|[1-9][0-9]*)){2}", expected):
    print("Expected a stable release version such as 2.1.0 without a v prefix.")
    sys.exit(1)
if actual != expected:
    print(f"Release blocked. Expected {expected}, semantic-release computed {actual}.")
    sys.exit(1)
