.class public final Lxfs;
.super Lxft;
.source "PG"


# direct methods
.method public constructor <init>(Lxyw;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lxft;-><init>(Lxyw;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a(Lxyw;I)I
    .locals 2

    .line 1
    invoke-virtual {p1}, Lxyw;->d()Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    if-eqz p2, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_1

    .line 9
    :cond_0
    iget-object p0, p0, Lxfs;->b:Lxyw;

    .line 10
    .line 11
    const/4 p2, 0x0

    .line 12
    invoke-virtual {p0, p2}, Lxyw;->a(I)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    iget v0, p1, Lxyw;->c:I

    .line 17
    .line 18
    :goto_0
    iget v0, p1, Lxyw;->d:I

    .line 19
    .line 20
    if-ge p2, v0, :cond_2

    .line 21
    .line 22
    iget-object v1, p1, Lxyw;->b:[I

    .line 23
    .line 24
    aget v1, v1, p2

    .line 25
    .line 26
    if-ne v1, p0, :cond_1

    .line 27
    .line 28
    if-ltz p2, :cond_2

    .line 29
    .line 30
    add-int/lit8 p0, v0, -0x1

    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_1
    add-int/lit8 p2, p2, 0x1

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_2
    move p0, v0

    .line 37
    :goto_1
    return p0
.end method
