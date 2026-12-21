.class public final Lhaodh/QueueWatch;
.super Ljava/lang/Object;
.implements Lkef;
.field private final state:Lygc;
.method public constructor <init>(Lygc;)V
 .locals 0
 invoke-direct {p0}, Ljava/lang/Object;-><init>()V
 iput-object p1, p0, Lhaodh/QueueWatch;->state:Lygc;
 return-void
.end method
.method public d()V
 .locals 1
 iget-object v0, p0, Lhaodh/QueueWatch;->state:Lygc;
 invoke-static {v0}, Lhaodh/QueueUi;->watch(Ljava/lang/Object;)V
 return-void
.end method
.method public b()V
 .locals 1
 iget-object v0, p0, Lhaodh/QueueWatch;->state:Lygc;
 invoke-static {v0}, Lhaodh/QueueUi;->unwatch(Ljava/lang/Object;)V
 return-void
.end method
.method public a()V
 .locals 0
 invoke-virtual {p0}, Lhaodh/QueueWatch;->b()V
 return-void
.end method
