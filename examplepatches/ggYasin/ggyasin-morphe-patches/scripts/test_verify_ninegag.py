#!/usr/bin/env python3
"""Unit regressions for audited version dispatch, DEX scope and XML comparison."""
import unittest
import xml.etree.ElementTree as ET
import verify_ninegag
from verify_ninegag import canonical


class VersionProfileTests(unittest.TestCase):
    def test_new_play_build_uses_independently_audited_descriptors(self):
        profile = verify_ninegag.profile_for_version(('8.30.07', '80300700'))
        self.assertEqual(profile['display'], 'Lwb4;->j(ILjava/lang/String;Z)Ljava/util/List;')
        self.assertEqual(profile['policy'], 'Lnb;->b(ZLhk7;Lpb;)Lma;')
        self.assertEqual(profile['blocker'], 'Lma;->a:Lma;')

    def test_previous_nullable_build_keeps_its_own_profile(self):
        profile = verify_ninegag.profile_for_version(('8.26.1', '80260100'))
        self.assertEqual(profile['policy'], 'Lgb;->b(ZLo57;Lib;)Lfa;')
        self.assertEqual(profile['blocker'], 'Lfa;->a:Lfa;')

    def test_same_version_name_with_unknown_code_is_rejected(self):
        with self.assertRaisesRegex(ValueError, 'Unaudited'):
            verify_ninegag.profile_for_version(('8.30.07', '80300701'))

    def test_future_version_is_not_treated_as_legacy(self):
        with self.assertRaisesRegex(ValueError, 'Unaudited'):
            verify_ninegag.profile_for_version(('99.0', '99000000'))


class MethodPreservationTests(unittest.TestCase):
    def test_only_the_three_explicit_patch_seams_may_change(self):
        self.assertEqual(verify_ninegag.unexpected_method_changes(
                                 {'policy': 'old', 'maintenance': 'keep'},
                                 {'policy': 'new', 'maintenance': 'corrupt'}, {'policy'}), ['maintenance'])


class CanonicalXmlTests(unittest.TestCase):
    def test_inline_text_tail_change_is_detected(self):
        original = ET.fromstring('<string>Read <b>this</b> safe</string>')
        changed = ET.fromstring('<string>Read <b>this</b> CHANGED</string>')
        self.assertNotEqual(canonical(original), canonical(changed))

    def test_formatting_only_tail_whitespace_is_ignored(self):
        original = ET.fromstring('<resources><string name="x">value</string></resources>')
        formatted = ET.fromstring('<resources>\n  <string name="x">value</string>\n</resources>')
        self.assertEqual(canonical(original), canonical(formatted))


if __name__ == '__main__':
    unittest.main()
