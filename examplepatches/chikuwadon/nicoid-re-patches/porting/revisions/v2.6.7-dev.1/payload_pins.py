"""Keep both strict Material loaders pinned to the reviewed new volatile bytes."""
import importlib.util
from pathlib import Path

def reviewed_material():
    path=Path(__file__).resolve().parent.parent/'v2.6.5-dev.13/material_pins.py'
    spec=importlib.util.spec_from_file_location('validated_material_pin_editor',path)
    pin=importlib.util.module_from_spec(spec);spec.loader.exec_module(pin)
    # Exact published v2.6.6 baseline, independently reconstructed and
    # reverse-checked by the original editor on both JVM and 038 DEX.
    pin.BASE_ROOT='9f22145fc681cebdaa7b9176ba653af06ca1c5406d9eb793c7974fef2102dda1'
    pin.BASE_HOST='7447f307f23436f3a9ec58bb80dc5e117095f78c283b8a88429dc933443c1675'
    pin.BASE_DEX_OWNER='f50daa3cf44b133338501a8ebc18cebbbeee85510ead1091b3eef84b3ac5839a'
    pin.OLD_SIZE=333636
    pin.OLD_SHA='890697f847e83855133ffa70df70011e5d74713e525c159943fffc8c068e83ca'
    pin.NEW_SIZE=335464
    pin.NEW_SHA='063019d6a7fe94ef56030ca37c568d2fa9a4c61ac9b9fe73b791697f473e3c80'
    return pin
