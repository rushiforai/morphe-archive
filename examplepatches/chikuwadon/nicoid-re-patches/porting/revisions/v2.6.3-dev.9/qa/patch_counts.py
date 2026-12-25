"""Preserve original integer parsing; reject malformed comma grouping before strip."""
from pathlib import Path
import sys
src,dst=map(Path,sys.argv[1:]);dst.mkdir(parents=True,exist_ok=True)
p=src/'VideoInfoCounts.smali';s=p.read_text()
old='''    if-eqz v3, :cond_35

    .line 15
    const-string v4, ","'''
new='''    if-eqz v3, :cond_35

    invoke-static {v3}, Le/e/a/VideoCountRules;->validGrouping(Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_35

    .line 15
    const-string v4, ","'''
assert s.count(old)==1;(dst/p.name).write_text(s.replace(old,new))
p=src/'VideoCountRules.smali';s=p.read_text()
old='''    invoke-virtual {v2, v12}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v7

    const-string v8, ","'''
new='''    invoke-virtual {v2, v12}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v7

    invoke-static {v7}, Le/e/a/VideoCountRules;->validGrouping(Ljava/lang/String;)Z

    move-result v8

    if-nez v8, :grouping9_ok

    return-object v0

    :grouping9_ok
    const-string v8, ","'''
assert s.count(old)==1
helper='''
.method static validGrouping(Ljava/lang/String;)Z
    .registers 7

    if-eqz p0, :grouping9_bad

    const/16 v0, 0x2c

    invoke-virtual {p0, v0}, Ljava/lang/String;->indexOf(I)I

    move-result v1

    if-ltz v1, :grouping9_good

    if-eqz v1, :grouping9_bad

    const/4 v2, 0x3

    if-gt v1, v2, :grouping9_bad

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result v3

    const/4 v4, 0x0

    :grouping9_prefix
    if-ge v4, v1, :grouping9_begin

    invoke-virtual {p0, v4}, Ljava/lang/String;->charAt(I)C

    move-result v5

    const/16 v0, 0x30

    if-lt v5, v0, :grouping9_bad

    const/16 v0, 0x39

    if-gt v5, v0, :grouping9_bad

    add-int/lit8 v4, v4, 0x1

    goto :grouping9_prefix

    :grouping9_begin
    add-int/lit8 v4, v4, 0x1

    const/4 v2, 0x0

    :grouping9_digit
    if-ge v4, v3, :grouping9_bad

    invoke-virtual {p0, v4}, Ljava/lang/String;->charAt(I)C

    move-result v5

    const/16 v0, 0x30

    if-lt v5, v0, :grouping9_bad

    const/16 v0, 0x39

    if-gt v5, v0, :grouping9_bad

    add-int/lit8 v4, v4, 0x1

    add-int/lit8 v2, v2, 0x1

    const/4 v0, 0x3

    if-lt v2, v0, :grouping9_digit

    if-eq v4, v3, :grouping9_good

    invoke-virtual {p0, v4}, Ljava/lang/String;->charAt(I)C

    move-result v5

    const/16 v0, 0x2c

    if-eq v5, v0, :grouping9_begin

    :grouping9_bad
    const/4 v0, 0x0

    return v0

    :grouping9_good
    const/4 v0, 0x1

    return v0
.end method
'''
assert 'validGrouping(' not in s;(dst/p.name).write_text(s.replace(old,new)+'\n'+helper)
