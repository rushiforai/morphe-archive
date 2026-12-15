.class public final Lqqn;
.super Lojv;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lpjq;

.field private c:Lrjl;

.field private d:Lrix;

.field private e:Landroid/database/ContentObserver;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/oem/updater/OemConfigsUpdaterExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqqn;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lpjq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqqn;->b:Lpjq;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 6

    .line 1
    iget-object v0, p0, Lqqn;->c:Lrjl;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Lrjl;->e()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lqqn;->c:Lrjl;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lqqn;->d:Lrix;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    const-class v2, Lriy;

    .line 16
    .line 17
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    invoke-virtual {v3, v0, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 22
    .line 23
    .line 24
    iput-object v1, p0, Lqqn;->d:Lrix;

    .line 25
    .line 26
    :cond_1
    iget-object v0, p0, Lqqn;->e:Landroid/database/ContentObserver;

    .line 27
    .line 28
    if-eqz v0, :cond_2

    .line 29
    .line 30
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    iget-object v2, p0, Lqqn;->e:Landroid/database/ContentObserver;

    .line 35
    .line 36
    invoke-static {v0, v2}, Lslw;->B(Landroid/content/Context;Landroid/database/ContentObserver;)Z

    .line 37
    .line 38
    .line 39
    sget-object v0, Lqqn;->a:Lxhg;

    .line 40
    .line 41
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    check-cast v0, Lxhd;

    .line 46
    .line 47
    const/16 v2, 0x5d

    .line 48
    .line 49
    const-string v3, "OemConfigsUpdaterExtension.java"

    .line 50
    .line 51
    const-string v4, "com/google/android/libraries/inputmethod/oem/updater/OemConfigsUpdaterExtension"

    .line 52
    .line 53
    const-string v5, "onDestroyExtension"

    .line 54
    .line 55
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    check-cast v0, Lxhd;

    .line 60
    .line 61
    const-string v2, "Unregister content observer."

    .line 62
    .line 63
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    iput-object v1, p0, Lqqn;->e:Landroid/database/ContentObserver;

    .line 67
    .line 68
    :cond_2
    return-void
.end method

.method public final e()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lqqf;->a(Landroid/content/Context;)Lqqf;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lqqn;->b:Lpjq;

    .line 10
    .line 11
    invoke-virtual {v1}, Lpjq;->ad()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v0, v1}, Lqqf;->d(Landroid/content/Context;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_0

    .line 26
    .line 27
    sget-object v0, Lqqn;->a:Lxhg;

    .line 28
    .line 29
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Lxhd;

    .line 34
    .line 35
    const/16 v1, 0x6b

    .line 36
    .line 37
    const-string v2, "OemConfigsUpdaterExtension.java"

    .line 38
    .line 39
    const-string v3, "com/google/android/libraries/inputmethod/oem/updater/OemConfigsUpdaterExtension"

    .line 40
    .line 41
    const-string v4, "maybeUpdateOemConditionalConfig"

    .line 42
    .line 43
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    check-cast v0, Lxhd;

    .line 48
    .line 49
    const-string v1, "Reactivate keyboard because of oem configs change"

    .line 50
    .line 51
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-virtual {p0}, Loki;->X()V

    .line 59
    .line 60
    .line 61
    :cond_0
    return-void
.end method

.method public final if()V
    .locals 8

    .line 1
    new-instance v0, Lqqk;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lqqk;-><init>(Lqqn;)V

    .line 4
    .line 5
    .line 6
    iput-object v0, p0, Lqqn;->c:Lrjl;

    .line 7
    .line 8
    sget-object v1, Lnqi;->a:Lnqi;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lrjl;->d(Ljava/util/concurrent/Executor;)V

    .line 11
    .line 12
    .line 13
    new-instance v0, Lqql;

    .line 14
    .line 15
    invoke-direct {v0, p0}, Lqql;-><init>(Lqqn;)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lqqn;->d:Lrix;

    .line 19
    .line 20
    const-class v2, Lriy;

    .line 21
    .line 22
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    invoke-virtual {v3, v0, v2, v1}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-static {v0}, Lqqf;->a(Landroid/content/Context;)Lqqf;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    iget-object v0, v0, Lqqf;->c:Lqpw;

    .line 38
    .line 39
    if-eqz v0, :cond_8

    .line 40
    .line 41
    iget-object v1, v0, Lqpw;->d:Laaxu;

    .line 42
    .line 43
    invoke-interface {v1}, Laaxu;->size()I

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    if-eqz v1, :cond_8

    .line 48
    .line 49
    new-instance v1, Lxad;

    .line 50
    .line 51
    invoke-direct {v1}, Lxad;-><init>()V

    .line 52
    .line 53
    .line 54
    iget-object v0, v0, Lqpw;->d:Laaxu;

    .line 55
    .line 56
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    if-eqz v2, :cond_7

    .line 65
    .line 66
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    check-cast v2, Lqpt;

    .line 71
    .line 72
    iget-object v2, v2, Lqpt;->c:Lqps;

    .line 73
    .line 74
    if-nez v2, :cond_0

    .line 75
    .line 76
    sget-object v2, Lqps;->a:Lqps;

    .line 77
    .line 78
    :cond_0
    iget-object v2, v2, Lqps;->p:Laaxu;

    .line 79
    .line 80
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 85
    .line 86
    .line 87
    move-result v3

    .line 88
    if-eqz v3, :cond_6

    .line 89
    .line 90
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v3

    .line 94
    check-cast v3, Lqqa;

    .line 95
    .line 96
    iget v4, v3, Lqqa;->b:I

    .line 97
    .line 98
    invoke-static {v4}, Lqqb;->b(I)Lqqb;

    .line 99
    .line 100
    .line 101
    move-result-object v4

    .line 102
    if-nez v4, :cond_1

    .line 103
    .line 104
    sget-object v4, Lqqb;->e:Lqqb;

    .line 105
    .line 106
    :cond_1
    iget-object v3, v3, Lqqa;->c:Ljava/lang/String;

    .line 107
    .line 108
    invoke-virtual {v4}, Lqqb;->ordinal()I

    .line 109
    .line 110
    .line 111
    move-result v4

    .line 112
    const/4 v5, 0x1

    .line 113
    if-eq v4, v5, :cond_4

    .line 114
    .line 115
    const/4 v5, 0x2

    .line 116
    if-eq v4, v5, :cond_3

    .line 117
    .line 118
    const/4 v5, 0x3

    .line 119
    if-eq v4, v5, :cond_2

    .line 120
    .line 121
    const/4 v3, 0x0

    .line 122
    goto :goto_2

    .line 123
    :cond_2
    invoke-static {v3}, Landroid/provider/Settings$Secure;->getUriFor(Ljava/lang/String;)Landroid/net/Uri;

    .line 124
    .line 125
    .line 126
    move-result-object v3

    .line 127
    goto :goto_2

    .line 128
    :cond_3
    invoke-static {v3}, Landroid/provider/Settings$System;->getUriFor(Ljava/lang/String;)Landroid/net/Uri;

    .line 129
    .line 130
    .line 131
    move-result-object v3

    .line 132
    goto :goto_2

    .line 133
    :cond_4
    invoke-static {v3}, Landroid/provider/Settings$Global;->getUriFor(Ljava/lang/String;)Landroid/net/Uri;

    .line 134
    .line 135
    .line 136
    move-result-object v3

    .line 137
    :goto_2
    if-eqz v3, :cond_5

    .line 138
    .line 139
    invoke-virtual {v1, v3}, Lxad;->h(Ljava/lang/Object;)V

    .line 140
    .line 141
    .line 142
    :cond_5
    goto :goto_1

    .line 143
    :cond_6
    goto :goto_0

    .line 144
    :cond_7
    invoke-virtual {v1}, Lxad;->g()Lxaf;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    goto :goto_3

    .line 149
    :cond_8
    sget-object v0, Lxej;->a:Lxej;

    .line 150
    .line 151
    :goto_3
    invoke-virtual {v0}, Lxaf;->isEmpty()Z

    .line 152
    .line 153
    .line 154
    move-result v1

    .line 155
    if-nez v1, :cond_a

    .line 156
    .line 157
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 158
    .line 159
    .line 160
    move-result-object v1

    .line 161
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 166
    .line 167
    .line 168
    move-result v2

    .line 169
    if-eqz v2, :cond_a

    .line 170
    .line 171
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v2

    .line 175
    check-cast v2, Landroid/net/Uri;

    .line 176
    .line 177
    iget-object v3, p0, Lqqn;->e:Landroid/database/ContentObserver;

    .line 178
    .line 179
    if-nez v3, :cond_9

    .line 180
    .line 181
    new-instance v3, Lqqm;

    .line 182
    .line 183
    new-instance v4, Landroid/os/Handler;

    .line 184
    .line 185
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 186
    .line 187
    .line 188
    move-result-object v5

    .line 189
    invoke-direct {v4, v5}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 190
    .line 191
    .line 192
    invoke-direct {v3, p0, v4}, Lqqm;-><init>(Lqqn;Landroid/os/Handler;)V

    .line 193
    .line 194
    .line 195
    iput-object v3, p0, Lqqn;->e:Landroid/database/ContentObserver;

    .line 196
    .line 197
    :cond_9
    const/4 v3, 0x0

    .line 198
    iget-object v4, p0, Lqqn;->e:Landroid/database/ContentObserver;

    .line 199
    .line 200
    invoke-static {v1, v2, v3, v4}, Lslw;->A(Landroid/content/Context;Landroid/net/Uri;ZLandroid/database/ContentObserver;)Z

    .line 201
    .line 202
    .line 203
    sget-object v3, Lqqn;->a:Lxhg;

    .line 204
    .line 205
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object v3

    .line 209
    check-cast v3, Lxhd;

    .line 210
    .line 211
    const/16 v4, 0x8e

    .line 212
    .line 213
    const-string v5, "OemConfigsUpdaterExtension.java"

    .line 214
    .line 215
    const-string v6, "com/google/android/libraries/inputmethod/oem/updater/OemConfigsUpdaterExtension"

    .line 216
    .line 217
    const-string v7, "registerContentObserver"

    .line 218
    .line 219
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object v3

    .line 223
    check-cast v3, Lxhd;

    .line 224
    .line 225
    const-string v4, "Register content observer to setting uri %s"

    .line 226
    .line 227
    invoke-interface {v3, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 228
    .line 229
    .line 230
    goto :goto_4

    .line 231
    :cond_a
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
