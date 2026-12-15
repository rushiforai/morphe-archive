.class final Llnj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Handler$Callback;


# instance fields
.field final synthetic a:Llng;


# direct methods
.method public constructor <init>(Llng;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llnj;->a:Llng;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final handleMessage(Landroid/os/Message;)Z
    .locals 8

    .line 1
    iget v0, p1, Landroid/os/Message;->what:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_4

    .line 7
    .line 8
    if-ne v0, v3, :cond_8

    .line 9
    .line 10
    iget-object p0, p0, Llnj;->a:Llng;

    .line 11
    .line 12
    iget-object v0, p0, Llng;->b:Ljava/util/HashMap;

    .line 13
    .line 14
    monitor-enter v0

    .line 15
    :try_start_0
    iget-object p1, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p1, Llnh;

    .line 18
    .line 19
    iget-object v2, p1, Llnh;->a:Llnf;

    .line 20
    .line 21
    invoke-virtual {v0, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    check-cast v4, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;

    .line 26
    .line 27
    const/4 v5, -0x1

    .line 28
    const/4 v6, 0x0

    .line 29
    if-eqz v4, :cond_2

    .line 30
    .line 31
    iget-object p1, p1, Llnh;->b:Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;

    .line 32
    .line 33
    if-ne v4, p1, :cond_2

    .line 34
    .line 35
    iget p1, v4, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->c:I

    .line 36
    .line 37
    const/4 v7, 0x3

    .line 38
    if-ne p1, v7, :cond_2

    .line 39
    .line 40
    const-string p1, "GmsClientSupervisor"

    .line 41
    .line 42
    const-string v5, "Timeout waiting for ServiceConnection callback "

    .line 43
    .line 44
    invoke-static {v2, v5}, Ldkc;->l(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    new-instance v7, Ljava/lang/Exception;

    .line 49
    .line 50
    invoke-direct {v7}, Ljava/lang/Exception;-><init>()V

    .line 51
    .line 52
    .line 53
    invoke-static {p1, v5, v7}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 54
    .line 55
    .line 56
    iget-object p1, v4, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->f:Landroid/content/ComponentName;

    .line 57
    .line 58
    if-nez p1, :cond_0

    .line 59
    .line 60
    iget-object p1, v2, Llnf;->c:Landroid/content/ComponentName;

    .line 61
    .line 62
    :cond_0
    if-nez p1, :cond_1

    .line 63
    .line 64
    new-instance p1, Landroid/content/ComponentName;

    .line 65
    .line 66
    iget-object v2, v2, Llnf;->b:Ljava/lang/String;

    .line 67
    .line 68
    invoke-static {v2}, Llqe;->av(Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    const-string v5, "unknown"

    .line 72
    .line 73
    invoke-direct {p1, v2, v5}, Landroid/content/ComponentName;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    :cond_1
    invoke-virtual {p0, v4}, Llng;->d(Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;)V

    .line 77
    .line 78
    .line 79
    iput-object v6, v4, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->e:Landroid/os/IBinder;

    .line 80
    .line 81
    iput-object p1, v4, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->f:Landroid/content/ComponentName;

    .line 82
    .line 83
    iput v1, v4, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->c:I

    .line 84
    .line 85
    iget p0, v4, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->b:I

    .line 86
    .line 87
    add-int/lit8 v5, p0, 0x1

    .line 88
    .line 89
    iput v5, v4, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->b:I

    .line 90
    .line 91
    new-instance v6, Ljava/util/ArrayList;

    .line 92
    .line 93
    iget-object p0, v4, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->a:Ljava/util/Map;

    .line 94
    .line 95
    invoke-interface {p0}, Ljava/util/Map;->size()I

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    invoke-direct {v6, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 100
    .line 101
    .line 102
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 111
    .line 112
    .line 113
    move-result v1

    .line 114
    if-eqz v1, :cond_3

    .line 115
    .line 116
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v1

    .line 120
    check-cast v1, Ljava/util/Map$Entry;

    .line 121
    .line 122
    new-instance v2, Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 123
    .line 124
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v7

    .line 128
    check-cast v7, Landroid/content/ServiceConnection;

    .line 129
    .line 130
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    check-cast v1, Landroid/content/ServiceConnection;

    .line 135
    .line 136
    invoke-direct {v2, v7, v1}, Ljava/util/AbstractMap$SimpleImmutableEntry;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {v6, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 140
    .line 141
    .line 142
    goto :goto_0

    .line 143
    :cond_2
    move-object p1, v6

    .line 144
    move-object v4, p1

    .line 145
    :cond_3
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 146
    if-eqz v4, :cond_7

    .line 147
    .line 148
    invoke-virtual {v4, v6, v5, p1}, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->b(Ljava/util/List;ILandroid/content/ComponentName;)V

    .line 149
    .line 150
    .line 151
    goto :goto_4

    .line 152
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 153
    throw p0

    .line 154
    :catchall_0
    move-exception p0

    .line 155
    goto :goto_1

    .line 156
    :cond_4
    iget-object p0, p0, Llnj;->a:Llng;

    .line 157
    .line 158
    iget-object p0, p0, Llng;->b:Ljava/util/HashMap;

    .line 159
    .line 160
    monitor-enter p0

    .line 161
    :try_start_2
    iget-object p1, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 162
    .line 163
    check-cast p1, Llnf;

    .line 164
    .line 165
    invoke-virtual {p0, p1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    check-cast v0, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;

    .line 170
    .line 171
    if-eqz v0, :cond_6

    .line 172
    .line 173
    invoke-virtual {v0}, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->d()Z

    .line 174
    .line 175
    .line 176
    move-result v4

    .line 177
    if-eqz v4, :cond_6

    .line 178
    .line 179
    iget-boolean v4, v0, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->d:Z

    .line 180
    .line 181
    if-eqz v4, :cond_5

    .line 182
    .line 183
    iget-object v4, v0, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->h:Llng;

    .line 184
    .line 185
    iget-object v5, v4, Llng;->b:Ljava/util/HashMap;

    .line 186
    .line 187
    monitor-enter v5
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 188
    :try_start_3
    invoke-virtual {v4, v0}, Llng;->d(Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;)V

    .line 189
    .line 190
    .line 191
    monitor-exit v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 192
    :try_start_4
    iget-object v4, v0, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->h:Llng;

    .line 193
    .line 194
    iget-object v5, v4, Llng;->e:Llpw;

    .line 195
    .line 196
    iget-object v4, v4, Llng;->c:Landroid/content/Context;

    .line 197
    .line 198
    invoke-virtual {v5, v4, v0}, Llpw;->b(Landroid/content/Context;Landroid/content/ServiceConnection;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 199
    .line 200
    .line 201
    :try_start_5
    iput-boolean v2, v0, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->d:Z

    .line 202
    .line 203
    iput v1, v0, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->c:I

    .line 204
    .line 205
    goto :goto_3

    .line 206
    :catchall_1
    move-exception p1

    .line 207
    iput-boolean v2, v0, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->d:Z

    .line 208
    .line 209
    iput v1, v0, Lcom/google/android/gms/common/internal/GmsClientSupervisorImpl$GmsClientConnectionStatus;->c:I

    .line 210
    .line 211
    throw p1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 212
    :goto_2
    :try_start_6
    monitor-exit v5
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 213
    :try_start_7
    throw p1

    .line 214
    :catchall_2
    move-exception p1

    .line 215
    goto :goto_2

    .line 216
    :cond_5
    :goto_3
    invoke-virtual {p0, p1}, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    :cond_6
    monitor-exit p0

    .line 220
    :cond_7
    :goto_4
    move v2, v3

    .line 221
    :cond_8
    return v2

    .line 222
    :goto_5
    monitor-exit p0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 223
    throw p1

    .line 224
    :catchall_3
    move-exception p1

    .line 225
    goto :goto_5
.end method
