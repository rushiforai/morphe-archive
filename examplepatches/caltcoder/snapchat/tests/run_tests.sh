#!/usr/bin/env bash
set -e

echo "=== Running Morphe Snapchat Patch Tests ==="
python3 -m unittest discover -s tests -p "test_*.py" -v
echo "=== All tests passed successfully! ==="
