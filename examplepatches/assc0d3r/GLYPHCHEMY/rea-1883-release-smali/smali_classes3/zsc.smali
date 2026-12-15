.class public final Lzsc;
.super Lzsh;
.source "PG"


# instance fields
.field private final a:Lzsh;


# direct methods
.method public constructor <init>(Lzsh;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lzsh;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lzsc;->a:Lzsh;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lzsc;->a:Lzsh;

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
    .locals 1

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
    iget-object p0, p0, Lzsc;->a:Lzsh;

    .line 12
    .line 13
    invoke-virtual {p0, p1, p2}, Lzsh;->b(Ljava/lang/String;Lzsl;)Lzvx;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    new-instance p1, Lwks;

    .line 18
    .line 19
    const/16 v0, 0x8

    .line 20
    .line 21
    invoke-direct {p1, p2, v0}, Lwks;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    invoke-static {p0, p1}, Lzsi;->j(Lzvx;Lacxs;)Lzvx;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    return-object p0
.end method
