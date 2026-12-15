.class public final synthetic Lknr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmvc;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lgoa;Ljava/lang/Runnable;I)V
    .locals 0

    .line 1
    iput p3, p0, Lknr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lknr;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lknr;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lkns;Landroid/content/Context;I)V
    .locals 0

    .line 11
    iput p3, p0, Lknr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lknr;->a:Ljava/lang/Object;

    iput-object p2, p0, Lknr;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Lmvg;Landroid/view/View;)V
    .locals 5

    .line 1
    iget p1, p0, Lknr;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eqz p1, :cond_1

    .line 5
    .line 6
    iget-object p1, p0, Lknr;->b:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p1, Lgoa;

    .line 9
    .line 10
    iget-boolean p2, p1, Lgoa;->d:Z

    .line 11
    .line 12
    if-nez p2, :cond_0

    .line 13
    .line 14
    iget-object p0, p0, Lknr;->a:Ljava/lang/Object;

    .line 15
    .line 16
    iput-boolean v0, p1, Lgoa;->d:Z

    .line 17
    .line 18
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 19
    .line 20
    .line 21
    iget-object p0, p1, Lgoa;->b:Lgoc;

    .line 22
    .line 23
    invoke-virtual {p0}, Lgoc;->a()V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object p0, p1, Lgoa;->b:Lgoc;

    .line 28
    .line 29
    iget p1, p0, Lgoc;->d:I

    .line 30
    .line 31
    iget p2, p0, Lgoc;->e:I

    .line 32
    .line 33
    invoke-virtual {p0, p1, p2}, Lgoc;->c(II)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    check-cast p2, Landroid/view/ViewGroup;

    .line 38
    .line 39
    iget-object p1, p0, Lknr;->a:Ljava/lang/Object;

    .line 40
    .line 41
    move-object v1, p1

    .line 42
    check-cast v1, Lkns;

    .line 43
    .line 44
    iget-boolean v2, v1, Lkns;->d:Z

    .line 45
    .line 46
    if-eqz v2, :cond_4

    .line 47
    .line 48
    iget-object v2, v1, Lkns;->a:Lkou;

    .line 49
    .line 50
    if-eqz v2, :cond_4

    .line 51
    .line 52
    new-instance v3, Lkfa;

    .line 53
    .line 54
    const/16 v4, 0xc

    .line 55
    .line 56
    invoke-direct {v3, p1, v4}, Lkfa;-><init>(Ljava/lang/Object;I)V

    .line 57
    .line 58
    .line 59
    iget-boolean p1, v1, Lkns;->b:Z

    .line 60
    .line 61
    const/4 v4, 0x0

    .line 62
    if-eqz p1, :cond_2

    .line 63
    .line 64
    invoke-virtual {v1}, Lkns;->h()Z

    .line 65
    .line 66
    .line 67
    move-result p1

    .line 68
    if-nez p1, :cond_3

    .line 69
    .line 70
    :cond_2
    move v0, v4

    .line 71
    :cond_3
    iget-object p0, p0, Lknr;->b:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast p0, Landroid/content/Context;

    .line 74
    .line 75
    invoke-interface {v2, p0, p2, v3, v0}, Lkou;->f(Landroid/content/Context;Landroid/view/ViewGroup;Ljava/lang/Runnable;Z)V

    .line 76
    .line 77
    .line 78
    :cond_4
    :goto_0
    return-void
.end method
