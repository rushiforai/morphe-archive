.class public final Lify;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lqhw;

.field public final d:Loyz;

.field public final e:Ljava/lang/Runnable;

.field public final f:Lifm;

.field public final g:Lxaf;

.field public h:Z

.field public final i:Loki;

.field private final j:Ljava/lang/Runnable;

.field private final k:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/languagepromo/NewLanguageBanner"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lify;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Loki;Lqhw;Lxaf;Lpjq;Ljava/lang/Runnable;Ljava/lang/Runnable;)V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lify;->b:Landroid/content/Context;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Lify;->h:Z

    .line 8
    .line 9
    iput-object p2, p0, Lify;->i:Loki;

    .line 10
    .line 11
    iput-object p3, p0, Lify;->c:Lqhw;

    .line 12
    .line 13
    iput-object p4, p0, Lify;->g:Lxaf;

    .line 14
    .line 15
    move-object p3, p6

    .line 16
    invoke-static {p1}, Lroc;->a(Landroid/content/Context;)Z

    .line 17
    .line 18
    .line 19
    move-result p6

    .line 20
    iput-boolean p6, p0, Lify;->k:Z

    .line 21
    .line 22
    sget-object v1, Lify;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, Lxhd;

    .line 29
    .line 30
    const/16 v2, 0x9a

    .line 31
    .line 32
    const-string v3, "NewLanguageBanner.java"

    .line 33
    .line 34
    const-string v4, "com/google/android/apps/inputmethod/libs/languagepromo/NewLanguageBanner"

    .line 35
    .line 36
    const-string v5, "createNewLanguageBanner"

    .line 37
    .line 38
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    check-cast v1, Lxhd;

    .line 43
    .line 44
    const-string v2, "Create new languages banner for: %s."

    .line 45
    .line 46
    invoke-interface {v1, v2, p4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    invoke-static {}, Lnrp;->I()Loyq;

    .line 50
    .line 51
    .line 52
    move-result-object p4

    .line 53
    const-string v1, "new_language_prompt"

    .line 54
    .line 55
    invoke-virtual {p4, v1}, Loyq;->s(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    const v1, 0x7f14080c

    .line 59
    .line 60
    .line 61
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    invoke-virtual {p4, v1}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 66
    .line 67
    .line 68
    new-instance v1, Lhzy;

    .line 69
    .line 70
    const/16 v2, 0xa

    .line 71
    .line 72
    invoke-direct {v1, p0, v2}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    iput-object v1, p4, Loyq;->k:Ljava/lang/Runnable;

    .line 76
    .line 77
    new-instance v1, Lhiz;

    .line 78
    .line 79
    const/16 v2, 0x11

    .line 80
    .line 81
    invoke-direct {v1, p0, v2}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 82
    .line 83
    .line 84
    iput-object v1, p4, Loyq;->j:Ljava/util/function/Consumer;

    .line 85
    .line 86
    new-instance v1, Lffj;

    .line 87
    .line 88
    const/16 v2, 0xf

    .line 89
    .line 90
    invoke-direct {v1, p0, v2}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 91
    .line 92
    .line 93
    iput-object v1, p4, Loyq;->b:Loyy;

    .line 94
    .line 95
    const/4 v1, 0x1

    .line 96
    invoke-virtual {p4, v1}, Loyq;->y(Z)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p4}, Loyq;->a()Loyz;

    .line 100
    .line 101
    .line 102
    move-result-object p4

    .line 103
    iput-object p4, p0, Lify;->d:Loyz;

    .line 104
    .line 105
    iput-object p3, p0, Lify;->e:Ljava/lang/Runnable;

    .line 106
    .line 107
    iput-object p7, p0, Lify;->j:Ljava/lang/Runnable;

    .line 108
    .line 109
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    invoke-virtual {p2}, Loki;->l()Landroid/view/View;

    .line 114
    .line 115
    .line 116
    move-result-object p4

    .line 117
    const-string p3, "globe_key_tapped_after_prompt"

    .line 118
    .line 119
    invoke-virtual {p1, p3, v0, v0}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 120
    .line 121
    .line 122
    move-result p3

    .line 123
    if-nez p3, :cond_0

    .line 124
    .line 125
    if-eqz p4, :cond_0

    .line 126
    .line 127
    move-object p3, p2

    .line 128
    move-object p2, p1

    .line 129
    new-instance p1, Lifm;

    .line 130
    .line 131
    invoke-virtual {p3}, Loki;->E()Lqxf;

    .line 132
    .line 133
    .line 134
    move-result-object p3

    .line 135
    const/4 p7, 0x1

    .line 136
    invoke-direct/range {p1 .. p7}, Lifm;-><init>(Lqzm;Lqxf;Landroid/view/View;Lpjq;ZZ)V

    .line 137
    .line 138
    .line 139
    goto :goto_0

    .line 140
    :cond_0
    const/4 p1, 0x0

    .line 141
    :goto_0
    iput-object p1, p0, Lify;->f:Lifm;

    .line 142
    .line 143
    return-void
.end method


# virtual methods
.method public final a(Z)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lify;->h:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const-string v0, "new_language_prompt"

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-static {v0, v1, p1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-object p0, p0, Lify;->j:Ljava/lang/Runnable;

    .line 12
    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 16
    .line 17
    .line 18
    :cond_1
    return-void
.end method

.method public final b(Landroid/view/View;)V
    .locals 12

    .line 1
    iget-object v0, p0, Lify;->i:Loki;

    .line 2
    .line 3
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lhzi;

    .line 8
    .line 9
    const/16 v2, 0xa

    .line 10
    .line 11
    invoke-direct {v1, p0, v2}, Lhzi;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    new-instance v2, Lhrb;

    .line 15
    .line 16
    const/16 v3, 0xe

    .line 17
    .line 18
    invoke-direct {v2, p0, v0, v3}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    new-instance v4, Lhzi;

    .line 22
    .line 23
    const/16 v5, 0xb

    .line 24
    .line 25
    invoke-direct {v4, p0, v5}, Lhzi;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    new-instance v5, Loza;

    .line 29
    .line 30
    invoke-direct {v5}, Loza;-><init>()V

    .line 31
    .line 32
    .line 33
    const v6, 0x7f08048d

    .line 34
    .line 35
    .line 36
    iput v6, v5, Loza;->a:I

    .line 37
    .line 38
    iget-object v6, p0, Lify;->g:Lxaf;

    .line 39
    .line 40
    invoke-virtual {v6}, Lwyn;->g()Lwyx;

    .line 41
    .line 42
    .line 43
    move-result-object v7

    .line 44
    invoke-virtual {v6}, Lxaf;->size()I

    .line 45
    .line 46
    .line 47
    move-result v8

    .line 48
    const/4 v9, 0x0

    .line 49
    const/4 v10, 0x3

    .line 50
    if-le v8, v10, :cond_0

    .line 51
    .line 52
    invoke-interface {v7, v9, v10}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 53
    .line 54
    .line 55
    move-result-object v7

    .line 56
    :cond_0
    const v8, 0x7f1401b9

    .line 57
    .line 58
    .line 59
    invoke-virtual {v0, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v8

    .line 63
    new-instance v11, Lgtn;

    .line 64
    .line 65
    invoke-direct {v11, v0, v3}, Lgtn;-><init>(Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    invoke-static {v8, v7, v11}, Lslw;->C(Ljava/lang/CharSequence;Ljava/lang/Iterable;Lwqz;)Ljava/lang/CharSequence;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    invoke-interface {v3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    const v7, 0x7f14080d

    .line 77
    .line 78
    .line 79
    invoke-virtual {v0, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object v7

    .line 83
    invoke-virtual {v6}, Lxaf;->size()I

    .line 84
    .line 85
    .line 86
    move-result v8

    .line 87
    const/4 v11, 0x1

    .line 88
    if-gt v8, v10, :cond_1

    .line 89
    .line 90
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 91
    .line 92
    .line 93
    move-result-object v8

    .line 94
    invoke-virtual {v6}, Lxaf;->size()I

    .line 95
    .line 96
    .line 97
    move-result v6

    .line 98
    new-array v10, v11, [Ljava/lang/Object;

    .line 99
    .line 100
    aput-object v3, v10, v9

    .line 101
    .line 102
    const v3, 0x7f120006

    .line 103
    .line 104
    .line 105
    invoke-virtual {v8, v3, v6, v10}, Landroid/content/res/Resources;->getQuantityString(II[Ljava/lang/Object;)Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v3

    .line 109
    goto :goto_0

    .line 110
    :cond_1
    new-array v6, v11, [Ljava/lang/Object;

    .line 111
    .line 112
    aput-object v3, v6, v9

    .line 113
    .line 114
    const v3, 0x7f14080f

    .line 115
    .line 116
    .line 117
    invoke-virtual {v0, v3, v6}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v3

    .line 121
    :goto_0
    iget-boolean v6, p0, Lify;->k:Z

    .line 122
    .line 123
    if-eq v11, v6, :cond_2

    .line 124
    .line 125
    const v8, 0x7f14080e

    .line 126
    .line 127
    .line 128
    goto :goto_1

    .line 129
    :cond_2
    const v8, 0x7f140810

    .line 130
    .line 131
    .line 132
    :goto_1
    invoke-virtual {v0, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 133
    .line 134
    .line 135
    move-result-object v8

    .line 136
    const-string v9, "%1$s"

    .line 137
    .line 138
    invoke-virtual {v8, v9, v3}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v3

    .line 142
    if-nez v6, :cond_4

    .line 143
    .line 144
    const-string v8, "%2$s"

    .line 145
    .line 146
    invoke-virtual {v3, v8}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 147
    .line 148
    .line 149
    move-result v9

    .line 150
    new-instance v10, Landroid/text/SpannableStringBuilder;

    .line 151
    .line 152
    invoke-virtual {v3, v8, v7}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    invoke-direct {v10, v3}, Landroid/text/SpannableStringBuilder;-><init>(Ljava/lang/CharSequence;)V

    .line 157
    .line 158
    .line 159
    if-ltz v9, :cond_3

    .line 160
    .line 161
    invoke-virtual {v10}, Landroid/text/SpannableStringBuilder;->toString()Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object v3

    .line 165
    invoke-virtual {v3, v7, v9}, Ljava/lang/String;->startsWith(Ljava/lang/String;I)Z

    .line 166
    .line 167
    .line 168
    move-result v3

    .line 169
    if-eqz v3, :cond_3

    .line 170
    .line 171
    new-instance v3, Landroid/text/style/UnderlineSpan;

    .line 172
    .line 173
    invoke-direct {v3}, Landroid/text/style/UnderlineSpan;-><init>()V

    .line 174
    .line 175
    .line 176
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 177
    .line 178
    .line 179
    move-result v8

    .line 180
    add-int/2addr v8, v9

    .line 181
    const/16 v11, 0x21

    .line 182
    .line 183
    invoke-virtual {v10, v3, v9, v8, v11}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 184
    .line 185
    .line 186
    new-instance v3, Lifx;

    .line 187
    .line 188
    invoke-direct {v3, p0, v0}, Lifx;-><init>(Lify;Landroid/content/Context;)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 192
    .line 193
    .line 194
    move-result p0

    .line 195
    add-int/2addr p0, v9

    .line 196
    invoke-virtual {v10, v3, v9, p0, v11}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 197
    .line 198
    .line 199
    :cond_3
    move-object v3, v10

    .line 200
    :cond_4
    iput-object v3, v5, Loza;->c:Ljava/lang/CharSequence;

    .line 201
    .line 202
    if-eqz v6, :cond_5

    .line 203
    .line 204
    const p0, 0x7f1404fb

    .line 205
    .line 206
    .line 207
    invoke-virtual {v5, p0, v1}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 208
    .line 209
    .line 210
    iput-object v2, v5, Loza;->e:Landroid/view/View$OnClickListener;

    .line 211
    .line 212
    invoke-virtual {v5, p1}, Loza;->a(Landroid/view/View;)V

    .line 213
    .line 214
    .line 215
    goto :goto_2

    .line 216
    :cond_5
    iput-object v4, v5, Loza;->g:Landroid/view/View$OnClickListener;

    .line 217
    .line 218
    invoke-virtual {v5, p1}, Loza;->a(Landroid/view/View;)V

    .line 219
    .line 220
    .line 221
    const p0, 0x7f0b05e9

    .line 222
    .line 223
    .line 224
    invoke-virtual {p1, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 225
    .line 226
    .line 227
    move-result-object p0

    .line 228
    check-cast p0, Landroid/widget/TextView;

    .line 229
    .line 230
    invoke-virtual {p0}, Landroid/widget/TextView;->getTextColors()Landroid/content/res/ColorStateList;

    .line 231
    .line 232
    .line 233
    move-result-object p1

    .line 234
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setLinkTextColor(Landroid/content/res/ColorStateList;)V

    .line 235
    .line 236
    .line 237
    invoke-static {}, Landroid/text/method/LinkMovementMethod;->getInstance()Landroid/text/method/MovementMethod;

    .line 238
    .line 239
    .line 240
    move-result-object p1

    .line 241
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setMovementMethod(Landroid/text/method/MovementMethod;)V

    .line 242
    .line 243
    .line 244
    :goto_2
    return-void
.end method
