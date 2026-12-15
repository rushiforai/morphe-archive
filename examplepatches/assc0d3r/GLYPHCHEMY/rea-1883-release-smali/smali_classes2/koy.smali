.class public final Lkoy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkou;
.implements Lvgt;


# static fields
.field private static final b:Lxhg;

.field private static c:[F


# instance fields
.field public a:Ljava/lang/Runnable;

.field private final d:Lkox;

.field private e:Landroid/view/ViewGroup;

.field private f:Landroid/view/View;

.field private g:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

.field private h:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

.field private i:Lvgw;

.field private j:Landroid/widget/ImageView;

.field private k:Landroid/view/View;

.field private l:Landroid/view/View;

.field private m:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/universaldictation/ui/micanimation/MicRingAnimationHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkoy;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lkox;

    .line 5
    .line 6
    invoke-direct {v0}, Lkox;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lkoy;->d:Lkox;

    .line 10
    .line 11
    return-void
.end method

.method private static l(Landroid/view/View;F)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0, p1}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method private final m(III)V
    .locals 1

    .line 1
    iget-object v0, p0, Lkoy;->k:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p1, p0, Lkoy;->j:Landroid/widget/ImageView;

    .line 9
    .line 10
    if-eqz p1, :cond_1

    .line 11
    .line 12
    invoke-virtual {p1, p2}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 13
    .line 14
    .line 15
    :cond_1
    iget-object p0, p0, Lkoy;->l:Landroid/view/View;

    .line 16
    .line 17
    if-eqz p0, :cond_2

    .line 18
    .line 19
    invoke-virtual {p0, p3}, Landroid/view/View;->setVisibility(I)V

    .line 20
    .line 21
    .line 22
    :cond_2
    return-void
.end method

.method private final n()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lkoy;->m:Z

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-direct {p0, v1, v2, v2}, Lkoy;->m(III)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-direct {p0, v2, v1, v1}, Lkoy;->m(III)V

    .line 12
    .line 13
    .line 14
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lkoy;->f:Landroid/view/View;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkoy;->a:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-object v0, p0, Lkoy;->a:Ljava/lang/Runnable;

    .line 7
    .line 8
    iget-object v0, p0, Lkoy;->i:Lvgw;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    sget-object v1, Lvgu;->b:Lvgu;

    .line 13
    .line 14
    invoke-virtual {v0, v1}, Lvgw;->b(Lvgu;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-object p0, p0, Lkoy;->f:Landroid/view/View;

    .line 18
    .line 19
    const/high16 v0, 0x3f800000    # 1.0f

    .line 20
    .line 21
    invoke-static {p0, v0}, Lkoy;->l(Landroid/view/View;F)V

    .line 22
    .line 23
    .line 24
    :cond_1
    return-void
.end method

.method public final c(Ljava/lang/Runnable;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lkoy;->i:Lvgw;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v1, p0, Lkoy;->a:Ljava/lang/Runnable;

    .line 10
    .line 11
    if-nez v1, :cond_1

    .line 12
    .line 13
    iput-object p1, p0, Lkoy;->a:Ljava/lang/Runnable;

    .line 14
    .line 15
    iget-object p0, p0, Lkoy;->f:Landroid/view/View;

    .line 16
    .line 17
    const/4 p1, 0x0

    .line 18
    invoke-static {p0, p1}, Lkoy;->l(Landroid/view/View;F)V

    .line 19
    .line 20
    .line 21
    sget-object p0, Lvgu;->a:Lvgu;

    .line 22
    .line 23
    invoke-virtual {v0, p0}, Lvgw;->b(Lvgu;)V

    .line 24
    .line 25
    .line 26
    :cond_1
    :goto_0
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkoy;->g:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->y()[F

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    sput-object v0, Lkoy;->c:[F

    .line 11
    .line 12
    invoke-virtual {p0}, Lkoy;->k()V

    .line 13
    .line 14
    .line 15
    iput-object v1, p0, Lkoy;->g:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 16
    .line 17
    :cond_0
    iget-object v0, p0, Lkoy;->f:Landroid/view/View;

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    iget-object v0, p0, Lkoy;->e:Landroid/view/ViewGroup;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    invoke-virtual {v0}, Landroid/view/ViewGroup;->removeAllViews()V

    .line 26
    .line 27
    .line 28
    :cond_1
    iput-object v1, p0, Lkoy;->e:Landroid/view/ViewGroup;

    .line 29
    .line 30
    iput-object v1, p0, Lkoy;->f:Landroid/view/View;

    .line 31
    .line 32
    iget-object v0, p0, Lkoy;->i:Lvgw;

    .line 33
    .line 34
    if-eqz v0, :cond_3

    .line 35
    .line 36
    iget-object v0, v0, Lvgw;->i:Lmnh;

    .line 37
    .line 38
    if-eqz v0, :cond_2

    .line 39
    .line 40
    invoke-virtual {v0}, Lmnh;->d()V

    .line 41
    .line 42
    .line 43
    :cond_2
    iput-object v1, p0, Lkoy;->i:Lvgw;

    .line 44
    .line 45
    :cond_3
    const/4 v0, 0x0

    .line 46
    iput-boolean v0, p0, Lkoy;->m:Z

    .line 47
    .line 48
    invoke-direct {p0}, Lkoy;->n()V

    .line 49
    .line 50
    .line 51
    iput-object v1, p0, Lkoy;->j:Landroid/widget/ImageView;

    .line 52
    .line 53
    iput-object v1, p0, Lkoy;->k:Landroid/view/View;

    .line 54
    .line 55
    iput-object v1, p0, Lkoy;->l:Landroid/view/View;

    .line 56
    .line 57
    return-void
.end method

.method public final e(Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lkoy;->m:Z

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput-boolean p1, p0, Lkoy;->m:Z

    .line 6
    .line 7
    invoke-direct {p0}, Lkoy;->n()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final f(Landroid/content/Context;Landroid/view/ViewGroup;Ljava/lang/Runnable;Z)V
    .locals 4

    .line 1
    const v0, 0x7f0b064b

    .line 2
    .line 3
    .line 4
    invoke-virtual {p2, v0}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Landroid/view/ViewGroup;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    sget-object p0, Lkoy;->b:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lxhd;

    .line 19
    .line 20
    const/16 p1, 0x3b

    .line 21
    .line 22
    const-string p2, "MicRingAnimationHandler.java"

    .line 23
    .line 24
    const-string p3, "com/google/android/apps/inputmethod/libs/universaldictation/ui/micanimation/MicRingAnimationHandler"

    .line 25
    .line 26
    const-string p4, "show"

    .line 27
    .line 28
    invoke-interface {p0, p3, p4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const-string p1, "Failed to get mic animation container [UD]"

    .line 35
    .line 36
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :cond_0
    iget-object v1, p0, Lkoy;->f:Landroid/view/View;

    .line 41
    .line 42
    if-eqz v1, :cond_2

    .line 43
    .line 44
    iget-object v2, p0, Lkoy;->e:Landroid/view/ViewGroup;

    .line 45
    .line 46
    if-eq v0, v2, :cond_7

    .line 47
    .line 48
    invoke-virtual {p0}, Lkoy;->k()V

    .line 49
    .line 50
    .line 51
    iget-object v2, p0, Lkoy;->e:Landroid/view/ViewGroup;

    .line 52
    .line 53
    if-eqz v2, :cond_1

    .line 54
    .line 55
    invoke-virtual {v2}, Landroid/view/ViewGroup;->removeAllViews()V

    .line 56
    .line 57
    .line 58
    :cond_1
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 59
    .line 60
    .line 61
    iput-object v0, p0, Lkoy;->e:Landroid/view/ViewGroup;

    .line 62
    .line 63
    const/4 v1, 0x1

    .line 64
    goto :goto_0

    .line 65
    :cond_2
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    const v2, 0x7f0e05d1

    .line 70
    .line 71
    .line 72
    const/4 v3, 0x0

    .line 73
    invoke-virtual {v1, v2, v0, v3}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    iput-object v1, p0, Lkoy;->f:Landroid/view/View;

    .line 78
    .line 79
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 80
    .line 81
    .line 82
    iput-object v0, p0, Lkoy;->e:Landroid/view/ViewGroup;

    .line 83
    .line 84
    move v1, v3

    .line 85
    :goto_0
    const v2, 0x7f0b064e

    .line 86
    .line 87
    .line 88
    invoke-virtual {v0, v2}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    check-cast v2, Landroid/widget/ImageView;

    .line 93
    .line 94
    iput-object v2, p0, Lkoy;->j:Landroid/widget/ImageView;

    .line 95
    .line 96
    const v2, 0x7f0b03c6

    .line 97
    .line 98
    .line 99
    invoke-virtual {p2, v2}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    iput-object v2, p0, Lkoy;->k:Landroid/view/View;

    .line 104
    .line 105
    const v2, 0x7f0b03cc

    .line 106
    .line 107
    .line 108
    invoke-virtual {p2, v2}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 109
    .line 110
    .line 111
    move-result-object p2

    .line 112
    iput-object p2, p0, Lkoy;->l:Landroid/view/View;

    .line 113
    .line 114
    invoke-direct {p0}, Lkoy;->n()V

    .line 115
    .line 116
    .line 117
    const p2, 0x7f0b064d

    .line 118
    .line 119
    .line 120
    invoke-virtual {v0, p2}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 121
    .line 122
    .line 123
    move-result-object p2

    .line 124
    check-cast p2, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 125
    .line 126
    iput-object p2, p0, Lkoy;->g:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 127
    .line 128
    new-instance v0, Lkow;

    .line 129
    .line 130
    invoke-direct {v0, p0, p2, p1, p3}, Lkow;-><init>(Lkoy;Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;Landroid/content/Context;Ljava/lang/Runnable;)V

    .line 131
    .line 132
    .line 133
    iput-object v0, p0, Lkoy;->h:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

    .line 134
    .line 135
    invoke-virtual {p2}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 136
    .line 137
    .line 138
    move-result-object p1

    .line 139
    invoke-virtual {p1, v0}, Landroid/view/ViewTreeObserver;->addOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 140
    .line 141
    .line 142
    if-nez v1, :cond_3

    .line 143
    .line 144
    new-instance p1, Lvgw;

    .line 145
    .line 146
    new-instance p3, Lkwf;

    .line 147
    .line 148
    invoke-direct {p3}, Ljava/lang/Object;-><init>()V

    .line 149
    .line 150
    .line 151
    invoke-direct {p1, p2, p3, p0}, Lvgw;-><init>(Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;Lkwf;Lvgt;)V

    .line 152
    .line 153
    .line 154
    iput-object p1, p0, Lkoy;->i:Lvgw;

    .line 155
    .line 156
    new-instance p1, Lev;

    .line 157
    .line 158
    const/16 p3, 0xa

    .line 159
    .line 160
    invoke-direct {p1, p0, p3}, Lev;-><init>(Lkoy;I)V

    .line 161
    .line 162
    .line 163
    invoke-virtual {p2, p1}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 164
    .line 165
    .line 166
    :cond_3
    if-eqz p4, :cond_5

    .line 167
    .line 168
    iget-object p1, p0, Lkoy;->i:Lvgw;

    .line 169
    .line 170
    if-eqz p1, :cond_7

    .line 171
    .line 172
    iget-object p2, p0, Lkoy;->f:Landroid/view/View;

    .line 173
    .line 174
    if-eqz p2, :cond_4

    .line 175
    .line 176
    const/4 p3, 0x0

    .line 177
    invoke-virtual {p2, p3}, Landroid/view/View;->setAlpha(F)V

    .line 178
    .line 179
    .line 180
    :cond_4
    iget-object p0, p0, Lkoy;->f:Landroid/view/View;

    .line 181
    .line 182
    const/high16 p2, 0x3f800000    # 1.0f

    .line 183
    .line 184
    invoke-static {p0, p2}, Lkoy;->l(Landroid/view/View;F)V

    .line 185
    .line 186
    .line 187
    sget-object p0, Lvgu;->b:Lvgu;

    .line 188
    .line 189
    invoke-virtual {p1, p0}, Lvgw;->b(Lvgu;)V

    .line 190
    .line 191
    .line 192
    goto :goto_1

    .line 193
    :cond_5
    sget-object p1, Lkoy;->c:[F

    .line 194
    .line 195
    if-eqz p1, :cond_6

    .line 196
    .line 197
    invoke-virtual {p2, p1}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->r([F)V

    .line 198
    .line 199
    .line 200
    :cond_6
    iget-object p0, p0, Lkoy;->i:Lvgw;

    .line 201
    .line 202
    if-eqz p0, :cond_7

    .line 203
    .line 204
    sget-object p1, Lvgu;->b:Lvgu;

    .line 205
    .line 206
    invoke-virtual {p0, p1}, Lvgw;->b(Lvgu;)V

    .line 207
    .line 208
    .line 209
    :cond_7
    :goto_1
    return-void
.end method

.method public final synthetic g(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final h(I)V
    .locals 6

    .line 1
    iget-object v0, p0, Lkoy;->a:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    iget-object v1, p0, Lkoy;->d:Lkox;

    .line 6
    .line 7
    iget-wide v2, v1, Lkox;->d:J

    .line 8
    .line 9
    const-wide/16 v4, 0x1

    .line 10
    .line 11
    add-long/2addr v2, v4

    .line 12
    iput-wide v2, v1, Lkox;->d:J

    .line 13
    .line 14
    const/4 v0, 0x1

    .line 15
    if-nez p1, :cond_1

    .line 16
    .line 17
    iget p1, v1, Lkox;->b:I

    .line 18
    .line 19
    const/4 v4, 0x0

    .line 20
    if-eqz p1, :cond_0

    .line 21
    .line 22
    iput v4, v1, Lkox;->b:I

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    move p1, v4

    .line 26
    :cond_1
    iput p1, v1, Lkox;->b:I

    .line 27
    .line 28
    iget-object v4, v1, Lkox;->a:[I

    .line 29
    .line 30
    iget v5, v1, Lkox;->c:I

    .line 31
    .line 32
    aput p1, v4, v5

    .line 33
    .line 34
    add-int/2addr v5, v0

    .line 35
    and-int/lit8 v5, v5, 0x3

    .line 36
    .line 37
    iput v5, v1, Lkox;->c:I

    .line 38
    .line 39
    :goto_0
    new-instance v4, Lkpi;

    .line 40
    .line 41
    invoke-direct {v4, p0, v0}, Lkpi;-><init>(Ljava/lang/Object;I)V

    .line 42
    .line 43
    .line 44
    new-instance v0, Lun;

    .line 45
    .line 46
    const/4 v5, 0x3

    .line 47
    invoke-direct/range {v0 .. v5}, Lun;-><init>(Ljava/lang/Object;JLjava/lang/Object;I)V

    .line 48
    .line 49
    .line 50
    const-wide/16 v1, 0x1f4

    .line 51
    .line 52
    invoke-static {v0, v1, v2}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {p0}, Lkoy;->i()V

    .line 56
    .line 57
    .line 58
    :cond_2
    return-void
.end method

.method public final i()V
    .locals 4

    .line 1
    iget-object v0, p0, Lkoy;->a:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Lkoy;->d:Lkox;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    :goto_0
    const/4 v2, 0x4

    .line 9
    if-ge v1, v2, :cond_1

    .line 10
    .line 11
    iget-object v2, v0, Lkox;->a:[I

    .line 12
    .line 13
    aget v2, v2, v1

    .line 14
    .line 15
    const/16 v3, 0x46

    .line 16
    .line 17
    if-lt v2, v3, :cond_0

    .line 18
    .line 19
    sget-object v0, Lvgu;->c:Lvgu;

    .line 20
    .line 21
    goto :goto_1

    .line 22
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    sget-object v0, Lvgu;->b:Lvgu;

    .line 26
    .line 27
    :goto_1
    iget-object v1, p0, Lkoy;->i:Lvgw;

    .line 28
    .line 29
    if-eqz v1, :cond_2

    .line 30
    .line 31
    invoke-virtual {v1}, Lvgw;->a()Lvgu;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    if-eq v1, v0, :cond_2

    .line 36
    .line 37
    iget-object p0, p0, Lkoy;->i:Lvgw;

    .line 38
    .line 39
    invoke-virtual {p0, v0}, Lvgw;->b(Lvgu;)V

    .line 40
    .line 41
    .line 42
    :cond_2
    return-void
.end method

.method public final j()V
    .locals 5

    .line 1
    sget-object v0, Lkoy;->b:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x12c

    .line 10
    .line 11
    const-string v2, "MicRingAnimationHandler.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/universaldictation/ui/micanimation/MicRingAnimationHandler"

    .line 14
    .line 15
    const-string v4, "onGoneAnimationFinished"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "onGoneAnimationFinished [UD]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Lkoy;->a:Ljava/lang/Runnable;

    .line 29
    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    iput-object v1, p0, Lkoy;->a:Ljava/lang/Runnable;

    .line 34
    .line 35
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 36
    .line 37
    .line 38
    :cond_0
    return-void
.end method

.method public final k()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkoy;->g:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 2
    .line 3
    iget-object v1, p0, Lkoy;->h:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {v0, v1}, Landroid/view/ViewTreeObserver;->removeOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-object v0, p0, Lkoy;->h:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

    .line 18
    .line 19
    :cond_0
    return-void
.end method
