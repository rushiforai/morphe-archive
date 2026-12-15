.class public final synthetic Lhtg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnTouchListener;


# instance fields
.field public final synthetic a:Lhtt;

.field public final synthetic b:Lhts;

.field public final synthetic c:I


# direct methods
.method public synthetic constructor <init>(Lhtt;Lhts;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhtg;->a:Lhtt;

    .line 5
    .line 6
    iput-object p2, p0, Lhtg;->b:Lhts;

    .line 7
    .line 8
    iput p3, p0, Lhtg;->c:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 9

    .line 1
    iget-object v0, p0, Lhtg;->a:Lhtt;

    .line 2
    .line 3
    iget-object v1, p0, Lhtg;->b:Lhts;

    .line 4
    .line 5
    invoke-virtual {v1}, Lku;->b()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-virtual {v0, v1}, Lhtt;->V(I)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    const/4 v3, 0x0

    .line 14
    const/4 v4, -0x1

    .line 15
    const/4 v5, 0x1

    .line 16
    if-nez v2, :cond_4

    .line 17
    .line 18
    iget-object v2, v0, Lhtt;->y:Lmhr;

    .line 19
    .line 20
    invoke-virtual {v0}, Lhtt;->gJ()I

    .line 21
    .line 22
    .line 23
    move-result v6

    .line 24
    sget-object v7, Lhwk;->ak:Lomh;

    .line 25
    .line 26
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v7

    .line 30
    check-cast v7, Ljava/lang/Boolean;

    .line 31
    .line 32
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 33
    .line 34
    .line 35
    move-result v7

    .line 36
    if-eqz v7, :cond_4

    .line 37
    .line 38
    instance-of v7, p1, Lcom/google/android/material/button/MaterialButton;

    .line 39
    .line 40
    if-eqz v7, :cond_4

    .line 41
    .line 42
    check-cast p1, Lcom/google/android/material/button/MaterialButton;

    .line 43
    .line 44
    if-eq v1, v4, :cond_4

    .line 45
    .line 46
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->getParent()Landroid/view/ViewParent;

    .line 47
    .line 48
    .line 49
    move-result-object v7

    .line 50
    instance-of v8, v7, Landroid/support/v7/widget/RecyclerView;

    .line 51
    .line 52
    if-eqz v8, :cond_4

    .line 53
    .line 54
    check-cast v7, Landroid/support/v7/widget/RecyclerView;

    .line 55
    .line 56
    iget-object v8, v7, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 57
    .line 58
    instance-of v8, v8, Landroid/support/v7/widget/LinearLayoutManager;

    .line 59
    .line 60
    if-eqz v8, :cond_4

    .line 61
    .line 62
    if-eqz v1, :cond_0

    .line 63
    .line 64
    add-int/2addr v6, v4

    .line 65
    if-eq v1, v6, :cond_0

    .line 66
    .line 67
    move v6, v3

    .line 68
    goto :goto_0

    .line 69
    :cond_0
    move v6, v5

    .line 70
    :goto_0
    iget p0, p0, Lhtg;->c:I

    .line 71
    .line 72
    if-eq v5, v6, :cond_1

    .line 73
    .line 74
    const v6, 0x3e19999a    # 0.15f

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_1
    const v6, 0x3d99999a    # 0.075f

    .line 79
    .line 80
    .line 81
    :goto_1
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 82
    .line 83
    .line 84
    move-result p2

    .line 85
    if-eqz p2, :cond_3

    .line 86
    .line 87
    if-eq p2, v5, :cond_2

    .line 88
    .line 89
    const/4 v6, 0x3

    .line 90
    if-ne p2, v6, :cond_4

    .line 91
    .line 92
    :cond_2
    iget-object p2, v2, Lmhr;->a:Ljava/lang/Object;

    .line 93
    .line 94
    if-ne p1, p2, :cond_4

    .line 95
    .line 96
    new-instance p2, Lhqp;

    .line 97
    .line 98
    invoke-direct {p2, p1, v7, p0}, Lhqp;-><init>(Landroid/view/View;Landroid/support/v7/widget/RecyclerView;I)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v2, p2, p0, v5}, Lmhr;->e(Lhqp;IZ)V

    .line 102
    .line 103
    .line 104
    goto :goto_2

    .line 105
    :cond_3
    iget-object p2, v2, Lmhr;->a:Ljava/lang/Object;

    .line 106
    .line 107
    if-nez p2, :cond_4

    .line 108
    .line 109
    int-to-float p2, p0

    .line 110
    mul-float/2addr p2, v6

    .line 111
    float-to-int p2, p2

    .line 112
    add-int/2addr p2, p0

    .line 113
    iput-object p1, v2, Lmhr;->a:Ljava/lang/Object;

    .line 114
    .line 115
    new-instance v6, Lhqp;

    .line 116
    .line 117
    invoke-direct {v6, p1, v7, p0}, Lhqp;-><init>(Landroid/view/View;Landroid/support/v7/widget/RecyclerView;I)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v2, v6, p2, v3}, Lmhr;->e(Lhqp;IZ)V

    .line 121
    .line 122
    .line 123
    :cond_4
    :goto_2
    if-eq v1, v4, :cond_5

    .line 124
    .line 125
    invoke-virtual {v0}, Lhtt;->z()I

    .line 126
    .line 127
    .line 128
    move-result p0

    .line 129
    if-ne v1, p0, :cond_5

    .line 130
    .line 131
    move v3, v5

    .line 132
    :cond_5
    return v3
.end method
