"""Prove the exact nullable header flow before the DEX is packaged."""
from pathlib import Path
import re,sys
p=Path(sys.argv[1])/'e/e/a/CacheControl110.smali';s=p.read_text()
m=re.search(r'(?ms)^\.method public static response265\(Lorg/apache/http/HttpResponse;J\)V\n.*?^\.end method$',s)
assert m, 'missing response proof'
body=m.group();expected=r'''    const-string v2, "Content-Range"
    invoke-interface \{p0, v2\}, Lorg/apache/http/HttpMessage;->getFirstHeader\(Ljava/lang/String;\)Lorg/apache/http/Header;
    move-result-object v2
    if-eqz v2, :no_range_response265
    invoke-interface \{v2\}, Lorg/apache/http/Header;->getValue\(\)Ljava/lang/String;
    move-result-object v2
    goto :range_ready_response265

    :no_range_response265
    const/4 v2, 0x0

    :range_ready_response265
    invoke-static \{v0, v1, v2, p1, p2\}, Le/e/a/CacheResult265;->mp4Response\(ILjava/lang/String;Ljava/lang/String;J\)V'''
assert re.search(expected,body),'Header/String merge is not verifier-safe'
assert body.count('->mp4Response(')==1,'ambiguous proof call'
print('PASS nullable HTTP header explicit String/null merge before result proof')
