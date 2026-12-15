.class public final Lavg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lamg;


# instance fields
.field public final a:Lapp;


# direct methods
.method public constructor <init>(Lapp;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lavg;->a:Lapp;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 3

    .line 1
    iget-object p0, p0, Lavg;->a:Lapp;

    .line 2
    .line 3
    invoke-interface {p0}, Lapp;->h()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    add-int/lit8 p0, p0, -0x1

    .line 8
    .line 9
    const/4 v0, 0x2

    .line 10
    const/4 v1, 0x1

    .line 11
    if-eq p0, v1, :cond_2

    .line 12
    .line 13
    const/4 v2, 0x3

    .line 14
    if-eq p0, v0, :cond_1

    .line 15
    .line 16
    if-eq p0, v2, :cond_0

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move v0, v1

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    move v0, v2

    .line 23
    :cond_2
    :goto_0
    return v0
.end method

.method public final b()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final c()J
    .locals 2

    .line 1
    iget-object p0, p0, Lavg;->a:Lapp;

    .line 2
    .line 3
    invoke-interface {p0}, Lapp;->a()J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    return-wide v0
.end method

.method public final d()Latg;
    .locals 0

    .line 1
    iget-object p0, p0, Lavg;->a:Lapp;

    .line 2
    .line 3
    invoke-interface {p0}, Lapp;->f()Latg;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final e(Lauc;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lavg;->a:Lapp;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lapp;->g(Lauc;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
