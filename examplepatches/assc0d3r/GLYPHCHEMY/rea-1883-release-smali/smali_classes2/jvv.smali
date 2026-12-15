.class public final Ljvv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkbk;


# static fields
.field private static final h:Ljava/util/function/Function;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lkbf;

.field public final c:Ljava/lang/String;

.field public final d:Ljvu;

.field public final e:Lngt;

.field public final f:Ljwb;

.field public final g:Logv;

.field private final i:Lhac;

.field private final j:Lwyx;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ljqh;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, v1}, Ljqh;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Ljvv;->h:Ljava/util/function/Function;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lkbf;Lhac;Lwyx;Ljava/lang/String;Ljvu;Ljwb;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/view/ContextThemeWrapper;

    .line 5
    .line 6
    invoke-interface {p1}, Lkbf;->a()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    const v2, 0x7f1507a0

    .line 11
    .line 12
    .line 13
    invoke-direct {v0, v1, v2}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Ljvv;->a:Landroid/content/Context;

    .line 17
    .line 18
    iput-object p1, p0, Ljvv;->b:Lkbf;

    .line 19
    .line 20
    iput-object p2, p0, Ljvv;->i:Lhac;

    .line 21
    .line 22
    iput-object p3, p0, Ljvv;->j:Lwyx;

    .line 23
    .line 24
    iput-object p4, p0, Ljvv;->c:Ljava/lang/String;

    .line 25
    .line 26
    iput-object p5, p0, Ljvv;->d:Ljvu;

    .line 27
    .line 28
    iput-object p6, p0, Ljvv;->f:Ljwb;

    .line 29
    .line 30
    new-instance p2, Lhaf;

    .line 31
    .line 32
    invoke-interface {p1}, Lkbf;->E()Lpnq;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-direct {p2, v0, p1}, Lhaf;-><init>(Landroid/content/Context;Lpnq;)V

    .line 37
    .line 38
    .line 39
    iput-object p2, p0, Ljvv;->g:Logv;

    .line 40
    .line 41
    new-instance p1, Ljoe;

    .line 42
    .line 43
    const/16 p3, 0x10

    .line 44
    .line 45
    invoke-direct {p1, p6, p3}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iput-object p1, p2, Logv;->c:Landroid/view/View$OnClickListener;

    .line 49
    .line 50
    new-instance p1, Lkci;

    .line 51
    .line 52
    const/4 p2, 0x1

    .line 53
    invoke-direct {p1, p0, p2}, Lkci;-><init>(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    iput-object p1, p0, Ljvv;->e:Lngt;

    .line 57
    .line 58
    return-void
.end method


# virtual methods
.method public final synthetic a(Landroid/view/ViewGroup;)Landroid/view/View;
    .locals 0

    .line 1
    invoke-static {}, Lkvl;->J()Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final b()Ljava/util/function/Function;
    .locals 0

    .line 1
    sget-object p0, Ljvv;->h:Ljava/util/function/Function;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c(Landroid/view/View;)V
    .locals 10

    .line 1
    const v0, 0x7f0b0265

    .line 2
    .line 3
    .line 4
    invoke-static {p1, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 9
    .line 10
    iget-object v1, p0, Ljvv;->d:Ljvu;

    .line 11
    .line 12
    new-instance v2, Landroid/support/v7/widget/GridLayoutManager;

    .line 13
    .line 14
    iget v3, v1, Ljvu;->a:I

    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    invoke-direct {v2, v3, v4}, Landroid/support/v7/widget/GridLayoutManager;-><init>(I[B)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    new-instance v3, Lwza;

    .line 28
    .line 29
    const/4 v5, 0x4

    .line 30
    invoke-direct {v3, v5}, Lwza;-><init>(I)V

    .line 31
    .line 32
    .line 33
    new-instance v5, Lpqu;

    .line 34
    .line 35
    invoke-direct {v5}, Lpqu;-><init>()V

    .line 36
    .line 37
    .line 38
    new-instance v6, Ljtz;

    .line 39
    .line 40
    const/16 v7, 0x9

    .line 41
    .line 42
    invoke-direct {v6, v7}, Ljtz;-><init>(I)V

    .line 43
    .line 44
    .line 45
    iput-object v6, v5, Lpqu;->b:Ljava/lang/Object;

    .line 46
    .line 47
    new-instance v6, Ljtz;

    .line 48
    .line 49
    const/16 v7, 0xa

    .line 50
    .line 51
    invoke-direct {v6, v7}, Ljtz;-><init>(I)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v5, v6}, Lpqu;->g(Lwqz;)V

    .line 55
    .line 56
    .line 57
    sget-object v6, Ljvr;->a:Ljvr;

    .line 58
    .line 59
    sget v7, Ljvq;->u:I

    .line 60
    .line 61
    iget-object v7, p0, Ljvv;->i:Lhac;

    .line 62
    .line 63
    new-instance v8, Lizo;

    .line 64
    .line 65
    const/16 v9, 0xe

    .line 66
    .line 67
    invoke-direct {v8, p0, v7, v9, v4}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 68
    .line 69
    .line 70
    const v7, 0x7f0e00e4

    .line 71
    .line 72
    .line 73
    invoke-virtual {v5, v6, v7, v8}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 74
    .line 75
    .line 76
    sget-object v6, Ljvr;->b:Ljvr;

    .line 77
    .line 78
    new-instance v7, Ljfh;

    .line 79
    .line 80
    const/16 v8, 0x12

    .line 81
    .line 82
    invoke-direct {v7, v2, v8}, Ljfh;-><init>(Ljava/lang/Object;I)V

    .line 83
    .line 84
    .line 85
    const v2, 0x7f0e00b3

    .line 86
    .line 87
    .line 88
    invoke-virtual {v5, v6, v2, v7}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v5}, Lpqu;->b()Lrfc;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    const-class v5, Ljvs;

    .line 96
    .line 97
    invoke-virtual {v3, v5, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    iget-object v2, p0, Ljvv;->a:Landroid/content/Context;

    .line 101
    .line 102
    invoke-static {v3, v2, v4}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    invoke-virtual {v0, v3}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 107
    .line 108
    .line 109
    iget-object v0, p0, Ljvv;->j:Lwyx;

    .line 110
    .line 111
    invoke-virtual {v3, v5, v0}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 112
    .line 113
    .line 114
    const v0, 0x7f0b0261

    .line 115
    .line 116
    .line 117
    invoke-static {p1, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    check-cast p1, Landroid/widget/ImageView;

    .line 122
    .line 123
    iget-boolean v0, v1, Ljvu;->b:Z

    .line 124
    .line 125
    if-eqz v0, :cond_0

    .line 126
    .line 127
    new-instance v0, Lokr;

    .line 128
    .line 129
    new-instance v1, Ljoe;

    .line 130
    .line 131
    const/16 v3, 0xf

    .line 132
    .line 133
    invoke-direct {v1, p0, v3}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 134
    .line 135
    .line 136
    const/4 p0, 0x2

    .line 137
    invoke-direct {v0, v1, p0}, Lokr;-><init>(Ljava/lang/Object;I)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {p1, v0}, Landroid/widget/ImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 141
    .line 142
    .line 143
    const/4 p0, 0x0

    .line 144
    invoke-virtual {p1, p0}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 145
    .line 146
    .line 147
    const p0, 0x7f1403ac

    .line 148
    .line 149
    .line 150
    invoke-virtual {v2, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    invoke-static {p1, p0}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/widget/ImageView;Ljava/lang/CharSequence;)V

    .line 155
    .line 156
    .line 157
    invoke-static {p1}, Lpjh;->bj(Landroid/view/View;)V

    .line 158
    .line 159
    .line 160
    goto :goto_0

    .line 161
    :cond_0
    invoke-virtual {p1, v4}, Landroid/widget/ImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 162
    .line 163
    .line 164
    const/16 p0, 0x8

    .line 165
    .line 166
    invoke-virtual {p1, p0}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 167
    .line 168
    .line 169
    :goto_0
    return-void
.end method

.method public final d(Landroid/view/View;)V
    .locals 2

    .line 1
    const v0, 0x7f0b0265

    .line 2
    .line 3
    .line 4
    invoke-static {p1, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Ljvv;->g:Logv;

    .line 15
    .line 16
    check-cast p0, Lhaf;

    .line 17
    .line 18
    invoke-virtual {p0}, Lhaf;->c()V

    .line 19
    .line 20
    .line 21
    const p0, 0x7f0b0261

    .line 22
    .line 23
    .line 24
    invoke-static {p1, p0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Landroid/widget/ImageView;

    .line 29
    .line 30
    invoke-virtual {p0, v1}, Landroid/widget/ImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 31
    .line 32
    .line 33
    const/16 p1, 0x8

    .line 34
    .line 35
    invoke-virtual {p0, p1}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 36
    .line 37
    .line 38
    invoke-static {p0, v1}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/widget/ImageView;Ljava/lang/CharSequence;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final synthetic e()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic f()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic g()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
