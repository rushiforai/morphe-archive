"""Update the same strict Material length and SHA guards, anchored to dev.13."""
import importlib.util
from pathlib import Path
HERE=Path(__file__).resolve().parent
def pins(z,changes,cache,tmp,cp,cls,run,lock,author=False):
    spec=importlib.util.spec_from_file_location('dev13_material_pin',HERE.parent/'v2.6.5-dev.13/material_pins.py')
    prev=importlib.util.module_from_spec(spec);spec.loader.exec_module(prev)
    prev.BASE_ROOT='b17613fa381ab821399aeb377d69bbbda0f5a7689a8d7a4de354554ae8d8455f'
    prev.BASE_HOST='4a52494b4fdfc86ad040aa65cd69d8265ccd53e516fa4f7db71a0adc23a3bce7'
    prev.BASE_DEX_OWNER='c1c38ee99af05c113911452820d0b90d8c5da75f57448878fc8f335e7eaaa104'
    prev.OLD_SIZE=332664;prev.OLD_SHA='71d23ecf5081b88a7da486b02550cbb0736c8cfee5f1e703a106786028c6388f'
    payload=changes[prev.TARGET];actual={'bytes':len(payload),'sha256':prev.sha(payload)}
    if author:lock['material']=actual
    else:prev.need(lock['material']==actual,'unexpected reviewed Material payload')
    prev.NEW_SIZE=lock['material']['bytes'];prev.NEW_SHA=lock['material']['sha256']
    prev.need(prev.NEW_SHA!=prev.OLD_SHA and prev.NEW_SIZE!=prev.OLD_SIZE,'Material pin shape needs explicit review')
    changes.setdefault('classes.dex',z.read('classes.dex'))
    prev.pins(z,changes,cache,tmp,cp,cls,run)
