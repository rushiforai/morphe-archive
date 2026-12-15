.class public final Loli;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lolh;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/16 v0, 0x9

    .line 2
    .line 3
    new-array v0, v0, [Lqic;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    sget-object v2, Lolj;->a:Lolj;

    .line 7
    .line 8
    aput-object v2, v0, v1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    sget-object v2, Lolj;->h:Lolj;

    .line 12
    .line 13
    aput-object v2, v0, v1

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    sget-object v2, Lolj;->f:Lolj;

    .line 17
    .line 18
    aput-object v2, v0, v1

    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    sget-object v2, Lolj;->g:Lolj;

    .line 22
    .line 23
    aput-object v2, v0, v1

    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    sget-object v2, Lolj;->e:Lolj;

    .line 27
    .line 28
    aput-object v2, v0, v1

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    sget-object v2, Lolj;->i:Lolj;

    .line 32
    .line 33
    aput-object v2, v0, v1

    .line 34
    .line 35
    const/4 v1, 0x6

    .line 36
    sget-object v2, Lolj;->d:Lolj;

    .line 37
    .line 38
    aput-object v2, v0, v1

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    sget-object v2, Lolj;->b:Lolj;

    .line 42
    .line 43
    aput-object v2, v0, v1

    .line 44
    .line 45
    const/16 v1, 0x8

    .line 46
    .line 47
    sget-object v2, Lolj;->c:Lolj;

    .line 48
    .line 49
    aput-object v2, v0, v1

    .line 50
    .line 51
    sput-object v0, Loli;->a:[Lqic;

    .line 52
    .line 53
    const-string v0, "com/google/android/libraries/inputmethod/featuresplit/metrics/FeatureSplitMetricsProcessorHelper"

    .line 54
    .line 55
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    sput-object v0, Loli;->f:Lxhg;

    .line 60
    .line 61
    return-void
.end method

.method public constructor <init>(Lolh;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loli;->g:Lolh;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Loli;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 6

    .line 1
    sget-object v0, Lolj;->a:Lolj;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-ne v0, p1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Loli;->g:Lolh;

    .line 8
    .line 9
    aget-object p1, p2, v2

    .line 10
    .line 11
    check-cast p1, Ljava/util/Collection;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lolh;->c(Ljava/util/Collection;)V

    .line 14
    .line 15
    .line 16
    return v1

    .line 17
    :cond_0
    sget-object v0, Lolj;->h:Lolj;

    .line 18
    .line 19
    if-ne v0, p1, :cond_1

    .line 20
    .line 21
    iget-object p0, p0, Loli;->g:Lolh;

    .line 22
    .line 23
    invoke-virtual {p0}, Lolh;->d()V

    .line 24
    .line 25
    .line 26
    return v1

    .line 27
    :cond_1
    sget-object v0, Lolj;->f:Lolj;

    .line 28
    .line 29
    if-ne v0, p1, :cond_2

    .line 30
    .line 31
    iget-object p0, p0, Loli;->g:Lolh;

    .line 32
    .line 33
    invoke-virtual {p0}, Lolh;->d()V

    .line 34
    .line 35
    .line 36
    return v1

    .line 37
    :cond_2
    sget-object v0, Lolj;->g:Lolj;

    .line 38
    .line 39
    if-ne v0, p1, :cond_3

    .line 40
    .line 41
    iget-object p0, p0, Loli;->g:Lolh;

    .line 42
    .line 43
    invoke-virtual {p0}, Lolh;->d()V

    .line 44
    .line 45
    .line 46
    return v1

    .line 47
    :cond_3
    sget-object v0, Lolj;->e:Lolj;

    .line 48
    .line 49
    if-ne v0, p1, :cond_4

    .line 50
    .line 51
    iget-object p0, p0, Loli;->g:Lolh;

    .line 52
    .line 53
    invoke-virtual {p0}, Lolh;->d()V

    .line 54
    .line 55
    .line 56
    return v1

    .line 57
    :cond_4
    sget-object v0, Lolj;->i:Lolj;

    .line 58
    .line 59
    if-ne v0, p1, :cond_5

    .line 60
    .line 61
    iget-object p0, p0, Loli;->g:Lolh;

    .line 62
    .line 63
    invoke-virtual {p0}, Lolh;->d()V

    .line 64
    .line 65
    .line 66
    return v1

    .line 67
    :cond_5
    sget-object v0, Lolj;->d:Lolj;

    .line 68
    .line 69
    const-string v3, "doProcessMetrics"

    .line 70
    .line 71
    const-string v4, "com/google/android/libraries/inputmethod/featuresplit/metrics/FeatureSplitMetricsProcessorHelper"

    .line 72
    .line 73
    const-string v5, "FeatureSplitMetricsProcessorHelper.java"

    .line 74
    .line 75
    if-ne v0, p1, :cond_7

    .line 76
    .line 77
    aget-object p1, p2, v1

    .line 78
    .line 79
    if-nez p1, :cond_6

    .line 80
    .line 81
    sget-object p0, Loli;->f:Lxhg;

    .line 82
    .line 83
    sget-object p1, Lood;->a:Lood;

    .line 84
    .line 85
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    const/16 p1, 0x2f

    .line 90
    .line 91
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    check-cast p0, Lxhd;

    .line 96
    .line 97
    const-string p1, "the 1th argument is null!"

    .line 98
    .line 99
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    goto/16 :goto_1

    .line 103
    .line 104
    :cond_6
    iget-object p0, p0, Loli;->g:Lolh;

    .line 105
    .line 106
    aget-object p2, p2, v2

    .line 107
    .line 108
    check-cast p2, Ljava/util/Collection;

    .line 109
    .line 110
    check-cast p1, Ljava/lang/Number;

    .line 111
    .line 112
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 113
    .line 114
    .line 115
    move-result p1

    .line 116
    const-string v0, "newPendingModules"

    .line 117
    .line 118
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 122
    .line 123
    .line 124
    move-result-object p2

    .line 125
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    if-eqz v0, :cond_a

    .line 130
    .line 131
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    check-cast v0, Ljava/lang/String;

    .line 136
    .line 137
    const-string v2, "Invalid"

    .line 138
    .line 139
    sget-object v3, Lolh;->a:Ljava/util/Map;

    .line 140
    .line 141
    invoke-static {v3, v0, v2}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    iget-object v2, p0, Lolh;->b:Lqhs;

    .line 153
    .line 154
    const-string v3, "FeatureSplit."

    .line 155
    .line 156
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    const/4 v3, 0x4

    .line 161
    invoke-interface {v2, v0, v3}, Lqhs;->d(Ljava/lang/String;I)V

    .line 162
    .line 163
    .line 164
    const-string v3, ".ErrorCode"

    .line 165
    .line 166
    invoke-virtual {v0, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object v0

    .line 170
    invoke-interface {v2, v0, p1}, Lqhs;->d(Ljava/lang/String;I)V

    .line 171
    .line 172
    .line 173
    goto :goto_0

    .line 174
    :cond_7
    sget-object v0, Lolj;->b:Lolj;

    .line 175
    .line 176
    if-ne v0, p1, :cond_8

    .line 177
    .line 178
    iget-object p0, p0, Loli;->g:Lolh;

    .line 179
    .line 180
    aget-object p1, p2, v2

    .line 181
    .line 182
    check-cast p1, Ljava/util/Collection;

    .line 183
    .line 184
    invoke-virtual {p0, p1}, Lolh;->c(Ljava/util/Collection;)V

    .line 185
    .line 186
    .line 187
    goto :goto_2

    .line 188
    :cond_8
    sget-object v0, Lolj;->c:Lolj;

    .line 189
    .line 190
    if-ne v0, p1, :cond_9

    .line 191
    .line 192
    iget-object p0, p0, Loli;->g:Lolh;

    .line 193
    .line 194
    aget-object p1, p2, v2

    .line 195
    .line 196
    check-cast p1, Ljava/util/Collection;

    .line 197
    .line 198
    invoke-virtual {p0, p1}, Lolh;->c(Ljava/util/Collection;)V

    .line 199
    .line 200
    .line 201
    goto :goto_2

    .line 202
    :cond_9
    sget-object p0, Loli;->f:Lxhg;

    .line 203
    .line 204
    sget-object p2, Lood;->a:Lood;

    .line 205
    .line 206
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    const/16 p2, 0x3b

    .line 211
    .line 212
    invoke-interface {p0, v4, v3, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 213
    .line 214
    .line 215
    move-result-object p0

    .line 216
    check-cast p0, Lxhd;

    .line 217
    .line 218
    const-string p2, "unhandled metricsType: %s"

    .line 219
    .line 220
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 221
    .line 222
    .line 223
    :goto_1
    move v1, v2

    .line 224
    :cond_a
    :goto_2
    return v1
.end method
