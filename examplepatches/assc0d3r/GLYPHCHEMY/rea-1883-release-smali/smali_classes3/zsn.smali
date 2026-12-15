.class public final Lzsn;
.super Lzsh;
.source "PG"


# instance fields
.field public final a:Lacxs;

.field private final c:Lzsh;


# direct methods
.method public constructor <init>(Lzsh;Lacxs;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lzsh;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lzsn;->c:Lzsh;

    .line 5
    .line 6
    iput-object p2, p0, Lzsn;->a:Lacxs;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lzsn;->c:Lzsh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lzsh;->a()Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b(Ljava/lang/String;Lzsl;)Lzvx;
    .locals 2

    .line 1
    const-string v0, "input"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "pos"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lzsn;->c:Lzsh;

    .line 12
    .line 13
    invoke-virtual {v0, p1, p2}, Lzsh;->b(Ljava/lang/String;Lzsl;)Lzvx;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    new-instance v0, Lzsd;

    .line 18
    .line 19
    const/4 v1, 0x2

    .line 20
    invoke-direct {v0, p0, p1, v1}, Lzsd;-><init>(Lzsh;Ljava/lang/String;I)V

    .line 21
    .line 22
    .line 23
    invoke-static {p2, v0}, Lzsi;->i(Lzvx;Lacxx;)Lzvx;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    new-instance p2, Lwks;

    .line 28
    .line 29
    const/16 v0, 0xb

    .line 30
    .line 31
    invoke-direct {p2, p0, v0}, Lwks;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    invoke-static {p1, p2}, Lzsi;->j(Lzvx;Lacxs;)Lzvx;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    return-object p0
.end method
