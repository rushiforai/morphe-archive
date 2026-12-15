.class final Lfut;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Lfuu;


# direct methods
.method public constructor <init>(Lfuu;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfut;->a:Lfuu;

    .line 5
    .line 6
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 1

    .line 1
    iget-object p0, p0, Lfut;->a:Lfuu;

    .line 2
    .line 3
    iget-boolean v0, p0, Lfuu;->g:Z

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lfuu;->h:Ljava/lang/String;

    .line 8
    .line 9
    invoke-static {v0}, Loyp;->a(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    invoke-virtual {p0}, Lfuu;->a()Z

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 4

    .line 1
    if-nez p2, :cond_4

    .line 2
    .line 3
    invoke-static {p1}, Lodi;->L(Landroid/view/inputmethod/EditorInfo;)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    const-string p2, "shouldPostContactPermissionNotice"

    .line 8
    .line 9
    const-string p3, "com/google/android/apps/inputmethod/libs/contactpromo/notice/ContactNoticeModule"

    .line 10
    .line 11
    const-string p4, "ContactNoticeModule.java"

    .line 12
    .line 13
    if-eqz p1, :cond_3

    .line 14
    .line 15
    invoke-static {}, Lpjh;->be()J

    .line 16
    .line 17
    .line 18
    move-result-wide v0

    .line 19
    invoke-static {v0, v1}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    invoke-static {p1, v2}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    const-wide/16 v2, 0x0

    .line 32
    .line 33
    cmp-long v0, v0, v2

    .line 34
    .line 35
    if-ltz v0, :cond_2

    .line 36
    .line 37
    sget-object v0, Lfuu;->c:Lomh;

    .line 38
    .line 39
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Ljava/lang/Long;

    .line 44
    .line 45
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 46
    .line 47
    .line 48
    move-result-wide v0

    .line 49
    invoke-static {v0, v1}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-virtual {p1, v0}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    if-ltz p1, :cond_2

    .line 58
    .line 59
    iget-object p0, p0, Lfut;->a:Lfuu;

    .line 60
    .line 61
    iget-object p1, p0, Lfuu;->i:Loyl;

    .line 62
    .line 63
    if-nez p1, :cond_1

    .line 64
    .line 65
    new-instance p1, Loyj;

    .line 66
    .line 67
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 68
    .line 69
    .line 70
    iget-byte p2, p1, Loyj;->b:B

    .line 71
    .line 72
    or-int/lit8 p2, p2, 0x11

    .line 73
    .line 74
    int-to-byte p2, p2

    .line 75
    iput-byte p2, p1, Loyj;->b:B

    .line 76
    .line 77
    const/4 p2, 0x0

    .line 78
    invoke-virtual {p1, p2}, Loyj;->b(Z)V

    .line 79
    .line 80
    .line 81
    const/4 p3, 0x1

    .line 82
    iput p3, p1, Loyj;->a:I

    .line 83
    .line 84
    iget-byte p3, p1, Loyj;->b:B

    .line 85
    .line 86
    or-int/lit8 p3, p3, 0x4

    .line 87
    .line 88
    int-to-byte p3, p3

    .line 89
    iput-byte p3, p1, Loyj;->b:B

    .line 90
    .line 91
    sget-object p3, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 92
    .line 93
    invoke-virtual {p1, p3}, Loyj;->c(Lj$/time/Instant;)V

    .line 94
    .line 95
    .line 96
    iget-byte p3, p1, Loyj;->b:B

    .line 97
    .line 98
    or-int/lit8 p3, p3, 0x20

    .line 99
    .line 100
    int-to-byte p3, p3

    .line 101
    iput-byte p3, p1, Loyj;->b:B

    .line 102
    .line 103
    const-string p3, ""

    .line 104
    .line 105
    invoke-virtual {p1, p3}, Loyj;->d(Ljava/lang/CharSequence;)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {p1, p2}, Loyj;->e(I)V

    .line 109
    .line 110
    .line 111
    iget-byte p2, p1, Loyj;->b:B

    .line 112
    .line 113
    const/16 p3, 0x8

    .line 114
    .line 115
    or-int/2addr p2, p3

    .line 116
    int-to-byte p2, p2

    .line 117
    iput-byte p2, p1, Loyj;->b:B

    .line 118
    .line 119
    sget-object p2, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 120
    .line 121
    invoke-virtual {p1, p2}, Loyj;->f(Lj$/time/Duration;)V

    .line 122
    .line 123
    .line 124
    iget-object p2, p0, Lfuu;->h:Ljava/lang/String;

    .line 125
    .line 126
    if-eqz p2, :cond_0

    .line 127
    .line 128
    iput-object p2, p1, Loyj;->g:Ljava/lang/Object;

    .line 129
    .line 130
    new-instance p2, Lfss;

    .line 131
    .line 132
    invoke-direct {p2, p0, p3}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 133
    .line 134
    .line 135
    iput-object p2, p1, Loyj;->c:Ljava/lang/Object;

    .line 136
    .line 137
    new-instance p2, Lfss;

    .line 138
    .line 139
    const/16 p3, 0x9

    .line 140
    .line 141
    invoke-direct {p2, p0, p3}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 142
    .line 143
    .line 144
    iput-object p2, p1, Loyj;->d:Ljava/lang/Object;

    .line 145
    .line 146
    const p2, 0x7f14083e

    .line 147
    .line 148
    .line 149
    invoke-virtual {p1, p2}, Loyj;->e(I)V

    .line 150
    .line 151
    .line 152
    sget-object p2, Lfuu;->b:Lj$/time/Duration;

    .line 153
    .line 154
    invoke-virtual {p1, p2}, Loyj;->f(Lj$/time/Duration;)V

    .line 155
    .line 156
    .line 157
    new-instance p2, Lfss;

    .line 158
    .line 159
    const/16 p3, 0xa

    .line 160
    .line 161
    invoke-direct {p2, p0, p3}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 162
    .line 163
    .line 164
    iput-object p2, p1, Loyj;->e:Ljava/lang/Object;

    .line 165
    .line 166
    new-instance p2, Lfss;

    .line 167
    .line 168
    const/16 p3, 0xb

    .line 169
    .line 170
    invoke-direct {p2, p0, p3}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 171
    .line 172
    .line 173
    iput-object p2, p1, Loyj;->f:Ljava/lang/Object;

    .line 174
    .line 175
    invoke-virtual {p1}, Loyj;->a()Loyl;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    iput-object p1, p0, Lfuu;->i:Loyl;

    .line 180
    .line 181
    goto :goto_0

    .line 182
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 183
    .line 184
    const-string p1, "Null tag"

    .line 185
    .line 186
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    throw p0

    .line 190
    :cond_1
    :goto_0
    iget-object p0, p0, Lfuu;->i:Loyl;

    .line 191
    .line 192
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 193
    .line 194
    .line 195
    move-result-object p1

    .line 196
    new-instance p2, Loyn;

    .line 197
    .line 198
    invoke-direct {p2, p0}, Loyn;-><init>(Loyl;)V

    .line 199
    .line 200
    .line 201
    const-string p0, "PostNoticeNotification.notifyPost->NotificationCenter.notify"

    .line 202
    .line 203
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    :try_start_0
    invoke-virtual {p1, p2}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 207
    .line 208
    .line 209
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 210
    .line 211
    .line 212
    goto :goto_1

    .line 213
    :catchall_0
    move-exception p0

    .line 214
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 215
    .line 216
    .line 217
    throw p0

    .line 218
    :cond_2
    sget-object p0, Lfuu;->a:Lxhg;

    .line 219
    .line 220
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    check-cast p0, Lxhd;

    .line 225
    .line 226
    const/16 p1, 0x93

    .line 227
    .line 228
    invoke-interface {p0, p3, p2, p1, p4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 229
    .line 230
    .line 231
    move-result-object p0

    .line 232
    check-cast p0, Lxhd;

    .line 233
    .line 234
    const-string p1, "Not post contact permission notice: not exceed waiting period since installation."

    .line 235
    .line 236
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 237
    .line 238
    .line 239
    goto :goto_1

    .line 240
    :cond_3
    sget-object p0, Lfuu;->a:Lxhg;

    .line 241
    .line 242
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 243
    .line 244
    .line 245
    move-result-object p0

    .line 246
    check-cast p0, Lxhd;

    .line 247
    .line 248
    const/16 p1, 0x8d

    .line 249
    .line 250
    invoke-interface {p0, p3, p2, p1, p4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 251
    .line 252
    .line 253
    move-result-object p0

    .line 254
    check-cast p0, Lxhd;

    .line 255
    .line 256
    const-string p1, "Not post contact permission notice: not a normal text input box."

    .line 257
    .line 258
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    :cond_4
    :goto_1
    return-void
.end method
