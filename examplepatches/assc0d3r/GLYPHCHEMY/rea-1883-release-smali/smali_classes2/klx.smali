.class public final synthetic Lklx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkkt;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lkmb;


# direct methods
.method public synthetic constructor <init>(Lkmb;I)V
    .locals 0

    .line 1
    iput p2, p0, Lklx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lklx;->a:Lkmb;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)V
    .locals 6

    .line 1
    iget v0, p0, Lklx;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lklx;->a:Lkmb;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x1

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v2, p1}, Lkmb;->ap(ZLjava/lang/String;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_2

    .line 14
    .line 15
    iget-object v0, p0, Lkmb;->j:Lqhw;

    .line 16
    .line 17
    sget-object v3, Lklr;->e:Lklr;

    .line 18
    .line 19
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    new-array v5, v2, [Ljava/lang/Object;

    .line 24
    .line 25
    aput-object v4, v5, v1

    .line 26
    .line 27
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, p1, v2}, Lkmb;->am(Ljava/lang/String;Z)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0, v2}, Lkmb;->ak(Z)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-virtual {p0, v1, p1}, Lkmb;->ap(ZLjava/lang/String;)Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-eqz v0, :cond_2

    .line 42
    .line 43
    iget-object v0, p0, Lkmb;->j:Lqhw;

    .line 44
    .line 45
    sget-object v3, Lklr;->e:Lklr;

    .line 46
    .line 47
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    new-array v5, v2, [Ljava/lang/Object;

    .line 52
    .line 53
    aput-object v4, v5, v1

    .line 54
    .line 55
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    iget-object v0, p0, Lkmb;->q:Lklq;

    .line 59
    .line 60
    iget-object v0, v0, Lklq;->c:Lklp;

    .line 61
    .line 62
    iget-object v3, v0, Lkln;->d:Ljava/lang/String;

    .line 63
    .line 64
    invoke-interface {v0, p1}, Lklm;->h(Ljava/lang/String;)Z

    .line 65
    .line 66
    .line 67
    iget-object p1, p0, Lkmb;->q:Lklq;

    .line 68
    .line 69
    invoke-virtual {p1}, Lklq;->d()Z

    .line 70
    .line 71
    .line 72
    move-result p1

    .line 73
    if-nez p1, :cond_1

    .line 74
    .line 75
    iget-object p1, p0, Lkmb;->q:Lklq;

    .line 76
    .line 77
    iget-object p1, p1, Lklq;->b:Lklo;

    .line 78
    .line 79
    invoke-interface {p1, v3}, Lklm;->h(Ljava/lang/String;)Z

    .line 80
    .line 81
    .line 82
    move-result p1

    .line 83
    if-eqz p1, :cond_1

    .line 84
    .line 85
    move v1, v2

    .line 86
    :cond_1
    invoke-virtual {p0, v1}, Lkmb;->ak(Z)V

    .line 87
    .line 88
    .line 89
    :cond_2
    :goto_0
    return-void
.end method
