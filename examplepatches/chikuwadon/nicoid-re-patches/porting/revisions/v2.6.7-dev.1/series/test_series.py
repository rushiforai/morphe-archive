"""Static integration guard and offline current-candidate JVM fixture."""
from pathlib import Path
import argparse
import hashlib
import importlib.util
import io
import json
import os
import re
import subprocess
import sys
import tempfile
from zipfile import ZipFile

HERE=Path(__file__).resolve().parent
REPO=HERE.parents[3]
sys.path.insert(0,str(REPO/'porting/tests'))
from current_runtime_regression import ENJARIFY, ZIP_SHA, PROJECTOR, CACHE_MANIFEST, SIZES, check_input
from change import method

METHODS={
    'SeriesMetadata215':{'<clinit>','usableSeries267','seriesFor267','parseResponse267','cached','cacheKey267','guardScope267','clear267','beginDelivery267','currentDelivery267'},
    'SessionCookies194':{'<clinit>','currentGeneration314','observe'},
    'CreatorData':{'video'},
    'DetailData':{'target','thumbnail'},
}
OWNERS=set(METHODS)|{'VideoCountRules','HistoryRules','NetworkTask'}
EXACT={'SeriesMetadata215$Entry'}


def structural(root):
    detail=(root/'e/e/a/VideoDetails.smali').read_text()
    meta=(root/'e/e/a/SeriesMetadata215.smali').read_text()
    def contains(text,name,*terms):
        body=method(text,name)
        pos=0
        for term in terms:
            index=body.find(term,pos)
            if index<0:raise ValueError(name+': missing/inconsistent '+term)
            pos=index+len(term)
    contains(detail,'captureSeriesSource267','nicoid_info_confirmed_no_series266','->remove(', 'details_series','->remove(', 'nicoid_series_owner267','->remove(', '->seriesFor267(', '->putString(')
    contains(detail,'bind','details_series','nicoid_series_owner267','->equals(', '->displaySeries267(')
    contains(detail,'renderDetails','->seriesFor267(', '->displaySeries267(')
    contains(detail,'displaySeries267','->usableSeries267(', '->renderSeries(', '->loadSeries(')
    contains(detail,'loadSeries','NetworkTask;-><init>()V','->beginDelivery267(','NetworkTask;->start(')
    contains(detail,'lambda$12','->currentDelivery267(','SeriesMetadata215;->watch(', '->optJSONObject(', 'Handler;->post(')
    contains(detail,'lambda$13','->currentDelivery267(', 'if-eqz p2', '->renderSeries(', 'Not part of a series')
    contains(detail,'seriesHeader267','"title"', '->thumbnail(', '"https://"', 'ThumbnailCorners;->load(')
    contains(detail,'renderSeries','->seriesHeader267(', '"video"', '"next"', '"prev"', '->videoRow(', 'VideoDetails$SeriesPage;-><init>(')
    contains(meta,'watch','->cacheKey267(', '->guardScope267(', '->cached(', '->bootstrap(', '->guardScope267(', '->transfer(', '->parseResponse267(', '->guardScope267(', '->put(')
    contains(meta,'parseResponse267','"meta"','"status"','"data"','"series"','->has(', 'JSONObject;->NULL:', '->usableSeries267(')
    contains(meta,'cacheKey267','SessionCookies194;->currentGeneration314()J')
    contains(meta,'guardScope267','->cancelled(', '->cacheKey267(', '->equals(')
    contains(detail,'lambda$14','->currentDelivery267(', 'Unable to load series')
    contains(meta,'currentDelivery267','->remove(', '->get(', '->cancelled(', '->currentGeneration314()J')
    if '->addKnownNoSeries266(' in detail or '->captureSeriesAbsence266(' in detail:
        raise ValueError('deprecated negative shortcut is still present')
    print('PASS both series surfaces use same safe metadata route, cache scope and explicit V4 absence',flush=True)


def jvm(mpp,cache,donor=None):
    projector=cache/PROJECTOR
    framework=cache/'deps/api28.jar'
    ecj=cache/'deps/ecj.jar'
    pins=json.loads(CACHE_MANIFEST.read_text())
    for k in ('deps/api28.jar','deps/ecj.jar'):
        check_input(cache/k,pins[k]['sha256'],SIZES[k])
    check_input(projector,ZIP_SHA,376107)
    sys.path.insert(0,str(projector/('enjarify-'+ENJARIFY)))
    from enjarify.parsedex import DexFile
    from enjarify.mutf8 import decode
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    from enjarify import dalvikformats
    original=dalvikformats.decode
    def signed(shorts,pos,opcode):
        end,args=original(shorts,pos,opcode)
        if opcode==0x17 and 1<<31<=args[-1]<1<<32:args[-1]-=1<<32
        return end,args
    dalvikformats.decode=signed
    with tempfile.TemporaryDirectory(prefix='series-fixture-') as d:
        d=Path(d);out=d/'classes';out.mkdir()
        found=set()
        def project(raw,skip=(),only=None):
            for c in DexFile(raw).classes:
                name=decode(c.name)
                if not name.startswith('e/e/a/'):continue
                owner=name[6:]
                root=owner.split('$')[0]
                if owner in skip or (only and owner not in only):continue
                if root not in OWNERS and owner not in EXACT:continue
                # SeriesMetadata215$Expired has no role in fixture; not a
                # parser mock; actual Entry is required explicitly.
                if root=='SeriesMetadata215' and '$' in owner and owner not in EXACT:continue
                if owner in found:raise ValueError('duplicate actual fixture type '+owner)
                if owner in METHODS:
                    c.parseData();required=METHODS[owner]
                    c.data.methods=[x for x in c.data.methods if x.id.name.decode() in required]
                    if {x.id.name.decode() for x in c.data.methods}!=required:
                        raise ValueError('missing actual method for '+owner)
                dest=out/(name+'.class');dest.parent.mkdir(parents=True,exist_ok=True)
                dest.write_bytes(writeclass.toClassFile(c,options.NONE));found.add(owner)
        with ZipFile(mpp) as z:
            for name in z.namelist():
                if name.startswith('nicoid/') and name.endswith('.mpe'):
                    project(z.read(name),skip={'SeriesMetadata215'} if donor else ())
        if donor:
            project(Path(donor).read_bytes(),only={'SeriesMetadata215'})
        if not OWNERS|EXACT<=found:raise ValueError('missing actual fixture class')
        # Android elapsedRealtime is the sole behavioral boundary double.
        stub=d/'SystemClock.java'
        stub.write_text('package android.os; public class SystemClock {public static long now; public static long elapsedRealtime(){return now;}}')
        # Optional Apache Android framework type referenced by an unused
        # SessionCookies field. No CookieStore operation is called.
        optional=d/'CookieStore.java'
        optional.write_text('package org.apache.http.client; public interface CookieStore {}')
        cp=os.pathsep.join(map(str,(out,framework)))
        subprocess.run(['java','-jar',ecj,'-8','-nowarn','-proc:none','-cp',cp,'-d',out,stub,optional,HERE/'SeriesCases.java'],check=True)
        subprocess.run(['java','-Xverify:all','-cp',cp,'e.e.a.SeriesCases'],check=True,timeout=30)
    print('MPP SHA-256',hashlib.file_digest(mpp.open('rb'),'sha256').hexdigest(),
          '(local replacement donor; verify final integrated MPP separately)' if donor else '(actual integrated candidate)',flush=True)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--smali',type=Path,required=True)
    p.add_argument('--mpp',type=Path)
    p.add_argument('--cache',type=Path)
    p.add_argument('--donor',type=Path,help='local only; candidate CI must not use donor override')
    a=p.parse_args()
    structural(a.smali)
    if a.mpp is not None:
        if a.cache is None: p.error('--cache required for JVM projection')
        jvm(a.mpp,a.cache,a.donor)
