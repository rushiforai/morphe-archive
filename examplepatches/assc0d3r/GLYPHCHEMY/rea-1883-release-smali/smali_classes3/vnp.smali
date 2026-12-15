.class public final Lvnp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvmj;


# instance fields
.field private final a:Ljava/util/concurrent/Executor;

.field private final b:Lylb;


# direct methods
.method public constructor <init>(Lylb;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvnp;->b:Lylb;

    .line 5
    .line 6
    iput-object p2, p0, Lvnp;->a:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Lvon;)Ljava/lang/Object;
    .locals 2

    .line 1
    invoke-virtual {p1}, Lvon;->c()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p1, Lvon;->a:Ljava/lang/Object;

    .line 8
    .line 9
    iget-object v1, p1, Lvon;->e:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v1, Landroid/net/Uri;

    .line 12
    .line 13
    check-cast v0, Lysr;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lysr;->o(Landroid/net/Uri;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_0

    .line 20
    .line 21
    iget-object v0, p0, Lvnp;->b:Lylb;

    .line 22
    .line 23
    iget-object p0, p0, Lvnp;->a:Ljava/util/concurrent/Executor;

    .line 24
    .line 25
    new-instance v1, Lvnn;

    .line 26
    .line 27
    invoke-direct {v1, p1, v0, p0}, Lvnn;-><init>(Lvon;Lylb;Ljava/util/concurrent/Executor;)V

    .line 28
    .line 29
    .line 30
    return-object v1

    .line 31
    :cond_0
    new-instance p0, Ljava/io/IOException;

    .line 32
    .line 33
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 34
    .line 35
    const-string v0, "Requested file download is already a directory."

    .line 36
    .line 37
    invoke-direct {p1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/Throwable;)V

    .line 41
    .line 42
    .line 43
    throw p0

    .line 44
    :cond_1
    iget-object p0, p1, Lvon;->e:Ljava/lang/Object;

    .line 45
    .line 46
    new-instance p1, Lvna;

    .line 47
    .line 48
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    const-string v0, "Transforms are not supported by this Opener: "

    .line 57
    .line 58
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    invoke-direct {p1, p0}, Lvna;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p1
.end method
