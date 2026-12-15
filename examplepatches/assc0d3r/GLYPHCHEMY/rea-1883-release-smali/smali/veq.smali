.class public abstract Lveq;
.super Lveb;
.source "PG"

# interfaces
.implements Lvee;


# instance fields
.field private volatile a:I

.field private b:Lvff;


# direct methods
.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;Lachp;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2, p3}, Lveb;-><init>(Ljava/lang/String;Ljava/lang/String;Lachp;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, -0x1

    .line 5
    iput p1, p0, Lveq;->a:I

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final c()I
    .locals 0

    .line 1
    iget p0, p0, Lveq;->a:I

    .line 2
    .line 3
    return p0
.end method

.method public final e()Lvff;
    .locals 0

    .line 1
    iget-object p0, p0, Lveq;->b:Lvff;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final g(Landroid/content/Context;)Ljava/lang/Object;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lveq;->n()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p0, p1}, Lveb;->jg(Lvee;Landroid/content/Context;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p0}, Lveq;->f()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    :goto_0
    return-object p0
.end method

.method public final i(I)V
    .locals 0

    .line 1
    iput p1, p0, Lveq;->a:I

    .line 2
    .line 3
    return-void
.end method

.method public final j(Lvff;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lveq;->b:Lvff;

    .line 2
    .line 3
    return-void
.end method

.method final m(Landroid/content/Context;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0, p0, p1}, Lveb;->jg(Lvee;Landroid/content/Context;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 6
    .line 7
    .line 8
    return-object p0
.end method

.method final n()Z
    .locals 2

    .line 1
    iget v0, p0, Lveq;->a:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Lveq;->b:Lvff;

    .line 7
    .line 8
    iget p0, p0, Lvff;->b:I

    .line 9
    .line 10
    if-lt v0, p0, :cond_0

    .line 11
    .line 12
    const/4 p0, 0x1

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return p0
.end method
