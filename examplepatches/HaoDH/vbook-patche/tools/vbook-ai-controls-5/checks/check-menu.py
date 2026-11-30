from pathlib import Path
import xml.etree.ElementTree as ET
import sys
p=Path(sys.argv[1]);texts=[n.get('text') for n in ET.parse(p).iter('node')]
assert 'Hàng đợi AI' in texts, 'Native chapter menu entry is missing'
assert 'HÀNG ĐỢI AI' not in texts, 'Floating queue button is still visible'
print('Native menu entry present; floating queue button absent')
