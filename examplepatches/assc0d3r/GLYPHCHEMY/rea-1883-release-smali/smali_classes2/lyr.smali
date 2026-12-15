.class public final Llyr;
.super Leml;
.source "PG"

# interfaces
.implements Landroid/os/IInterface;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lllp;I)V
    .locals 0

    .line 1
    iput p2, p0, Llyr;->$cid:I

    .line 2
    .line 3
    const-string p2, "com.google.android.gms.common.moduleinstall.internal.IModuleInstallStatusListener"

    .line 4
    .line 5
    invoke-direct {p0, p2}, Leml;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Llyr;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Llvc;I)V
    .locals 0

    .line 11
    iput p2, p0, Llyr;->$cid:I

    const-string p2, "com.google.android.gms.learning.internal.http.IHttpRequestCallback"

    invoke-direct {p0, p2}, Leml;-><init>(Ljava/lang/String;)V

    iput-object p1, p0, Llyr;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method protected final B(ILandroid/os/Parcel;Landroid/os/Parcel;)Z
    .locals 4

    .line 1
    iget v0, p0, Llyr;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    if-ne p1, v2, :cond_1

    .line 8
    .line 9
    sget-object p1, Llpd;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 10
    .line 11
    invoke-static {p2, p1}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Llpd;

    .line 16
    .line 17
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 18
    .line 19
    .line 20
    new-instance p2, Lmfa;

    .line 21
    .line 22
    invoke-direct {p2, p0, p1, v2}, Lmfa;-><init>(Llyr;Llpd;I)V

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Llyr;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p0, Lllp;

    .line 28
    .line 29
    invoke-virtual {p0, p2}, Lllp;->a(Lllo;)V

    .line 30
    .line 31
    .line 32
    goto/16 :goto_5

    .line 33
    .line 34
    :cond_0
    packed-switch p1, :pswitch_data_0

    .line 35
    .line 36
    .line 37
    return v1

    .line 38
    :pswitch_0
    iget-object p1, p0, Llyr;->a:Ljava/lang/Object;

    .line 39
    .line 40
    monitor-enter p1

    .line 41
    :try_start_0
    move-object p0, p1

    .line 42
    check-cast p0, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;

    .line 43
    .line 44
    invoke-virtual {p0}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;->b()V

    .line 45
    .line 46
    .line 47
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 48
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 49
    .line 50
    .line 51
    goto/16 :goto_5

    .line 52
    .line 53
    :goto_0
    :try_start_1
    monitor-exit p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 54
    throw p0

    .line 55
    :catchall_0
    move-exception p0

    .line 56
    goto :goto_0

    .line 57
    :pswitch_1
    invoke-virtual {p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 62
    .line 63
    .line 64
    iget-object v0, p0, Llyr;->a:Ljava/lang/Object;

    .line 65
    .line 66
    monitor-enter v0

    .line 67
    :try_start_2
    move-object p0, v0

    .line 68
    check-cast p0, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;

    .line 69
    .line 70
    invoke-virtual {p0, p1}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;->a([B)V

    .line 71
    .line 72
    .line 73
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 74
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 75
    .line 76
    .line 77
    goto/16 :goto_5

    .line 78
    .line 79
    :goto_1
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 80
    throw p0

    .line 81
    :catchall_1
    move-exception p0

    .line 82
    goto :goto_1

    .line 83
    :pswitch_2
    invoke-virtual {p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 84
    .line 85
    .line 86
    move-result-object p1

    .line 87
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 96
    .line 97
    .line 98
    iget-object v3, p0, Llyr;->a:Ljava/lang/Object;

    .line 99
    .line 100
    monitor-enter v3

    .line 101
    :try_start_4
    move-object p0, v3

    .line 102
    check-cast p0, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;

    .line 103
    .line 104
    invoke-virtual {p0, p1, v0, v1}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;->d([BII)Z

    .line 105
    .line 106
    .line 107
    move-result p0

    .line 108
    monitor-exit v3
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 109
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p3, p0}, Landroid/os/Parcel;->writeInt(I)V

    .line 113
    .line 114
    .line 115
    goto :goto_5

    .line 116
    :goto_2
    :try_start_5
    monitor-exit v3
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 117
    throw p0

    .line 118
    :catchall_2
    move-exception p0

    .line 119
    goto :goto_2

    .line 120
    :pswitch_3
    invoke-virtual {p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 125
    .line 126
    .line 127
    iget-object v0, p0, Llyr;->a:Ljava/lang/Object;

    .line 128
    .line 129
    monitor-enter v0

    .line 130
    :try_start_6
    move-object p0, v0

    .line 131
    check-cast p0, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;

    .line 132
    .line 133
    invoke-virtual {p0, p1}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;->c([B)V

    .line 134
    .line 135
    .line 136
    monitor-exit v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 137
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 138
    .line 139
    .line 140
    goto :goto_5

    .line 141
    :goto_3
    :try_start_7
    monitor-exit v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 142
    throw p0

    .line 143
    :catchall_3
    move-exception p0

    .line 144
    goto :goto_3

    .line 145
    :pswitch_4
    invoke-virtual {p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 146
    .line 147
    .line 148
    move-result-object p1

    .line 149
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 150
    .line 151
    .line 152
    iget-object v0, p0, Llyr;->a:Ljava/lang/Object;

    .line 153
    .line 154
    monitor-enter v0

    .line 155
    :try_start_8
    move-object p0, v0

    .line 156
    check-cast p0, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;

    .line 157
    .line 158
    invoke-virtual {p0, p1}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;->e([B)Z

    .line 159
    .line 160
    .line 161
    move-result p0

    .line 162
    monitor-exit v0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 163
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 164
    .line 165
    .line 166
    invoke-virtual {p3, p0}, Landroid/os/Parcel;->writeInt(I)V

    .line 167
    .line 168
    .line 169
    goto :goto_5

    .line 170
    :goto_4
    :try_start_9
    monitor-exit v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 171
    throw p0

    .line 172
    :catchall_4
    move-exception p0

    .line 173
    goto :goto_4

    .line 174
    :pswitch_5
    invoke-virtual {p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 175
    .line 176
    .line 177
    move-result-object p1

    .line 178
    invoke-virtual {p2}, Landroid/os/Parcel;->readLong()J

    .line 179
    .line 180
    .line 181
    move-result-wide v0

    .line 182
    invoke-virtual {p2}, Landroid/os/Parcel;->createIntArray()[I

    .line 183
    .line 184
    .line 185
    move-result-object v3

    .line 186
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 187
    .line 188
    .line 189
    iget-object p0, p0, Llyr;->a:Ljava/lang/Object;

    .line 190
    .line 191
    monitor-enter p0

    .line 192
    :try_start_a
    move-object p2, p0

    .line 193
    check-cast p2, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;

    .line 194
    .line 195
    invoke-virtual {p2, p1, v0, v1, v3}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;->f([BJ[I)Z

    .line 196
    .line 197
    .line 198
    move-result p2

    .line 199
    monitor-exit p0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 200
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 201
    .line 202
    .line 203
    invoke-virtual {p3, p2}, Landroid/os/Parcel;->writeInt(I)V

    .line 204
    .line 205
    .line 206
    invoke-virtual {p3, p1}, Landroid/os/Parcel;->writeByteArray([B)V

    .line 207
    .line 208
    .line 209
    invoke-virtual {p3, v3}, Landroid/os/Parcel;->writeIntArray([I)V

    .line 210
    .line 211
    .line 212
    :goto_5
    move v1, v2

    .line 213
    goto :goto_7

    .line 214
    :goto_6
    :try_start_b
    monitor-exit p0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 215
    throw p1

    .line 216
    :catchall_5
    move-exception p1

    .line 217
    goto :goto_6

    .line 218
    :cond_1
    :goto_7
    return v1

    .line 219
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
