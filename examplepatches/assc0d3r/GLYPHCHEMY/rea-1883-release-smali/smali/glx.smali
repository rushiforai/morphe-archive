.class public final synthetic Lglx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lgly;

.field public final synthetic b:Landroid/net/Uri;

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:Ljava/io/File;

.field public final synthetic e:Ljava/lang/String;

.field public final synthetic f:Lxri;


# direct methods
.method public synthetic constructor <init>(Lgly;Landroid/net/Uri;Ljava/lang/String;Ljava/io/File;Ljava/lang/String;Lxri;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lglx;->a:Lgly;

    .line 5
    .line 6
    iput-object p2, p0, Lglx;->b:Landroid/net/Uri;

    .line 7
    .line 8
    iput-object p3, p0, Lglx;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Lglx;->d:Ljava/io/File;

    .line 11
    .line 12
    iput-object p5, p0, Lglx;->e:Ljava/lang/String;

    .line 13
    .line 14
    iput-object p6, p0, Lglx;->f:Lxri;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    check-cast p1, Lqnx;

    .line 2
    .line 3
    invoke-static {p1}, Lpjh;->cm(Lqnx;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Lglx;->b:Landroid/net/Uri;

    .line 8
    .line 9
    if-eqz v0, :cond_3

    .line 10
    .line 11
    iget-object v0, p0, Lglx;->a:Lgly;

    .line 12
    .line 13
    iget-object p1, p1, Lqnx;->e:Laawg;

    .line 14
    .line 15
    invoke-virtual {p1}, Laawg;->A()[B

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    iget-object v0, v0, Lgly;->f:Lwqz;

    .line 20
    .line 21
    invoke-interface {v0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lwrk;

    .line 26
    .line 27
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    if-eqz v2, :cond_2

    .line 32
    .line 33
    iget-object v2, p0, Lglx;->d:Ljava/io/File;

    .line 34
    .line 35
    iget-object v3, p0, Lglx;->c:Ljava/lang/String;

    .line 36
    .line 37
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    check-cast v4, Lgtg;

    .line 42
    .line 43
    invoke-virtual {v4}, Lgtg;->s()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    new-instance v5, Ljava/lang/StringBuilder;

    .line 48
    .line 49
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    const/16 v6, 0x2e

    .line 56
    .line 57
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    new-instance v5, Ljava/io/File;

    .line 68
    .line 69
    invoke-direct {v5, v2, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    sget-object v2, Lgly;->b:Lskp;

    .line 73
    .line 74
    invoke-virtual {v2, p1, v5}, Lskp;->j([BLjava/io/File;)Z

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    if-eqz p1, :cond_1

    .line 79
    .line 80
    iget-object p1, p0, Lglx;->f:Lxri;

    .line 81
    .line 82
    iget-object p0, p0, Lglx;->e:Ljava/lang/String;

    .line 83
    .line 84
    invoke-static {}, Lozf;->a()Loze;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    invoke-static {v5}, Lsld;->e(Ljava/io/File;)Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object v4

    .line 92
    invoke-static {v4, v5}, Lwze;->k(Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 93
    .line 94
    .line 95
    move-result-object v4

    .line 96
    invoke-virtual {v2, v4}, Loze;->n(Lwze;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v4

    .line 103
    check-cast v4, Lgtg;

    .line 104
    .line 105
    iget v4, v4, Lgtg;->a:I

    .line 106
    .line 107
    invoke-virtual {v2, v4}, Loze;->v(I)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    check-cast v0, Lgtg;

    .line 115
    .line 116
    iget v0, v0, Lgtg;->b:I

    .line 117
    .line 118
    invoke-virtual {v2, v0}, Loze;->j(I)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v2, p0}, Loze;->s(Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v2, v1}, Loze;->l(Landroid/net/Uri;)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {v2, v3}, Loze;->k(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {v2, p1}, Loze;->g(Lxri;)V

    .line 131
    .line 132
    .line 133
    const-string p1, "tenor_gif"

    .line 134
    .line 135
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 136
    .line 137
    .line 138
    move-result p0

    .line 139
    if-eqz p0, :cond_0

    .line 140
    .line 141
    const-string p0, "tenor.com"

    .line 142
    .line 143
    iput-object p0, v2, Loze;->d:Ljava/lang/String;

    .line 144
    .line 145
    :cond_0
    invoke-virtual {v2}, Loze;->a()Lozf;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    return-object p0

    .line 150
    :cond_1
    sget-object p0, Lgly;->a:Lxhg;

    .line 151
    .line 152
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    check-cast p0, Lxhd;

    .line 157
    .line 158
    const/16 p1, 0x6a

    .line 159
    .line 160
    const-string v0, "ContentManager.java"

    .line 161
    .line 162
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentManager"

    .line 163
    .line 164
    const-string v4, "downloadImage"

    .line 165
    .line 166
    invoke-interface {p0, v3, v4, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    check-cast p0, Lxhd;

    .line 171
    .line 172
    const-string p1, "Failed to write downloaded bytes from %s to cache file"

    .line 173
    .line 174
    invoke-interface {p0, p1, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 175
    .line 176
    .line 177
    const/4 p0, 0x0

    .line 178
    invoke-virtual {v2, v5, p0}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 179
    .line 180
    .line 181
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 182
    .line 183
    const-string p1, "Failed to write downloaded bytes to cache file"

    .line 184
    .line 185
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    throw p0

    .line 189
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 190
    .line 191
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object p1

    .line 195
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    const-string v0, "Failed to decode downloaded image at "

    .line 200
    .line 201
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 202
    .line 203
    .line 204
    move-result-object p1

    .line 205
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    throw p0

    .line 209
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 210
    .line 211
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 212
    .line 213
    .line 214
    move-result-object p1

    .line 215
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object p1

    .line 219
    const-string v0, "Failed to get response for "

    .line 220
    .line 221
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    throw p0
.end method
