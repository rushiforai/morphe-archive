.class public final synthetic Lpuu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lpuu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 6

    .line 1
    const-string v1, "PhenotypeProcessReaper"

    .line 2
    .line 3
    iget p0, p0, Lpuu;->$cid:I

    .line 4
    .line 5
    const/16 v0, 0x13

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    packed-switch p0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    sget-object p0, Laccu;->a:Ljava/util/logging/Logger;

    .line 13
    .line 14
    new-instance p0, Ljava/util/ArrayList;

    .line 15
    .line 16
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 17
    .line 18
    .line 19
    goto/16 :goto_3

    .line 20
    .line 21
    :pswitch_0
    sget-object p0, Lacbg;->a:Ljava/util/logging/Logger;

    .line 22
    .line 23
    new-instance p0, Ljava/util/ArrayList;

    .line 24
    .line 25
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 26
    .line 27
    .line 28
    :try_start_0
    const-string v0, "acmh"

    .line 29
    .line 30
    invoke-static {v0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ljava/lang/ClassNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :catch_0
    move-exception v0

    .line 39
    move-object v5, v0

    .line 40
    sget-object v0, Lacbg;->a:Ljava/util/logging/Logger;

    .line 41
    .line 42
    sget-object v1, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 43
    .line 44
    const-string v3, "getHardCodedClasses"

    .line 45
    .line 46
    const-string v4, "Unable to find pick-first LoadBalancer"

    .line 47
    .line 48
    const-string v2, "io.grpc.LoadBalancerRegistry"

    .line 49
    .line 50
    invoke-virtual/range {v0 .. v5}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 51
    .line 52
    .line 53
    :goto_0
    :try_start_1
    const-string v0, "acsm"

    .line 54
    .line 55
    invoke-static {v0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_1
    .catch Ljava/lang/ClassNotFoundException; {:try_start_1 .. :try_end_1} :catch_1

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :catch_1
    move-exception v0

    .line 64
    move-object v5, v0

    .line 65
    sget-object v0, Lacbg;->a:Ljava/util/logging/Logger;

    .line 66
    .line 67
    sget-object v1, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 68
    .line 69
    const-string v3, "getHardCodedClasses"

    .line 70
    .line 71
    const-string v4, "Unable to find round-robin LoadBalancer"

    .line 72
    .line 73
    const-string v2, "io.grpc.LoadBalancerRegistry"

    .line 74
    .line 75
    invoke-virtual/range {v0 .. v5}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 76
    .line 77
    .line 78
    :goto_1
    invoke-static {p0}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    return-object p0

    .line 83
    :pswitch_1
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 84
    .line 85
    return-object p0

    .line 86
    :pswitch_2
    new-instance p0, Landroid/app/ActivityManager$RunningAppProcessInfo;

    .line 87
    .line 88
    invoke-direct {p0}, Landroid/app/ActivityManager$RunningAppProcessInfo;-><init>()V

    .line 89
    .line 90
    .line 91
    :try_start_2
    invoke-static {p0}, Landroid/app/ActivityManager;->getMyMemoryState(Landroid/app/ActivityManager$RunningAppProcessInfo;)V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_2

    .line 92
    .line 93
    .line 94
    iget v0, p0, Landroid/app/ActivityManager$RunningAppProcessInfo;->importance:I

    .line 95
    .line 96
    new-instance v4, Ljava/lang/StringBuilder;

    .line 97
    .line 98
    const-string v5, "Memory state is: "

    .line 99
    .line 100
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    invoke-static {v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 111
    .line 112
    .line 113
    iget p0, p0, Landroid/app/ActivityManager$RunningAppProcessInfo;->importance:I

    .line 114
    .line 115
    const/16 v0, 0x190

    .line 116
    .line 117
    if-lt p0, v0, :cond_0

    .line 118
    .line 119
    goto :goto_2

    .line 120
    :catch_2
    move-exception v0

    .line 121
    move-object p0, v0

    .line 122
    const-string v0, "Failed to retrieve memory state, not killing process."

    .line 123
    .line 124
    invoke-static {v1, v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 125
    .line 126
    .line 127
    :cond_0
    move v2, v3

    .line 128
    :goto_2
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    return-object p0

    .line 133
    :pswitch_3
    sget-object p0, Lvcz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 134
    .line 135
    new-instance p0, Lvcx;

    .line 136
    .line 137
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 138
    .line 139
    .line 140
    invoke-static {p0}, Ljava/util/concurrent/Executors;->newSingleThreadScheduledExecutor(Ljava/util/concurrent/ThreadFactory;)Ljava/util/concurrent/ScheduledExecutorService;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    invoke-static {p0}, Lxku;->aa(Ljava/util/concurrent/ScheduledExecutorService;)Lycf;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    goto :goto_6

    .line 149
    :pswitch_4
    invoke-static {}, Luzu;->b()Lwrk;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    goto :goto_6

    .line 154
    :pswitch_5
    sget p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->l:I

    .line 155
    .line 156
    sget-object p0, Lmrd;->c:Lmrd;

    .line 157
    .line 158
    goto :goto_6

    .line 159
    :pswitch_6
    sget p0, Ltol;->k:I

    .line 160
    .line 161
    sget-object p0, Lmrd;->c:Lmrd;

    .line 162
    .line 163
    goto :goto_6

    .line 164
    :pswitch_7
    sget-object p0, Lskm;->a:Lxhg;

    .line 165
    .line 166
    invoke-static {}, Landroid/app/ActivityManager;->isUserAMonkey()Z

    .line 167
    .line 168
    .line 169
    move-result p0

    .line 170
    if-nez p0, :cond_1

    .line 171
    .line 172
    sget-boolean p0, Lnio;->b:Z

    .line 173
    .line 174
    if-nez p0, :cond_1

    .line 175
    .line 176
    move v2, v3

    .line 177
    :cond_1
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    goto :goto_6

    .line 182
    :pswitch_8
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    invoke-virtual {p0, v0}, Lnqa;->b(I)Lycf;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    goto :goto_6

    .line 191
    :pswitch_9
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    invoke-virtual {p0, v0}, Lnqa;->b(I)Lycf;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    goto :goto_6

    .line 200
    :pswitch_a
    sget-object p0, Lptk;->a:Landroid/graphics/Rect;

    .line 201
    .line 202
    goto :goto_6

    .line 203
    :pswitch_b
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    goto :goto_6

    .line 208
    :pswitch_c
    sget-object p0, Lptk;->a:Landroid/graphics/Rect;

    .line 209
    .line 210
    goto :goto_6

    .line 211
    :goto_3
    :try_start_3
    const-string v0, "acij"

    .line 212
    .line 213
    invoke-static {v0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 214
    .line 215
    .line 216
    move-result-object v0

    .line 217
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_3
    .catch Ljava/lang/ClassNotFoundException; {:try_start_3 .. :try_end_3} :catch_3

    .line 218
    .line 219
    .line 220
    goto :goto_4

    .line 221
    :catch_3
    move-exception v0

    .line 222
    move-object v5, v0

    .line 223
    sget-object v0, Laccu;->a:Ljava/util/logging/Logger;

    .line 224
    .line 225
    sget-object v1, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 226
    .line 227
    const-string v3, "getHardCodedClasses"

    .line 228
    .line 229
    const-string v4, "Unable to find DNS NameResolver"

    .line 230
    .line 231
    const-string v2, "io.grpc.NameResolverRegistry"

    .line 232
    .line 233
    invoke-virtual/range {v0 .. v5}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 234
    .line 235
    .line 236
    :goto_4
    :try_start_4
    const-string v0, "acet"

    .line 237
    .line 238
    invoke-static {v0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 239
    .line 240
    .line 241
    move-result-object v0

    .line 242
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_4
    .catch Ljava/lang/ClassNotFoundException; {:try_start_4 .. :try_end_4} :catch_4

    .line 243
    .line 244
    .line 245
    goto :goto_5

    .line 246
    :catch_4
    move-exception v0

    .line 247
    move-object v5, v0

    .line 248
    sget-object v0, Laccu;->a:Ljava/util/logging/Logger;

    .line 249
    .line 250
    sget-object v1, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 251
    .line 252
    const-string v3, "getHardCodedClasses"

    .line 253
    .line 254
    const-string v4, "Unable to find IntentNameResolverProvider"

    .line 255
    .line 256
    const-string v2, "io.grpc.NameResolverRegistry"

    .line 257
    .line 258
    invoke-virtual/range {v0 .. v5}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 259
    .line 260
    .line 261
    :goto_5
    invoke-static {p0}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    :goto_6
    return-object p0

    .line 266
    nop

    .line 267
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
