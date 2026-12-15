.class public final Lwie;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwid;


# instance fields
.field public final a:Lwic;

.field private final b:Lwil;

.field private final c:Lwia;

.field private final d:Lwin;

.field private final e:Landroid/os/Handler;


# direct methods
.method public constructor <init>(Lwil;Lwic;Lwia;Lwin;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/os/Handler;

    .line 5
    .line 6
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lwie;->e:Landroid/os/Handler;

    .line 14
    .line 15
    iput-object p1, p0, Lwie;->b:Lwil;

    .line 16
    .line 17
    iput-object p2, p0, Lwie;->a:Lwic;

    .line 18
    .line 19
    iput-object p3, p0, Lwie;->c:Lwia;

    .line 20
    .line 21
    iput-object p4, p0, Lwie;->d:Lwin;

    .line 22
    .line 23
    return-void
.end method

.method public static h(Ljava/util/List;)Ljava/util/List;
    .locals 2

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 8
    .line 9
    .line 10
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Ljava/util/Locale;

    .line 25
    .line 26
    invoke-virtual {v1}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    return-object v0
.end method


# virtual methods
.method public final a(Ljava/util/List;)Lmgt;
    .locals 3

    .line 1
    iget-object p0, p0, Lwie;->b:Lwil;

    .line 2
    .line 3
    iget-object v0, p0, Lwil;->b:Lwgx;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Lwil;->b()Lmgt;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    sget-object v0, Lwil;->c:Lcdy;

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    new-array v1, v1, [Ljava/lang/Object;

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    aput-object p1, v1, v2

    .line 19
    .line 20
    const-string v2, "deferredInstall(%s)"

    .line 21
    .line 22
    invoke-virtual {v0, v2, v1}, Lcdy;->y(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    new-instance v0, Llhc;

    .line 26
    .line 27
    const/4 v1, 0x0

    .line 28
    invoke-direct {v0, v1, v1}, Llhc;-><init>([B[B)V

    .line 29
    .line 30
    .line 31
    iget-object v1, p0, Lwil;->b:Lwgx;

    .line 32
    .line 33
    new-instance v2, Lwii;

    .line 34
    .line 35
    invoke-direct {v2, p0, v0, p1, v0}, Lwii;-><init>(Lwil;Llhc;Ljava/util/List;Llhc;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v1, v2, v0}, Lwgx;->e(Lwgo;Llhc;)V

    .line 39
    .line 40
    .line 41
    iget-object p0, v0, Llhc;->a:Ljava/lang/Object;

    .line 42
    .line 43
    :goto_0
    check-cast p0, Lmgt;

    .line 44
    .line 45
    return-object p0
.end method

.method public final b(Lwig;)Lmgt;
    .locals 12

    .line 1
    new-instance v5, Lcdy;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-direct {v5, v0, v0, v0}, Lcdy;-><init>([B[B[B)V

    .line 5
    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-virtual {v5, v1}, Lcdy;->D(I)V

    .line 9
    .line 10
    .line 11
    iget-object v2, p1, Lwig;->b:Ljava/util/List;

    .line 12
    .line 13
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    const/4 v4, 0x0

    .line 18
    if-nez v3, :cond_1

    .line 19
    .line 20
    iget-object v3, p0, Lwie;->c:Lwia;

    .line 21
    .line 22
    invoke-virtual {v3}, Lwia;->c()Ljava/util/Set;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    if-eqz v3, :cond_1

    .line 27
    .line 28
    new-instance v6, Ljava/util/HashSet;

    .line 29
    .line 30
    invoke-direct {v6}, Ljava/util/HashSet;-><init>()V

    .line 31
    .line 32
    .line 33
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 38
    .line 39
    .line 40
    move-result v7

    .line 41
    if-eqz v7, :cond_0

    .line 42
    .line 43
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v7

    .line 47
    check-cast v7, Ljava/util/Locale;

    .line 48
    .line 49
    invoke-virtual {v7}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v7

    .line 53
    invoke-interface {v6, v7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_0
    invoke-interface {v3, v6}, Ljava/util/Set;->containsAll(Ljava/util/Collection;)Z

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    if-eqz v2, :cond_2

    .line 62
    .line 63
    :cond_1
    iget-object v2, p1, Lwig;->a:Ljava/util/List;

    .line 64
    .line 65
    invoke-virtual {p0}, Lwie;->d()Ljava/util/Set;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    invoke-interface {v3, v2}, Ljava/util/Set;->containsAll(Ljava/util/Collection;)Z

    .line 70
    .line 71
    .line 72
    move-result v3

    .line 73
    if-eqz v3, :cond_2

    .line 74
    .line 75
    iget-object v3, p0, Lwie;->d:Lwin;

    .line 76
    .line 77
    invoke-virtual {v3}, Lwin;->b()Ljava/util/Set;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    invoke-static {v2, v3}, Ljava/util/Collections;->disjoint(Ljava/util/Collection;Ljava/util/Collection;)Z

    .line 82
    .line 83
    .line 84
    move-result v2

    .line 85
    if-eqz v2, :cond_2

    .line 86
    .line 87
    iget-object v0, p0, Lwie;->e:Landroid/os/Handler;

    .line 88
    .line 89
    new-instance v1, Luzi;

    .line 90
    .line 91
    const/16 v2, 0x12

    .line 92
    .line 93
    invoke-direct {v1, p0, p1, v2}, Luzi;-><init>(Lwie;Lwig;I)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v0, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 97
    .line 98
    .line 99
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    invoke-static {p0}, Lpjh;->bs(Ljava/lang/Object;)Lmgt;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    goto :goto_4

    .line 108
    :cond_2
    iget-object v2, p0, Lwie;->d:Lwin;

    .line 109
    .line 110
    iget-object v3, p1, Lwig;->a:Ljava/util/List;

    .line 111
    .line 112
    const-class v6, Lwin;

    .line 113
    .line 114
    monitor-enter v6

    .line 115
    :try_start_0
    invoke-virtual {v2}, Lwin;->b()Ljava/util/Set;

    .line 116
    .line 117
    .line 118
    move-result-object v7

    .line 119
    new-instance v8, Ljava/util/HashSet;

    .line 120
    .line 121
    invoke-direct {v8}, Ljava/util/HashSet;-><init>()V

    .line 122
    .line 123
    .line 124
    invoke-interface {v7}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 125
    .line 126
    .line 127
    move-result-object v7

    .line 128
    move v9, v4

    .line 129
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 130
    .line 131
    .line 132
    move-result v10

    .line 133
    if-eqz v10, :cond_4

    .line 134
    .line 135
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v10

    .line 139
    check-cast v10, Ljava/lang/String;

    .line 140
    .line 141
    invoke-interface {v3, v10}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 142
    .line 143
    .line 144
    move-result v11

    .line 145
    if-eqz v11, :cond_3

    .line 146
    .line 147
    move v9, v1

    .line 148
    goto :goto_2

    .line 149
    :cond_3
    invoke-interface {v8, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 150
    .line 151
    .line 152
    :goto_2
    goto :goto_1

    .line 153
    :cond_4
    if-eqz v9, :cond_5

    .line 154
    .line 155
    :try_start_1
    invoke-virtual {v2}, Lwin;->a()Landroid/content/SharedPreferences;

    .line 156
    .line 157
    .line 158
    move-result-object v2

    .line 159
    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 160
    .line 161
    .line 162
    move-result-object v2

    .line 163
    const-string v3, "modules_to_uninstall_if_emulated"

    .line 164
    .line 165
    invoke-interface {v2, v3, v8}, Landroid/content/SharedPreferences$Editor;->putStringSet(Ljava/lang/String;Ljava/util/Set;)Landroid/content/SharedPreferences$Editor;

    .line 166
    .line 167
    .line 168
    move-result-object v2

    .line 169
    invoke-interface {v2}, Landroid/content/SharedPreferences$Editor;->apply()V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 170
    .line 171
    .line 172
    :catch_0
    :cond_5
    :try_start_2
    monitor-exit v6
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 173
    iget-object p0, p0, Lwie;->b:Lwil;

    .line 174
    .line 175
    iget-object v3, p1, Lwig;->a:Ljava/util/List;

    .line 176
    .line 177
    iget-object p1, p1, Lwig;->b:Ljava/util/List;

    .line 178
    .line 179
    invoke-static {p1}, Lwie;->h(Ljava/util/List;)Ljava/util/List;

    .line 180
    .line 181
    .line 182
    move-result-object p1

    .line 183
    iget-object v2, p0, Lwil;->b:Lwgx;

    .line 184
    .line 185
    if-nez v2, :cond_6

    .line 186
    .line 187
    invoke-static {}, Lwil;->b()Lmgt;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    goto :goto_3

    .line 192
    :cond_6
    sget-object v2, Lwil;->c:Lcdy;

    .line 193
    .line 194
    const/4 v6, 0x2

    .line 195
    new-array v6, v6, [Ljava/lang/Object;

    .line 196
    .line 197
    aput-object v3, v6, v4

    .line 198
    .line 199
    aput-object p1, v6, v1

    .line 200
    .line 201
    const-string v1, "startInstall(%s,%s)"

    .line 202
    .line 203
    invoke-virtual {v2, v1, v6}, Lcdy;->y(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 204
    .line 205
    .line 206
    new-instance v2, Llhc;

    .line 207
    .line 208
    invoke-direct {v2, v0, v0}, Llhc;-><init>([B[B)V

    .line 209
    .line 210
    .line 211
    iget-object v7, p0, Lwil;->b:Lwgx;

    .line 212
    .line 213
    new-instance v0, Lwih;

    .line 214
    .line 215
    move-object v6, v2

    .line 216
    move-object v1, p0

    .line 217
    move-object v4, p1

    .line 218
    invoke-direct/range {v0 .. v6}, Lwih;-><init>(Lwil;Llhc;Ljava/util/Collection;Ljava/util/Collection;Lcdy;Llhc;)V

    .line 219
    .line 220
    .line 221
    invoke-virtual {v7, v0, v2}, Lwgx;->e(Lwgo;Llhc;)V

    .line 222
    .line 223
    .line 224
    iget-object p0, v2, Llhc;->a:Ljava/lang/Object;

    .line 225
    .line 226
    :goto_3
    check-cast p0, Lmgt;

    .line 227
    .line 228
    :goto_4
    return-object p0

    .line 229
    :goto_5
    :try_start_3
    monitor-exit v6
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 230
    throw p0

    .line 231
    :catchall_0
    move-exception v0

    .line 232
    move-object p0, v0

    .line 233
    goto :goto_5
.end method

.method public final c()Ljava/util/Set;
    .locals 0

    .line 1
    iget-object p0, p0, Lwie;->c:Lwia;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwia;->c()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    sget-object p0, Ljava/util/Collections;->EMPTY_SET:Ljava/util/Set;

    .line 10
    .line 11
    :cond_0
    return-object p0
.end method

.method public final d()Ljava/util/Set;
    .locals 0

    .line 1
    iget-object p0, p0, Lwie;->c:Lwia;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwia;->b()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final declared-synchronized e(Lwio;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lwie;->a:Lwic;

    .line 3
    .line 4
    invoke-virtual {v0, p1}, Lwgm;->b(Lwgn;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw p1

    .line 11
    :catchall_0
    move-exception p1

    .line 12
    goto :goto_0
.end method

.method public final declared-synchronized f(Lwio;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lwie;->a:Lwic;

    .line 3
    .line 4
    invoke-virtual {v0, p1}, Lwgm;->c(Lwgn;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw p1

    .line 11
    :catchall_0
    move-exception p1

    .line 12
    goto :goto_0
.end method

.method public final g(Lwim;Landroid/app/Activity;I)Z
    .locals 7

    .line 1
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iget p0, p1, Lwim;->b:I

    .line 5
    .line 6
    const/16 v0, 0x8

    .line 7
    .line 8
    if-ne p0, v0, :cond_0

    .line 9
    .line 10
    iget-object p0, p1, Lwim;->h:Landroid/app/PendingIntent;

    .line 11
    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/app/PendingIntent;->getIntentSender()Landroid/content/IntentSender;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    const/4 v5, 0x0

    .line 19
    const/4 v6, 0x0

    .line 20
    const/4 v3, 0x0

    .line 21
    const/4 v4, 0x0

    .line 22
    move-object v0, p2

    .line 23
    move v2, p3

    .line 24
    invoke-virtual/range {v0 .. v6}, Landroid/app/Activity;->startIntentSenderForResult(Landroid/content/IntentSender;ILandroid/content/Intent;III)V

    .line 25
    .line 26
    .line 27
    const/4 p0, 0x1

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const/4 p0, 0x0

    .line 30
    :goto_0
    return p0
.end method
