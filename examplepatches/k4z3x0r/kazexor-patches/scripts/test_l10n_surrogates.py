#!/usr/bin/env python3
# Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
# SPDX-License-Identifier: GPL-3.0-or-later
import unittest

from build_all_apps_l10n import fix_surrogates, unescape_java


class SurrogateTests(unittest.TestCase):
    def test_java_escaped_pair_becomes_one_character(self):
        self.assertEqual(unescape_java("Hi \\uD83D\\uDE00"), "Hi \U0001F600")

    def test_lone_half_is_dropped_and_output_encodes(self):
        self.assertEqual(fix_surrogates("a\ud83db\ude00c").encode("utf-8"), b"abc")


if __name__ == "__main__":
    unittest.main()
