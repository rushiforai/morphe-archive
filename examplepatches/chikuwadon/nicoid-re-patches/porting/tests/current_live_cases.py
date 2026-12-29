"""Execute unchanged historical live fixtures against the actual candidate classes.

Android widget and storage APIs remain deterministic host doubles, as they were
in the historical fixture. Production Java is never staged or recompiled here.
"""
import ast
import os
from pathlib import Path
import subprocess

# These support methods are the current ScrollCase call graph. Other
# methods require the APK's activity/adapter context, which is outside
# this deterministic ListView fixture. Enjarify projects their *real*
# method bodies, not stubs; preserve all fields and static initialization.
METHODS = {
    'LocalReload244': {'<clinit>', 'pulling'},
    'TabMotion241': {'<clinit>', 'applied248', 'clearNative248', 'layoutMoved248',
        'markNative248', 'nextPage249', 'page249', 'retry250', 'timeout248', 'waitMillis249'},
}
OWNERS = {'NicoliveData', 'NicoliveCatalog', 'NicoliveDiagnostics', 'SmoothTabRestore204'} | METHODS.keys()


def select_support_methods(owner, dex_class):
    if '$' in owner or owner not in METHODS:
        return
    dex_class.parseData()
    # Refuse silent omission when an exercised method is renamed. Never
    # select individual instructions or rewrite production method bodies.
    required = METHODS[owner]
    dex_class.data.methods = [m for m in dex_class.data.methods if m.id.name.decode() in required]
    if {m.id.name.decode() for m in dex_class.data.methods} != required:
        raise ValueError('actual native-list support method missing: '+owner)



def put(root, name, text):
    path = root / name
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding='utf8')
    return path


def runtime_sources(path):
    # Reuse the original fixture *literals* without running its old source
    # staging pipeline or inventing a weaker replacement for its assertions.
    tree = ast.parse(path.read_text(encoding='utf8'))
    assignments = {}
    for node in ast.walk(tree):
        if isinstance(node, ast.Assign):
            for target in node.targets:
                if isinstance(target, ast.Name):
                    assignments.setdefault(target.id, []).append(node.value)
    def one(name):
        (value,) = assignments[name]
        return value
    scroll = ast.literal_eval(one('stubs'))
    if 'ScrollCase.java' not in scroll:
        raise ValueError('historical scroll case missing')
    # New Android calls used by today's restore code are neutral and
    # deterministic: no Refresh ancestor, one child, no layout in progress.
    # Preserve the original ListView counters/selection exactly.
    scroll['android/view/ViewParent.java']='package android.view; public interface ViewParent {ViewParent getParent();}'
    def append(name,members):
        original=scroll[name]
        if not original.endswith('}'): raise ValueError('invalid old Android double')
        scroll[name]=original[:-1]+members+'}'
    append('android/view/View.java','public ViewParent getParent(){return null;}'
           'private java.util.Map<Integer,Object> tags=new java.util.HashMap<>();'
           'public Object getTag(int id){return tags.get(id);}'
           'public void setTag(int id,Object v){if(v==null)tags.remove(id);else tags.put(id,v);}')
    append('android/widget/ListView.java','public int getFooterViewsCount(){return 0;}'
           'public int getChildCount(){return count>0?1:0;} public boolean isLayoutRequested(){return false;}')
    append('android/util/Log.java','public static int i(String a,String b){return 0;}')
    append('android/os/SystemClock.java','public static long elapsedRealtime(){return now;}')

    diag = {}
    sources = one('diag_paths')
    if not isinstance(sources, ast.List):
        raise ValueError('historical diagnostic fixtures changed')
    for value in sources.elts:
        if not isinstance(value, ast.Call) or not isinstance(value.func, ast.Name) or value.func.id != 'java' or len(value.args) != 3:
            raise ValueError('invalid diagnostic fixture declaration')
        name, content = map(ast.literal_eval, value.args[1:])
        diag[name] = content
    if 'TraceCase.java' not in diag:
        raise ValueError('historical diagnostic case missing')
    frame = one('test')
    if not isinstance(frame, ast.Call) or not isinstance(frame.func, ast.Name) or frame.func.id != 'java':
        raise ValueError('historical frame fixture changed')
    name, content = map(ast.literal_eval, frame.args[1:])
    if name != 'FrameCase.java' or content.count('FrameUnderTest.frame(')!=3:
        raise ValueError('historical frame assertion paths changed')
    # The only source change is the call target, from a pasted historical
    # method body to the current candidate method in NicoliveData.
    # Projection omits the JVM Exceptions attribute. The transparent
    # forwarding declaration restores checked-exception metadata only.
    frame = {name: content.replace('FrameUnderTest.frame(', 'actualFrame(').replace(
        'public class FrameCase{', 'public class FrameCase{'
        +'static byte[] actualFrame(InputStream in)throws IOException{return e.e.a.NicoliveData.frame(in);}')}
    return [('scroll', 'ScrollCase', scroll), ('diag', 'TraceCase', diag), ('frame', 'FrameCase', frame)]


def run_live_cases(rev, tmp, projected_cp, ecj):
    root = rev.parents[1]
    cp = str(projected_cp)
    for label, owner, fixtures in runtime_sources(rev/'v2.0.1-dev.7/tests/test_runtime.py'):
        folder = tmp / ('live-' + label)
        folder.mkdir()
        files = [put(folder, name, text) for name,text in fixtures.items()]
        # Each group gets its original Android doubles first in the CP. Do
        # not let a scroll/diagnostics double contaminate other host tests.
        subprocess.run(['javac','--release','11','-cp',cp,'-d',folder,*files],check=True,timeout=15)
        subprocess.run(['java','-Xverify:all','-Djava.io.tmpdir='+str(folder),'-cp',
                        os.pathsep.join((str(folder),cp)),owner],check=True,timeout=15)

    folder = tmp/'live-junit'
    folder.mkdir()
    jars = []
    for rel,name in (
        ('org/json/json/20260814/json-20260814.jar','json.jar'),
        ('junit/junit/4.13.2/junit-4.13.2.jar','junit.jar'),
        ('org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar','hamcrest.jar'),
    ):
        jar = folder/name
        subprocess.run(['python3','-B',root/'.github/scripts/fetch_ci_test_jar.py',rel,jar],check=True)
        jars.append(str(jar))
    # Preserve the exact org.json version of the old JUnit tests, not the
    # Android doubles or org.json implementation in the host framework jar.
    cp = os.pathsep.join(jars+[cp])
    files=[]
    names=[]
    for version,name,count in (
        ('v2.0.0-dev.1','NicoliveAccessLabelsTest',3),
        ('v2.0.1-dev.2','NicoliveThumbnailFallbackTest',4),
    ):
        src=rev/version/'tests/e/e/a'/(name+'.java')
        text=src.read_text(encoding='utf8')
        if text.count('@Test')!=count:
            raise ValueError('JUnit test count changed: '+name)
        # Identical type, using binary spelling for projected InnerClasses.
        text=text.replace('NicoliveData.Program','NicoliveData$Program')
        files.append(put(folder,src.name,text))
        names.append('e.e.a.'+name)
    subprocess.run(['java','-jar',str(ecj),'-8','-nowarn','-proc:none','-cp',cp,
                    '-d',folder,*files],check=True,timeout=15)
    subprocess.run(['java','-Xverify:all','-cp',os.pathsep.join((str(folder),cp)),
                    'org.junit.runner.JUnitCore',*names],check=True,timeout=15)
