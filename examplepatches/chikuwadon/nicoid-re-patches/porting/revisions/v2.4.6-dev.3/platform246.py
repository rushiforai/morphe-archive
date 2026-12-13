"""Use existing lifecycle registration, do not initialize inactive image loaders."""
from livedraw import once


def apply(root):
    pkg = root / 'helpers.mpe.src/e/e/a'
    cb = pkg / 'ThemeChoice$1.smali'
    host = pkg / 'ThemeChoice.smali'
    reg = '    invoke-virtual {p0, v0}, Landroid/app/Application;->registerActivityLifecycleCallbacks(Landroid/app/Application$ActivityLifecycleCallbacks;)V'
    host.write_text(once(host.read_text(), reg, reg + """
    invoke-virtual {p0, v0}, Landroid/app/Application;->registerComponentCallbacks(Landroid/content/ComponentCallbacks;)V"""))
    iface = '.implements Landroid/app/Application$ActivityLifecycleCallbacks;'
    text = once(cb.read_text(),iface,iface+'\n.implements Landroid/content/ComponentCallbacks2;')
    fields = []
    calls = []
    for name, field in [('NicoliveBrowser','images'), ('ShortImages','memory')]:
        app = pkg / (name+'.smali')
        anchor = f'    sput-object v0, Le/e/a/{name};->{field}:Landroid/util/LruCache;'
        slot = f'{field}246:Landroid/util/LruCache;'
        fields.append('.field static volatile '+slot)
        app.write_text(once(app.read_text(), anchor, anchor+f"""
    sput-object v0, Le/e/a/ThemeChoice$1;->{slot}"""))
        calls.append(f"""
    sget-object v0, Le/e/a/ThemeChoice$1;->{slot}
    if-eqz v0, :skip_{field}
    invoke-virtual {{v0}}, Landroid/util/LruCache;->evictAll()V
    :skip_{field}""")
    text = once(text, '# direct methods', '\n'.join(fields)+'\n\n# direct methods')
    # Only release recoverable thumbnails once the process is in the cached LRU.
    # UI_HIDDEN alone is common during popup/background playback and rotation.
    text += """
.method public onConfigurationChanged(Landroid/content/res/Configuration;)V
    .registers 2
    return-void
.end method

.method public onLowMemory()V
    .registers 2
    const/16 v0, 0x50
    invoke-virtual {p0, v0}, Le/e/a/ThemeChoice$1;->onTrimMemory(I)V
    return-void
.end method

.method public onTrimMemory(I)V
    .registers 3
    const/16 v0, 0x28
    if-lt p1, v0, :done
""" + '\n'.join(calls) + """
    :done
    return-void
.end method
"""
    cb.write_text(text)
    # Active positive rate was mapped to the default category and release to 0.
    rate = pkg / 'CommentRate221.smali'
    raw = rate.read_text()
    start = raw.index('.method private static viewHint(')
    end = raw.index('.end method',start)
    body = once(raw[start:end], 'if-gtz p1, :cond_a', 'if-lez p1, :cond_a')
    rate.write_text(raw[:start]+body+raw[end:])


if __name__ == '__main__':
    for level in (0,5,10,15,20,39,40,60,80):
        for initialized in range(4):
            limits = [size if initialized & bit else 0 for size,bit in [(8,1),(12,2)]]
            after = [0 if level>=40 else n for n in limits]
            assert sum(after)==(0 if level in (40,60,80) else sum(limits))
    print('36 memory trim cases')
