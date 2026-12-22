import json
with open('patches-list.json') as f:
    data = json.load(f)
if isinstance(data, list):
    patches = data
elif isinstance(data, dict):
    patches = data.get('patches', data.get('items', []))
for p in patches:
    name = p.get('name', '')
    if any(kw in name for kw in ['Clipboard Enhancements', 'Dictation filler', 'Emoji Frequent', 'Emoji Search', 'Enable OCR', 'cursor trackpad', 'Incognito Mode', 'Latin Globe', 'Long-Press Editing', 'Mic During Call', 'Per-app profiles', 'Rounded Keyboard', 'Selection Caps', 'Change package name', 'Gboard Flag Family']):
        print(f"ID: {p.get('id', 'N/A')} | Name: {name} | Use: {p.get('use', 'N/A')}")
