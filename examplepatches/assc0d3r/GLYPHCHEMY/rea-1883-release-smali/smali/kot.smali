.class public final Lkot;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkpk;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;


# instance fields
.field public c:Landroid/content/Context;

.field public d:Lkpl;

.field public e:Z

.field public f:Ljava/lang/String;

.field public g:Lwze;

.field public h:I

.field public i:Ljava/lang/Runnable;

.field public j:Ljava/lang/Runnable;

.field public k:Z

.field private l:Landroid/widget/TextView;

.field private m:Lkpq;

.field private n:Landroid/view/LayoutInflater;

.field private o:Landroid/view/View;

.field private p:Landroid/view/View;

.field private q:Z

.field private final r:Landroid/view/View$OnLayoutChangeListener;

.field private final s:Loki;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/universaldictation/ui/learningcenter/LearningCenterController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkot;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x7

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lkot;->b:Lj$/time/Duration;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Loki;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lkot;->p:Landroid/view/View;

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-boolean v0, p0, Lkot;->q:Z

    .line 9
    .line 10
    new-instance v0, Lmxz;

    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    invoke-direct {v0, p0, v1}, Lmxz;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lkot;->r:Landroid/view/View$OnLayoutChangeListener;

    .line 17
    .line 18
    iput-object p1, p0, Lkot;->s:Loki;

    .line 19
    .line 20
    return-void
.end method

.method private final l(Landroid/view/ViewGroup;Lkor;)Landroid/view/View;
    .locals 3

    .line 1
    iget-object v0, p0, Lkot;->n:Landroid/view/LayoutInflater;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_1

    .line 7
    :cond_0
    const/4 v1, 0x1

    .line 8
    iget-boolean v2, p0, Lkot;->q:Z

    .line 9
    .line 10
    if-eq v1, v2, :cond_1

    .line 11
    .line 12
    const v1, 0x7f0e0815

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_1
    const v1, 0x7f0e0816

    .line 17
    .line 18
    .line 19
    :goto_0
    const/4 v2, 0x0

    .line 20
    invoke-virtual {v0, v1, p1, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    const v0, 0x7f0b2a4a

    .line 25
    .line 26
    .line 27
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Landroid/widget/TextView;

    .line 32
    .line 33
    iget-object v1, p2, Lkor;->a:Ljava/lang/String;

    .line 34
    .line 35
    invoke-direct {p0, v0, v1}, Lkot;->p(Landroid/widget/TextView;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-object v1, p2, Lkor;->c:Landroid/view/View$OnClickListener;

    .line 39
    .line 40
    if-eqz v1, :cond_2

    .line 41
    .line 42
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 43
    .line 44
    .line 45
    :cond_2
    const v0, 0x7f0b2a4b

    .line 46
    .line 47
    .line 48
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    check-cast v0, Landroid/widget/TextView;

    .line 53
    .line 54
    iget-object p2, p2, Lkor;->b:Ljava/lang/String;

    .line 55
    .line 56
    invoke-direct {p0, v0, p2}, Lkot;->p(Landroid/widget/TextView;Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    move-object p0, p1

    .line 60
    :goto_1
    return-object p0
.end method

.method private final m()Landroid/view/View;
    .locals 1

    .line 1
    iget-object p0, p0, Lkot;->s:Loki;

    .line 2
    .line 3
    invoke-virtual {p0}, Loki;->A()Lpvz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Lqgi;->b:Lqgi;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method private static n()Landroid/widget/GridLayout$LayoutParams;
    .locals 4

    .line 1
    new-instance v0, Landroid/widget/GridLayout$LayoutParams;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/widget/GridLayout$LayoutParams;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Landroid/widget/GridLayout;->FILL:Landroid/widget/GridLayout$Alignment;

    .line 7
    .line 8
    const/high16 v2, 0x3f800000    # 1.0f

    .line 9
    .line 10
    const/high16 v3, -0x80000000

    .line 11
    .line 12
    invoke-static {v3, v1, v2}, Landroid/widget/GridLayout;->spec(ILandroid/widget/GridLayout$Alignment;F)Landroid/widget/GridLayout$Spec;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    iput-object v1, v0, Landroid/widget/GridLayout$LayoutParams;->columnSpec:Landroid/widget/GridLayout$Spec;

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    iput v1, v0, Landroid/widget/GridLayout$LayoutParams;->width:I

    .line 20
    .line 21
    return-object v0
.end method

.method private static o(Landroid/view/View;Z)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/view/View;->setSelected(Z)V

    .line 4
    .line 5
    .line 6
    :cond_0
    return-void
.end method

.method private final p(Landroid/widget/TextView;Ljava/lang/String;)V
    .locals 3

    .line 1
    iget-object p0, p0, Lkot;->m:Lkpq;

    .line 2
    .line 3
    if-eqz p0, :cond_2

    .line 4
    .line 5
    invoke-virtual {p0, p2}, Lkpq;->a(Ljava/lang/String;)Landroid/text/Spanned;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 10
    .line 11
    .line 12
    const/4 p2, 0x0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-interface {p0}, Landroid/text/Spanned;->length()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const-class v1, Landroid/text/style/ClickableSpan;

    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    invoke-interface {p0, v2, v0, v1}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, [Landroid/text/style/ClickableSpan;

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    move-object p0, p2

    .line 30
    :goto_0
    if-eqz p0, :cond_1

    .line 31
    .line 32
    array-length p0, p0

    .line 33
    if-lez p0, :cond_1

    .line 34
    .line 35
    invoke-static {}, Landroid/text/method/LinkMovementMethod;->getInstance()Landroid/text/method/MovementMethod;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setMovementMethod(Landroid/text/method/MovementMethod;)V

    .line 40
    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_1
    invoke-virtual {p1, p2}, Landroid/widget/TextView;->setMovementMethod(Landroid/text/method/MovementMethod;)V

    .line 44
    .line 45
    .line 46
    :cond_2
    :goto_1
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-boolean p0, p0, Lkot;->e:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const p0, 0x7f0e0818

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const p0, 0x7f0e0817

    .line 10
    .line 11
    .line 12
    :goto_0
    return p0
.end method

.method public final synthetic b()Lj$/util/Optional;
    .locals 0

    .line 1
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final c(Lkpl;Landroid/view/View;Landroid/content/Context;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    new-instance v3, Liec;

    .line 8
    .line 9
    const/16 v4, 0x11

    .line 10
    .line 11
    invoke-direct {v3, v4}, Liec;-><init>(I)V

    .line 12
    .line 13
    .line 14
    const-string v4, "voicetypingsettingslink"

    .line 15
    .line 16
    invoke-static {v4, v3}, Lwze;->k(Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    invoke-static {v2, v3}, Lkpq;->c(Landroid/content/Context;Lwze;)Lkpq;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    iput-object v3, v0, Lkot;->m:Lkpq;

    .line 25
    .line 26
    iput-object v1, v0, Lkot;->o:Landroid/view/View;

    .line 27
    .line 28
    iget-boolean v3, v0, Lkot;->e:Z

    .line 29
    .line 30
    const/4 v4, 0x1

    .line 31
    const/4 v5, 0x0

    .line 32
    if-eqz v3, :cond_0

    .line 33
    .line 34
    iput-boolean v5, v0, Lkot;->q:Z

    .line 35
    .line 36
    goto :goto_1

    .line 37
    :cond_0
    invoke-direct {v0}, Lkot;->m()Landroid/view/View;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    if-eqz v3, :cond_2

    .line 42
    .line 43
    invoke-virtual {v3}, Landroid/view/View;->getWidth()I

    .line 44
    .line 45
    .line 46
    move-result v6

    .line 47
    int-to-float v6, v6

    .line 48
    const/high16 v7, 0x442f0000    # 700.0f

    .line 49
    .line 50
    invoke-static {v2, v7, v4}, Lpjh;->aH(Landroid/content/Context;FI)F

    .line 51
    .line 52
    .line 53
    move-result v7

    .line 54
    cmpl-float v6, v6, v7

    .line 55
    .line 56
    if-ltz v6, :cond_1

    .line 57
    .line 58
    invoke-virtual {v3}, Landroid/view/View;->getHeight()I

    .line 59
    .line 60
    .line 61
    move-result v3

    .line 62
    int-to-float v3, v3

    .line 63
    const/high16 v6, 0x437a0000    # 250.0f

    .line 64
    .line 65
    invoke-static {v2, v6, v4}, Lpjh;->aH(Landroid/content/Context;FI)F

    .line 66
    .line 67
    .line 68
    move-result v6

    .line 69
    cmpl-float v3, v3, v6

    .line 70
    .line 71
    if-ltz v3, :cond_1

    .line 72
    .line 73
    move v3, v4

    .line 74
    goto :goto_0

    .line 75
    :cond_1
    move v3, v5

    .line 76
    :goto_0
    iput-boolean v3, v0, Lkot;->q:Z

    .line 77
    .line 78
    :cond_2
    :goto_1
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    iput-object v3, v0, Lkot;->n:Landroid/view/LayoutInflater;

    .line 83
    .line 84
    iget-boolean v6, v0, Lkot;->q:Z

    .line 85
    .line 86
    if-eq v4, v6, :cond_3

    .line 87
    .line 88
    const v6, 0x7f0e0811

    .line 89
    .line 90
    .line 91
    goto :goto_2

    .line 92
    :cond_3
    const v6, 0x7f0e0812

    .line 93
    .line 94
    .line 95
    :goto_2
    move-object v7, v1

    .line 96
    check-cast v7, Landroid/view/ViewGroup;

    .line 97
    .line 98
    invoke-virtual {v3, v6, v7, v4}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 99
    .line 100
    .line 101
    const v3, 0x7f0b2a49

    .line 102
    .line 103
    .line 104
    invoke-virtual {v1, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 105
    .line 106
    .line 107
    move-result-object v3

    .line 108
    new-instance v6, Lkhb;

    .line 109
    .line 110
    const/4 v7, 0x7

    .line 111
    invoke-direct {v6, v0, v7}, Lkhb;-><init>(Ljava/lang/Object;I)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {v3, v6}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 115
    .line 116
    .line 117
    sget-object v3, Lknv;->a:Lomh;

    .line 118
    .line 119
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v6

    .line 123
    check-cast v6, Ljava/lang/Boolean;

    .line 124
    .line 125
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 126
    .line 127
    .line 128
    move-result v6

    .line 129
    if-nez v6, :cond_4

    .line 130
    .line 131
    const v6, 0x7f0b2a4f

    .line 132
    .line 133
    .line 134
    invoke-virtual {v1, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 135
    .line 136
    .line 137
    move-result-object v6

    .line 138
    check-cast v6, Landroid/widget/TextView;

    .line 139
    .line 140
    iput-object v6, v0, Lkot;->l:Landroid/widget/TextView;

    .line 141
    .line 142
    invoke-virtual {v6, v5}, Landroid/widget/TextView;->setVisibility(I)V

    .line 143
    .line 144
    .line 145
    const v6, 0x7f0b2a58

    .line 146
    .line 147
    .line 148
    invoke-virtual {v1, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 149
    .line 150
    .line 151
    move-result-object v6

    .line 152
    check-cast v6, Landroid/widget/TextView;

    .line 153
    .line 154
    invoke-virtual {v6, v5}, Landroid/widget/TextView;->setVisibility(I)V

    .line 155
    .line 156
    .line 157
    const v8, 0x7f1416c3

    .line 158
    .line 159
    .line 160
    invoke-virtual {v2, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v8

    .line 164
    invoke-direct {v0, v6, v8}, Lkot;->p(Landroid/widget/TextView;Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    :cond_4
    const v6, 0x7f0b2a45

    .line 168
    .line 169
    .line 170
    invoke-virtual {v1, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 171
    .line 172
    .line 173
    move-result-object v1

    .line 174
    check-cast v1, Landroid/widget/TextView;

    .line 175
    .line 176
    const v6, 0x7f1416b9

    .line 177
    .line 178
    .line 179
    invoke-virtual {v2, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object v6

    .line 183
    invoke-direct {v0, v1, v6}, Lkot;->p(Landroid/widget/TextView;Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    iget-object v1, v0, Lkot;->l:Landroid/widget/TextView;

    .line 187
    .line 188
    if-eqz v1, :cond_5

    .line 189
    .line 190
    iget-object v6, v0, Lkot;->f:Ljava/lang/String;

    .line 191
    .line 192
    invoke-direct {v0, v1, v6}, Lkot;->p(Landroid/widget/TextView;Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    :cond_5
    iget-boolean v1, v0, Lkot;->q:Z

    .line 196
    .line 197
    iget-object v6, v0, Lkot;->n:Landroid/view/LayoutInflater;

    .line 198
    .line 199
    const-string v8, "LearningCenterController.java"

    .line 200
    .line 201
    const-string v9, "com/google/android/apps/inputmethod/libs/universaldictation/ui/learningcenter/LearningCenterController"

    .line 202
    .line 203
    if-eqz v1, :cond_8

    .line 204
    .line 205
    iget-object v1, v0, Lkot;->m:Lkpq;

    .line 206
    .line 207
    if-eqz v6, :cond_15

    .line 208
    .line 209
    if-eqz v1, :cond_15

    .line 210
    .line 211
    const v2, 0x7f0b2a46

    .line 212
    .line 213
    .line 214
    invoke-virtual {v0, v2}, Lkot;->f(I)Landroid/view/View;

    .line 215
    .line 216
    .line 217
    move-result-object v2

    .line 218
    check-cast v2, Landroid/widget/LinearLayout;

    .line 219
    .line 220
    if-nez v2, :cond_6

    .line 221
    .line 222
    sget-object v0, Lkot;->a:Lxhg;

    .line 223
    .line 224
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    check-cast v0, Lxhd;

    .line 229
    .line 230
    const-string v1, "applyContentsLargeDisplay"

    .line 231
    .line 232
    const/16 v2, 0x1cf

    .line 233
    .line 234
    invoke-interface {v0, v9, v1, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    check-cast v0, Lxhd;

    .line 239
    .line 240
    const-string v1, "applyContentsLargeDisplay: categories container is null [SDG] [UD]"

    .line 241
    .line 242
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    return-void

    .line 246
    :cond_6
    invoke-virtual {v2}, Landroid/widget/LinearLayout;->removeAllViews()V

    .line 247
    .line 248
    .line 249
    iget-object v3, v0, Lkot;->g:Lwze;

    .line 250
    .line 251
    invoke-virtual {v3}, Lwze;->js()Lxaf;

    .line 252
    .line 253
    .line 254
    move-result-object v3

    .line 255
    invoke-virtual {v3}, Lxaf;->k()Lxfo;

    .line 256
    .line 257
    .line 258
    move-result-object v3

    .line 259
    move v7, v5

    .line 260
    :goto_3
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 261
    .line 262
    .line 263
    move-result v8

    .line 264
    if-eqz v8, :cond_15

    .line 265
    .line 266
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v8

    .line 270
    check-cast v8, Ljava/util/Map$Entry;

    .line 271
    .line 272
    const v9, 0x7f0e0814

    .line 273
    .line 274
    .line 275
    invoke-virtual {v6, v9, v2, v5}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 276
    .line 277
    .line 278
    move-result-object v9

    .line 279
    check-cast v9, Lcom/google/android/material/button/MaterialButton;

    .line 280
    .line 281
    invoke-virtual {v2, v9}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 282
    .line 283
    .line 284
    invoke-interface {v8}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    move-result-object v10

    .line 288
    check-cast v10, Ljava/lang/String;

    .line 289
    .line 290
    invoke-virtual {v1, v10}, Lkpq;->a(Ljava/lang/String;)Landroid/text/Spanned;

    .line 291
    .line 292
    .line 293
    move-result-object v10

    .line 294
    invoke-virtual {v9, v10}, Lcom/google/android/material/button/MaterialButton;->setText(Ljava/lang/CharSequence;)V

    .line 295
    .line 296
    .line 297
    new-instance v10, Lgpg;

    .line 298
    .line 299
    const/16 v11, 0x8

    .line 300
    .line 301
    invoke-direct {v10, v0, v7, v8, v11}, Lgpg;-><init>(Lkot;ILjava/util/Map$Entry;I)V

    .line 302
    .line 303
    .line 304
    invoke-virtual {v9, v10}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 305
    .line 306
    .line 307
    if-nez v7, :cond_7

    .line 308
    .line 309
    invoke-interface {v8}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object v7

    .line 313
    check-cast v7, Lwyx;

    .line 314
    .line 315
    invoke-virtual {v0, v5, v7}, Lkot;->j(ILwyx;)V

    .line 316
    .line 317
    .line 318
    move v7, v5

    .line 319
    :cond_7
    add-int/2addr v7, v4

    .line 320
    goto :goto_3

    .line 321
    :cond_8
    if-eqz v6, :cond_c

    .line 322
    .line 323
    const v1, 0x7f0b2a4c

    .line 324
    .line 325
    .line 326
    invoke-virtual {v0, v1}, Lkot;->f(I)Landroid/view/View;

    .line 327
    .line 328
    .line 329
    move-result-object v1

    .line 330
    check-cast v1, Landroid/widget/LinearLayout;

    .line 331
    .line 332
    if-nez v1, :cond_9

    .line 333
    .line 334
    sget-object v1, Lkot;->a:Lxhg;

    .line 335
    .line 336
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 337
    .line 338
    .line 339
    move-result-object v1

    .line 340
    check-cast v1, Lxhd;

    .line 341
    .line 342
    const-string v4, "applyContentsDefaultDisplay"

    .line 343
    .line 344
    const/16 v6, 0x1af

    .line 345
    .line 346
    invoke-interface {v1, v9, v4, v6, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 347
    .line 348
    .line 349
    move-result-object v1

    .line 350
    check-cast v1, Lxhd;

    .line 351
    .line 352
    const-string v4, "applyContentsDefaultDisplay: container is null [SDG] [UD]"

    .line 353
    .line 354
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 355
    .line 356
    .line 357
    goto :goto_6

    .line 358
    :cond_9
    invoke-virtual {v1}, Landroid/widget/LinearLayout;->removeAllViews()V

    .line 359
    .line 360
    .line 361
    iget-object v4, v0, Lkot;->g:Lwze;

    .line 362
    .line 363
    invoke-virtual {v4}, Lwze;->js()Lxaf;

    .line 364
    .line 365
    .line 366
    move-result-object v4

    .line 367
    invoke-virtual {v4}, Lxaf;->k()Lxfo;

    .line 368
    .line 369
    .line 370
    move-result-object v4

    .line 371
    :goto_4
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 372
    .line 373
    .line 374
    move-result v10

    .line 375
    if-eqz v10, :cond_c

    .line 376
    .line 377
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    move-result-object v10

    .line 381
    check-cast v10, Ljava/util/Map$Entry;

    .line 382
    .line 383
    const v11, 0x7f0e0813

    .line 384
    .line 385
    .line 386
    invoke-virtual {v6, v11, v1, v5}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 387
    .line 388
    .line 389
    move-result-object v11

    .line 390
    check-cast v11, Landroid/view/ViewGroup;

    .line 391
    .line 392
    invoke-virtual {v1, v11}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 393
    .line 394
    .line 395
    const v12, 0x7f0b2a47

    .line 396
    .line 397
    .line 398
    invoke-virtual {v11, v12}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 399
    .line 400
    .line 401
    move-result-object v12

    .line 402
    check-cast v12, Landroid/widget/TextView;

    .line 403
    .line 404
    invoke-interface {v10}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 405
    .line 406
    .line 407
    move-result-object v13

    .line 408
    check-cast v13, Ljava/lang/String;

    .line 409
    .line 410
    invoke-direct {v0, v12, v13}, Lkot;->p(Landroid/widget/TextView;Ljava/lang/String;)V

    .line 411
    .line 412
    .line 413
    invoke-interface {v10}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 414
    .line 415
    .line 416
    move-result-object v10

    .line 417
    check-cast v10, Lwyx;

    .line 418
    .line 419
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 420
    .line 421
    .line 422
    move-result v12

    .line 423
    move v13, v5

    .line 424
    :goto_5
    if-ge v13, v12, :cond_b

    .line 425
    .line 426
    invoke-interface {v10, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 427
    .line 428
    .line 429
    move-result-object v14

    .line 430
    check-cast v14, Lkor;

    .line 431
    .line 432
    invoke-direct {v0, v11, v14}, Lkot;->l(Landroid/view/ViewGroup;Lkor;)Landroid/view/View;

    .line 433
    .line 434
    .line 435
    move-result-object v14

    .line 436
    if-eqz v14, :cond_a

    .line 437
    .line 438
    invoke-virtual {v11, v14}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 439
    .line 440
    .line 441
    :cond_a
    add-int/lit8 v13, v13, 0x1

    .line 442
    .line 443
    goto :goto_5

    .line 444
    :cond_b
    goto :goto_4

    .line 445
    :cond_c
    :goto_6
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 446
    .line 447
    .line 448
    move-result-object v1

    .line 449
    check-cast v1, Ljava/lang/Boolean;

    .line 450
    .line 451
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 452
    .line 453
    .line 454
    move-result v1

    .line 455
    if-eqz v1, :cond_15

    .line 456
    .line 457
    iget-object v1, v0, Lkot;->n:Landroid/view/LayoutInflater;

    .line 458
    .line 459
    iget-object v3, v0, Lkot;->m:Lkpq;

    .line 460
    .line 461
    const v4, 0x7f0b2a52

    .line 462
    .line 463
    .line 464
    if-eqz v1, :cond_12

    .line 465
    .line 466
    if-eqz v3, :cond_12

    .line 467
    .line 468
    const v6, 0x7f0b2a50

    .line 469
    .line 470
    .line 471
    invoke-virtual {v0, v6}, Lkot;->f(I)Landroid/view/View;

    .line 472
    .line 473
    .line 474
    move-result-object v6

    .line 475
    check-cast v6, Landroid/support/v7/widget/Toolbar;

    .line 476
    .line 477
    const-string v10, "applyTabs"

    .line 478
    .line 479
    if-nez v6, :cond_d

    .line 480
    .line 481
    sget-object v1, Lkot;->a:Lxhg;

    .line 482
    .line 483
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 484
    .line 485
    .line 486
    move-result-object v1

    .line 487
    check-cast v1, Lxhd;

    .line 488
    .line 489
    const/16 v3, 0x12e

    .line 490
    .line 491
    invoke-interface {v1, v9, v10, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 492
    .line 493
    .line 494
    move-result-object v1

    .line 495
    check-cast v1, Lxhd;

    .line 496
    .line 497
    const-string v3, "applyTabs: toolbar is null [SDG] [UD]"

    .line 498
    .line 499
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 500
    .line 501
    .line 502
    goto/16 :goto_a

    .line 503
    .line 504
    :cond_d
    invoke-virtual {v6, v5}, Landroid/support/v7/widget/Toolbar;->setVisibility(I)V

    .line 505
    .line 506
    .line 507
    invoke-virtual {v0, v4}, Lkot;->f(I)Landroid/view/View;

    .line 508
    .line 509
    .line 510
    move-result-object v6

    .line 511
    check-cast v6, Landroid/widget/LinearLayout;

    .line 512
    .line 513
    if-nez v6, :cond_e

    .line 514
    .line 515
    sget-object v1, Lkot;->a:Lxhg;

    .line 516
    .line 517
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 518
    .line 519
    .line 520
    move-result-object v1

    .line 521
    check-cast v1, Lxhd;

    .line 522
    .line 523
    const/16 v3, 0x135

    .line 524
    .line 525
    invoke-interface {v1, v9, v10, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 526
    .line 527
    .line 528
    move-result-object v1

    .line 529
    check-cast v1, Lxhd;

    .line 530
    .line 531
    const-string v3, "applyTabs: tabs is null [SDG] [UD]"

    .line 532
    .line 533
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 534
    .line 535
    .line 536
    goto/16 :goto_a

    .line 537
    .line 538
    :cond_e
    invoke-virtual {v6}, Landroid/widget/LinearLayout;->removeAllViews()V

    .line 539
    .line 540
    .line 541
    iget-object v10, v0, Lkot;->g:Lwze;

    .line 542
    .line 543
    invoke-virtual {v10}, Lwze;->f()Lxaf;

    .line 544
    .line 545
    .line 546
    move-result-object v10

    .line 547
    invoke-virtual {v10}, Lxaf;->k()Lxfo;

    .line 548
    .line 549
    .line 550
    move-result-object v10

    .line 551
    move v11, v5

    .line 552
    :goto_7
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 553
    .line 554
    .line 555
    move-result v12

    .line 556
    if-eqz v12, :cond_12

    .line 557
    .line 558
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 559
    .line 560
    .line 561
    move-result-object v12

    .line 562
    check-cast v12, Ljava/lang/String;

    .line 563
    .line 564
    const v13, 0x7f0e080f

    .line 565
    .line 566
    .line 567
    invoke-virtual {v1, v13, v6, v5}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 568
    .line 569
    .line 570
    move-result-object v13

    .line 571
    check-cast v13, Landroid/widget/TextView;

    .line 572
    .line 573
    invoke-virtual {v6, v13}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 574
    .line 575
    .line 576
    invoke-virtual {v3, v12}, Lkpq;->a(Ljava/lang/String;)Landroid/text/Spanned;

    .line 577
    .line 578
    .line 579
    move-result-object v14

    .line 580
    invoke-virtual {v13, v14}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 581
    .line 582
    .line 583
    add-int/lit8 v14, v11, 0x1

    .line 584
    .line 585
    new-instance v15, Lgpg;

    .line 586
    .line 587
    invoke-direct {v15, v0, v13, v11, v7}, Lgpg;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 588
    .line 589
    .line 590
    invoke-virtual {v13, v15}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 591
    .line 592
    .line 593
    const v11, 0x7f1406fa

    .line 594
    .line 595
    .line 596
    invoke-virtual {v2, v11}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 597
    .line 598
    .line 599
    move-result-object v11

    .line 600
    invoke-virtual {v12, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 601
    .line 602
    .line 603
    move-result v11

    .line 604
    if-eqz v11, :cond_11

    .line 605
    .line 606
    invoke-virtual {v13}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 607
    .line 608
    .line 609
    move-result-object v11

    .line 610
    instance-of v12, v11, Landroid/graphics/drawable/InsetDrawable;

    .line 611
    .line 612
    const/4 v15, 0x0

    .line 613
    if-eqz v12, :cond_f

    .line 614
    .line 615
    check-cast v11, Landroid/graphics/drawable/InsetDrawable;

    .line 616
    .line 617
    invoke-virtual {v11}, Landroid/graphics/drawable/InsetDrawable;->getDrawable()Landroid/graphics/drawable/Drawable;

    .line 618
    .line 619
    .line 620
    move-result-object v12

    .line 621
    if-eqz v12, :cond_f

    .line 622
    .line 623
    new-instance v15, Landroid/graphics/Rect;

    .line 624
    .line 625
    invoke-direct {v15}, Landroid/graphics/Rect;-><init>()V

    .line 626
    .line 627
    .line 628
    new-instance v5, Landroid/graphics/Rect;

    .line 629
    .line 630
    invoke-direct {v5}, Landroid/graphics/Rect;-><init>()V

    .line 631
    .line 632
    .line 633
    invoke-virtual {v11, v15}, Landroid/graphics/drawable/InsetDrawable;->getPadding(Landroid/graphics/Rect;)Z

    .line 634
    .line 635
    .line 636
    invoke-virtual {v12, v5}, Landroid/graphics/drawable/Drawable;->getPadding(Landroid/graphics/Rect;)Z

    .line 637
    .line 638
    .line 639
    new-instance v11, Landroid/graphics/Rect;

    .line 640
    .line 641
    iget v12, v15, Landroid/graphics/Rect;->left:I

    .line 642
    .line 643
    iget v7, v5, Landroid/graphics/Rect;->left:I

    .line 644
    .line 645
    sub-int/2addr v12, v7

    .line 646
    iget v7, v15, Landroid/graphics/Rect;->top:I

    .line 647
    .line 648
    iget v4, v5, Landroid/graphics/Rect;->top:I

    .line 649
    .line 650
    sub-int/2addr v7, v4

    .line 651
    iget v4, v15, Landroid/graphics/Rect;->right:I

    .line 652
    .line 653
    move-object/from16 v16, v1

    .line 654
    .line 655
    iget v1, v5, Landroid/graphics/Rect;->right:I

    .line 656
    .line 657
    sub-int/2addr v4, v1

    .line 658
    iget v1, v15, Landroid/graphics/Rect;->bottom:I

    .line 659
    .line 660
    iget v5, v5, Landroid/graphics/Rect;->bottom:I

    .line 661
    .line 662
    sub-int/2addr v1, v5

    .line 663
    invoke-direct {v11, v12, v7, v4, v1}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 664
    .line 665
    .line 666
    move-object v15, v11

    .line 667
    goto :goto_8

    .line 668
    :cond_f
    move-object/from16 v16, v1

    .line 669
    .line 670
    :goto_8
    if-nez v15, :cond_10

    .line 671
    .line 672
    sget-object v1, Lkot;->a:Lxhg;

    .line 673
    .line 674
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 675
    .line 676
    .line 677
    move-result-object v1

    .line 678
    check-cast v1, Lxhd;

    .line 679
    .line 680
    const-string v4, "applyGradientAnimation"

    .line 681
    .line 682
    const/16 v5, 0x164

    .line 683
    .line 684
    invoke-interface {v1, v9, v4, v5, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 685
    .line 686
    .line 687
    move-result-object v1

    .line 688
    check-cast v1, Lxhd;

    .line 689
    .line 690
    invoke-virtual {v13}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 691
    .line 692
    .line 693
    move-result-object v4

    .line 694
    const-string v5, "Unexpected drawable: %s"

    .line 695
    .line 696
    invoke-interface {v1, v5, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 697
    .line 698
    .line 699
    goto :goto_9

    .line 700
    :cond_10
    new-instance v1, Lkos;

    .line 701
    .line 702
    invoke-direct {v1, v0, v2, v13, v15}, Lkos;-><init>(Lkot;Landroid/content/Context;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 703
    .line 704
    .line 705
    invoke-virtual {v13, v1}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 706
    .line 707
    .line 708
    goto :goto_9

    .line 709
    :cond_11
    move-object/from16 v16, v1

    .line 710
    .line 711
    :goto_9
    move v11, v14

    .line 712
    move-object/from16 v1, v16

    .line 713
    .line 714
    const/4 v5, 0x0

    .line 715
    const/4 v7, 0x7

    .line 716
    goto/16 :goto_7

    .line 717
    .line 718
    :cond_12
    :goto_a
    iget v1, v0, Lkot;->h:I

    .line 719
    .line 720
    if-eqz v1, :cond_15

    .line 721
    .line 722
    invoke-virtual {v2, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 723
    .line 724
    .line 725
    move-result-object v1

    .line 726
    const v2, 0x7f0b2a52

    .line 727
    .line 728
    .line 729
    invoke-virtual {v0, v2}, Lkot;->f(I)Landroid/view/View;

    .line 730
    .line 731
    .line 732
    move-result-object v2

    .line 733
    check-cast v2, Landroid/widget/LinearLayout;

    .line 734
    .line 735
    if-eqz v2, :cond_14

    .line 736
    .line 737
    const/4 v5, 0x0

    .line 738
    :goto_b
    invoke-virtual {v2}, Landroid/widget/LinearLayout;->getChildCount()I

    .line 739
    .line 740
    .line 741
    move-result v3

    .line 742
    if-ge v5, v3, :cond_14

    .line 743
    .line 744
    invoke-virtual {v2, v5}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    .line 745
    .line 746
    .line 747
    move-result-object v3

    .line 748
    check-cast v3, Landroid/widget/TextView;

    .line 749
    .line 750
    if-eqz v3, :cond_13

    .line 751
    .line 752
    invoke-virtual {v3}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 753
    .line 754
    .line 755
    move-result-object v3

    .line 756
    invoke-interface {v3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 757
    .line 758
    .line 759
    move-result-object v3

    .line 760
    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 761
    .line 762
    .line 763
    move-result v3

    .line 764
    if-eqz v3, :cond_13

    .line 765
    .line 766
    invoke-virtual {v2, v5}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    .line 767
    .line 768
    .line 769
    move-result-object v1

    .line 770
    invoke-virtual {v0, v1, v5}, Lkot;->i(Landroid/view/View;I)V

    .line 771
    .line 772
    .line 773
    goto :goto_c

    .line 774
    :cond_13
    add-int/lit8 v5, v5, 0x1

    .line 775
    .line 776
    goto :goto_b

    .line 777
    :cond_14
    sget-object v0, Lkot;->a:Lxhg;

    .line 778
    .line 779
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 780
    .line 781
    .line 782
    move-result-object v0

    .line 783
    check-cast v0, Lxhd;

    .line 784
    .line 785
    const-string v2, "applyContents"

    .line 786
    .line 787
    const/16 v3, 0x11f

    .line 788
    .line 789
    invoke-interface {v0, v9, v2, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 790
    .line 791
    .line 792
    move-result-object v0

    .line 793
    check-cast v0, Lxhd;

    .line 794
    .line 795
    const-string v2, "focusCategory not found: %s [SDG] [UD]"

    .line 796
    .line 797
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 798
    .line 799
    .line 800
    :cond_15
    :goto_c
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lkot;->m()Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v1, p0, Lkot;->r:Landroid/view/View$OnLayoutChangeListener;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Lkot;->l:Landroid/widget/TextView;

    .line 14
    .line 15
    iput-object v0, p0, Lkot;->m:Lkpq;

    .line 16
    .line 17
    iput-object v0, p0, Lkot;->n:Landroid/view/LayoutInflater;

    .line 18
    .line 19
    iput-object v0, p0, Lkot;->o:Landroid/view/View;

    .line 20
    .line 21
    iput-object v0, p0, Lkot;->p:Landroid/view/View;

    .line 22
    .line 23
    iput-object v0, p0, Lkot;->i:Ljava/lang/Runnable;

    .line 24
    .line 25
    return-void
.end method

.method public final e()V
    .locals 3

    .line 1
    invoke-direct {p0}, Lkot;->m()Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v1, p0, Lkot;->r:Landroid/view/View$OnLayoutChangeListener;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    iget-object v0, p0, Lkot;->l:Landroid/widget/TextView;

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    const/16 v1, 0x40

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    invoke-virtual {v0, v1, v2}, Landroid/widget/TextView;->performAccessibilityAction(ILandroid/os/Bundle;)Z

    .line 20
    .line 21
    .line 22
    :cond_1
    iget-boolean v0, p0, Lkot;->k:Z

    .line 23
    .line 24
    const/4 v1, 0x1

    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    iget-boolean v0, p0, Lkot;->e:Z

    .line 28
    .line 29
    if-nez v0, :cond_2

    .line 30
    .line 31
    const/4 v1, 0x0

    .line 32
    :cond_2
    invoke-virtual {p0, v1}, Lkot;->k(Z)V

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Lkot;->i:Ljava/lang/Runnable;

    .line 36
    .line 37
    if-eqz p0, :cond_3

    .line 38
    .line 39
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 40
    .line 41
    .line 42
    :cond_3
    return-void
.end method

.method public final f(I)Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lkot;->o:Landroid/view/View;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-virtual {p0, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final g()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkot;->j:Ljava/lang/Runnable;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lkot;->j:Ljava/lang/Runnable;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lkot;->d:Lkpl;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    iput-object v1, p0, Lkot;->d:Lkpl;

    .line 16
    .line 17
    invoke-interface {v0}, Lkpl;->h()V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Lkot;->c:Landroid/content/Context;

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    const v1, 0x7f141697

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iget-object p0, p0, Lkot;->s:Loki;

    .line 32
    .line 33
    invoke-virtual {p0}, Loki;->dB()Lmrd;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-interface {p0, v0}, Lmrd;->g(Ljava/lang/CharSequence;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    return-void
.end method

.method public final h()V
    .locals 0

    .line 1
    iget-object p0, p0, Lkot;->d:Lkpl;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lkpl;->h()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final i(Landroid/view/View;I)V
    .locals 2

    .line 1
    const v0, 0x7f0b2a4c

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lkot;->f(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Landroid/widget/LinearLayout;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    sget-object p0, Lkot;->a:Lxhg;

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
    const/16 p1, 0x151

    .line 21
    .line 22
    const-string p2, "LearningCenterController.java"

    .line 23
    .line 24
    const-string v0, "com/google/android/apps/inputmethod/libs/universaldictation/ui/learningcenter/LearningCenterController"

    .line 25
    .line 26
    const-string v1, "showCategory"

    .line 27
    .line 28
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const-string p1, "showCategory: categories container is null [SDG] [UD]"

    .line 35
    .line 36
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    invoke-virtual {v0, p2}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    if-eqz p2, :cond_1

    .line 45
    .line 46
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-interface {v0, p2, p2}, Landroid/view/ViewParent;->requestChildFocus(Landroid/view/View;Landroid/view/View;)V

    .line 51
    .line 52
    .line 53
    iget-object p2, p0, Lkot;->p:Landroid/view/View;

    .line 54
    .line 55
    if-eq p1, p2, :cond_1

    .line 56
    .line 57
    const/4 v0, 0x0

    .line 58
    invoke-static {p2, v0}, Lkot;->o(Landroid/view/View;Z)V

    .line 59
    .line 60
    .line 61
    const/4 p2, 0x1

    .line 62
    invoke-static {p1, p2}, Lkot;->o(Landroid/view/View;Z)V

    .line 63
    .line 64
    .line 65
    :cond_1
    iput-object p1, p0, Lkot;->p:Landroid/view/View;

    .line 66
    .line 67
    :goto_0
    return-void
.end method

.method public final j(ILwyx;)V
    .locals 5

    .line 1
    const v0, 0x7f0b2a46

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lkot;->f(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Landroid/widget/LinearLayout;

    .line 9
    .line 10
    const v1, 0x7f0b2a4d

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, v1}, Lkot;->f(I)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Landroid/widget/GridLayout;

    .line 18
    .line 19
    const v2, 0x7f0b2a4e

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0, v2}, Lkot;->f(I)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Landroid/widget/ScrollView;

    .line 27
    .line 28
    if-eqz v0, :cond_2

    .line 29
    .line 30
    if-eqz v1, :cond_2

    .line 31
    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ltz p1, :cond_2

    .line 35
    .line 36
    invoke-virtual {v0}, Landroid/widget/LinearLayout;->getChildCount()I

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    if-ge p1, v3, :cond_2

    .line 41
    .line 42
    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    iget-object v0, p0, Lkot;->p:Landroid/view/View;

    .line 47
    .line 48
    if-eq p1, v0, :cond_2

    .line 49
    .line 50
    const/4 v3, 0x0

    .line 51
    invoke-static {v0, v3}, Lkot;->o(Landroid/view/View;Z)V

    .line 52
    .line 53
    .line 54
    const/4 v0, 0x1

    .line 55
    invoke-static {p1, v0}, Lkot;->o(Landroid/view/View;Z)V

    .line 56
    .line 57
    .line 58
    iput-object p1, p0, Lkot;->p:Landroid/view/View;

    .line 59
    .line 60
    invoke-virtual {v2, v3, v3}, Landroid/widget/ScrollView;->scrollTo(II)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v1}, Landroid/widget/GridLayout;->removeAllViews()V

    .line 64
    .line 65
    .line 66
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    :goto_0
    if-ge v3, p1, :cond_1

    .line 71
    .line 72
    invoke-interface {p2, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    check-cast v2, Lkor;

    .line 77
    .line 78
    invoke-direct {p0, v1, v2}, Lkot;->l(Landroid/view/ViewGroup;Lkor;)Landroid/view/View;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    if-eqz v2, :cond_0

    .line 83
    .line 84
    invoke-static {}, Lkot;->n()Landroid/widget/GridLayout$LayoutParams;

    .line 85
    .line 86
    .line 87
    move-result-object v4

    .line 88
    invoke-virtual {v1, v2, v4}, Landroid/widget/GridLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 89
    .line 90
    .line 91
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_1
    invoke-virtual {v1}, Landroid/widget/GridLayout;->getChildCount()I

    .line 95
    .line 96
    .line 97
    move-result p0

    .line 98
    if-ne p0, v0, :cond_2

    .line 99
    .line 100
    new-instance p0, Landroid/widget/FrameLayout;

    .line 101
    .line 102
    invoke-virtual {v1}, Landroid/widget/GridLayout;->getContext()Landroid/content/Context;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    invoke-direct {p0, p1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 107
    .line 108
    .line 109
    invoke-static {}, Lkot;->n()Landroid/widget/GridLayout$LayoutParams;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    invoke-virtual {v1, p0, p1}, Landroid/widget/GridLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 114
    .line 115
    .line 116
    :cond_2
    return-void
.end method

.method public final k(Z)V
    .locals 1

    .line 1
    const v0, 0x7f0b2a48

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lkot;->f(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    if-eqz p0, :cond_1

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    if-eq v0, p1, :cond_0

    .line 12
    .line 13
    const/16 p1, 0x8

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p1, 0x0

    .line 17
    :goto_0
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 18
    .line 19
    .line 20
    :cond_1
    return-void
.end method
