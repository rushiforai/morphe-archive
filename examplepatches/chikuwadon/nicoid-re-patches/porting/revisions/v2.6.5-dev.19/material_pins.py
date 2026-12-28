"""Update the same strict Material length and SHA guards, anchored to dev.18."""
import importlib.util
from pathlib import Path
HERE=Path(__file__).resolve().parent
def pins(z,changes,cache,tmp,cp,cls,run,lock,author=False):
    spec=importlib.util.spec_from_file_location('dev13_material_pin',HERE.parent/'v2.6.5-dev.13/material_pins.py')
    prev=importlib.util.module_from_spec(spec);spec.loader.exec_module(prev)
    prev.BASE_ROOT='ba1ab370b20ebee1789c4d6e388f8f20dfc4651da2d38ff2f117474edad4ecb7'
    prev.BASE_HOST='56ae2a08405f2838b614da95b3bbd37f123e7195c83ad93805fbec45a7ec41eb'
    prev.BASE_DEX_OWNER='be55f3618d6d2ca4b0e82c5e8d0b093a15be912787ff06c3cd196a3bff95d726'
    prev.OLD_SIZE=333520;prev.OLD_SHA='de6b5f03dade025f78f7e96af56ea8f4f9e385c948ce005bc64c7d42740db4dc'
    payload=changes[prev.TARGET];actual={'bytes':len(payload),'sha256':prev.sha(payload)}
    if author:lock['material']=actual
    else:prev.need(lock['material']==actual,'unexpected reviewed Material payload')
    prev.NEW_SIZE=lock['material']['bytes'];prev.NEW_SHA=lock['material']['sha256']
    prev.need(prev.NEW_SHA!=prev.OLD_SHA and prev.NEW_SIZE!=prev.OLD_SIZE,'Material pin shape needs explicit review')
    changes.setdefault('classes.dex',z.read('classes.dex'))
    prev.pins(z,changes,cache,tmp,cp,cls,run)
