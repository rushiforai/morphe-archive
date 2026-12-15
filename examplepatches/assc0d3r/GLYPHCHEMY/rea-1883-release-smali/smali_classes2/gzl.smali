.class public final Lgzl;
.super Ljx;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final d:Landroid/content/Context;

.field public final e:Lgzo;

.field public f:Lwyx;

.field public g:I

.field public h:Ljava/util/function/Consumer;

.field public i:Ljava/util/function/Supplier;

.field private final j:Landroid/view/LayoutInflater;

.field private final k:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/navbar/ExpressionCorpusAdapter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgzl;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;I)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljx;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxed;->a:Lwyx;

    .line 5
    .line 6
    iput-object v0, p0, Lgzl;->f:Lwyx;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput v0, p0, Lgzl;->g:I

    .line 10
    .line 11
    iput-object p1, p0, Lgzl;->d:Landroid/content/Context;

    .line 12
    .line 13
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iput-object v0, p0, Lgzl;->j:Landroid/view/LayoutInflater;

    .line 18
    .line 19
    new-instance v0, Lgzo;

    .line 20
    .line 21
    invoke-static {}, Lqht;->b()Lqhw;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-direct {v0, p1, v1, v2}, Lgzo;-><init>(Landroid/content/Context;Lqhw;Lqzm;)V

    .line 30
    .line 31
    .line 32
    iput-object v0, p0, Lgzl;->e:Lgzo;

    .line 33
    .line 34
    iput p2, p0, Lgzl;->k:I

    .line 35
    .line 36
    return-void
.end method


# virtual methods
.method public final bridge synthetic d(Landroid/view/ViewGroup;I)Lku;
    .locals 2

    .line 1
    iget p2, p0, Lgzl;->k:I

    .line 2
    .line 3
    add-int/lit8 p2, p2, -0x1

    .line 4
    .line 5
    if-eqz p2, :cond_1

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    if-eq p2, v0, :cond_0

    .line 9
    .line 10
    const p2, 0x7f0e00fb

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const p2, 0x7f0e00fc

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_1
    const p2, 0x7f0e00fd

    .line 19
    .line 20
    .line 21
    :goto_0
    iget-object v0, p0, Lgzl;->j:Landroid/view/LayoutInflater;

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    invoke-virtual {v0, p2, p1, v1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    new-instance p2, Lgzk;

    .line 29
    .line 30
    iget-object p0, p0, Lgzl;->i:Ljava/util/function/Supplier;

    .line 31
    .line 32
    invoke-direct {p2, p1, p0}, Lgzk;-><init>(Landroid/view/View;Ljava/util/function/Supplier;)V

    .line 33
    .line 34
    .line 35
    return-object p2
.end method

.method public final gJ()I
    .locals 0

    .line 1
    iget-object p0, p0, Lgzl;->f:Lwyx;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwyx;->size()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final bridge synthetic p(Lku;I)V
    .locals 11

    .line 1
    check-cast p1, Lgzk;

    .line 2
    .line 3
    iget-object v0, p0, Lgzl;->f:Lwyx;

    .line 4
    .line 5
    invoke-virtual {v0, p2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lojs;

    .line 10
    .line 11
    iget v1, v0, Lojs;->a:I

    .line 12
    .line 13
    iget-object v2, p0, Lgzl;->d:Landroid/content/Context;

    .line 14
    .line 15
    invoke-virtual {v2, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    iget-object v4, v0, Lojs;->e:Lojr;

    .line 20
    .line 21
    sget-object v5, Lojr;->b:Lojr;

    .line 22
    .line 23
    const/4 v6, 0x0

    .line 24
    const/4 v7, 0x1

    .line 25
    if-ne v4, v5, :cond_0

    .line 26
    .line 27
    move v8, v6

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    move v8, v7

    .line 30
    :goto_0
    iget-object v9, p1, Lgzk;->s:Lcom/google/android/apps/inputmethod/libs/expression/widget/AnimateOnVisibleAndSelectedImageView;

    .line 31
    .line 32
    iget v10, v0, Lojs;->d:I

    .line 33
    .line 34
    invoke-virtual {v9, v10}, Lgz;->setImageResource(I)V

    .line 35
    .line 36
    .line 37
    iget v10, v0, Lojs;->f:I

    .line 38
    .line 39
    invoke-virtual {v9, v10}, Lcom/google/android/apps/inputmethod/libs/expression/widget/AnimateOnVisibleAndSelectedImageView;->setImageAlpha(I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v2, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    if-ne v4, v5, :cond_1

    .line 47
    .line 48
    new-array v4, v7, [Ljava/lang/Object;

    .line 49
    .line 50
    aput-object v1, v4, v6

    .line 51
    .line 52
    const v5, 0x7f140262

    .line 53
    .line 54
    .line 55
    invoke-virtual {v2, v5, v4}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    filled-new-array {v2}, [Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    invoke-static {v1, v2}, Lnid;->a(Ljava/lang/String;[Ljava/lang/String;)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    :cond_1
    sget-boolean v2, Lmqs;->a:Z

    .line 68
    .line 69
    if-eqz v2, :cond_2

    .line 70
    .line 71
    iget-object v2, p1, Lgzk;->a:Landroid/view/View;

    .line 72
    .line 73
    iget-object v4, p1, Lgzk;->t:Ljava/util/function/Supplier;

    .line 74
    .line 75
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v4

    .line 79
    check-cast v4, Lmrd;

    .line 80
    .line 81
    invoke-interface {v4, v1}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    invoke-virtual {v2, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_2
    iget-object v2, p1, Lgzk;->a:Landroid/view/View;

    .line 90
    .line 91
    invoke-virtual {v2, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 92
    .line 93
    .line 94
    :goto_1
    xor-int/lit8 v1, v8, 0x1

    .line 95
    .line 96
    iget-object p1, p1, Lgzk;->a:Landroid/view/View;

    .line 97
    .line 98
    const v2, 0x7f0b0699

    .line 99
    .line 100
    .line 101
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 102
    .line 103
    .line 104
    move-result-object v1

    .line 105
    invoke-virtual {p1, v2, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    invoke-static {p1, v8}, Lpjh;->bk(Landroid/view/View;Z)V

    .line 109
    .line 110
    .line 111
    iget v1, p0, Lgzl;->g:I

    .line 112
    .line 113
    if-ne p2, v1, :cond_3

    .line 114
    .line 115
    invoke-virtual {p1, v7}, Landroid/view/View;->setSelected(Z)V

    .line 116
    .line 117
    .line 118
    const/4 p0, 0x0

    .line 119
    invoke-virtual {p1, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 120
    .line 121
    .line 122
    invoke-virtual {p1, v6}, Landroid/view/View;->setClickable(Z)V

    .line 123
    .line 124
    .line 125
    goto :goto_2

    .line 126
    :cond_3
    invoke-virtual {p1, v6}, Landroid/view/View;->setSelected(Z)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {p1, v7}, Landroid/view/View;->setClickable(Z)V

    .line 130
    .line 131
    .line 132
    new-instance p2, Lokr;

    .line 133
    .line 134
    new-instance v1, Lfqt;

    .line 135
    .line 136
    const/16 v2, 0x8

    .line 137
    .line 138
    invoke-direct {v1, p0, v0, v3, v2}, Lfqt;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 139
    .line 140
    .line 141
    const/4 p0, 0x2

    .line 142
    invoke-direct {p2, v1, p0}, Lokr;-><init>(Ljava/lang/Object;I)V

    .line 143
    .line 144
    .line 145
    invoke-virtual {p1, p2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 146
    .line 147
    .line 148
    :goto_2
    return-void
.end method
