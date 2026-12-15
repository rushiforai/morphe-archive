.class public Laccw;
.super Lzwz;
.source "PG"


# instance fields
.field public final f:Lzwz;


# direct methods
.method protected constructor <init>(Lzwz;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lzwz;-><init>([B)V

    .line 3
    .line 4
    .line 5
    iput-object p1, p0, Laccw;->f:Lzwz;

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public a(Lacdg;Lacca;)V
    .locals 0

    .line 1
    iget-object p0, p0, Laccw;->f:Lzwz;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lzwz;->a(Lacdg;Lacca;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public h(Lacca;)V
    .locals 0

    .line 1
    iget-object p0, p0, Laccw;->f:Lzwz;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lzwz;->h(Lacca;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public i(Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Laccw;->f:Lzwz;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lzwz;->i(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final j()V
    .locals 0

    .line 1
    iget-object p0, p0, Laccw;->f:Lzwz;

    .line 2
    .line 3
    invoke-virtual {p0}, Lzwz;->j()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    iget-object v0, p0, Laccw;->f:Lzwz;

    .line 2
    .line 3
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string v1, "delegate"

    .line 8
    .line 9
    invoke-virtual {p0, v1, v0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Lwrj;->toString()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method
