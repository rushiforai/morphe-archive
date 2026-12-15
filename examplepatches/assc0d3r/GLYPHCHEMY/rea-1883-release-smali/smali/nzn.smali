.class public final Lnzn;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lnzm;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x2

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lnzi;->a:Lnzi;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lpjs;->e:Lpjs;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    sput-object v0, Lnzn;->a:[Lqic;

    .line 15
    .line 16
    const-string v0, "com/google/android/libraries/inputmethod/dailyping/PeriodicPingMetricsProcessorHelper"

    .line 17
    .line 18
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    sput-object v0, Lnzn;->f:Lxhg;

    .line 23
    .line 24
    return-void
.end method

.method public constructor <init>(Lnzm;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnzn;->g:Lnzm;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lnzn;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 8

    .line 1
    sget-object v0, Lnzi;->a:Lnzi;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v0, p1, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Lnzn;->g:Lnzm;

    .line 7
    .line 8
    invoke-virtual {p0}, Lnzm;->c()V

    .line 9
    .line 10
    .line 11
    return v1

    .line 12
    :cond_0
    sget-object v0, Lpjs;->e:Lpjs;

    .line 13
    .line 14
    const-string v2, "doProcessMetrics"

    .line 15
    .line 16
    const-string v3, "com/google/android/libraries/inputmethod/dailyping/PeriodicPingMetricsProcessorHelper"

    .line 17
    .line 18
    const/4 v4, 0x0

    .line 19
    const-string v5, "PeriodicPingMetricsProcessorHelper.java"

    .line 20
    .line 21
    if-ne v0, p1, :cond_5

    .line 22
    .line 23
    aget-object p1, p2, v4

    .line 24
    .line 25
    if-nez p1, :cond_1

    .line 26
    .line 27
    sget-object p0, Lnzn;->f:Lxhg;

    .line 28
    .line 29
    sget-object p1, Lood;->a:Lood;

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    const/16 p1, 0x1f

    .line 36
    .line 37
    invoke-interface {p0, v3, v2, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    check-cast p0, Lxhd;

    .line 42
    .line 43
    const-string p1, "the 0th argument is null!"

    .line 44
    .line 45
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    goto/16 :goto_0

    .line 49
    .line 50
    :cond_1
    aget-object v0, p2, v1

    .line 51
    .line 52
    if-nez v0, :cond_2

    .line 53
    .line 54
    sget-object p0, Lnzn;->f:Lxhg;

    .line 55
    .line 56
    sget-object p1, Lood;->a:Lood;

    .line 57
    .line 58
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    const/16 p1, 0x23

    .line 63
    .line 64
    invoke-interface {p0, v3, v2, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    check-cast p0, Lxhd;

    .line 69
    .line 70
    const-string p1, "the 1th argument is null!"

    .line 71
    .line 72
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    goto/16 :goto_0

    .line 76
    .line 77
    :cond_2
    iget-object p0, p0, Lnzn;->g:Lnzm;

    .line 78
    .line 79
    check-cast p1, Ljava/lang/Number;

    .line 80
    .line 81
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 82
    .line 83
    .line 84
    aget-object p1, p2, v1

    .line 85
    .line 86
    check-cast p1, Ljava/lang/Number;

    .line 87
    .line 88
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 89
    .line 90
    .line 91
    iput-boolean v1, p0, Lnzm;->c:Z

    .line 92
    .line 93
    iget-object p1, p0, Lnzm;->b:Lqzm;

    .line 94
    .line 95
    const-string p2, "pref_key_last_ping_time"

    .line 96
    .line 97
    const-wide/16 v2, -0x1

    .line 98
    .line 99
    invoke-virtual {p1, p2, v2, v3}, Lcgm;->c(Ljava/lang/String;J)J

    .line 100
    .line 101
    .line 102
    move-result-wide v4

    .line 103
    iget-boolean p2, p0, Lnzm;->d:Z

    .line 104
    .line 105
    const-string v0, "pref_key_latest_ime_activation_time"

    .line 106
    .line 107
    if-eqz p2, :cond_3

    .line 108
    .line 109
    const-wide/16 v6, 0x0

    .line 110
    .line 111
    cmp-long p2, v4, v6

    .line 112
    .line 113
    if-ltz p2, :cond_3

    .line 114
    .line 115
    invoke-virtual {p1, v0, v2, v3}, Lcgm;->c(Ljava/lang/String;J)J

    .line 116
    .line 117
    .line 118
    move-result-wide v2

    .line 119
    cmp-long p2, v2, v6

    .line 120
    .line 121
    if-ltz p2, :cond_3

    .line 122
    .line 123
    sget-object p2, Lnzm;->a:Ljava/util/TimeZone;

    .line 124
    .line 125
    invoke-static {p2}, Ljava/util/Calendar;->getInstance(Ljava/util/TimeZone;)Ljava/util/Calendar;

    .line 126
    .line 127
    .line 128
    move-result-object v4

    .line 129
    iget-wide v5, p0, Lnzm;->e:J

    .line 130
    .line 131
    invoke-virtual {v4, v5, v6}, Ljava/util/Calendar;->setTimeInMillis(J)V

    .line 132
    .line 133
    .line 134
    invoke-static {p2}, Ljava/util/Calendar;->getInstance(Ljava/util/TimeZone;)Ljava/util/Calendar;

    .line 135
    .line 136
    .line 137
    move-result-object p2

    .line 138
    invoke-virtual {p2, v2, v3}, Ljava/util/Calendar;->setTimeInMillis(J)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v4, v1}, Ljava/util/Calendar;->get(I)I

    .line 142
    .line 143
    .line 144
    move-result v2

    .line 145
    invoke-virtual {p2, v1}, Ljava/util/Calendar;->get(I)I

    .line 146
    .line 147
    .line 148
    move-result v3

    .line 149
    if-ne v2, v3, :cond_3

    .line 150
    .line 151
    const/4 v2, 0x2

    .line 152
    invoke-virtual {v4, v2}, Ljava/util/Calendar;->get(I)I

    .line 153
    .line 154
    .line 155
    move-result v3

    .line 156
    invoke-virtual {p2, v2}, Ljava/util/Calendar;->get(I)I

    .line 157
    .line 158
    .line 159
    move-result v2

    .line 160
    if-ne v3, v2, :cond_3

    .line 161
    .line 162
    const/4 v2, 0x5

    .line 163
    invoke-virtual {v4, v2}, Ljava/util/Calendar;->get(I)I

    .line 164
    .line 165
    .line 166
    move-result v3

    .line 167
    invoke-virtual {p2, v2}, Ljava/util/Calendar;->get(I)I

    .line 168
    .line 169
    .line 170
    move-result v2

    .line 171
    if-ne v3, v2, :cond_3

    .line 172
    .line 173
    const/16 v2, 0xb

    .line 174
    .line 175
    invoke-virtual {v4, v2}, Ljava/util/Calendar;->get(I)I

    .line 176
    .line 177
    .line 178
    move-result v3

    .line 179
    invoke-virtual {p2, v2}, Ljava/util/Calendar;->get(I)I

    .line 180
    .line 181
    .line 182
    move-result p2

    .line 183
    if-eq v3, p2, :cond_4

    .line 184
    .line 185
    :cond_3
    invoke-virtual {p0}, Lnzm;->c()V

    .line 186
    .line 187
    .line 188
    :cond_4
    iget-wide v2, p0, Lnzm;->e:J

    .line 189
    .line 190
    invoke-virtual {p1, v0, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 191
    .line 192
    .line 193
    goto :goto_1

    .line 194
    :cond_5
    sget-object p0, Lnzn;->f:Lxhg;

    .line 195
    .line 196
    sget-object p2, Lood;->a:Lood;

    .line 197
    .line 198
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    const/16 p2, 0x29

    .line 203
    .line 204
    invoke-interface {p0, v3, v2, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    check-cast p0, Lxhd;

    .line 209
    .line 210
    const-string p2, "unhandled metricsType: %s"

    .line 211
    .line 212
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 213
    .line 214
    .line 215
    :goto_0
    move v1, v4

    .line 216
    :goto_1
    return v1
.end method
