.class public final synthetic Lkmu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lkng;


# direct methods
.method public synthetic constructor <init>(Lkng;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkmu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkmu;->a:Lkng;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 6

    .line 1
    iget p1, p0, Lkmu;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz p1, :cond_3

    .line 6
    .line 7
    iget-object p0, p0, Lkmu;->a:Lkng;

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    if-eq p1, v2, :cond_0

    .line 11
    .line 12
    iget-object p1, p0, Lkng;->t:Lktq;

    .line 13
    .line 14
    instance-of v1, p1, Lkmy;

    .line 15
    .line 16
    if-eqz v1, :cond_5

    .line 17
    .line 18
    check-cast p1, Lkmy;

    .line 19
    .line 20
    iget-object p1, p1, Lkmy;->f:Lojj;

    .line 21
    .line 22
    if-eqz p1, :cond_5

    .line 23
    .line 24
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-virtual {v1, p1}, Loki;->O(Lojj;)V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lkng;->m:Landroid/view/View;

    .line 32
    .line 33
    if-eqz p0, :cond_5

    .line 34
    .line 35
    invoke-virtual {p0, v0}, Landroid/view/View;->setEnabled(Z)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object p1, p0, Lkng;->t:Lktq;

    .line 40
    .line 41
    instance-of v2, p1, Lkmy;

    .line 42
    .line 43
    if-eqz v2, :cond_1

    .line 44
    .line 45
    iget-object v3, p0, Lkng;->i:Ladci;

    .line 46
    .line 47
    new-instance v4, Ljcr;

    .line 48
    .line 49
    const/16 v5, 0x8

    .line 50
    .line 51
    invoke-direct {v4, p0, v1, v5}, Ljcr;-><init>(Lkng;Lacvx;I)V

    .line 52
    .line 53
    .line 54
    const/4 v5, 0x3

    .line 55
    invoke-static {v3, v1, v0, v4, v5}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 56
    .line 57
    .line 58
    :cond_1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    if-eqz v2, :cond_2

    .line 63
    .line 64
    check-cast p1, Lkmy;

    .line 65
    .line 66
    iget p1, p1, Lkmy;->a:I

    .line 67
    .line 68
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    :cond_2
    const/16 p1, -0x273d

    .line 73
    .line 74
    invoke-static {p1, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    invoke-virtual {v3, p1}, Loki;->O(Lojj;)V

    .line 79
    .line 80
    .line 81
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    iget-object p0, p0, Lkng;->k:Landroid/view/View;

    .line 86
    .line 87
    invoke-interface {p1, p0, v0}, Lpxm;->d(Landroid/view/View;I)V

    .line 88
    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_3
    iget-object p0, p0, Lkmu;->a:Lkng;

    .line 92
    .line 93
    iget-object p1, p0, Lkng;->t:Lktq;

    .line 94
    .line 95
    instance-of v2, p1, Lkmy;

    .line 96
    .line 97
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 98
    .line 99
    .line 100
    move-result-object v3

    .line 101
    if-eqz v2, :cond_4

    .line 102
    .line 103
    check-cast p1, Lkmy;

    .line 104
    .line 105
    iget p1, p1, Lkmy;->b:I

    .line 106
    .line 107
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    :cond_4
    const/16 p1, -0x27a3

    .line 112
    .line 113
    invoke-static {p1, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    invoke-virtual {v3, p1}, Loki;->O(Lojj;)V

    .line 118
    .line 119
    .line 120
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    iget-object p0, p0, Lkng;->l:Landroid/view/View;

    .line 125
    .line 126
    invoke-interface {p1, p0, v0}, Lpxm;->d(Landroid/view/View;I)V

    .line 127
    .line 128
    .line 129
    :cond_5
    :goto_0
    return-void
.end method
