#!/usr/bin/env python3
"""Ports the chosen HushGram features into this repository.

Usage: python -I scripts/port-hushgram.py <HushGram checkout>

HushGram (https://github.com/SysAdminDoc/HushGram, GPLv3) is one big, tightly linked code base. This
script starts at the patches named in NAMES, follows what each declaration really uses and writes only
that, with the original file headers, to the app/hushgram source folders. Those files carry MARK and are
written over on the next run. The files there without it are ours: small stand-ins for the parts of
HushGram that Vetra has its own version of (settings, downloads, glass, chat lock).
"""
import collections
import os
import re
import sys

ROOT=sys.argv[1]+'/patches/src/main/kotlin/app/morphe/'
HEAD=re.compile(r'^(?:(?:private|internal|public|data|sealed|enum|abstract|open|annotation|infix|operator|tailrec|inline|const|lateinit|value|suspend|override)\s+)*(?:(fun)\s+(?:<[^>]*>\s*)?(?:interface\s+(\w+)|(?:[\w.<>?*, ]+\.)?(\w+)\s*\()|(?:val|var)\s+(?:<[^>]*>\s*)?(?:[\w.<>?*, ]+\.)?(\w+)|(?:class|object|interface|typealias)\s+(\w+))')
class D: pass
decls=[]; files={}; bypkg=collections.defaultdict(lambda: collections.defaultdict(list))
def nocom(t):
    t=re.sub(r'/\*.*?\*/','',t,flags=re.S); return re.sub(r'(?m)(?<![:"\w])//.*$','',t)
for d,_,fs in os.walk(ROOT):
    for f in fs:
        if not f.endswith('.kt'): continue
        p=os.path.join(d,f).replace('\\','/'); L=open(p,encoding='utf8').read().split('\n'); rel=p[len(ROOT):]
        pkg=''; imps={}; i=0; body=0
        for i,l in enumerate(L):
            if l.startswith('package '): pkg=l[8:].strip(); body=i+1
            m=re.match(r'import ([\w.]+)(?: as (\w+))?$',l)
            if m: imps[m[2] or m[1].split('.')[-1]]=m[1]; body=i+1
        starts=[];pend=None;incom=False;raw=False
        for i in range(body,len(L)):
            l=L[i]
            if raw:
                if l.count('"""')%2: raw=False
                continue
            if incom:
                if '*/' in l: incom=False
                continue
            if l.startswith('/*'):
                if pend is None: pend=i
                if '*/' not in l: incom=True
                continue
            if l.startswith('//') or l.startswith('@'):
                if pend is None: pend=i
                if HEAD.match(re.sub(r'^@\w+(\([^)]*\))?\s*','',l)) and l.startswith('@') and HEAD.match(re.sub(r'^@\w+(\([^)]*\))?\s*','',l)): starts.append((pend,i)); pend=None
                continue
            m=HEAD.match(l)
            if m: starts.append((pend if pend is not None else i,i)); pend=None
            elif l.strip() and not l[0].isspace() and l[0] not in ')}]': print('??',rel,i+1,l[:80]) if '-v' in sys.argv else None
            if l.count('"""')%2: raw=True
        F=files[rel]=dict(pkg=pkg,imps=imps,decls=[],lines=L,head=L[:body])
        for k,(s,h) in enumerate(starts):
            e=starts[k+1][0] if k+1<len(starts) else len(L)
            line=re.sub(r'^@\w+(\([^)]*\))?\s*','',L[h]); m=HEAD.match(line)
            x=D(); x.file=rel; x.name=next(g for g in m.groups()[1:] if g); x.s=s;x.e=e;x.text='\n'.join(L[s:e]); x.n=e-s
            x.priv=bool(re.match(r'(?:\w+ )*private (?!constructor)',line)); x.code=nocom(x.text); F['decls'].append(x); decls.append(x); bypkg[pkg][x.name].append(x)
ID=re.compile(r'[A-Za-z_]\w*')
def refs(x):
    F=files[x.file]; out=[]
    for w in set(ID.findall(x.code)):
        loc=[y for y in F['decls'] if y.name==w]
        if loc: out+=loc
        elif w in F['imps']:
            q=F['imps'][w]; pk,n=q.rsplit('.',1)
            if pk in bypkg: out+=[y for y in bypkg[pk].get(n,[]) if not y.priv]
        else: out+=[y for y in bypkg[F['pkg']].get(w,[]) if not y.priv]
    return [y for y in out if y is not x]
def shake(roots,stop):
    seen=[];S=set();q=list(roots)
    while q:
        x=q.pop()
        if id(x) in S or x.name in stop: continue
        S.add(id(x)); seen.append(x); q+=refs(x)
    return seen
NAMES="""Ask before a call|Chat history tools|Double tap to skip on Reels|Pinch to zoom on Reels|Hide AI-labeled reels|Hide paid partnership Reels|Hide reels with few views|Hide reels by caption words|Hide reels you've seen|Keep the reel speed|Keep playing in the background|Seek bar on feed videos|Tap a feed video to pause it|Show a post's exact time|Show a reel's exact time|Search comments|Translate comments automatically|Seek bar on stories|Speed button on stories|Upload stories at full quality|Ask before a follow|Sent follow requests|Show hidden like counts|Spoof location|Data saver|Clear the media cache""".split('|')
STOP={'settingsPatch','instagramExtensionPatch','instagramRuntimeFloorPatch','AppCompatibilities'}
def root(n):
    r=[x for x in decls if 'name = "'+n+'"' in x.text and 'Patch(' in x.text]; assert len(r)==1,(n,r); return r[0]
H=sys.argv[1]+'/extensions/'
JROOTS=[H+'instagram/src/main/java/',H+'shared/library/src/main/java/']
class M: pass
class C: pass
CL={}   # fq -> class
BYS=collections.defaultdict(list)
MH=re.compile(r'(\w+)\s*(\(|=|;|,|\{|$)')
def jnocom(t):
    t=re.sub(r'/\*.*?\*/','',t,flags=re.S); return re.sub(r'(?m)(?<![:"])//.*$','',t)
def strip_str(t): return re.sub(r'"(?:\\.|[^"\\\n])*"','""',t)
for R in JROOTS:
    for d,_,fs in os.walk(R):
        for f in fs:
            if not f.endswith('.java') or f in('package-info.java','L10nTranslations.java'): continue
            p=os.path.join(d,f).replace('\\','/'); L=open(p,encoding='utf8').read().replace('\r','').split('\n')
            c=C(); c.path=p; c.rel=p[len(R):]; c.name=f[:-5]; c.lines=L; c.imps={}; c.simps={}; c.pkg=''
            c.members=[]; open_=None
            for i,l in enumerate(L):
                m=re.match(r'package ([\w.]+);',l); 
                if m: c.pkg=m[1]
                m=re.match(r'import static ([\w.]+)\.(\w+);',l)
                if m: c.simps[m[2]]=m[1]
                m=re.match(r'import ([\w.]+)\.(\w+);',l)
                if m: c.imps[m[2]]=m[1]+'.'+m[2]
                if open_ is None and re.match(r'(?:public |final |abstract |strictfp )*(class|interface|enum|@interface|record) ',l): open_=i
            c.decl=open_; c.kind=re.search(r'(class|interface|enum|record) ',L[open_])[1]
            k=open_
            while '{' not in L[k]: k+=1
            c.body=k+1; c.header='\n'.join(L[open_:k+1])
            c.end=max(i for i,l in enumerate(L) if l.startswith('}'))
            c.fq=c.pkg+'.'+c.name; CL[c.fq]=c; BYS[c.name].append(c)
            if c.kind!='class': continue
            starts=[];pend=None;incom=False;prevend=True
            i=c.body
            while i<c.end:
                l=L[i]; s=l[4:] if l.startswith('    ') else ''
                if incom:
                    if '*/' in l: incom=False
                    i+=1; continue
                if s and not s[0].isspace():
                    if s.startswith('/*'):
                        if pend is None: pend=i
                        if '*/' not in l: incom=True
                    elif s.startswith('//') or (s.startswith('@') and not s.startswith('@interface') and re.match(r'@[\w.]+(\([^)]*\))?\s*$',s)):
                        if pend is None: pend=i
                    elif s[0] in '})]' : pass
                    elif prevend:
                        starts.append((pend if pend is not None else i,i)); pend=None
                # is statement ended?
                if s and not s[0].isspace() and not s.startswith(('/*','//','@')) or (starts and not incom and l.strip()):
                    code=re.sub(r'//.*','',l).rstrip()
                    if s.startswith('@') and re.match(r'@[\w.]+(\([^)]*\))?\s*$',s): pass
                    elif s and not s[0].isspace() and not s.startswith(('/*','//')):
                        prevend=code.endswith((';','}'))
                    elif code.strip(): 
                        if code.endswith(';') and not prevend:
                            # continuation of a field initialiser at deeper indent; only ends if braces balanced
                            seg='\n'.join(L[starts[-1][1]:i+1]) if starts else ''
                            seg=strip_str(re.sub(r"'(?:\\.|[^'])'","''",jnocom(seg)))
                            prevend=seg.count('{')==seg.count('}') and seg.count('(')==seg.count(')')
                i+=1
            for k,(s,h) in enumerate(starts):
                e=starts[k+1][0] if k+1<len(starts) else c.end
                x=M(); x.c=c; x.s=s; x.e=e; x.text='\n'.join(L[s:e]); x.code=strip_str(jnocom(x.text)); x.n=e-s
                hd=re.sub(r'^\s*(@[\w.]+(\([^)]*\))?\s*)*','',jnocom('\n'.join(L[h:min(h+6,e)])))
                mm=re.match(r'(?:(?:public|private|protected|static|final|abstract|sealed)\s+)*(class|interface|enum|record)\s+(\w+)',hd)
                x.kind='field'; x.static=bool(re.match(r'(?:(?:public|private|protected|final|abstract|synchronized|volatile|native|transient)\s+)*static\b',hd))
                x.override='@Override' in '\n'.join(L[s:h+1])
                if mm: x.kind='type'; x.names=[mm[2]]
                elif re.match(r'static\s*\{|\{',hd): x.kind='init'; x.names=['<init>']
                else:
                    q=re.search(r'(\w+)\s*(\(|=|;)',hd); 
                    pre=hd[:q.start()]; x.names=[q[1]]
                    if q[2]=='(': x.kind='ctor' if q[1]==c.name else 'method'
                    else:
                        # a, b, c;
                        first=hd.split(';')[0]
                        if q[2]==';': 
                            t=re.findall(r'(\w+)\s*(?=,|$)',first); x.names=t or x.names
                        else:
                            t=re.match(r'[^=(]*',hd)[0]; x.names=[q[1]]+re.findall(r'(\w+)\s*,',t)
                c.members.append(x)
def resolve(c,w):
    if w in c.imps: return CL.get(c.imps[w])
    return CL.get(c.pkg+'.'+w)
def jshake(roots,stop):
    """roots: list of (class,membername); stop: set of simple class names left to adapters"""
    keep=set(); used={}; want=collections.defaultdict(set); dots=set(); stops=collections.defaultdict(set)
    q=[]
    def cls(c):
        if c.name in stop: return
        if c.fq in used: return
        used[c.fq]=c
        scan(c,strip_str(jnocom(c.header)))
        if c.kind!='class': scan(c,strip_str(jnocom('\n'.join(c.lines[c.body:c.end])))); return
        for m in c.members:
            if m.kind in('ctor','init') or m.override or (not m.static and set(m.names)&dots) or set(m.names)&want[c.fq]: mem(m)
    def mem(m):
        if id(m) in keep: return
        keep.add(id(m)); m.kept=True; scan(m.c,m.code)
    def need(c,n):
        if c.name in stop: stops[c.name].add(n); return
        want[c.fq].add(n); cls(c)
        for m in c.members:
            if n in m.names: mem(m)
        # inherited statics
        b=re.search(r'extends\s+(\w+)',c.header)
        if b:
            p=resolve(c,b[1])
            if p: need(p,n)
    def scan(c,code):
        nonlocal dots
        for a,b in re.findall(r'\b([A-Z]\w*)\s*(?:\.|::)\s*(\w+)',code):
            k=resolve(c,a)
            if k and k is not c: need(k,b)
        ids=set(re.findall(r'[A-Za-z_]\w*',code))
        for w in ids:
            if w in c.simps:
                k=CL.get(c.simps[w]); 
                if k: need(k,w)
            k=resolve(c,w)
            if k and k is not c:
                if k.name in stop: stops[k.name].add('')
                cls(k)
            for m in c.members:
                if w in m.names: mem(m)
        new=set(re.findall(r'(?:\.|::)\s*([a-zA-Z_]\w*)',code))-dots
        if new:
            dots|=new
            for k in list(used.values()):
                for m in k.members:
                    if not m.static and set(m.names)&new: mem(m)
    for c,n in roots:
        cls(c)
        if n: need(c,n)
    return used,keep,stops
def jroots(kdecls):
    out=[]
    code='\n'.join(x.code for x in kdecls); words=set(ID.findall(code))
    for p in set(re.findall(r'EXTENSION_PACKAGE\}?/([\w/$]+)',code)):
        c=CL.get('app.hushgram.extension.instagram.'+p.split('$')[0].replace('/','.'))
        if not c: print('no class',p); continue
        out.append((c,None))
        for m in c.members:
            for n in m.names:
                if n in words: out.append((c,n))
    return out
JSTOP=set('Settings SettingsStatus FamilyNames HookStatus Logger Utils L10n HushgramPause Setting BooleanSetting StringSetting IntegerSetting LongSetting FloatSetting EnumSetting BaseSettings FeedFilterCounters DiagnosticCategory DiagnosticEvent AppLanguage StringRef ResourceUtils'.split())
# HushGram classes left out. The ported code gets a hand-written stand-in for each one it still names.
CUT = set("""
AccentColor AccentTheme AmbientLight AppProxy BackgroundHelpers BackgroundWork BarToast BlurCheck
BurnInGuard CarouselArrows CarouselPeek CategoryGroups CategoryTiles ChatBackground ChatList ChatLocks
ChatReels CollectionLocks CustomDialog DialogChoices DownloadHistory Downloader EmojiChoice EmojiFonts
FeedDownloadButton FeedSaveRow FollowDates Fonts FrostedBackdrop FullScreenBars GlassChat GlassMenu
GlassScreens GlassTabBar GlassTopBar HiddenChats HoldDownload HomeLogo HomeTopReport
HushgramPreferenceFragment LikePicture LogBufferManager MarkReadButton MediaSave MenuItems MessagesLock
MetaSees MicroG NewRowDots NotificationGroups OnlineHistory PatchFamily PinLock ProcessHistory
ProfileHistory ProfilePicture ProfilePictureViewer ReadHere ReelAutoScroll ReelBlurBars ReelDeclutter
ReelDownload ReelsTab ReelsTopBar ReportProblem ResumePlayback SaveControl SavedProfiles ScreenColors
ScreenReport SeekPreview SeenChoiceButton SeenChoices SettingsDialog SettingsEntry SettingsHeader
SettingsIcons SettingsLock SettingsRows SettingsScreenRow ShimmerTitle ShortcutCover StopLooping
StoryDownload StoryDownloadButton StoryFonts StoryMentions StoryPriority StoryReplyBox StoryTrayOrder
StoryViewers TabStart TextGrab ThreadSeen Unfollowers VersionCode VideoDownload VideoFrameRate
ViewingHistory
HiddenAccounts PictureFetch DashSave SeekSprites MediaUrlPolicy ConnectionClose
""".split())

# What Vetra's own start and settings pages call, which no patch does.
CALLED = {
    'BackgroundPlay': ['watch'],
    'CaptionWordReels': ['notPatterns'],
    'MediaCache': ['watch', 'clearNow', 'size'],
    'SentRequests': ['all', 'shownOwner', 'remove'],
    'SpoofLocation': ['parse'],
}

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
KOUT = REPO + '/patches/src/main/kotlin/app/hushgram/'
JOUT = REPO + '/extensions/instagram/src/main/java/app/hushgram/extension/'
MARK = 'Generated by scripts/port-hushgram.py from HushGram. Do not edit.'
# Everything Vetra adds starts switched off.
DEFAULTS = {'KEEP_REEL_SPEED': 'false', 'DEFAULT_PLAYBACK_QUALITY': 'false'}
LITERAL = r'"(?:\\.|[^"\\\n])*"'


def rebrand(text):
    """HushGram's name inside string literals, which people read, becomes Vetra's."""
    return re.sub(LITERAL, lambda m: m[0].replace('HushGram', 'Vetra').replace('"hushgram_', '"vetra_'), text)


def stamp(lines):
    """Puts MARK under a file's own header comment, or in front when it has none."""
    text = '\n'.join(lines)
    if text.startswith('/*'):
        end = text.index('*/')
        return text[:end].rstrip() + '\n *\n * ' + MARK + '\n */' + text[end + 2:]
    return '/* ' + MARK + ' */\n' + text


def clear(folder):
    for d, _, fs in os.walk(folder):
        for f in fs:
            p = os.path.join(d, f)
            if MARK in open(p, encoding='utf8').read():
                os.remove(p)


def write(path, text):
    if os.path.exists(path):
        raise SystemExit('refusing to write over the hand-written ' + path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf8', newline='\n') as f:
        f.write(re.sub(r'\n{3,}', '\n\n', text).rstrip() + '\n')


def emit_kotlin(kept):
    ids = {id(x) for x in kept}
    for rel, F in files.items():
        mine = [x for x in F['decls'] if id(x) in ids]
        if not mine:
            continue
        words = set(ID.findall('\n'.join(x.code for x in mine)))
        head = [l for l in F['head'] if not l.startswith('import ')]
        while head and not head[-1].strip():
            head.pop()
        imports = [l for l in F['head'] if l.startswith('import ') and re.split(r'[. ]', l.strip())[-1] in words | {'*'}]
        text = stamp(head) + '\n\n' + '\n'.join(imports) + '\n\n' + '\n'.join(x.text for x in mine)
        text = re.sub(r'\bapp\.morphe\.patches\.(instagram|shared)\b', r'app.hushgram.patches.\1', text)
        text = re.sub(r'\bapp\.morphe\.util\b', 'app.hushgram.util', text)
        # checkExtensionDescriptors looks constants up by name alone, and Vetra has its own of these.
        text = re.sub(r'\bEXTENSION_PACKAGE\b', 'HUSH_EXTENSION_PACKAGE', text)
        text = re.sub(r'\bEXTENSION_CLASS_DESCRIPTOR\b', 'HUSH_UTILS_DESCRIPTOR', text)
        # A patch only another one needs isn't offered by itself.
        text = re.sub(r'= bytecodePatch\(\n    name = "([^"]*)",.*?\n\) \{', lambda m: m[0] if m[1] in NAMES else '= bytecodePatch {',
                      text, flags=re.S)
        write(KOUT + rel, rebrand(text))


def emit_java(used, kept):
    for c in used.values():
        if c.kind != 'class':
            body = c.lines[c.body:c.end]
            code = strip_str(jnocom('\n'.join(body)))
        else:
            mine = [m for m in c.members if id(m) in kept]
            body = [l for m in mine for l in m.text.split('\n')]
            code = '\n'.join(m.code for m in mine)
        doc = c.decl
        while doc and not re.match(r'(import |package )', c.lines[doc - 1]):
            doc -= 1
        lead = '\n'.join(c.lines[doc:c.body])
        words = set(re.findall(r'\w+', code + '\n' + strip_str(jnocom(lead))))
        head = [l for l in c.lines[:doc] if not l.startswith('import ') or re.split(r'[.;]', l.strip())[-2] in words]
        text = stamp(head) + '\n' + lead + '\n' + '\n'.join(body).rstrip() + '\n}\n'
        if c.name == 'ChatPager':
            classic_row = '        View found = nearest(root, BUTTON_ROW);\n        if (!(found instanceof LinearLayout)) return null;'
            if text.count(classic_row) != 1:
                raise SystemExit('update the Vetra floating chat header adapter for ChatPager')
            text = text.replace(classic_row, '''        View found = nearest(root, BUTTON_ROW);
        if (!(found instanceof LinearLayout)) {
            ImageView made = FloatingChatHistoryButton.place(root, BUTTON_TAG, BUTTON_ICONS,
                    jumpWanted() ? L10n.t("Jump to the first message or a date") : L10n.t("Export chat"),
                    TAP, KEEP);
            if (made != null) button = new WeakReference<>(made);
            return made;
        }''')
            classic_source = '''        View list = ListSource.find(root);
        if (list == null) {
            Utils.showToastShort(L10n.t("Couldn't find this chat's messages."));
            return;
        }
        Run run = new Run(activity, new ListSource(list), target, exportName);'''
            if text.count(classic_source) != 1:
                raise SystemExit('update the Vetra Compose chat list adapter for ChatPager')
            text = text.replace(classic_source, '''        Source source = ComposeChatHistorySource.find(root);
        if (source == null) {
            View list = ListSource.find(root);
            if (list != null && list.isShown()) source = new ListSource(list);
        }
        if (source == null) {
            Utils.showToastShort(L10n.t("Couldn't find this chat's messages."));
            return;
        }
        Run run = new Run(activity, source, target, exportName);''')
        write(JOUT + c.rel.replace('app/hushgram/extension/', ''), rebrand(text))


def generated(path, package, imports, doc, declaration, body):
    imports = '\n'.join('import %s;' % i for i in sorted(imports))
    name = declaration.split()[-1]
    write(JOUT + path, '/* %s */\npackage app.hushgram.extension.%s;\n\n%s\n\n/** %s */\n%s {\n%s\n\n    private %s() {\n    }\n}\n'
          % (MARK, package, imports, doc, declaration, body, name))


def emit_settings(names):
    """The settings the kept code reads, with their defaults. Ones Vetra has no row for stay at them."""
    src = jnocom(open(CL['app.hushgram.extension.instagram.settings.Settings'].path, encoding='utf8').read())
    rows, imports, enums = [], set(), []
    for n in sorted(names):
        m = re.search(r'public static final (\w+)(<[\w.]+>)?\s+' + n + r'\s*=\s*new \w+(?:<\w*>)?\(\s*"(\w+)",\s*("[^"]*"|[\w.]+)(.*?);',
                      src, re.S)
        if not m:
            raise SystemExit('no declaration for setting ' + n)
        kind, generic, key, default, rest = m.groups()
        if generic:
            generic = '<' + generic[1:-1].split('.')[-1] + '>'
            default = '.'.join(default.split('.')[-2:])
            enums.append(BYS[generic[1:-1]][0])
            imports.add(enums[-1].fq)
        imports.add('app.hushgram.extension.shared.settings.' + kind)
        limits = re.search(r'\.withRange\(([^)]*)\)', rest)
        rows.append('    public static final %s%s %s = new %s%s("%s", %s)%s;' % (
            kind, generic or '', n, kind, '<>' if generic else '', key.replace('hushgram_', 'vetra_'),
            DEFAULTS.get(n, {'TRUE': 'true', 'FALSE': 'false'}.get(default, default)),
            '.withRange(%s)' % limits[1] if limits else ''))
    generated('instagram/settings/Settings.java', 'instagram.settings', imports,
              "The settings the ported features read, in the same preferences file as Vetra's own.",
              'public final class Settings', '\n'.join(rows))
    return enums


def emit_status(names, coverage):
    rows = ['    public static boolean %s() {\n        return false;\n    }' % n for n in sorted(names)]
    rows += ['    public static String %sCoverage() {\n        return "";\n    }' % n for n in sorted(coverage)]
    generated('instagram/settings/SettingsStatus.java', 'instagram.settings', [],
              'Which ported patches this build has. Each patch makes its own method answer true.',
              'public final class SettingsStatus', '\n\n'.join(rows))


def emit_family(names):
    src = open(CL['app.hushgram.extension.instagram.settings.FamilyNames'].path, encoding='utf8').read()
    rows = []
    for n in sorted(names):
        m = re.search(r'\b' + n + r'\s*=\s*("[^"]*")\s*;', src)
        if not m:
            raise SystemExit('no family name ' + n)
        rows.append('    public static final String %s = %s;' % (n, m[1]))
    generated('instagram/settings/FamilyNames.java', 'instagram.settings', [],
              'What each ported feature is called in the log.', 'public final class FamilyNames', '\n'.join(rows))


def emit_turkish(source):
    """HushGram's own Turkish for the strings the kept code shows."""
    rows = {}
    for l in open(source + '/extensions/shared/library/src/main/l10n/tr.tsv', encoding='utf8'):
        if '\t' in l and not l.startswith('#'):
            english, turkish = l.rstrip('\n').split('\t', 1)
            rows[english.replace('HushGram', 'Vetra')] = turkish.replace('HushGram', 'Vetra')
    shown = set()
    for d, _, fs in os.walk(JOUT):
        for f in fs:
            code = jnocom(open(os.path.join(d, f), encoding='utf8').read())
            for run in re.findall(LITERAL + r'(?:\s*\+\s*' + LITERAL + ')*', code):
                shown.add(''.join(p[1:-1] for p in re.findall(LITERAL, run)))
    quote = lambda t: '"' + re.sub(r'(?<!\\)"', '\\\\"', t) + '"'
    out = ['        table.put(%s, %s);' % (quote(e), quote(t)) for e, t in sorted(rows.items()) if len(e) > 1 and e in shown]
    generated('shared/TurkishText.java', 'shared', ['java.util.HashMap', 'java.util.Map'],
              "The ported features' text in Turkish, from HushGram's own table.", 'final class TurkishText',
              '    static Map<String, String> build() {\n        Map<String, String> table = new HashMap<>();\n'
              + '\n'.join(out) + '\n        return table;\n    }')
    return len(out)


def main():
    kept = {}
    for n in NAMES:
        for x in shake([root(n)], STOP):
            kept[id(x)] = x
    kept = list(kept.values())
    called = [(BYS[c][0], n) for c, names in CALLED.items() for n in names]
    used, members, _ = jshake(jroots(kept) + called, JSTOP | CUT)
    clear(KOUT)
    clear(JOUT)
    emit_kotlin(kept)
    java = '\n'.join(m.code for c in used.values() for m in c.members if id(m) in members)
    kotlin = '\n'.join(x.code for x in kept)
    names = set(re.findall(r'\bSettings\.([A-Z][A-Z_0-9]+)', java))
    for enum in emit_settings(names):
        used.setdefault(enum.fq, enum)
    emit_java(used, members)
    # A status is named in the call or by a constant.
    constants = dict(re.findall(r'const val (\w+) = "(\w+)"', kotlin))
    statuses = re.findall(r'(?:enableStatus|requireStatusMethod)\("?(\w+)"?\)', kotlin)
    emit_status({constants.get(x, x) for x in statuses}
                | set(re.findall(r'\bSettingsStatus\.(\w+)', java)),
                set(re.findall(r'writeTargetCoverage\("(\w+)"', kotlin)))
    emit_family(set(re.findall(r'\bFamilyNames\.([A-Z][A-Z_0-9]+)', java)))
    print('kotlin declarations %d, java classes %d, turkish strings %d' % (len(kept), len(used), emit_turkish(sys.argv[1])))
    asked = collections.defaultdict(lambda: collections.defaultdict(set))
    for c in used.values():
        for m in c.members:
            if id(m) not in members:
                continue
            for a, b in re.findall(r'\b([A-Z]\w*)\s*(?:\.|::)\s*(\w+)', m.code):
                if a in CUT | JSTOP and a not in ('Settings', 'FamilyNames'):
                    asked[a][b].add(c.name)
    for a in sorted(asked):
        print('stand-in', a, {b: sorted(v)[:4] for b, v in sorted(asked[a].items())})
    for p in sorted(set(re.findall(r'EXTENSION_PACKAGE\}?/([\w/$]+)', kotlin))):
        if p.split('/')[-1].split('$')[0] in CUT | JSTOP:
            print('stand-in hooked by a patch', p)


if __name__ == '__main__':
    main()
