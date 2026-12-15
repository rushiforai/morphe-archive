.class public final Lywh;
.super Lzwz;
.source "PG"


# instance fields
.field public final a:Lzwz;

.field private final b:Lwny;


# direct methods
.method public constructor <init>(Lzwz;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lzwz;-><init>([B)V

    .line 3
    .line 4
    .line 5
    iput-object p1, p0, Lywh;->a:Lzwz;

    .line 6
    .line 7
    new-instance p1, Lwny;

    .line 8
    .line 9
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-direct {p1, v0}, Lwny;-><init>(Lwnp;)V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lywh;->b:Lwny;

    .line 17
    .line 18
    return-void
.end method

.method private final k(Ljava/lang/Runnable;)V
    .locals 2

    .line 1
    sget-object v0, Lwmz;->c:Lwmy;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwmy;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lwno;

    .line 8
    .line 9
    iget-object v0, v0, Lwno;->b:Ljava/lang/Object;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    sget-object v1, Lwne;->a:Lwne;

    .line 14
    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object p0, p0, Lywh;->b:Lwny;

    .line 22
    .line 23
    sget v0, Lwnx;->a:I

    .line 24
    .line 25
    new-instance v0, Lwnu;

    .line 26
    .line 27
    iget-object p0, p0, Lwny;->a:Lwnp;

    .line 28
    .line 29
    invoke-direct {v0, p0, p1}, Lwnu;-><init>(Lwnq;Ljava/lang/Runnable;)V

    .line 30
    .line 31
    .line 32
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 33
    .line 34
    .line 35
    :goto_0
    return-void
.end method


# virtual methods
.method public final a(Lacdg;Lacca;)V
    .locals 6

    .line 1
    new-instance v0, Lwhj;

    .line 2
    .line 3
    const/16 v4, 0x9

    .line 4
    .line 5
    const/4 v5, 0x0

    .line 6
    move-object v1, p0

    .line 7
    move-object v2, p1

    .line 8
    move-object v3, p2

    .line 9
    invoke-direct/range {v0 .. v5}, Lwhj;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 10
    .line 11
    .line 12
    invoke-direct {v1, v0}, Lywh;->k(Ljava/lang/Runnable;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final h(Lacca;)V
    .locals 2

    .line 1
    new-instance v0, Lysi;

    .line 2
    .line 3
    const/16 v1, 0xe

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, v1}, Lysi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    invoke-direct {p0, v0}, Lywh;->k(Ljava/lang/Runnable;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final i(Ljava/lang/Object;)V
    .locals 2

    .line 1
    new-instance v0, Lysi;

    .line 2
    .line 3
    const/16 v1, 0xf

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, v1}, Lysi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    invoke-direct {p0, v0}, Lywh;->k(Ljava/lang/Runnable;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final j()V
    .locals 3

    .line 1
    iget-object v0, p0, Lywh;->a:Lzwz;

    .line 2
    .line 3
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    new-instance v1, Lweo;

    .line 7
    .line 8
    const/16 v2, 0x12

    .line 9
    .line 10
    invoke-direct {v1, v0, v2}, Lweo;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    invoke-direct {p0, v1}, Lywh;->k(Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method
