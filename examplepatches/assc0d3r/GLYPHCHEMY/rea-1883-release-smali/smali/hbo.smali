.class public final Lhbo;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lwsg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/superpackscommon/ExpressionSuperpacksUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhbo;->a:Lxhg;

    .line 8
    .line 9
    const/16 v0, 0x2c

    .line 10
    .line 11
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {v0}, Lwsg;->h()Lwsg;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lhbo;->b:Lwsg;

    .line 24
    .line 25
    return-void
.end method

.method public static a(Landroid/content/Context;Ljava/util/Locale;Ljava/util/Collection;)Lulo;
    .locals 16

    .line 1
    invoke-static/range {p0 .. p1}, Lhbo;->b(Landroid/content/Context;Ljava/util/Locale;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x0

    .line 10
    move v3, v2

    .line 11
    :goto_0
    const/4 v4, 0x0

    .line 12
    if-ge v3, v1, :cond_9

    .line 13
    .line 14
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v5

    .line 18
    check-cast v5, Ljava/util/Locale;

    .line 19
    .line 20
    sget-object v6, Lhbn;->a:Lomh;

    .line 21
    .line 22
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v6

    .line 26
    check-cast v6, Ljava/lang/Boolean;

    .line 27
    .line 28
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 29
    .line 30
    .line 31
    move-result v6

    .line 32
    invoke-interface/range {p2 .. p2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 33
    .line 34
    .line 35
    move-result-object v7

    .line 36
    move-object v8, v4

    .line 37
    move-object v9, v8

    .line 38
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 39
    .line 40
    .line 41
    move-result v10

    .line 42
    if-eqz v10, :cond_7

    .line 43
    .line 44
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v10

    .line 48
    check-cast v10, Lulo;

    .line 49
    .line 50
    invoke-virtual {v10}, Lulo;->n()Lukc;

    .line 51
    .line 52
    .line 53
    move-result-object v11

    .line 54
    const-string v12, "locales"

    .line 55
    .line 56
    const-string v13, ""

    .line 57
    .line 58
    invoke-virtual {v11, v12, v13}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v11

    .line 62
    invoke-static {v11}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 63
    .line 64
    .line 65
    move-result v12

    .line 66
    if-eqz v12, :cond_0

    .line 67
    .line 68
    sget-object v11, Lhbo;->a:Lxhg;

    .line 69
    .line 70
    sget-object v12, Lood;->a:Lood;

    .line 71
    .line 72
    invoke-virtual {v11, v12}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 73
    .line 74
    .line 75
    move-result-object v11

    .line 76
    const/16 v12, 0xcf

    .line 77
    .line 78
    const-string v13, "ExpressionSuperpacksUtils.java"

    .line 79
    .line 80
    const-string v14, "com/google/android/apps/inputmethod/libs/expression/superpackscommon/ExpressionSuperpacksUtils"

    .line 81
    .line 82
    const-string v15, "getSupportedLocalesList"

    .line 83
    .line 84
    invoke-interface {v11, v14, v15, v12, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v11

    .line 88
    check-cast v11, Lxhd;

    .line 89
    .line 90
    const-string v12, "getSupportedLocalesList() : Could not get supported locales from manifest."

    .line 91
    .line 92
    invoke-interface {v11, v12}, Lxhd;->t(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    move-object v11, v4

    .line 96
    goto :goto_3

    .line 97
    :cond_0
    sget-object v12, Lhbo;->b:Lwsg;

    .line 98
    .line 99
    invoke-virtual {v12, v11}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 100
    .line 101
    .line 102
    move-result-object v11

    .line 103
    new-instance v12, Lwys;

    .line 104
    .line 105
    const/4 v13, 0x4

    .line 106
    invoke-direct {v12, v13}, Lwym;-><init>(I)V

    .line 107
    .line 108
    .line 109
    invoke-interface {v11}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 110
    .line 111
    .line 112
    move-result-object v11

    .line 113
    :goto_2
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 114
    .line 115
    .line 116
    move-result v13

    .line 117
    if-eqz v13, :cond_1

    .line 118
    .line 119
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v13

    .line 123
    check-cast v13, Ljava/lang/String;

    .line 124
    .line 125
    invoke-static {v13}, Lskz;->c(Ljava/lang/String;)Ljava/util/Locale;

    .line 126
    .line 127
    .line 128
    move-result-object v13

    .line 129
    invoke-virtual {v12, v13}, Lwys;->h(Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    goto :goto_2

    .line 133
    :cond_1
    invoke-virtual {v12}, Lwys;->g()Lwyx;

    .line 134
    .line 135
    .line 136
    move-result-object v11

    .line 137
    :goto_3
    if-eqz v11, :cond_6

    .line 138
    .line 139
    move v12, v2

    .line 140
    :goto_4
    move-object v13, v11

    .line 141
    check-cast v13, Lxed;

    .line 142
    .line 143
    iget v13, v13, Lxed;->d:I

    .line 144
    .line 145
    if-ge v12, v13, :cond_6

    .line 146
    .line 147
    invoke-interface {v11, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    move-result-object v13

    .line 151
    check-cast v13, Ljava/util/Locale;

    .line 152
    .line 153
    invoke-static {v5, v13}, Lskz;->e(Ljava/util/Locale;Ljava/util/Locale;)Z

    .line 154
    .line 155
    .line 156
    move-result v14

    .line 157
    if-eqz v14, :cond_4

    .line 158
    .line 159
    if-eqz v6, :cond_5

    .line 160
    .line 161
    invoke-virtual {v13}, Ljava/util/Locale;->getScript()Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object v14

    .line 165
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 166
    .line 167
    .line 168
    move-result v14

    .line 169
    if-eqz v14, :cond_2

    .line 170
    .line 171
    invoke-virtual {v5}, Ljava/util/Locale;->getScript()Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object v14

    .line 175
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 176
    .line 177
    .line 178
    move-result v14

    .line 179
    goto :goto_5

    .line 180
    :cond_2
    invoke-static {v5}, Lskz;->b(Ljava/util/Locale;)Ljava/lang/String;

    .line 181
    .line 182
    .line 183
    move-result-object v14

    .line 184
    invoke-static {v13}, Lskz;->b(Ljava/util/Locale;)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v15

    .line 188
    invoke-static {v14, v15}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 189
    .line 190
    .line 191
    move-result v14

    .line 192
    :goto_5
    if-nez v14, :cond_5

    .line 193
    .line 194
    invoke-virtual {v13}, Ljava/util/Locale;->getScript()Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object v13

    .line 198
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 199
    .line 200
    .line 201
    move-result v13

    .line 202
    if-eqz v13, :cond_3

    .line 203
    .line 204
    if-nez v8, :cond_4

    .line 205
    .line 206
    move-object v8, v10

    .line 207
    goto :goto_6

    .line 208
    :cond_3
    if-nez v9, :cond_4

    .line 209
    .line 210
    move-object v9, v10

    .line 211
    :cond_4
    :goto_6
    add-int/lit8 v12, v12, 0x1

    .line 212
    .line 213
    goto :goto_4

    .line 214
    :cond_5
    move-object v4, v10

    .line 215
    goto :goto_7

    .line 216
    :cond_6
    goto/16 :goto_1

    .line 217
    .line 218
    :cond_7
    if-nez v8, :cond_8

    .line 219
    .line 220
    move-object v4, v9

    .line 221
    goto :goto_7

    .line 222
    :cond_8
    move-object v4, v8

    .line 223
    :goto_7
    add-int/lit8 v3, v3, 0x1

    .line 224
    .line 225
    if-nez v4, :cond_9

    .line 226
    .line 227
    goto/16 :goto_0

    .line 228
    .line 229
    :cond_9
    return-object v4
.end method

.method public static b(Landroid/content/Context;Ljava/util/Locale;)Lwyx;
    .locals 2

    .line 1
    new-instance v0, Lxad;

    .line 2
    .line 3
    invoke-direct {v0}, Lxad;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lsla;->a(Landroid/content/Context;Ljava/util/Locale;)Ljava/util/List;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {v0, p0}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p1}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const-string p1, "zz"

    .line 18
    .line 19
    invoke-static {p0, p1}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    const-class v1, Lphf;

    .line 30
    .line 31
    invoke-virtual {p0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lphf;

    .line 36
    .line 37
    if-eqz p0, :cond_0

    .line 38
    .line 39
    iget-object p0, p0, Lphf;->a:Lpho;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    const/4 p0, 0x0

    .line 43
    :goto_0
    if-eqz p0, :cond_1

    .line 44
    .line 45
    invoke-interface {p0}, Lpho;->i()Lskw;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    iget-object v1, v1, Lskw;->g:Ljava/lang/String;

    .line 50
    .line 51
    if-eqz v1, :cond_1

    .line 52
    .line 53
    invoke-static {v1, p1}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    if-eqz p1, :cond_1

    .line 58
    .line 59
    invoke-interface {p0}, Lpho;->h()Lskw;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    invoke-virtual {p0}, Lskw;->t()Ljava/util/Locale;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    invoke-virtual {v0, p0}, Lxad;->h(Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    :cond_1
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-virtual {p0}, Lwyn;->g()Lwyx;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    return-object p0
.end method
