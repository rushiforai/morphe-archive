.class public final Loth;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Lxhg;

.field private static final c:Ljava/util/regex/Pattern;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/genai/PrivateInferenceUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Loth;->b:Lxhg;

    .line 8
    .line 9
    const-string v0, "<((?:ctrl|eos|bos)\\w*)>"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Loth;->c:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    return-void
.end method

.method public static a(Lotm;Lskw;Ljava/lang/String;Landroid/content/Context;Lrmc;Lwyx;Z)Lwyx;
    .locals 7

    .line 1
    sget-object v0, Losl;->s:Lomh;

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
    if-eqz v0, :cond_0

    .line 14
    .line 15
    if-eqz p4, :cond_0

    .line 16
    .line 17
    invoke-static {p4}, Lrfl;->d(Lrmc;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p4

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const-string p4, ""

    .line 23
    .line 24
    :goto_0
    invoke-static {p2}, Loth;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    invoke-static {p4}, Loth;->g(Ljava/lang/String;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p4

    .line 32
    sget-object v0, Loux;->a:Loux;

    .line 33
    .line 34
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {v0}, Laawz;->O()V

    .line 39
    .line 40
    .line 41
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 42
    .line 43
    check-cast v1, Loux;

    .line 44
    .line 45
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    iget v2, v1, Loux;->b:I

    .line 49
    .line 50
    const/4 v3, 0x1

    .line 51
    or-int/2addr v2, v3

    .line 52
    iput v2, v1, Loux;->b:I

    .line 53
    .line 54
    iput-object p2, v1, Loux;->c:Ljava/lang/String;

    .line 55
    .line 56
    invoke-virtual {v0}, Laawz;->O()V

    .line 57
    .line 58
    .line 59
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 60
    .line 61
    check-cast v1, Loux;

    .line 62
    .line 63
    invoke-static {p4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    iget v2, v1, Loux;->b:I

    .line 67
    .line 68
    const/4 v4, 0x2

    .line 69
    or-int/2addr v2, v4

    .line 70
    iput v2, v1, Loux;->b:I

    .line 71
    .line 72
    iput-object p4, v1, Loux;->d:Ljava/lang/String;

    .line 73
    .line 74
    move-object v1, p5

    .line 75
    check-cast v1, Lxed;

    .line 76
    .line 77
    iget v1, v1, Lxed;->d:I

    .line 78
    .line 79
    invoke-virtual {v0}, Laawz;->O()V

    .line 80
    .line 81
    .line 82
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 83
    .line 84
    check-cast v2, Loux;

    .line 85
    .line 86
    iget v5, v2, Loux;->b:I

    .line 87
    .line 88
    or-int/lit16 v5, v5, 0x800

    .line 89
    .line 90
    iput v5, v2, Loux;->b:I

    .line 91
    .line 92
    iput v1, v2, Loux;->q:I

    .line 93
    .line 94
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Loux;

    .line 99
    .line 100
    iget-object v2, p0, Lotm;->a:Ljava/lang/String;

    .line 101
    .line 102
    invoke-static {v2, p2, p4}, Loth;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    invoke-static {p3, v0, v2}, Lcom/google/android/libraries/inputmethod/genai/conversational/ModularPromptTemplates;->a(Landroid/content/Context;Loux;Ljava/lang/String;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    if-eqz p1, :cond_3

    .line 111
    .line 112
    invoke-virtual {p1}, Lskw;->H()Z

    .line 113
    .line 114
    .line 115
    move-result v5

    .line 116
    if-nez v5, :cond_2

    .line 117
    .line 118
    invoke-virtual {p1}, Lskw;->t()Ljava/util/Locale;

    .line 119
    .line 120
    .line 121
    move-result-object v5

    .line 122
    sget-object v6, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 123
    .line 124
    invoke-virtual {v5, v6}, Ljava/util/Locale;->getDisplayLanguage(Ljava/util/Locale;)Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v5

    .line 128
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 129
    .line 130
    .line 131
    move-result v6

    .line 132
    if-nez v6, :cond_1

    .line 133
    .line 134
    const-string p1, "PARAM_LANG"

    .line 135
    .line 136
    invoke-virtual {v2, p1, v5}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object v2

    .line 140
    goto :goto_1

    .line 141
    :cond_1
    iget-object p0, p1, Lskw;->n:Ljava/lang/String;

    .line 142
    .line 143
    new-instance p1, Ljava/lang/UnsupportedOperationException;

    .line 144
    .line 145
    const-string p2, "Display language is empty for "

    .line 146
    .line 147
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    invoke-direct {p1, p0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    throw p1

    .line 155
    :cond_2
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 156
    .line 157
    const-string p1, "Language tag is undetermined."

    .line 158
    .line 159
    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    throw p0

    .line 163
    :cond_3
    :goto_1
    iget-object p0, p0, Lotm;->b:Ljava/lang/String;

    .line 164
    .line 165
    invoke-static {p0, p2, p4}, Loth;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    invoke-static {p3, v0, p0}, Lcom/google/android/libraries/inputmethod/genai/conversational/ModularPromptTemplates;->a(Landroid/content/Context;Loux;Ljava/lang/String;)Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    new-instance p1, Lwys;

    .line 174
    .line 175
    const/4 p2, 0x4

    .line 176
    invoke-direct {p1, p2}, Lwym;-><init>(I)V

    .line 177
    .line 178
    .line 179
    if-eqz p6, :cond_4

    .line 180
    .line 181
    invoke-static {v2, v3}, Lurl;->g(Ljava/lang/String;I)Lurl;

    .line 182
    .line 183
    .line 184
    move-result-object p2

    .line 185
    invoke-virtual {p1, p2}, Lwys;->h(Ljava/lang/Object;)V

    .line 186
    .line 187
    .line 188
    goto :goto_2

    .line 189
    :cond_4
    const/16 p2, 0xa

    .line 190
    .line 191
    invoke-static {p0, p2, v2}, La;->ct(Ljava/lang/String;BLjava/lang/String;)Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    :goto_2
    const/4 p2, 0x0

    .line 196
    :goto_3
    if-ge p2, v1, :cond_5

    .line 197
    .line 198
    invoke-interface {p5, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object p3

    .line 202
    check-cast p3, Landroid/graphics/Bitmap;

    .line 203
    .line 204
    invoke-static {p3, v4}, Lurl;->f(Landroid/graphics/Bitmap;I)Lurl;

    .line 205
    .line 206
    .line 207
    move-result-object p3

    .line 208
    invoke-virtual {p1, p3}, Lwys;->h(Ljava/lang/Object;)V

    .line 209
    .line 210
    .line 211
    add-int/lit8 p2, p2, 0x1

    .line 212
    .line 213
    goto :goto_3

    .line 214
    :cond_5
    invoke-static {p0, v4}, Lurl;->g(Ljava/lang/String;I)Lurl;

    .line 215
    .line 216
    .line 217
    move-result-object p0

    .line 218
    invoke-virtual {p1, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 219
    .line 220
    .line 221
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    return-object p0
.end method

.method public static b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lwyx;
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    add-int/lit8 v1, v0, 0x1

    .line 6
    .line 7
    invoke-virtual {p0, p2, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;I)I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    new-instance v2, Lwys;

    .line 12
    .line 13
    const/4 v3, 0x4

    .line 14
    invoke-direct {v2, v3}, Lwym;-><init>(I)V

    .line 15
    .line 16
    .line 17
    :goto_0
    const/4 v3, -0x1

    .line 18
    if-eq v0, v3, :cond_1

    .line 19
    .line 20
    if-eq v1, v3, :cond_1

    .line 21
    .line 22
    if-ge v0, v1, :cond_1

    .line 23
    .line 24
    add-int/lit8 v0, v0, 0x8

    .line 25
    .line 26
    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    if-nez v3, :cond_0

    .line 39
    .line 40
    invoke-virtual {v2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 44
    .line 45
    invoke-virtual {p0, p1, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;I)I

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    add-int/lit8 v1, v0, 0x1

    .line 50
    .line 51
    invoke-virtual {p0, p2, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;I)I

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    goto :goto_0

    .line 56
    :cond_1
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    return-object p0
.end method

.method public static c(Ljava/lang/String;)Lj$/util/Optional;
    .locals 2

    .line 1
    const-string v0, "<safety>"

    .line 2
    .line 3
    const-string v1, "</safety>"

    .line 4
    .line 5
    invoke-static {p0, v0, v1}, Loth;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lwyx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, ""

    .line 10
    .line 11
    invoke-static {p0, v0}, Lwcs;->ay(Ljava/lang/Iterable;Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Ljava/lang/String;

    .line 16
    .line 17
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const-string v0, "YES"

    .line 29
    .line 30
    invoke-static {p0, v0}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    :goto_0
    return-object p0
.end method

.method public static d(Lovu;Lskw;Lyxf;Ljava/lang/String;Landroid/content/Context;Lrmc;Lwyx;)Lwyx;
    .locals 3

    .line 1
    sget-object v0, Lotn;->b:Lotn;

    .line 2
    .line 3
    sget-object v1, Lovu;->a:Lovu;

    .line 4
    .line 5
    invoke-virtual {p0}, Lovu;->ordinal()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    packed-switch p0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 13
    .line 14
    const-string p1, "Not supported yet."

    .line 15
    .line 16
    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    throw p0

    .line 20
    :pswitch_0
    sget-object p0, Loti;->h:Loti;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :pswitch_1
    sget-object p0, Loti;->d:Loti;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :pswitch_2
    sget-object p0, Loti;->i:Loti;

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :pswitch_3
    sget-object p0, Loti;->f:Loti;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :pswitch_4
    sget-object p0, Loti;->g:Loti;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :pswitch_5
    sget-object p0, Loti;->e:Loti;

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :pswitch_6
    sget-object p0, Lyxf;->c:Lyxf;

    .line 39
    .line 40
    if-ne p2, p0, :cond_0

    .line 41
    .line 42
    sget-object p0, Loti;->c:Loti;

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    sget-object p0, Loti;->b:Loti;

    .line 46
    .line 47
    :goto_0
    invoke-virtual {v0, p0}, Lotn;->b(Loti;)Lotm;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    sget-object p2, Losl;->h:Lomh;

    .line 52
    .line 53
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p2

    .line 57
    check-cast p2, Ljava/lang/Boolean;

    .line 58
    .line 59
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 60
    .line 61
    .line 62
    move-result p2

    .line 63
    move-object v2, p6

    .line 64
    move p6, p2

    .line 65
    move-object p2, p3

    .line 66
    move-object p3, p4

    .line 67
    move-object p4, p5

    .line 68
    move-object p5, v2

    .line 69
    invoke-static/range {p0 .. p6}, Loth;->a(Lotm;Lskw;Ljava/lang/String;Landroid/content/Context;Lrmc;Lwyx;Z)Lwyx;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    return-object p0

    .line 74
    nop

    .line 75
    :pswitch_data_0
    .packed-switch 0x4
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private static e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    const-string v0, "PARAM_CONVERSATION"

    .line 2
    .line 3
    const-string v1, "{RELATED_TEXT}"

    .line 4
    .line 5
    invoke-static {p0, v0, v1, p2}, Loth;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string p2, "PARAM_INPUT"

    .line 10
    .line 11
    const-string v0, "{CURRENT_DRAFT}"

    .line 12
    .line 13
    invoke-static {p0, p2, v0, p1}, Loth;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method private static f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 5

    .line 1
    invoke-virtual {p0, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Loth;->b:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    .line 14
    .line 15
    const/16 v1, 0xa9

    .line 16
    .line 17
    const-string v2, "PrivateInferenceUtils.java"

    .line 18
    .line 19
    const-string v3, "com/google/android/libraries/inputmethod/genai/PrivateInferenceUtils"

    .line 20
    .line 21
    const-string v4, "replaceLegacyPlaceholderIfPresent"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "Template contains legacy placeholder %s. Please migrate to %s."

    .line 30
    .line 31
    invoke-interface {v0, v1, p1, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0, p1, p3}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :cond_0
    return-object p0
.end method

.method private static g(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Loth;->c:Ljava/util/regex/Pattern;

    .line 8
    .line 9
    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const-string v0, ""

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Ljava/util/regex/Matcher;->replaceAll(Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    :cond_0
    return-object p0
.end method
