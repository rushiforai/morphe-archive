"""Keep the strict audited base inventory; register only TabMotion241."""
import re
LEGACY="Lapp/nicoid/patches/LegacyOkHttpPrune262;"
CAST="Lapp/nicoid/patches/LateCastIntegrationKt;"
ADDED="Le/e/a/TabMotion241;"
ROOT_SHA="eedffd6a1c062cd7c59c1161b15a0d7c2e52bf631a121a3a78345ab46621435d"
CTOR="    invoke-direct {v0, v1}, Ljava/util/TreeSet;-><init>(Ljava/util/Collection;)V"
WRAP="    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;"
FIELD="    sput-object v0, "+LEGACY+"->ADDED221:Ljava/util/Set;"
def register_motion(body):
    if ADDED in body or ".registers 78\n" not in body or body.count(FIELD)!=1:
        raise ValueError("Unexpected extension registry")
    pos=body.index(FIELD)
    start=body.rfind(CTOR,0,pos)
    end=body.find(WRAP,start,pos)
    if start<0 or end<0 or body[start:end].count(CTOR)!=1:
        raise ValueError("Missing ADDED221 construction")
    # v1 holds the old constructor's list, is dead until the next array is
    # populated. The TreeSet is still mutable at this exact instruction.
    tail=body[end:pos]
    if not re.fullmatch(re.escape(WRAP)+r"\s+move-result-object v0\s*",tail):
        raise ValueError("Unexpected ADDED221 wrapper sequence")
    add='    const-string v1, "'+ADDED+'"\n\n    invoke-virtual {v0, v1}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z\n\n'
    return body[:end]+add+body[end:]
def count_guard(body,reg):
    old="    const/16 "+reg+", 0x2ca0"
    if body.count(old)!=1:raise ValueError("Unexpected post-prune count")
    return body.replace(old,old.replace("0x2ca0","0x2ca1"),1)
def legacy_guard(body):
    if "0x2c96" not in body or "0x20f" not in body or "->baseHash(" not in body:
        raise ValueError("Missing established base inventory checks")
    body=count_guard(body,"v4")
    old=', expected=11424, sdk='
    if body.count(old)!=1:raise ValueError("Unexpected diagnostic")
    return body.replace(old,', expected=11425, sdk=',1)
def cast_guard(body):
    if "0x20f" not in body or "Cast migration requires the audited post-prune inventory" not in body:
        raise ValueError("Missing established Cast inventory checks")
    return count_guard(body,"v5")
