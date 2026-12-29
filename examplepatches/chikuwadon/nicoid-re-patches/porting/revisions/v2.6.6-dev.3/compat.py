"""Pinned 2.6.5 host delta. Keep the first removal mandatory. A live direct
view may already be updated. Remove any stale entry and check absence."""
from struct import pack

OWNER = 'app/nicoid/patches/LegacyGoogleServicesKt'
CLASS = OWNER + '.class'


def jvm(data):
    # Constant pool and method offsets for the immutable public parent only.
    u = lambda n: pack('>H', n)
    utf = lambda s: b'\x01' + u(len(s)) + s
    if len(data) != 24581 or data[8:10] != u(752) or data[16309:16311] != u(5):
        raise ValueError('LegacyGoogleServices layout drift')
    before = bytes.fromhex('190b190db9010e0200990007')
    if data.count(before) != 1:
        raise ValueError('direct removal drift')
    # #153 Set, #265 (Object)Z, #270 Set.remove, #2 this class, #741 Code.
    pool = (utf(b'contains') + b'\x0c'+u(752)+u(265) + b'\x0b'+u(153)+u(753)
            + utf(b'clearDirectEntry') + utf(b'(Ljava/util/Set;Ljava/lang/Object;)Z')
            + b'\x0c'+u(755)+u(756) + b'\x0a'+u(2)+u(757))
    # Private static, straight-line code. Preserve original offsets and frames.
    code = (b'\x2a\x2b\xb9'+u(270)+b'\x02\x00\x57'
            + b'\x2a\x2b\xb9'+u(754)+b'\x02\x00\x04\x82\xac')
    attr = u(2)+u(2)+pack('>I',len(code))+code+u(0)+u(0)
    method = u(10)+u(755)+u(756)+u(1)+u(741)+pack('>I',len(attr))+attr
    changed = data.replace(before, before[:4]+b'\xb8'+u(758)+b'\0\0'+before[-3:])
    return (data[:8]+u(759)+data[10:16159]+pool+data[16159:16309]+u(6)
            +changed[16311:23724]+method+data[23724:])


def android(body):
    call = 'invoke-interface {v14, v10}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z'
    old = call + '\n\n    move-result v3\n\n    if-eqz v3, :cond_5'
    if body.count(old) != 1:
        raise ValueError('DEX cleanup drift')
    return body.replace(old, call+'\n\n    '+old.replace('remove(', 'contains(').replace('if-eqz','if-nez'))
