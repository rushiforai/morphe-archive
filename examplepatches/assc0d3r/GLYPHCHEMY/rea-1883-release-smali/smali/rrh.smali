.class public final Lrrh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final A:Lomh;

.field private static final B:Lwyx;

.field public static final a:Lxhg;

.field public static final b:Z

.field public static final c:Z

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;

.field public static final g:Lomh;

.field public static final h:Lomh;

.field public static final i:Lomh;

.field public static final j:Lomh;

.field public static final k:Lrrg;

.field public static final l:Lrrg;

.field public static final m:Lrrg;

.field public static final n:Lomd;

.field public static final o:Lomh;

.field public static final p:Lomh;

.field public static final q:Lomh;

.field public static final r:Lomh;

.field public static final s:Lomh;

.field public static final t:Lomh;

.field public static final u:Lomh;

.field public static final v:Lomh;

.field public static final w:Lomh;

.field public static final x:Lomh;

.field public static final y:Lomh;

.field private static final z:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 10

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/theme/core/ThemeFlags"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrrh;->a:Lxhg;

    .line 8
    .line 9
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 10
    .line 11
    const/16 v1, 0x1f

    .line 12
    .line 13
    const/4 v2, 0x1

    .line 14
    const/4 v3, 0x0

    .line 15
    if-lt v0, v1, :cond_0

    .line 16
    .line 17
    move v0, v2

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move v0, v3

    .line 20
    :goto_0
    sput-boolean v0, Lrrh;->b:Z

    .line 21
    .line 22
    sput-boolean v0, Lrrh;->c:Z

    .line 23
    .line 24
    const-string v0, "config_default_themes_dir"

    .line 25
    .line 26
    const-string v1, "ro.com.google.ime.themes_dir"

    .line 27
    .line 28
    const-string v4, ""

    .line 29
    .line 30
    invoke-static {v0, v4, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lrrh;->d:Lomh;

    .line 38
    .line 39
    const-string v0, "config_default_theme_file"

    .line 40
    .line 41
    const-string v1, "ro.com.google.ime.theme_file"

    .line 42
    .line 43
    invoke-static {v0, v4, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 48
    .line 49
    .line 50
    sput-object v0, Lrrh;->e:Lomh;

    .line 51
    .line 52
    const-string v0, "config_default_dark_theme_file"

    .line 53
    .line 54
    const-string v1, "ro.com.google.ime.d_theme_file"

    .line 55
    .line 56
    invoke-static {v0, v4, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 61
    .line 62
    .line 63
    sput-object v0, Lrrh;->f:Lomh;

    .line 64
    .line 65
    const-string v0, "enable_key_border_by_default_new_user_timestamp"

    .line 66
    .line 67
    const-wide v4, 0x16e82abfda0L

    .line 68
    .line 69
    .line 70
    .line 71
    .line 72
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 77
    .line 78
    .line 79
    sput-object v0, Lrrh;->g:Lomh;

    .line 80
    .line 81
    const-string v0, "migrate_theme_color_tokens"

    .line 82
    .line 83
    invoke-static {v0, v3}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 88
    .line 89
    .line 90
    sput-object v0, Lrrh;->h:Lomh;

    .line 91
    .line 92
    const-string v0, "disable_gm3_color_token_overrides"

    .line 93
    .line 94
    invoke-static {v0, v3}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 99
    .line 100
    .line 101
    sput-object v0, Lrrh;->i:Lomh;

    .line 102
    .line 103
    const-string v0, "enable_theme_overlay_wrapping"

    .line 104
    .line 105
    invoke-static {v0, v3}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 110
    .line 111
    .line 112
    sput-object v0, Lrrh;->j:Lomh;

    .line 113
    .line 114
    new-instance v0, Lrrg;

    .line 115
    .line 116
    new-instance v1, Ljjr;

    .line 117
    .line 118
    const/16 v4, 0x13

    .line 119
    .line 120
    invoke-direct {v1, v4}, Ljjr;-><init>(I)V

    .line 121
    .line 122
    .line 123
    new-instance v5, Ljjr;

    .line 124
    .line 125
    const/16 v6, 0x14

    .line 126
    .line 127
    invoke-direct {v5, v6}, Ljjr;-><init>(I)V

    .line 128
    .line 129
    .line 130
    const-string v7, "belka_ui"

    .line 131
    .line 132
    invoke-static {v7, v1, v5}, Lomd;->b(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Function;)Lomd;

    .line 133
    .line 134
    .line 135
    move-result-object v1

    .line 136
    sget-object v5, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 137
    .line 138
    invoke-direct {v0, v1, v5}, Lrrg;-><init>(Lomd;Ljava/lang/Object;)V

    .line 139
    .line 140
    .line 141
    sput-object v0, Lrrh;->k:Lrrg;

    .line 142
    .line 143
    new-instance v1, Lrrg;

    .line 144
    .line 145
    new-instance v7, Lrrf;

    .line 146
    .line 147
    invoke-direct {v7, v2}, Lrrf;-><init>(I)V

    .line 148
    .line 149
    .line 150
    new-instance v2, Ljjr;

    .line 151
    .line 152
    invoke-direct {v2, v6}, Ljjr;-><init>(I)V

    .line 153
    .line 154
    .line 155
    const-string v8, "belka_background"

    .line 156
    .line 157
    invoke-static {v8, v7, v2}, Lomd;->b(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Function;)Lomd;

    .line 158
    .line 159
    .line 160
    move-result-object v2

    .line 161
    invoke-direct {v1, v2, v5}, Lrrg;-><init>(Lomd;Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    sput-object v1, Lrrh;->l:Lrrg;

    .line 165
    .line 166
    new-instance v2, Lrrg;

    .line 167
    .line 168
    new-instance v7, Lrrf;

    .line 169
    .line 170
    invoke-direct {v7, v3}, Lrrf;-><init>(I)V

    .line 171
    .line 172
    .line 173
    new-instance v8, Ljjr;

    .line 174
    .line 175
    invoke-direct {v8, v6}, Ljjr;-><init>(I)V

    .line 176
    .line 177
    .line 178
    const-string v9, "belka_rounded_keyboard"

    .line 179
    .line 180
    invoke-static {v9, v7, v8}, Lomd;->b(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Function;)Lomd;

    .line 181
    .line 182
    .line 183
    move-result-object v7

    .line 184
    invoke-direct {v2, v7, v5}, Lrrg;-><init>(Lomd;Ljava/lang/Object;)V

    .line 185
    .line 186
    .line 187
    sput-object v2, Lrrh;->m:Lrrg;

    .line 188
    .line 189
    new-instance v5, Ljjr;

    .line 190
    .line 191
    invoke-direct {v5, v4}, Ljjr;-><init>(I)V

    .line 192
    .line 193
    .line 194
    new-instance v4, Ljjr;

    .line 195
    .line 196
    invoke-direct {v4, v6}, Ljjr;-><init>(I)V

    .line 197
    .line 198
    .line 199
    const-string v6, "belka_center_key"

    .line 200
    .line 201
    invoke-static {v6, v5, v4}, Lomd;->b(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Function;)Lomd;

    .line 202
    .line 203
    .line 204
    move-result-object v4

    .line 205
    sput-object v4, Lrrh;->n:Lomd;

    .line 206
    .line 207
    const/4 v4, 0x0

    .line 208
    sput-object v4, Lrrh;->z:Lomh;

    .line 209
    .line 210
    sput-object v4, Lrrh;->A:Lomh;

    .line 211
    .line 212
    const-string v4, "more_pill_keys"

    .line 213
    .line 214
    invoke-static {v4, v3}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 215
    .line 216
    .line 217
    move-result-object v4

    .line 218
    invoke-static {v4}, Lply;->c(Lomh;)V

    .line 219
    .line 220
    .line 221
    sput-object v4, Lrrh;->o:Lomh;

    .line 222
    .line 223
    const-string v4, "consistent_keys"

    .line 224
    .line 225
    invoke-static {v4, v3}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 226
    .line 227
    .line 228
    move-result-object v4

    .line 229
    invoke-static {v4}, Lply;->c(Lomh;)V

    .line 230
    .line 231
    .line 232
    sput-object v4, Lrrh;->p:Lomh;

    .line 233
    .line 234
    const-string v4, "semi_rounded_key_radius_max_dp"

    .line 235
    .line 236
    const-wide v5, 0x407f400000000000L    # 500.0

    .line 237
    .line 238
    .line 239
    .line 240
    .line 241
    invoke-static {v4, v5, v6}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 242
    .line 243
    .line 244
    move-result-object v4

    .line 245
    invoke-static {v4}, Lply;->c(Lomh;)V

    .line 246
    .line 247
    .line 248
    sput-object v4, Lrrh;->q:Lomh;

    .line 249
    .line 250
    const-string v4, "semi_rounded_key_radius_ratio_width"

    .line 251
    .line 252
    const-wide v5, 0x3fd3333340000000L    # 0.30000001192092896

    .line 253
    .line 254
    .line 255
    .line 256
    .line 257
    invoke-static {v4, v5, v6}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 258
    .line 259
    .line 260
    move-result-object v4

    .line 261
    invoke-static {v4}, Lply;->c(Lomh;)V

    .line 262
    .line 263
    .line 264
    sput-object v4, Lrrh;->r:Lomh;

    .line 265
    .line 266
    const-string v4, "semi_rounded_key_radius_ratio_height"

    .line 267
    .line 268
    invoke-static {v4, v5, v6}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 269
    .line 270
    .line 271
    move-result-object v4

    .line 272
    invoke-static {v4}, Lply;->c(Lomh;)V

    .line 273
    .line 274
    .line 275
    sput-object v4, Lrrh;->s:Lomh;

    .line 276
    .line 277
    const-string v4, "enable_rounded_key_by_default"

    .line 278
    .line 279
    invoke-static {v4, v3}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 280
    .line 281
    .line 282
    move-result-object v4

    .line 283
    invoke-static {v4}, Lply;->c(Lomh;)V

    .line 284
    .line 285
    .line 286
    sput-object v4, Lrrh;->t:Lomh;

    .line 287
    .line 288
    const-string v4, "rounded_key_banner"

    .line 289
    .line 290
    invoke-static {v4, v3}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 291
    .line 292
    .line 293
    move-result-object v4

    .line 294
    sput-object v4, Lrrh;->u:Lomh;

    .line 295
    .line 296
    const-string v4, "enable_adjust_default_keyboard_height"

    .line 297
    .line 298
    invoke-static {v4, v3}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 299
    .line 300
    .line 301
    move-result-object v4

    .line 302
    invoke-static {v4}, Lply;->c(Lomh;)V

    .line 303
    .line 304
    .line 305
    sput-object v4, Lrrh;->v:Lomh;

    .line 306
    .line 307
    const-string v4, "use_default_display_size_theme"

    .line 308
    .line 309
    invoke-static {v4, v3}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 310
    .line 311
    .line 312
    move-result-object v4

    .line 313
    invoke-static {v4}, Lply;->c(Lomh;)V

    .line 314
    .line 315
    .line 316
    sput-object v4, Lrrh;->w:Lomh;

    .line 317
    .line 318
    const-string v4, "use_default_dpi_from_wm_service"

    .line 319
    .line 320
    invoke-static {v4, v3}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 321
    .line 322
    .line 323
    move-result-object v4

    .line 324
    invoke-static {v4}, Lply;->c(Lomh;)V

    .line 325
    .line 326
    .line 327
    sput-object v4, Lrrh;->x:Lomh;

    .line 328
    .line 329
    const-string v4, "enable_theme_dimension_decision_tree"

    .line 330
    .line 331
    invoke-static {v4, v3}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 332
    .line 333
    .line 334
    move-result-object v3

    .line 335
    invoke-static {v3}, Lply;->c(Lomh;)V

    .line 336
    .line 337
    .line 338
    sput-object v3, Lrrh;->y:Lomh;

    .line 339
    .line 340
    invoke-static {v0, v1, v2}, Lwyx;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    sput-object v0, Lrrh;->B:Lwyx;

    .line 345
    .line 346
    return-void
.end method

.method public static a(Landroid/content/Context;)V
    .locals 7

    .line 1
    sget-object v0, Lrrh;->B:Lwyx;

    .line 2
    .line 3
    move-object v1, v0

    .line 4
    check-cast v1, Lxed;

    .line 5
    .line 6
    iget v1, v1, Lxed;->d:I

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    move v3, v2

    .line 10
    :goto_0
    if-ge v2, v1, :cond_0

    .line 11
    .line 12
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v4

    .line 16
    check-cast v4, Lrrg;

    .line 17
    .line 18
    iget-object v5, v4, Lrrg;->a:Ljava/lang/Object;

    .line 19
    .line 20
    iget-object v6, v4, Lrrg;->b:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v6, Lomd;

    .line 23
    .line 24
    invoke-virtual {v6, p0}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 25
    .line 26
    .line 27
    move-result-object v6

    .line 28
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v6

    .line 32
    iput-object v6, v4, Lrrg;->a:Ljava/lang/Object;

    .line 33
    .line 34
    iget-object v4, v4, Lrrg;->a:Ljava/lang/Object;

    .line 35
    .line 36
    invoke-static {v4, v5}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    xor-int/lit8 v4, v4, 0x1

    .line 41
    .line 42
    or-int/2addr v3, v4

    .line 43
    add-int/lit8 v2, v2, 0x1

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    if-eqz v3, :cond_1

    .line 47
    .line 48
    sget-object p0, Lrrh;->a:Lxhg;

    .line 49
    .line 50
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Lxhd;

    .line 55
    .line 56
    const/16 v0, 0x10e

    .line 57
    .line 58
    const-string v1, "ThemeFlags.java"

    .line 59
    .line 60
    const-string v2, "com/google/android/libraries/inputmethod/theme/core/ThemeFlags"

    .line 61
    .line 62
    const-string v3, "refreshCachedPhenotypeFlags"

    .line 63
    .line 64
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    check-cast p0, Lxhd;

    .line 69
    .line 70
    const-string v0, "Default theme may be changed."

    .line 71
    .line 72
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    invoke-static {}, Lply;->a()V

    .line 76
    .line 77
    .line 78
    :cond_1
    return-void
.end method

.method public static b(Landroid/content/Context;)Z
    .locals 0

    .line 1
    invoke-static {p0}, Lskm;->g(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lrrh;->m:Lrrg;

    .line 8
    .line 9
    iget-object p0, p0, Lrrg;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Ljava/lang/Boolean;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method public static c(Landroid/content/Context;)Z
    .locals 0

    .line 1
    invoke-static {p0}, Lskm;->g(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lrrh;->k:Lrrg;

    .line 8
    .line 9
    iget-object p0, p0, Lrrg;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Ljava/lang/Boolean;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method public static d(Landroid/content/Context;)Z
    .locals 1

    .line 1
    invoke-static {p0}, Lskm;->g(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lrrh;->n:Lomd;

    .line 8
    .line 9
    invoke-virtual {v0, p0}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    const/4 p0, 0x1

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/4 p0, 0x0

    .line 28
    :goto_0
    return p0
.end method

.method public static e()Z
    .locals 1

    .line 1
    invoke-static {}, Lskm;->n()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-boolean v0, Lrrh;->b:Z

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 v0, 0x0

    .line 14
    :goto_0
    return v0
.end method

.method public static f(Landroid/content/Context;)Z
    .locals 2

    .line 1
    invoke-static {p0}, Lskm;->g(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x0

    .line 6
    if-nez p0, :cond_1

    .line 7
    .line 8
    sget-object p0, Lrrh;->o:Lomh;

    .line 9
    .line 10
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Ljava/lang/Boolean;

    .line 15
    .line 16
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    const/4 v1, 0x1

    .line 21
    if-nez p0, :cond_0

    .line 22
    .line 23
    sget-object p0, Lrrh;->p:Lomh;

    .line 24
    .line 25
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Ljava/lang/Boolean;

    .line 30
    .line 31
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-eqz p0, :cond_1

    .line 36
    .line 37
    :cond_0
    move v0, v1

    .line 38
    :cond_1
    return v0
.end method
