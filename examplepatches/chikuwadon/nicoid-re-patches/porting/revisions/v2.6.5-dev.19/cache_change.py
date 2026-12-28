"""Cache-success only: exact owner/ticket seam in verified dev18 donor methods."""
from pathlib import Path
import re
NATIVE=("NicoidVideoFragment","NicoidVideoFragment$u","NicoidDownloadCache","NicoidDownloadCache$c$a","NicoidDownloadCache$d","NicoidDownloadCache$e$a")
OWNED=("CacheHls","CachePack","CacheControl110")
S="Lcom/sauzask/nicoid/NicoidDownloadCache;"
C="Le/e/a/CacheResult265;"
def once(s,old,new):
    if s.count(old)!=1:raise ValueError((s.count(old),old[:155]))
    return s.replace(old,new)
def after(s,old,addition):return once(s,old,old+"\n\n    "+addition)
def method(s,prefix,fn):
    m=list(re.finditer(r"(?ms)^\.method "+re.escape(prefix)+r"\n.*?^\.end method$",s))
    if len(m)!=1:raise ValueError((prefix,len(m)))
    p=m[0];return s[:p.start()]+fn(p.group())+s[p.end():]
def edit(base,name,methods):
    p=base/(name+".smali");s=p.read_text()
    for name,fn in methods:s=method(s,name,fn)
    p.write_text(s)
def native(root):
    p=Path(root)
    if (p/"com/sauzask/nicoid").is_dir():p=p/"com/sauzask/nicoid"
    edit(p,"NicoidVideoFragment",[("public u()V",lambda s:after(s,
        "    invoke-direct {v3, p0}, Lcom/sauzask/nicoid/NicoidVideoFragment$u;-><init>(Lcom/sauzask/nicoid/NicoidVideoFragment;)V",
        "const/4 v4, 0x1\n\n    invoke-static {v3, p0, v4}, Le/e/a/ResultMotion265;->wrap(Landroid/content/DialogInterface$OnClickListener;Ljava/lang/Object;I)Landroid/content/DialogInterface$OnClickListener;\n\n    move-result-object v3"))])
    edit(p,"NicoidVideoFragment$u",[("public onClick(Landroid/content/DialogInterface;I)V",lambda s:once(s,
        "    invoke-static {p1, p2}, Le/e/a/v0;->a(Landroid/content/Context;Landroid/content/Intent;)V",
        "    invoke-static {p1, p2}, "+C+"->mark(Landroid/content/Context;Landroid/content/Intent;)V\n\n    invoke-static {p1, p2}, Le/e/a/v0;->a(Landroid/content/Context;Landroid/content/Intent;)V"))])
    def acquisition(s):
        s=after(s,"    invoke-static {v8, v9, v10, v11}, Le/e/a/CachePack;->completed(Ljava/lang/String;Ljava/lang/String;J)V",
            "invoke-static {v8, v9, v10, v11}, "+C+"->hlsDone(Ljava/lang/String;Ljava/lang/String;J)V")
        s=after(s,"    invoke-virtual {v8, v7}, Ljava/io/File;->renameTo(Ljava/io/File;)Z",
            "move-result v2\n\n    invoke-static {p0, v7, v2, v0, v1}, "+C+"->mp4Renamed("+S+"Ljava/io/File;ZJ)V")
        response="    invoke-static {v10, v11}, Lnicoid/network238/LegacyGet258;->executeDownload(Lorg/apache/http/client/HttpClient;Lorg/apache/http/client/methods/HttpUriRequest;)Lorg/apache/http/HttpResponse;\n\n    move-result-object p1"
        s=after(s,response,"sget-wide v5, "+S+"->s:J\n\n    invoke-static {p1, v5, v6}, Le/e/a/CacheControl110;->response265(Lorg/apache/http/HttpResponse;J)V")
        # Native catches transfer exceptions internally; never turn that normal return into success.
        return after(s,"    :catch_240\n    move-exception p1","invoke-static {}, "+C+"->failed()V")
    edit(p,"NicoidDownloadCache",[
        ("public final b(Landroid/content/Intent;)V",lambda s:after(s,"    sput-object v0, "+S+"->t:Ljava/lang/String;","invoke-static {p0, p1}, "+C+"->admit("+S+"Landroid/content/Intent;)V")),
        ("private nicoidReDownload270(Ljava/lang/String;Ljava/lang/String;)V",acquisition),
        ("public final a()V",lambda s:after(s,"    invoke-direct {v1, p0, v0}, Lcom/sauzask/nicoid/NicoidDownloadCache$e;-><init>("+S+"Le/e/a/d0;)V",
            "const/4 v2, 0x1\n\n    invoke-static {v1, p0, v2}, "+C+"->bind(Ljava/lang/Object;"+S+"Z)V"))])
    def dispatch(s):
        begin="    invoke-static {v1, v0}, "+C+"->beginDispatch("+S+"Landroid/content/Intent;)V"
        end="    invoke-static {}, "+C+"->endDispatch()V"
        direct="    invoke-virtual {v1, v0}, "+S+"->a(Landroid/content/Intent;)V"
        meta="    invoke-virtual {v1}, "+S+"->a()V"
        add=lambda call,tag: begin+"\n\n    :cache_result_start_"+tag+"\n"+call+"\n    :cache_result_end_"+tag+"\n    .catchall {:cache_result_start_"+tag+" .. :cache_result_end_"+tag+"} :cache_result_dispatch_failure\n\n"+end
        s=once(s,direct,add(direct,"direct"))
        s=once(s,meta,"    iget-object v0, v0, Lcom/sauzask/nicoid/NicoidDownloadCache$c;->a:Landroid/content/Intent;\n\n"+add(meta,"meta"))
        return once(s,"\n.end method","\n\n    :cache_result_dispatch_failure\n    move-exception v0\n\n"+end+"\n\n    throw v0\n.end method")
    edit(p,"NicoidDownloadCache$c$a",[("public run()V",dispatch)])
    edit(p,"NicoidDownloadCache$d",[
        ("public constructor <init>("+S+"Landroid/content/Intent;)V",lambda s:after(s,"    invoke-direct {p0}, Ljava/lang/Object;-><init>()V",
          "const/4 p2, 0x0\n\n    invoke-static {p0, p1, p2}, "+C+"->bind(Ljava/lang/Object;"+S+"Z)V")),
        ("public run()V",lambda s:once(s,"    invoke-virtual {v0, v1, v2}, "+S+"->a(Ljava/lang/String;Ljava/lang/String;)V",
          "    invoke-static {p0, v0, v1, v2}, "+C+"->download(Ljava/lang/Object;"+S+"Ljava/lang/String;Ljava/lang/String;)V"))])
    edit(p,"NicoidDownloadCache$e$a",[
        ("public constructor <init>(Lcom/sauzask/nicoid/NicoidDownloadCache$e;Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;Ljava/lang/String;)V",
         lambda s:after(s,"    invoke-direct {p0}, Ljava/lang/Object;-><init>()V","invoke-static {p0, p1}, "+C+"->transfer(Ljava/lang/Object;Ljava/lang/Object;)V")),
        ("public run()V",lambda s:once(s,"    invoke-virtual {v0, v2, v3}, "+S+"->a(Ljava/lang/String;Ljava/lang/String;)V",
          "    invoke-static {p0, v0, v2, v3}, "+C+"->download(Ljava/lang/Object;"+S+"Ljava/lang/String;Ljava/lang/String;)V"))])
def helper(root):
    p=Path(root)
    if (p/"e/e/a").is_dir():p=p/"e/e/a"
    edit(p,"CacheHls",[("public static download(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)J",
        lambda s:after(s,"    iget-wide p0, v0, Le/e/a/CacheHls;->mediaBytes:J",
        "iget-object v3, v0, Le/e/a/CacheHls;->created:Ljava/util/ArrayList;\n\n    invoke-static {p3, p0, p1, v3}, "+C+"->hlsWritten(Ljava/io/File;JLjava/util/List;)V"))])
    def pack(s):
        s=once(s,"    move-result-object v4\n\n    invoke-interface {v4}, Ljava/util/Map;->size()I",
           "    move-result-object v4\n\n    invoke-static {v4}, "+C+"->packIndex(Ljava/util/Map;)V\n\n    invoke-interface {v4}, Ljava/util/Map;->size()I")
        return after(s,"    :cond_110","invoke-static/range {p0 .. p3}, "+C+"->packCommitted(Ljava/lang/String;Ljava/lang/String;J)V")
    edit(p,"CachePack",[("public static completed(Ljava/lang/String;Ljava/lang/String;J)V",pack)])
    edit(p,"CacheControl110",[("public static cancel()V",lambda s:after(s,"    .registers 5","invoke-static {}, "+C+"->cancel()V")),("public static stop(Landroid/content/Context;)V",lambda s:after(s,"    .registers 5","invoke-static {}, "+C+"->cancelExplicit()V"))])
    ctrl=p/"CacheControl110.smali"; body=ctrl.read_text()
    if "response265(" in body:raise ValueError("duplicate response gate")
    ctrl.write_text(body+"""
.method public static response265(Lorg/apache/http/HttpResponse;J)V
    .registers 7

    :try_start_response265
    invoke-static {}, Le/e/a/CacheResult265;->tracked()Z
    move-result v0
    if-eqz v0, :return_response265

    invoke-interface {p0}, Lorg/apache/http/HttpResponse;->getStatusLine()Lorg/apache/http/StatusLine;
    move-result-object v0
    if-eqz v0, :return_response265
    invoke-interface {v0}, Lorg/apache/http/StatusLine;->getStatusCode()I
    move-result v0

    const-string v1, "Content-Type"
    invoke-interface {p0, v1}, Lorg/apache/http/HttpMessage;->getFirstHeader(Ljava/lang/String;)Lorg/apache/http/Header;
    move-result-object v1
    if-eqz v1, :return_response265
    invoke-interface {v1}, Lorg/apache/http/Header;->getValue()Ljava/lang/String;
    move-result-object v1

    const-string v2, "Content-Range"
    invoke-interface {p0, v2}, Lorg/apache/http/HttpMessage;->getFirstHeader(Ljava/lang/String;)Lorg/apache/http/Header;
    move-result-object v2
    if-eqz v2, :no_range_response265
    invoke-interface {v2}, Lorg/apache/http/Header;->getValue()Ljava/lang/String;
    move-result-object v2
    goto :range_ready_response265

    :no_range_response265
    const/4 v2, 0x0

    :range_ready_response265
    invoke-static {v0, v1, v2, p1, p2}, Le/e/a/CacheResult265;->mp4Response(ILjava/lang/String;Ljava/lang/String;J)V
    :try_end_response265
    .catch Ljava/lang/RuntimeException; {:try_start_response265 .. :try_end_response265} :catch_response265

    :return_response265
    return-void

    :catch_response265
    move-exception v3
    return-void
.end method
""")
apply=helper
change_native=native
