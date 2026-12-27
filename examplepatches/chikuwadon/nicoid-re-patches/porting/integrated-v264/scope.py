"""Source ownership from the existing per-revision manifests, never binaries."""
from collections import defaultdict
import json
from pathlib import Path

REV = Path(__file__).resolve().parent.parent/'revisions'
H = 'nicoid/helpers.mpe'
M = 'nicoid/material-slider.mpe'


def reviewed_types():
    scope = defaultdict(dict)

    def add(payload, typ, kind='replace'):
        if typ not in scope[payload]:
            scope[payload][typ] = kind

    for number in range(3,7):
        revision = REV/f'v2.6.4-dev.{number}'
        for path in revision.glob('*/types.txt'):
            for typ in path.read_text().splitlines():
                add(H,typ)
        for path in revision.glob('*/additions.txt'):
            for typ in path.read_text().splitlines():
                add(H,typ,'add')
    for typ in ('PageGlass257','PatchVersion237'):
        add(H,'Le/e/a/'+typ+';')
    for typ in ('MyPageSite299','MyPageSite299$Install','MyPageSite299$Guard',
                'MyPageWebPolicy299','MyPageWebTrace300','MyPageWebProbe302'):
        add(M,'Le/e/a/'+typ+';')
    for number in range(8,19):
        revision = REV/f'v2.6.4-dev.{number}'
        for item in json.loads((revision/'overlays.json').read_text()):
            add(item.get('payload',H),item['type'],item['kind'])
    for typ in ('LegacyOkHttpPrune262','MaterialPilotExtension'):
        add('classes.dex','Lapp/nicoid/patches/'+typ+';')
    return dict(scope)
