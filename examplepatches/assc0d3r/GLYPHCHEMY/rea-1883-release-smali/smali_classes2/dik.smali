.class public final Ldik;
.super Ldif;
.source "PG"


# instance fields
.field private final j:Ldfc;

.field private final k:Ldig;


# direct methods
.method public constructor <init>(Lden;Ldii;Ldig;Ldec;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1, p2}, Ldif;-><init>(Lden;Ldii;)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Ldik;->k:Ldig;

    .line 5
    .line 6
    new-instance p3, Ldia;

    .line 7
    .line 8
    iget-object p2, p2, Ldii;->a:Ljava/util/List;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    const-string v1, "__container"

    .line 12
    .line 13
    invoke-direct {p3, v1, p2, v0}, Ldia;-><init>(Ljava/lang/String;Ljava/util/List;Z)V

    .line 14
    .line 15
    .line 16
    new-instance p2, Ldfc;

    .line 17
    .line 18
    invoke-direct {p2, p1, p0, p3, p4}, Ldfc;-><init>(Lden;Ldif;Ldia;Ldec;)V

    .line 19
    .line 20
    .line 21
    iput-object p2, p0, Ldik;->j:Ldfc;

    .line 22
    .line 23
    sget-object p0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 24
    .line 25
    sget-object p1, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 26
    .line 27
    invoke-virtual {p2, p0, p1}, Ldfc;->f(Ljava/util/List;Ljava/util/List;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method


# virtual methods
.method public final c(Landroid/graphics/RectF;Landroid/graphics/Matrix;Z)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3}, Ldif;->c(Landroid/graphics/RectF;Landroid/graphics/Matrix;Z)V

    .line 2
    .line 3
    .line 4
    iget-object p2, p0, Ldik;->a:Landroid/graphics/Matrix;

    .line 5
    .line 6
    iget-object p0, p0, Ldik;->j:Ldfc;

    .line 7
    .line 8
    invoke-virtual {p0, p1, p2, p3}, Ldfc;->c(Landroid/graphics/RectF;Landroid/graphics/Matrix;Z)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final j(Landroid/graphics/Canvas;Landroid/graphics/Matrix;I)V
    .locals 0

    .line 1
    iget-object p0, p0, Ldik;->j:Ldfc;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2, p3}, Ldfc;->b(Landroid/graphics/Canvas;Landroid/graphics/Matrix;I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final l(Ldgw;ILjava/util/List;Ldgw;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ldik;->j:Ldfc;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2, p3, p4}, Ldfc;->e(Ldgw;ILjava/util/List;Ldgw;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final q()Ldir;
    .locals 1

    .line 1
    invoke-super {p0}, Ldif;->q()Ldir;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Ldik;->k:Ldig;

    .line 8
    .line 9
    invoke-virtual {p0}, Ldif;->q()Ldir;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    :cond_0
    return-object v0
.end method

.method public final r()Lmbk;
    .locals 1

    .line 1
    invoke-super {p0}, Ldif;->r()Lmbk;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Ldik;->k:Ldig;

    .line 8
    .line 9
    invoke-virtual {p0}, Ldif;->r()Lmbk;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    :cond_0
    return-object v0
.end method
