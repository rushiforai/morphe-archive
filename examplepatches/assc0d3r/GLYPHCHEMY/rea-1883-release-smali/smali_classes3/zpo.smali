.class public final synthetic Lzpo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Predicate;


# instance fields
.field public final synthetic a:Lzpp;

.field public final synthetic b:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Lzpp;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lzpo;->a:Lzpp;

    .line 5
    .line 6
    iput-object p2, p0, Lzpo;->b:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic and(Ljava/util/function/Predicate;)Ljava/util/function/Predicate;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Predicate$-CC;->$default$and(Ljava/util/function/Predicate;Ljava/util/function/Predicate;)Ljava/util/function/Predicate;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic negate()Ljava/util/function/Predicate;
    .locals 0

    .line 1
    invoke-static {p0}, Lj$/util/function/Predicate$-CC;->$default$negate(Ljava/util/function/Predicate;)Ljava/util/function/Predicate;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic or(Ljava/util/function/Predicate;)Ljava/util/function/Predicate;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Predicate$-CC;->$default$or(Ljava/util/function/Predicate;Ljava/util/function/Predicate;)Ljava/util/function/Predicate;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final test(Ljava/lang/Object;)Z
    .locals 9

    .line 1
    check-cast p1, Lzpy;

    .line 2
    .line 3
    iget v0, p1, Lzpy;->b:I

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    and-int/2addr v0, v1

    .line 7
    if-eqz v0, :cond_12

    .line 8
    .line 9
    iget-object p1, p1, Lzpy;->c:Lzqa;

    .line 10
    .line 11
    if-nez p1, :cond_0

    .line 12
    .line 13
    sget-object p1, Lzqa;->a:Lzqa;

    .line 14
    .line 15
    :cond_0
    iget-object v0, p0, Lzpo;->a:Lzpp;

    .line 16
    .line 17
    iget v2, p1, Lzqa;->b:I

    .line 18
    .line 19
    and-int/2addr v2, v1

    .line 20
    const/4 v3, 0x4

    .line 21
    const/4 v4, 0x3

    .line 22
    const/4 v5, 0x2

    .line 23
    const/4 v6, 0x0

    .line 24
    if-eqz v2, :cond_4

    .line 25
    .line 26
    invoke-virtual {v0}, Lzpp;->b()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    add-int/lit8 v2, v2, -0x2

    .line 31
    .line 32
    if-eq v2, v4, :cond_2

    .line 33
    .line 34
    if-eq v2, v3, :cond_1

    .line 35
    .line 36
    move v2, v5

    .line 37
    goto :goto_0

    .line 38
    :cond_1
    move v2, v3

    .line 39
    goto :goto_0

    .line 40
    :cond_2
    move v2, v4

    .line 41
    :goto_0
    iget v7, p1, Lzqa;->c:I

    .line 42
    .line 43
    invoke-static {v7}, La;->au(I)I

    .line 44
    .line 45
    .line 46
    move-result v7

    .line 47
    if-nez v7, :cond_3

    .line 48
    .line 49
    move v7, v1

    .line 50
    :cond_3
    if-ne v2, v7, :cond_11

    .line 51
    .line 52
    :cond_4
    iget v2, p1, Lzqa;->b:I

    .line 53
    .line 54
    and-int/2addr v2, v5

    .line 55
    const/4 v7, 0x5

    .line 56
    if-eqz v2, :cond_9

    .line 57
    .line 58
    iget-object v2, v0, Lzpp;->c:Lzpm;

    .line 59
    .line 60
    invoke-virtual {v2}, Lzpm;->a()I

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    iget v8, p1, Lzqa;->d:I

    .line 65
    .line 66
    invoke-static {v8}, La;->aw(I)I

    .line 67
    .line 68
    .line 69
    move-result v8

    .line 70
    if-nez v8, :cond_5

    .line 71
    .line 72
    move v8, v1

    .line 73
    :cond_5
    if-ne v8, v5, :cond_6

    .line 74
    .line 75
    if-ne v2, v1, :cond_11

    .line 76
    .line 77
    move v2, v1

    .line 78
    move v8, v5

    .line 79
    :cond_6
    if-ne v8, v3, :cond_7

    .line 80
    .line 81
    if-eq v2, v1, :cond_11

    .line 82
    .line 83
    :cond_7
    if-ne v8, v4, :cond_8

    .line 84
    .line 85
    if-ne v2, v5, :cond_11

    .line 86
    .line 87
    :cond_8
    if-ne v8, v7, :cond_9

    .line 88
    .line 89
    if-ne v2, v4, :cond_11

    .line 90
    .line 91
    :cond_9
    iget v2, p1, Lzqa;->b:I

    .line 92
    .line 93
    and-int/2addr v2, v3

    .line 94
    if-eqz v2, :cond_d

    .line 95
    .line 96
    invoke-virtual {v0}, Lzpp;->a()I

    .line 97
    .line 98
    .line 99
    move-result v2

    .line 100
    iget v8, p1, Lzqa;->e:I

    .line 101
    .line 102
    invoke-static {v8}, La;->aw(I)I

    .line 103
    .line 104
    .line 105
    move-result v8

    .line 106
    if-nez v8, :cond_a

    .line 107
    .line 108
    move v8, v1

    .line 109
    :cond_a
    add-int/lit8 v8, v8, -0x2

    .line 110
    .line 111
    if-eq v8, v1, :cond_c

    .line 112
    .line 113
    const/4 v3, 0x6

    .line 114
    if-eq v8, v5, :cond_b

    .line 115
    .line 116
    if-ne v8, v4, :cond_d

    .line 117
    .line 118
    if-eq v2, v3, :cond_d

    .line 119
    .line 120
    goto/16 :goto_2

    .line 121
    .line 122
    :cond_b
    if-eq v2, v7, :cond_d

    .line 123
    .line 124
    if-eq v2, v3, :cond_d

    .line 125
    .line 126
    goto/16 :goto_2

    .line 127
    .line 128
    :cond_c
    if-eq v2, v3, :cond_d

    .line 129
    .line 130
    if-ne v2, v4, :cond_11

    .line 131
    .line 132
    :cond_d
    iget-object p0, p0, Lzpo;->b:Ljava/lang/String;

    .line 133
    .line 134
    iget v2, p1, Lzqa;->b:I

    .line 135
    .line 136
    and-int/lit8 v2, v2, 0x8

    .line 137
    .line 138
    if-eqz v2, :cond_f

    .line 139
    .line 140
    invoke-static {p0}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 141
    .line 142
    .line 143
    move-result v2

    .line 144
    if-eqz v2, :cond_e

    .line 145
    .line 146
    move v2, v6

    .line 147
    goto :goto_1

    .line 148
    :cond_e
    sget-object v2, Lwqj;->b:Lwqk;

    .line 149
    .line 150
    invoke-static {v2}, Lwsg;->c(Lwqk;)Lwsg;

    .line 151
    .line 152
    .line 153
    move-result-object v2

    .line 154
    invoke-virtual {v2}, Lwsg;->a()Lwsg;

    .line 155
    .line 156
    .line 157
    move-result-object v2

    .line 158
    invoke-virtual {v2, p0}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 159
    .line 160
    .line 161
    move-result-object v2

    .line 162
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 163
    .line 164
    .line 165
    move-result v2

    .line 166
    :goto_1
    iget v3, p1, Lzqa;->f:I

    .line 167
    .line 168
    if-gt v2, v3, :cond_11

    .line 169
    .line 170
    :cond_f
    iget-object v2, p1, Lzqa;->g:Laaxu;

    .line 171
    .line 172
    invoke-interface {v2}, Laaxu;->size()I

    .line 173
    .line 174
    .line 175
    move-result v2

    .line 176
    if-lez v2, :cond_12

    .line 177
    .line 178
    iget-object p1, p1, Lzqa;->g:Laaxu;

    .line 179
    .line 180
    invoke-static {p0}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 181
    .line 182
    .line 183
    move-result v2

    .line 184
    const-string v3, "unknown"

    .line 185
    .line 186
    if-nez v2, :cond_10

    .line 187
    .line 188
    iget-object v0, v0, Lzpp;->b:Landroid/content/Context;

    .line 189
    .line 190
    invoke-static {}, Lk$$ExternalSyntheticApiModelOutline1;->m$1()Ljava/lang/Class;

    .line 191
    .line 192
    .line 193
    move-result-object v2

    .line 194
    invoke-virtual {v0, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    invoke-static {v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/view/textclassifier/TextClassificationManager;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    if-eqz v0, :cond_10

    .line 203
    .line 204
    invoke-static {v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/textclassifier/TextClassificationManager;)Landroid/view/textclassifier/TextClassifier;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    new-instance v2, Landroid/view/textclassifier/TextLanguage$Request$Builder;

    .line 209
    .line 210
    invoke-direct {v2, p0}, Landroid/view/textclassifier/TextLanguage$Request$Builder;-><init>(Ljava/lang/CharSequence;)V

    .line 211
    .line 212
    .line 213
    invoke-static {v2}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextLanguage$Request$Builder;)Landroid/view/textclassifier/TextLanguage$Request;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    invoke-static {v0, p0}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextClassifier;Landroid/view/textclassifier/TextLanguage$Request;)Landroid/view/textclassifier/TextLanguage;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    invoke-static {p0}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextLanguage;)I

    .line 222
    .line 223
    .line 224
    move-result v0

    .line 225
    if-lez v0, :cond_10

    .line 226
    .line 227
    invoke-static {p0, v6}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/textclassifier/TextLanguage;I)Landroid/icu/util/ULocale;

    .line 228
    .line 229
    .line 230
    move-result-object p0

    .line 231
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/util/ULocale;)Ljava/lang/String;

    .line 232
    .line 233
    .line 234
    move-result-object v3

    .line 235
    :cond_10
    invoke-interface {p1, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 236
    .line 237
    .line 238
    move-result p0

    .line 239
    if-nez p0, :cond_12

    .line 240
    .line 241
    :cond_11
    :goto_2
    move v1, v6

    .line 242
    :cond_12
    return v1
.end method
