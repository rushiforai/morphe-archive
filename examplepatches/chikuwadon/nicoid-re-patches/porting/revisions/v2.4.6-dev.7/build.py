"""Compile the settings overlay using the same pinned dependencies as dev.4."""
from hashlib import sha256
from pathlib import Path
import runpy
import menu_patch
from subprocess import run
import sys
from tempfile import TemporaryDirectory
from types import SimpleNamespace

HERE = Path(__file__).resolve().parent
PREVIOUS = HERE.parent / 'v2.4.6-dev.4'
sys.path.insert(0, str(PREVIOUS))
prior = runpy.run_path(str(PREVIOUS / 'build.py'))


def main(tools, output, inputs):
    pins = {
        'android.jar': 'cf4aed5e458deb48ddc0ca92fc25156e6f478d9d5c1d948cdd1817a67ee11b32',
        'ecj.jar': '01f5a92ac19bb2b3bf85e295a68f2c73c264369109158b566ce9b490af982948',
        'r8.jar': 'f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3',
    }
    for name, digest in pins.items():
        if sha256((inputs / name).read_bytes()).hexdigest() != digest:
            raise ValueError(name)

    build = prior['build']
    cp = build.__globals__['classpath'](tools)
    with TemporaryDirectory() as tmp:
        work = Path(tmp)
        classes = work / 'classes'
        dex = work / 'dex'
        dex.mkdir()
        run(['java', '-jar', str(inputs/'ecj.jar'), '-8', '-proc:none', '-nowarn',
             '-cp', str(inputs/'android.jar'), '-d', str(classes),
             str(HERE/'SettingsValueStyle246.java'), str(HERE/'UploaderMenu277.java'), str(HERE/'RuntimeSymbols.java')], check=True)
        files = sorted([*classes.rglob('SettingsValueStyle246*.class'), *classes.rglob('UploaderMenu277*.class')])
        run(['java','-cp',str(inputs/'r8.jar'),'com.android.tools.r8.D8','--min-api','14',
             '--lib',str(inputs/'android.jar'),'--classpath',str(classes),
             '--output',str(dex),*map(str,files)],check=True)
        edited = work / 'edited'
        run(['java','-cp',cp,'org.jf.baksmali.Main','d','-a','28','-o',str(edited),
             str(dex/'classes.dex')],check=True)
        additions = {p.relative_to(edited) for p in edited.rglob('*.smali')}
        if additions != ({p.relative_to(PREVIOUS/'smali') for p in (PREVIOUS/'smali').rglob('*.smali')}
                         | menu_patch.expected_classes()):
            raise ValueError('Unexpected settings class inventory')

        def apply(root):
            prior['settings'].apply(root)
            menu_patch.edit(root)
            for path in additions:
                (root/'helpers.mpe.src'/path).write_bytes((edited/path).read_bytes())

        original_audit = prior['settings'].audit_source
        def audit_source(raw):
            return menu_patch.allow_audited_classes(original_audit(raw))
        prior['settings'].audit_source = audit_source

        steps = tuple(prior[name] for name in ('build_login','frames','livedraw','platform246','live','jumbo'))
        build(tools,output,version='2.4.6-dev.7',extra=(*steps,SimpleNamespace(apply=apply)),
              bundle_step=lambda old,root,java: prior['checked_bundle'](old,root,java,inputs),
              additions=additions,equivalent=prior['equivalent'])


if __name__ == '__main__':
    main(*(Path(arg).resolve() for arg in sys.argv[1:]))
