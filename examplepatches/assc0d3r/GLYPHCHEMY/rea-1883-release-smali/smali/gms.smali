.class public final synthetic Lgms;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;II)V
    .locals 0

    .line 1
    iput p3, p0, Lgms;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgms;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput p2, p0, Lgms;->a:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 12

    .line 1
    iget v0, p0, Lgms;->$cid:I

    .line 2
    .line 3
    const-string v1, "EmojiSuperpacksManager.java"

    .line 4
    .line 5
    const-string v2, "syncAndGetPacks"

    .line 6
    .line 7
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/data/emoji/search/EmojiSuperpacksManager"

    .line 8
    .line 9
    if-eqz v0, :cond_4

    .line 10
    .line 11
    const/4 v4, 0x1

    .line 12
    if-eq v0, v4, :cond_3

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    const/4 v2, 0x0

    .line 16
    if-eq v0, v1, :cond_2

    .line 17
    .line 18
    const/4 v1, 0x3

    .line 19
    if-eq v0, v1, :cond_1

    .line 20
    .line 21
    const/4 v1, 0x4

    .line 22
    if-eq v0, v1, :cond_0

    .line 23
    .line 24
    check-cast p1, Lqxf;

    .line 25
    .line 26
    iget v0, p0, Lgms;->a:I

    .line 27
    .line 28
    iget-object p0, p0, Lgms;->b:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p0, Landroid/view/View;

    .line 31
    .line 32
    invoke-interface {p1, p0, v0}, Lqxf;->n(Landroid/view/View;I)V

    .line 33
    .line 34
    .line 35
    return-void

    .line 36
    :cond_0
    check-cast p1, Lqhs;

    .line 37
    .line 38
    iget v0, p0, Lgms;->a:I

    .line 39
    .line 40
    iget-object p0, p0, Lgms;->b:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Ljava/lang/String;

    .line 43
    .line 44
    invoke-interface {p1, p0, v0}, Lqhs;->d(Ljava/lang/String;I)V

    .line 45
    .line 46
    .line 47
    return-void

    .line 48
    :cond_1
    sget-object v0, Lnul;->a:Lxhg;

    .line 49
    .line 50
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object v5

    .line 54
    const/16 v10, 0x133

    .line 55
    .line 56
    const-string v11, "EmojiKitchenDataMddDownloader.java"

    .line 57
    .line 58
    const-string v7, "The initialization is cancelled."

    .line 59
    .line 60
    const-string v8, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataMddDownloader"

    .line 61
    .line 62
    const-string v9, "initInBackgroundAndAddCallback"

    .line 63
    .line 64
    move-object v6, p1

    .line 65
    invoke-static/range {v5 .. v11}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 66
    .line 67
    .line 68
    sget-object p1, Lntv;->c:Lntv;

    .line 69
    .line 70
    new-array v0, v4, [Ljava/lang/Object;

    .line 71
    .line 72
    sget-object v1, Lntw;->d:Lntw;

    .line 73
    .line 74
    aput-object v1, v0, v2

    .line 75
    .line 76
    iget-object v1, p0, Lgms;->b:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast v1, Lnul;

    .line 79
    .line 80
    iget-object v1, v1, Lnul;->j:Lqhw;

    .line 81
    .line 82
    invoke-interface {v1, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    iget p0, p0, Lgms;->a:I

    .line 86
    .line 87
    sget-object p1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 88
    .line 89
    const-string v0, "Cancelled database initialization (dataVersion=%d)."

    .line 90
    .line 91
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    invoke-virtual {p1, v0, p0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    return-void

    .line 99
    :cond_2
    move-object v6, p1

    .line 100
    move-object v11, v6

    .line 101
    check-cast v11, Ljava/lang/Throwable;

    .line 102
    .line 103
    sget-object p1, Lnul;->a:Lxhg;

    .line 104
    .line 105
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object v5

    .line 109
    const/16 v9, 0x128

    .line 110
    .line 111
    const-string v10, "EmojiKitchenDataMddDownloader.java"

    .line 112
    .line 113
    const-string v6, "The initialization failed."

    .line 114
    .line 115
    const-string v7, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataMddDownloader"

    .line 116
    .line 117
    const-string v8, "initInBackgroundAndAddCallback"

    .line 118
    .line 119
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 120
    .line 121
    .line 122
    sget-object p1, Lntv;->c:Lntv;

    .line 123
    .line 124
    new-array v0, v4, [Ljava/lang/Object;

    .line 125
    .line 126
    sget-object v1, Lntw;->c:Lntw;

    .line 127
    .line 128
    aput-object v1, v0, v2

    .line 129
    .line 130
    iget-object v1, p0, Lgms;->b:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast v1, Lnul;

    .line 133
    .line 134
    iget-object v1, v1, Lnul;->j:Lqhw;

    .line 135
    .line 136
    invoke-interface {v1, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    iget p0, p0, Lgms;->a:I

    .line 140
    .line 141
    sget-object p1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 142
    .line 143
    const-string v0, "Failed to initialize database (dataVersion=%d, error=%s)."

    .line 144
    .line 145
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    invoke-virtual {p1, v0, p0, v11}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 150
    .line 151
    .line 152
    goto :goto_0

    .line 153
    :cond_3
    move-object v6, p1

    .line 154
    move-object p1, v6

    .line 155
    check-cast p1, Ljava/lang/Throwable;

    .line 156
    .line 157
    sget-object v0, Lgmu;->a:Lxhg;

    .line 158
    .line 159
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    check-cast v0, Lxhd;

    .line 164
    .line 165
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    check-cast v0, Lxhd;

    .line 170
    .line 171
    const/16 v4, 0x1e3

    .line 172
    .line 173
    invoke-interface {v0, v3, v2, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    check-cast v0, Lxhd;

    .line 178
    .line 179
    iget v1, p0, Lgms;->a:I

    .line 180
    .line 181
    const-string v2, "triggerSync(%s) : canceled"

    .line 182
    .line 183
    invoke-interface {v0, v2, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 184
    .line 185
    .line 186
    iget-object p0, p0, Lgms;->b:Ljava/lang/Object;

    .line 187
    .line 188
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    check-cast p0, Lgmu;

    .line 193
    .line 194
    iget-object p0, p0, Lgmu;->l:Locc;

    .line 195
    .line 196
    const-string v1, "triggerSync canceled: #=%s, exception=%s"

    .line 197
    .line 198
    invoke-virtual {p0, v1, v0, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 199
    .line 200
    .line 201
    goto :goto_0

    .line 202
    :cond_4
    move-object v6, p1

    .line 203
    move-object p1, v6

    .line 204
    check-cast p1, Ljava/lang/Throwable;

    .line 205
    .line 206
    sget-object v0, Lgmu;->a:Lxhg;

    .line 207
    .line 208
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    check-cast v0, Lxhd;

    .line 213
    .line 214
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    check-cast v0, Lxhd;

    .line 219
    .line 220
    const/16 v4, 0x1db

    .line 221
    .line 222
    invoke-interface {v0, v3, v2, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    check-cast v0, Lxhd;

    .line 227
    .line 228
    iget v1, p0, Lgms;->a:I

    .line 229
    .line 230
    const-string v2, "triggerSync(%s) : Failed to obtain model."

    .line 231
    .line 232
    invoke-interface {v0, v2, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 233
    .line 234
    .line 235
    iget-object p0, p0, Lgms;->b:Ljava/lang/Object;

    .line 236
    .line 237
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 238
    .line 239
    .line 240
    move-result-object v0

    .line 241
    check-cast p0, Lgmu;

    .line 242
    .line 243
    iget-object p0, p0, Lgmu;->l:Locc;

    .line 244
    .line 245
    const-string v1, "triggerSync failure: #=%s, exception=%s"

    .line 246
    .line 247
    invoke-virtual {p0, v1, v0, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 248
    .line 249
    .line 250
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 2

    .line 1
    iget v0, p0, Lgms;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_2

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    goto :goto_0

    .line 37
    :cond_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    goto :goto_0

    .line 42
    :cond_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    :goto_0
    return-object p0
.end method
