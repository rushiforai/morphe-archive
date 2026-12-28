"""Update the same strict Material length and SHA guards, anchored to dev.14."""
import importlib.util
from pathlib import Path
HERE=Path(__file__).resolve().parent
def pins(z,changes,cache,tmp,cp,cls,run,lock,author=False):
    spec=importlib.util.spec_from_file_location('dev13_material_pin',HERE.parent/'v2.6.5-dev.13/material_pins.py')
    prev=importlib.util.module_from_spec(spec);spec.loader.exec_module(prev)
    prev.BASE_ROOT='2edfdf75a33c11f700a299cd4adf83032ed5890bb8cd26da37c836610eddcefa'
    prev.BASE_HOST='c216412aca42b77c682a7d7e3bf2dc6f02b43acbe95962dafefc1440ea25ba4c'
    prev.BASE_DEX_OWNER='5379d245e92e8275f7a520867688a331552ca6d7c1314f222d2a4f24523d4537'
    prev.OLD_SIZE=332776;prev.OLD_SHA='e437395ba8220bfa3ce8884988187183c956e5428d3c478d50c950616974cd98'
    payload=changes[prev.TARGET];actual={'bytes':len(payload),'sha256':prev.sha(payload)}
    if author:lock['material']=actual
    else:prev.need(lock['material']==actual,'unexpected reviewed Material payload')
    prev.NEW_SIZE=lock['material']['bytes'];prev.NEW_SHA=lock['material']['sha256']
    prev.need(prev.NEW_SHA!=prev.OLD_SHA and prev.NEW_SIZE!=prev.OLD_SIZE,'Material pin shape needs explicit review')
    changes.setdefault('classes.dex',z.read('classes.dex'))
    prev.pins(z,changes,cache,tmp,cp,cls,run)
