from pathlib import Path
import json
x=json.loads(Path(__file__).with_name('device-results.json').read_text(encoding='utf-8'))
for c in x['cases']:
 assert c['expectedBefore'] in c['before'],c['case']
 assert c['expectedAfter'] in c['after'],c['case']
assert '3/13' in x['retryAfter']
print('4 recorded USB regression scenarios passed; these are captured results, not a fresh device run')
