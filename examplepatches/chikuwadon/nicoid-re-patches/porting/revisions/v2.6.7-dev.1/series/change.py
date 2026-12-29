"""Fix the false 'no series' shortcut on both video surfaces.

The fixed public parent and exact extracted methods are the only input.
No networking, binary fixtures or previous private candidate are required.
"""
from pathlib import Path
from hashlib import sha256
import re

PINS={
    'VideoDetails':'69860eca7a56095489945d718385cac197b6fb321e361734048ab4ce3b6a087f',
    'SeriesMetadata215':'f009a64108015e5099c2b0606f5b0ab363f928b71eed52f102f2f49db3324b34',
}


def once(text,old,new):
    if text.count(old)!=1:
        raise ValueError('unexpected series source anchor: '+old[:150])
    return text.replace(old,new)


def method(text,name):
    matches=re.findall(r'^\.method [^\n]+ '+re.escape(name)+r'\([^\n]*\)\S+\n[\s\S]*?^\.end method',text,re.M)
    if len(matches)!=1:
        raise ValueError('unexpected series method '+name)
    return matches[0]


def replace_method(text,name,new):
    return once(text,method(text,name),new.strip())


USABLE='''
.method public static usableSeries267(Lorg/json/JSONObject;)Z
    .registers 4
    if-eqz p0, :bad
    const-string v0, "id"
    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    invoke-static {v0}, Le/e/a/VideoCountRules;->asciiDigits(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :bad
    const-string v0, "title"
    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->opt(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v0
    instance-of v1, v0, Ljava/lang/String;
    if-eqz v1, :bad
    check-cast v0, Ljava/lang/String;
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
    move-result v0
    if-nez v0, :bad
    const/4 v0, 0x1
    return v0
    :bad
    const/4 v0, 0x0
    return v0
.end method

.method public static seriesFor267(Lorg/json/JSONObject;Ljava/lang/String;)Lorg/json/JSONObject;
    .registers 5
    if-eqz p0, :unknown
    if-eqz p1, :unknown
    const-string v0, "video"
    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v0
    if-eqz v0, :unknown
    const-string v1, "id"
    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :unknown
    const-string v0, "series"
    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v0
    invoke-static {v0}, Le/e/a/SeriesMetadata215;->usableSeries267(Lorg/json/JSONObject;)Z
    move-result v1
    if-eqz v1, :unknown
    return-object v0
    :unknown
    const/4 v0, 0x0
    return-object v0
.end method
'''

PARSE='''
.method public static parseResponse267(Lorg/json/JSONObject;Ljava/lang/String;)Lorg/json/JSONObject;
    .registers 7
    const-string v0, "meta"
    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v0
    if-eqz v0, :rejected
    const-string v1, "status"
    const/16 v2, 0x1f4
    invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;I)I
    move-result v0
    const/16 v1, 0xc8
    if-ne v0, v1, :rejected
    const-string v0, "data"
    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v0
    if-eqz v0, :missing
    const-string v1, "series"
    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
    move-result v2
    if-eqz v2, :missing
    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->get(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v2
    sget-object v0, Lorg/json/JSONObject;->NULL:Ljava/lang/Object;
    if-eq v2, v0, :ok
    instance-of v0, v2, Lorg/json/JSONObject;
    if-eqz v0, :invalid
    move-object v0, v2
    check-cast v0, Lorg/json/JSONObject;
    invoke-static {v0}, Le/e/a/SeriesMetadata215;->usableSeries267(Lorg/json/JSONObject;)Z
    move-result v0
    if-eqz v0, :invalid
    :ok
    new-instance v0, Lorg/json/JSONObject;
    invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
    new-instance v3, Lorg/json/JSONObject;
    invoke-direct {v3}, Lorg/json/JSONObject;-><init>()V
    const-string v4, "id"
    invoke-virtual {v3, v4, p1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    move-result-object v3
    const-string v4, "video"
    invoke-virtual {v0, v4, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    return-object v0
    :rejected
    new-instance v0, Ljava/io/IOException;
    const-string v1, "V4 request rejected"
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V
    throw v0
    :missing
    new-instance v0, Ljava/io/IOException;
    const-string v1, "Missing V4 series field"
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V
    throw v0
    :invalid
    new-instance v0, Ljava/io/IOException;
    const-string v1, "Invalid V4 series"
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V
    throw v0
.end method
'''

CACHE='''
.method static cacheKey267(Ljava/lang/String;)Ljava/lang/String;
    .registers 5
    new-instance v0, Ljava/lang/StringBuilder;
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    const-string v1, ":"
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-static {}, Le/e/a/SessionCookies194;->currentGeneration314()J
    move-result-wide v1
    invoke-virtual {v0, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    return-object v0
.end method

.method static guardScope267(Ljava/lang/String;Ljava/lang/String;Le/e/a/NetworkTask;)V
    .registers 5
    invoke-virtual {p2}, Le/e/a/NetworkTask;->cancelled()Z
    move-result v0
    if-nez v0, :bad
    invoke-static {p0}, Le/e/a/SeriesMetadata215;->cacheKey267(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :bad
    return-void
    :bad
    new-instance v0, Ljava/io/IOException;
    const-string v1, "Series request cancelled or session changed"
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V
    throw v0
.end method

.method static clear267()V
    .registers 2
    sget-object v0, Le/e/a/SeriesMetadata215;->CACHE:Ljava/util/Map;
    monitor-enter v0
    :try_start
    invoke-interface {v0}, Ljava/util/Map;->clear()V
    monitor-exit v0
    :try_end
    .catchall {:try_start .. :try_end} :cleanup
    return-void
    :cleanup
    move-exception v1
    monitor-exit v0
    throw v1
.end method
'''

DELIVERY = """
.method static beginDelivery267(Le/e/a/NetworkTask;)V
    .registers 5
    invoke-static {}, Le/e/a/SessionCookies194;->currentGeneration314()J
    move-result-wide v0
    invoke-static {v0,v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
    move-result-object v0
    sget-object v1, Le/e/a/SeriesMetadata215;->DELIVERY267:Ljava/util/Map;
    invoke-interface {v1,p0,v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method static currentDelivery267(Le/e/a/NetworkTask;Z)Z
    .registers 7
    sget-object v0, Le/e/a/SeriesMetadata215;->DELIVERY267:Ljava/util/Map;
    if-eqz p1,:peek
    invoke-interface {v0,p0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    goto :check
    :peek
    invoke-interface {v0,p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    :check
    if-eqz v0,:stale
    invoke-virtual {p0}, Le/e/a/NetworkTask;->cancelled()Z
    move-result v1
    if-nez v1,:stale
    check-cast v0,Ljava/lang/Long;
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J
    move-result-wide v0
    invoke-static {}, Le/e/a/SessionCookies194;->currentGeneration314()J
    move-result-wide v2
    cmp-long v4,v0,v2
    if-nez v4,:stale
    const/4 v0,0x1
    return v0
    :stale
    const/4 v0,0x0
    return v0
.end method
"""

CAPTURE='''
.method private static captureSeriesSource267(Lorg/json/JSONObject;Landroid/os/Bundle;)V
    .registers 5
    if-eqz p1, :done
    const-string v0, "nicoid_info_confirmed_no_series266"
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->remove(Ljava/lang/String;)V
    const-string v0, "details_series"
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->remove(Ljava/lang/String;)V
    const-string v0, "nicoid_series_owner267"
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->remove(Ljava/lang/String;)V
    if-eqz p0, :done
    const-string v1, "video"
    invoke-virtual {p0,v1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v1
    if-eqz v1, :done
    const-string v2, "id"
    invoke-virtual {v1,v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v1
    invoke-static {v1}, Le/e/a/VideoTabHistory248;->isVideoId(Ljava/lang/String;)Z
    move-result v2
    if-eqz v2, :done
    invoke-static {p0, v1}, Le/e/a/SeriesMetadata215;->seriesFor267(Lorg/json/JSONObject;Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v2
    if-eqz v2, :done
    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V
    :done
    return-void
.end method
'''

DISPLAY='''
.method private static displaySeries267(Landroid/widget/LinearLayout;Ljava/lang/String;Lorg/json/JSONObject;)V
    .registers 4
    invoke-static {p2}, Le/e/a/SeriesMetadata215;->usableSeries267(Lorg/json/JSONObject;)Z
    move-result v0
    if-eqz v0, :fetch
    invoke-static {p0,p2}, Le/e/a/VideoDetails;->renderSeries(Landroid/widget/LinearLayout;Lorg/json/JSONObject;)V
    return-void
    :fetch
    invoke-static {p0,p1}, Le/e/a/VideoDetails;->loadSeries(Landroid/widget/LinearLayout;Ljava/lang/String;)V
    return-void
.end method
'''


HEADER = """
.method private static seriesHeader267(Landroid/widget/LinearLayout;Lorg/json/JSONObject;)V
    .registers 11
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v0
    const-string v1,"title"
    invoke-virtual {p1,v1}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v1
    const/16 v2,0x10
    invoke-static {v0,v1,v2}, Le/e/a/VideoDetails;->text(Landroid/content/Context;Ljava/lang/String;I)Landroid/widget/TextView;
    move-result-object v1
    invoke-static {p1}, Le/e/a/VideoDetails;->thumbnail(Lorg/json/JSONObject;)Ljava/lang/String;
    move-result-object v2
    if-eqz v2,:title_only
    const-string v3,"https://"
    invoke-virtual {v2,v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v3
    if-eqz v3,:title_only

    new-instance v3,Landroid/widget/LinearLayout;
    invoke-direct {v3,v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V
    const/16 v4,0x10
    invoke-virtual {v3,v4}, Landroid/widget/LinearLayout;->setGravity(I)V
    new-instance v4,Landroid/widget/FrameLayout;
    invoke-direct {v4,v0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V
    const/16 v5,0x50
    invoke-static {v0,v5}, Le/e/a/VideoDetails;->dp(Landroid/content/Context;I)I
    move-result v5
    const/16 v6,0x2d
    invoke-static {v0,v6}, Le/e/a/VideoDetails;->dp(Landroid/content/Context;I)I
    move-result v6
    new-instance v7,Landroid/widget/LinearLayout$LayoutParams;
    invoke-direct {v7,v5,v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V
    const/16 v5,0x8
    invoke-static {v0,v5}, Le/e/a/VideoDetails;->dp(Landroid/content/Context;I)I
    move-result v5
    iput v5,v7,Landroid/widget/LinearLayout$LayoutParams;->rightMargin:I
    invoke-virtual {v3,v4,v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
    new-instance v5,Landroid/widget/ImageView;
    invoke-direct {v5,v0}, Landroid/widget/ImageView;-><init>(Landroid/content/Context;)V
    sget-object v6,Landroid/widget/ImageView$ScaleType;->CENTER_CROP:Landroid/widget/ImageView$ScaleType;
    invoke-virtual {v5,v6}, Landroid/widget/ImageView;->setScaleType(Landroid/widget/ImageView$ScaleType;)V
    const/4 v6,-0x1
    new-instance v7,Landroid/widget/FrameLayout$LayoutParams;
    invoke-direct {v7,v6,v6}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V
    invoke-virtual {v4,v5,v7}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
    const-string v7,""
    const/16 v8,0xc
    invoke-static {v0,v7,v8}, Le/e/a/VideoDetails;->text(Landroid/content/Context;Ljava/lang/String;I)Landroid/widget/TextView;
    move-result-object v7
    new-instance v8,Landroid/widget/FrameLayout$LayoutParams;
    invoke-direct {v8,v6,v6}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V
    invoke-virtual {v4,v7,v8}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
    invoke-virtual {v3,v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V
    invoke-virtual {p0,v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V
    invoke-static {v2,v5,v7}, Le/e/a/ThumbnailCorners;->load(Ljava/lang/String;Landroid/widget/ImageView;Landroid/widget/TextView;)V
    return-void
    :title_only
    invoke-virtual {p0,v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V
    return-void
.end method
"""

def metadata(s):
    body=method(s,'watch')
    changed=once(body,'.registers 9','.registers 10')
    changed=once(changed,
        'invoke-static {p0}, Le/e/a/SeriesMetadata215;->cached(Ljava/lang/String;)Lorg/json/JSONObject;',
        '''invoke-static {p0}, Le/e/a/SeriesMetadata215;->cacheKey267(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v7
    invoke-static {p0, v7, p1}, Le/e/a/SeriesMetadata215;->guardScope267(Ljava/lang/String;Ljava/lang/String;Le/e/a/NetworkTask;)V
    invoke-static {v7}, Le/e/a/SeriesMetadata215;->cached(Ljava/lang/String;)Lorg/json/JSONObject;''')
    changed=once(changed,'invoke-static {v1, v2, p1}, Le/e/a/SeriesMetadata215;->transfer(Ljava/lang/String;Ljava/lang/String;Le/e/a/NetworkTask;)Ljava/lang/String;',
        '''invoke-static {p0, v7, p1}, Le/e/a/SeriesMetadata215;->guardScope267(Ljava/lang/String;Ljava/lang/String;Le/e/a/NetworkTask;)V
    invoke-static {v1, v2, p1}, Le/e/a/SeriesMetadata215;->transfer(Ljava/lang/String;Ljava/lang/String;Le/e/a/NetworkTask;)Ljava/lang/String;''')
    start=changed.index('    const-string v1, "meta"')
    end=changed.index('    sget-object v3, Le/e/a/SeriesMetadata215;->CACHE:',start)
    changed=changed[:start]+'''    invoke-static {v3,p0}, Le/e/a/SeriesMetadata215;->parseResponse267(Lorg/json/JSONObject;Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v2
    const-string v1, "series"
    invoke-virtual {v2,v1}, Lorg/json/JSONObject;->get(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v1
    invoke-static {p0, v7, p1}, Le/e/a/SeriesMetadata215;->guardScope267(Ljava/lang/String;Ljava/lang/String;Le/e/a/NetworkTask;)V

'''+changed[end:]
    changed=once(changed,'invoke-interface {v3, p0, v4}, Ljava/util/Map;->put','invoke-interface {v3, v7, v4}, Ljava/util/Map;->put')
    start=changed.index('    .line 31\n    :cond_117')
    end=changed.index('    .line 28\n    :cond_127',start)
    changed=changed[:start]+changed[end:]
    s=once(s,body,changed)
    s=once(s,'.field static final CACHE:Ljava/util/Map;',
        '.field static final CACHE:Ljava/util/Map;\n.field private static final DELIVERY267:Ljava/util/Map;')
    clinit=method(s,'<clinit>')
    s=once(s,clinit,once(clinit,'    return-void', '    new-instance v0, Ljava/util/WeakHashMap;\n    invoke-direct {v0}, Ljava/util/WeakHashMap;-><init>()V\n    invoke-static {v0}, Ljava/util/Collections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;\n    move-result-object v0\n    sput-object v0, Le/e/a/SeriesMetadata215;->DELIVERY267:Ljava/util/Map;\n    return-void'))
    s=s+'\n'+USABLE+PARSE+CACHE+DELIVERY
    body=method(s,'clear267')
    return once(s,body,once(body,'    return-void',
        '    sget-object v0, Le/e/a/SeriesMetadata215;->DELIVERY267:Ljava/util/Map;\n'
        '    invoke-interface {v0}, Ljava/util/Map;->clear()V\n    return-void'))


def details(s):
    s=replace_method(s,'captureSeriesAbsence266',CAPTURE)
    s=once(s,'->captureSeriesAbsence266(Lorg/json/JSONObject;Landroid/os/Bundle;)V','->captureSeriesSource267(Lorg/json/JSONObject;Landroid/os/Bundle;)V')
    s=replace_method(s,'addKnownNoSeries266',DISPLAY)
    body=method(s,'bind')
    start=body.index('    const-string v2, "id"',body.index('    const-string v2, "details_series"'))
    end=body.index('    invoke-virtual {p1}, Landroid/view/View;->getContext()',start)
    newer=body[:start]+'''    const-string v2, "nicoid_series_owner267"
    invoke-virtual {v7,v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v2
    invoke-virtual {v10,v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-nez v2, :series_owner_ok
    const/4 p0, 0x0
    :series_owner_ok
    invoke-static {v0,v10,p0}, Le/e/a/VideoDetails;->displaySeries267(Landroid/widget/LinearLayout;Ljava/lang/String;Lorg/json/JSONObject;)V

'''+body[end:]
    s=once(s,body,newer)
    body=method(s,'renderDetails')
    start=body.index('    const-string v3, "series"')
    end=body.index('    .line 36',start)
    newer=body[:start]+'''    move-object/from16 v5, p1
    move-object/from16 v6, p2
    invoke-static {v6,v5}, Le/e/a/SeriesMetadata215;->seriesFor267(Lorg/json/JSONObject;Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v1
    invoke-static {v0,v5,v1}, Le/e/a/VideoDetails;->displaySeries267(Landroid/widget/LinearLayout;Ljava/lang/String;Lorg/json/JSONObject;)V

'''+body[end:]
    s=once(s,body,newer)
    body=method(s,'loadSeries')
    s=once(s,body,once(body,'invoke-direct {v1}, Le/e/a/NetworkTask;-><init>()V',
        'invoke-direct {v1}, Le/e/a/NetworkTask;-><init>()V\n'
        '    invoke-static {v1}, Le/e/a/SeriesMetadata215;->beginDelivery267(Le/e/a/NetworkTask;)V'))
    body=method(s,'lambda$12')
    s=once(s,body,once(body,'    :try_start_0\n',
        '    :try_start_0\n'
        '    const/4 v0,0x0\n'
        '    invoke-static {p1,v0}, Le/e/a/SeriesMetadata215;->currentDelivery267(Le/e/a/NetworkTask;Z)Z\n'
        '    move-result v0\n'
        '    if-nez v0,:current_request267\n'
        '    return-void\n'
        '    :current_request267\n'))
    for name in ('lambda$13','lambda$14'):
        body=method(s,name)
        s=once(s,body,once(body,
            'invoke-virtual {p0}, Le/e/a/NetworkTask;->cancelled()Z\n\n    move-result p0\n\n    if-eqz p0, :cond_7',
            'const/4 v0,0x1\n'
            '    invoke-static {p0,v0}, Le/e/a/SeriesMetadata215;->currentDelivery267(Le/e/a/NetworkTask;Z)Z\n'
            '    move-result p0\n'
            '    if-nez p0, :cond_7'))
    body=method(s,'lambda$13')
    start=body.index('    const-string p0, "id"')
    end=body.index('    invoke-static {p1, p2}, Le/e/a/VideoDetails;->renderSeries',start)
    s=once(s,body,body[:start]+body[end:])
    body=method(s,'renderSeries')
    start=body.index('    .line 49')
    end=body.index('    const-string v0, "video"',start)
    s=once(s,body,body[:start]+
        '    invoke-static {p0,p1}, Le/e/a/VideoDetails;->seriesHeader267(Landroid/widget/LinearLayout;Lorg/json/JSONObject;)V\n\n'+
        body[end:])+'\n'+HEADER
    body=method(s,'clearSessionDetails314')
    s=once(s,body,once(body,'    return-void','    invoke-static {}, Le/e/a/SeriesMetadata215;->clear267()V\n\n    return-void'))
    return s


def apply(roots):
    root=Path(roots['helper'])
    pending=[]
    for owner,fn in (('VideoDetails',details),('SeriesMetadata215',metadata)):
        p=root/'e/e/a'/(owner+'.smali')
        if p.is_symlink() or sha256(p.read_bytes()).hexdigest()!=PINS[owner]:
            raise ValueError('unexpected fixed parent '+owner)
        pending.append((p,fn(p.read_text(encoding='utf8'))))
    for p,s in pending:
        p.write_text(s,encoding='utf8')
