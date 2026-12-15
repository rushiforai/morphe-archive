.class public final Lnfg;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/appdoctor/AppDoctorUtil"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnfg;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Landroid/content/Context;)V
    .locals 12

    .line 1
    new-instance v0, Lrig;

    .line 2
    .line 3
    invoke-direct {v0}, Lrig;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Lrig;

    .line 7
    .line 8
    invoke-direct {v1, v0}, Lrig;-><init>(Lrig;)V

    .line 9
    .line 10
    .line 11
    invoke-static {p0}, Lmpr;->e(Landroid/content/Context;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_5

    .line 16
    .line 17
    sget-object v0, Lldi;->b:Lldi;

    .line 18
    .line 19
    invoke-virtual {v1, p0, v0}, Lrig;->k(Landroid/content/Context;Lldi;)Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    iget-object v3, v1, Lrig;->b:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast v3, Lxaf;

    .line 26
    .line 27
    invoke-virtual {v3}, Lxaf;->isEmpty()Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    if-eqz v4, :cond_0

    .line 32
    .line 33
    if-eqz v2, :cond_5

    .line 34
    .line 35
    goto/16 :goto_3

    .line 36
    .line 37
    :cond_0
    new-instance v4, Lmnz;

    .line 38
    .line 39
    invoke-direct {v4}, Lmnz;-><init>()V

    .line 40
    .line 41
    .line 42
    iput-object p0, v4, Lmnz;->b:Landroid/content/Context;

    .line 43
    .line 44
    iput-object v0, v4, Lmnz;->a:Lldi;

    .line 45
    .line 46
    iget-object v0, v1, Lrig;->c:Ljava/lang/Object;

    .line 47
    .line 48
    iput-object v0, v4, Lmnz;->c:Lmnu;

    .line 49
    .line 50
    invoke-virtual {v4}, Lmnz;->a()Lmoa;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-static {}, Lrig;->g()Lwze;

    .line 55
    .line 56
    .line 57
    move-result-object v4

    .line 58
    new-instance v5, Lnyp;

    .line 59
    .line 60
    const/4 v6, 0x0

    .line 61
    invoke-direct {v5, v6}, Lnyp;-><init>(Lvqp;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v3}, Lxaf;->k()Lxfo;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 69
    .line 70
    .line 71
    move-result v6

    .line 72
    if-eqz v6, :cond_3

    .line 73
    .line 74
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v6

    .line 78
    move-object v8, v6

    .line 79
    check-cast v8, Lldk;

    .line 80
    .line 81
    invoke-virtual {v4, v8}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    move-result v6

    .line 85
    if-nez v6, :cond_1

    .line 86
    .line 87
    iget-object v6, v0, Lmoa;->b:Landroid/content/Context;

    .line 88
    .line 89
    iget-object v7, v0, Lmoa;->a:Lldi;

    .line 90
    .line 91
    invoke-virtual {v1, v6, v8, v7}, Lrig;->j(Landroid/content/Context;Lldk;Lldi;)V

    .line 92
    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_1
    invoke-virtual {v4, v8}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v6

    .line 99
    check-cast v6, Ljava/lang/Class;

    .line 100
    .line 101
    invoke-static {v6}, Lrig;->f(Ljava/lang/Class;)Lwrk;

    .line 102
    .line 103
    .line 104
    move-result-object v6

    .line 105
    invoke-virtual {v6}, Lwrk;->f()Z

    .line 106
    .line 107
    .line 108
    move-result v7

    .line 109
    if-nez v7, :cond_2

    .line 110
    .line 111
    iget-object v6, v0, Lmoa;->b:Landroid/content/Context;

    .line 112
    .line 113
    iget-object v7, v0, Lmoa;->a:Lldi;

    .line 114
    .line 115
    invoke-virtual {v1, v6, v8, v7}, Lrig;->h(Landroid/content/Context;Lldk;Lldi;)V

    .line 116
    .line 117
    .line 118
    goto :goto_1

    .line 119
    :cond_2
    move-object v7, v6

    .line 120
    new-instance v6, Lmny;

    .line 121
    .line 122
    invoke-virtual {v8}, Lldk;->a()I

    .line 123
    .line 124
    .line 125
    move-result v9

    .line 126
    new-instance v10, Ljava/lang/StringBuilder;

    .line 127
    .line 128
    const-string v11, "startup_"

    .line 129
    .line 130
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {v10, v9}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 134
    .line 135
    .line 136
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object v9

    .line 140
    invoke-virtual {v7}, Lwrk;->b()Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v7

    .line 144
    sget-object v11, Lmny;->a:Lxaf;

    .line 145
    .line 146
    move-object v10, v7

    .line 147
    check-cast v10, Lmnv;

    .line 148
    .line 149
    move-object v7, v9

    .line 150
    const/4 v9, 0x0

    .line 151
    invoke-direct/range {v6 .. v11}, Lmny;-><init>(Ljava/lang/String;Lldk;Lleb;Lmnv;Lxaf;)V

    .line 152
    .line 153
    .line 154
    invoke-virtual {v5, v6}, Lnyp;->h(Lmny;)V

    .line 155
    .line 156
    .line 157
    :goto_1
    goto :goto_0

    .line 158
    :cond_3
    invoke-virtual {v5, v0}, Lnyp;->g(Lmoa;)Lmoc;

    .line 159
    .line 160
    .line 161
    move-result-object v0

    .line 162
    :try_start_0
    iget-object v3, v0, Lmoc;->b:Ljava/lang/Object;

    .line 163
    .line 164
    invoke-interface {v3}, Lycb;->get()Ljava/lang/Object;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 165
    .line 166
    .line 167
    goto :goto_2

    .line 168
    :catch_0
    sget-object v3, Llec;->a:Llec;

    .line 169
    .line 170
    sget-object v4, Lldi;->b:Lldi;

    .line 171
    .line 172
    invoke-virtual {v1, p0, v3, v4}, Lrig;->i(Landroid/content/Context;Llec;Lldi;)V

    .line 173
    .line 174
    .line 175
    :goto_2
    if-nez v2, :cond_4

    .line 176
    .line 177
    iget-boolean p0, v0, Lmoc;->a:Z

    .line 178
    .line 179
    if-eqz p0, :cond_5

    .line 180
    .line 181
    :cond_4
    :goto_3
    sget-object p0, Lnfg;->a:Lxhg;

    .line 182
    .line 183
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    check-cast p0, Lxhd;

    .line 188
    .line 189
    const/16 v0, 0x10

    .line 190
    .line 191
    const-string v1, "AppDoctorUtil.java"

    .line 192
    .line 193
    const-string v2, "com/google/android/libraries/inputmethod/appdoctor/AppDoctorUtil"

    .line 194
    .line 195
    const-string v3, "checkAppDoctor"

    .line 196
    .line 197
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    check-cast p0, Lxhd;

    .line 202
    .line 203
    const-string v0, "Ran AppDoctor fixes."

    .line 204
    .line 205
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    :cond_5
    return-void
.end method
