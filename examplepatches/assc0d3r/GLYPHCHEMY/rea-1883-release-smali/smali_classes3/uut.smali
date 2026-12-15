.class public final synthetic Luut;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/MessageQueue$IdleHandler;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Luut;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luut;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final queueIdle()Z
    .locals 5

    .line 1
    iget v0, p0, Luut;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    new-instance v0, Ltjq;

    .line 7
    .line 8
    iget-object p0, p0, Luut;->a:Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x7

    .line 11
    invoke-direct {v0, p0, v2}, Ltjq;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 15
    .line 16
    check-cast p0, Lusf;

    .line 17
    .line 18
    iget-object p0, p0, Lusf;->a:Lycf;

    .line 19
    .line 20
    const-wide/16 v3, 0x1b58

    .line 21
    .line 22
    invoke-interface {p0, v0, v3, v4, v2}, Lycf;->b(Ljava/util/concurrent/Callable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    iget-object p0, p0, Luut;->a:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p0, Luuv;

    .line 29
    .line 30
    invoke-virtual {p0}, Luuv;->a()V

    .line 31
    .line 32
    .line 33
    :goto_0
    return v1
.end method
