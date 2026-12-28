import unittest
from io import BytesIO
from struct import unpack

from plan import index, instructions


class PlanTest(unittest.TestCase):
    def test_copy_from_both_inputs_and_insert_literals(self):
        source = b'unchanged source'
        manifests = b'inserted from Lovely'
        result = b'<' + source + b':' + manifests + b'>'
        stream = BytesIO(b''.join(instructions(source, manifests, index(manifests), result)))
        output = bytearray()
        offsets = []
        while length := unpack('>i', stream.read(4))[0]:
            if length < 0:
                output.extend(stream.read(-length))
            else:
                offset = unpack('>i', stream.read(4))[0]
                offsets.append(offset)
                output.extend((source + manifests)[offset:offset + length])
        self.assertEqual(stream.read(), b'')
        self.assertEqual(offsets, [0, len(source)])
        self.assertEqual(output, result)
