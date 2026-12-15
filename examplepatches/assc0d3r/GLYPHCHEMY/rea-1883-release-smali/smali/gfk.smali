.class public final Lgfk;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lgfj;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lgbi;->T:Lgbi;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    sput-object v0, Lgfk;->a:[Lqic;

    .line 10
    .line 11
    const-string v0, "com/google/android/apps/inputmethod/libs/delightklpdownloader/DelightKlpDownloadProcessorHelper"

    .line 12
    .line 13
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lgfk;->f:Lxhg;

    .line 18
    .line 19
    return-void
.end method

.method public constructor <init>(Lgfj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgfk;->g:Lgfj;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lgfk;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 6

    .line 1
    sget-object v0, Lgbi;->T:Lgbi;

    .line 2
    .line 3
    const-string v1, "doProcessMetrics"

    .line 4
    .line 5
    const-string v2, "com/google/android/apps/inputmethod/libs/delightklpdownloader/DelightKlpDownloadProcessorHelper"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const-string v4, "DelightKlpDownloadProcessorHelper.java"

    .line 9
    .line 10
    if-ne v0, p1, :cond_5

    .line 11
    .line 12
    aget-object p1, p2, v3

    .line 13
    .line 14
    if-nez p1, :cond_0

    .line 15
    .line 16
    sget-object p0, Lgfk;->f:Lxhg;

    .line 17
    .line 18
    sget-object p1, Lood;->a:Lood;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    const/16 p1, 0x1c

    .line 25
    .line 26
    invoke-interface {p0, v2, v1, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lxhd;

    .line 31
    .line 32
    const-string p1, "the 0th argument is null!"

    .line 33
    .line 34
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    return v3

    .line 38
    :cond_0
    iget-object p0, p0, Lgfk;->g:Lgfj;

    .line 39
    .line 40
    check-cast p1, Ljava/lang/Number;

    .line 41
    .line 42
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 43
    .line 44
    .line 45
    const/4 p1, 0x1

    .line 46
    aget-object v0, p2, p1

    .line 47
    .line 48
    check-cast v0, Ljava/lang/String;

    .line 49
    .line 50
    const/4 v0, 0x2

    .line 51
    aget-object v0, p2, v0

    .line 52
    .line 53
    check-cast v0, Ljava/lang/String;

    .line 54
    .line 55
    const/4 v0, 0x3

    .line 56
    aget-object v0, p2, v0

    .line 57
    .line 58
    check-cast v0, Ljava/lang/String;

    .line 59
    .line 60
    const/4 v1, 0x4

    .line 61
    aget-object p2, p2, v1

    .line 62
    .line 63
    check-cast p2, Ljava/lang/String;

    .line 64
    .line 65
    new-instance v1, Lazq;

    .line 66
    .line 67
    const-string v2, ","

    .line 68
    .line 69
    invoke-virtual {v0, v2}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    invoke-direct {v1, v0}, Lazq;-><init>([Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    new-instance v0, Lazq;

    .line 77
    .line 78
    invoke-virtual {p2, v2}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object p2

    .line 82
    invoke-direct {v0, p2}, Lazq;-><init>([Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    iget p2, v0, Lazq;->c:I

    .line 86
    .line 87
    move v2, v3

    .line 88
    :goto_0
    if-ge v2, p2, :cond_1

    .line 89
    .line 90
    invoke-virtual {v0, v2}, Lazq;->b(I)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    invoke-virtual {v1, v4}, Lazq;->remove(Ljava/lang/Object;)Z

    .line 95
    .line 96
    .line 97
    add-int/lit8 v2, v2, 0x1

    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_1
    new-instance p2, Lazp;

    .line 101
    .line 102
    invoke-direct {p2, v1}, Lazp;-><init>(Lazq;)V

    .line 103
    .line 104
    .line 105
    :goto_1
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 106
    .line 107
    .line 108
    move-result v0

    .line 109
    if-eqz v0, :cond_4

    .line 110
    .line 111
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    check-cast v0, Ljava/lang/String;

    .line 116
    .line 117
    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    iget-object v1, p0, Lgfj;->c:Landroid/content/Context;

    .line 122
    .line 123
    invoke-static {v1}, Lgea;->a(Landroid/content/Context;)Lgea;

    .line 124
    .line 125
    .line 126
    move-result-object v1

    .line 127
    invoke-virtual {v1, v0}, Lgea;->c(Ljava/util/Locale;)Ljava/util/Locale;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    iget-object v1, p0, Lgfj;->a:Lgfn;

    .line 132
    .line 133
    invoke-virtual {v1, v0}, Lgfn;->a(Ljava/util/Locale;)Ljava/util/Locale;

    .line 134
    .line 135
    .line 136
    move-result-object v2

    .line 137
    if-eqz v2, :cond_2

    .line 138
    .line 139
    iget-object v4, v1, Lgfn;->g:Lqzm;

    .line 140
    .line 141
    invoke-virtual {v2}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object v2

    .line 145
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object v2

    .line 149
    const-string v5, "_downloaded"

    .line 150
    .line 151
    invoke-virtual {v2, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object v2

    .line 155
    invoke-virtual {v4, v2, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 156
    .line 157
    .line 158
    move-result v2

    .line 159
    if-eqz v2, :cond_2

    .line 160
    .line 161
    iget-object v0, p0, Lgfj;->b:Lqhs;

    .line 162
    .line 163
    const-string v1, "KLPMissing.Downloaded"

    .line 164
    .line 165
    invoke-interface {v0, v1}, Lqhs;->c(Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    goto :goto_2

    .line 169
    :cond_2
    invoke-virtual {v1, v0}, Lgfn;->a(Ljava/util/Locale;)Ljava/util/Locale;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    if-eqz v0, :cond_3

    .line 174
    .line 175
    iget-object v1, v1, Lgfn;->g:Lqzm;

    .line 176
    .line 177
    invoke-virtual {v0}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    const-string v2, "_requested"

    .line 186
    .line 187
    invoke-virtual {v0, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    invoke-virtual {v1, v0, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 192
    .line 193
    .line 194
    move-result v0

    .line 195
    if-eqz v0, :cond_3

    .line 196
    .line 197
    iget-object v0, p0, Lgfj;->b:Lqhs;

    .line 198
    .line 199
    const-string v1, "KLPMissing.Requested"

    .line 200
    .line 201
    invoke-interface {v0, v1}, Lqhs;->c(Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    goto :goto_2

    .line 205
    :cond_3
    iget-object v0, p0, Lgfj;->b:Lqhs;

    .line 206
    .line 207
    const-string v1, "KLPMissing.NotRequested"

    .line 208
    .line 209
    invoke-interface {v0, v1}, Lqhs;->c(Ljava/lang/String;)V

    .line 210
    .line 211
    .line 212
    :goto_2
    goto :goto_1

    .line 213
    :cond_4
    move v3, p1

    .line 214
    goto :goto_3

    .line 215
    :cond_5
    sget-object p0, Lgfk;->f:Lxhg;

    .line 216
    .line 217
    sget-object p2, Lood;->a:Lood;

    .line 218
    .line 219
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    const/16 p2, 0x22

    .line 224
    .line 225
    invoke-interface {p0, v2, v1, p2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    check-cast p0, Lxhd;

    .line 230
    .line 231
    const-string p2, "unhandled metricsType: %s"

    .line 232
    .line 233
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 234
    .line 235
    .line 236
    :goto_3
    return v3
.end method
