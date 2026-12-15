.class public final Lrmo;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final C:Lkwf;

.field public static final a:Lxhg;


# instance fields
.field private A:F

.field private B:Lqot;

.field private D:Lacjv;

.field public final b:Lrmn;

.field public final c:Lmvg;

.field public final d:Lacxs;

.field public e:Lrnr;

.field public f:Z

.field public g:Landroid/view/View;

.field public h:Landroid/view/View$OnLayoutChangeListener;

.field public i:Landroid/view/View$OnAttachStateChangeListener;

.field public j:I

.field public k:Z

.field public l:F

.field public m:F

.field public n:I

.field public o:I

.field public p:I

.field public q:Z

.field private final r:Lqhw;

.field private final s:Lacxs;

.field private final t:Lacxs;

.field private volatile u:Lrnm;

.field private v:F

.field private w:F

.field private x:I

.field private y:Ljava/lang/String;

.field private z:F


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkwf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lrmo;->C:Lkwf;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/supericon/impl/RemoteAccessPointHelper"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lrmo;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Lrmn;Lqhw;Lmvg;ILacxs;Lacxs;Lacxs;)V
    .locals 1

    .line 1
    const-string v0, "metrics"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "position"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lrmo;->b:Lrmn;

    .line 15
    .line 16
    iput-object p2, p0, Lrmo;->r:Lqhw;

    .line 17
    .line 18
    iput-object p3, p0, Lrmo;->c:Lmvg;

    .line 19
    .line 20
    iput-object p5, p0, Lrmo;->s:Lacxs;

    .line 21
    .line 22
    iput-object p6, p0, Lrmo;->t:Lacxs;

    .line 23
    .line 24
    iput-object p7, p0, Lrmo;->d:Lacxs;

    .line 25
    .line 26
    iput p4, p0, Lrmo;->j:I

    .line 27
    .line 28
    const/high16 p1, 0x3f800000    # 1.0f

    .line 29
    .line 30
    iput p1, p0, Lrmo;->w:F

    .line 31
    .line 32
    const/high16 p2, -0x1000000

    .line 33
    .line 34
    iput p2, p0, Lrmo;->x:I

    .line 35
    .line 36
    const-string p2, "google-sans-text-medium"

    .line 37
    .line 38
    iput-object p2, p0, Lrmo;->y:Ljava/lang/String;

    .line 39
    .line 40
    iput p1, p0, Lrmo;->l:F

    .line 41
    .line 42
    iput p1, p0, Lrmo;->m:F

    .line 43
    .line 44
    iput p1, p0, Lrmo;->z:F

    .line 45
    .line 46
    iput p1, p0, Lrmo;->A:F

    .line 47
    .line 48
    const/4 p1, 0x1

    .line 49
    iput p1, p0, Lrmo;->p:I

    .line 50
    .line 51
    return-void
.end method

.method public static final j(Landroid/view/View;I)V
    .locals 3

    .line 1
    sget-object v0, Lrme;->p:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const v1, 0x7f0b03c6

    .line 14
    .line 15
    .line 16
    if-nez v0, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    if-eqz p0, :cond_1

    .line 23
    .line 24
    const/16 p1, 0x8

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    const-string v2, "getContext(...)"

    .line 35
    .line 36
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    invoke-static {v0}, Lkwf;->I(Landroid/content/Context;)Landroid/content/res/ColorStateList;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    const-string v2, "iconColor"

    .line 44
    .line 45
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    shr-int/lit8 v0, v0, 0x18

    .line 53
    .line 54
    const/16 v2, 0xff

    .line 55
    .line 56
    and-int/2addr v0, v2

    .line 57
    if-ge v0, v2, :cond_1

    .line 58
    .line 59
    invoke-virtual {p0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    if-eqz p0, :cond_1

    .line 64
    .line 65
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 66
    .line 67
    .line 68
    :cond_1
    :goto_0
    return-void
.end method

.method private final k()V
    .locals 2

    .line 1
    iget v0, p0, Lrmo;->j:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    add-int/2addr v0, v1

    .line 5
    iput v0, p0, Lrmo;->j:I

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v1}, Lrmo;->b(Z)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lrmo;->b:Lrmn;

    .line 13
    .line 14
    invoke-interface {p0}, Lrmn;->j()V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method private final l()V
    .locals 3

    .line 1
    iget v0, p0, Lrmo;->j:I

    .line 2
    .line 3
    if-lez v0, :cond_0

    .line 4
    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    iput v0, p0, Lrmo;->j:I

    .line 8
    .line 9
    :cond_0
    if-nez v0, :cond_1

    .line 10
    .line 11
    iget-object v0, p0, Lrmo;->g:Landroid/view/View;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    iget-object v1, p0, Lrmo;->b:Lrmn;

    .line 16
    .line 17
    invoke-interface {v1}, Lrmn;->m()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    const/4 v2, 0x2

    .line 22
    if-ne v1, v2, :cond_1

    .line 23
    .line 24
    iget-object v1, p0, Lrmo;->c:Lmvg;

    .line 25
    .line 26
    invoke-virtual {p0, v1, v0}, Lrmo;->c(Lmvg;Landroid/view/View;)V

    .line 27
    .line 28
    .line 29
    :cond_1
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lrmo;->f()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lprt;

    .line 5
    .line 6
    const/4 v1, 0x4

    .line 7
    invoke-direct {v0, p0, v1}, Lprt;-><init>(Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lrmo;->h:Landroid/view/View$OnLayoutChangeListener;

    .line 11
    .line 12
    invoke-virtual {p1, v0}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 13
    .line 14
    .line 15
    const v0, 0x7f0b03c6

    .line 16
    .line 17
    .line 18
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    instance-of v1, v0, Lcom/google/android/libraries/inputmethod/widgets/NonLinearScaleImageView;

    .line 23
    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    new-instance v1, Lacjv;

    .line 27
    .line 28
    invoke-direct {v1, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    iput-object v1, p0, Lrmo;->D:Lacjv;

    .line 32
    .line 33
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/NonLinearScaleImageView;

    .line 34
    .line 35
    iput-object v1, v0, Lcom/google/android/libraries/inputmethod/widgets/NonLinearScaleImageView;->a:Lacjv;

    .line 36
    .line 37
    :cond_0
    iput-object p1, p0, Lrmo;->g:Landroid/view/View;

    .line 38
    .line 39
    return-void
.end method

.method public final b(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lrmo;->e:Lrnr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lrmo;->g()V

    .line 6
    .line 7
    .line 8
    iget-boolean v0, p0, Lrmo;->f:Z

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-boolean v0, p0, Lrmo;->f:Z

    .line 14
    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Lrmo;->b:Lrmn;

    .line 18
    .line 19
    invoke-interface {p0}, Lrmn;->n()V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final c(Lmvg;Landroid/view/View;)V
    .locals 9

    .line 1
    const-string v0, "holderPosition"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "view"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-boolean v0, p0, Lrmo;->k:Z

    .line 12
    .line 13
    if-nez v0, :cond_6

    .line 14
    .line 15
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 16
    .line 17
    const/16 v1, 0x23

    .line 18
    .line 19
    if-lt v0, v1, :cond_6

    .line 20
    .line 21
    iget-object v0, p0, Lrmo;->c:Lmvg;

    .line 22
    .line 23
    iget-object v1, p0, Lrmo;->b:Lrmn;

    .line 24
    .line 25
    invoke-interface {v1}, Lrmn;->a()Landroid/view/inputmethod/EditorInfo;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    const/4 v3, 0x0

    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    iget-object v2, v2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    move-object v2, v3

    .line 36
    :goto_0
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    invoke-virtual {v4}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    const-string v6, "getContext(...)"

    .line 49
    .line 50
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    invoke-static {v5}, Lrme;->d(Landroid/content/Context;)Z

    .line 54
    .line 55
    .line 56
    move-result v5

    .line 57
    if-eqz v5, :cond_5

    .line 58
    .line 59
    if-ne p1, v0, :cond_5

    .line 60
    .line 61
    sget-object v5, Lmvg;->b:Lmvg;

    .line 62
    .line 63
    if-ne p1, v5, :cond_1

    .line 64
    .line 65
    sget-object p1, Lrme;->o:Lomh;

    .line 66
    .line 67
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    check-cast p1, Ljava/lang/Boolean;

    .line 72
    .line 73
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 74
    .line 75
    .line 76
    move-result p1

    .line 77
    if-eqz p1, :cond_5

    .line 78
    .line 79
    const-string p1, "com.google.android.as.oss"

    .line 80
    .line 81
    invoke-static {v4, p1}, Lsle;->a(Landroid/content/Context;Ljava/lang/String;)J

    .line 82
    .line 83
    .line 84
    move-result-wide v4

    .line 85
    sget-object p1, Lrme;->g:Lomh;

    .line 86
    .line 87
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    check-cast p1, Ljava/lang/Number;

    .line 92
    .line 93
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 94
    .line 95
    .line 96
    move-result-wide v7

    .line 97
    cmp-long p1, v4, v7

    .line 98
    .line 99
    if-ltz p1, :cond_5

    .line 100
    .line 101
    :cond_1
    iget p1, p0, Lrmo;->j:I

    .line 102
    .line 103
    if-gtz p1, :cond_5

    .line 104
    .line 105
    if-eqz v2, :cond_2

    .line 106
    .line 107
    invoke-static {v2}, Lpjh;->bW(Ljava/lang/String;)Z

    .line 108
    .line 109
    .line 110
    move-result p1

    .line 111
    if-nez p1, :cond_2

    .line 112
    .line 113
    invoke-interface {v1}, Lrmn;->l()Z

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    if-eqz p1, :cond_5

    .line 118
    .line 119
    :cond_2
    invoke-interface {v1}, Lrmn;->m()I

    .line 120
    .line 121
    .line 122
    move-result p1

    .line 123
    const/4 v2, 0x2

    .line 124
    if-ne p1, v2, :cond_5

    .line 125
    .line 126
    sget-object p1, Lmvg;->f:Lmvg;

    .line 127
    .line 128
    if-ne v0, p1, :cond_3

    .line 129
    .line 130
    sget-object p1, Lrme;->b:Lomh;

    .line 131
    .line 132
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    check-cast p1, Ljava/lang/Boolean;

    .line 137
    .line 138
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 139
    .line 140
    .line 141
    move-result p1

    .line 142
    if-eqz p1, :cond_6

    .line 143
    .line 144
    :cond_3
    invoke-virtual {p0, p2}, Lrmo;->a(Landroid/view/View;)V

    .line 145
    .line 146
    .line 147
    invoke-virtual {p2}, Landroid/view/View;->getWidth()I

    .line 148
    .line 149
    .line 150
    move-result p1

    .line 151
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 152
    .line 153
    .line 154
    move-result v0

    .line 155
    invoke-virtual {p2}, Landroid/view/View;->isAttachedToWindow()Z

    .line 156
    .line 157
    .line 158
    move-result v1

    .line 159
    if-eqz v1, :cond_4

    .line 160
    .line 161
    if-lez p1, :cond_6

    .line 162
    .line 163
    if-lez v0, :cond_6

    .line 164
    .line 165
    invoke-virtual {p0, p2}, Lrmo;->h(Landroid/view/View;)V

    .line 166
    .line 167
    .line 168
    goto :goto_1

    .line 169
    :cond_4
    new-instance p1, Lev;

    .line 170
    .line 171
    const/16 v0, 0xe

    .line 172
    .line 173
    invoke-direct {p1, p0, v0}, Lev;-><init>(Ljava/lang/Object;I)V

    .line 174
    .line 175
    .line 176
    iput-object p1, p0, Lrmo;->i:Landroid/view/View$OnAttachStateChangeListener;

    .line 177
    .line 178
    invoke-virtual {p2, p1}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 179
    .line 180
    .line 181
    goto :goto_1

    .line 182
    :cond_5
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    invoke-static {p0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    invoke-static {p0}, Lrme;->d(Landroid/content/Context;)Z

    .line 190
    .line 191
    .line 192
    invoke-interface {v1}, Lrmn;->m()I

    .line 193
    .line 194
    .line 195
    move-result p0

    .line 196
    if-nez p0, :cond_6

    .line 197
    .line 198
    throw v3

    .line 199
    :cond_6
    :goto_1
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lrmo;->j:I

    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    invoke-virtual {p0, v0}, Lrmo;->b(Z)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lrmo;->f()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final e()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lrmo;->k:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Lrmo;->g()V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Lrmo;->f()V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Lrmo;->e:Lrnr;

    .line 12
    .line 13
    iput-object v0, p0, Lrmo;->B:Lqot;

    .line 14
    .line 15
    return-void
.end method

.method public final f()V
    .locals 3

    .line 1
    iget-object v0, p0, Lrmo;->h:Landroid/view/View$OnLayoutChangeListener;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lrmo;->g:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Lrmo;->h:Landroid/view/View$OnLayoutChangeListener;

    .line 14
    .line 15
    iget-object v1, p0, Lrmo;->i:Landroid/view/View$OnAttachStateChangeListener;

    .line 16
    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    iget-object v2, p0, Lrmo;->g:Landroid/view/View;

    .line 20
    .line 21
    if-eqz v2, :cond_1

    .line 22
    .line 23
    invoke-virtual {v2, v1}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 24
    .line 25
    .line 26
    :cond_1
    iput-object v0, p0, Lrmo;->i:Landroid/view/View$OnAttachStateChangeListener;

    .line 27
    .line 28
    iget-object v1, p0, Lrmo;->g:Landroid/view/View;

    .line 29
    .line 30
    if-eqz v1, :cond_2

    .line 31
    .line 32
    const v2, 0x7f0b03c6

    .line 33
    .line 34
    .line 35
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    goto :goto_0

    .line 40
    :cond_2
    move-object v1, v0

    .line 41
    :goto_0
    instance-of v2, v1, Lcom/google/android/libraries/inputmethod/widgets/NonLinearScaleImageView;

    .line 42
    .line 43
    if-eqz v2, :cond_3

    .line 44
    .line 45
    iget-object v2, p0, Lrmo;->D:Lacjv;

    .line 46
    .line 47
    if-eqz v2, :cond_3

    .line 48
    .line 49
    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/NonLinearScaleImageView;

    .line 50
    .line 51
    iput-object v0, v1, Lcom/google/android/libraries/inputmethod/widgets/NonLinearScaleImageView;->a:Lacjv;

    .line 52
    .line 53
    :cond_3
    iput-object v0, p0, Lrmo;->D:Lacjv;

    .line 54
    .line 55
    iput-object v0, p0, Lrmo;->g:Landroid/view/View;

    .line 56
    .line 57
    return-void
.end method

.method public final g()V
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x23

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lrmo;->e:Lrnr;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lrnr;->a()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final h(Landroid/view/View;)V
    .locals 35

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v7, p1

    .line 4
    .line 5
    iget-boolean v1, v0, Lrmo;->k:Z

    .line 6
    .line 7
    if-nez v1, :cond_17

    .line 8
    .line 9
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 10
    .line 11
    const/16 v2, 0x23

    .line 12
    .line 13
    if-lt v1, v2, :cond_17

    .line 14
    .line 15
    invoke-virtual {v7}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    const v3, 0x7f080605

    .line 20
    .line 21
    .line 22
    invoke-static {v1, v3}, Landroid/graphics/drawable/Icon;->createWithResource(Landroid/content/Context;I)Landroid/graphics/drawable/Icon;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    invoke-static {v1}, Lkwf;->I(Landroid/content/Context;)Landroid/content/res/ColorStateList;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    invoke-virtual {v3, v4}, Landroid/graphics/drawable/Icon;->setTintList(Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/Icon;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    const-string v3, "setTintList(...)"

    .line 38
    .line 39
    invoke-static {v4, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    iget-object v5, v0, Lrmo;->e:Lrnr;

    .line 43
    .line 44
    const/4 v6, 0x5

    .line 45
    if-nez v5, :cond_0

    .line 46
    .line 47
    iget-object v5, v0, Lrmo;->b:Lrmn;

    .line 48
    .line 49
    new-instance v8, Lrnr;

    .line 50
    .line 51
    invoke-interface {v5}, Lrmn;->b()Lqxf;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    new-instance v9, Lqda;

    .line 56
    .line 57
    invoke-direct {v9, v0, v6}, Lqda;-><init>(Ljava/lang/Object;I)V

    .line 58
    .line 59
    .line 60
    invoke-direct {v8, v5, v9}, Lrnr;-><init>(Lqxf;Lacxs;)V

    .line 61
    .line 62
    .line 63
    iput-object v8, v0, Lrmo;->e:Lrnr;

    .line 64
    .line 65
    move-object v5, v8

    .line 66
    :cond_0
    if-eqz v5, :cond_17

    .line 67
    .line 68
    const v8, 0x7f0b03c6

    .line 69
    .line 70
    .line 71
    invoke-virtual {v7, v8}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 72
    .line 73
    .line 74
    move-result-object v8

    .line 75
    if-eqz v8, :cond_1

    .line 76
    .line 77
    invoke-virtual {v8}, Landroid/view/View;->getScaleX()F

    .line 78
    .line 79
    .line 80
    move-result v9

    .line 81
    iput v9, v0, Lrmo;->l:F

    .line 82
    .line 83
    invoke-virtual {v8}, Landroid/view/View;->getScaleY()F

    .line 84
    .line 85
    .line 86
    move-result v8

    .line 87
    iput v8, v0, Lrmo;->m:F

    .line 88
    .line 89
    :cond_1
    invoke-virtual {v7}, Landroid/view/View;->getWidth()I

    .line 90
    .line 91
    .line 92
    move-result v8

    .line 93
    if-lez v8, :cond_2

    .line 94
    .line 95
    invoke-virtual {v7}, Landroid/view/View;->getHeight()I

    .line 96
    .line 97
    .line 98
    move-result v8

    .line 99
    if-lez v8, :cond_2

    .line 100
    .line 101
    invoke-virtual {v7}, Landroid/view/View;->getWidth()I

    .line 102
    .line 103
    .line 104
    move-result v8

    .line 105
    iput v8, v0, Lrmo;->n:I

    .line 106
    .line 107
    invoke-virtual {v7}, Landroid/view/View;->getHeight()I

    .line 108
    .line 109
    .line 110
    move-result v8

    .line 111
    iput v8, v0, Lrmo;->o:I

    .line 112
    .line 113
    :cond_2
    sget-object v8, Loum;->c:Lomh;

    .line 114
    .line 115
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v9

    .line 119
    check-cast v9, Ljava/lang/Number;

    .line 120
    .line 121
    invoke-virtual {v9}, Ljava/lang/Number;->longValue()J

    .line 122
    .line 123
    .line 124
    move-result-wide v9

    .line 125
    long-to-int v9, v9

    .line 126
    new-instance v10, Lrmk;

    .line 127
    .line 128
    const/4 v11, 0x0

    .line 129
    invoke-direct {v10, v9, v11}, Lrmk;-><init>(II)V

    .line 130
    .line 131
    .line 132
    iget-object v9, v0, Lrmo;->c:Lmvg;

    .line 133
    .line 134
    invoke-virtual {v9}, Lmvg;->ordinal()I

    .line 135
    .line 136
    .line 137
    move-result v12

    .line 138
    const/4 v13, 0x1

    .line 139
    if-eq v12, v13, :cond_3

    .line 140
    .line 141
    const v12, 0x7f040002

    .line 142
    .line 143
    .line 144
    invoke-static {v1, v12, v11}, Lslw;->g(Landroid/content/Context;II)I

    .line 145
    .line 146
    .line 147
    move-result v12

    .line 148
    goto :goto_0

    .line 149
    :cond_3
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 150
    .line 151
    .line 152
    move-result-object v12

    .line 153
    const v14, 0x7f070059

    .line 154
    .line 155
    .line 156
    invoke-virtual {v12, v14}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 157
    .line 158
    .line 159
    move-result v12

    .line 160
    :goto_0
    new-instance v14, Landroid/graphics/PointF;

    .line 161
    .line 162
    iget v15, v0, Lrmo;->l:F

    .line 163
    .line 164
    iget v2, v0, Lrmo;->m:F

    .line 165
    .line 166
    invoke-direct {v14, v15, v2}, Landroid/graphics/PointF;-><init>(FF)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {v7}, Landroid/view/View;->getWidth()I

    .line 170
    .line 171
    .line 172
    invoke-virtual {v7}, Landroid/view/View;->getHeight()I

    .line 173
    .line 174
    .line 175
    const v2, 0x7f14002f

    .line 176
    .line 177
    .line 178
    invoke-virtual {v1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object v2

    .line 182
    const-string v14, "getString(...)"

    .line 183
    .line 184
    invoke-static {v2, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 185
    .line 186
    .line 187
    iget-object v14, v0, Lrmo;->s:Lacxs;

    .line 188
    .line 189
    invoke-interface {v14, v1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object v14

    .line 193
    iget-object v15, v0, Lrmo;->t:Lacxs;

    .line 194
    .line 195
    invoke-interface {v15, v1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object v15

    .line 199
    sget-object v13, Lmvg;->b:Lmvg;

    .line 200
    .line 201
    if-ne v9, v13, :cond_4

    .line 202
    .line 203
    move v11, v6

    .line 204
    goto :goto_1

    .line 205
    :cond_4
    const/4 v11, 0x1

    .line 206
    :goto_1
    if-ne v11, v6, :cond_7

    .line 207
    .line 208
    const v6, 0x7f0b05e9

    .line 209
    .line 210
    .line 211
    invoke-virtual {v7, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 212
    .line 213
    .line 214
    move-result-object v6

    .line 215
    check-cast v6, Landroid/widget/TextView;

    .line 216
    .line 217
    if-eqz v6, :cond_7

    .line 218
    .line 219
    move-object/from16 v19, v4

    .line 220
    .line 221
    invoke-static {v1}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 222
    .line 223
    .line 224
    move-result-object v4

    .line 225
    move-object/from16 v20, v5

    .line 226
    .line 227
    const-string v5, ".label.access-point-item.v2"

    .line 228
    .line 229
    move-object/from16 v21, v6

    .line 230
    .line 231
    const/high16 v6, -0x1000000

    .line 232
    .line 233
    invoke-interface {v4, v5, v6}, Lnin;->e(Ljava/lang/String;I)Landroid/content/res/ColorStateList;

    .line 234
    .line 235
    .line 236
    move-result-object v4

    .line 237
    invoke-virtual {v4}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 238
    .line 239
    .line 240
    move-result v4

    .line 241
    iput v4, v0, Lrmo;->x:I

    .line 242
    .line 243
    invoke-virtual/range {v21 .. v21}, Landroid/widget/TextView;->getTextSize()F

    .line 244
    .line 245
    .line 246
    move-result v4

    .line 247
    iput v4, v0, Lrmo;->v:F

    .line 248
    .line 249
    invoke-virtual/range {v21 .. v21}, Landroid/widget/TextView;->getTextScaleX()F

    .line 250
    .line 251
    .line 252
    move-result v4

    .line 253
    iput v4, v0, Lrmo;->w:F

    .line 254
    .line 255
    invoke-virtual/range {v21 .. v21}, Landroid/widget/TextView;->getTypeface()Landroid/graphics/Typeface;

    .line 256
    .line 257
    .line 258
    move-result-object v4

    .line 259
    if-eqz v4, :cond_5

    .line 260
    .line 261
    invoke-static {v4}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Typeface;)Ljava/lang/String;

    .line 262
    .line 263
    .line 264
    move-result-object v4

    .line 265
    if-nez v4, :cond_6

    .line 266
    .line 267
    :cond_5
    const-string v4, "google-sans-text-medium"

    .line 268
    .line 269
    :cond_6
    iput-object v4, v0, Lrmo;->y:Ljava/lang/String;

    .line 270
    .line 271
    goto :goto_2

    .line 272
    :cond_7
    move-object/from16 v19, v4

    .line 273
    .line 274
    move-object/from16 v20, v5

    .line 275
    .line 276
    :goto_2
    if-ne v9, v13, :cond_9

    .line 277
    .line 278
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 279
    .line 280
    .line 281
    move-result-object v5

    .line 282
    invoke-virtual {v5}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 283
    .line 284
    .line 285
    move-result-object v5

    .line 286
    iget v5, v5, Landroid/util/DisplayMetrics;->density:F

    .line 287
    .line 288
    const/high16 v6, 0x41c00000    # 24.0f

    .line 289
    .line 290
    mul-float/2addr v5, v6

    .line 291
    const v6, 0x7f0b0083

    .line 292
    .line 293
    .line 294
    invoke-virtual {v7, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 295
    .line 296
    .line 297
    move-result-object v6

    .line 298
    if-eqz v6, :cond_8

    .line 299
    .line 300
    invoke-virtual {v6}, Landroid/view/View;->getScaleX()F

    .line 301
    .line 302
    .line 303
    move-result v4

    .line 304
    iput v4, v0, Lrmo;->z:F

    .line 305
    .line 306
    invoke-virtual {v6}, Landroid/view/View;->getScaleY()F

    .line 307
    .line 308
    .line 309
    move-result v4

    .line 310
    iput v4, v0, Lrmo;->A:F

    .line 311
    .line 312
    :cond_8
    float-to-int v4, v5

    .line 313
    new-instance v5, Lactp;

    .line 314
    .line 315
    const v6, 0x7f080428

    .line 316
    .line 317
    .line 318
    invoke-static {v1, v6}, Landroid/graphics/drawable/Icon;->createWithResource(Landroid/content/Context;I)Landroid/graphics/drawable/Icon;

    .line 319
    .line 320
    .line 321
    move-result-object v6

    .line 322
    move-object/from16 v22, v8

    .line 323
    .line 324
    invoke-static {v1}, Lkwf;->I(Landroid/content/Context;)Landroid/content/res/ColorStateList;

    .line 325
    .line 326
    .line 327
    move-result-object v8

    .line 328
    invoke-virtual {v6, v8}, Landroid/graphics/drawable/Icon;->setTintList(Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/Icon;

    .line 329
    .line 330
    .line 331
    move-result-object v6

    .line 332
    new-instance v8, Landroid/util/Size;

    .line 333
    .line 334
    invoke-direct {v8, v4, v4}, Landroid/util/Size;-><init>(II)V

    .line 335
    .line 336
    .line 337
    new-instance v4, Landroid/graphics/PointF;

    .line 338
    .line 339
    move-object/from16 v23, v10

    .line 340
    .line 341
    iget v10, v0, Lrmo;->z:F

    .line 342
    .line 343
    move/from16 v24, v11

    .line 344
    .line 345
    iget v11, v0, Lrmo;->A:F

    .line 346
    .line 347
    invoke-direct {v4, v10, v11}, Landroid/graphics/PointF;-><init>(FF)V

    .line 348
    .line 349
    .line 350
    invoke-direct {v5, v6, v8, v4}, Lactp;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 351
    .line 352
    .line 353
    goto :goto_3

    .line 354
    :cond_9
    move-object/from16 v22, v8

    .line 355
    .line 356
    move-object/from16 v23, v10

    .line 357
    .line 358
    move/from16 v24, v11

    .line 359
    .line 360
    new-instance v5, Lactp;

    .line 361
    .line 362
    const/4 v4, 0x0

    .line 363
    invoke-direct {v5, v4, v4, v4}, Lactp;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 364
    .line 365
    .line 366
    :goto_3
    iget-object v4, v5, Lactp;->a:Ljava/lang/Object;

    .line 367
    .line 368
    check-cast v4, Landroid/graphics/drawable/Icon;

    .line 369
    .line 370
    iget-object v6, v5, Lactp;->b:Ljava/lang/Object;

    .line 371
    .line 372
    move-object/from16 v25, v6

    .line 373
    .line 374
    check-cast v25, Landroid/util/Size;

    .line 375
    .line 376
    iget-object v5, v5, Lactp;->c:Ljava/lang/Object;

    .line 377
    .line 378
    move-object/from16 v26, v5

    .line 379
    .line 380
    check-cast v26, Landroid/graphics/PointF;

    .line 381
    .line 382
    new-instance v5, Lrml;

    .line 383
    .line 384
    const/4 v6, 0x0

    .line 385
    invoke-direct {v5, v0, v1, v6}, Lrml;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 386
    .line 387
    .line 388
    const v8, 0x7f04009e

    .line 389
    .line 390
    .line 391
    invoke-static {v1, v8, v6}, Lslw;->g(Landroid/content/Context;II)I

    .line 392
    .line 393
    .line 394
    move-result v10

    .line 395
    const v11, 0x7f0402da

    .line 396
    .line 397
    .line 398
    invoke-static {v1, v11, v6}, Lslw;->g(Landroid/content/Context;II)I

    .line 399
    .line 400
    .line 401
    move-result v11

    .line 402
    add-int/2addr v10, v11

    .line 403
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 404
    .line 405
    .line 406
    move-result-object v6

    .line 407
    const v11, 0x7f070939

    .line 408
    .line 409
    .line 410
    invoke-virtual {v6, v11}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 411
    .line 412
    .line 413
    move-result v6

    .line 414
    add-int/2addr v10, v6

    .line 415
    new-instance v6, Landroid/util/Size;

    .line 416
    .line 417
    sget-object v11, Lmvg;->f:Lmvg;

    .line 418
    .line 419
    if-eq v9, v11, :cond_a

    .line 420
    .line 421
    invoke-virtual {v7}, Landroid/view/View;->getWidth()I

    .line 422
    .line 423
    .line 424
    move-result v10

    .line 425
    :cond_a
    invoke-virtual {v7}, Landroid/view/View;->getHeight()I

    .line 426
    .line 427
    .line 428
    move-result v8

    .line 429
    invoke-direct {v6, v10, v8}, Landroid/util/Size;-><init>(II)V

    .line 430
    .line 431
    .line 432
    iget-object v8, v0, Lrmo;->r:Lqhw;

    .line 433
    .line 434
    move/from16 v10, v24

    .line 435
    .line 436
    move-object/from16 v24, v4

    .line 437
    .line 438
    move-object/from16 v4, v19

    .line 439
    .line 440
    move-object/from16 v19, v5

    .line 441
    .line 442
    new-instance v5, Landroid/util/Size;

    .line 443
    .line 444
    invoke-direct {v5, v12, v12}, Landroid/util/Size;-><init>(II)V

    .line 445
    .line 446
    .line 447
    move-object v12, v8

    .line 448
    move-object v8, v6

    .line 449
    new-instance v6, Landroid/graphics/PointF;

    .line 450
    .line 451
    move-object/from16 v28, v4

    .line 452
    .line 453
    iget v4, v0, Lrmo;->l:F

    .line 454
    .line 455
    move-object/from16 v29, v5

    .line 456
    .line 457
    iget v5, v0, Lrmo;->m:F

    .line 458
    .line 459
    invoke-direct {v6, v4, v5}, Landroid/graphics/PointF;-><init>(FF)V

    .line 460
    .line 461
    .line 462
    const-string v4, "keyboardContext"

    .line 463
    .line 464
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 465
    .line 466
    .line 467
    const-string v5, "holderPosition"

    .line 468
    .line 469
    invoke-static {v9, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 470
    .line 471
    .line 472
    move-object/from16 v30, v6

    .line 473
    .line 474
    invoke-static {v9}, Lkwf;->J(Lmvg;)Ljava/lang/String;

    .line 475
    .line 476
    .line 477
    move-result-object v6

    .line 478
    invoke-static {v1, v6}, Lpjh;->bS(Landroid/content/Context;Ljava/lang/String;)Landroid/content/res/ColorStateList;

    .line 479
    .line 480
    .line 481
    move-result-object v6

    .line 482
    move-object/from16 v31, v8

    .line 483
    .line 484
    if-eq v9, v13, :cond_b

    .line 485
    .line 486
    sget-object v8, Lmvg;->c:Lmvg;

    .line 487
    .line 488
    if-eq v9, v8, :cond_b

    .line 489
    .line 490
    const/4 v8, 0x1

    .line 491
    invoke-virtual {v6, v8}, Landroid/content/res/ColorStateList;->withAlpha(I)Landroid/content/res/ColorStateList;

    .line 492
    .line 493
    .line 494
    move-result-object v6

    .line 495
    invoke-static {v6}, Lacyo;->c(Ljava/lang/Object;)V

    .line 496
    .line 497
    .line 498
    :cond_b
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 499
    .line 500
    .line 501
    invoke-static {v9, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 502
    .line 503
    .line 504
    const v8, 0x7f080346

    .line 505
    .line 506
    .line 507
    invoke-static {v1, v8}, Landroid/graphics/drawable/Icon;->createWithResource(Landroid/content/Context;I)Landroid/graphics/drawable/Icon;

    .line 508
    .line 509
    .line 510
    move-result-object v8

    .line 511
    invoke-virtual {v8, v6}, Landroid/graphics/drawable/Icon;->setTintList(Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/Icon;

    .line 512
    .line 513
    .line 514
    move-result-object v6

    .line 515
    invoke-static {v6, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 516
    .line 517
    .line 518
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 519
    .line 520
    const/16 v8, 0x23

    .line 521
    .line 522
    if-lt v3, v8, :cond_c

    .line 523
    .line 524
    invoke-static {}, Ley$$ExternalSyntheticApiModelOutline0;->m$1()Landroid/graphics/BlendMode;

    .line 525
    .line 526
    .line 527
    move-result-object v3

    .line 528
    invoke-static {v6, v3}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/drawable/Icon;Landroid/graphics/BlendMode;)Landroid/graphics/drawable/Icon;

    .line 529
    .line 530
    .line 531
    move-result-object v6

    .line 532
    invoke-static {v6}, Lacyo;->c(Ljava/lang/Object;)V

    .line 533
    .line 534
    .line 535
    :cond_c
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 536
    .line 537
    .line 538
    invoke-static {v9, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 539
    .line 540
    .line 541
    invoke-static {v9}, Lkwf;->J(Lmvg;)Ljava/lang/String;

    .line 542
    .line 543
    .line 544
    move-result-object v3

    .line 545
    invoke-static {v1, v3}, Lpjh;->bR(Landroid/content/Context;Ljava/lang/String;)Landroid/content/res/ColorStateList;

    .line 546
    .line 547
    .line 548
    move-result-object v3

    .line 549
    invoke-virtual {v3}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 550
    .line 551
    .line 552
    move-result v3

    .line 553
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 554
    .line 555
    .line 556
    invoke-static {v9, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 557
    .line 558
    .line 559
    const-string v8, "holderView"

    .line 560
    .line 561
    invoke-static {v7, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 562
    .line 563
    .line 564
    sget-object v8, Lmvg;->c:Lmvg;

    .line 565
    .line 566
    const/16 v16, -0x1

    .line 567
    .line 568
    move/from16 v32, v3

    .line 569
    .line 570
    if-eq v9, v8, :cond_f

    .line 571
    .line 572
    if-ne v9, v11, :cond_d

    .line 573
    .line 574
    move-object/from16 v34, v6

    .line 575
    .line 576
    const v3, 0x7f04009e

    .line 577
    .line 578
    .line 579
    const/4 v6, 0x0

    .line 580
    goto :goto_4

    .line 581
    :cond_d
    sget-object v3, Lmvg;->a:Lmvg;

    .line 582
    .line 583
    if-ne v9, v3, :cond_e

    .line 584
    .line 585
    invoke-virtual {v7}, Landroid/view/View;->getWidth()I

    .line 586
    .line 587
    .line 588
    move-result v3

    .line 589
    move/from16 v33, v3

    .line 590
    .line 591
    const v3, 0x7f040005

    .line 592
    .line 593
    .line 594
    move-object/from16 v34, v6

    .line 595
    .line 596
    const/4 v6, 0x0

    .line 597
    invoke-static {v1, v3, v6}, Lslw;->g(Landroid/content/Context;II)I

    .line 598
    .line 599
    .line 600
    move-result v3

    .line 601
    const/16 v17, 0x1

    .line 602
    .line 603
    shl-int/lit8 v3, v3, 0x1

    .line 604
    .line 605
    sub-int v3, v33, v3

    .line 606
    .line 607
    goto :goto_5

    .line 608
    :cond_e
    move-object/from16 v34, v6

    .line 609
    .line 610
    move/from16 v3, v16

    .line 611
    .line 612
    goto :goto_5

    .line 613
    :cond_f
    move-object/from16 v34, v6

    .line 614
    .line 615
    const/4 v6, 0x0

    .line 616
    const v3, 0x7f04009e

    .line 617
    .line 618
    .line 619
    :goto_4
    invoke-static {v1, v3, v6}, Lslw;->g(Landroid/content/Context;II)I

    .line 620
    .line 621
    .line 622
    move-result v33

    .line 623
    move/from16 v3, v33

    .line 624
    .line 625
    :goto_5
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 626
    .line 627
    .line 628
    invoke-static {v9, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 629
    .line 630
    .line 631
    if-eq v9, v8, :cond_14

    .line 632
    .line 633
    if-eq v9, v11, :cond_14

    .line 634
    .line 635
    sget-object v4, Lmvg;->a:Lmvg;

    .line 636
    .line 637
    if-ne v9, v4, :cond_13

    .line 638
    .line 639
    iget-object v4, v0, Lrmo;->B:Lqot;

    .line 640
    .line 641
    if-nez v4, :cond_10

    .line 642
    .line 643
    invoke-static {v1}, Lqou;->b(Landroid/content/Context;)Lqot;

    .line 644
    .line 645
    .line 646
    move-result-object v4

    .line 647
    iput-object v4, v0, Lrmo;->B:Lqot;

    .line 648
    .line 649
    :cond_10
    new-instance v4, Landroid/util/TypedValue;

    .line 650
    .line 651
    invoke-direct {v4}, Landroid/util/TypedValue;-><init>()V

    .line 652
    .line 653
    .line 654
    invoke-virtual {v1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 655
    .line 656
    .line 657
    move-result-object v5

    .line 658
    const v6, 0x7f040004

    .line 659
    .line 660
    .line 661
    const/4 v8, 0x1

    .line 662
    invoke-virtual {v5, v6, v4, v8}, Landroid/content/res/Resources$Theme;->resolveAttribute(ILandroid/util/TypedValue;Z)Z

    .line 663
    .line 664
    .line 665
    move-result v5

    .line 666
    if-eqz v5, :cond_11

    .line 667
    .line 668
    iget v4, v4, Landroid/util/TypedValue;->data:I

    .line 669
    .line 670
    invoke-static {v4}, Landroid/util/TypedValue;->complexToFloat(I)F

    .line 671
    .line 672
    .line 673
    move-result v4

    .line 674
    float-to-int v6, v4

    .line 675
    goto :goto_6

    .line 676
    :cond_11
    const/4 v6, 0x0

    .line 677
    :goto_6
    iget-object v4, v0, Lrmo;->B:Lqot;

    .line 678
    .line 679
    int-to-float v5, v6

    .line 680
    if-eqz v4, :cond_12

    .line 681
    .line 682
    invoke-virtual {v4, v5}, Lqot;->b(F)F

    .line 683
    .line 684
    .line 685
    move-result v5

    .line 686
    :cond_12
    const/4 v8, 0x1

    .line 687
    invoke-static {v1, v5, v8}, Lpjh;->aH(Landroid/content/Context;FI)F

    .line 688
    .line 689
    .line 690
    move-result v4

    .line 691
    float-to-int v4, v4

    .line 692
    move/from16 v16, v4

    .line 693
    .line 694
    :cond_13
    const/4 v6, 0x0

    .line 695
    goto :goto_7

    .line 696
    :cond_14
    const v4, 0x7f04009e

    .line 697
    .line 698
    .line 699
    const/4 v6, 0x0

    .line 700
    invoke-static {v1, v4, v6}, Lslw;->g(Landroid/content/Context;II)I

    .line 701
    .line 702
    .line 703
    move-result v16

    .line 704
    :goto_7
    new-instance v4, Lrmh;

    .line 705
    .line 706
    invoke-direct {v4, v7, v6}, Lrmh;-><init>(Ljava/lang/Object;I)V

    .line 707
    .line 708
    .line 709
    new-instance v5, Lrmm;

    .line 710
    .line 711
    invoke-direct {v5, v0, v7, v1, v6}, Lrmm;-><init>(Lrmo;Landroid/view/View;Landroid/content/Context;I)V

    .line 712
    .line 713
    .line 714
    new-instance v6, Lrml;

    .line 715
    .line 716
    const/4 v8, 0x1

    .line 717
    invoke-direct {v6, v0, v1, v8}, Lrml;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 718
    .line 719
    .line 720
    const/16 v8, 0x20

    .line 721
    .line 722
    check-cast v14, Ljava/lang/String;

    .line 723
    .line 724
    invoke-static {v2, v8, v14}, La;->ct(Ljava/lang/String;BLjava/lang/String;)Ljava/lang/String;

    .line 725
    .line 726
    .line 727
    move-result-object v2

    .line 728
    if-eq v9, v13, :cond_15

    .line 729
    .line 730
    const/4 v15, 0x0

    .line 731
    :cond_15
    iget v11, v0, Lrmo;->x:I

    .line 732
    .line 733
    iget v14, v0, Lrmo;->v:F

    .line 734
    .line 735
    move-object v8, v15

    .line 736
    iget v15, v0, Lrmo;->w:F

    .line 737
    .line 738
    iget-object v13, v0, Lrmo;->y:Ljava/lang/String;

    .line 739
    .line 740
    invoke-interface/range {v22 .. v22}, Lomh;->g()Ljava/lang/Object;

    .line 741
    .line 742
    .line 743
    move-result-object v9

    .line 744
    check-cast v9, Ljava/lang/Number;

    .line 745
    .line 746
    move-object/from16 v18, v2

    .line 747
    .line 748
    move/from16 v17, v3

    .line 749
    .line 750
    invoke-virtual {v9}, Ljava/lang/Number;->longValue()J

    .line 751
    .line 752
    .line 753
    move-result-wide v2

    .line 754
    long-to-int v2, v2

    .line 755
    iget-object v3, v0, Lrmo;->b:Lrmn;

    .line 756
    .line 757
    invoke-interface {v3}, Lrmn;->a()Landroid/view/inputmethod/EditorInfo;

    .line 758
    .line 759
    .line 760
    move-result-object v3

    .line 761
    if-eqz v3, :cond_16

    .line 762
    .line 763
    iget-object v3, v3, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 764
    .line 765
    move-object/from16 v22, v4

    .line 766
    .line 767
    move-object/from16 v4, v28

    .line 768
    .line 769
    move/from16 v28, v17

    .line 770
    .line 771
    move-object/from16 v17, v5

    .line 772
    .line 773
    move-object/from16 v5, v29

    .line 774
    .line 775
    move/from16 v29, v16

    .line 776
    .line 777
    move-object/from16 v16, v18

    .line 778
    .line 779
    move-object/from16 v18, v6

    .line 780
    .line 781
    move-object/from16 v6, v30

    .line 782
    .line 783
    move-object/from16 v30, v3

    .line 784
    .line 785
    goto :goto_8

    .line 786
    :cond_16
    move-object/from16 v22, v4

    .line 787
    .line 788
    move-object/from16 v4, v28

    .line 789
    .line 790
    move/from16 v28, v17

    .line 791
    .line 792
    move-object/from16 v17, v5

    .line 793
    .line 794
    move-object/from16 v5, v29

    .line 795
    .line 796
    move/from16 v29, v16

    .line 797
    .line 798
    move-object/from16 v16, v18

    .line 799
    .line 800
    move-object/from16 v18, v6

    .line 801
    .line 802
    move-object/from16 v6, v30

    .line 803
    .line 804
    const/16 v30, 0x0

    .line 805
    .line 806
    :goto_8
    new-instance v3, Lrml;

    .line 807
    .line 808
    const/4 v9, 0x2

    .line 809
    invoke-direct {v3, v0, v7, v9}, Lrml;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 810
    .line 811
    .line 812
    new-instance v9, Lqm;

    .line 813
    .line 814
    move/from16 v27, v2

    .line 815
    .line 816
    const/16 v2, 0x12

    .line 817
    .line 818
    move-object/from16 v33, v3

    .line 819
    .line 820
    const/4 v3, 0x0

    .line 821
    invoke-direct {v9, v0, v1, v2, v3}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 822
    .line 823
    .line 824
    move-object v0, v8

    .line 825
    check-cast v0, Ljava/lang/String;

    .line 826
    .line 827
    move-object/from16 v8, v31

    .line 828
    .line 829
    const/high16 v31, 0x10000

    .line 830
    .line 831
    move-object v2, v1

    .line 832
    move v1, v10

    .line 833
    move-object v3, v12

    .line 834
    move/from16 v12, v32

    .line 835
    .line 836
    move-object/from16 v21, v33

    .line 837
    .line 838
    move-object v10, v0

    .line 839
    move-object/from16 v0, v20

    .line 840
    .line 841
    move-object/from16 v20, v23

    .line 842
    .line 843
    move-object/from16 v23, v9

    .line 844
    .line 845
    move-object/from16 v9, v34

    .line 846
    .line 847
    invoke-static/range {v0 .. v31}, Lrnr;->c(Lrnr;ILandroid/content/Context;Lqhw;Landroid/graphics/drawable/Icon;Landroid/util/Size;Landroid/graphics/PointF;Landroid/view/View;Landroid/util/Size;Landroid/graphics/drawable/Icon;Ljava/lang/String;IILjava/lang/String;FFLjava/lang/String;Lacxw;Lacxs;Lacxs;Lacxs;Lacxs;Lacxx;Lacxh;Landroid/graphics/drawable/Icon;Landroid/util/Size;Landroid/graphics/PointF;IIILjava/lang/String;I)V

    .line 848
    .line 849
    .line 850
    :cond_17
    return-void
.end method

.method public final i(Lojj;)V
    .locals 1

    .line 1
    const-string v0, "event"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    iget p1, p1, Lqey;->c:I

    .line 13
    .line 14
    sparse-switch p1, :sswitch_data_0

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :sswitch_0
    invoke-direct {p0}, Lrmo;->k()V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :sswitch_1
    invoke-direct {p0}, Lrmo;->l()V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :sswitch_2
    invoke-direct {p0}, Lrmo;->k()V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :sswitch_3
    invoke-direct {p0}, Lrmo;->l()V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :sswitch_4
    invoke-direct {p0}, Lrmo;->k()V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :sswitch_5
    invoke-direct {p0}, Lrmo;->l()V

    .line 39
    .line 40
    .line 41
    :cond_0
    :goto_0
    return-void

    .line 42
    nop

    .line 43
    :sswitch_data_0
    .sparse-switch
        -0x9c4d -> :sswitch_5
        -0x9c4c -> :sswitch_4
        -0x9c49 -> :sswitch_3
        -0x9c48 -> :sswitch_2
        -0x2802 -> :sswitch_1
        -0x2801 -> :sswitch_0
    .end sparse-switch
.end method
