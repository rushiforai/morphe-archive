.class public Lfqp;
.super Lhkh;
.source "PG"


# static fields
.field protected static final a:Landroid/text/style/CharacterStyle;


# instance fields
.field protected b:Landroid/text/SpannableStringBuilder;

.field public c:I

.field private final g:Landroid/text/style/CharacterStyle;

.field private final h:Landroid/text/style/CharacterStyle;

.field private final i:Landroid/text/style/CharacterStyle;

.field private final j:Landroid/text/style/CharacterStyle;

.field private k:Landroid/text/style/CharacterStyle;

.field private l:I

.field private m:I

.field private n:Z

.field private o:I

.field private p:I

.field private q:Z

.field private r:I

.field private s:Lhlj;

.field private final t:Z

.field private final u:Ljava/util/List;

.field private v:Laave;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Landroid/text/style/UnderlineSpan;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/text/style/UnderlineSpan;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lfqp;->a:Landroid/text/style/CharacterStyle;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Z)V
    .locals 3

    .line 1
    invoke-direct {p0}, Lhkh;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/text/style/UnderlineSpan;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/text/style/UnderlineSpan;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfqp;->g:Landroid/text/style/CharacterStyle;

    .line 10
    .line 11
    const/16 v0, 0x1a

    .line 12
    .line 13
    iput v0, p0, Lfqp;->o:I

    .line 14
    .line 15
    iput v0, p0, Lfqp;->p:I

    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    iput-boolean v0, p0, Lfqp;->q:Z

    .line 19
    .line 20
    const/4 v0, -0x1

    .line 21
    iput v0, p0, Lfqp;->r:I

    .line 22
    .line 23
    iput v0, p0, Lfqp;->c:I

    .line 24
    .line 25
    sget-object v0, Lhlj;->a:Lhlj;

    .line 26
    .line 27
    iput-object v0, p0, Lfqp;->s:Lhlj;

    .line 28
    .line 29
    new-instance v0, Ljava/util/LinkedList;

    .line 30
    .line 31
    invoke-direct {v0}, Ljava/util/LinkedList;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lfqp;->u:Ljava/util/List;

    .line 35
    .line 36
    const-string v0, "layout_inflater"

    .line 37
    .line 38
    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Landroid/view/LayoutInflater;

    .line 43
    .line 44
    const v1, 0x7f0e0119

    .line 45
    .line 46
    .line 47
    const/4 v2, 0x0

    .line 48
    invoke-virtual {v0, v1, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    const v1, 0x7f0b0124

    .line 53
    .line 54
    .line 55
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    check-cast v0, Landroid/widget/TextView;

    .line 60
    .line 61
    new-instance v1, Landroid/text/style/ForegroundColorSpan;

    .line 62
    .line 63
    invoke-virtual {v0}, Landroid/widget/TextView;->getCurrentTextColor()I

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    invoke-direct {v1, v0}, Landroid/text/style/ForegroundColorSpan;-><init>(I)V

    .line 68
    .line 69
    .line 70
    iput-object v1, p0, Lfqp;->h:Landroid/text/style/CharacterStyle;

    .line 71
    .line 72
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    new-instance v0, Landroid/text/style/BackgroundColorSpan;

    .line 77
    .line 78
    const v1, 0x7f0605e3

    .line 79
    .line 80
    .line 81
    invoke-virtual {p1, v1}, Landroid/content/res/Resources;->getColor(I)I

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    invoke-direct {v0, v1}, Landroid/text/style/BackgroundColorSpan;-><init>(I)V

    .line 86
    .line 87
    .line 88
    iput-object v0, p0, Lfqp;->i:Landroid/text/style/CharacterStyle;

    .line 89
    .line 90
    new-instance v0, Landroid/text/style/BackgroundColorSpan;

    .line 91
    .line 92
    const v1, 0x7f0605e4

    .line 93
    .line 94
    .line 95
    invoke-virtual {p1, v1}, Landroid/content/res/Resources;->getColor(I)I

    .line 96
    .line 97
    .line 98
    move-result p1

    .line 99
    invoke-direct {v0, p1}, Landroid/text/style/BackgroundColorSpan;-><init>(I)V

    .line 100
    .line 101
    .line 102
    iput-object v0, p0, Lfqp;->j:Landroid/text/style/CharacterStyle;

    .line 103
    .line 104
    iput-boolean p2, p0, Lfqp;->t:Z

    .line 105
    .line 106
    invoke-virtual {p0}, Lfqp;->d()V

    .line 107
    .line 108
    .line 109
    return-void
.end method

.method private final h()Z
    .locals 0

    .line 1
    iget p0, p0, Lfqp;->c:I

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method private final l()Z
    .locals 0

    .line 1
    iget p0, p0, Lfqp;->r:I

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method


# virtual methods
.method public a()Ljava/lang/CharSequence;
    .locals 5

    .line 1
    iget-boolean v0, p0, Lfqp;->t:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 6
    .line 7
    sget-object v1, Lfqp;->a:Landroid/text/style/CharacterStyle;

    .line 8
    .line 9
    invoke-virtual {v0}, Landroid/text/SpannableStringBuilder;->length()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    const/16 v3, 0x100

    .line 14
    .line 15
    const/4 v4, 0x0

    .line 16
    invoke-virtual {v0, v1, v4, v2, v3}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object p0, p0, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 20
    .line 21
    return-object p0
.end method

.method protected b()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, " "

    .line 2
    .line 3
    return-object p0
.end method

.method public c(Lhld;)V
    .locals 10

    .line 1
    iget v0, p0, Lfqp;->c:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lfqp;->u:Ljava/util/List;

    .line 6
    .line 7
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 11
    .line 12
    .line 13
    move-result p1

    .line 14
    iget-object v1, p0, Lfqp;->v:Laave;

    .line 15
    .line 16
    iget v2, v1, Laave;->b:I

    .line 17
    .line 18
    if-ne p1, v2, :cond_c

    .line 19
    .line 20
    iget-object p1, p0, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 21
    .line 22
    iget-object v1, v1, Laave;->e:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast v1, Ljava/lang/String;

    .line 25
    .line 26
    invoke-virtual {p0, v1}, Lhkh;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-static {p0, v0}, Lfqn;->a(Ljava/lang/String;Ljava/util/List;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-virtual {p1, p0}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 35
    .line 36
    .line 37
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 38
    .line 39
    .line 40
    return-void

    .line 41
    :cond_0
    iget-object v0, p0, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 42
    .line 43
    invoke-virtual {v0}, Landroid/text/SpannableStringBuilder;->length()I

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    iget-boolean v1, p0, Lfqp;->q:Z

    .line 48
    .line 49
    const/4 v2, 0x0

    .line 50
    if-eqz v1, :cond_2

    .line 51
    .line 52
    iget v4, p0, Lfqp;->o:I

    .line 53
    .line 54
    invoke-direct {p0}, Lfqp;->l()Z

    .line 55
    .line 56
    .line 57
    move-result v5

    .line 58
    iget v6, p1, Lhld;->d:I

    .line 59
    .line 60
    invoke-direct {p0}, Lfqp;->h()Z

    .line 61
    .line 62
    .line 63
    move-result v7

    .line 64
    iget-object v8, p0, Lfqp;->s:Lhlj;

    .line 65
    .line 66
    iget-object v9, p1, Lhld;->g:Lhlj;

    .line 67
    .line 68
    move-object v3, p0

    .line 69
    invoke-virtual/range {v3 .. v9}, Lfqp;->e(IZIZLhlj;Lhlj;)Z

    .line 70
    .line 71
    .line 72
    move-result p0

    .line 73
    if-eqz p0, :cond_1

    .line 74
    .line 75
    iget-object p0, v3, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 76
    .line 77
    invoke-virtual {v3}, Lfqp;->b()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-virtual {p0, v1}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 82
    .line 83
    .line 84
    :cond_1
    iput v6, v3, Lfqp;->o:I

    .line 85
    .line 86
    iput-boolean v2, v3, Lfqp;->q:Z

    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_2
    move-object v3, p0

    .line 90
    iget p0, v3, Lfqp;->p:I

    .line 91
    .line 92
    iget v1, p1, Lhld;->d:I

    .line 93
    .line 94
    iget-object v4, v3, Lfqp;->s:Lhlj;

    .line 95
    .line 96
    iget-object v5, p1, Lhld;->g:Lhlj;

    .line 97
    .line 98
    invoke-virtual {v3, p0, v1, v4, v5}, Lfqp;->f(IILhlj;Lhlj;)Z

    .line 99
    .line 100
    .line 101
    move-result p0

    .line 102
    if-eqz p0, :cond_3

    .line 103
    .line 104
    iget-object p0, v3, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 105
    .line 106
    const-string v1, " "

    .line 107
    .line 108
    invoke-virtual {p0, v1}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 109
    .line 110
    .line 111
    :cond_3
    :goto_0
    iget p0, p1, Lhld;->d:I

    .line 112
    .line 113
    iput p0, v3, Lfqp;->p:I

    .line 114
    .line 115
    iget-object p0, p1, Lhld;->g:Lhlj;

    .line 116
    .line 117
    iput-object p0, v3, Lfqp;->s:Lhlj;

    .line 118
    .line 119
    const/4 v1, 0x1

    .line 120
    iput-boolean v1, v3, Lfqp;->n:Z

    .line 121
    .line 122
    iget-object v4, v3, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 123
    .line 124
    invoke-virtual {v4}, Landroid/text/SpannableStringBuilder;->length()I

    .line 125
    .line 126
    .line 127
    move-result v4

    .line 128
    iget-boolean v5, p1, Lhld;->f:Z

    .line 129
    .line 130
    if-eqz v5, :cond_5

    .line 131
    .line 132
    iget-object p0, v3, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 133
    .line 134
    if-eqz p0, :cond_4

    .line 135
    .line 136
    iget p0, v3, Lfqp;->m:I

    .line 137
    .line 138
    if-eq p0, v1, :cond_a

    .line 139
    .line 140
    :cond_4
    iget-object p0, v3, Lfqp;->i:Landroid/text/style/CharacterStyle;

    .line 141
    .line 142
    invoke-static {p0}, Landroid/text/style/CharacterStyle;->wrap(Landroid/text/style/CharacterStyle;)Landroid/text/style/CharacterStyle;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    iput-object p0, v3, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 147
    .line 148
    iput v0, v3, Lfqp;->l:I

    .line 149
    .line 150
    iput v1, v3, Lfqp;->m:I

    .line 151
    .line 152
    goto :goto_1

    .line 153
    :cond_5
    iget-boolean v0, p1, Lhld;->e:Z

    .line 154
    .line 155
    if-nez v0, :cond_7

    .line 156
    .line 157
    iget-object p0, v3, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 158
    .line 159
    const/4 v0, 0x2

    .line 160
    if-eqz p0, :cond_6

    .line 161
    .line 162
    iget p0, v3, Lfqp;->m:I

    .line 163
    .line 164
    if-eq p0, v0, :cond_a

    .line 165
    .line 166
    :cond_6
    iget-object p0, v3, Lfqp;->h:Landroid/text/style/CharacterStyle;

    .line 167
    .line 168
    invoke-static {p0}, Landroid/text/style/CharacterStyle;->wrap(Landroid/text/style/CharacterStyle;)Landroid/text/style/CharacterStyle;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    iput-object p0, v3, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 173
    .line 174
    iput v4, v3, Lfqp;->l:I

    .line 175
    .line 176
    iput v0, v3, Lfqp;->m:I

    .line 177
    .line 178
    goto :goto_1

    .line 179
    :cond_7
    sget-object v0, Lhlj;->b:Lhlj;

    .line 180
    .line 181
    iget-object v1, v3, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 182
    .line 183
    if-ne p0, v0, :cond_9

    .line 184
    .line 185
    const/4 p0, 0x3

    .line 186
    if-eqz v1, :cond_8

    .line 187
    .line 188
    iget v0, v3, Lfqp;->m:I

    .line 189
    .line 190
    if-eq v0, p0, :cond_a

    .line 191
    .line 192
    :cond_8
    iget-object v0, v3, Lfqp;->g:Landroid/text/style/CharacterStyle;

    .line 193
    .line 194
    invoke-static {v0}, Landroid/text/style/CharacterStyle;->wrap(Landroid/text/style/CharacterStyle;)Landroid/text/style/CharacterStyle;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    iput-object v0, v3, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 199
    .line 200
    iput v4, v3, Lfqp;->l:I

    .line 201
    .line 202
    iput p0, v3, Lfqp;->m:I

    .line 203
    .line 204
    goto :goto_1

    .line 205
    :cond_9
    if-eqz v1, :cond_a

    .line 206
    .line 207
    const/4 p0, 0x0

    .line 208
    iput-object p0, v3, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 209
    .line 210
    iput v2, v3, Lfqp;->m:I

    .line 211
    .line 212
    :cond_a
    :goto_1
    iget-object p0, v3, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 213
    .line 214
    if-eqz v5, :cond_b

    .line 215
    .line 216
    iget-object p1, p1, Lhld;->a:Ljava/lang/String;

    .line 217
    .line 218
    goto :goto_2

    .line 219
    :cond_b
    iget-object p1, p1, Lhld;->b:Ljava/lang/String;

    .line 220
    .line 221
    :goto_2
    invoke-virtual {v3, p1}, Lhkh;->k(Ljava/lang/String;)Ljava/lang/String;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    invoke-virtual {p0, p1}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 226
    .line 227
    .line 228
    iget-object p0, v3, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 229
    .line 230
    if-eqz p0, :cond_c

    .line 231
    .line 232
    iget-object p1, v3, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 233
    .line 234
    iget v0, v3, Lfqp;->l:I

    .line 235
    .line 236
    invoke-virtual {p1}, Landroid/text/SpannableStringBuilder;->length()I

    .line 237
    .line 238
    .line 239
    move-result v1

    .line 240
    const/16 v2, 0x100

    .line 241
    .line 242
    invoke-virtual {p1, p0, v0, v1, v2}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 243
    .line 244
    .line 245
    :cond_c
    return-void
.end method

.method public d()V
    .locals 2

    .line 1
    new-instance v0, Landroid/text/SpannableStringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/text/SpannableStringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object v0, p0, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput v0, p0, Lfqp;->l:I

    .line 13
    .line 14
    iput v0, p0, Lfqp;->m:I

    .line 15
    .line 16
    iput-boolean v0, p0, Lfqp;->n:Z

    .line 17
    .line 18
    const/16 v1, 0x1a

    .line 19
    .line 20
    iput v1, p0, Lfqp;->o:I

    .line 21
    .line 22
    iput v1, p0, Lfqp;->p:I

    .line 23
    .line 24
    sget-object v1, Lhlj;->a:Lhlj;

    .line 25
    .line 26
    iput-object v1, p0, Lfqp;->s:Lhlj;

    .line 27
    .line 28
    iput-boolean v0, p0, Lfqp;->q:Z

    .line 29
    .line 30
    const/4 v0, -0x1

    .line 31
    iput v0, p0, Lfqp;->r:I

    .line 32
    .line 33
    iput v0, p0, Lfqp;->c:I

    .line 34
    .line 35
    return-void
.end method

.method protected e(IZIZLhlj;Lhlj;)Z
    .locals 2

    .line 1
    const/4 p0, 0x0

    .line 2
    const/4 v0, 0x1

    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    if-eqz p3, :cond_3

    .line 6
    .line 7
    move p1, p0

    .line 8
    :cond_0
    sget-object v1, Lhlj;->c:Lhlj;

    .line 9
    .line 10
    if-ne p5, v1, :cond_1

    .line 11
    .line 12
    if-eq p6, v1, :cond_4

    .line 13
    .line 14
    :cond_1
    const/16 p5, 0x1a

    .line 15
    .line 16
    if-eq p1, p5, :cond_2

    .line 17
    .line 18
    if-nez p2, :cond_2

    .line 19
    .line 20
    if-eqz p4, :cond_3

    .line 21
    .line 22
    :cond_2
    if-nez p1, :cond_4

    .line 23
    .line 24
    if-eqz p3, :cond_4

    .line 25
    .line 26
    if-eqz p2, :cond_4

    .line 27
    .line 28
    if-nez p4, :cond_4

    .line 29
    .line 30
    :cond_3
    move p0, v0

    .line 31
    :cond_4
    return p0
.end method

.method protected f(IILhlj;Lhlj;)Z
    .locals 1

    .line 1
    const/4 p0, 0x1

    .line 2
    const/4 v0, 0x0

    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    if-nez p2, :cond_0

    .line 6
    .line 7
    move p1, p0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    move p1, v0

    .line 10
    :goto_0
    sget-object p2, Lhlj;->c:Lhlj;

    .line 11
    .line 12
    if-ne p3, p2, :cond_1

    .line 13
    .line 14
    if-ne p4, p2, :cond_1

    .line 15
    .line 16
    move p2, p0

    .line 17
    goto :goto_1

    .line 18
    :cond_1
    move p2, v0

    .line 19
    :goto_1
    if-nez p1, :cond_2

    .line 20
    .line 21
    if-eqz p2, :cond_3

    .line 22
    .line 23
    :cond_2
    move p0, v0

    .line 24
    :cond_3
    return p0
.end method

.method public final g(Lmhr;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/text/SpannableStringBuilder;->length()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 8
    .line 9
    iget-object p1, p1, Lmhr;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p1, Ljava/lang/String;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lhkh;->i(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    invoke-virtual {v1, p1}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 18
    .line 19
    .line 20
    const/4 p1, 0x1

    .line 21
    iput-boolean p1, p0, Lfqp;->n:Z

    .line 22
    .line 23
    iget-object p1, p0, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 24
    .line 25
    if-nez p1, :cond_0

    .line 26
    .line 27
    iget-object p1, p0, Lfqp;->j:Landroid/text/style/CharacterStyle;

    .line 28
    .line 29
    invoke-static {p1}, Landroid/text/style/CharacterStyle;->wrap(Landroid/text/style/CharacterStyle;)Landroid/text/style/CharacterStyle;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    iput-object p1, p0, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 34
    .line 35
    iput v0, p0, Lfqp;->l:I

    .line 36
    .line 37
    :cond_0
    iget-object v0, p0, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 38
    .line 39
    iget p0, p0, Lfqp;->l:I

    .line 40
    .line 41
    invoke-virtual {v0}, Landroid/text/SpannableStringBuilder;->length()I

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    const/16 v2, 0x100

    .line 46
    .line 47
    invoke-virtual {v0, p1, p0, v1, v2}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 48
    .line 49
    .line 50
    return-void
.end method

.method public final m(IZ)I
    .locals 0

    .line 1
    iget p2, p0, Lfqp;->c:I

    .line 2
    .line 3
    iput p2, p0, Lfqp;->r:I

    .line 4
    .line 5
    iput p1, p0, Lfqp;->c:I

    .line 6
    .line 7
    if-eq p2, p1, :cond_0

    .line 8
    .line 9
    const/4 p2, 0x0

    .line 10
    iput-object p2, p0, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 11
    .line 12
    :cond_0
    if-eqz p1, :cond_2

    .line 13
    .line 14
    const/4 p2, 0x1

    .line 15
    if-eq p1, p2, :cond_1

    .line 16
    .line 17
    const/4 p0, 0x4

    .line 18
    goto :goto_0

    .line 19
    :cond_1
    iput-boolean p2, p0, Lfqp;->q:Z

    .line 20
    .line 21
    const/4 p0, 0x2

    .line 22
    goto :goto_0

    .line 23
    :cond_2
    const/4 p0, 0x3

    .line 24
    :goto_0
    return p0
.end method

.method public final n()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lfqp;->n:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 6
    .line 7
    const-string v1, "\'"

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lfqp;->k:Landroid/text/style/CharacterStyle;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget-object v1, p0, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 17
    .line 18
    iget p0, p0, Lfqp;->l:I

    .line 19
    .line 20
    invoke-virtual {v1}, Landroid/text/SpannableStringBuilder;->length()I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    const/16 v3, 0x100

    .line 25
    .line 26
    invoke-virtual {v1, v0, p0, v2, v3}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void
.end method

.method public final o(Laave;)V
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lfqp;->n:Z

    .line 3
    .line 4
    iget v1, p0, Lfqp;->o:I

    .line 5
    .line 6
    invoke-direct {p0}, Lfqp;->l()Z

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    iget v3, p1, Laave;->a:I

    .line 11
    .line 12
    invoke-direct {p0}, Lfqp;->h()Z

    .line 13
    .line 14
    .line 15
    move-result v4

    .line 16
    iget-object v5, p0, Lfqp;->s:Lhlj;

    .line 17
    .line 18
    sget-object v6, Lhlj;->c:Lhlj;

    .line 19
    .line 20
    move-object v0, p0

    .line 21
    invoke-virtual/range {v0 .. v6}, Lfqp;->e(IZIZLhlj;Lhlj;)Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-eqz p0, :cond_0

    .line 26
    .line 27
    iget-object p0, v0, Lfqp;->b:Landroid/text/SpannableStringBuilder;

    .line 28
    .line 29
    invoke-virtual {v0}, Lfqp;->b()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-virtual {p0, v1}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 34
    .line 35
    .line 36
    :cond_0
    iget p0, p1, Laave;->c:I

    .line 37
    .line 38
    iput p0, v0, Lfqp;->o:I

    .line 39
    .line 40
    iput-object v6, v0, Lfqp;->s:Lhlj;

    .line 41
    .line 42
    iput-object p1, v0, Lfqp;->v:Laave;

    .line 43
    .line 44
    return-void
.end method
