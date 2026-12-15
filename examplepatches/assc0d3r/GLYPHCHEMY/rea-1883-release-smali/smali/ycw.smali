.class public final Lycw;
.super Lybh;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/RunnableFuture;


# instance fields
.field private volatile a:Lybz;


# direct methods
.method public constructor <init>(Ljava/util/concurrent/Callable;)V
    .locals 1

    .line 12
    invoke-direct {p0}, Lybh;-><init>()V

    new-instance v0, Lycv;

    invoke-direct {v0, p0, p1}, Lycv;-><init>(Lycw;Ljava/util/concurrent/Callable;)V

    iput-object v0, p0, Lycw;->a:Lybz;

    return-void
.end method

.method public constructor <init>(Lyag;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lybh;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lycu;

    .line 5
    .line 6
    invoke-direct {v0, p0, p1}, Lycu;-><init>(Lycw;Lyag;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lycw;->a:Lybz;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method protected final a()Ljava/lang/String;
    .locals 2

    .line 1
    iget-object v0, p0, Lycw;->a:Lybz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/16 p0, 0x5d

    .line 6
    .line 7
    const-string v1, "task=["

    .line 8
    .line 9
    invoke-static {p0, v0, v1}, Ldkc;->e(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-super {p0}, Lybh;->a()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    :goto_0
    return-object p0
.end method

.method protected final en()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lxzq;->p()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lycw;->a:Lybz;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lybz;->h()V

    .line 12
    .line 13
    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Lycw;->a:Lybz;

    .line 16
    .line 17
    return-void
.end method

.method public final run()V
    .locals 1

    .line 1
    iget-object v0, p0, Lycw;->a:Lybz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lybz;->run()V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lycw;->a:Lybz;

    .line 10
    .line 11
    return-void
.end method
