.class public final synthetic Lepx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbdk;


# instance fields
.field public final synthetic a:Leqb;

.field public final synthetic b:Leoz;

.field public final synthetic c:Lepi;

.field public final synthetic d:Lepj;

.field public final synthetic e:Leqd;


# direct methods
.method public synthetic constructor <init>(Leqb;Leoz;Lepi;Lepj;Leqd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lepx;->a:Leqb;

    .line 5
    .line 6
    iput-object p2, p0, Lepx;->b:Leoz;

    .line 7
    .line 8
    iput-object p3, p0, Lepx;->c:Lepi;

    .line 9
    .line 10
    iput-object p4, p0, Lepx;->d:Lepj;

    .line 11
    .line 12
    iput-object p5, p0, Lepx;->e:Leqd;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Lbdi;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v6, v0, Lepx;->a:Leqb;

    .line 4
    .line 5
    iget-object v1, v0, Lepx;->c:Lepi;

    .line 6
    .line 7
    iget-object v7, v0, Lepx;->e:Leqd;

    .line 8
    .line 9
    iget-object v2, v0, Lepx;->d:Lepj;

    .line 10
    .line 11
    iget-object v0, v0, Lepx;->b:Leoz;

    .line 12
    .line 13
    :try_start_0
    invoke-virtual {v6, v0}, Leqb;->g(Leoz;)V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_6
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_5

    .line 14
    .line 15
    .line 16
    :try_start_1
    iget-object v8, v0, Leoz;->a:Lena;

    .line 17
    .line 18
    invoke-virtual {v1}, Lepi;->a()Lemn;

    .line 19
    .line 20
    .line 21
    move-result-object v9

    .line 22
    new-instance v10, Lesl;

    .line 23
    .line 24
    new-instance v3, Leqg;

    .line 25
    .line 26
    move-object v4, v3

    .line 27
    iget-object v3, v6, Leqb;->f:Ljava/util/concurrent/Executor;

    .line 28
    .line 29
    new-instance v5, Leqe;

    .line 30
    .line 31
    const/4 v11, 0x1

    .line 32
    const/4 v12, 0x0

    .line 33
    invoke-direct {v5, v6, v0, v11, v12}, Leqe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_4
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_5

    .line 34
    .line 35
    .line 36
    move-object v0, v4

    .line 37
    move-object/from16 v4, p1

    .line 38
    .line 39
    :try_start_2
    invoke-direct/range {v0 .. v5}, Leqg;-><init>(Lepi;Lepj;Ljava/util/concurrent/Executor;Lbdi;Ljava/lang/Runnable;)V
    :try_end_2
    .catch Landroid/os/RemoteException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_2

    .line 40
    .line 41
    .line 42
    move-object v11, v4

    .line 43
    :try_start_3
    new-instance v2, Lvqp;

    .line 44
    .line 45
    invoke-direct {v2, v6, v1, v7}, Lvqp;-><init>(Leqb;Lepi;Leqd;)V

    .line 46
    .line 47
    .line 48
    iget-object v3, v6, Leqb;->i:Lwsp;

    .line 49
    .line 50
    invoke-direct {v10, v0, v2, v3}, Lesl;-><init>(Leng;Lvqp;Lwsp;)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v8}, Lemk;->a()Landroid/os/Parcel;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    invoke-static {v0, v9}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 58
    .line 59
    .line 60
    invoke-static {v0, v10}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 61
    .line 62
    .line 63
    const/16 v2, 0xc

    .line 64
    .line 65
    invoke-virtual {v8, v2, v0}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-virtual {v0}, Landroid/os/Parcel;->readInt()I

    .line 70
    .line 71
    .line 72
    invoke-virtual {v0}, Landroid/os/Parcel;->recycle()V
    :try_end_3
    .catch Landroid/os/RemoteException; {:try_start_3 .. :try_end_3} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_0

    .line 73
    .line 74
    .line 75
    goto/16 :goto_3

    .line 76
    .line 77
    :catch_0
    move-exception v0

    .line 78
    goto :goto_1

    .line 79
    :catch_1
    move-exception v0

    .line 80
    goto :goto_0

    .line 81
    :catch_2
    move-exception v0

    .line 82
    move-object v11, v4

    .line 83
    goto :goto_1

    .line 84
    :catch_3
    move-exception v0

    .line 85
    move-object v11, v4

    .line 86
    goto :goto_0

    .line 87
    :catch_4
    move-exception v0

    .line 88
    move-object/from16 v11, p1

    .line 89
    .line 90
    :goto_0
    move-object v9, v0

    .line 91
    move-object v2, v6

    .line 92
    move-object v4, v7

    .line 93
    goto :goto_2

    .line 94
    :catch_5
    move-exception v0

    .line 95
    move-object/from16 v11, p1

    .line 96
    .line 97
    :goto_1
    iget-object v8, v1, Lepi;->a:Ljava/lang/String;

    .line 98
    .line 99
    const-string v9, "AICore service failed to download feature due to runtime error "

    .line 100
    .line 101
    invoke-virtual {v9, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    sget-object v3, Leqb;->a:Ljava/lang/String;

    .line 106
    .line 107
    invoke-static {v3, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 108
    .line 109
    .line 110
    iget v3, v1, Lepi;->c:I

    .line 111
    .line 112
    const/4 v5, 0x5

    .line 113
    move-object v1, v6

    .line 114
    const/4 v6, 0x0

    .line 115
    const/16 v2, 0xa

    .line 116
    .line 117
    move-object v4, v7

    .line 118
    invoke-virtual/range {v1 .. v6}, Leqb;->j(IILeqd;II)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v9, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v15

    .line 125
    new-instance v12, Lepg;

    .line 126
    .line 127
    const/4 v14, 0x0

    .line 128
    const/16 v17, 0x0

    .line 129
    .line 130
    const/4 v13, 0x1

    .line 131
    move-object/from16 v16, v0

    .line 132
    .line 133
    invoke-direct/range {v12 .. v17}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {v11, v12}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 137
    .line 138
    .line 139
    goto :goto_3

    .line 140
    :catch_6
    move-exception v0

    .line 141
    move-object/from16 v11, p1

    .line 142
    .line 143
    move-object v2, v6

    .line 144
    move-object v4, v7

    .line 145
    move-object v9, v0

    .line 146
    :goto_2
    iget-object v0, v1, Lepi;->a:Ljava/lang/String;

    .line 147
    .line 148
    const-string v7, "AICore service failed to download feature "

    .line 149
    .line 150
    invoke-virtual {v7, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    sget-object v5, Leqb;->a:Ljava/lang/String;

    .line 155
    .line 156
    invoke-static {v5, v3, v9}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 157
    .line 158
    .line 159
    iget v3, v1, Lepi;->c:I

    .line 160
    .line 161
    const/4 v5, 0x5

    .line 162
    const/4 v6, 0x6

    .line 163
    move-object v1, v2

    .line 164
    const/16 v2, 0xa

    .line 165
    .line 166
    invoke-virtual/range {v1 .. v6}, Leqb;->j(IILeqd;II)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {v7, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object v8

    .line 173
    new-instance v5, Lepg;

    .line 174
    .line 175
    const/4 v7, 0x6

    .line 176
    const/4 v10, 0x0

    .line 177
    const/4 v6, 0x1

    .line 178
    invoke-direct/range {v5 .. v10}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {v11, v5}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 182
    .line 183
    .line 184
    :goto_3
    const-string v0, "requestDownloadableFeatureFuture"

    .line 185
    .line 186
    return-object v0
.end method
