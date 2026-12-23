import unittest
from xml.etree import ElementTree as ET

from check_manager_apk import targets, decode


class ShareFilterTest(unittest.TestCase):
    def setUp(self):
        self.root = ET.fromstring("""
        <manifest><application>
          <activity-alias exported="true" name="share" targetActivity="download">
            <intent-filter>
              <action name="android.intent.action.SEND"/>
              <category name="android.intent.category.DEFAULT"/>
              <data mimeType="text/plain"/>
            </intent-filter>
          </activity-alias>
        </application></manifest>""")
        self.alias = self.root.find('application/activity-alias')

    def test_text_and_wildcards(self):
        for mime in ['text/plain', 'text/*', '*/*']:
            self.alias.find('intent-filter/data').set('mimeType', mime)
            self.assertEqual(list(targets(self.root)), [('share', mime, 'download')])

    def test_scheme_and_wrong_mime(self):
        data = self.alias.find('intent-filter/data')
        data.set('mimeType','image/png')
        self.assertFalse(list(targets(self.root)))
        data.set('mimeType','text/plain')
        data.set('scheme','https')
        self.assertFalse(list(targets(self.root)))

    def test_unavailable(self):
        for key, value in [('exported','false'),('enabled','false'),('permission','private')]:
            attrs = self.alias.attrib.copy()
            self.alias.set(key,value)
            self.assertFalse(list(targets(self.root)))
            self.alias.attrib = attrs

    def test_different_filters_do_not_combine(self):
        rule = self.alias.find('intent-filter')
        category = rule.find('category')
        rule.remove(category)
        ET.SubElement(self.alias,'intent-filter').append(category)
        self.assertFalse(list(targets(self.root)))

    def test_truncated_chunk(self):
        with self.assertRaises(ValueError):
            decode(bytes.fromhex('030008001000000001001c0010000000'))


if __name__ == '__main__':
    unittest.main()
