.class public final Lld;
.super Lke;
.source "PG"


# instance fields
.field public a:Llg;

.field public b:Z


# virtual methods
.method public final e()I
    .locals 0

    .line 1
    iget-object p0, p0, Lld;->a:Llg;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, -0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget p0, p0, Llg;->e:I

    .line 8
    .line 9
    :goto_0
    return p0
.end method
