.class public final Lnog;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltpa;


# instance fields
.field private final a:Lnof;

.field private final b:Lnof;


# direct methods
.method public constructor <init>(Ltpj;Ltpj;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Ltpj;->b:Ltpi;

    .line 5
    .line 6
    invoke-virtual {v0}, Ltpi;->b()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v1, 0x0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p2, Ltpj;->b:Ltpi;

    .line 14
    .line 15
    invoke-virtual {v0}, Ltpi;->b()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    move-object v0, v1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    new-instance v0, Lnof;

    .line 24
    .line 25
    iget-object v2, p1, Ltpj;->b:Ltpi;

    .line 26
    .line 27
    iget-object v3, p2, Ltpj;->b:Ltpi;

    .line 28
    .line 29
    invoke-direct {v0, v2, v3}, Lnof;-><init>(Ltpi;Ltpi;)V

    .line 30
    .line 31
    .line 32
    :goto_0
    iput-object v0, p0, Lnog;->a:Lnof;

    .line 33
    .line 34
    iget-object v0, p1, Ltpj;->c:Ltpi;

    .line 35
    .line 36
    invoke-virtual {v0}, Ltpi;->b()Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_1

    .line 41
    .line 42
    iget-object v0, p2, Ltpj;->c:Ltpi;

    .line 43
    .line 44
    invoke-virtual {v0}, Ltpi;->b()Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-nez v0, :cond_2

    .line 49
    .line 50
    :cond_1
    new-instance v1, Lnof;

    .line 51
    .line 52
    iget-object p1, p1, Ltpj;->c:Ltpi;

    .line 53
    .line 54
    iget-object p2, p2, Ltpj;->c:Ltpi;

    .line 55
    .line 56
    invoke-direct {v1, p1, p2}, Lnof;-><init>(Ltpi;Ltpi;)V

    .line 57
    .line 58
    .line 59
    :cond_2
    iput-object v1, p0, Lnog;->b:Lnof;

    .line 60
    .line 61
    return-void
.end method


# virtual methods
.method public final a(Landroid/graphics/Canvas;Landroid/graphics/Path;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lnog;->a:Lnof;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1, p2}, Lnof;->a(Landroid/graphics/Canvas;Landroid/graphics/Path;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lnog;->b:Lnof;

    .line 9
    .line 10
    if-eqz p0, :cond_1

    .line 11
    .line 12
    invoke-virtual {p0, p1, p2}, Lnof;->a(Landroid/graphics/Canvas;Landroid/graphics/Path;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    return-void
.end method

.method public final b(F)V
    .locals 1

    .line 1
    iget-object v0, p0, Lnog;->a:Lnof;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Lnof;->b(F)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lnog;->b:Lnof;

    .line 9
    .line 10
    if-eqz p0, :cond_1

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Lnof;->b(F)V

    .line 13
    .line 14
    .line 15
    :cond_1
    return-void
.end method
