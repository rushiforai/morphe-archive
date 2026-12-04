"""Bounded hot-path changes against the exact dev.46 helper DEX."""
import re
I="Le/e/a/PlayerIcons$Icon;"
U="Le/e/a/FlatUi191;"
T="Le/e/a/TabMotion241;"
V="Le/e/a/VideoHttpSource;"
R="Lnicoid/network238/okhttp3/Response;"
def once(s,a,b):
    if s.count(a)!=1:raise ValueError("Unexpected exact hook "+a)
    return s.replace(a,b,1)
def alpha(body):
    a="    iput p1, p0, "+I+"->alpha:I"
    if body.count("->invalidateSelf()V")!=1:raise ValueError("Icon invalidation ABI")
    body=once(body,".registers 2",".registers 3")
    body=once(body,a,"    iget v0, p0, "+I+"->alpha:I\n\n    if-eq v0, p1, :same274\n\n"+a)
    return once(body,"    return-void","    :same274\n    return-void")
def thumbnail(body):
    a="    move-result-object v1"
    if body.count("->getTag(I)Ljava/lang/Object;")!=1 or body.count("->clearAnimation()V")!=1 or body.count("->setTag(ILjava/lang/Object;)V")!=1:
        raise ValueError("Thumbnail tag ABI")
    body=once(body,a,a+"\n\n    if-eqz v1, :untagged274")
    return once(body,"    return-void","    :untagged274\n    return-void")
def row(body):
    if re.search(r"\bv1[2345]\b",body) or body.count("->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;")!=1 or body.count('\"videourl\"')!=1:
        raise ValueError("Unexpected row lookup ABI")
    body=once(body,".registers 15",".registers 16")
    a="    add-int/lit8 v2, p2, 0x1"
    body=once(body,a,'    const-string v12, "videourl"\n\n    filled-new-array {v12}, [Ljava/lang/Object;\n\n    move-result-object v12\n\n'+a)
    pattern=r'(?m)^    const-string(?:/jumbo)? v9, "videourl"\n\s*\n?    filled-new-array \{v9\}, \[Ljava/lang/Object;\n\s*\n?    move-result-object v9$'
    body,n=re.subn(pattern,"    move-object v9, v12",body)
    if n!=1:raise ValueError("Unexpected row argument allocation")
    if body.count('\"videourl\"')!=1:raise ValueError("Duplicate argument allocation")
    return body
def uri(body):
    if body.count(R+"->request()")!=1 or body.count("Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;")!=1 or body.count("->response:"+R)!=1:
        raise ValueError("Unexpected response URI ABI")
    return """.method public getUri()Landroid/net/Uri;
    .registers 4

    iget-object v0, p0, Le/e/a/VideoHttpSource;->response:Lnicoid/network238/okhttp3/Response;

    if-eqz v0, :none274

    iget-object v1, p0, Le/e/a/VideoHttpSource;->uriResponse274:Lnicoid/network238/okhttp3/Response;

    if-ne v0, v1, :parse274

    iget-object v1, p0, Le/e/a/VideoHttpSource;->uri274:Landroid/net/Uri;

    if-eqz v1, :parse274

    return-object v1

    :parse274
    invoke-virtual {v0}, Lnicoid/network238/okhttp3/Response;->request()Lnicoid/network238/okhttp3/Request;

    move-result-object v1

    invoke-virtual {v1}, Lnicoid/network238/okhttp3/Request;->url()Lnicoid/network238/okhttp3/HttpUrl;

    move-result-object v1

    invoke-virtual {v1}, Lnicoid/network238/okhttp3/HttpUrl;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v1

    iput-object v1, p0, Le/e/a/VideoHttpSource;->uri274:Landroid/net/Uri;

    iput-object v0, p0, Le/e/a/VideoHttpSource;->uriResponse274:Lnicoid/network238/okhttp3/Response;

    return-object v1

    :none274
    const/4 v0, 0x0

    return-object v0
.end method"""
def close(body):
    a="    iput-object v1, p0, "+V+"->stream:Ljava/io/InputStream;"
    if body.count("->response:"+R)!=2 or body.count(R+"->close()V")!=1:raise ValueError("Unexpected response lifecycle")
    return once(body,a,a+"\n\n    iput-object v1, p0, "+V+"->uri274:Landroid/net/Uri;\n\n    iput-object v1, p0, "+V+"->uriResponse274:"+R)
def fields(raw):
    # Fields in the disassembled class are sorted by name. Add two private
    # instance fields after stream; do not change any existing declarations.
    a=".field private stream:Ljava/io/InputStream;"
    if "uri274:" in raw.split("# direct methods")[0] or "uriResponse274:" in raw.split("# direct methods")[0]:
        raise ValueError("Unexpected existing URI cache")
    return once(raw,a,a+"\n\n.field private uri274:Landroid/net/Uri;\n\n.field private uriResponse274:"+R)
def test():
    a=".registers 2\n    iput p1, p0, "+I+"->alpha:I\n    invoke-virtual {p0}, "+I+"->invalidateSelf()V\n    return-void"
    assert "if-eq v0, p1, :same274" in alpha(a)
    b=".registers 4\n    invoke-virtual {p0, v0}, Landroid/widget/ImageView;->getTag(I)Ljava/lang/Object;\n    move-result-object v1\n    invoke-virtual {p0}, Landroid/widget/ImageView;->clearAnimation()V\n    invoke-virtual {p0, v0, v1}, Landroid/widget/ImageView;->setTag(ILjava/lang/Object;)V\n    return-void"
    assert "if-eqz v1, :untagged274" in thumbnail(b)
    c='.registers 15\n    add-int/lit8 v2, p2, 0x1\n    const-string v9, "videourl"\n\n    filled-new-array {v9}, [Ljava/lang/Object;\n\n    move-result-object v9\n    invoke-virtual {v6, v8, v9}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;'
    out=row(c)
    assert out.count("filled-new-array")==1 and out.index("filled-new-array")<out.index("add-int/lit8") and "move-object v9, v12" in out
    for f,bad in ((alpha,a.replace("iput","iput-object")),(thumbnail,b+b),(row,c+"\nv12"),(row,c.replace("videourl","url"))):
        try:f(bad)
        except ValueError:pass
        else:raise AssertionError("Unexpected ABI accepted")
    print("PASS bounded icon, thumbnail and row hooks")
if __name__=="__main__":test()
