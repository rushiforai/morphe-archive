"""Exact dev.13 material WebView policy overlay; leave trust/session/settings alone."""
from pathlib import Path
import hashlib,re
OWNED=('e/e/a/MyPageBrowse266','e/e/a/MyPageWebPolicy299','e/e/a/MyPageSite299$Guard','e/e/a/MyPageWebProbe302','e/e/a/MyPageWebTrace300')
BASE={'e/e/a/MyPageBrowse266': '8e012d66aadc77e5a5e9c84a8529b0d2c27d9fd1faa8c390f135b3a6c841ed24', 'e/e/a/MyPageWebPolicy299': '16bd6667bc97e00f9d8e19b85d0e7bae21eb80c239d34f07aed527d254572045', 'e/e/a/MyPageSite299$Guard': '3edda9628c9338035158b7fc0adcfe07b5ef57ee42720f6aa847e181dd1bc88d', 'e/e/a/MyPageWebProbe302': '00cf88833b01c281f926a324142d6c40eeac89a9b76df4c99205a9ebdc827784', 'e/e/a/MyPageWebTrace300': '0d50061dc487a919897ebcef3a19b69079d85eaab52260cf296cd77f0412d377'}
P='Le/e/a/WebResourcePolicy265;'

def need(ok,msg):
    if not ok:raise ValueError(msg)
def replace(s,a,b):
    need(s.count(a)==1,'missing/ambiguous web policy anchor: '+a[:140]);return s.replace(a,b,1)
def method(s,name,fn):
    m=list(re.finditer(r'(?ms)^\.method [^\n]*'+re.escape(name)+r'\n.*?^\.end method$',s));need(len(m)==1,'unknown method '+name)
    a=m[0];return s[:a.start()]+fn(a[0])+s[a.end():]
def before(s,a,code):return replace(s,a,code+'\n'+a)

def delegates(s):
    # Retain existing public/package ABI and any generic signature metadata.
    specs=(('network(Ljava/net/URI;Ljava/net/URI;ZLjava/lang/String;)Z','network(Ljava/net/URI;Ljava/net/URI;ZLjava/lang/String;)Z'),('subrequest(Ljava/net/URI;Ljava/net/URI;Ljava/lang/String;Ljava/util/Map;)Z','resource(Ljava/net/URI;Ljava/net/URI;Ljava/lang/String;Ljava/util/Map;)Z'))
    for old,new in specs:
        def body(x,new=new):
            sign=re.findall(r'(?ms)^    \.annotation system Ldalvik/annotation/Signature;\n.*?^    \.end annotation$',x)
            h=x.splitlines()[0]+'\n    .registers 4\n\n'+(('\n\n'.join(sign)+'\n\n') if sign else '')
            return h+'    invoke-static {p0, p1, p2, p3}, '+P+'->'+new+'\n\n    move-result p0\n\n    return p0\n.end method'
        s=method(s,old,body)
    return s

def browse(s):
    # These unchanged existing functions define the initial/target DNS safety
    # and navigation boundary; expose only to the same Java package.
    s=replace(s,'.method private static service(Ljava/net/URI;)Z','.method static service(Ljava/net/URI;)Z')
    s=replace(s,'.method private static publicWeb(Ljava/net/URI;)Z','.method static publicWeb(Ljava/net/URI;)Z')
    s=delegates(s)
    # Both private helpers had only calls in the two superseded methods and no
    # reflective names in any actual app DEX. Remove dead path/method policy.
    s=method(s,'widget(Ljava/net/URI;Ljava/lang/String;)Z',lambda x:'')
    return method(s,'officialFreeCampaign(Ljava/net/URI;Ljava/net/URI;)Z',lambda x:'')

def policy(s):
    s=delegates(s) # no parallel legacy allowlist reachable from old callers
    # The second private Pattern was used only by the former network body.
    s=replace(s,'.field private static final PATTERN1:Ljava/util/regex/Pattern;\n','')
    dead='    const-string v0, "([a-z0-9-]+[.])*nimg[.]jp|([a-z0-9-]+[.])*(api|nvapi|services|res|static|cdn|notification|notifications|notify|feed|inform|creator-support|live2|live|nicoad|koken|ch)[.]nicovideo[.]jp|api[.][a-z0-9-]+[.]nicovideo[.]jp"\n\n    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;\n\n    move-result-object v0\n\n    sput-object v0, Le/e/a/MyPageWebPolicy299;->PATTERN1:Ljava/util/regex/Pattern;\n\n'
    s=method(s,'<clinit>()V',lambda x:replace(x,dead,''))
    # Public Niconico Info was the only current validated service without JS/DOM.
    # Existing handoff() stays false for Info; no app login cookie is added.
    return method(s,'scripts(Ljava/net/URI;)Z',lambda x:before(x,'    const-string v1, "account.nicovideo.jp"','    const-string v1, "blog.nicovideo.jp"\n\n    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z\n\n    move-result v1\n\n    if-nez v1, :cond_3e\n'))

def guard(s):
    # Every resource method uses one policy owner. Never recreate the earlier
    # branch that accepted GET/HEAD without a foreign credential check and
    # only fetched headers for OPTIONS/POST. Native request remains unchanged.
    return method(s,'sub(Ljava/net/URI;Ljava/lang/String;Landroid/webkit/WebResourceRequest;)Z',lambda x:''' .method private sub(Ljava/net/URI;Ljava/lang/String;Landroid/webkit/WebResourceRequest;)Z
    .registers 5

    iget-object v0, p0, Le/e/a/MyPageSite299$Guard;->initial:Ljava/net/URI;

    invoke-static {v0, p1, p2, p3}, Le/e/a/WebResourcePolicy265;->resourceRequest(Ljava/net/URI;Ljava/net/URI;Ljava/lang/String;Landroid/webkit/WebResourceRequest;)Z

    move-result v0

    return v0
.end method'''.lstrip())

def probe(s):
    def event(x):
        start='    if-ne v0, v3, :cond_110';stop='    :cond_110\n';need(x.count(start)==x.count(stop)==1,'unknown APP probe branch')
        i=x.index(start);j=x.index(stop,i)
        need('MyPageWebPolicy299;->network(' in x[i:j],'missing old legacy probe inference')
        revised='''    if-ne v0, v3, :cond_110

    move-object/from16 v13, p3

    move-object/from16 v11, p4

    move/from16 v4, p5

    invoke-static {v13, v11, v4, v12}, Le/e/a/WebResourcePolicy265;->observedBlock(Ljava/net/URI;Ljava/net/URI;ZLjava/lang/String;)I

    move-result v4

    goto :goto_145

'''
        return x[:i]+revised+x[j:]
    s=method(s,'event(JLjava/net/URI;Ljava/net/URI;ZLjava/lang/String;II)V',event)
    def report(x):
        a='    :cond_104\n    const/4 v6, 0x5';b='''    :cond_104
    const/4 v6, 0x6

    if-ne v9, v6, :web265_other_policy

    const-string v6, "CREDENTIAL SCOPE"

    goto :goto_10c

    :web265_other_policy
    const/4 v6, 0x5''';return replace(x,a,b)
    return method(s,'report(JZZ)Ljava/lang/String;',report)

def trace(s):
    def blocked(x):
        a='    :goto_3a\n    const-string v3, "GET"';b='    :cond_4c\n';need(x.count(a)==x.count(b)==1,'unknown legacy method classification')
        i=x.index(a);j=x.index(b,i)
        return x[:i]+'''    :goto_3a
    invoke-static {p3}, Le/e/a/WebResourcePolicy265;->method(Ljava/lang/String;)Z

    move-result v3

    if-nez v3, :cond_4c

    or-int/lit8 v2, v2, 0x2

'''+x[j:]
    return method(s,'blocked(Ljava/net/URI;Ljava/net/URI;Ljava/lang/String;)V',blocked)

def apply(root):
    for owner,fn in zip(OWNED,(browse,policy,guard,probe,trace)):
        p=Path(root)/(owner+'.smali');raw=p.read_bytes();need(hashlib.sha256(raw).hexdigest()==BASE[owner],'wrong effective WebView owner '+owner)
        s=raw.decode();out=fn(s);need(out!=s,'no WebView change '+owner);p.write_text(out)

if __name__=='__main__':
    import sys
    apply(Path(sys.argv[1]))
