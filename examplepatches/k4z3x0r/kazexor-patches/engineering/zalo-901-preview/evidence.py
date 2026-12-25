# Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
# SPDX-License-Identifier: GPL-3.0-or-later
"""Generate the public Zalo selection evidence index from the reviewed registry."""
import json
import re
from collections import Counter
from pathlib import Path

from audit import ROOT
from verify import verify_catalog

LABELS = {
    'ORIGINAL': 'Mã riêng',
    'UPSTREAM_PERMITTED': 'Dùng lại theo giấy phép',
    'UPSTREAM_SUBSTANTIALLY_MODIFIED': 'Sửa đổi đáng kể',
}
PERMISSION = re.compile(r'(?:Manifest\.permission\.|android\.permission\.)([A-Z][A-Z_0-9]+)')


def main():
    catalog = json.loads((ROOT / 'patches-list.json').read_bytes())
    verify_catalog(catalog)
    names = [p['name'] for p in catalog['patches'] if any(
        target['packageName'] == 'com.zing.zalo' for target in p['compatiblePackages'])]
    registry = json.loads((ROOT / 'docs/provenance-registry.json').read_bytes())
    rows = [p for p in registry['patches'] if p['packageName'] == 'com.zing.zalo']
    by_name = {p['name']: p for p in rows}
    if len(rows) != len(names) or set(names) != set(by_name):
        raise ValueError('Registry and catalog disagree')
    groups = Counter(LABELS[p['classification']] for p in rows)
    lines = ['# Zalo 26.12.01 · Nguồn gốc và bằng chứng kiểm thử', '',
             ' · '.join(f'{label} **{groups[label]}**' for label in LABELS.values()), '',
             'Phân loại theo [hồ sơ dự án](../../docs/provenance-registry.json). '
             'Mỗi liên kết tệp trỏ tới dòng đang được đối chiếu. Commit là mốc triển khai trong hồ sơ. '
             'Xem [các thành phần dùng chung](runtime-audit.md) trước khi kết luận hai lựa chọn trùng nhau.', '',
             'Cột quyền chỉ liệt kê hằng quyền Android viết trực tiếp trong các tệp đối chiếu. '
             'Dấu — nghĩa là chưa thấy trong phạm vi này. Không thể suy ra quyền đã cấp hoặc đã sử dụng. '
             'Cột máy thật dành cho bản hiện tại. Kết quả biên dịch và kiểm thử mô phỏng được ghi riêng trong các biên bản kỹ thuật.', '',
             '| Lựa chọn Morphe | Nguồn gốc | Mã và commit | Tham chiếu quyền | Máy thật |',
             '|---|---|---|---|---|']
    for name in names:
        row = by_name[name]
        links, permissions = [], set()
        for site in row['implementation']:
            path, line, revision = site['path'], site['line'], site['commit']
            source = (ROOT / path).read_text(encoding='utf-8')
            if source.splitlines()[line - 1].strip() != site['anchor'] or not re.fullmatch('[a-f0-9]{40}', revision):
                raise ValueError(f'Stale evidence for {name}')
            permissions.update(PERMISSION.findall(source))
            links.append(f'[{Path(path).name}](../../{path}#L{line}) '
                         f'[{revision[:8]}](https://github.com/k4z3x0r/kazexor-patches/commit/{revision})')
        source_links = [f'[{i}]({url})' for i, url in enumerate(row.get('upstream', []), 1)]
        origin = ' '.join([LABELS[row['classification']], *source_links])
        lines.append(f"| {name} | {origin} | {'<br>'.join(links)} | {', '.join(sorted(permissions)) or '—'} | NOT_RUN |")
    Path(__file__).with_name('selection-evidence.md').write_text('\n'.join(lines) + '\n', encoding='utf-8')


if __name__ == '__main__':
    main()
