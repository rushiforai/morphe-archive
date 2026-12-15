.class public final Llye;
.super Leml;
.source "PG"

# interfaces
.implements Llyf;


# instance fields
.field final synthetic a:Lluc;


# direct methods
.method public constructor <init>(Lluc;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llye;->a:Lluc;

    .line 5
    .line 6
    const-string p1, "com.google.android.gms.learning.internal.IExampleStoreV2"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method protected final B(ILandroid/os/Parcel;Landroid/os/Parcel;)Z
    .locals 11

    .line 1
    const/4 v0, 0x2

    .line 2
    const-string v1, "com.google.android.gms.learning.internal.IExampleStoreQueryCallbackV2"

    .line 3
    .line 4
    const/4 v2, 0x1

    .line 5
    const-string v3, "com.google.android.gms.dynamic.IObjectWrapper"

    .line 6
    .line 7
    const/4 v4, 0x0

    .line 8
    if-eq p1, v0, :cond_a

    .line 9
    .line 10
    const/4 v0, 0x3

    .line 11
    if-eq p1, v0, :cond_9

    .line 12
    .line 13
    const/4 v0, 0x4

    .line 14
    if-eq p1, v0, :cond_0

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    return v2

    .line 18
    :cond_0
    invoke-virtual {p2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v6

    .line 22
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    if-nez p1, :cond_1

    .line 27
    .line 28
    move-object v7, v4

    .line 29
    goto :goto_1

    .line 30
    :cond_1
    invoke-interface {p1, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    instance-of v5, v0, Llrp;

    .line 35
    .line 36
    if-eqz v5, :cond_2

    .line 37
    .line 38
    check-cast v0, Llrp;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_2
    new-instance v0, Llrn;

    .line 42
    .line 43
    invoke-direct {v0, p1}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 44
    .line 45
    .line 46
    :goto_0
    move-object v7, v0

    .line 47
    :goto_1
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    if-nez p1, :cond_3

    .line 52
    .line 53
    move-object v8, v4

    .line 54
    goto :goto_3

    .line 55
    :cond_3
    invoke-interface {p1, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    instance-of v5, v0, Llrp;

    .line 60
    .line 61
    if-eqz v5, :cond_4

    .line 62
    .line 63
    check-cast v0, Llrp;

    .line 64
    .line 65
    goto :goto_2

    .line 66
    :cond_4
    new-instance v0, Llrn;

    .line 67
    .line 68
    invoke-direct {v0, p1}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 69
    .line 70
    .line 71
    :goto_2
    move-object v8, v0

    .line 72
    :goto_3
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    if-nez p1, :cond_5

    .line 77
    .line 78
    move-object v9, v4

    .line 79
    goto :goto_5

    .line 80
    :cond_5
    invoke-interface {p1, v1}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    instance-of v1, v0, Llyc;

    .line 85
    .line 86
    if-eqz v1, :cond_6

    .line 87
    .line 88
    check-cast v0, Llyc;

    .line 89
    .line 90
    goto :goto_4

    .line 91
    :cond_6
    new-instance v0, Llya;

    .line 92
    .line 93
    invoke-direct {v0, p1}, Llya;-><init>(Landroid/os/IBinder;)V

    .line 94
    .line 95
    .line 96
    :goto_4
    move-object v9, v0

    .line 97
    :goto_5
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    if-eqz p1, :cond_8

    .line 102
    .line 103
    invoke-interface {p1, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    instance-of v1, v0, Llrp;

    .line 108
    .line 109
    if-eqz v1, :cond_7

    .line 110
    .line 111
    move-object v4, v0

    .line 112
    check-cast v4, Llrp;

    .line 113
    .line 114
    goto :goto_6

    .line 115
    :cond_7
    new-instance v4, Llrn;

    .line 116
    .line 117
    invoke-direct {v4, p1}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 118
    .line 119
    .line 120
    :cond_8
    :goto_6
    move-object v10, v4

    .line 121
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 122
    .line 123
    .line 124
    move-object v5, p0

    .line 125
    invoke-virtual/range {v5 .. v10}, Llye;->f(Ljava/lang/String;Llrp;Llrp;Llyc;Llrp;)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 129
    .line 130
    .line 131
    goto :goto_a

    .line 132
    :cond_9
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 133
    .line 134
    .line 135
    sget p0, Lemm;->a:I

    .line 136
    .line 137
    invoke-virtual {p3, v2}, Landroid/os/Parcel;->writeInt(I)V

    .line 138
    .line 139
    .line 140
    goto :goto_a

    .line 141
    :cond_a
    move-object v5, p0

    .line 142
    invoke-virtual {p2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    if-nez p1, :cond_b

    .line 151
    .line 152
    move-object v0, v4

    .line 153
    goto :goto_7

    .line 154
    :cond_b
    invoke-interface {p1, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    instance-of v6, v0, Llrp;

    .line 159
    .line 160
    if-eqz v6, :cond_c

    .line 161
    .line 162
    check-cast v0, Llrp;

    .line 163
    .line 164
    goto :goto_7

    .line 165
    :cond_c
    new-instance v0, Llrn;

    .line 166
    .line 167
    invoke-direct {v0, p1}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 168
    .line 169
    .line 170
    :goto_7
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 171
    .line 172
    .line 173
    move-result-object p1

    .line 174
    if-nez p1, :cond_d

    .line 175
    .line 176
    move-object v3, v4

    .line 177
    goto :goto_8

    .line 178
    :cond_d
    invoke-interface {p1, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 179
    .line 180
    .line 181
    move-result-object v3

    .line 182
    instance-of v6, v3, Llrp;

    .line 183
    .line 184
    if-eqz v6, :cond_e

    .line 185
    .line 186
    check-cast v3, Llrp;

    .line 187
    .line 188
    goto :goto_8

    .line 189
    :cond_e
    new-instance v3, Llrn;

    .line 190
    .line 191
    invoke-direct {v3, p1}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 192
    .line 193
    .line 194
    :goto_8
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 195
    .line 196
    .line 197
    move-result-object p1

    .line 198
    if-eqz p1, :cond_10

    .line 199
    .line 200
    invoke-interface {p1, v1}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 201
    .line 202
    .line 203
    move-result-object v1

    .line 204
    instance-of v4, v1, Llyc;

    .line 205
    .line 206
    if-eqz v4, :cond_f

    .line 207
    .line 208
    move-object v4, v1

    .line 209
    check-cast v4, Llyc;

    .line 210
    .line 211
    goto :goto_9

    .line 212
    :cond_f
    new-instance v4, Llya;

    .line 213
    .line 214
    invoke-direct {v4, p1}, Llya;-><init>(Landroid/os/IBinder;)V

    .line 215
    .line 216
    .line 217
    :cond_10
    :goto_9
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 218
    .line 219
    .line 220
    invoke-virtual {v5, p0, v0, v3, v4}, Llye;->e(Ljava/lang/String;Llrp;Llrp;Llyc;)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 224
    .line 225
    .line 226
    :goto_a
    return v2
.end method

.method public final e(Ljava/lang/String;Llrp;Llrp;Llyc;)V
    .locals 1

    .line 1
    invoke-static {p2}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    check-cast p2, [B

    .line 6
    .line 7
    invoke-static {p3}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p3

    .line 11
    check-cast p3, [B

    .line 12
    .line 13
    new-instance v0, Llxt;

    .line 14
    .line 15
    invoke-direct {v0, p4}, Llxt;-><init>(Llyc;)V

    .line 16
    .line 17
    .line 18
    sget-object p4, Lzrj;->a:Lzrj;

    .line 19
    .line 20
    iget-object p0, p0, Llye;->a:Lluc;

    .line 21
    .line 22
    invoke-virtual {p0, p1, p2, p3, v0}, Lluc;->a(Ljava/lang/String;[B[BLlxt;)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final f(Ljava/lang/String;Llrp;Llrp;Llyc;Llrp;)V
    .locals 2

    .line 1
    sget-object v0, Lzrj;->a:Lzrj;

    .line 2
    .line 3
    invoke-static {p5}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p5

    .line 7
    check-cast p5, [B

    .line 8
    .line 9
    if-eqz p5, :cond_0

    .line 10
    .line 11
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-static {v0, p5, v1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 16
    .line 17
    .line 18
    move-result-object p5

    .line 19
    check-cast p5, Lzrj;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :catch_0
    move-exception p0

    .line 23
    new-instance p1, Llxt;

    .line 24
    .line 25
    invoke-direct {p1, p4}, Llxt;-><init>(Llyc;)V

    .line 26
    .line 27
    .line 28
    const/16 p2, 0x8

    .line 29
    .line 30
    invoke-virtual {p0}, Laaya;->getMessage()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-virtual {p1, p2, p0}, Llxt;->a(ILjava/lang/String;)V

    .line 35
    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_0
    :goto_0
    iget-object p0, p0, Llye;->a:Lluc;

    .line 39
    .line 40
    invoke-static {p2}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    check-cast p2, [B

    .line 45
    .line 46
    invoke-static {p3}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p3

    .line 50
    check-cast p3, [B

    .line 51
    .line 52
    new-instance p5, Llxt;

    .line 53
    .line 54
    invoke-direct {p5, p4}, Llxt;-><init>(Llyc;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p0, p1, p2, p3, p5}, Lluc;->a(Ljava/lang/String;[B[BLlxt;)V

    .line 58
    .line 59
    .line 60
    :goto_1
    return-void
.end method

.method public final g()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
