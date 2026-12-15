.class public final Lnyk;
.super Landroid/content/BroadcastReceiver;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lqua;

.field private static final c:[B

.field private static final d:[B


# instance fields
.field private final e:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lqua;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lnyk;->b:Lqua;

    .line 7
    .line 8
    sget-object v0, Lxnn;->f:Lxnn;

    .line 9
    .line 10
    const-string v1, "071F09456BF1A8E8AD2E808FFE6A0EBC13582A7E6F9ABA13E47280AD9A85D833"

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lxnn;->k(Ljava/lang/CharSequence;)[B

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lnyk;->c:[B

    .line 17
    .line 18
    sget-object v0, Lxnn;->f:Lxnn;

    .line 19
    .line 20
    const-string v1, "44514D399830656009B17CE76762745C43098E5247FCEC0CC8F236F58EC2C4F9"

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Lxnn;->k(Ljava/lang/CharSequence;)[B

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lnyk;->d:[B

    .line 27
    .line 28
    const-string v0, "com/google/android/libraries/inputmethod/conversationid/impl/ConversationIdReceiver"

    .line 29
    .line 30
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    sput-object v0, Lnyk;->a:Lxhg;

    .line 35
    .line 36
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    const/4 v0, 0x0

    .line 7
    invoke-direct {p0, v0}, Lnyk;-><init>(Lqhw;)V

    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/content/BroadcastReceiver;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnyk;->e:Lqhw;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .locals 6

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "intent"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sget-object v0, Lnyi;->a:Lomh;

    .line 12
    .line 13
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    const-string v1, "onReceive"

    .line 24
    .line 25
    const-string v2, "com/google/android/libraries/inputmethod/conversationid/impl/ConversationIdReceiver"

    .line 26
    .line 27
    const-string v3, "ConversationIdReceiver.kt"

    .line 28
    .line 29
    if-nez v0, :cond_0

    .line 30
    .line 31
    sget-object p0, Lnyk;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    const/16 p1, 0x16

    .line 38
    .line 39
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Lxhd;

    .line 44
    .line 45
    const-string p1, "Broadcast received but enable_use_broadcast_for_conversation_id is disabled; ignoring."

    .line 46
    .line 47
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    return-void

    .line 51
    :cond_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 52
    .line 53
    const/16 v4, 0x22

    .line 54
    .line 55
    if-lt v0, v4, :cond_8

    .line 56
    .line 57
    invoke-static {p0}, Low$$ExternalSyntheticApiModelOutline1;->m(Lnyk;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    invoke-static {p0}, Low$$ExternalSyntheticApiModelOutline1;->m(Lnyk;)I

    .line 62
    .line 63
    .line 64
    move-result v4

    .line 65
    const-string v5, "com.google.android.as.oss"

    .line 66
    .line 67
    invoke-static {v0, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result v5

    .line 71
    if-nez v5, :cond_1

    .line 72
    .line 73
    sget-object p0, Lnyk;->a:Lxhg;

    .line 74
    .line 75
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    const/16 p1, 0x24

    .line 80
    .line 81
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    check-cast p0, Lxhd;

    .line 86
    .line 87
    const-string p1, "Rejecting broadcast from untrusted sender package: %s, uid: %d"

    .line 88
    .line 89
    invoke-interface {p0, p1, v0, v4}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 90
    .line 91
    .line 92
    return-void

    .line 93
    :cond_1
    invoke-virtual {p1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    sget-object v0, Lnyk;->c:[B

    .line 98
    .line 99
    const/4 v5, 0x1

    .line 100
    invoke-static {p1, v4, v0, v5}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageManager;I[BI)Z

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    if-nez v0, :cond_2

    .line 105
    .line 106
    sget-object v0, Lnyk;->d:[B

    .line 107
    .line 108
    invoke-static {p1, v4, v0, v5}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageManager;I[BI)Z

    .line 109
    .line 110
    .line 111
    move-result p1

    .line 112
    if-nez p1, :cond_2

    .line 113
    .line 114
    sget-object p0, Lnyk;->a:Lxhg;

    .line 115
    .line 116
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    const/16 p1, 0x3a

    .line 121
    .line 122
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    check-cast p0, Lxhd;

    .line 127
    .line 128
    const-string p1, "Rejecting broadcast from sender with untrusted certificate. uid: %d"

    .line 129
    .line 130
    invoke-interface {p0, p1, v4}, Lxhd;->u(Ljava/lang/String;I)V

    .line 131
    .line 132
    .line 133
    return-void

    .line 134
    :cond_2
    invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    if-eqz p1, :cond_8

    .line 139
    .line 140
    const-string v0, "com.google.android.apps.miphone.astrea.ACTION_CONVERSATION_ENTERED"

    .line 141
    .line 142
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    move-result v0

    .line 146
    const/4 v4, 0x0

    .line 147
    if-eqz v0, :cond_5

    .line 148
    .line 149
    const-string p1, "conversation_id"

    .line 150
    .line 151
    invoke-virtual {p2, p1}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    if-eqz p1, :cond_4

    .line 156
    .line 157
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 158
    .line 159
    .line 160
    move-result p2

    .line 161
    if-eqz p2, :cond_4

    .line 162
    .line 163
    invoke-static {p1}, Lnya;->s(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    iget-object p0, p0, Lnyk;->e:Lqhw;

    .line 167
    .line 168
    if-eqz p0, :cond_3

    .line 169
    .line 170
    sget-object p2, Lnyg;->a:Lnyg;

    .line 171
    .line 172
    new-array v0, v4, [Ljava/lang/Object;

    .line 173
    .line 174
    invoke-interface {p0, p2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 175
    .line 176
    .line 177
    sget-object p2, Lnyg;->i:Lnyg;

    .line 178
    .line 179
    new-array v0, v5, [Ljava/lang/Object;

    .line 180
    .line 181
    aput-object p1, v0, v4

    .line 182
    .line 183
    invoke-interface {p0, p2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 184
    .line 185
    .line 186
    sget-object p2, Lnyb;->a:Lnyb;

    .line 187
    .line 188
    invoke-static {p1}, Lqih;->r(Ljava/lang/String;)Lqih;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    invoke-interface {p0, p2, p1}, Lqhw;->i(Lqid;Lqih;)V

    .line 193
    .line 194
    .line 195
    :cond_3
    sget-object p0, Lnyk;->a:Lxhg;

    .line 196
    .line 197
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    const/16 p1, 0x4a

    .line 202
    .line 203
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    check-cast p0, Lxhd;

    .line 208
    .line 209
    const-string p1, "Received conversation entered broadcast"

    .line 210
    .line 211
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    goto :goto_0

    .line 215
    :cond_4
    sget-object p0, Lnyk;->a:Lxhg;

    .line 216
    .line 217
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    const/16 p1, 0x4c

    .line 222
    .line 223
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    check-cast p0, Lxhd;

    .line 228
    .line 229
    const-string p1, "Received conversation entered broadcast without conversation ID"

    .line 230
    .line 231
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    goto :goto_0

    .line 235
    :cond_5
    const-string p2, "com.google.android.apps.miphone.astrea.ACTION_CONVERSATION_EXITED"

    .line 236
    .line 237
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 238
    .line 239
    .line 240
    move-result p2

    .line 241
    if-eqz p2, :cond_7

    .line 242
    .line 243
    invoke-static {}, Lnya;->r()V

    .line 244
    .line 245
    .line 246
    iget-object p0, p0, Lnyk;->e:Lqhw;

    .line 247
    .line 248
    if-eqz p0, :cond_6

    .line 249
    .line 250
    sget-object p1, Lnyg;->b:Lnyg;

    .line 251
    .line 252
    new-array p2, v4, [Ljava/lang/Object;

    .line 253
    .line 254
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 255
    .line 256
    .line 257
    sget-object p1, Lnyb;->a:Lnyb;

    .line 258
    .line 259
    invoke-interface {p0, p1}, Lqhw;->j(Lqid;)V

    .line 260
    .line 261
    .line 262
    :cond_6
    sget-object p0, Lnyk;->a:Lxhg;

    .line 263
    .line 264
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    const/16 p1, 0x53

    .line 269
    .line 270
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    check-cast p0, Lxhd;

    .line 275
    .line 276
    const-string p1, "Received conversation exited broadcast"

    .line 277
    .line 278
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 279
    .line 280
    .line 281
    goto :goto_0

    .line 282
    :cond_7
    sget-object p0, Lnyk;->a:Lxhg;

    .line 283
    .line 284
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 285
    .line 286
    .line 287
    move-result-object p0

    .line 288
    const/16 p2, 0x56

    .line 289
    .line 290
    invoke-interface {p0, v2, v1, p2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    check-cast p0, Lxhd;

    .line 295
    .line 296
    const-string p2, "Received unknown action: %s"

    .line 297
    .line 298
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 299
    .line 300
    .line 301
    :cond_8
    :goto_0
    return-void
.end method
