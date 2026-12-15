.class public final synthetic Lfhv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:J


# direct methods
.method public synthetic constructor <init>(IJI)V
    .locals 0

    .line 1
    iput p4, p0, Lfhv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput p1, p0, Lfhv;->a:I

    .line 7
    .line 8
    iput-wide p2, p0, Lfhv;->b:J

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Lfhv;->$cid:I

    .line 2
    .line 3
    const-string v1, "AgenticDictationOnboardingProtoStore.java"

    .line 4
    .line 5
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/AgenticDictationOnboardingProtoStore"

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    if-eqz v0, :cond_3

    .line 10
    .line 11
    if-eq v0, v3, :cond_0

    .line 12
    .line 13
    check-cast p1, Lndg;

    .line 14
    .line 15
    iget v0, p0, Lfhv;->a:I

    .line 16
    .line 17
    invoke-static {p1, v0}, Lfhx;->a(Lndg;I)I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    int-to-long v0, p1

    .line 22
    iget-wide p0, p0, Lfhv;->b:J

    .line 23
    .line 24
    cmp-long p0, v0, p0

    .line 25
    .line 26
    not-int p0, p0

    .line 27
    ushr-int/lit8 p0, p0, 0x1f

    .line 28
    .line 29
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    return-object p0

    .line 34
    :cond_0
    check-cast p1, Lndg;

    .line 35
    .line 36
    iget-object v0, p1, Lndg;->c:Laayf;

    .line 37
    .line 38
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    new-instance v5, Lequ;

    .line 51
    .line 52
    const/4 v6, 0x7

    .line 53
    invoke-direct {v5, v6}, Lequ;-><init>(I)V

    .line 54
    .line 55
    .line 56
    invoke-interface {v0, v5}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    iget-object v5, p1, Lndg;->f:Laayf;

    .line 61
    .line 62
    invoke-static {v5}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    iget v6, p0, Lfhv;->a:I

    .line 67
    .line 68
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 69
    .line 70
    .line 71
    move-result-object v8

    .line 72
    sget-object v6, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 73
    .line 74
    invoke-static {v5, v8, v6}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    move-object v11, v5

    .line 79
    check-cast v11, Ljava/lang/Boolean;

    .line 80
    .line 81
    invoke-virtual {v11}, Ljava/lang/Boolean;->booleanValue()Z

    .line 82
    .line 83
    .line 84
    move-result v5

    .line 85
    iget-object p1, p1, Lndg;->g:Laayf;

    .line 86
    .line 87
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 92
    .line 93
    .line 94
    move-result-object v6

    .line 95
    invoke-static {p1, v8, v6}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    move-object v12, p1

    .line 100
    check-cast v12, Ljava/lang/Integer;

    .line 101
    .line 102
    invoke-virtual {v12}, Ljava/lang/Integer;->intValue()I

    .line 103
    .line 104
    .line 105
    move-result p1

    .line 106
    iget-wide v6, p0, Lfhv;->b:J

    .line 107
    .line 108
    if-nez v0, :cond_1

    .line 109
    .line 110
    if-nez v5, :cond_1

    .line 111
    .line 112
    int-to-long p0, p1

    .line 113
    cmp-long p0, p0, v6

    .line 114
    .line 115
    if-ltz p0, :cond_2

    .line 116
    .line 117
    :cond_1
    move v3, v4

    .line 118
    :cond_2
    sget-object p0, Lfhx;->a:Lxhg;

    .line 119
    .line 120
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    check-cast p0, Lxhd;

    .line 125
    .line 126
    const-string p1, "shouldShowPromoBanner"

    .line 127
    .line 128
    const/16 v4, 0x86

    .line 129
    .line 130
    invoke-interface {p0, v2, p1, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    check-cast p0, Lxhd;

    .line 135
    .line 136
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 137
    .line 138
    .line 139
    move-result-object v9

    .line 140
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 141
    .line 142
    .line 143
    move-result-object v10

    .line 144
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 145
    .line 146
    .line 147
    move-result-object v13

    .line 148
    const-string v7, "shouldShowPromoBanner (version %d): %b (hasSeenOnboarding=%b, accepted=%b, shown=%d/%d)"

    .line 149
    .line 150
    move-object v6, p0

    .line 151
    invoke-interface/range {v6 .. v13}, Lxhd;->R(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    goto :goto_0

    .line 155
    :cond_3
    check-cast p1, Lndg;

    .line 156
    .line 157
    iget-object v0, p1, Lndg;->b:Laayf;

    .line 158
    .line 159
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    iget v5, p0, Lfhv;->a:I

    .line 164
    .line 165
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 166
    .line 167
    .line 168
    move-result-object v8

    .line 169
    sget-object v6, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 170
    .line 171
    invoke-static {v0, v8, v6}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v0

    .line 175
    check-cast v0, Ljava/lang/Boolean;

    .line 176
    .line 177
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 178
    .line 179
    .line 180
    move-result v0

    .line 181
    invoke-static {p1, v5}, Lfhx;->a(Lndg;I)I

    .line 182
    .line 183
    .line 184
    move-result p1

    .line 185
    iget-wide v5, p0, Lfhv;->b:J

    .line 186
    .line 187
    if-nez v0, :cond_4

    .line 188
    .line 189
    int-to-long v9, p1

    .line 190
    cmp-long p0, v9, v5

    .line 191
    .line 192
    if-ltz p0, :cond_5

    .line 193
    .line 194
    :cond_4
    move v3, v4

    .line 195
    :cond_5
    sget-object p0, Lfhx;->a:Lxhg;

    .line 196
    .line 197
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    check-cast p0, Lxhd;

    .line 202
    .line 203
    const-string v0, "shouldShowOnboarding"

    .line 204
    .line 205
    const/16 v4, 0x3f

    .line 206
    .line 207
    invoke-interface {p0, v2, v0, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 208
    .line 209
    .line 210
    move-result-object p0

    .line 211
    check-cast p0, Lxhd;

    .line 212
    .line 213
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 214
    .line 215
    .line 216
    move-result-object v9

    .line 217
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 218
    .line 219
    .line 220
    move-result-object v10

    .line 221
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 222
    .line 223
    .line 224
    move-result-object v11

    .line 225
    const-string v7, "shouldShowOnboarding (version %d): %b (dismissed=%d/%d)"

    .line 226
    .line 227
    move-object v6, p0

    .line 228
    invoke-interface/range {v6 .. v11}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 229
    .line 230
    .line 231
    :goto_0
    move-object p0, v9

    .line 232
    return-object p0
.end method
