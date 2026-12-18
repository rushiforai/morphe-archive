import json
d = json.load(open('patches-list.json'))
total = len(d['patches'])
enabled = sum(1 for p in d['patches'] if p.get('use') is True)
disabled = sum(1 for p in d['patches'] if p.get('use') is not True)
print(f'Total patches: {total}')
print(f'Enabled (use=true): {enabled}')
print(f'Disabled: {disabled}')
if disabled > 0:
    print('Disabled patches:')
    for p in d['patches']:
        if p.get('use') is not True:
            print(f'  - {p.get("name")} (use={p.get("use")})')
