.class public final Lnva;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lntb;
.implements Lobz;


# static fields
.field public static final a:Lxhg;

.field private static final d:Lwsg;


# instance fields
.field public final b:Lnun;

.field public final c:Lyce;

.field private final e:Lyce;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/SqliteContentFetcher"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnva;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "_"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {v0}, Lwsg;->e(Ljava/util/regex/Pattern;)Lwsg;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lnva;->d:Lwsg;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 3

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 6
    .line 7
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iget-object v1, v1, Lnqa;->b:Lycf;

    .line 12
    .line 13
    new-instance v2, Lnun;

    .line 14
    .line 15
    invoke-direct {v2, p1, p2}, Lnun;-><init>(Landroid/content/Context;Lqhw;)V

    .line 16
    .line 17
    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    iput-object v0, p0, Lnva;->e:Lyce;

    .line 22
    .line 23
    iput-object v1, p0, Lnva;->c:Lyce;

    .line 24
    .line 25
    iput-object v2, p0, Lnva;->b:Lnun;

    .line 26
    .line 27
    return-void
.end method

.method public static a(Lnue;Ljava/lang/String;)Lwrk;
    .locals 4

    .line 1
    sget-object v0, Lnva;->d:Lwsg;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/4 v2, 0x2

    .line 12
    if-ne v1, v2, :cond_1

    .line 13
    .line 14
    iget-object p1, p0, Lnue;->c:Lwze;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Ljava/lang/String;

    .line 22
    .line 23
    invoke-virtual {p1, v1, v1}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Ljava/lang/String;

    .line 28
    .line 29
    const/4 v2, 0x1

    .line 30
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Ljava/lang/String;

    .line 35
    .line 36
    invoke-virtual {p1, v0, v0}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    check-cast p1, Ljava/lang/String;

    .line 41
    .line 42
    iget-object p0, p0, Lnue;->d:Lxaf;

    .line 43
    .line 44
    invoke-virtual {p0, v1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-eqz v0, :cond_0

    .line 49
    .line 50
    invoke-virtual {p0, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    move-result p0

    .line 54
    if-eqz p0, :cond_0

    .line 55
    .line 56
    new-instance p0, Landroid/util/Pair;

    .line 57
    .line 58
    invoke-direct {p0, v1, p1}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    new-instance p1, Lwrt;

    .line 62
    .line 63
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_0
    sget-object p1, Lwpr;->a:Lwpr;

    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_1
    sget-object p0, Lnva;->a:Lxhg;

    .line 71
    .line 72
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    check-cast p0, Lxhd;

    .line 77
    .line 78
    const/16 v0, 0x1cb

    .line 79
    .line 80
    const-string v1, "SqliteContentFetcher.java"

    .line 81
    .line 82
    const-string v2, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/SqliteContentFetcher"

    .line 83
    .line 84
    const-string v3, "getValidEmojiPairFromMixedEmoji"

    .line 85
    .line 86
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    check-cast p0, Lxhd;

    .line 91
    .line 92
    const-string v0, "Invalid keyword for fetching mixed EK: %s"

    .line 93
    .line 94
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 95
    .line 96
    .line 97
    sget-object p1, Lwpr;->a:Lwpr;

    .line 98
    .line 99
    :goto_0
    return-object p1
.end method

.method public static l(Lwyx;)Lwyx;
    .locals 10

    .line 1
    invoke-virtual {p0}, Lwyx;->size()I

    .line 2
    .line 3
    .line 4
    new-instance v0, Lwys;

    .line 5
    .line 6
    const/4 v1, 0x4

    .line 7
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 8
    .line 9
    .line 10
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    const/4 v2, 0x0

    .line 15
    :goto_0
    if-ge v2, v1, :cond_1

    .line 16
    .line 17
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    check-cast v3, Lnur;

    .line 22
    .line 23
    iget-object v4, v3, Lnur;->a:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 26
    .line 27
    .line 28
    move-result v5

    .line 29
    if-nez v5, :cond_0

    .line 30
    .line 31
    iget-object v5, v3, Lnur;->b:Ljava/lang/String;

    .line 32
    .line 33
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v6

    .line 37
    if-nez v6, :cond_0

    .line 38
    .line 39
    invoke-static {}, Lozf;->a()Loze;

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    new-instance v7, Ljava/lang/StringBuilder;

    .line 44
    .line 45
    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    const/16 v8, 0x23

    .line 52
    .line 53
    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v7

    .line 63
    invoke-virtual {v6, v7}, Loze;->k(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    iget v7, v3, Lnur;->d:I

    .line 67
    .line 68
    invoke-virtual {v6, v7}, Loze;->v(I)V

    .line 69
    .line 70
    .line 71
    iget v7, v3, Lnur;->e:I

    .line 72
    .line 73
    invoke-virtual {v6, v7}, Loze;->j(I)V

    .line 74
    .line 75
    .line 76
    iget-object v7, v3, Lnur;->c:Ljava/lang/String;

    .line 77
    .line 78
    invoke-static {v4}, Lnva;->m(Ljava/lang/String;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v4

    .line 82
    invoke-static {v5}, Lnva;->m(Ljava/lang/String;)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v5

    .line 86
    new-instance v8, Ljava/lang/StringBuilder;

    .line 87
    .line 88
    const-string v9, "https://www.gstatic.com/android/keyboard/emojikitchen/"

    .line 89
    .line 90
    invoke-direct {v8, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 94
    .line 95
    .line 96
    const/16 v7, 0x2f

    .line 97
    .line 98
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 102
    .line 103
    .line 104
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    const/16 v4, 0x5f

    .line 111
    .line 112
    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    const-string v4, ".png"

    .line 119
    .line 120
    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v4

    .line 127
    invoke-static {v4}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 128
    .line 129
    .line 130
    move-result-object v4

    .line 131
    invoke-virtual {v6, v4}, Loze;->l(Landroid/net/Uri;)V

    .line 132
    .line 133
    .line 134
    sget-object v4, Lxri;->h:Lxri;

    .line 135
    .line 136
    invoke-virtual {v6, v4}, Loze;->g(Lxri;)V

    .line 137
    .line 138
    .line 139
    const-string v4, "sticker"

    .line 140
    .line 141
    invoke-virtual {v6, v4}, Loze;->s(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    sget-object v4, Lqnz;->f:Lqnz;

    .line 145
    .line 146
    iput-object v4, v6, Loze;->f:Lqnz;

    .line 147
    .line 148
    iget v4, v3, Lnur;->l:I

    .line 149
    .line 150
    invoke-virtual {v6, v4}, Loze;->h(I)V

    .line 151
    .line 152
    .line 153
    iget v4, v3, Lnur;->m:I

    .line 154
    .line 155
    invoke-virtual {v6, v4}, Loze;->e(I)V

    .line 156
    .line 157
    .line 158
    iget v4, v3, Lnur;->n:I

    .line 159
    .line 160
    invoke-virtual {v6, v4}, Loze;->p(I)V

    .line 161
    .line 162
    .line 163
    iget v4, v3, Lnur;->o:F

    .line 164
    .line 165
    invoke-virtual {v6, v4}, Loze;->u(F)V

    .line 166
    .line 167
    .line 168
    iget v4, v3, Lnur;->p:F

    .line 169
    .line 170
    invoke-virtual {v6, v4}, Loze;->m(F)V

    .line 171
    .line 172
    .line 173
    iget v3, v3, Lnur;->k:F

    .line 174
    .line 175
    invoke-virtual {v6, v3}, Loze;->q(F)V

    .line 176
    .line 177
    .line 178
    invoke-virtual {v6}, Loze;->a()Lozf;

    .line 179
    .line 180
    .line 181
    move-result-object v3

    .line 182
    invoke-virtual {v0, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    goto :goto_1

    .line 186
    :cond_0
    sget-object v4, Lnva;->a:Lxhg;

    .line 187
    .line 188
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 189
    .line 190
    .line 191
    move-result-object v4

    .line 192
    check-cast v4, Lxhd;

    .line 193
    .line 194
    const/16 v5, 0x10d

    .line 195
    .line 196
    const-string v6, "SqliteContentFetcher.java"

    .line 197
    .line 198
    const-string v7, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/SqliteContentFetcher"

    .line 199
    .line 200
    const-string v8, "convertEmojiKitchenImages"

    .line 201
    .line 202
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 203
    .line 204
    .line 205
    move-result-object v4

    .line 206
    check-cast v4, Lxhd;

    .line 207
    .line 208
    const-string v5, "Failed to get emoji kitchen url for image: %s"

    .line 209
    .line 210
    invoke-interface {v4, v5, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 211
    .line 212
    .line 213
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 214
    .line 215
    goto/16 :goto_0

    .line 216
    .line 217
    :cond_1
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    return-object p0
.end method

.method public static m(Ljava/lang/String;)Ljava/lang/String;
    .locals 6

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    move v2, v1

    .line 9
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    if-ge v2, v3, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0, v2}, Ljava/lang/String;->codePointAt(I)I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    const/4 v5, 0x1

    .line 24
    new-array v5, v5, [Ljava/lang/Object;

    .line 25
    .line 26
    aput-object v4, v5, v1

    .line 27
    .line 28
    const-string v4, "u%x"

    .line 29
    .line 30
    invoke-static {v4, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    invoke-virtual {v0, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    invoke-static {v3}, Ljava/lang/Character;->charCount(I)I

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    add-int/2addr v2, v3

    .line 42
    goto :goto_0

    .line 43
    :cond_0
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    new-instance v0, Ljava/lang/StringBuilder;

    .line 48
    .line 49
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p0, v1}, Lwyx;->E(I)Lxfp;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    if-eqz v1, :cond_1

    .line 61
    .line 62
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    check-cast v1, Ljava/lang/CharSequence;

    .line 67
    .line 68
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    if-eqz v1, :cond_1

    .line 76
    .line 77
    const-string v1, "-"

    .line 78
    .line 79
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    check-cast v1, Ljava/lang/CharSequence;

    .line 87
    .line 88
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 89
    .line 90
    .line 91
    goto :goto_1

    .line 92
    :cond_1
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    return-object p0
.end method

.method public static n()Lycb;
    .locals 2

    .line 1
    sget-object v0, Lxed;->a:Lwyx;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lybx;->a:Lycb;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    new-instance v1, Lybx;

    .line 9
    .line 10
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    move-object v0, v1

    .line 14
    :goto_0
    return-object v0
.end method


# virtual methods
.method public final b(Ljava/lang/String;)Lorm;
    .locals 3

    .line 1
    iget-object v0, p0, Lnva;->b:Lnun;

    .line 2
    .line 3
    invoke-virtual {v0}, Lnun;->a()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Ljzj;

    .line 8
    .line 9
    const/16 v2, 0xf

    .line 10
    .line 11
    invoke-direct {v1, p1, v2}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lnva;->c:Lyce;

    .line 15
    .line 16
    invoke-virtual {v0, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public final c(Ljava/lang/String;)Lorm;
    .locals 3

    .line 1
    iget-object v0, p0, Lnva;->b:Lnun;

    .line 2
    .line 3
    invoke-virtual {v0}, Lnun;->a()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Ljzj;

    .line 8
    .line 9
    const/16 v2, 0xe

    .line 10
    .line 11
    invoke-direct {v1, p1, v2}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lnva;->c:Lyce;

    .line 15
    .line 16
    invoke-virtual {v0, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Lnva;->b:Lnun;

    .line 2
    .line 3
    invoke-virtual {p0}, Lnun;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Ljava/lang/String;)Lorm;
    .locals 2

    .line 1
    iget-object v0, p0, Lnva;->b:Lnun;

    .line 2
    .line 3
    invoke-virtual {v0}, Lnun;->a()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lnuy;

    .line 8
    .line 9
    invoke-direct {v1, p0, p1}, Lnuy;-><init>(Lnva;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lnva;->e:Lyce;

    .line 13
    .line 14
    invoke-virtual {v0, v1, p0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnva;->b:Lnun;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lnun;->dump(Landroid/util/Printer;Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 7
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e(Lwyx;Ljava/lang/String;I)Lorm;
    .locals 2

    .line 1
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    if-nez p2, :cond_0

    .line 6
    .line 7
    if-lez p3, :cond_0

    .line 8
    .line 9
    iget-object p2, p0, Lnva;->b:Lnun;

    .line 10
    .line 11
    invoke-virtual {p2}, Lnun;->a()Lorm;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    new-instance v0, Lgae;

    .line 16
    .line 17
    const/4 v1, 0x5

    .line 18
    invoke-direct {v0, p0, p1, p3, v1}, Lgae;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lnva;->e:Lyce;

    .line 22
    .line 23
    invoke-virtual {p2, v0, p0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    sget-object p0, Lxed;->a:Lwyx;

    .line 29
    .line 30
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    :goto_0
    return-object p0
.end method

.method public final f()Lorm;
    .locals 3

    .line 1
    iget-object v0, p0, Lnva;->b:Lnun;

    .line 2
    .line 3
    invoke-virtual {v0}, Lnun;->a()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lnta;

    .line 8
    .line 9
    const/16 v2, 0x8

    .line 10
    .line 11
    invoke-direct {v1, v2}, Lnta;-><init>(I)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lnva;->c:Lyce;

    .line 15
    .line 16
    invoke-virtual {v0, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public final g(I)Lorm;
    .locals 3

    .line 1
    if-gtz p1, :cond_0

    .line 2
    .line 3
    sget-object p0, Lxed;->a:Lwyx;

    .line 4
    .line 5
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lnva;->b:Lnun;

    .line 11
    .line 12
    invoke-virtual {v0}, Lnun;->a()Lorm;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    new-instance v1, Lfnw;

    .line 17
    .line 18
    const/4 v2, 0x3

    .line 19
    invoke-direct {v1, p0, p1, v2}, Lfnw;-><init>(Ljava/lang/Object;II)V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Lnva;->e:Lyce;

    .line 23
    .line 24
    invoke-virtual {v0, v1, p0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :goto_0
    return-object p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final h()Lorm;
    .locals 3

    .line 1
    iget-object v0, p0, Lnva;->b:Lnun;

    .line 2
    .line 3
    invoke-virtual {v0}, Lnun;->a()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lnta;

    .line 8
    .line 9
    const/4 v2, 0x7

    .line 10
    invoke-direct {v1, v2}, Lnta;-><init>(I)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lnva;->c:Lyce;

    .line 14
    .line 15
    invoke-virtual {v0, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final i()Lorm;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lnva;->k()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final j()Lorm;
    .locals 3

    .line 1
    iget-object v0, p0, Lnva;->b:Lnun;

    .line 2
    .line 3
    invoke-virtual {v0}, Lnun;->a()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lnta;

    .line 8
    .line 9
    const/4 v2, 0x6

    .line 10
    invoke-direct {v1, v2}, Lnta;-><init>(I)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lnva;->c:Lyce;

    .line 14
    .line 15
    invoke-virtual {v0, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final k()Lorm;
    .locals 3

    .line 1
    iget-object p0, p0, Lnva;->b:Lnun;

    .line 2
    .line 3
    invoke-virtual {p0}, Lnun;->b()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lgeg;

    .line 8
    .line 9
    const/16 v2, 0xc

    .line 10
    .line 11
    invoke-direct {v1, p0, v2}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    sget-object p0, Lyav;->a:Lyav;

    .line 15
    .line 16
    invoke-virtual {v0, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
