.class public final Lvnn;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/net/Uri;

.field public final b:Ljava/util/concurrent/Executor;

.field public final c:Lybg;

.field public final d:Lvon;

.field public final e:Lysr;

.field public final f:Lylb;


# direct methods
.method public constructor <init>(Lvon;Lylb;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lybg;

    .line 5
    .line 6
    invoke-direct {v0}, Lybg;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lvnn;->c:Lybg;

    .line 10
    .line 11
    iput-object p1, p0, Lvnn;->d:Lvon;

    .line 12
    .line 13
    iget-object v0, p1, Lvon;->e:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v0, Landroid/net/Uri;

    .line 16
    .line 17
    iput-object v0, p0, Lvnn;->a:Landroid/net/Uri;

    .line 18
    .line 19
    iput-object p2, p0, Lvnn;->f:Lylb;

    .line 20
    .line 21
    iget-object p1, p1, Lvon;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p1, Lysr;

    .line 24
    .line 25
    iput-object p1, p0, Lvnn;->e:Lysr;

    .line 26
    .line 27
    iput-object p3, p0, Lvnn;->b:Ljava/util/concurrent/Executor;

    .line 28
    .line 29
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 2

    .line 1
    new-instance v0, Lvnl;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p0, v1}, Lvnl;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lvnn;->b:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    iget-object p0, p0, Lvnn;->c:Lybg;

    .line 10
    .line 11
    invoke-virtual {p0, v0, v1}, Lybg;->b(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b()Lycb;
    .locals 2

    .line 1
    new-instance v0, Lryv;

    .line 2
    .line 3
    const/16 v1, 0xf

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lryv;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lvnn;->b:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    iget-object p0, p0, Lvnn;->c:Lybg;

    .line 11
    .line 12
    invoke-virtual {p0, v0, v1}, Lybg;->a(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Lvnn;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object p0, p0, Lvnn;->a:Landroid/net/Uri;

    .line 8
    .line 9
    check-cast p1, Lvnn;

    .line 10
    .line 11
    iget-object p1, p1, Lvnn;->a:Landroid/net/Uri;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Landroid/net/Uri;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    :goto_0
    return p0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lvnn;->a:Landroid/net/Uri;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/net/Uri;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
