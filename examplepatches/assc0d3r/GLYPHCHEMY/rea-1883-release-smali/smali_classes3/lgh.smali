.class public final synthetic Llgh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Landroid/content/Context;Lqhw;Lizp;I)V
    .locals 0

    .line 1
    iput p4, p0, Llgh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Llgh;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Llgh;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Llgh;->a:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Llgt;Ljava/lang/String;Llgm;I)V
    .locals 0

    .line 13
    iput p4, p0, Llgh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llgh;->a:Ljava/lang/Object;

    iput-object p2, p0, Llgh;->b:Ljava/lang/Object;

    iput-object p3, p0, Llgh;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lvgc;Lywd;Ljava/lang/String;I)V
    .locals 0

    .line 14
    iput p4, p0, Llgh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llgh;->c:Ljava/lang/Object;

    iput-object p2, p0, Llgh;->a:Ljava/lang/Object;

    iput-object p3, p0, Llgh;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>([BLaayi;Ljava/lang/Class;I)V
    .locals 0

    .line 15
    iput p4, p0, Llgh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llgh;->b:Ljava/lang/Object;

    iput-object p2, p0, Llgh;->c:Ljava/lang/Object;

    iput-object p3, p0, Llgh;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Llgh;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_8

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_6

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_3

    .line 10
    .line 11
    iget-object v0, p0, Llgh;->b:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v2, p0, Llgh;->a:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object p0, p0, Llgh;->c:Ljava/lang/Object;

    .line 16
    .line 17
    :try_start_0
    check-cast v2, Lywd;

    .line 18
    .line 19
    iget-object v2, v2, Lywd;->a:Ljava/lang/Object;

    .line 20
    .line 21
    invoke-static {v2}, Lypv;->a(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0}, Lypv;->a(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    new-instance v3, Landroid/content/Intent;

    .line 28
    .line 29
    const-string v4, "com.google.android.build.data.Properties"

    .line 30
    .line 31
    invoke-direct {v3, v4}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    move-object v4, v0

    .line 35
    check-cast v4, Ljava/lang/String;

    .line 36
    .line 37
    invoke-virtual {v3, v4}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 38
    .line 39
    .line 40
    check-cast v2, Landroid/content/pm/PackageManager;

    .line 41
    .line 42
    const v4, 0xc0280

    .line 43
    .line 44
    .line 45
    invoke-virtual {v2, v3, v4}, Landroid/content/pm/PackageManager;->queryIntentServices(Landroid/content/Intent;I)Ljava/util/List;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 50
    .line 51
    .line 52
    move-result v3

    .line 53
    if-eqz v3, :cond_0

    .line 54
    .line 55
    sget-object p0, Lypv;->a:Lypu;

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_0
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 59
    .line 60
    .line 61
    move-result v3

    .line 62
    if-gt v3, v1, :cond_2

    .line 63
    .line 64
    const/4 v1, 0x0

    .line 65
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    check-cast v1, Landroid/content/pm/ResolveInfo;

    .line 70
    .line 71
    iget-object v1, v1, Landroid/content/pm/ResolveInfo;->serviceInfo:Landroid/content/pm/ServiceInfo;

    .line 72
    .line 73
    iget-object v1, v1, Landroid/content/pm/ServiceInfo;->metaData:Landroid/os/Bundle;

    .line 74
    .line 75
    const-string v2, "com.google.android.build.data.properties"

    .line 76
    .line 77
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 78
    .line 79
    .line 80
    move-result v1

    .line 81
    if-nez v1, :cond_1

    .line 82
    .line 83
    sget-object p0, Lypv;->a:Lypu;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_1
    :try_start_1
    check-cast p0, Lvgc;

    .line 87
    .line 88
    invoke-virtual {p0}, Lvgc;->a()Landroid/content/res/Resources;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    invoke-virtual {p0, v1}, Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    sget-object v1, Laawt;->a:Laawt;

    .line 97
    .line 98
    sget-object v2, Lypu;->a:Lypu;

    .line 99
    .line 100
    invoke-static {v2, p0, v1}, Laaxe;->w(Laaxe;Ljava/io/InputStream;Laawt;)Laaxe;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    check-cast p0, Lypu;
    :try_end_1
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 105
    .line 106
    goto :goto_0

    .line 107
    :catch_0
    :try_start_2
    sget-object p0, Lypv;->a:Lypu;

    .line 108
    .line 109
    :goto_0
    iget-wide v1, p0, Lypu;->b:J

    .line 110
    .line 111
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    return-object p0

    .line 116
    :cond_2
    new-instance p0, Ljava/io/IOException;

    .line 117
    .line 118
    const-string v1, "Failed to resolve target AndroidBuildData"

    .line 119
    .line 120
    invoke-direct {p0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    throw p0
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1

    .line 124
    :catch_1
    move-exception p0

    .line 125
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    const-string v1, "PhenotypeResourceReader"

    .line 130
    .line 131
    const-string v2, "Failed to read baseline CL for package "

    .line 132
    .line 133
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    invoke-static {v1, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 138
    .line 139
    .line 140
    const-wide/16 v0, -0x1

    .line 141
    .line 142
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    return-object p0

    .line 147
    :cond_3
    sget v0, Lscw;->f:I

    .line 148
    .line 149
    iget-object v0, p0, Llgh;->a:Ljava/lang/Object;

    .line 150
    .line 151
    iget-object v1, p0, Llgh;->c:Ljava/lang/Object;

    .line 152
    .line 153
    :try_start_3
    sget-object v2, Lrxu;->c:Lomh;

    .line 154
    .line 155
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v2

    .line 159
    check-cast v2, Ljava/lang/Boolean;

    .line 160
    .line 161
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 162
    .line 163
    .line 164
    move-result v2
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_2

    .line 165
    iget-object p0, p0, Llgh;->b:Ljava/lang/Object;

    .line 166
    .line 167
    if-eqz v2, :cond_4

    .line 168
    .line 169
    :try_start_4
    check-cast p0, [B

    .line 170
    .line 171
    invoke-static {p0}, Laawg;->v([B)Laawg;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    invoke-virtual {p0}, Laawg;->g()Laawj;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    invoke-virtual {p0}, Laawj;->F()V

    .line 180
    .line 181
    .line 182
    invoke-interface {v1}, Laayi;->G()Laayh;

    .line 183
    .line 184
    .line 185
    move-result-object v2

    .line 186
    invoke-static {}, Laawt;->a()Laawt;

    .line 187
    .line 188
    .line 189
    move-result-object v3

    .line 190
    invoke-interface {v2, p0, v3}, Laayh;->H(Laawj;Laawt;)V

    .line 191
    .line 192
    .line 193
    invoke-interface {v2}, Laayh;->L()Laayi;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    goto :goto_1

    .line 198
    :cond_4
    invoke-interface {v1}, Laayi;->G()Laayh;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    invoke-static {}, Laawt;->a()Laawt;

    .line 203
    .line 204
    .line 205
    move-result-object v3

    .line 206
    check-cast p0, [B

    .line 207
    .line 208
    invoke-interface {v2, p0, v3}, Laayh;->B([BLaawt;)Laayh;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    invoke-interface {p0}, Laayh;->L()Laayi;

    .line 213
    .line 214
    .line 215
    move-result-object p0

    .line 216
    :goto_1
    move-object v2, v0

    .line 217
    check-cast v2, Ljava/lang/Class;

    .line 218
    .line 219
    invoke-virtual {v2, p0}, Ljava/lang/Class;->isInstance(Ljava/lang/Object;)Z

    .line 220
    .line 221
    .line 222
    move-result v2

    .line 223
    if-eqz v2, :cond_5

    .line 224
    .line 225
    check-cast v0, Ljava/lang/Class;

    .line 226
    .line 227
    invoke-virtual {v0, p0}, Ljava/lang/Class;->cast(Ljava/lang/Object;)Ljava/lang/Object;

    .line 228
    .line 229
    .line 230
    move-result-object p0

    .line 231
    check-cast p0, Laayi;
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_2

    .line 232
    .line 233
    goto :goto_2

    .line 234
    :catch_2
    :cond_5
    move-object p0, v1

    .line 235
    goto :goto_2

    .line 236
    :cond_6
    sget-object v0, Ljaj;->a:Lrfj;

    .line 237
    .line 238
    invoke-virtual {v0}, Lrfj;->m()Z

    .line 239
    .line 240
    .line 241
    move-result v0

    .line 242
    if-eqz v0, :cond_7

    .line 243
    .line 244
    iget-object v0, p0, Llgh;->a:Ljava/lang/Object;

    .line 245
    .line 246
    iget-object v1, p0, Llgh;->b:Ljava/lang/Object;

    .line 247
    .line 248
    iget-object p0, p0, Llgh;->c:Ljava/lang/Object;

    .line 249
    .line 250
    new-instance v2, Ljad;

    .line 251
    .line 252
    check-cast p0, Landroid/content/Context;

    .line 253
    .line 254
    invoke-direct {v2, p0, v1, v0}, Ljad;-><init>(Landroid/content/Context;Lqhw;Lntb;)V

    .line 255
    .line 256
    .line 257
    invoke-static {v2}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    goto :goto_2

    .line 262
    :cond_7
    sget-object p0, Lwpr;->a:Lwpr;

    .line 263
    .line 264
    goto :goto_2

    .line 265
    :cond_8
    iget-object v0, p0, Llgh;->c:Ljava/lang/Object;

    .line 266
    .line 267
    iget-object v1, p0, Llgh;->b:Ljava/lang/Object;

    .line 268
    .line 269
    iget-object p0, p0, Llgh;->a:Ljava/lang/Object;

    .line 270
    .line 271
    new-instance v2, Llgr;

    .line 272
    .line 273
    check-cast p0, Llgt;

    .line 274
    .line 275
    check-cast v1, Ljava/lang/String;

    .line 276
    .line 277
    check-cast v0, Llgm;

    .line 278
    .line 279
    invoke-direct {v2, p0, v1, v0}, Llgr;-><init>(Llgt;Ljava/lang/String;Llgm;)V

    .line 280
    .line 281
    .line 282
    move-object p0, v2

    .line 283
    :goto_2
    return-object p0
.end method
