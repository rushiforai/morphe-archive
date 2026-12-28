import io
import struct
import unittest
import zipfile
from xml.etree import ElementTree as ET

from check_beta_startup import check_device, check_manifest, check_storage


class StartupTest(unittest.TestCase):
    def test_abi_and_sdk(self):
        for primary in ('armeabi-v7a', 'arm64-v8a'):
            check_device(primary, 'armeabi-v7a,armeabi', 29)
        for args in [('arm64-v8a', '', 34), ('x86_64', 'x86,armeabi-v7a', 30),
                     ('armeabi-v7a', 'armeabi-v7a', 28)]:
            with self.subTest(args=args), self.assertRaises(RuntimeError):
                check_device(*args)

    def test_manifest(self):
        root = ET.Element('manifest', package='com.opera.browser.beta', versionCode='1910506306',
                          versionName='105.1.5290.91889')
        app = ET.SubElement(root, 'application', multiArch='true', use32bitAbi='true',
                            extractNativeLibs='false')
        check_manifest(root)
        for element in (root, app):
            for key in list(element.attrib):
                original = element.attrib.pop(key)
                with self.subTest(key=key), self.assertRaises(RuntimeError):
                    check_manifest(root)
                element.set(key, original)

    def test_alignment_uses_local_header(self):
        entry = zipfile.ZipInfo('lib/armeabi-v7a/libopera.so')
        entry.header_offset = 16254
        raw = io.BytesIO(bytes(16254 + 26) + struct.pack('<HH', 27, 73))
        check_storage(raw, entry)
        entry.compress_type = zipfile.ZIP_DEFLATED
        with self.assertRaisesRegex(RuntimeError, 'uncompressed'):
            check_storage(raw, entry)
        entry.compress_type = zipfile.ZIP_STORED
        raw = io.BytesIO(bytes(16254 + 26) + struct.pack('<HH', 27, 72))
        with self.assertRaisesRegex(RuntimeError, 'alignment'):
            check_storage(raw, entry)
