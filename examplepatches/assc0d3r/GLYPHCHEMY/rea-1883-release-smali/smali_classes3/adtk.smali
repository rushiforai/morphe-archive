.class public final Ladtk;
.super Ladtl;
.source "PG"


# instance fields
.field public final a:Laczr;

.field public final b:Ljava/lang/Object;

.field public final c:Ladtl;


# direct methods
.method public constructor <init>(Laczr;Ljava/lang/Object;Ladtl;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ladtl;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladtk;->a:Laczr;

    .line 5
    .line 6
    iput-object p2, p0, Ladtk;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p3, p0, Ladtk;->c:Ladtl;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Laczr;Ljava/lang/Object;)Ladtl;
    .locals 3

    .line 1
    iget-object v0, p0, Ladtk;->a:Laczr;

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    iget-object v2, p0, Ladtk;->c:Ladtl;

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-virtual {v2, p1, v1}, Ladtl;->a(Laczr;Ljava/lang/Object;)Ladtl;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    if-eq v1, v2, :cond_1

    .line 17
    .line 18
    iget-object p0, p0, Ladtk;->b:Ljava/lang/Object;

    .line 19
    .line 20
    new-instance v2, Ladtk;

    .line 21
    .line 22
    invoke-direct {v2, v0, p0, v1}, Ladtk;-><init>(Laczr;Ljava/lang/Object;Ladtl;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    move-object p0, v2

    .line 26
    :cond_1
    if-eqz p2, :cond_2

    .line 27
    .line 28
    new-instance v0, Ladtk;

    .line 29
    .line 30
    invoke-direct {v0, p1, p2, p0}, Ladtk;-><init>(Laczr;Ljava/lang/Object;Ladtl;)V

    .line 31
    .line 32
    .line 33
    move-object p0, v0

    .line 34
    :cond_2
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 6

    .line 1
    new-instance v0, Lzty;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lzty;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-static {p0, v0}, Lzyr;->d(Ljava/lang/Object;Lacxs;)Ladah;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-static {p0}, Lzyr;->f(Ladah;)Ljava/util/List;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-static {p0}, Lzws;->aY(Ljava/lang/Iterable;)Ljava/util/List;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    new-instance v4, Lzty;

    .line 21
    .line 22
    const/16 p0, 0x11

    .line 23
    .line 24
    invoke-direct {v4, p0}, Lzty;-><init>(I)V

    .line 25
    .line 26
    .line 27
    const-string v3, "}"

    .line 28
    .line 29
    const/16 v5, 0x19

    .line 30
    .line 31
    const/4 v1, 0x0

    .line 32
    const-string v2, "{"

    .line 33
    .line 34
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    return-object p0
.end method
