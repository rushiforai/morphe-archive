.class public final Lfbh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lwze;

.field public static final c:Lwze;

.field public static final d:Lwze;

.field private static final u:Lwze;


# instance fields
.field public final e:Landroid/content/Context;

.field public final f:Lqhs;

.field g:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

.field public final h:Lqzm;

.field public final i:Lgsq;

.field j:Ljava/lang/String;

.field public final k:Ljava/util/Map;

.field l:Z

.field m:Z

.field public n:Lxuz;

.field public o:Lxuy;

.field public p:Lxuy;

.field public q:Ljava/lang/String;

.field public r:Z

.field public s:Z

.field public final t:Laawz;

.field private final v:Lnch;

.field private w:Lqia;

.field private final x:Lphq;


# direct methods
.method static constructor <clinit>()V
    .locals 10

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/metrics/LatinMetricsProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfbh;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lxuz;->b:Lxuz;

    .line 10
    .line 11
    sget-object v1, Lxuz;->d:Lxuz;

    .line 12
    .line 13
    const-string v2, "first_run_pages"

    .line 14
    .line 15
    const-string v3, "activation_pages"

    .line 16
    .line 17
    invoke-static {v2, v0, v3, v1}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sput-object v0, Lfbh;->b:Lwze;

    .line 22
    .line 23
    sget-object v5, Lxuy;->b:Lxuy;

    .line 24
    .line 25
    sget-object v7, Lxuy;->c:Lxuy;

    .line 26
    .line 27
    const-string v8, "first_run_page_done"

    .line 28
    .line 29
    sget-object v9, Lxuy;->e:Lxuy;

    .line 30
    .line 31
    const-string v4, "first_run_page_enable"

    .line 32
    .line 33
    const-string v6, "first_run_page_select_input_method"

    .line 34
    .line 35
    invoke-static/range {v4 .. v9}, Lwze;->m(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Lfbh;->u:Lwze;

    .line 40
    .line 41
    sget-object v0, Lxuz;->b:Lxuz;

    .line 42
    .line 43
    const/4 v1, 0x3

    .line 44
    new-array v1, v1, [Lxuy;

    .line 45
    .line 46
    sget-object v4, Lxuy;->b:Lxuy;

    .line 47
    .line 48
    const/4 v5, 0x0

    .line 49
    aput-object v4, v1, v5

    .line 50
    .line 51
    sget-object v6, Lxuy;->c:Lxuy;

    .line 52
    .line 53
    const/4 v7, 0x1

    .line 54
    aput-object v6, v1, v7

    .line 55
    .line 56
    sget-object v8, Lxuy;->e:Lxuy;

    .line 57
    .line 58
    const/4 v9, 0x2

    .line 59
    aput-object v8, v1, v9

    .line 60
    .line 61
    sget-object v8, Lxuz;->d:Lxuz;

    .line 62
    .line 63
    new-array v9, v9, [Lxuy;

    .line 64
    .line 65
    aput-object v4, v9, v5

    .line 66
    .line 67
    aput-object v6, v9, v7

    .line 68
    .line 69
    invoke-static {v0, v1, v8, v9}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    sput-object v0, Lfbh;->c:Lwze;

    .line 74
    .line 75
    const-string v0, "SetupWizard.AllPages"

    .line 76
    .line 77
    const-string v1, "SetupWizard.ActivationPages"

    .line 78
    .line 79
    invoke-static {v2, v0, v3, v1}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    sput-object v0, Lfbh;->d:Lwze;

    .line 84
    .line 85
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhs;)V
    .locals 4

    .line 1
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p1}, Lncg;->a(Landroid/content/Context;)Lnch;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    sget-object v2, Lxqz;->a:Lxqz;

    .line 13
    .line 14
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    iput-object v2, p0, Lfbh;->t:Laawz;

    .line 19
    .line 20
    new-instance v2, Ljava/util/HashMap;

    .line 21
    .line 22
    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object v2, p0, Lfbh;->k:Ljava/util/Map;

    .line 26
    .line 27
    sget-object v3, Lxuz;->a:Lxuz;

    .line 28
    .line 29
    iput-object v3, p0, Lfbh;->n:Lxuz;

    .line 30
    .line 31
    sget-object v3, Lxuy;->a:Lxuy;

    .line 32
    .line 33
    iput-object v3, p0, Lfbh;->o:Lxuy;

    .line 34
    .line 35
    iput-object v3, p0, Lfbh;->p:Lxuy;

    .line 36
    .line 37
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    iput-object v3, p0, Lfbh;->e:Landroid/content/Context;

    .line 42
    .line 43
    iput-object p2, p0, Lfbh;->f:Lqhs;

    .line 44
    .line 45
    iput-object v1, p0, Lfbh;->v:Lnch;

    .line 46
    .line 47
    iput-object v0, p0, Lfbh;->h:Lqzm;

    .line 48
    .line 49
    invoke-static {p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 50
    .line 51
    .line 52
    move-result-object p2

    .line 53
    iput-object p2, p0, Lfbh;->x:Lphq;

    .line 54
    .line 55
    invoke-static {p1}, Lgta;->a(Landroid/content/Context;)Lgta;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    iget-object p1, p1, Lgta;->e:Lgsq;

    .line 60
    .line 61
    iput-object p1, p0, Lfbh;->i:Lgsq;

    .line 62
    .line 63
    sget-object p1, Lrod;->a:Lxhg;

    .line 64
    .line 65
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    const p2, 0x7f140b03

    .line 70
    .line 71
    .line 72
    invoke-virtual {p1, p2}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    sget-object p2, Lrod;->b:Lrod;

    .line 77
    .line 78
    invoke-virtual {p2, p1}, Lrod;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    iput-object p1, p0, Lfbh;->j:Ljava/lang/String;

    .line 83
    .line 84
    invoke-interface {v2}, Ljava/util/Map;->isEmpty()Z

    .line 85
    .line 86
    .line 87
    move-result p0

    .line 88
    if-eqz p0, :cond_0

    .line 89
    .line 90
    const p0, 0x7f14095c

    .line 91
    .line 92
    .line 93
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    sget-object p1, Lxuw;->c:Lxuw;

    .line 98
    .line 99
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    const p0, 0x7f140a82

    .line 103
    .line 104
    .line 105
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    sget-object p1, Lxuw;->j:Lxuw;

    .line 110
    .line 111
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    const p0, 0x7f140a7d

    .line 115
    .line 116
    .line 117
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    sget-object p1, Lxuw;->k:Lxuw;

    .line 122
    .line 123
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    const p0, 0x7f140a84

    .line 127
    .line 128
    .line 129
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    sget-object p1, Lxuw;->l:Lxuw;

    .line 134
    .line 135
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    const p0, 0x7f140974

    .line 139
    .line 140
    .line 141
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    sget-object p1, Lxuw;->d:Lxuw;

    .line 146
    .line 147
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    const p0, 0x7f140977

    .line 151
    .line 152
    .line 153
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    sget-object p1, Lxuw;->e:Lxuw;

    .line 158
    .line 159
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    const p0, 0x7f140a1c

    .line 163
    .line 164
    .line 165
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    sget-object p1, Lxuw;->f:Lxuw;

    .line 170
    .line 171
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    const p0, 0x7f14093a

    .line 175
    .line 176
    .line 177
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    sget-object p1, Lxuw;->g:Lxuw;

    .line 182
    .line 183
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    const p0, 0x7f140941

    .line 187
    .line 188
    .line 189
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 190
    .line 191
    .line 192
    move-result-object p0

    .line 193
    sget-object p1, Lxuw;->h:Lxuw;

    .line 194
    .line 195
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    const p0, 0x7f140a7f

    .line 199
    .line 200
    .line 201
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    sget-object p1, Lxuw;->i:Lxuw;

    .line 206
    .line 207
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    const p0, 0x7f140939

    .line 211
    .line 212
    .line 213
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    sget-object p1, Lxuw;->m:Lxuw;

    .line 218
    .line 219
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    const p0, 0x7f140975

    .line 223
    .line 224
    .line 225
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    sget-object p1, Lxuw;->n:Lxuw;

    .line 230
    .line 231
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    const p0, 0x7f140958

    .line 235
    .line 236
    .line 237
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    sget-object p1, Lxuw;->o:Lxuw;

    .line 242
    .line 243
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    const p0, 0x7f140962

    .line 247
    .line 248
    .line 249
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    sget-object p1, Lxuw;->p:Lxuw;

    .line 254
    .line 255
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    const p0, 0x7f1409d3

    .line 259
    .line 260
    .line 261
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    sget-object p1, Lxuw;->q:Lxuw;

    .line 266
    .line 267
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    const p0, 0x7f1409ff

    .line 271
    .line 272
    .line 273
    invoke-virtual {v3, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 274
    .line 275
    .line 276
    move-result-object p0

    .line 277
    sget-object p1, Lxuw;->r:Lxuw;

    .line 278
    .line 279
    invoke-interface {v2, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    :cond_0
    return-void
.end method

.method public static c(Lmzp;)Lxph;
    .locals 3

    .line 1
    sget-object v0, Lxph;->a:Lxph;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lxph;

    .line 13
    .line 14
    iget v2, v1, Lxph;->b:I

    .line 15
    .line 16
    or-int/lit8 v2, v2, 0x8

    .line 17
    .line 18
    iput v2, v1, Lxph;->b:I

    .line 19
    .line 20
    const/4 v2, 0x1

    .line 21
    iput-boolean v2, v1, Lxph;->c:Z

    .line 22
    .line 23
    invoke-virtual {v0}, Laawz;->O()V

    .line 24
    .line 25
    .line 26
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 27
    .line 28
    check-cast v1, Lxph;

    .line 29
    .line 30
    iget v2, v1, Lxph;->b:I

    .line 31
    .line 32
    or-int/lit8 v2, v2, 0x10

    .line 33
    .line 34
    iput v2, v1, Lxph;->b:I

    .line 35
    .line 36
    iget-boolean v2, p0, Lmzp;->a:Z

    .line 37
    .line 38
    iput-boolean v2, v1, Lxph;->d:Z

    .line 39
    .line 40
    invoke-virtual {v0}, Laawz;->O()V

    .line 41
    .line 42
    .line 43
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 44
    .line 45
    check-cast v1, Lxph;

    .line 46
    .line 47
    iget v2, v1, Lxph;->b:I

    .line 48
    .line 49
    or-int/lit8 v2, v2, 0x40

    .line 50
    .line 51
    iput v2, v1, Lxph;->b:I

    .line 52
    .line 53
    iget-boolean p0, p0, Lmzp;->b:Z

    .line 54
    .line 55
    iput-boolean p0, v1, Lxph;->e:Z

    .line 56
    .line 57
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxph;

    .line 62
    .line 63
    return-object p0
.end method

.method public static d(Ljava/lang/String;)Lxuy;
    .locals 1

    .line 1
    sget-object v0, Lfbh;->u:Lwze;

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lxuy;

    .line 8
    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lxuy;->a:Lxuy;

    .line 12
    .line 13
    :cond_0
    return-object p0
.end method

.method static final m(Ljava/lang/String;)Ljava/util/List;
    .locals 2

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, " "

    .line 7
    .line 8
    invoke-static {v1}, Lwsg;->d(Ljava/lang/String;)Lwsg;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-virtual {v1, p0}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    check-cast v1, Ljava/lang/String;

    .line 31
    .line 32
    invoke-static {v1}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    return-object v0
.end method

.method private final q()Lqia;
    .locals 1

    .line 1
    iget-object v0, p0, Lfbh;->w:Lqia;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lfbi;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lfbi;-><init>(Lfbh;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lfbh;->w:Lqia;

    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Lfbh;->w:Lqia;

    .line 13
    .line 14
    return-object p0
.end method

.method private final r(Ljava/lang/String;J)I
    .locals 2

    .line 1
    iget-object p0, p0, Lfbh;->h:Lqzm;

    .line 2
    .line 3
    const-wide/16 v0, 0x0

    .line 4
    .line 5
    invoke-virtual {p0, p1, v0, v1}, Lcgm;->c(Ljava/lang/String;J)J

    .line 6
    .line 7
    .line 8
    move-result-wide p0

    .line 9
    cmp-long v0, p0, v0

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x3

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    sub-long/2addr p2, p0

    .line 16
    sget-object p0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 17
    .line 18
    const-wide/32 p0, 0x5265c00

    .line 19
    .line 20
    .line 21
    div-long/2addr p2, p0

    .line 22
    const-wide/16 p0, 0x1

    .line 23
    .line 24
    cmp-long p0, p2, p0

    .line 25
    .line 26
    if-gez p0, :cond_1

    .line 27
    .line 28
    const/4 p0, 0x4

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    const-wide/16 p0, 0x7

    .line 31
    .line 32
    cmp-long p0, p2, p0

    .line 33
    .line 34
    if-gez p0, :cond_2

    .line 35
    .line 36
    const/4 p0, 0x5

    .line 37
    goto :goto_0

    .line 38
    :cond_2
    const-wide/16 p0, 0x1e

    .line 39
    .line 40
    cmp-long p0, p2, p0

    .line 41
    .line 42
    if-gez p0, :cond_3

    .line 43
    .line 44
    const/4 p0, 0x6

    .line 45
    goto :goto_0

    .line 46
    :cond_3
    const/4 p0, 0x2

    .line 47
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    sget-object v0, Lrod;->a:Lxhg;

    .line 2
    .line 3
    iget-object v0, p0, Lfbh;->e:Landroid/content/Context;

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const v1, 0x7f140b03

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sget-object v1, Lrod;->b:Lrod;

    .line 17
    .line 18
    invoke-virtual {v1, v0}, Lrod;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iput-object v0, p0, Lfbh;->j:Ljava/lang/String;

    .line 23
    .line 24
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lfbh;->l:Z

    .line 3
    .line 4
    iput-boolean v0, p0, Lfbh;->m:Z

    .line 5
    .line 6
    iget-object p0, p0, Lfbh;->f:Lqhs;

    .line 7
    .line 8
    invoke-interface {p0}, Lqhs;->a()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final e(I)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const v1, 0x7f140a1a

    .line 4
    .line 5
    .line 6
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 7
    .line 8
    .line 9
    move-result-wide v2

    .line 10
    invoke-virtual {v0, v1, v2, v3}, Lfbh;->n(IJ)I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    iget-object v2, v0, Lfbh;->t:Laawz;

    .line 15
    .line 16
    invoke-virtual {v2}, Laawz;->O()V

    .line 17
    .line 18
    .line 19
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 20
    .line 21
    check-cast v3, Lxqz;

    .line 22
    .line 23
    sget-object v4, Lxqz;->a:Lxqz;

    .line 24
    .line 25
    add-int/lit8 v1, v1, -0x1

    .line 26
    .line 27
    iput v1, v3, Lxqz;->R:I

    .line 28
    .line 29
    iget v1, v3, Lxqz;->c:I

    .line 30
    .line 31
    const/high16 v4, 0x2000000

    .line 32
    .line 33
    or-int/2addr v1, v4

    .line 34
    iput v1, v3, Lxqz;->c:I

    .line 35
    .line 36
    invoke-static {}, Laakf;->l()Lpho;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    const/high16 v3, 0x80000

    .line 41
    .line 42
    const/4 v5, 0x0

    .line 43
    const/4 v6, 0x1

    .line 44
    if-eqz v1, :cond_2

    .line 45
    .line 46
    sget-object v7, Lxsm;->a:Lxsm;

    .line 47
    .line 48
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 49
    .line 50
    .line 51
    move-result-object v7

    .line 52
    invoke-interface {v1}, Lpho;->h()Lskw;

    .line 53
    .line 54
    .line 55
    move-result-object v8

    .line 56
    invoke-virtual {v8}, Lskw;->t()Ljava/util/Locale;

    .line 57
    .line 58
    .line 59
    move-result-object v8

    .line 60
    invoke-virtual {v8}, Ljava/util/Locale;->toString()Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v8

    .line 64
    invoke-virtual {v7}, Laawz;->O()V

    .line 65
    .line 66
    .line 67
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 68
    .line 69
    check-cast v9, Lxsm;

    .line 70
    .line 71
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    iget v10, v9, Lxsm;->b:I

    .line 75
    .line 76
    or-int/2addr v10, v6

    .line 77
    iput v10, v9, Lxsm;->b:I

    .line 78
    .line 79
    iput-object v8, v9, Lxsm;->c:Ljava/lang/String;

    .line 80
    .line 81
    invoke-virtual {v2}, Laawz;->O()V

    .line 82
    .line 83
    .line 84
    iget-object v8, v2, Laawz;->b:Laaxe;

    .line 85
    .line 86
    check-cast v8, Lxqz;

    .line 87
    .line 88
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 89
    .line 90
    .line 91
    move-result-object v7

    .line 92
    check-cast v7, Lxsm;

    .line 93
    .line 94
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    iput-object v7, v8, Lxqz;->u:Lxsm;

    .line 98
    .line 99
    iget v7, v8, Lxqz;->b:I

    .line 100
    .line 101
    or-int/2addr v7, v3

    .line 102
    iput v7, v8, Lxqz;->b:I

    .line 103
    .line 104
    new-instance v7, Ljava/util/ArrayList;

    .line 105
    .line 106
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 107
    .line 108
    .line 109
    invoke-interface {v1}, Lpho;->h()Lskw;

    .line 110
    .line 111
    .line 112
    move-result-object v8

    .line 113
    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    invoke-interface {v1}, Lpho;->j()Lxaf;

    .line 117
    .line 118
    .line 119
    move-result-object v1

    .line 120
    invoke-interface {v7, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 121
    .line 122
    .line 123
    sget-object v1, Lxtd;->a:Lxtd;

    .line 124
    .line 125
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 130
    .line 131
    .line 132
    move-result v8

    .line 133
    move v9, v5

    .line 134
    :goto_0
    if-ge v9, v8, :cond_1

    .line 135
    .line 136
    invoke-interface {v7, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v10

    .line 140
    check-cast v10, Lskw;

    .line 141
    .line 142
    invoke-virtual {v10}, Lskw;->t()Ljava/util/Locale;

    .line 143
    .line 144
    .line 145
    move-result-object v10

    .line 146
    invoke-virtual {v10}, Ljava/util/Locale;->toString()Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v10

    .line 150
    invoke-virtual {v1}, Laawz;->O()V

    .line 151
    .line 152
    .line 153
    iget-object v11, v1, Laawz;->b:Laaxe;

    .line 154
    .line 155
    check-cast v11, Lxtd;

    .line 156
    .line 157
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    iget-object v12, v11, Lxtd;->c:Laaxu;

    .line 161
    .line 162
    invoke-interface {v12}, Laaxu;->c()Z

    .line 163
    .line 164
    .line 165
    move-result v13

    .line 166
    if-nez v13, :cond_0

    .line 167
    .line 168
    invoke-static {v12}, Laaxe;->E(Laaxu;)Laaxu;

    .line 169
    .line 170
    .line 171
    move-result-object v12

    .line 172
    iput-object v12, v11, Lxtd;->c:Laaxu;

    .line 173
    .line 174
    :cond_0
    iget-object v11, v11, Lxtd;->c:Laaxu;

    .line 175
    .line 176
    invoke-interface {v11, v10}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 177
    .line 178
    .line 179
    add-int/lit8 v9, v9, 0x1

    .line 180
    .line 181
    goto :goto_0

    .line 182
    :cond_1
    invoke-virtual {v2}, Laawz;->O()V

    .line 183
    .line 184
    .line 185
    iget-object v7, v2, Laawz;->b:Laaxe;

    .line 186
    .line 187
    check-cast v7, Lxqz;

    .line 188
    .line 189
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 190
    .line 191
    .line 192
    move-result-object v1

    .line 193
    check-cast v1, Lxtd;

    .line 194
    .line 195
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    iput-object v1, v7, Lxqz;->z:Lxtd;

    .line 199
    .line 200
    iget v1, v7, Lxqz;->b:I

    .line 201
    .line 202
    or-int/2addr v1, v4

    .line 203
    iput v1, v7, Lxqz;->b:I

    .line 204
    .line 205
    :cond_2
    invoke-static {}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->f()Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 206
    .line 207
    .line 208
    move-result-object v1

    .line 209
    if-eqz v1, :cond_3

    .line 210
    .line 211
    sget-object v4, Lxvm;->a:Lxvm;

    .line 212
    .line 213
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 214
    .line 215
    .line 216
    move-result-object v4

    .line 217
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k()Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k()Ljava/lang/String;

    .line 221
    .line 222
    .line 223
    move-result-object v1

    .line 224
    invoke-virtual {v4}, Laawz;->O()V

    .line 225
    .line 226
    .line 227
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 228
    .line 229
    check-cast v7, Lxvm;

    .line 230
    .line 231
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    iget v8, v7, Lxvm;->b:I

    .line 235
    .line 236
    or-int/2addr v8, v6

    .line 237
    iput v8, v7, Lxvm;->b:I

    .line 238
    .line 239
    iput-object v1, v7, Lxvm;->c:Ljava/lang/String;

    .line 240
    .line 241
    invoke-virtual {v2}, Laawz;->O()V

    .line 242
    .line 243
    .line 244
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 245
    .line 246
    check-cast v1, Lxqz;

    .line 247
    .line 248
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 249
    .line 250
    .line 251
    move-result-object v4

    .line 252
    check-cast v4, Lxvm;

    .line 253
    .line 254
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    iput-object v4, v1, Lxqz;->B:Lxvm;

    .line 258
    .line 259
    iget v4, v1, Lxqz;->b:I

    .line 260
    .line 261
    const/high16 v7, 0x8000000

    .line 262
    .line 263
    or-int/2addr v4, v7

    .line 264
    iput v4, v1, Lxqz;->b:I

    .line 265
    .line 266
    :cond_3
    iget-object v1, v0, Lfbh;->v:Lnch;

    .line 267
    .line 268
    invoke-interface {v1}, Lnch;->b()Lnci;

    .line 269
    .line 270
    .line 271
    move-result-object v1

    .line 272
    if-eqz v1, :cond_4

    .line 273
    .line 274
    invoke-virtual {v2}, Laawz;->O()V

    .line 275
    .line 276
    .line 277
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 278
    .line 279
    check-cast v4, Lxqz;

    .line 280
    .line 281
    iget v7, v4, Lxqz;->b:I

    .line 282
    .line 283
    const/high16 v8, 0x100000

    .line 284
    .line 285
    or-int/2addr v7, v8

    .line 286
    iput v7, v4, Lxqz;->b:I

    .line 287
    .line 288
    iget-object v7, v1, Lnci;->a:Lnbs;

    .line 289
    .line 290
    iget-boolean v7, v7, Lnbs;->f:Z

    .line 291
    .line 292
    iput-boolean v7, v4, Lxqz;->v:Z

    .line 293
    .line 294
    invoke-virtual {v2}, Laawz;->O()V

    .line 295
    .line 296
    .line 297
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 298
    .line 299
    check-cast v4, Lxqz;

    .line 300
    .line 301
    iget v1, v1, Lnci;->b:I

    .line 302
    .line 303
    add-int/lit8 v1, v1, -0x1

    .line 304
    .line 305
    iput v1, v4, Lxqz;->w:I

    .line 306
    .line 307
    iget v1, v4, Lxqz;->b:I

    .line 308
    .line 309
    const/high16 v7, 0x200000

    .line 310
    .line 311
    or-int/2addr v1, v7

    .line 312
    iput v1, v4, Lxqz;->b:I

    .line 313
    .line 314
    :cond_4
    iget-object v1, v0, Lfbh;->e:Landroid/content/Context;

    .line 315
    .line 316
    invoke-static {v1}, Lqjo;->a(Landroid/content/Context;)Lqjo;

    .line 317
    .line 318
    .line 319
    move-result-object v4

    .line 320
    invoke-virtual {v4}, Lqjo;->b()I

    .line 321
    .line 322
    .line 323
    move-result v4

    .line 324
    invoke-virtual {v2}, Laawz;->O()V

    .line 325
    .line 326
    .line 327
    iget-object v7, v2, Laawz;->b:Laaxe;

    .line 328
    .line 329
    check-cast v7, Lxqz;

    .line 330
    .line 331
    add-int/lit8 v8, v4, -0x1

    .line 332
    .line 333
    if-eqz v4, :cond_20

    .line 334
    .line 335
    iput v8, v7, Lxqz;->am:I

    .line 336
    .line 337
    iget v4, v7, Lxqz;->d:I

    .line 338
    .line 339
    const/high16 v8, 0x4000000

    .line 340
    .line 341
    or-int/2addr v4, v8

    .line 342
    iput v4, v7, Lxqz;->d:I

    .line 343
    .line 344
    invoke-static {v1}, Lskm;->q(Landroid/content/Context;)Z

    .line 345
    .line 346
    .line 347
    move-result v4

    .line 348
    invoke-virtual {v2}, Laawz;->O()V

    .line 349
    .line 350
    .line 351
    iget-object v2, v2, Laawz;->b:Laaxe;

    .line 352
    .line 353
    check-cast v2, Lxqz;

    .line 354
    .line 355
    iget v7, v2, Lxqz;->b:I

    .line 356
    .line 357
    const/high16 v8, 0x400000

    .line 358
    .line 359
    or-int/2addr v7, v8

    .line 360
    iput v7, v2, Lxqz;->b:I

    .line 361
    .line 362
    iput-boolean v4, v2, Lxqz;->x:Z

    .line 363
    .line 364
    invoke-static {v1}, Lpvr;->h(Landroid/content/Context;)I

    .line 365
    .line 366
    .line 367
    move-result v1

    .line 368
    invoke-static {v1}, Lijq;->b(I)I

    .line 369
    .line 370
    .line 371
    move-result v1

    .line 372
    sget-object v2, Lxsl;->a:Lxsl;

    .line 373
    .line 374
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 375
    .line 376
    .line 377
    move-result-object v2

    .line 378
    invoke-virtual {v2}, Laawz;->O()V

    .line 379
    .line 380
    .line 381
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 382
    .line 383
    check-cast v4, Lxsl;

    .line 384
    .line 385
    add-int/lit8 v1, v1, -0x1

    .line 386
    .line 387
    iput v1, v4, Lxsl;->d:I

    .line 388
    .line 389
    iget v7, v4, Lxsl;->b:I

    .line 390
    .line 391
    or-int/lit8 v7, v7, 0x8

    .line 392
    .line 393
    iput v7, v4, Lxsl;->b:I

    .line 394
    .line 395
    invoke-static {}, Loap;->a()Loam;

    .line 396
    .line 397
    .line 398
    move-result-object v4

    .line 399
    const/4 v7, 0x5

    .line 400
    const/4 v8, 0x3

    .line 401
    const/4 v9, 0x4

    .line 402
    const/4 v10, 0x2

    .line 403
    if-eq v1, v10, :cond_8

    .line 404
    .line 405
    if-eq v1, v8, :cond_7

    .line 406
    .line 407
    if-eq v1, v9, :cond_6

    .line 408
    .line 409
    if-eq v1, v7, :cond_5

    .line 410
    .line 411
    move v1, v6

    .line 412
    goto :goto_1

    .line 413
    :cond_5
    move v1, v7

    .line 414
    goto :goto_1

    .line 415
    :cond_6
    move v1, v9

    .line 416
    goto :goto_1

    .line 417
    :cond_7
    move v1, v8

    .line 418
    goto :goto_1

    .line 419
    :cond_8
    move v1, v10

    .line 420
    :goto_1
    iget-object v11, v0, Lfbh;->h:Lqzm;

    .line 421
    .line 422
    invoke-static {v1}, Lpvq;->c(I)I

    .line 423
    .line 424
    .line 425
    move-result v1

    .line 426
    const-string v12, ""

    .line 427
    .line 428
    invoke-virtual {v11, v1, v12}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 429
    .line 430
    .line 431
    move-result-object v1

    .line 432
    sget-object v11, Lpvi;->a:Lpvi;

    .line 433
    .line 434
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 435
    .line 436
    .line 437
    move-result v11

    .line 438
    if-nez v11, :cond_11

    .line 439
    .line 440
    :try_start_0
    invoke-static {v1, v5}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B

    .line 441
    .line 442
    .line 443
    move-result-object v1

    .line 444
    invoke-static {}, Laawt;->a()Laawt;

    .line 445
    .line 446
    .line 447
    move-result-object v11

    .line 448
    sget-object v13, Lpvi;->a:Lpvi;

    .line 449
    .line 450
    invoke-static {v13, v1, v11}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 451
    .line 452
    .line 453
    move-result-object v1

    .line 454
    check-cast v1, Lpvi;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 455
    .line 456
    iget-object v11, v0, Lfbh;->e:Landroid/content/Context;

    .line 457
    .line 458
    invoke-static {}, Lriw;->f()Z

    .line 459
    .line 460
    .line 461
    move-result v13

    .line 462
    invoke-static {v11}, Lqvr;->a(Landroid/content/Context;)Z

    .line 463
    .line 464
    .line 465
    move-result v11

    .line 466
    if-eqz v11, :cond_9

    .line 467
    .line 468
    iget-object v11, v0, Lfbh;->h:Lqzm;

    .line 469
    .line 470
    const v14, 0x7f14095f

    .line 471
    .line 472
    .line 473
    invoke-virtual {v11, v14, v5}, Lcgm;->x(IZ)Z

    .line 474
    .line 475
    .line 476
    move-result v11

    .line 477
    if-eqz v11, :cond_9

    .line 478
    .line 479
    move v11, v6

    .line 480
    goto :goto_2

    .line 481
    :cond_9
    move v11, v5

    .line 482
    :goto_2
    invoke-static {v4, v13, v11}, Lpvq;->f(Loam;ZZ)Ljava/lang/String;

    .line 483
    .line 484
    .line 485
    move-result-object v4

    .line 486
    sget-object v11, Lpvh;->a:Lpvh;

    .line 487
    .line 488
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 489
    .line 490
    .line 491
    iget-object v1, v1, Lpvi;->b:Laayf;

    .line 492
    .line 493
    invoke-interface {v1, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 494
    .line 495
    .line 496
    move-result-object v1

    .line 497
    check-cast v1, Lpvh;

    .line 498
    .line 499
    if-eqz v1, :cond_a

    .line 500
    .line 501
    move-object v11, v1

    .line 502
    :cond_a
    iget v1, v11, Lpvh;->g:F

    .line 503
    .line 504
    invoke-virtual {v2}, Laawz;->O()V

    .line 505
    .line 506
    .line 507
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 508
    .line 509
    check-cast v4, Lxsl;

    .line 510
    .line 511
    iget v13, v4, Lxsl;->b:I

    .line 512
    .line 513
    or-int/2addr v13, v6

    .line 514
    iput v13, v4, Lxsl;->b:I

    .line 515
    .line 516
    iput v1, v4, Lxsl;->c:F

    .line 517
    .line 518
    iget v1, v11, Lpvh;->b:I

    .line 519
    .line 520
    and-int/lit8 v4, v1, 0x2

    .line 521
    .line 522
    if-nez v4, :cond_b

    .line 523
    .line 524
    and-int/2addr v1, v9

    .line 525
    if-eqz v1, :cond_c

    .line 526
    .line 527
    :cond_b
    move v1, v6

    .line 528
    goto :goto_3

    .line 529
    :cond_c
    move v1, v5

    .line 530
    :goto_3
    invoke-virtual {v2}, Laawz;->O()V

    .line 531
    .line 532
    .line 533
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 534
    .line 535
    check-cast v4, Lxsl;

    .line 536
    .line 537
    iget v13, v4, Lxsl;->b:I

    .line 538
    .line 539
    or-int/lit8 v13, v13, 0x10

    .line 540
    .line 541
    iput v13, v4, Lxsl;->b:I

    .line 542
    .line 543
    iput-boolean v1, v4, Lxsl;->e:Z

    .line 544
    .line 545
    iget v1, v11, Lpvh;->b:I

    .line 546
    .line 547
    and-int/lit8 v4, v1, 0x10

    .line 548
    .line 549
    if-nez v4, :cond_d

    .line 550
    .line 551
    and-int/lit8 v4, v1, 0x8

    .line 552
    .line 553
    if-nez v4, :cond_d

    .line 554
    .line 555
    and-int/lit8 v4, v1, 0x1

    .line 556
    .line 557
    if-nez v4, :cond_d

    .line 558
    .line 559
    and-int/lit8 v1, v1, 0x20

    .line 560
    .line 561
    if-eqz v1, :cond_e

    .line 562
    .line 563
    :cond_d
    move v1, v6

    .line 564
    goto :goto_4

    .line 565
    :cond_e
    move v1, v5

    .line 566
    :goto_4
    invoke-virtual {v2}, Laawz;->O()V

    .line 567
    .line 568
    .line 569
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 570
    .line 571
    check-cast v4, Lxsl;

    .line 572
    .line 573
    iget v13, v4, Lxsl;->b:I

    .line 574
    .line 575
    or-int/lit8 v13, v13, 0x20

    .line 576
    .line 577
    iput v13, v4, Lxsl;->b:I

    .line 578
    .line 579
    iput-boolean v1, v4, Lxsl;->f:Z

    .line 580
    .line 581
    iget v1, v11, Lpvh;->b:I

    .line 582
    .line 583
    and-int/2addr v1, v6

    .line 584
    if-eqz v1, :cond_f

    .line 585
    .line 586
    iget v1, v11, Lpvh;->c:F

    .line 587
    .line 588
    invoke-virtual {v2}, Laawz;->O()V

    .line 589
    .line 590
    .line 591
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 592
    .line 593
    check-cast v4, Lxsl;

    .line 594
    .line 595
    iget v13, v4, Lxsl;->b:I

    .line 596
    .line 597
    or-int/lit8 v13, v13, 0x40

    .line 598
    .line 599
    iput v13, v4, Lxsl;->b:I

    .line 600
    .line 601
    iput v1, v4, Lxsl;->g:F

    .line 602
    .line 603
    :cond_f
    iget v1, v11, Lpvh;->b:I

    .line 604
    .line 605
    and-int/lit8 v1, v1, 0x8

    .line 606
    .line 607
    if-eqz v1, :cond_10

    .line 608
    .line 609
    iget v1, v11, Lpvh;->f:F

    .line 610
    .line 611
    invoke-virtual {v2}, Laawz;->O()V

    .line 612
    .line 613
    .line 614
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 615
    .line 616
    check-cast v4, Lxsl;

    .line 617
    .line 618
    iget v11, v4, Lxsl;->b:I

    .line 619
    .line 620
    or-int/lit16 v11, v11, 0x100

    .line 621
    .line 622
    iput v11, v4, Lxsl;->b:I

    .line 623
    .line 624
    iput v1, v4, Lxsl;->h:F

    .line 625
    .line 626
    :cond_10
    iget-object v1, v0, Lfbh;->t:Laawz;

    .line 627
    .line 628
    invoke-virtual {v1}, Laawz;->O()V

    .line 629
    .line 630
    .line 631
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 632
    .line 633
    check-cast v1, Lxqz;

    .line 634
    .line 635
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 636
    .line 637
    .line 638
    move-result-object v2

    .line 639
    check-cast v2, Lxsl;

    .line 640
    .line 641
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 642
    .line 643
    .line 644
    iput-object v2, v1, Lxqz;->D:Lxsl;

    .line 645
    .line 646
    iget v2, v1, Lxqz;->b:I

    .line 647
    .line 648
    const/high16 v4, 0x20000000

    .line 649
    .line 650
    or-int/2addr v2, v4

    .line 651
    iput v2, v1, Lxqz;->b:I

    .line 652
    .line 653
    :catch_0
    :cond_11
    iget-object v1, v0, Lfbh;->j:Ljava/lang/String;

    .line 654
    .line 655
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 656
    .line 657
    .line 658
    move-result v1

    .line 659
    if-nez v1, :cond_12

    .line 660
    .line 661
    iget-object v1, v0, Lfbh;->h:Lqzm;

    .line 662
    .line 663
    const-string v2, "text_committed_before_daily_ping"

    .line 664
    .line 665
    invoke-virtual {v1, v2, v5, v5}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 666
    .line 667
    .line 668
    move-result v4

    .line 669
    if-eqz v4, :cond_12

    .line 670
    .line 671
    iget-object v4, v0, Lfbh;->t:Laawz;

    .line 672
    .line 673
    sget-object v11, Lxub;->a:Lxub;

    .line 674
    .line 675
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 676
    .line 677
    .line 678
    move-result-object v11

    .line 679
    iget-object v13, v0, Lfbh;->j:Ljava/lang/String;

    .line 680
    .line 681
    invoke-virtual {v11}, Laawz;->O()V

    .line 682
    .line 683
    .line 684
    iget-object v14, v11, Laawz;->b:Laaxe;

    .line 685
    .line 686
    check-cast v14, Lxub;

    .line 687
    .line 688
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 689
    .line 690
    .line 691
    iget v15, v14, Lxub;->b:I

    .line 692
    .line 693
    or-int/2addr v15, v6

    .line 694
    iput v15, v14, Lxub;->b:I

    .line 695
    .line 696
    iput-object v13, v14, Lxub;->c:Ljava/lang/String;

    .line 697
    .line 698
    const-string v13, "new_first_use_ping_sent"

    .line 699
    .line 700
    invoke-virtual {v1, v13, v5, v5}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 701
    .line 702
    .line 703
    move-result v14

    .line 704
    xor-int/2addr v14, v6

    .line 705
    invoke-virtual {v11}, Laawz;->O()V

    .line 706
    .line 707
    .line 708
    iget-object v15, v11, Laawz;->b:Laaxe;

    .line 709
    .line 710
    check-cast v15, Lxub;

    .line 711
    .line 712
    move/from16 v16, v3

    .line 713
    .line 714
    iget v3, v15, Lxub;->b:I

    .line 715
    .line 716
    or-int/2addr v3, v10

    .line 717
    iput v3, v15, Lxub;->b:I

    .line 718
    .line 719
    iput-boolean v14, v15, Lxub;->d:Z

    .line 720
    .line 721
    invoke-virtual {v4}, Laawz;->O()V

    .line 722
    .line 723
    .line 724
    iget-object v3, v4, Laawz;->b:Laaxe;

    .line 725
    .line 726
    check-cast v3, Lxqz;

    .line 727
    .line 728
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 729
    .line 730
    .line 731
    move-result-object v4

    .line 732
    check-cast v4, Lxub;

    .line 733
    .line 734
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 735
    .line 736
    .line 737
    iput-object v4, v3, Lxqz;->G:Lxub;

    .line 738
    .line 739
    iget v4, v3, Lxqz;->c:I

    .line 740
    .line 741
    or-int/2addr v4, v6

    .line 742
    iput v4, v3, Lxqz;->c:I

    .line 743
    .line 744
    invoke-virtual {v1, v2, v5}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 745
    .line 746
    .line 747
    invoke-virtual {v1, v13, v6}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 748
    .line 749
    .line 750
    goto :goto_5

    .line 751
    :cond_12
    move/from16 v16, v3

    .line 752
    .line 753
    :goto_5
    iget-object v1, v0, Lfbh;->t:Laawz;

    .line 754
    .line 755
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 756
    .line 757
    check-cast v2, Lxqz;

    .line 758
    .line 759
    iget v3, v2, Lxqz;->d:I

    .line 760
    .line 761
    const/high16 v4, 0x10000000

    .line 762
    .line 763
    and-int/2addr v3, v4

    .line 764
    if-eqz v3, :cond_14

    .line 765
    .line 766
    iget-object v2, v2, Lxqz;->ao:Lxwo;

    .line 767
    .line 768
    if-nez v2, :cond_13

    .line 769
    .line 770
    sget-object v2, Lxwo;->a:Lxwo;

    .line 771
    .line 772
    :cond_13
    sget-object v3, Lxwo;->a:Lxwo;

    .line 773
    .line 774
    invoke-virtual {v3, v2}, Laaxe;->o(Laaxe;)Laawz;

    .line 775
    .line 776
    .line 777
    move-result-object v2

    .line 778
    goto :goto_6

    .line 779
    :cond_14
    sget-object v2, Lxwo;->a:Lxwo;

    .line 780
    .line 781
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 782
    .line 783
    .line 784
    move-result-object v2

    .line 785
    :goto_6
    iget-object v3, v0, Lfbh;->h:Lqzm;

    .line 786
    .line 787
    const-string v11, "mic_permission_permanently_denied"

    .line 788
    .line 789
    invoke-virtual {v3, v11}, Lqzm;->al(Ljava/lang/String;)Z

    .line 790
    .line 791
    .line 792
    move-result v13

    .line 793
    if-eqz v13, :cond_15

    .line 794
    .line 795
    invoke-virtual {v3, v11, v5, v5}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 796
    .line 797
    .line 798
    move-result v11

    .line 799
    if-nez v11, :cond_18

    .line 800
    .line 801
    :cond_15
    const-string v7, "mic_permission_status"

    .line 802
    .line 803
    invoke-virtual {v3, v7}, Lqzm;->al(Ljava/lang/String;)Z

    .line 804
    .line 805
    .line 806
    move-result v11

    .line 807
    if-eqz v11, :cond_17

    .line 808
    .line 809
    invoke-virtual {v3, v7, v5}, Lcgm;->b(Ljava/lang/String;I)I

    .line 810
    .line 811
    .line 812
    move-result v7

    .line 813
    if-nez v7, :cond_16

    .line 814
    .line 815
    move v7, v8

    .line 816
    goto :goto_7

    .line 817
    :cond_16
    move v7, v9

    .line 818
    goto :goto_7

    .line 819
    :cond_17
    move v7, v10

    .line 820
    :cond_18
    :goto_7
    invoke-virtual {v2}, Laawz;->O()V

    .line 821
    .line 822
    .line 823
    iget-object v8, v2, Laawz;->b:Laaxe;

    .line 824
    .line 825
    check-cast v8, Lxwo;

    .line 826
    .line 827
    add-int/lit8 v7, v7, -0x1

    .line 828
    .line 829
    iput v7, v8, Lxwo;->c:I

    .line 830
    .line 831
    iget v7, v8, Lxwo;->b:I

    .line 832
    .line 833
    or-int/2addr v7, v6

    .line 834
    iput v7, v8, Lxwo;->b:I

    .line 835
    .line 836
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 837
    .line 838
    .line 839
    move-result-object v2

    .line 840
    check-cast v2, Lxwo;

    .line 841
    .line 842
    invoke-virtual {v1}, Laawz;->O()V

    .line 843
    .line 844
    .line 845
    iget-object v7, v1, Laawz;->b:Laaxe;

    .line 846
    .line 847
    check-cast v7, Lxqz;

    .line 848
    .line 849
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 850
    .line 851
    .line 852
    iput-object v2, v7, Lxqz;->ao:Lxwo;

    .line 853
    .line 854
    iget v2, v7, Lxqz;->d:I

    .line 855
    .line 856
    or-int/2addr v2, v4

    .line 857
    iput v2, v7, Lxqz;->d:I

    .line 858
    .line 859
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 860
    .line 861
    check-cast v2, Lxqz;

    .line 862
    .line 863
    iget v4, v2, Lxqz;->c:I

    .line 864
    .line 865
    const/high16 v7, 0x1000000

    .line 866
    .line 867
    and-int/2addr v4, v7

    .line 868
    if-eqz v4, :cond_1a

    .line 869
    .line 870
    iget-object v2, v2, Lxqz;->Q:Lxwr;

    .line 871
    .line 872
    if-nez v2, :cond_19

    .line 873
    .line 874
    sget-object v2, Lxwr;->a:Lxwr;

    .line 875
    .line 876
    :cond_19
    sget-object v4, Lxwr;->a:Lxwr;

    .line 877
    .line 878
    invoke-virtual {v4, v2}, Laaxe;->o(Laaxe;)Laawz;

    .line 879
    .line 880
    .line 881
    move-result-object v2

    .line 882
    goto :goto_8

    .line 883
    :cond_1a
    sget-object v2, Lxwr;->a:Lxwr;

    .line 884
    .line 885
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 886
    .line 887
    .line 888
    move-result-object v2

    .line 889
    :goto_8
    const v4, 0x7f140a1b

    .line 890
    .line 891
    .line 892
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 893
    .line 894
    .line 895
    move-result-wide v13

    .line 896
    invoke-virtual {v0, v4, v13, v14}, Lfbh;->n(IJ)I

    .line 897
    .line 898
    .line 899
    move-result v4

    .line 900
    invoke-virtual {v2}, Laawz;->O()V

    .line 901
    .line 902
    .line 903
    iget-object v8, v2, Laawz;->b:Laaxe;

    .line 904
    .line 905
    check-cast v8, Lxwr;

    .line 906
    .line 907
    add-int/lit8 v4, v4, -0x1

    .line 908
    .line 909
    iput v4, v8, Lxwr;->d:I

    .line 910
    .line 911
    iget v4, v8, Lxwr;->b:I

    .line 912
    .line 913
    or-int/2addr v4, v10

    .line 914
    iput v4, v8, Lxwr;->b:I

    .line 915
    .line 916
    invoke-virtual {v1}, Laawz;->O()V

    .line 917
    .line 918
    .line 919
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 920
    .line 921
    check-cast v4, Lxqz;

    .line 922
    .line 923
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 924
    .line 925
    .line 926
    move-result-object v2

    .line 927
    check-cast v2, Lxwr;

    .line 928
    .line 929
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 930
    .line 931
    .line 932
    iput-object v2, v4, Lxqz;->Q:Lxwr;

    .line 933
    .line 934
    iget v2, v4, Lxqz;->c:I

    .line 935
    .line 936
    or-int/2addr v2, v7

    .line 937
    iput v2, v4, Lxqz;->c:I

    .line 938
    .line 939
    sget-object v2, Lxps;->a:Lxps;

    .line 940
    .line 941
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 942
    .line 943
    .line 944
    move-result-object v2

    .line 945
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 946
    .line 947
    .line 948
    move-result-object v4

    .line 949
    invoke-virtual {v4}, Lj$/time/Instant;->toEpochMilli()J

    .line 950
    .line 951
    .line 952
    move-result-wide v7

    .line 953
    const-string v4, "latest_gif_share_from_gif_kb_timestamp"

    .line 954
    .line 955
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 956
    .line 957
    .line 958
    move-result v4

    .line 959
    invoke-virtual {v2}, Laawz;->O()V

    .line 960
    .line 961
    .line 962
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 963
    .line 964
    check-cast v11, Lxps;

    .line 965
    .line 966
    add-int/lit8 v4, v4, -0x1

    .line 967
    .line 968
    iput v4, v11, Lxps;->c:I

    .line 969
    .line 970
    iget v4, v11, Lxps;->b:I

    .line 971
    .line 972
    or-int/lit8 v4, v4, 0x8

    .line 973
    .line 974
    iput v4, v11, Lxps;->b:I

    .line 975
    .line 976
    const-string v4, "latest_sticker_share_from_sticker_kb_timestamp"

    .line 977
    .line 978
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 979
    .line 980
    .line 981
    move-result v4

    .line 982
    invoke-virtual {v2}, Laawz;->O()V

    .line 983
    .line 984
    .line 985
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 986
    .line 987
    check-cast v11, Lxps;

    .line 988
    .line 989
    add-int/lit8 v4, v4, -0x1

    .line 990
    .line 991
    iput v4, v11, Lxps;->d:I

    .line 992
    .line 993
    iget v4, v11, Lxps;->b:I

    .line 994
    .line 995
    or-int/lit8 v4, v4, 0x20

    .line 996
    .line 997
    iput v4, v11, Lxps;->b:I

    .line 998
    .line 999
    const-string v4, "latest_emoji_share_from_emoji_kb_timestamp"

    .line 1000
    .line 1001
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 1002
    .line 1003
    .line 1004
    move-result v4

    .line 1005
    invoke-virtual {v2}, Laawz;->O()V

    .line 1006
    .line 1007
    .line 1008
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 1009
    .line 1010
    check-cast v11, Lxps;

    .line 1011
    .line 1012
    add-int/lit8 v4, v4, -0x1

    .line 1013
    .line 1014
    iput v4, v11, Lxps;->e:I

    .line 1015
    .line 1016
    iget v4, v11, Lxps;->b:I

    .line 1017
    .line 1018
    or-int/lit16 v4, v4, 0x100

    .line 1019
    .line 1020
    iput v4, v11, Lxps;->b:I

    .line 1021
    .line 1022
    const-string v4, "latest_image_share_from_emoji_kb_timestamp"

    .line 1023
    .line 1024
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 1025
    .line 1026
    .line 1027
    move-result v4

    .line 1028
    invoke-virtual {v2}, Laawz;->O()V

    .line 1029
    .line 1030
    .line 1031
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 1032
    .line 1033
    check-cast v11, Lxps;

    .line 1034
    .line 1035
    add-int/lit8 v4, v4, -0x1

    .line 1036
    .line 1037
    iput v4, v11, Lxps;->f:I

    .line 1038
    .line 1039
    iget v4, v11, Lxps;->b:I

    .line 1040
    .line 1041
    or-int/lit16 v4, v4, 0x400

    .line 1042
    .line 1043
    iput v4, v11, Lxps;->b:I

    .line 1044
    .line 1045
    const-string v4, "latest_ek_browse_tab_share_timestamp"

    .line 1046
    .line 1047
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 1048
    .line 1049
    .line 1050
    move-result v4

    .line 1051
    invoke-virtual {v2}, Laawz;->O()V

    .line 1052
    .line 1053
    .line 1054
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 1055
    .line 1056
    check-cast v11, Lxps;

    .line 1057
    .line 1058
    add-int/lit8 v4, v4, -0x1

    .line 1059
    .line 1060
    iput v4, v11, Lxps;->g:I

    .line 1061
    .line 1062
    iget v4, v11, Lxps;->b:I

    .line 1063
    .line 1064
    or-int/lit16 v4, v4, 0x800

    .line 1065
    .line 1066
    iput v4, v11, Lxps;->b:I

    .line 1067
    .line 1068
    const-string v4, "latest_emoticon_tab_share_timestamp"

    .line 1069
    .line 1070
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 1071
    .line 1072
    .line 1073
    move-result v4

    .line 1074
    invoke-virtual {v2}, Laawz;->O()V

    .line 1075
    .line 1076
    .line 1077
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 1078
    .line 1079
    check-cast v11, Lxps;

    .line 1080
    .line 1081
    add-int/lit8 v4, v4, -0x1

    .line 1082
    .line 1083
    iput v4, v11, Lxps;->h:I

    .line 1084
    .line 1085
    iget v4, v11, Lxps;->b:I

    .line 1086
    .line 1087
    or-int/lit16 v4, v4, 0x1000

    .line 1088
    .line 1089
    iput v4, v11, Lxps;->b:I

    .line 1090
    .line 1091
    const-string v4, "latest_rich_symbol_tab_share_timestamp"

    .line 1092
    .line 1093
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 1094
    .line 1095
    .line 1096
    move-result v4

    .line 1097
    invoke-virtual {v2}, Laawz;->O()V

    .line 1098
    .line 1099
    .line 1100
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 1101
    .line 1102
    check-cast v11, Lxps;

    .line 1103
    .line 1104
    add-int/lit8 v4, v4, -0x1

    .line 1105
    .line 1106
    iput v4, v11, Lxps;->i:I

    .line 1107
    .line 1108
    iget v4, v11, Lxps;->b:I

    .line 1109
    .line 1110
    or-int/lit16 v4, v4, 0x2000

    .line 1111
    .line 1112
    iput v4, v11, Lxps;->b:I

    .line 1113
    .line 1114
    const-string v4, "latest_gif_tab_open_timestamp"

    .line 1115
    .line 1116
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 1117
    .line 1118
    .line 1119
    move-result v4

    .line 1120
    invoke-virtual {v2}, Laawz;->O()V

    .line 1121
    .line 1122
    .line 1123
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 1124
    .line 1125
    check-cast v11, Lxps;

    .line 1126
    .line 1127
    add-int/lit8 v4, v4, -0x1

    .line 1128
    .line 1129
    iput v4, v11, Lxps;->j:I

    .line 1130
    .line 1131
    iget v4, v11, Lxps;->b:I

    .line 1132
    .line 1133
    or-int/lit16 v4, v4, 0x4000

    .line 1134
    .line 1135
    iput v4, v11, Lxps;->b:I

    .line 1136
    .line 1137
    const-string v4, "latest_sticker_tab_open_timestamp"

    .line 1138
    .line 1139
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 1140
    .line 1141
    .line 1142
    move-result v4

    .line 1143
    invoke-virtual {v2}, Laawz;->O()V

    .line 1144
    .line 1145
    .line 1146
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 1147
    .line 1148
    check-cast v11, Lxps;

    .line 1149
    .line 1150
    add-int/lit8 v4, v4, -0x1

    .line 1151
    .line 1152
    iput v4, v11, Lxps;->k:I

    .line 1153
    .line 1154
    iget v4, v11, Lxps;->b:I

    .line 1155
    .line 1156
    const v13, 0x8000

    .line 1157
    .line 1158
    .line 1159
    or-int/2addr v4, v13

    .line 1160
    iput v4, v11, Lxps;->b:I

    .line 1161
    .line 1162
    const-string v4, "latest_emoji_tab_open_timestamp"

    .line 1163
    .line 1164
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 1165
    .line 1166
    .line 1167
    move-result v4

    .line 1168
    invoke-virtual {v2}, Laawz;->O()V

    .line 1169
    .line 1170
    .line 1171
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 1172
    .line 1173
    check-cast v11, Lxps;

    .line 1174
    .line 1175
    add-int/lit8 v4, v4, -0x1

    .line 1176
    .line 1177
    iput v4, v11, Lxps;->l:I

    .line 1178
    .line 1179
    iget v4, v11, Lxps;->b:I

    .line 1180
    .line 1181
    const/high16 v13, 0x10000

    .line 1182
    .line 1183
    or-int/2addr v4, v13

    .line 1184
    iput v4, v11, Lxps;->b:I

    .line 1185
    .line 1186
    const-string v4, "latest_ek_browse_tab_open_timestamp"

    .line 1187
    .line 1188
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 1189
    .line 1190
    .line 1191
    move-result v4

    .line 1192
    invoke-virtual {v2}, Laawz;->O()V

    .line 1193
    .line 1194
    .line 1195
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 1196
    .line 1197
    check-cast v11, Lxps;

    .line 1198
    .line 1199
    add-int/lit8 v4, v4, -0x1

    .line 1200
    .line 1201
    iput v4, v11, Lxps;->m:I

    .line 1202
    .line 1203
    iget v4, v11, Lxps;->b:I

    .line 1204
    .line 1205
    const/high16 v13, 0x20000

    .line 1206
    .line 1207
    or-int/2addr v4, v13

    .line 1208
    iput v4, v11, Lxps;->b:I

    .line 1209
    .line 1210
    const-string v4, "latest_emoticon_tab_open_timestamp"

    .line 1211
    .line 1212
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 1213
    .line 1214
    .line 1215
    move-result v4

    .line 1216
    invoke-virtual {v2}, Laawz;->O()V

    .line 1217
    .line 1218
    .line 1219
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 1220
    .line 1221
    check-cast v11, Lxps;

    .line 1222
    .line 1223
    add-int/lit8 v4, v4, -0x1

    .line 1224
    .line 1225
    iput v4, v11, Lxps;->n:I

    .line 1226
    .line 1227
    iget v4, v11, Lxps;->b:I

    .line 1228
    .line 1229
    const/high16 v13, 0x40000

    .line 1230
    .line 1231
    or-int/2addr v4, v13

    .line 1232
    iput v4, v11, Lxps;->b:I

    .line 1233
    .line 1234
    const-string v4, "latest_rich_symbol_tab_open_timestamp"

    .line 1235
    .line 1236
    invoke-direct {v0, v4, v7, v8}, Lfbh;->r(Ljava/lang/String;J)I

    .line 1237
    .line 1238
    .line 1239
    move-result v4

    .line 1240
    invoke-virtual {v2}, Laawz;->O()V

    .line 1241
    .line 1242
    .line 1243
    iget-object v7, v2, Laawz;->b:Laaxe;

    .line 1244
    .line 1245
    check-cast v7, Lxps;

    .line 1246
    .line 1247
    add-int/lit8 v4, v4, -0x1

    .line 1248
    .line 1249
    iput v4, v7, Lxps;->o:I

    .line 1250
    .line 1251
    iget v4, v7, Lxps;->b:I

    .line 1252
    .line 1253
    or-int v4, v4, v16

    .line 1254
    .line 1255
    iput v4, v7, Lxps;->b:I

    .line 1256
    .line 1257
    invoke-virtual {v1}, Laawz;->O()V

    .line 1258
    .line 1259
    .line 1260
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 1261
    .line 1262
    check-cast v4, Lxqz;

    .line 1263
    .line 1264
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 1265
    .line 1266
    .line 1267
    move-result-object v2

    .line 1268
    check-cast v2, Lxps;

    .line 1269
    .line 1270
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1271
    .line 1272
    .line 1273
    iput-object v2, v4, Lxqz;->aa:Lxps;

    .line 1274
    .line 1275
    iget v2, v4, Lxqz;->d:I

    .line 1276
    .line 1277
    or-int/lit8 v2, v2, 0x40

    .line 1278
    .line 1279
    iput v2, v4, Lxqz;->d:I

    .line 1280
    .line 1281
    iget-object v2, v0, Lfbh;->e:Landroid/content/Context;

    .line 1282
    .line 1283
    const-string v4, "recent_gifs_shared"

    .line 1284
    .line 1285
    invoke-static {v2, v4}, Lgtt;->a(Landroid/content/Context;Ljava/lang/String;)Lgtt;

    .line 1286
    .line 1287
    .line 1288
    move-result-object v4

    .line 1289
    const-string v7, "recent_sticker_shared"

    .line 1290
    .line 1291
    invoke-static {v2, v7}, Lgtt;->a(Landroid/content/Context;Ljava/lang/String;)Lgtt;

    .line 1292
    .line 1293
    .line 1294
    move-result-object v7

    .line 1295
    const-string v8, "recent_content_suggestion_shared"

    .line 1296
    .line 1297
    invoke-static {v2, v8}, Lgtt;->a(Landroid/content/Context;Ljava/lang/String;)Lgtt;

    .line 1298
    .line 1299
    .line 1300
    move-result-object v8

    .line 1301
    sget-object v11, Lxqs;->a:Lxqs;

    .line 1302
    .line 1303
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 1304
    .line 1305
    .line 1306
    move-result-object v11

    .line 1307
    invoke-virtual {v11}, Laawz;->O()V

    .line 1308
    .line 1309
    .line 1310
    iget-object v13, v11, Laawz;->b:Laaxe;

    .line 1311
    .line 1312
    check-cast v13, Lxqs;

    .line 1313
    .line 1314
    iget v14, v13, Lxqs;->b:I

    .line 1315
    .line 1316
    or-int/2addr v14, v6

    .line 1317
    iput v14, v13, Lxqs;->b:I

    .line 1318
    .line 1319
    move/from16 v14, p1

    .line 1320
    .line 1321
    iput v14, v13, Lxqs;->c:I

    .line 1322
    .line 1323
    invoke-virtual {v4, v5}, Lgtt;->e(Z)Ljava/util/List;

    .line 1324
    .line 1325
    .line 1326
    move-result-object v4

    .line 1327
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 1328
    .line 1329
    .line 1330
    move-result v4

    .line 1331
    invoke-virtual {v11}, Laawz;->O()V

    .line 1332
    .line 1333
    .line 1334
    iget-object v13, v11, Laawz;->b:Laaxe;

    .line 1335
    .line 1336
    check-cast v13, Lxqs;

    .line 1337
    .line 1338
    iget v14, v13, Lxqs;->b:I

    .line 1339
    .line 1340
    or-int/2addr v14, v10

    .line 1341
    iput v14, v13, Lxqs;->b:I

    .line 1342
    .line 1343
    iput v4, v13, Lxqs;->d:I

    .line 1344
    .line 1345
    invoke-virtual {v7, v5}, Lgtt;->e(Z)Ljava/util/List;

    .line 1346
    .line 1347
    .line 1348
    move-result-object v4

    .line 1349
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 1350
    .line 1351
    .line 1352
    move-result v4

    .line 1353
    invoke-virtual {v11}, Laawz;->O()V

    .line 1354
    .line 1355
    .line 1356
    iget-object v7, v11, Laawz;->b:Laaxe;

    .line 1357
    .line 1358
    check-cast v7, Lxqs;

    .line 1359
    .line 1360
    iget v10, v7, Lxqs;->b:I

    .line 1361
    .line 1362
    or-int/2addr v10, v9

    .line 1363
    iput v10, v7, Lxqs;->b:I

    .line 1364
    .line 1365
    iput v4, v7, Lxqs;->e:I

    .line 1366
    .line 1367
    invoke-virtual {v8, v5}, Lgtt;->e(Z)Ljava/util/List;

    .line 1368
    .line 1369
    .line 1370
    move-result-object v4

    .line 1371
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 1372
    .line 1373
    .line 1374
    move-result v4

    .line 1375
    invoke-virtual {v11}, Laawz;->O()V

    .line 1376
    .line 1377
    .line 1378
    iget-object v7, v11, Laawz;->b:Laaxe;

    .line 1379
    .line 1380
    check-cast v7, Lxqs;

    .line 1381
    .line 1382
    iget v8, v7, Lxqs;->b:I

    .line 1383
    .line 1384
    or-int/lit8 v8, v8, 0x10

    .line 1385
    .line 1386
    iput v8, v7, Lxqs;->b:I

    .line 1387
    .line 1388
    iput v4, v7, Lxqs;->f:I

    .line 1389
    .line 1390
    invoke-virtual {v1}, Laawz;->O()V

    .line 1391
    .line 1392
    .line 1393
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 1394
    .line 1395
    check-cast v4, Lxqz;

    .line 1396
    .line 1397
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 1398
    .line 1399
    .line 1400
    move-result-object v7

    .line 1401
    check-cast v7, Lxqs;

    .line 1402
    .line 1403
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1404
    .line 1405
    .line 1406
    iput-object v7, v4, Lxqz;->ae:Lxqs;

    .line 1407
    .line 1408
    iget v7, v4, Lxqz;->d:I

    .line 1409
    .line 1410
    or-int/lit16 v7, v7, 0x4000

    .line 1411
    .line 1412
    iput v7, v4, Lxqz;->d:I

    .line 1413
    .line 1414
    invoke-static {v2}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 1415
    .line 1416
    .line 1417
    move-result-object v2

    .line 1418
    iget-object v2, v2, Lqjq;->b:Lxtr;

    .line 1419
    .line 1420
    invoke-virtual {v1}, Laawz;->O()V

    .line 1421
    .line 1422
    .line 1423
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 1424
    .line 1425
    check-cast v4, Lxqz;

    .line 1426
    .line 1427
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1428
    .line 1429
    .line 1430
    iput-object v2, v4, Lxqz;->E:Lxtr;

    .line 1431
    .line 1432
    iget v2, v4, Lxqz;->b:I

    .line 1433
    .line 1434
    const/high16 v7, 0x40000000    # 2.0f

    .line 1435
    .line 1436
    or-int/2addr v2, v7

    .line 1437
    iput v2, v4, Lxqz;->b:I

    .line 1438
    .line 1439
    sget-object v2, Lxpn;->a:Lxpn;

    .line 1440
    .line 1441
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 1442
    .line 1443
    .line 1444
    move-result-object v2

    .line 1445
    const v4, 0x7f14090f

    .line 1446
    .line 1447
    .line 1448
    invoke-virtual {v3, v4}, Lqzm;->ak(I)Z

    .line 1449
    .line 1450
    .line 1451
    move-result v4

    .line 1452
    if-eqz v4, :cond_1b

    .line 1453
    .line 1454
    const v4, 0x7f14090f

    .line 1455
    .line 1456
    .line 1457
    invoke-virtual {v3, v4, v5}, Lcgm;->x(IZ)Z

    .line 1458
    .line 1459
    .line 1460
    move-result v4

    .line 1461
    invoke-virtual {v2}, Laawz;->O()V

    .line 1462
    .line 1463
    .line 1464
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 1465
    .line 1466
    check-cast v5, Lxpn;

    .line 1467
    .line 1468
    iget v7, v5, Lxpn;->b:I

    .line 1469
    .line 1470
    or-int/2addr v7, v6

    .line 1471
    iput v7, v5, Lxpn;->b:I

    .line 1472
    .line 1473
    iput-boolean v4, v5, Lxpn;->c:Z

    .line 1474
    .line 1475
    :cond_1b
    const v4, 0x7f140911

    .line 1476
    .line 1477
    .line 1478
    invoke-virtual {v3, v4}, Lqzm;->ak(I)Z

    .line 1479
    .line 1480
    .line 1481
    move-result v4

    .line 1482
    if-eqz v4, :cond_1d

    .line 1483
    .line 1484
    const v4, 0x7f140911

    .line 1485
    .line 1486
    .line 1487
    invoke-virtual {v3, v4, v12}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 1488
    .line 1489
    .line 1490
    move-result-object v4

    .line 1491
    if-eqz v4, :cond_1d

    .line 1492
    .line 1493
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 1494
    .line 1495
    .line 1496
    move-result v5

    .line 1497
    if-nez v5, :cond_1d

    .line 1498
    .line 1499
    invoke-static {v4}, Lfbh;->m(Ljava/lang/String;)Ljava/util/List;

    .line 1500
    .line 1501
    .line 1502
    move-result-object v4

    .line 1503
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1504
    .line 1505
    .line 1506
    move-result-object v4

    .line 1507
    :goto_9
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 1508
    .line 1509
    .line 1510
    move-result v5

    .line 1511
    if-eqz v5, :cond_1d

    .line 1512
    .line 1513
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1514
    .line 1515
    .line 1516
    move-result-object v5

    .line 1517
    check-cast v5, Ljava/lang/Integer;

    .line 1518
    .line 1519
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 1520
    .line 1521
    .line 1522
    move-result v5

    .line 1523
    invoke-virtual {v2}, Laawz;->O()V

    .line 1524
    .line 1525
    .line 1526
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 1527
    .line 1528
    check-cast v6, Lxpn;

    .line 1529
    .line 1530
    iget-object v7, v6, Lxpn;->d:Laaxl;

    .line 1531
    .line 1532
    invoke-interface {v7}, Laaxl;->c()Z

    .line 1533
    .line 1534
    .line 1535
    move-result v8

    .line 1536
    if-nez v8, :cond_1c

    .line 1537
    .line 1538
    invoke-static {v7}, Laaxe;->C(Laaxl;)Laaxl;

    .line 1539
    .line 1540
    .line 1541
    move-result-object v7

    .line 1542
    iput-object v7, v6, Lxpn;->d:Laaxl;

    .line 1543
    .line 1544
    :cond_1c
    iget-object v6, v6, Lxpn;->d:Laaxl;

    .line 1545
    .line 1546
    invoke-interface {v6, v5}, Laaxl;->g(I)V

    .line 1547
    .line 1548
    .line 1549
    goto :goto_9

    .line 1550
    :cond_1d
    const v4, 0x7f140913

    .line 1551
    .line 1552
    .line 1553
    invoke-virtual {v3, v4}, Lqzm;->ak(I)Z

    .line 1554
    .line 1555
    .line 1556
    move-result v4

    .line 1557
    if-eqz v4, :cond_1f

    .line 1558
    .line 1559
    const v4, 0x7f140913

    .line 1560
    .line 1561
    .line 1562
    invoke-virtual {v3, v4, v12}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 1563
    .line 1564
    .line 1565
    move-result-object v3

    .line 1566
    if-eqz v3, :cond_1f

    .line 1567
    .line 1568
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 1569
    .line 1570
    .line 1571
    move-result v4

    .line 1572
    if-nez v4, :cond_1f

    .line 1573
    .line 1574
    invoke-static {v3}, Lfbh;->m(Ljava/lang/String;)Ljava/util/List;

    .line 1575
    .line 1576
    .line 1577
    move-result-object v3

    .line 1578
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1579
    .line 1580
    .line 1581
    move-result-object v3

    .line 1582
    :goto_a
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1583
    .line 1584
    .line 1585
    move-result v4

    .line 1586
    if-eqz v4, :cond_1f

    .line 1587
    .line 1588
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1589
    .line 1590
    .line 1591
    move-result-object v4

    .line 1592
    check-cast v4, Ljava/lang/Integer;

    .line 1593
    .line 1594
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 1595
    .line 1596
    .line 1597
    move-result v4

    .line 1598
    invoke-virtual {v2}, Laawz;->O()V

    .line 1599
    .line 1600
    .line 1601
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 1602
    .line 1603
    check-cast v5, Lxpn;

    .line 1604
    .line 1605
    iget-object v6, v5, Lxpn;->e:Laaxl;

    .line 1606
    .line 1607
    invoke-interface {v6}, Laaxl;->c()Z

    .line 1608
    .line 1609
    .line 1610
    move-result v7

    .line 1611
    if-nez v7, :cond_1e

    .line 1612
    .line 1613
    invoke-static {v6}, Laaxe;->C(Laaxl;)Laaxl;

    .line 1614
    .line 1615
    .line 1616
    move-result-object v6

    .line 1617
    iput-object v6, v5, Lxpn;->e:Laaxl;

    .line 1618
    .line 1619
    :cond_1e
    iget-object v5, v5, Lxpn;->e:Laaxl;

    .line 1620
    .line 1621
    invoke-interface {v5, v4}, Laaxl;->g(I)V

    .line 1622
    .line 1623
    .line 1624
    goto :goto_a

    .line 1625
    :cond_1f
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 1626
    .line 1627
    .line 1628
    move-result-object v2

    .line 1629
    check-cast v2, Lxpn;

    .line 1630
    .line 1631
    invoke-virtual {v1}, Laawz;->O()V

    .line 1632
    .line 1633
    .line 1634
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 1635
    .line 1636
    check-cast v3, Lxqz;

    .line 1637
    .line 1638
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1639
    .line 1640
    .line 1641
    iput-object v2, v3, Lxqz;->at:Lxpn;

    .line 1642
    .line 1643
    iget v2, v3, Lxqz;->e:I

    .line 1644
    .line 1645
    or-int/lit8 v2, v2, 0x10

    .line 1646
    .line 1647
    iput v2, v3, Lxqz;->e:I

    .line 1648
    .line 1649
    invoke-virtual {v0}, Lfbh;->l()Z

    .line 1650
    .line 1651
    .line 1652
    const/16 v2, 0xd

    .line 1653
    .line 1654
    invoke-virtual {v0, v1, v2}, Lfbh;->o(Laawz;I)V

    .line 1655
    .line 1656
    .line 1657
    return-void

    .line 1658
    :cond_20
    const/4 v0, 0x0

    .line 1659
    throw v0
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lfbh;->q()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final synthetic g(Lqhy;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    invoke-direct {p0}, Lfbh;->q()Lqia;

    .line 2
    .line 3
    .line 4
    sget-object p0, Lfbi;->a:[Lqic;

    .line 5
    .line 6
    return-object p0
.end method

.method public final j(Ljava/lang/String;)V
    .locals 10

    .line 1
    iget-object v0, p0, Lfbh;->n:Lxuz;

    .line 2
    .line 3
    sget-object v1, Lxuz;->a:Lxuz;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lfbh;->o:Lxuy;

    .line 8
    .line 9
    sget-object v2, Lxuy;->a:Lxuy;

    .line 10
    .line 11
    if-eq v0, v2, :cond_4

    .line 12
    .line 13
    :cond_0
    invoke-static {p1}, Lfbh;->d(Ljava/lang/String;)Lxuy;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    sget-object v0, Lxuy;->e:Lxuy;

    .line 18
    .line 19
    if-ne p1, v0, :cond_1

    .line 20
    .line 21
    iget-object v2, p0, Lfbh;->q:Ljava/lang/String;

    .line 22
    .line 23
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-nez v2, :cond_1

    .line 28
    .line 29
    iget-object v2, p0, Lfbh;->f:Lqhs;

    .line 30
    .line 31
    iget-object v3, p0, Lfbh;->q:Ljava/lang/String;

    .line 32
    .line 33
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    iget v4, p1, Lxuy;->f:I

    .line 38
    .line 39
    const-string v5, ".Done"

    .line 40
    .line 41
    invoke-virtual {v3, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    invoke-interface {v2, v3, v4}, Lqhs;->d(Ljava/lang/String;I)V

    .line 46
    .line 47
    .line 48
    :cond_1
    iget-object v2, p0, Lfbh;->e:Landroid/content/Context;

    .line 49
    .line 50
    new-instance v3, Lskr;

    .line 51
    .line 52
    invoke-direct {v3, v2}, Lskr;-><init>(Landroid/content/Context;)V

    .line 53
    .line 54
    .line 55
    invoke-static {v2}, Lqte;->e(Landroid/content/Context;)Lqte;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    invoke-virtual {v2}, Lqte;->t()[Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    array-length v2, v2

    .line 64
    const/4 v4, 0x1

    .line 65
    const/4 v5, 0x0

    .line 66
    if-nez v2, :cond_2

    .line 67
    .line 68
    move v2, v4

    .line 69
    goto :goto_0

    .line 70
    :cond_2
    move v2, v5

    .line 71
    :goto_0
    sget-object v6, Lxqz;->a:Lxqz;

    .line 72
    .line 73
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 74
    .line 75
    .line 76
    move-result-object v6

    .line 77
    sget-object v7, Lxva;->a:Lxva;

    .line 78
    .line 79
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 80
    .line 81
    .line 82
    move-result-object v7

    .line 83
    iget-object v8, p0, Lfbh;->n:Lxuz;

    .line 84
    .line 85
    invoke-virtual {v7}, Laawz;->O()V

    .line 86
    .line 87
    .line 88
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 89
    .line 90
    check-cast v9, Lxva;

    .line 91
    .line 92
    iget v8, v8, Lxuz;->e:I

    .line 93
    .line 94
    iput v8, v9, Lxva;->c:I

    .line 95
    .line 96
    iget v8, v9, Lxva;->b:I

    .line 97
    .line 98
    or-int/2addr v8, v4

    .line 99
    iput v8, v9, Lxva;->b:I

    .line 100
    .line 101
    iget-object v8, p0, Lfbh;->o:Lxuy;

    .line 102
    .line 103
    invoke-virtual {v7}, Laawz;->O()V

    .line 104
    .line 105
    .line 106
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 107
    .line 108
    check-cast v9, Lxva;

    .line 109
    .line 110
    iget v8, v8, Lxuy;->f:I

    .line 111
    .line 112
    iput v8, v9, Lxva;->d:I

    .line 113
    .line 114
    iget v8, v9, Lxva;->b:I

    .line 115
    .line 116
    or-int/lit8 v8, v8, 0x2

    .line 117
    .line 118
    iput v8, v9, Lxva;->b:I

    .line 119
    .line 120
    invoke-virtual {v7}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 124
    .line 125
    check-cast v8, Lxva;

    .line 126
    .line 127
    iget v9, p1, Lxuy;->f:I

    .line 128
    .line 129
    iput v9, v8, Lxva;->e:I

    .line 130
    .line 131
    iget v9, v8, Lxva;->b:I

    .line 132
    .line 133
    or-int/lit8 v9, v9, 0x4

    .line 134
    .line 135
    iput v9, v8, Lxva;->b:I

    .line 136
    .line 137
    if-eq p1, v0, :cond_3

    .line 138
    .line 139
    iget-object v0, p0, Lfbh;->p:Lxuy;

    .line 140
    .line 141
    if-eq p1, v0, :cond_3

    .line 142
    .line 143
    move v4, v5

    .line 144
    :cond_3
    invoke-virtual {v7}, Laawz;->O()V

    .line 145
    .line 146
    .line 147
    iget-object p1, v7, Laawz;->b:Laaxe;

    .line 148
    .line 149
    check-cast p1, Lxva;

    .line 150
    .line 151
    iget v0, p1, Lxva;->b:I

    .line 152
    .line 153
    or-int/lit8 v0, v0, 0x8

    .line 154
    .line 155
    iput v0, p1, Lxva;->b:I

    .line 156
    .line 157
    iput-boolean v4, p1, Lxva;->f:Z

    .line 158
    .line 159
    invoke-virtual {v3}, Lskr;->o()Z

    .line 160
    .line 161
    .line 162
    move-result p1

    .line 163
    invoke-virtual {v7}, Laawz;->O()V

    .line 164
    .line 165
    .line 166
    iget-object v0, v7, Laawz;->b:Laaxe;

    .line 167
    .line 168
    check-cast v0, Lxva;

    .line 169
    .line 170
    iget v4, v0, Lxva;->b:I

    .line 171
    .line 172
    or-int/lit8 v4, v4, 0x10

    .line 173
    .line 174
    iput v4, v0, Lxva;->b:I

    .line 175
    .line 176
    iput-boolean p1, v0, Lxva;->g:Z

    .line 177
    .line 178
    invoke-virtual {v3}, Lskr;->q()Z

    .line 179
    .line 180
    .line 181
    move-result p1

    .line 182
    invoke-virtual {v7}, Laawz;->O()V

    .line 183
    .line 184
    .line 185
    iget-object v0, v7, Laawz;->b:Laaxe;

    .line 186
    .line 187
    check-cast v0, Lxva;

    .line 188
    .line 189
    iget v3, v0, Lxva;->b:I

    .line 190
    .line 191
    or-int/lit8 v3, v3, 0x20

    .line 192
    .line 193
    iput v3, v0, Lxva;->b:I

    .line 194
    .line 195
    iput-boolean p1, v0, Lxva;->h:Z

    .line 196
    .line 197
    iget-boolean p1, p0, Lfbh;->r:Z

    .line 198
    .line 199
    invoke-virtual {v7}, Laawz;->O()V

    .line 200
    .line 201
    .line 202
    iget-object v0, v7, Laawz;->b:Laaxe;

    .line 203
    .line 204
    check-cast v0, Lxva;

    .line 205
    .line 206
    iget v3, v0, Lxva;->b:I

    .line 207
    .line 208
    or-int/lit16 v3, v3, 0x80

    .line 209
    .line 210
    iput v3, v0, Lxva;->b:I

    .line 211
    .line 212
    iput-boolean p1, v0, Lxva;->j:Z

    .line 213
    .line 214
    iget-boolean p1, p0, Lfbh;->s:Z

    .line 215
    .line 216
    invoke-virtual {v7}, Laawz;->O()V

    .line 217
    .line 218
    .line 219
    iget-object v0, v7, Laawz;->b:Laaxe;

    .line 220
    .line 221
    check-cast v0, Lxva;

    .line 222
    .line 223
    iget v3, v0, Lxva;->b:I

    .line 224
    .line 225
    or-int/lit16 v3, v3, 0x100

    .line 226
    .line 227
    iput v3, v0, Lxva;->b:I

    .line 228
    .line 229
    iput-boolean p1, v0, Lxva;->k:Z

    .line 230
    .line 231
    invoke-virtual {v7}, Laawz;->O()V

    .line 232
    .line 233
    .line 234
    iget-object p1, v7, Laawz;->b:Laaxe;

    .line 235
    .line 236
    check-cast p1, Lxva;

    .line 237
    .line 238
    iget v0, p1, Lxva;->b:I

    .line 239
    .line 240
    or-int/lit8 v0, v0, 0x40

    .line 241
    .line 242
    iput v0, p1, Lxva;->b:I

    .line 243
    .line 244
    iput-boolean v2, p1, Lxva;->i:Z

    .line 245
    .line 246
    invoke-virtual {v6}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object p1, v6, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast p1, Lxqz;

    .line 252
    .line 253
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    check-cast v0, Lxva;

    .line 258
    .line 259
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    iput-object v0, p1, Lxqz;->Z:Lxva;

    .line 263
    .line 264
    iget v0, p1, Lxqz;->d:I

    .line 265
    .line 266
    or-int/lit8 v0, v0, 0x20

    .line 267
    .line 268
    iput v0, p1, Lxqz;->d:I

    .line 269
    .line 270
    const/16 p1, 0x76

    .line 271
    .line 272
    invoke-virtual {p0, v6, p1}, Lfbh;->o(Laawz;I)V

    .line 273
    .line 274
    .line 275
    iput-object v1, p0, Lfbh;->n:Lxuz;

    .line 276
    .line 277
    sget-object p1, Lxuy;->a:Lxuy;

    .line 278
    .line 279
    iput-object p1, p0, Lfbh;->o:Lxuy;

    .line 280
    .line 281
    iput-object p1, p0, Lfbh;->p:Lxuy;

    .line 282
    .line 283
    const/4 p1, 0x0

    .line 284
    iput-object p1, p0, Lfbh;->q:Ljava/lang/String;

    .line 285
    .line 286
    iput-boolean v5, p0, Lfbh;->r:Z

    .line 287
    .line 288
    iput-boolean v5, p0, Lfbh;->s:Z

    .line 289
    .line 290
    :cond_4
    return-void
.end method

.method public final k()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lfbh;->q()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lqhj;

    .line 6
    .line 7
    iget-object v0, v0, Lqhj;->b:Lqic;

    .line 8
    .line 9
    sget-object v1, Lgyn;->af:Lgyn;

    .line 10
    .line 11
    if-ne v0, v1, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x2

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    sget-object v1, Lgyn;->ag:Lgyn;

    .line 16
    .line 17
    if-ne v0, v1, :cond_1

    .line 18
    .line 19
    const/4 v0, 0x3

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    const/4 v0, -0x1

    .line 22
    :goto_0
    if-ltz v0, :cond_2

    .line 23
    .line 24
    iget-object p0, p0, Lfbh;->f:Lqhs;

    .line 25
    .line 26
    const-string v1, "ShortcutKeys.Triggered"

    .line 27
    .line 28
    invoke-interface {p0, v1, v0}, Lqhs;->d(Ljava/lang/String;I)V

    .line 29
    .line 30
    .line 31
    :cond_2
    return-void
.end method

.method public final l()Z
    .locals 7

    .line 1
    invoke-static {}, Lttq;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Lfbh;->e:Landroid/content/Context;

    .line 8
    .line 9
    invoke-static {v0}, Lttq;->i(Landroid/content/Context;)Llbv;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v1}, Llbv;->g()Llhc;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-virtual {v2}, Llhc;->b()Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-eqz v2, :cond_2

    .line 22
    .line 23
    invoke-static {v0}, Lttq;->d(Landroid/content/Context;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    iget-object p0, p0, Lfbh;->t:Laawz;

    .line 28
    .line 29
    const/4 v2, 0x1

    .line 30
    if-nez v0, :cond_0

    .line 31
    .line 32
    invoke-virtual {p0}, Laawz;->O()V

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 36
    .line 37
    check-cast p0, Lxqz;

    .line 38
    .line 39
    sget-object v0, Lxqz;->a:Lxqz;

    .line 40
    .line 41
    const/4 v0, 0x0

    .line 42
    iput-object v0, p0, Lxqz;->aD:Lxww;

    .line 43
    .line 44
    iget v0, p0, Lxqz;->e:I

    .line 45
    .line 46
    const v1, -0x80001

    .line 47
    .line 48
    .line 49
    and-int/2addr v0, v1

    .line 50
    iput v0, p0, Lxqz;->e:I

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_0
    sget-object v0, Lxww;->a:Lxww;

    .line 54
    .line 55
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    invoke-static {v1}, Lttq;->j(Llbv;)Z

    .line 60
    .line 61
    .line 62
    move-result v4

    .line 63
    invoke-virtual {v3}, Laawz;->O()V

    .line 64
    .line 65
    .line 66
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 67
    .line 68
    check-cast v5, Lxww;

    .line 69
    .line 70
    iget v6, v5, Lxww;->b:I

    .line 71
    .line 72
    or-int/2addr v6, v2

    .line 73
    iput v6, v5, Lxww;->b:I

    .line 74
    .line 75
    iput-boolean v4, v5, Lxww;->c:Z

    .line 76
    .line 77
    invoke-virtual {v1}, Llbv;->f()Z

    .line 78
    .line 79
    .line 80
    move-result v1

    .line 81
    invoke-virtual {v3}, Laawz;->O()V

    .line 82
    .line 83
    .line 84
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 85
    .line 86
    check-cast v4, Lxww;

    .line 87
    .line 88
    iget v5, v4, Lxww;->b:I

    .line 89
    .line 90
    or-int/lit8 v5, v5, 0x2

    .line 91
    .line 92
    iput v5, v4, Lxww;->b:I

    .line 93
    .line 94
    iput-boolean v1, v4, Lxww;->d:Z

    .line 95
    .line 96
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    check-cast v1, Lxww;

    .line 101
    .line 102
    invoke-virtual {p0}, Laawz;->O()V

    .line 103
    .line 104
    .line 105
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 106
    .line 107
    check-cast p0, Lxqz;

    .line 108
    .line 109
    sget-object v3, Lxqz;->a:Lxqz;

    .line 110
    .line 111
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    iget-object v3, p0, Lxqz;->aD:Lxww;

    .line 115
    .line 116
    if-eqz v3, :cond_1

    .line 117
    .line 118
    if-eq v3, v0, :cond_1

    .line 119
    .line 120
    invoke-virtual {v0, v3}, Laaxe;->o(Laaxe;)Laawz;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    invoke-virtual {v0, v1}, Laawz;->T(Laaxe;)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {v0}, Laawz;->K()Laaxe;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    check-cast v0, Lxww;

    .line 132
    .line 133
    iput-object v0, p0, Lxqz;->aD:Lxww;

    .line 134
    .line 135
    goto :goto_0

    .line 136
    :cond_1
    iput-object v1, p0, Lxqz;->aD:Lxww;

    .line 137
    .line 138
    :goto_0
    iget v0, p0, Lxqz;->e:I

    .line 139
    .line 140
    const/high16 v1, 0x80000

    .line 141
    .line 142
    or-int/2addr v0, v1

    .line 143
    iput v0, p0, Lxqz;->e:I

    .line 144
    .line 145
    goto :goto_1

    .line 146
    :cond_2
    const/4 v2, 0x0

    .line 147
    :goto_1
    return v2
.end method

.method final n(IJ)I
    .locals 1

    .line 1
    iget-object v0, p0, Lfbh;->h:Lqzm;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lqzm;->n(I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-direct {p0, p1, p2, p3}, Lfbh;->r(Ljava/lang/String;J)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final o(Laawz;I)V
    .locals 7

    .line 1
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 2
    .line 3
    check-cast v0, Lxqz;

    .line 4
    .line 5
    iget v0, v0, Lxqz;->b:I

    .line 6
    .line 7
    const/high16 v1, 0x40000000    # 2.0f

    .line 8
    .line 9
    and-int/2addr v0, v1

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Lfbh;->e:Landroid/content/Context;

    .line 13
    .line 14
    invoke-static {v0}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iget-object v0, v0, Lqjq;->a:Lxtr;

    .line 19
    .line 20
    invoke-virtual {p1}, Laawz;->O()V

    .line 21
    .line 22
    .line 23
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 24
    .line 25
    check-cast v2, Lxqz;

    .line 26
    .line 27
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    iput-object v0, v2, Lxqz;->E:Lxtr;

    .line 31
    .line 32
    iget v0, v2, Lxqz;->b:I

    .line 33
    .line 34
    or-int/2addr v0, v1

    .line 35
    iput v0, v2, Lxqz;->b:I

    .line 36
    .line 37
    :cond_0
    iget-object v0, p0, Lfbh;->f:Lqhs;

    .line 38
    .line 39
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    check-cast v1, Lxqz;

    .line 44
    .line 45
    invoke-direct {p0}, Lfbh;->q()Lqia;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    check-cast v2, Lqhj;

    .line 50
    .line 51
    iget-wide v3, v2, Lqhj;->c:J

    .line 52
    .line 53
    invoke-direct {p0}, Lfbh;->q()Lqia;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Lqhj;

    .line 58
    .line 59
    iget-wide v5, p0, Lqhj;->d:J

    .line 60
    .line 61
    move v2, p2

    .line 62
    invoke-interface/range {v0 .. v6}, Lqhs;->f(Lxqz;IJJ)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p1}, Laawz;->R()V

    .line 66
    .line 67
    .line 68
    return-void
.end method

.method public final p(I)V
    .locals 4

    .line 1
    sget-object v0, Lxux;->a:Lxux;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lxux;

    .line 13
    .line 14
    const/4 v2, 0x1

    .line 15
    iput v2, v1, Lxux;->c:I

    .line 16
    .line 17
    iget v3, v1, Lxux;->b:I

    .line 18
    .line 19
    or-int/2addr v3, v2

    .line 20
    iput v3, v1, Lxux;->b:I

    .line 21
    .line 22
    iget-object v1, p0, Lfbh;->t:Laawz;

    .line 23
    .line 24
    invoke-virtual {v1}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v2, Lxqz;

    .line 30
    .line 31
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lxux;

    .line 36
    .line 37
    sget-object v3, Lxqz;->a:Lxqz;

    .line 38
    .line 39
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    iput-object v0, v2, Lxqz;->bp:Lxux;

    .line 43
    .line 44
    iget v0, v2, Lxqz;->g:I

    .line 45
    .line 46
    or-int/lit8 v0, v0, 0x2

    .line 47
    .line 48
    iput v0, v2, Lxqz;->g:I

    .line 49
    .line 50
    invoke-virtual {p0, v1, p1}, Lfbh;->o(Laawz;I)V

    .line 51
    .line 52
    .line 53
    return-void
.end method
