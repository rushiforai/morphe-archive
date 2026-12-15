.class public final Lgol;
.super Ldtk;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:I

.field private final c:I

.field private final d:I

.field private final e:I

.field private final f:I

.field private final g:Z

.field private final h:Ljava/lang/Runnable;

.field private final i:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/errorcard/ErrorCard"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgol;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(IIIIIZLjava/lang/Runnable;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lgol;->b:I

    .line 5
    .line 6
    iput p2, p0, Lgol;->c:I

    .line 7
    .line 8
    iput p3, p0, Lgol;->d:I

    .line 9
    .line 10
    iput p4, p0, Lgol;->e:I

    .line 11
    .line 12
    iput p5, p0, Lgol;->f:I

    .line 13
    .line 14
    iput-boolean p6, p0, Lgol;->g:Z

    .line 15
    .line 16
    iput-object p7, p0, Lgol;->h:Ljava/lang/Runnable;

    .line 17
    .line 18
    iput p8, p0, Lgol;->i:I

    .line 19
    .line 20
    return-void
.end method

.method public static a()Lgok;
    .locals 2

    .line 1
    new-instance v0, Lgok;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {v0, v1}, Lgok;->i(I)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lgok;->h(I)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lgok;->g(I)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lgok;->e(I)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, v1}, Lgok;->d(I)V

    .line 20
    .line 21
    .line 22
    const/4 v1, 0x1

    .line 23
    invoke-virtual {v0, v1}, Lgok;->c(Z)V

    .line 24
    .line 25
    .line 26
    return-object v0
.end method

.method private static s(Landroid/content/res/Resources;Lgol;)Ljava/lang/String;
    .locals 1

    .line 1
    iget p1, p1, Lgol;->b:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p1, v0, :cond_1

    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    if-eq p1, v0, :cond_0

    .line 8
    .line 9
    const p1, 0x7f140129

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const p1, 0x7f14080b

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    const p1, 0x7f140830

    .line 18
    .line 19
    .line 20
    :goto_0
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lgol;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lgol;

    .line 7
    .line 8
    iget-boolean v0, p0, Lgol;->g:Z

    .line 9
    .line 10
    iget-boolean v2, p1, Lgol;->g:Z

    .line 11
    .line 12
    if-ne v0, v2, :cond_0

    .line 13
    .line 14
    iget v0, p0, Lgol;->b:I

    .line 15
    .line 16
    iget v2, p1, Lgol;->b:I

    .line 17
    .line 18
    if-ne v0, v2, :cond_0

    .line 19
    .line 20
    iget v0, p0, Lgol;->c:I

    .line 21
    .line 22
    iget v2, p1, Lgol;->c:I

    .line 23
    .line 24
    if-ne v0, v2, :cond_0

    .line 25
    .line 26
    iget v0, p0, Lgol;->d:I

    .line 27
    .line 28
    iget v2, p1, Lgol;->d:I

    .line 29
    .line 30
    if-ne v0, v2, :cond_0

    .line 31
    .line 32
    iget v0, p0, Lgol;->e:I

    .line 33
    .line 34
    iget v2, p1, Lgol;->e:I

    .line 35
    .line 36
    if-ne v0, v2, :cond_0

    .line 37
    .line 38
    iget v0, p0, Lgol;->f:I

    .line 39
    .line 40
    iget v2, p1, Lgol;->f:I

    .line 41
    .line 42
    if-ne v0, v2, :cond_0

    .line 43
    .line 44
    iget v0, p0, Lgol;->i:I

    .line 45
    .line 46
    iget v2, p1, Lgol;->i:I

    .line 47
    .line 48
    if-ne v0, v2, :cond_0

    .line 49
    .line 50
    iget-object p0, p0, Lgol;->h:Ljava/lang/Runnable;

    .line 51
    .line 52
    iget-object p1, p1, Lgol;->h:Ljava/lang/Runnable;

    .line 53
    .line 54
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    if-eqz p0, :cond_0

    .line 59
    .line 60
    const/4 v1, 0x1

    .line 61
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-boolean v0, p0, Lgol;->g:Z

    .line 2
    .line 3
    invoke-static {v0}, La;->i(Z)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget v1, p0, Lgol;->b:I

    .line 10
    .line 11
    add-int/2addr v0, v1

    .line 12
    mul-int/lit8 v0, v0, 0x1f

    .line 13
    .line 14
    iget v1, p0, Lgol;->c:I

    .line 15
    .line 16
    add-int/2addr v0, v1

    .line 17
    mul-int/lit8 v0, v0, 0x1f

    .line 18
    .line 19
    iget v1, p0, Lgol;->d:I

    .line 20
    .line 21
    add-int/2addr v0, v1

    .line 22
    mul-int/lit8 v0, v0, 0x1f

    .line 23
    .line 24
    iget v1, p0, Lgol;->e:I

    .line 25
    .line 26
    add-int/2addr v0, v1

    .line 27
    mul-int/lit8 v0, v0, 0x1f

    .line 28
    .line 29
    iget v1, p0, Lgol;->f:I

    .line 30
    .line 31
    add-int/2addr v0, v1

    .line 32
    mul-int/lit8 v0, v0, 0x1f

    .line 33
    .line 34
    iget-object v1, p0, Lgol;->h:Ljava/lang/Runnable;

    .line 35
    .line 36
    iget p0, p0, Lgol;->i:I

    .line 37
    .line 38
    add-int/2addr v0, p0

    .line 39
    mul-int/lit8 v0, v0, 0x1f

    .line 40
    .line 41
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    add-int/2addr v0, p0

    .line 46
    return v0
.end method

.method public final r(Landroid/content/Context;Landroid/view/ViewGroup;Lmrd;)V
    .locals 7

    .line 1
    invoke-virtual {p2}, Landroid/view/ViewGroup;->removeAllViews()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lgol;->a:Lxhg;

    .line 5
    .line 6
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Lxhd;

    .line 11
    .line 12
    const/16 v1, 0x4f

    .line 13
    .line 14
    const-string v2, "ErrorCard.java"

    .line 15
    .line 16
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/errorcard/ErrorCard"

    .line 17
    .line 18
    const-string v4, "inflate"

    .line 19
    .line 20
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Lxhd;

    .line 25
    .line 26
    const-string v1, "Error encountered: %d"

    .line 27
    .line 28
    iget v2, p0, Lgol;->b:I

    .line 29
    .line 30
    invoke-interface {v0, v1, v2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 31
    .line 32
    .line 33
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    iget v1, p0, Lgol;->c:I

    .line 38
    .line 39
    const/4 v2, 0x1

    .line 40
    invoke-virtual {v0, v1, p2, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Landroid/view/ViewGroup;

    .line 45
    .line 46
    instance-of v1, p2, Landroidx/core/widget/NestedScrollView;

    .line 47
    .line 48
    const/4 v3, 0x0

    .line 49
    if-nez v1, :cond_0

    .line 50
    .line 51
    instance-of v1, p2, Landroid/widget/ScrollView;

    .line 52
    .line 53
    if-eqz v1, :cond_2

    .line 54
    .line 55
    :cond_0
    invoke-virtual {p2, v3}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    if-eqz v1, :cond_1

    .line 60
    .line 61
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    instance-of v4, v1, Landroid/widget/FrameLayout$LayoutParams;

    .line 66
    .line 67
    if-eqz v4, :cond_1

    .line 68
    .line 69
    check-cast v1, Landroid/widget/FrameLayout$LayoutParams;

    .line 70
    .line 71
    iget v4, v1, Landroid/widget/FrameLayout$LayoutParams;->gravity:I

    .line 72
    .line 73
    and-int/lit8 v4, v4, -0x71

    .line 74
    .line 75
    or-int/lit8 v4, v4, 0x30

    .line 76
    .line 77
    iput v4, v1, Landroid/widget/FrameLayout$LayoutParams;->gravity:I

    .line 78
    .line 79
    :cond_1
    invoke-virtual {p2, v3, v3}, Landroid/view/ViewGroup;->scrollTo(II)V

    .line 80
    .line 81
    .line 82
    :cond_2
    const v1, 0x7f0b029a

    .line 83
    .line 84
    .line 85
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    check-cast v1, Landroid/widget/ImageView;

    .line 90
    .line 91
    if-eqz v1, :cond_3

    .line 92
    .line 93
    iget v4, p0, Lgol;->d:I

    .line 94
    .line 95
    if-eqz v4, :cond_3

    .line 96
    .line 97
    invoke-virtual {v1, v4}, Landroid/widget/ImageView;->setImageResource(I)V

    .line 98
    .line 99
    .line 100
    :cond_3
    const v1, 0x7f0b029b

    .line 101
    .line 102
    .line 103
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    check-cast v0, Landroid/widget/TextView;

    .line 108
    .line 109
    if-eqz v0, :cond_4

    .line 110
    .line 111
    iget v1, p0, Lgol;->e:I

    .line 112
    .line 113
    if-eqz v1, :cond_4

    .line 114
    .line 115
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    invoke-static {v0, v1}, Ltrw;->B(Landroid/widget/TextView;Ljava/lang/CharSequence;)V

    .line 120
    .line 121
    .line 122
    :cond_4
    const v0, 0x7f0b0298

    .line 123
    .line 124
    .line 125
    invoke-virtual {p2, v0}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    check-cast v0, Lcom/google/android/material/button/MaterialButton;

    .line 130
    .line 131
    if-eqz v0, :cond_7

    .line 132
    .line 133
    iget v1, p0, Lgol;->f:I

    .line 134
    .line 135
    if-eqz v1, :cond_5

    .line 136
    .line 137
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    invoke-static {v0, v1}, Ltrw;->B(Landroid/widget/TextView;Ljava/lang/CharSequence;)V

    .line 142
    .line 143
    .line 144
    :cond_5
    iget-object v1, p0, Lgol;->h:Ljava/lang/Runnable;

    .line 145
    .line 146
    if-eqz v1, :cond_6

    .line 147
    .line 148
    invoke-virtual {v0, v3}, Lcom/google/android/material/button/MaterialButton;->setVisibility(I)V

    .line 149
    .line 150
    .line 151
    new-instance v4, Lokr;

    .line 152
    .line 153
    new-instance v5, Lghs;

    .line 154
    .line 155
    const/4 v6, 0x2

    .line 156
    invoke-direct {v5, v1, v6}, Lghs;-><init>(Ljava/lang/Object;I)V

    .line 157
    .line 158
    .line 159
    invoke-direct {v4, v5, v6}, Lokr;-><init>(Ljava/lang/Object;I)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v0, v4}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 163
    .line 164
    .line 165
    :cond_6
    iget v1, p0, Lgol;->i:I

    .line 166
    .line 167
    if-eqz v1, :cond_7

    .line 168
    .line 169
    invoke-virtual {p1, v1}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 170
    .line 171
    .line 172
    move-result-object v1

    .line 173
    invoke-virtual {v0, v1}, Lcom/google/android/material/button/MaterialButton;->o(Landroid/graphics/drawable/Drawable;)V

    .line 174
    .line 175
    .line 176
    :cond_7
    iget-boolean v0, p0, Lgol;->g:Z

    .line 177
    .line 178
    if-eqz v0, :cond_a

    .line 179
    .line 180
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    sget-boolean v1, Lmqs;->a:Z

    .line 185
    .line 186
    if-eqz v1, :cond_9

    .line 187
    .line 188
    invoke-virtual {p2, v2}, Landroid/view/ViewGroup;->setAccessibilityLiveRegion(I)V

    .line 189
    .line 190
    .line 191
    iget v1, p0, Lgol;->e:I

    .line 192
    .line 193
    if-eqz v1, :cond_8

    .line 194
    .line 195
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    invoke-interface {p3, p0}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    invoke-virtual {p2, p0}, Landroid/view/ViewGroup;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 204
    .line 205
    .line 206
    goto :goto_0

    .line 207
    :cond_8
    invoke-static {v0, p0}, Lgol;->s(Landroid/content/res/Resources;Lgol;)Ljava/lang/String;

    .line 208
    .line 209
    .line 210
    move-result-object p0

    .line 211
    invoke-interface {p3, p0}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    invoke-virtual {p2, p0}, Landroid/view/ViewGroup;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 216
    .line 217
    .line 218
    goto :goto_0

    .line 219
    :cond_9
    invoke-static {v0, p0}, Lgol;->s(Landroid/content/res/Resources;Lgol;)Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object p1

    .line 223
    new-array p2, v2, [Ljava/lang/Object;

    .line 224
    .line 225
    aput-object p1, p2, v3

    .line 226
    .line 227
    const p1, 0x7f140388

    .line 228
    .line 229
    .line 230
    invoke-virtual {v0, p1, p2}, Landroid/content/res/Resources;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object p1

    .line 234
    invoke-interface {p3, p1}, Lmrd;->x(Ljava/lang/CharSequence;)V

    .line 235
    .line 236
    .line 237
    iget p0, p0, Lgol;->e:I

    .line 238
    .line 239
    if-eqz p0, :cond_a

    .line 240
    .line 241
    invoke-interface {p3, p0}, Lmrd;->a(I)Lycb;

    .line 242
    .line 243
    .line 244
    :cond_a
    :goto_0
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    iget v0, p0, Lgol;->b:I

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0x8

    .line 8
    .line 9
    new-array v1, v1, [Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    aput-object v0, v1, v2

    .line 13
    .line 14
    iget v0, p0, Lgol;->c:I

    .line 15
    .line 16
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    const/4 v3, 0x1

    .line 21
    aput-object v0, v1, v3

    .line 22
    .line 23
    iget v0, p0, Lgol;->d:I

    .line 24
    .line 25
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    const/4 v3, 0x2

    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    iget v0, p0, Lgol;->e:I

    .line 33
    .line 34
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    const/4 v3, 0x3

    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    iget v0, p0, Lgol;->f:I

    .line 42
    .line 43
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    const/4 v3, 0x4

    .line 48
    aput-object v0, v1, v3

    .line 49
    .line 50
    iget-boolean v0, p0, Lgol;->g:Z

    .line 51
    .line 52
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    const/4 v3, 0x5

    .line 57
    aput-object v0, v1, v3

    .line 58
    .line 59
    iget-object v0, p0, Lgol;->h:Ljava/lang/Runnable;

    .line 60
    .line 61
    iget p0, p0, Lgol;->i:I

    .line 62
    .line 63
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    const/4 v3, 0x6

    .line 68
    aput-object v0, v1, v3

    .line 69
    .line 70
    const/4 v0, 0x7

    .line 71
    aput-object p0, v1, v0

    .line 72
    .line 73
    const-string p0, "cardType;layout;icon;errorMessage;buttonMessage;announceOnInflate;onClickAction;buttonIcon"

    .line 74
    .line 75
    const-string v0, ";"

    .line 76
    .line 77
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    new-instance v0, Ljava/lang/StringBuilder;

    .line 82
    .line 83
    const-string v3, "gol["

    .line 84
    .line 85
    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    :goto_0
    array-length v3, p0

    .line 89
    if-ge v2, v3, :cond_1

    .line 90
    .line 91
    aget-object v4, p0, v2

    .line 92
    .line 93
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 94
    .line 95
    .line 96
    const/16 v4, 0x3d

    .line 97
    .line 98
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    aget-object v4, v1, v2

    .line 102
    .line 103
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    add-int/lit8 v3, v3, -0x1

    .line 107
    .line 108
    if-eq v2, v3, :cond_0

    .line 109
    .line 110
    const-string v3, ", "

    .line 111
    .line 112
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 116
    .line 117
    goto :goto_0

    .line 118
    :cond_1
    const/16 p0, 0x5d

    .line 119
    .line 120
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    return-object p0
.end method
