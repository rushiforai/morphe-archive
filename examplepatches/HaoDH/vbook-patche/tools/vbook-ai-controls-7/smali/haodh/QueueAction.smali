.class public final Lhaodh/QueueAction;
.super Ljava/lang/Object;
.implements Lvp7;
.field private final action:I
.field private final state:Lx2c;
.method public constructor <init>(Lx2c;I)V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Lhaodh/QueueAction;->state:Lx2c;
    iput p2, p0, Lhaodh/QueueAction;->action:I
    return-void
.end method
.method public invoke()Ljava/lang/Object;
    .locals 2
    iget-object v0, p0, Lhaodh/QueueAction;->state:Lx2c;
    iget v1, p0, Lhaodh/QueueAction;->action:I
    invoke-static {v0, v1}, Lhaodh/QueueUi;->perform(Ljava/lang/Object;I)V
    sget-object v0, Lhwj;->a:Lhwj;
    return-object v0
.end method
