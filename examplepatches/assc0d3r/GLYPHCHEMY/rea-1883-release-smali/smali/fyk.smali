.class public final Lfyk;
.super Lojv;
.source "PG"

# interfaces
.implements Lojl;


# static fields
.field public static final a:Lxhg;

.field private static final d:Ljava/util/Random;

.field private static final e:Lxaf;


# instance fields
.field public final b:Lqhw;

.field public c:Lndy;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/crowdsource/CrowdsourceExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfyk;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Ljava/util/Random;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/util/Random;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lfyk;->d:Ljava/util/Random;

    .line 15
    .line 16
    const-string v0, "ha-NG"

    .line 17
    .line 18
    const-string v1, "yo"

    .line 19
    .line 20
    const-string v2, "ak-GH"

    .line 21
    .line 22
    const-string v3, "ig"

    .line 23
    .line 24
    invoke-static {v2, v3, v0, v1}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sput-object v0, Lfyk;->e:Lxaf;

    .line 29
    .line 30
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfyk;->b:Lqhw;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final m(Lojj;)Z
    .locals 10

    .line 1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iget-object v1, p0, Lojv;->O:Lpho;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz p1, :cond_6

    .line 9
    .line 10
    iget p1, p1, Lqey;->c:I

    .line 11
    .line 12
    const/16 v0, -0x273a

    .line 13
    .line 14
    if-ne p1, v0, :cond_6

    .line 15
    .line 16
    if-eqz v1, :cond_6

    .line 17
    .line 18
    sget-object p1, Lfyl;->b:Lona;

    .line 19
    .line 20
    invoke-virtual {p1}, Lona;->l()Laayi;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lfyo;

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    if-eqz p1, :cond_1

    .line 28
    .line 29
    iget-object p1, p1, Lfyo;->b:Laaxu;

    .line 30
    .line 31
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_1

    .line 40
    .line 41
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    check-cast v0, Lfyn;

    .line 46
    .line 47
    invoke-interface {v1}, Lpho;->i()Lskw;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    iget-object v4, v4, Lskw;->n:Ljava/lang/String;

    .line 52
    .line 53
    iget-object v5, v0, Lfyn;->b:Ljava/lang/String;

    .line 54
    .line 55
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v4

    .line 59
    if-eqz v4, :cond_0

    .line 60
    .line 61
    move-object p1, v0

    .line 62
    goto :goto_1

    .line 63
    :cond_0
    goto :goto_0

    .line 64
    :cond_1
    move-object p1, v3

    .line 65
    :goto_1
    if-eqz p1, :cond_6

    .line 66
    .line 67
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    invoke-static {v0, v3}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    const/high16 v4, -0x40800000    # -1.0f

    .line 76
    .line 77
    const-string v5, "crowdsource_eligibility_percentile"

    .line 78
    .line 79
    invoke-virtual {v0, v5, v4}, Lcgm;->a(Ljava/lang/String;F)F

    .line 80
    .line 81
    .line 82
    move-result v4

    .line 83
    const/4 v6, 0x0

    .line 84
    cmpg-float v6, v4, v6

    .line 85
    .line 86
    if-gez v6, :cond_2

    .line 87
    .line 88
    sget-object v4, Lfyk;->d:Ljava/util/Random;

    .line 89
    .line 90
    invoke-virtual {v4}, Ljava/util/Random;->nextFloat()F

    .line 91
    .line 92
    .line 93
    move-result v4

    .line 94
    invoke-virtual {v0, v5, v4}, Lqzm;->W(Ljava/lang/String;F)V

    .line 95
    .line 96
    .line 97
    :cond_2
    iget v0, p1, Lfyn;->c:F

    .line 98
    .line 99
    cmpg-float v0, v4, v0

    .line 100
    .line 101
    if-gez v0, :cond_6

    .line 102
    .line 103
    new-instance v0, Landroid/content/Intent;

    .line 104
    .line 105
    const-string v4, "android.intent.action.VIEW"

    .line 106
    .line 107
    const-string v5, "https://crowdsource.google.com"

    .line 108
    .line 109
    invoke-static {v5}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 110
    .line 111
    .line 112
    move-result-object v5

    .line 113
    invoke-direct {v0, v4, v5}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 114
    .line 115
    .line 116
    const/high16 v4, 0x10000000

    .line 117
    .line 118
    invoke-virtual {v0, v4}, Landroid/content/Intent;->setFlags(I)Landroid/content/Intent;

    .line 119
    .line 120
    .line 121
    const-string v4, "android.intent.category.BROWSABLE"

    .line 122
    .line 123
    invoke-virtual {v0, v4}, Landroid/content/Intent;->addCategory(Ljava/lang/String;)Landroid/content/Intent;

    .line 124
    .line 125
    .line 126
    const-string v8, "CrowdsourceExtension.java"

    .line 127
    .line 128
    :try_start_0
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 129
    .line 130
    .line 131
    move-result-object v4

    .line 132
    invoke-virtual {v4}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 133
    .line 134
    .line 135
    move-result-object v4

    .line 136
    invoke-virtual {v4, v0, v2}, Landroid/content/pm/PackageManager;->queryIntentActivities(Landroid/content/Intent;I)Ljava/util/List;

    .line 137
    .line 138
    .line 139
    move-result-object v3
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 140
    goto :goto_2

    .line 141
    :catch_0
    move-exception v0

    .line 142
    move-object v9, v0

    .line 143
    sget-object v0, Lfyk;->a:Lxhg;

    .line 144
    .line 145
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v4

    .line 149
    const-string v6, "checkIfDefaultBrowserIsAllowed"

    .line 150
    .line 151
    const/16 v7, 0x8f

    .line 152
    .line 153
    const-string v5, "com/google/android/apps/inputmethod/libs/crowdsource/CrowdsourceExtension"

    .line 154
    .line 155
    invoke-static/range {v4 .. v9}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 156
    .line 157
    .line 158
    :goto_2
    if-eqz v3, :cond_3

    .line 159
    .line 160
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 161
    .line 162
    .line 163
    move-result v0

    .line 164
    if-nez v0, :cond_3

    .line 165
    .line 166
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v0

    .line 170
    check-cast v0, Landroid/content/pm/ResolveInfo;

    .line 171
    .line 172
    iget-object v0, v0, Landroid/content/pm/ResolveInfo;->activityInfo:Landroid/content/pm/ActivityInfo;

    .line 173
    .line 174
    iget-object v0, v0, Landroid/content/pm/ActivityInfo;->packageName:Ljava/lang/String;

    .line 175
    .line 176
    sget-object v3, Lfyl;->c:Lomh;

    .line 177
    .line 178
    const/4 v4, 0x2

    .line 179
    invoke-static {v3, v4}, Lrfe;->e(Lomh;I)Lrfe;

    .line 180
    .line 181
    .line 182
    move-result-object v3

    .line 183
    invoke-virtual {v3, v0}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 184
    .line 185
    .line 186
    move-result v0

    .line 187
    if-nez v0, :cond_4

    .line 188
    .line 189
    goto :goto_3

    .line 190
    :cond_3
    sget-object v0, Lfyk;->a:Lxhg;

    .line 191
    .line 192
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    check-cast v0, Lxhd;

    .line 197
    .line 198
    const-string v2, "checkIfDefaultBrowserIsAllowed"

    .line 199
    .line 200
    const/16 v3, 0x94

    .line 201
    .line 202
    const-string v4, "com/google/android/apps/inputmethod/libs/crowdsource/CrowdsourceExtension"

    .line 203
    .line 204
    invoke-interface {v0, v4, v2, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    check-cast v0, Lxhd;

    .line 209
    .line 210
    const-string v2, "Failed to get default browser. The default browser may be deactivated."

    .line 211
    .line 212
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    :cond_4
    iget-object p1, p1, Lfyn;->d:Ljava/lang/String;

    .line 216
    .line 217
    iget-object v0, p0, Lfyk;->c:Lndy;

    .line 218
    .line 219
    const/4 v2, 0x1

    .line 220
    if-nez v0, :cond_6

    .line 221
    .line 222
    new-instance v0, Lfyj;

    .line 223
    .line 224
    invoke-direct {v0, p0, p1}, Lfyj;-><init>(Lfyk;Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    iput-object v0, p0, Lfyk;->c:Lndy;

    .line 228
    .line 229
    invoke-virtual {v0}, Lndy;->g()V

    .line 230
    .line 231
    .line 232
    invoke-interface {v1}, Lpho;->a()Landroid/content/Context;

    .line 233
    .line 234
    .line 235
    move-result-object p0

    .line 236
    invoke-interface {v1}, Lpho;->i()Lskw;

    .line 237
    .line 238
    .line 239
    move-result-object p1

    .line 240
    iget-object v0, p1, Lskw;->n:Ljava/lang/String;

    .line 241
    .line 242
    sget-object v1, Lnds;->a:Lndt;

    .line 243
    .line 244
    sget-object v3, Lfyk;->e:Lxaf;

    .line 245
    .line 246
    invoke-virtual {v3, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 247
    .line 248
    .line 249
    move-result v0

    .line 250
    if-eqz v0, :cond_5

    .line 251
    .line 252
    sget-object v0, Lslj;->a:Ljava/util/Map;

    .line 253
    .line 254
    invoke-virtual {p1}, Lskw;->t()Ljava/util/Locale;

    .line 255
    .line 256
    .line 257
    move-result-object v0

    .line 258
    invoke-virtual {p1}, Lskw;->a()I

    .line 259
    .line 260
    .line 261
    move-result p1

    .line 262
    invoke-static {p0, v0, p1}, Lslj;->f(Landroid/content/Context;Ljava/util/Locale;I)Landroid/content/Context;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    :cond_5
    const-string p1, "Crowdsource"

    .line 267
    .line 268
    invoke-interface {v1, p0, p1}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    :cond_6
    :goto_3
    return v2
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
