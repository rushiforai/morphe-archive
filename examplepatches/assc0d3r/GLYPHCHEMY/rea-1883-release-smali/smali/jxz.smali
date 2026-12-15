.class public Ljxz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field private static final c:Lxhg;


# instance fields
.field public final a:Landroid/content/Context;

.field public b:Z

.field private d:Lqia;

.field private final e:Lqhs;

.field private final f:Laawz;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/sharing/SharingMetricsProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljxz;->c:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhs;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxqz;->a:Lxqz;

    .line 5
    .line 6
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Ljxz;->f:Laawz;

    .line 11
    .line 12
    iput-object p1, p0, Ljxz;->a:Landroid/content/Context;

    .line 13
    .line 14
    iput-object p2, p0, Ljxz;->e:Lqhs;

    .line 15
    .line 16
    return-void
.end method

.method private final e()Lqia;
    .locals 1

    .line 1
    iget-object v0, p0, Ljxz;->d:Lqia;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Ljya;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Ljya;-><init>(Ljxz;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Ljxz;->d:Lqia;

    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Ljxz;->d:Lqia;

    .line 13
    .line 14
    return-object p0
.end method

.method private static j(Ljava/util/Collection;)Ljava/util/List;
    .locals 6

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lpho;

    .line 21
    .line 22
    sget-object v2, Lxrn;->a:Lxrn;

    .line 23
    .line 24
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-interface {v1}, Lpho;->i()Lskw;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    iget-object v3, v3, Lskw;->n:Ljava/lang/String;

    .line 33
    .line 34
    invoke-virtual {v2}, Laawz;->O()V

    .line 35
    .line 36
    .line 37
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 38
    .line 39
    check-cast v4, Lxrn;

    .line 40
    .line 41
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    iget v5, v4, Lxrn;->b:I

    .line 45
    .line 46
    or-int/lit8 v5, v5, 0x1

    .line 47
    .line 48
    iput v5, v4, Lxrn;->b:I

    .line 49
    .line 50
    iput-object v3, v4, Lxrn;->c:Ljava/lang/String;

    .line 51
    .line 52
    invoke-interface {v1}, Lpho;->q()Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    invoke-virtual {v2}, Laawz;->O()V

    .line 57
    .line 58
    .line 59
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 60
    .line 61
    check-cast v3, Lxrn;

    .line 62
    .line 63
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    iget v4, v3, Lxrn;->b:I

    .line 67
    .line 68
    or-int/lit8 v4, v4, 0x2

    .line 69
    .line 70
    iput v4, v3, Lxrn;->b:I

    .line 71
    .line 72
    iput-object v1, v3, Lxrn;->d:Ljava/lang/String;

    .line 73
    .line 74
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    check-cast v1, Lxrn;

    .line 79
    .line 80
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_0
    return-object v0
.end method

.method private final k(Lxqz;I)V
    .locals 7

    .line 1
    invoke-direct {p0}, Ljxz;->e()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lqhj;

    .line 6
    .line 7
    iget-wide v3, v0, Lqhj;->c:J

    .line 8
    .line 9
    invoke-direct {p0}, Ljxz;->e()Lqia;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lqhj;

    .line 14
    .line 15
    iget-wide v5, v0, Lqhj;->d:J

    .line 16
    .line 17
    iget-object v0, p0, Ljxz;->e:Lqhs;

    .line 18
    .line 19
    move-object v1, p1

    .line 20
    move v2, p2

    .line 21
    invoke-interface/range {v0 .. v6}, Lqhs;->f(Lxqz;IJJ)V

    .line 22
    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Lxvc;Lxvb;Ljava/util/Collection;I)V
    .locals 9

    .line 1
    sget-object v0, Lxvd;->a:Lxvd;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lxvd;

    .line 13
    .line 14
    iget v2, p2, Lxvb;->f:I

    .line 15
    .line 16
    iput v2, v1, Lxvd;->d:I

    .line 17
    .line 18
    iget v3, v1, Lxvd;->b:I

    .line 19
    .line 20
    const/4 v4, 0x2

    .line 21
    or-int/2addr v3, v4

    .line 22
    iput v3, v1, Lxvd;->b:I

    .line 23
    .line 24
    invoke-virtual {v0}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v1, Lxvd;

    .line 30
    .line 31
    iget v3, p1, Lxvc;->e:I

    .line 32
    .line 33
    iput v3, v1, Lxvd;->c:I

    .line 34
    .line 35
    iget v5, v1, Lxvd;->b:I

    .line 36
    .line 37
    const/4 v6, 0x1

    .line 38
    or-int/2addr v5, v6

    .line 39
    iput v5, v1, Lxvd;->b:I

    .line 40
    .line 41
    if-eqz p3, :cond_1

    .line 42
    .line 43
    invoke-static {p3}, Ljxz;->j(Ljava/util/Collection;)Ljava/util/List;

    .line 44
    .line 45
    .line 46
    move-result-object p3

    .line 47
    invoke-virtual {v0}, Laawz;->O()V

    .line 48
    .line 49
    .line 50
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 51
    .line 52
    check-cast v1, Lxvd;

    .line 53
    .line 54
    iget-object v5, v1, Lxvd;->e:Laaxu;

    .line 55
    .line 56
    invoke-interface {v5}, Laaxu;->c()Z

    .line 57
    .line 58
    .line 59
    move-result v7

    .line 60
    if-nez v7, :cond_0

    .line 61
    .line 62
    invoke-static {v5}, Laaxe;->E(Laaxu;)Laaxu;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    iput-object v5, v1, Lxvd;->e:Laaxu;

    .line 67
    .line 68
    :cond_0
    iget-object v1, v1, Lxvd;->e:Laaxu;

    .line 69
    .line 70
    invoke-static {p3, v1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 71
    .line 72
    .line 73
    :cond_1
    const/4 p3, 0x4

    .line 74
    if-lez p4, :cond_2

    .line 75
    .line 76
    invoke-virtual {v0}, Laawz;->O()V

    .line 77
    .line 78
    .line 79
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 80
    .line 81
    check-cast v1, Lxvd;

    .line 82
    .line 83
    iget v5, v1, Lxvd;->b:I

    .line 84
    .line 85
    or-int/2addr v5, p3

    .line 86
    iput v5, v1, Lxvd;->b:I

    .line 87
    .line 88
    iput p4, v1, Lxvd;->f:I

    .line 89
    .line 90
    :cond_2
    iget-object p4, p0, Ljxz;->f:Laawz;

    .line 91
    .line 92
    invoke-virtual {p4}, Laawz;->O()V

    .line 93
    .line 94
    .line 95
    iget-object v1, p4, Laawz;->b:Laaxe;

    .line 96
    .line 97
    check-cast v1, Lxqz;

    .line 98
    .line 99
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    check-cast v0, Lxvd;

    .line 104
    .line 105
    sget-object v5, Lxqz;->a:Lxqz;

    .line 106
    .line 107
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    iput-object v0, v1, Lxqz;->al:Lxvd;

    .line 111
    .line 112
    iget v0, v1, Lxqz;->d:I

    .line 113
    .line 114
    const/high16 v5, 0x2000000

    .line 115
    .line 116
    or-int/2addr v0, v5

    .line 117
    iput v0, v1, Lxqz;->d:I

    .line 118
    .line 119
    invoke-virtual {p4}, Laawz;->J()Laaxe;

    .line 120
    .line 121
    .line 122
    move-result-object p4

    .line 123
    check-cast p4, Lxqz;

    .line 124
    .line 125
    const/16 v0, 0xb2

    .line 126
    .line 127
    invoke-direct {p0, p4, v0}, Ljxz;->k(Lxqz;I)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {p1}, Lxvc;->ordinal()I

    .line 131
    .line 132
    .line 133
    move-result p1

    .line 134
    const-string p4, ""

    .line 135
    .line 136
    const/4 v0, 0x3

    .line 137
    if-eq p1, v6, :cond_5

    .line 138
    .line 139
    if-eq p1, v4, :cond_4

    .line 140
    .line 141
    if-eq p1, v0, :cond_3

    .line 142
    .line 143
    move-object p1, p4

    .line 144
    goto :goto_0

    .line 145
    :cond_3
    const-string p1, "LinkReceiving.EnableDialog"

    .line 146
    .line 147
    goto :goto_0

    .line 148
    :cond_4
    const-string p1, "LinkReceiving.FirstrunDonePage"

    .line 149
    .line 150
    goto :goto_0

    .line 151
    :cond_5
    const-string p1, "LinkReceiving.EnablePage"

    .line 152
    .line 153
    :goto_0
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 154
    .line 155
    .line 156
    move-result v1

    .line 157
    const-string v5, "SharingMetricsProcessor.java"

    .line 158
    .line 159
    const-string v7, "com/google/android/apps/inputmethod/libs/sharing/SharingMetricsProcessor"

    .line 160
    .line 161
    if-nez v1, :cond_c

    .line 162
    .line 163
    iget-object v1, p0, Ljxz;->a:Landroid/content/Context;

    .line 164
    .line 165
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 166
    .line 167
    .line 168
    move-result-object v1

    .line 169
    const-string v3, "link_type"

    .line 170
    .line 171
    const/4 v8, 0x0

    .line 172
    invoke-virtual {v1, v3, v8}, Lcgm;->b(Ljava/lang/String;I)I

    .line 173
    .line 174
    .line 175
    move-result v1

    .line 176
    if-eqz v1, :cond_6

    .line 177
    .line 178
    if-ne v1, v6, :cond_7

    .line 179
    .line 180
    const-string p4, "ForumPosting"

    .line 181
    .line 182
    goto :goto_1

    .line 183
    :cond_6
    const-string p4, "Sharing"

    .line 184
    .line 185
    :cond_7
    :goto_1
    invoke-static {p4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 186
    .line 187
    .line 188
    move-result v1

    .line 189
    if-nez v1, :cond_d

    .line 190
    .line 191
    iget-object p0, p0, Ljxz;->e:Lqhs;

    .line 192
    .line 193
    invoke-virtual {p4, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object p1

    .line 197
    invoke-virtual {p2}, Lxvb;->ordinal()I

    .line 198
    .line 199
    .line 200
    move-result p2

    .line 201
    if-eq p2, v6, :cond_a

    .line 202
    .line 203
    if-eq p2, v4, :cond_b

    .line 204
    .line 205
    if-eq p2, v0, :cond_9

    .line 206
    .line 207
    if-eq p2, p3, :cond_8

    .line 208
    .line 209
    sget-object p2, Ljxz;->c:Lxhg;

    .line 210
    .line 211
    sget-object p3, Lood;->a:Lood;

    .line 212
    .line 213
    invoke-virtual {p2, p3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 214
    .line 215
    .line 216
    move-result-object p2

    .line 217
    const-string p3, "getSharingLinkReceiverEventEnumValue"

    .line 218
    .line 219
    const/16 p4, 0x118

    .line 220
    .line 221
    invoke-interface {p2, v7, p3, p4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 222
    .line 223
    .line 224
    move-result-object p2

    .line 225
    check-cast p2, Lxhd;

    .line 226
    .line 227
    const-string p3, "Unknown event type %d."

    .line 228
    .line 229
    invoke-interface {p2, p3, v2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 230
    .line 231
    .line 232
    const/4 v4, -0x1

    .line 233
    goto :goto_2

    .line 234
    :cond_8
    move v4, p3

    .line 235
    goto :goto_2

    .line 236
    :cond_9
    move v4, v0

    .line 237
    goto :goto_2

    .line 238
    :cond_a
    move v4, v6

    .line 239
    :cond_b
    :goto_2
    invoke-interface {p0, p1, v4}, Lqhs;->d(Ljava/lang/String;I)V

    .line 240
    .line 241
    .line 242
    goto :goto_3

    .line 243
    :cond_c
    sget-object p0, Ljxz;->c:Lxhg;

    .line 244
    .line 245
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    check-cast p0, Lxhd;

    .line 250
    .line 251
    const-string p1, "processSharingLinkReceivingUsageInternal"

    .line 252
    .line 253
    const/16 p2, 0xc4

    .line 254
    .line 255
    invoke-interface {p0, v7, p1, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    check-cast p0, Lxhd;

    .line 260
    .line 261
    const-string p1, "processSharingLinkReceivingUsage() : Unknown receiverView %d"

    .line 262
    .line 263
    invoke-interface {p0, p1, v3}, Lxhd;->u(Ljava/lang/String;I)V

    .line 264
    .line 265
    .line 266
    :cond_d
    :goto_3
    return-void
.end method

.method public final d(Lxve;Lxvf;Ljava/util/Collection;)V
    .locals 8

    .line 1
    sget-object v0, Lxvg;->a:Lxvg;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lxvg;

    .line 13
    .line 14
    iget v2, p2, Lxvf;->f:I

    .line 15
    .line 16
    iput v2, v1, Lxvg;->d:I

    .line 17
    .line 18
    iget v3, v1, Lxvg;->b:I

    .line 19
    .line 20
    const/4 v4, 0x2

    .line 21
    or-int/2addr v3, v4

    .line 22
    iput v3, v1, Lxvg;->b:I

    .line 23
    .line 24
    invoke-virtual {v0}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v1, Lxvg;

    .line 30
    .line 31
    iget v3, p1, Lxve;->f:I

    .line 32
    .line 33
    iput v3, v1, Lxvg;->c:I

    .line 34
    .line 35
    iget v5, v1, Lxvg;->b:I

    .line 36
    .line 37
    const/4 v6, 0x1

    .line 38
    or-int/2addr v5, v6

    .line 39
    iput v5, v1, Lxvg;->b:I

    .line 40
    .line 41
    if-eqz p3, :cond_1

    .line 42
    .line 43
    invoke-static {p3}, Ljxz;->j(Ljava/util/Collection;)Ljava/util/List;

    .line 44
    .line 45
    .line 46
    move-result-object p3

    .line 47
    invoke-virtual {v0}, Laawz;->O()V

    .line 48
    .line 49
    .line 50
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 51
    .line 52
    check-cast v1, Lxvg;

    .line 53
    .line 54
    iget-object v5, v1, Lxvg;->e:Laaxu;

    .line 55
    .line 56
    invoke-interface {v5}, Laaxu;->c()Z

    .line 57
    .line 58
    .line 59
    move-result v7

    .line 60
    if-nez v7, :cond_0

    .line 61
    .line 62
    invoke-static {v5}, Laaxe;->E(Laaxu;)Laaxu;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    iput-object v5, v1, Lxvg;->e:Laaxu;

    .line 67
    .line 68
    :cond_0
    iget-object v1, v1, Lxvg;->e:Laaxu;

    .line 69
    .line 70
    invoke-static {p3, v1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 71
    .line 72
    .line 73
    :cond_1
    iget-object p3, p0, Ljxz;->f:Laawz;

    .line 74
    .line 75
    invoke-virtual {p3}, Laawz;->O()V

    .line 76
    .line 77
    .line 78
    iget-object v1, p3, Laawz;->b:Laaxe;

    .line 79
    .line 80
    check-cast v1, Lxqz;

    .line 81
    .line 82
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    check-cast v0, Lxvg;

    .line 87
    .line 88
    sget-object v5, Lxqz;->a:Lxqz;

    .line 89
    .line 90
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    iput-object v0, v1, Lxqz;->ak:Lxvg;

    .line 94
    .line 95
    iget v0, v1, Lxqz;->d:I

    .line 96
    .line 97
    const/high16 v5, 0x1000000

    .line 98
    .line 99
    or-int/2addr v0, v5

    .line 100
    iput v0, v1, Lxqz;->d:I

    .line 101
    .line 102
    invoke-virtual {p3}, Laawz;->J()Laaxe;

    .line 103
    .line 104
    .line 105
    move-result-object p3

    .line 106
    check-cast p3, Lxqz;

    .line 107
    .line 108
    const/16 v0, 0xb1

    .line 109
    .line 110
    invoke-direct {p0, p3, v0}, Ljxz;->k(Lxqz;I)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {p1}, Lxve;->ordinal()I

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    const/4 p3, 0x4

    .line 118
    if-eq p1, v6, :cond_4

    .line 119
    .line 120
    if-eq p1, v4, :cond_3

    .line 121
    .line 122
    if-eq p1, p3, :cond_2

    .line 123
    .line 124
    const-string p1, ""

    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_2
    const-string p1, "Sharing.ReceivePage"

    .line 128
    .line 129
    goto :goto_0

    .line 130
    :cond_3
    const-string p1, "Sharing.AccessPoint"

    .line 131
    .line 132
    goto :goto_0

    .line 133
    :cond_4
    const-string p1, "Sharing.Settings"

    .line 134
    .line 135
    :goto_0
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 136
    .line 137
    .line 138
    move-result v0

    .line 139
    const-string v1, "SharingMetricsProcessor.java"

    .line 140
    .line 141
    const-string v5, "com/google/android/apps/inputmethod/libs/sharing/SharingMetricsProcessor"

    .line 142
    .line 143
    if-eqz v0, :cond_5

    .line 144
    .line 145
    sget-object p0, Ljxz;->c:Lxhg;

    .line 146
    .line 147
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    check-cast p0, Lxhd;

    .line 152
    .line 153
    const-string p1, "processSharingUsageInternal"

    .line 154
    .line 155
    const/16 p2, 0x81

    .line 156
    .line 157
    invoke-interface {p0, v5, p1, p2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    check-cast p0, Lxhd;

    .line 162
    .line 163
    const-string p1, "processSharingUsage() : Unknown entrypoint %d"

    .line 164
    .line 165
    invoke-interface {p0, p1, v3}, Lxhd;->u(Ljava/lang/String;I)V

    .line 166
    .line 167
    .line 168
    goto :goto_2

    .line 169
    :cond_5
    iget-object p0, p0, Ljxz;->e:Lqhs;

    .line 170
    .line 171
    invoke-virtual {p2}, Lxvf;->ordinal()I

    .line 172
    .line 173
    .line 174
    move-result p2

    .line 175
    if-eq p2, v6, :cond_7

    .line 176
    .line 177
    if-eq p2, v4, :cond_8

    .line 178
    .line 179
    const/4 v4, 0x3

    .line 180
    if-eq p2, v4, :cond_8

    .line 181
    .line 182
    if-eq p2, p3, :cond_6

    .line 183
    .line 184
    sget-object p2, Ljxz;->c:Lxhg;

    .line 185
    .line 186
    sget-object p3, Lood;->a:Lood;

    .line 187
    .line 188
    invoke-virtual {p2, p3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 189
    .line 190
    .line 191
    move-result-object p2

    .line 192
    const-string p3, "getSharingEventEnumValue"

    .line 193
    .line 194
    const/16 v0, 0xfa

    .line 195
    .line 196
    invoke-interface {p2, v5, p3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 197
    .line 198
    .line 199
    move-result-object p2

    .line 200
    check-cast p2, Lxhd;

    .line 201
    .line 202
    const-string p3, "Unknown event type %d."

    .line 203
    .line 204
    invoke-interface {p2, p3, v2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 205
    .line 206
    .line 207
    const/4 v4, -0x1

    .line 208
    goto :goto_1

    .line 209
    :cond_6
    move v4, p3

    .line 210
    goto :goto_1

    .line 211
    :cond_7
    move v4, v6

    .line 212
    :cond_8
    :goto_1
    invoke-interface {p0, p1, v4}, Lqhs;->d(Ljava/lang/String;I)V

    .line 213
    .line 214
    .line 215
    :goto_2
    return-void
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljxz;->e()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final synthetic g(Lqhy;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    invoke-direct {p0}, Ljxz;->e()Lqia;

    .line 2
    .line 3
    .line 4
    sget-object p0, Ljya;->a:[Lqic;

    .line 5
    .line 6
    return-object p0
.end method
