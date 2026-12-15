.class public final Ljvg;
.super Lrek;
.source "PG"


# static fields
.field public static final synthetic w:I


# instance fields
.field private final A:Landroid/widget/TextView;

.field private final B:Landroid/widget/TextView;

.field private final C:Lcom/google/android/material/button/MaterialButton;

.field private final D:Lreh;

.field private final E:Lnyp;

.field public final s:Lqhw;

.field public final t:Ljava/util/function/BiConsumer;

.field public final u:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

.field public v:Z

.field private final x:Landroid/content/Context;

.field private final y:Landroid/widget/ImageView;

.field private final z:Lowj;


# direct methods
.method public constructor <init>(Lqhw;Landroid/view/View;Ljava/util/function/BiConsumer;)V
    .locals 5

    .line 1
    invoke-direct {p0, p2}, Lrek;-><init>(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Ljvg;->v:Z

    .line 6
    .line 7
    new-instance v1, Lnyp;

    .line 8
    .line 9
    invoke-direct {v1}, Lnyp;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Ljvg;->E:Lnyp;

    .line 13
    .line 14
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    iput-object v2, p0, Ljvg;->x:Landroid/content/Context;

    .line 19
    .line 20
    iput-object p1, p0, Ljvg;->s:Lqhw;

    .line 21
    .line 22
    iput-object p3, p0, Ljvg;->t:Ljava/util/function/BiConsumer;

    .line 23
    .line 24
    const p1, 0x7f0b28fc

    .line 25
    .line 26
    .line 27
    invoke-static {p2, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    check-cast p1, Landroid/widget/ImageView;

    .line 32
    .line 33
    iput-object p1, p0, Ljvg;->y:Landroid/widget/ImageView;

    .line 34
    .line 35
    new-instance p3, Lowj;

    .line 36
    .line 37
    invoke-direct {p3, p1, v0}, Lowj;-><init>(Landroid/widget/ImageView;Z)V

    .line 38
    .line 39
    .line 40
    iput-object p3, p0, Ljvg;->z:Lowj;

    .line 41
    .line 42
    const p1, 0x7f0b28f8

    .line 43
    .line 44
    .line 45
    invoke-static {p2, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    check-cast p1, Landroid/widget/TextView;

    .line 50
    .line 51
    iput-object p1, p0, Ljvg;->A:Landroid/widget/TextView;

    .line 52
    .line 53
    const p1, 0x7f0b28fd

    .line 54
    .line 55
    .line 56
    invoke-static {p2, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    check-cast p1, Landroid/widget/TextView;

    .line 61
    .line 62
    iput-object p1, p0, Ljvg;->B:Landroid/widget/TextView;

    .line 63
    .line 64
    const p1, 0x7f0b00ee

    .line 65
    .line 66
    .line 67
    invoke-static {p2, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    check-cast p1, Lcom/google/android/material/button/MaterialButton;

    .line 72
    .line 73
    iput-object p1, p0, Ljvg;->C:Lcom/google/android/material/button/MaterialButton;

    .line 74
    .line 75
    const p1, 0x7f0b0140

    .line 76
    .line 77
    .line 78
    invoke-static {p2, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 83
    .line 84
    iput-object p1, p0, Ljvg;->u:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 85
    .line 86
    new-instance p2, Landroid/support/v7/widget/GridLayoutManager;

    .line 87
    .line 88
    const/4 p3, 0x4

    .line 89
    invoke-direct {p2, p3}, Landroid/support/v7/widget/GridLayoutManager;-><init>(I)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {p1, p2}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 93
    .line 94
    .line 95
    new-instance p1, Lwza;

    .line 96
    .line 97
    invoke-direct {p1, p3}, Lwza;-><init>(I)V

    .line 98
    .line 99
    .line 100
    new-instance p2, Ljst;

    .line 101
    .line 102
    const/4 p3, 0x3

    .line 103
    invoke-direct {p2, p3}, Ljst;-><init>(I)V

    .line 104
    .line 105
    .line 106
    new-instance p3, Lhch;

    .line 107
    .line 108
    const/4 v0, 0x2

    .line 109
    invoke-direct {p3, v0}, Lhch;-><init>(I)V

    .line 110
    .line 111
    .line 112
    new-instance v0, Ljtz;

    .line 113
    .line 114
    const/16 v3, 0x8

    .line 115
    .line 116
    invoke-direct {v0, v3}, Ljtz;-><init>(I)V

    .line 117
    .line 118
    .line 119
    new-instance v3, Lpqu;

    .line 120
    .line 121
    invoke-direct {v3}, Lpqu;-><init>()V

    .line 122
    .line 123
    .line 124
    new-instance v4, Ljup;

    .line 125
    .line 126
    invoke-direct {v4, p2, p3, v1, v0}, Ljup;-><init>(Ljava/util/function/BiConsumer;Ljava/util/function/BiFunction;Lnyp;Lwqz;)V

    .line 127
    .line 128
    .line 129
    const p2, 0x7f0e0046

    .line 130
    .line 131
    .line 132
    invoke-virtual {v3, p2, v4}, Lpqu;->f(ILwqz;)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v3}, Lpqu;->b()Lrfc;

    .line 136
    .line 137
    .line 138
    move-result-object p2

    .line 139
    const-class p3, Lhbe;

    .line 140
    .line 141
    invoke-virtual {p1, p3, p2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 142
    .line 143
    .line 144
    const/4 p2, 0x0

    .line 145
    invoke-static {p1, v2, p2}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 146
    .line 147
    .line 148
    move-result-object p1

    .line 149
    iput-object p1, p0, Ljvg;->D:Lreh;

    .line 150
    .line 151
    return-void
.end method


# virtual methods
.method public final bridge synthetic G(Ljava/lang/Object;I)V
    .locals 8

    .line 1
    check-cast p1, Ljro;

    .line 2
    .line 3
    iget-object v0, p0, Ljvg;->x:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0}, Lduw;->c()Ldut;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {p1}, Ljro;->d()Lhbk;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    iget-object v1, v1, Lhbk;->c:Landroid/net/Uri;

    .line 18
    .line 19
    invoke-virtual {p1}, Ljro;->d()Lhbk;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    iget-object v2, v2, Lhbk;->e:Lqnz;

    .line 24
    .line 25
    invoke-static {v1, v2}, Lowi;->c(Landroid/net/Uri;Lqnz;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    invoke-virtual {v0, v1}, Ldut;->k(Ljava/lang/Object;)Ldut;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    iget-object v1, p0, Ljvg;->z:Lowj;

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Ldut;->t(Legn;)V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Ljvg;->A:Landroid/widget/TextView;

    .line 39
    .line 40
    iget-object v1, p0, Ljvg;->B:Landroid/widget/TextView;

    .line 41
    .line 42
    const/4 v2, 0x2

    .line 43
    new-array v2, v2, [Landroid/widget/TextView;

    .line 44
    .line 45
    const/4 v3, 0x0

    .line 46
    aput-object v0, v2, v3

    .line 47
    .line 48
    const/4 v4, 0x1

    .line 49
    aput-object v1, v2, v4

    .line 50
    .line 51
    iget-object v5, p0, Ljvg;->a:Landroid/view/View;

    .line 52
    .line 53
    invoke-static {v5, v2}, Ljvi;->b(Landroid/view/View;[Landroid/widget/TextView;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p1}, Ljro;->d()Lhbk;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    iget-object v2, v2, Lhbk;->f:Ljava/lang/String;

    .line 61
    .line 62
    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p1}, Ljro;->d()Lhbk;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    iget-object v0, v0, Lhbk;->h:Ljava/lang/String;

    .line 70
    .line 71
    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 72
    .line 73
    .line 74
    new-instance v0, Lgpg;

    .line 75
    .line 76
    const/4 v1, 0x5

    .line 77
    invoke-direct {v0, p0, p1, p2, v1}, Lgpg;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 78
    .line 79
    .line 80
    iget-object v1, p0, Ljvg;->C:Lcom/google/android/material/button/MaterialButton;

    .line 81
    .line 82
    invoke-virtual {v1, v0}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 83
    .line 84
    .line 85
    iget-object v0, p0, Ljvg;->u:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 86
    .line 87
    iget-object v1, p0, Ljvg;->D:Lreh;

    .line 88
    .line 89
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {p0}, Lrek;->N()Lreh;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    invoke-virtual {v2, p2}, Lreh;->z(I)Lwrk;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    invoke-virtual {v2}, Lwrk;->f()Z

    .line 101
    .line 102
    .line 103
    move-result v6

    .line 104
    if-eqz v6, :cond_0

    .line 105
    .line 106
    invoke-virtual {v2}, Lwrk;->b()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v6

    .line 110
    const-class v7, Ljava/lang/Boolean;

    .line 111
    .line 112
    invoke-virtual {v7, v6}, Ljava/lang/Class;->isInstance(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v6

    .line 116
    if-nez v6, :cond_1

    .line 117
    .line 118
    :cond_0
    sget-object v2, Lwpr;->a:Lwpr;

    .line 119
    .line 120
    :cond_1
    sget-object v6, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 121
    .line 122
    invoke-virtual {v2, v6}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v2

    .line 126
    check-cast v2, Ljava/lang/Boolean;

    .line 127
    .line 128
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 129
    .line 130
    .line 131
    move-result v2

    .line 132
    iput-boolean v2, p0, Ljvg;->v:Z

    .line 133
    .line 134
    if-eq v4, v2, :cond_2

    .line 135
    .line 136
    const/16 v3, 0x8

    .line 137
    .line 138
    :cond_2
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 139
    .line 140
    .line 141
    new-instance v0, Lgpg;

    .line 142
    .line 143
    const/4 v2, 0x6

    .line 144
    invoke-direct {v0, p0, p2, p1, v2}, Lgpg;-><init>(Ljava/lang/Object;ILjava/lang/Object;I)V

    .line 145
    .line 146
    .line 147
    invoke-virtual {v5, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {p1}, Ljro;->d()Lhbk;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    iget-object p0, p0, Lhbk;->g:Lwyx;

    .line 155
    .line 156
    const-class p1, Lhbe;

    .line 157
    .line 158
    invoke-virtual {v1, p1, p0}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 159
    .line 160
    .line 161
    return-void
.end method

.method public final I()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljvg;->x:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Ljvg;->z:Lowj;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lduw;->l(Legn;)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Ljvg;->A:Landroid/widget/TextView;

    .line 13
    .line 14
    const-string v1, ""

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Ljvg;->B:Landroid/widget/TextView;

    .line 20
    .line 21
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 22
    .line 23
    .line 24
    iget-object v0, p0, Ljvg;->C:Lcom/google/android/material/button/MaterialButton;

    .line 25
    .line 26
    const/4 v1, 0x0

    .line 27
    invoke-virtual {v0, v1}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Ljvg;->a:Landroid/view/View;

    .line 31
    .line 32
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 33
    .line 34
    .line 35
    iget-object v0, p0, Ljvg;->D:Lreh;

    .line 36
    .line 37
    invoke-virtual {v0}, Lreh;->J()V

    .line 38
    .line 39
    .line 40
    const/4 v0, 0x0

    .line 41
    iput-boolean v0, p0, Ljvg;->v:Z

    .line 42
    .line 43
    iget-object p0, p0, Ljvg;->u:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 44
    .line 45
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 46
    .line 47
    .line 48
    const/16 v0, 0x8

    .line 49
    .line 50
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 51
    .line 52
    .line 53
    return-void
.end method
