"""Update the same strict Material length and SHA guards, anchored to dev.15."""
import importlib.util
from pathlib import Path
HERE=Path(__file__).resolve().parent
def pins(z,changes,cache,tmp,cp,cls,run,lock,author=False):
    spec=importlib.util.spec_from_file_location('dev13_material_pin',HERE.parent/'v2.6.5-dev.13/material_pins.py')
    prev=importlib.util.module_from_spec(spec);spec.loader.exec_module(prev)
    prev.BASE_ROOT='b4029f979bf0f34670a7878172b37cd9f883f20dfd7fd804ed14a3f85ffd0b45'
    prev.BASE_HOST='5aa9c19ca7923eabe5ddda031cedfa16551b650612ded9558f1550a9aff4d06c'
    prev.BASE_DEX_OWNER='b83626fdaaba4ed176478c9fd7f76001281ac76394925dfd8d5281dff626ad1e'
    prev.OLD_SIZE=332800;prev.OLD_SHA='77622eba74deee3f4dc5f0d71aa4488ba05ee5ca6c7b0bc907dd42c11715f002'
    payload=changes[prev.TARGET];actual={'bytes':len(payload),'sha256':prev.sha(payload)}
    if author:lock['material']=actual
    else:prev.need(lock['material']==actual,'unexpected reviewed Material payload')
    prev.NEW_SIZE=lock['material']['bytes'];prev.NEW_SHA=lock['material']['sha256']
    prev.need(prev.NEW_SHA!=prev.OLD_SHA and prev.NEW_SIZE!=prev.OLD_SIZE,'Material pin shape needs explicit review')
    changes.setdefault('classes.dex',z.read('classes.dex'))
    prev.pins(z,changes,cache,tmp,cp,cls,run)
