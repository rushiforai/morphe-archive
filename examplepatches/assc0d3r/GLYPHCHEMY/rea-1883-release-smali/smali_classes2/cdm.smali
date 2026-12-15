.class final Lcdm;
.super Lcdn;
.source "PG"

# interfaces
.implements Lcdf;


# instance fields
.field final a:Lcdh;

.field final synthetic b:Lcdo;


# direct methods
.method public constructor <init>(Lcdo;Lcdh;Lcds;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcdm;->b:Lcdo;

    .line 2
    .line 3
    invoke-direct {p0, p1, p3}, Lcdn;-><init>(Lcdo;Lcds;)V

    .line 4
    .line 5
    .line 6
    iput-object p2, p0, Lcdm;->a:Lcdh;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lcdm;->a:Lcdh;

    .line 2
    .line 3
    invoke-interface {p0}, Lcdh;->M()Lcdc;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    iget-object p0, p0, Lcdc;->c:Lcdb;

    .line 8
    .line 9
    sget-object v0, Lcdb;->d:Lcdb;

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Lcdb;->a(Lcdb;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcdm;->a:Lcdh;

    .line 2
    .line 3
    invoke-interface {v0}, Lcdh;->M()Lcdc;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Lcdc;->c(Lcdg;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final c(Lcdh;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcdm;->a:Lcdh;

    .line 2
    .line 3
    if-ne p0, p1, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final du(Lcdh;Lcda;)V
    .locals 2

    .line 1
    iget-object p1, p0, Lcdm;->a:Lcdh;

    .line 2
    .line 3
    invoke-interface {p1}, Lcdh;->M()Lcdc;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    iget-object p2, p2, Lcdc;->c:Lcdb;

    .line 8
    .line 9
    sget-object v0, Lcdb;->a:Lcdb;

    .line 10
    .line 11
    if-eq p2, v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    :goto_0
    if-eq v0, p2, :cond_1

    .line 15
    .line 16
    invoke-virtual {p0}, Lcdm;->a()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    invoke-virtual {p0, v0}, Lcdn;->d(Z)V

    .line 21
    .line 22
    .line 23
    invoke-interface {p1}, Lcdh;->M()Lcdc;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    iget-object v0, v0, Lcdc;->c:Lcdb;

    .line 28
    .line 29
    move-object v1, v0

    .line 30
    move-object v0, p2

    .line 31
    move-object p2, v1

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget-object p1, p0, Lcdm;->b:Lcdo;

    .line 34
    .line 35
    iget-object p0, p0, Lcdm;->c:Lcds;

    .line 36
    .line 37
    invoke-virtual {p1, p0}, Lcdo;->h(Lcds;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    return-void
.end method
