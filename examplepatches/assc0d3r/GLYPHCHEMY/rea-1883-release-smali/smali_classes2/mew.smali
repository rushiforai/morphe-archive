.class public final synthetic Lmew;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lllv;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Lmew;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmew;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lmew;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lmew;->a:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
    .locals 0

    .line 13
    iput p4, p0, Lmew;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmew;->c:Ljava/lang/Object;

    iput-object p2, p0, Lmew;->a:Ljava/lang/Object;

    iput-object p3, p0, Lmew;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lmfb;Ljava/lang/String;Lllp;I)V
    .locals 0

    .line 14
    iput p4, p0, Lmew;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmew;->a:Ljava/lang/Object;

    iput-object p2, p0, Lmew;->b:Ljava/lang/Object;

    iput-object p3, p0, Lmew;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lmja;Lllp;Lmjj;I)V
    .locals 0

    .line 15
    iput p4, p0, Lmew;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmew;->a:Ljava/lang/Object;

    iput-object p2, p0, Lmew;->c:Ljava/lang/Object;

    iput-object p3, p0, Lmew;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget v0, p0, Lmew;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    check-cast p1, Lmjp;

    .line 15
    .line 16
    iget-object v0, p0, Lmew;->c:Ljava/lang/Object;

    .line 17
    .line 18
    new-instance v1, Lmjj;

    .line 19
    .line 20
    check-cast v0, Lllp;

    .line 21
    .line 22
    invoke-direct {v1, v0}, Lmjj;-><init>(Lllp;)V

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Lmew;->a:Ljava/lang/Object;

    .line 26
    .line 27
    new-instance v2, Lmiy;

    .line 28
    .line 29
    check-cast v0, Lmja;

    .line 30
    .line 31
    check-cast p2, Llhc;

    .line 32
    .line 33
    invoke-direct {v2, v0, p2, v1}, Lmiy;-><init>(Lmja;Llhc;Lmjj;)V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lmew;->b:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Lmjj;

    .line 39
    .line 40
    invoke-virtual {p1, p0, v1, v2}, Lmjp;->J(Lmjj;Lmjj;Llkm;)V

    .line 41
    .line 42
    .line 43
    return-void

    .line 44
    :cond_0
    check-cast p1, Lmff;

    .line 45
    .line 46
    iget-object v0, p0, Lmew;->c:Ljava/lang/Object;

    .line 47
    .line 48
    new-instance v1, Lmez;

    .line 49
    .line 50
    check-cast v0, Lmfb;

    .line 51
    .line 52
    check-cast p2, Llhc;

    .line 53
    .line 54
    invoke-direct {v1, v0, p2}, Lmez;-><init>(Lmfb;Llhc;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    check-cast p1, Lmfe;

    .line 62
    .line 63
    iget-object p2, p0, Lmew;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast p2, Laavp;

    .line 66
    .line 67
    invoke-virtual {p2}, Laavp;->j()[B

    .line 68
    .line 69
    .line 70
    move-result-object p2

    .line 71
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    sget v2, Lemm;->a:I

    .line 76
    .line 77
    invoke-virtual {v0, v1}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 78
    .line 79
    .line 80
    iget-object p0, p0, Lmew;->b:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast p0, Ljava/lang/String;

    .line 83
    .line 84
    invoke-virtual {v0, p0}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0, p2}, Landroid/os/Parcel;->writeByteArray([B)V

    .line 88
    .line 89
    .line 90
    const/16 p0, 0x19

    .line 91
    .line 92
    invoke-virtual {p1, p0, v0}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 93
    .line 94
    .line 95
    return-void

    .line 96
    :cond_1
    check-cast p1, Lmff;

    .line 97
    .line 98
    sget v0, Lmfb;->a:I

    .line 99
    .line 100
    new-instance v0, Lmfd;

    .line 101
    .line 102
    check-cast p2, Llhc;

    .line 103
    .line 104
    invoke-direct {v0, p2}, Lmfd;-><init>(Llhc;)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    check-cast p1, Lmfe;

    .line 112
    .line 113
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 114
    .line 115
    .line 116
    move-result-object p2

    .line 117
    sget v2, Lemm;->a:I

    .line 118
    .line 119
    invoke-virtual {p2, v0}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 120
    .line 121
    .line 122
    iget-object v0, p0, Lmew;->c:Ljava/lang/Object;

    .line 123
    .line 124
    check-cast v0, Ljava/lang/String;

    .line 125
    .line 126
    invoke-virtual {p2, v0}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    const v0, 0x40b28

    .line 130
    .line 131
    .line 132
    invoke-virtual {p2, v0}, Landroid/os/Parcel;->writeInt(I)V

    .line 133
    .line 134
    .line 135
    iget-object v0, p0, Lmew;->b:Ljava/lang/Object;

    .line 136
    .line 137
    check-cast v0, [Ljava/lang/String;

    .line 138
    .line 139
    invoke-virtual {p2, v0}, Landroid/os/Parcel;->writeStringArray([Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    iget-object p0, p0, Lmew;->a:Ljava/lang/Object;

    .line 143
    .line 144
    check-cast p0, [B

    .line 145
    .line 146
    invoke-virtual {p2, p0}, Landroid/os/Parcel;->writeByteArray([B)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {p1, v1, p2}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 150
    .line 151
    .line 152
    goto :goto_0

    .line 153
    :cond_2
    check-cast p1, Lmff;

    .line 154
    .line 155
    sget v0, Lmfb;->a:I

    .line 156
    .line 157
    new-instance v0, Lmfd;

    .line 158
    .line 159
    check-cast p2, Llhc;

    .line 160
    .line 161
    invoke-direct {v0, p2}, Lmfd;-><init>(Llhc;)V

    .line 162
    .line 163
    .line 164
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 165
    .line 166
    .line 167
    move-result-object p1

    .line 168
    check-cast p1, Lmfe;

    .line 169
    .line 170
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 171
    .line 172
    .line 173
    move-result-object p2

    .line 174
    sget v1, Lemm;->a:I

    .line 175
    .line 176
    invoke-virtual {p2, v0}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 177
    .line 178
    .line 179
    iget-object v0, p0, Lmew;->c:Ljava/lang/Object;

    .line 180
    .line 181
    check-cast v0, Ljava/lang/String;

    .line 182
    .line 183
    invoke-virtual {p2, v0}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    iget-object v0, p0, Lmew;->a:Ljava/lang/Object;

    .line 187
    .line 188
    check-cast v0, Ljava/lang/String;

    .line 189
    .line 190
    invoke-virtual {p2, v0}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    iget-object p0, p0, Lmew;->b:Ljava/lang/Object;

    .line 194
    .line 195
    check-cast p0, Ljava/lang/String;

    .line 196
    .line 197
    invoke-virtual {p2, p0}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 198
    .line 199
    .line 200
    const/16 p0, 0xb

    .line 201
    .line 202
    invoke-virtual {p1, p0, p2}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 203
    .line 204
    .line 205
    goto :goto_0

    .line 206
    :cond_3
    check-cast p1, Lmff;

    .line 207
    .line 208
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 209
    .line 210
    .line 211
    move-result-object p1

    .line 212
    check-cast p1, Lmfe;

    .line 213
    .line 214
    iget-object v0, p0, Lmew;->c:Ljava/lang/Object;

    .line 215
    .line 216
    iget-object v1, p0, Lmew;->a:Ljava/lang/Object;

    .line 217
    .line 218
    new-instance v2, Lmfc;

    .line 219
    .line 220
    check-cast v1, Lmfb;

    .line 221
    .line 222
    check-cast v0, Lllp;

    .line 223
    .line 224
    invoke-direct {v2, v1, v0}, Lmfc;-><init>(Lmfb;Lllp;)V

    .line 225
    .line 226
    .line 227
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    iget-object p0, p0, Lmew;->b:Ljava/lang/Object;

    .line 232
    .line 233
    check-cast p0, Ljava/lang/String;

    .line 234
    .line 235
    invoke-virtual {v0, p0}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    sget p0, Lemm;->a:I

    .line 239
    .line 240
    invoke-virtual {v0, v2}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 241
    .line 242
    .line 243
    const/16 p0, 0x1c

    .line 244
    .line 245
    invoke-virtual {p1, p0, v0}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 246
    .line 247
    .line 248
    check-cast p2, Llhc;

    .line 249
    .line 250
    const/4 p0, 0x0

    .line 251
    invoke-virtual {p2, p0}, Llhc;->l(Ljava/lang/Object;)V

    .line 252
    .line 253
    .line 254
    :goto_0
    return-void
.end method
