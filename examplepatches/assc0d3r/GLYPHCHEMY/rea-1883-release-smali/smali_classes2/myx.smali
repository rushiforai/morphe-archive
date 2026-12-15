.class public final Lmyx;
.super Lmwu;
.source "PG"


# static fields
.field public static final synthetic n:I

.field private static final o:Lxhg;


# instance fields
.field public m:Lxaf;

.field private final p:Lqzm;

.field private q:Lomf;

.field private r:Lxaf;

.field private final s:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/accesspoint/impl/PersonalizeTopBarHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmyx;->o:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lacjv;)V
    .locals 3

    .line 1
    const-string v0, "usage_store_key_personalize_top_bar"

    .line 2
    .line 3
    sget-object v1, Lmve;->f:Lomh;

    .line 4
    .line 5
    invoke-direct {p0, p1, v0, v1}, Lmwu;-><init>(Landroid/content/Context;Ljava/lang/String;Lomh;)V

    .line 6
    .line 7
    .line 8
    sget-object v0, Lxej;->a:Lxej;

    .line 9
    .line 10
    iput-object v0, p0, Lmyx;->m:Lxaf;

    .line 11
    .line 12
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iput-object p1, p0, Lmyx;->p:Lqzm;

    .line 17
    .line 18
    iput-object p2, p0, Lmyx;->s:Lacjv;

    .line 19
    .line 20
    invoke-static {}, Lmyx;->t()Lxaf;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    iput-object p2, p0, Lmyx;->m:Lxaf;

    .line 25
    .line 26
    invoke-virtual {p0}, Lmwu;->g()V

    .line 27
    .line 28
    .line 29
    const p2, 0x7f140a5b

    .line 30
    .line 31
    .line 32
    const/4 v0, 0x0

    .line 33
    invoke-virtual {p1, p2, v0}, Lcgm;->p(ILjava/util/Set;)Ljava/util/Set;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    if-eqz p1, :cond_0

    .line 38
    .line 39
    invoke-static {p1}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    :cond_0
    iput-object v0, p0, Lmyx;->r:Lxaf;

    .line 44
    .line 45
    sget-object p1, Lmyx;->o:Lxhg;

    .line 46
    .line 47
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    check-cast p1, Lxhd;

    .line 52
    .line 53
    const/16 p2, 0x8d

    .line 54
    .line 55
    const-string v0, "PersonalizeTopBarHandler.java"

    .line 56
    .line 57
    const-string v1, "com/google/android/libraries/inputmethod/accesspoint/impl/PersonalizeTopBarHandler"

    .line 58
    .line 59
    const-string v2, "loadPersonalizedAccessPoints"

    .line 60
    .line 61
    invoke-interface {p1, v1, v2, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    check-cast p1, Lxhd;

    .line 66
    .line 67
    iget-object p0, p0, Lmyx;->r:Lxaf;

    .line 68
    .line 69
    const-string p2, "Load remained access points %s"

    .line 70
    .line 71
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    return-void
.end method

.method private final A()Ljava/lang/String;
    .locals 2

    .line 1
    sget-object v0, Lmve;->m:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/String;

    .line 8
    .line 9
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lmyx;->s:Lacjv;

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Lacjv;->T(Ljava/lang/String;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-nez p0, :cond_1

    .line 22
    .line 23
    :cond_0
    const/4 v0, 0x0

    .line 24
    :cond_1
    return-object v0
.end method

.method private final B()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmyx;->q:Lomf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lmve;->h:Lomh;

    .line 6
    .line 7
    iget-object v1, p0, Lmyx;->q:Lomf;

    .line 8
    .line 9
    invoke-interface {v0, v1}, Lomh;->k(Lomf;)V

    .line 10
    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Lmyx;->q:Lomf;

    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method private static C(Lqzm;)V
    .locals 3

    .line 1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    const v2, 0x7f140a44

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0, v2, v0, v1}, Lcgm;->s(IJ)V

    .line 13
    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    const v1, 0x7f140a43

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0, v1, v0}, Lcgm;->l(II)I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    add-int/lit8 v0, v0, 0x1

    .line 24
    .line 25
    invoke-virtual {p0, v1, v0}, Lcgm;->r(II)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public static q(ZZZ)I
    .locals 1

    .line 1
    if-ne p0, p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_1

    .line 5
    :cond_0
    const/4 p1, 0x1

    .line 6
    const/4 v0, -0x1

    .line 7
    if-eqz p0, :cond_1

    .line 8
    .line 9
    if-eqz p2, :cond_2

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_1
    if-eqz p2, :cond_3

    .line 13
    .line 14
    :cond_2
    move p0, p1

    .line 15
    goto :goto_1

    .line 16
    :cond_3
    :goto_0
    move p0, v0

    .line 17
    :goto_1
    return p0
.end method

.method public static t()Lxaf;
    .locals 2

    .line 1
    sget-object v0, Lmve;->h:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/String;

    .line 8
    .line 9
    const-string v1, ";"

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {v0}, Lxaf;->o([Ljava/lang/Object;)Lxaf;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    return-object v0
.end method

.method private final w(Lxaf;I)I
    .locals 2

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    invoke-direct {p0}, Lmyx;->A()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x3

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p1, p0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-nez p0, :cond_0

    .line 19
    .line 20
    invoke-virtual {p1}, Lxaf;->size()I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    add-int/lit8 p0, p0, 0x1

    .line 25
    .line 26
    invoke-static {p0, v1}, Ljava/lang/Math;->max(II)I

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    invoke-static {p0, p2}, Ljava/lang/Math;->min(II)I

    .line 31
    .line 32
    .line 33
    move-result p2

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {p1}, Lxaf;->size()I

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    invoke-static {p0, v1}, Ljava/lang/Math;->max(II)I

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    invoke-static {p0, p2}, Ljava/lang/Math;->min(II)I

    .line 44
    .line 45
    .line 46
    move-result p2

    .line 47
    :cond_1
    :goto_0
    return p2
.end method

.method private final x(Ljava/util/List;Lxaf;)Lwyx;
    .locals 9

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0

    .line 8
    :cond_0
    new-instance v0, Lxad;

    .line 9
    .line 10
    invoke-direct {v0}, Lxad;-><init>()V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p2}, Lxaf;->k()Lxfo;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_2

    .line 22
    .line 23
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Ljava/lang/String;

    .line 28
    .line 29
    iget-object v2, p0, Lmyx;->s:Lacjv;

    .line 30
    .line 31
    invoke-virtual {v2, v1}, Lacjv;->T(Ljava/lang/String;)Z

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-eqz v2, :cond_1

    .line 36
    .line 37
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    goto :goto_0

    .line 41
    :cond_2
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    invoke-direct {p0}, Lmyx;->A()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    invoke-virtual {v2}, Lxaf;->size()I

    .line 50
    .line 51
    .line 52
    move-result p2

    .line 53
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    if-nez v0, :cond_3

    .line 58
    .line 59
    invoke-virtual {v2, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    if-nez v0, :cond_3

    .line 64
    .line 65
    add-int/lit8 p2, p2, 0x1

    .line 66
    .line 67
    :cond_3
    const/4 v0, 0x3

    .line 68
    if-lt p2, v0, :cond_4

    .line 69
    .line 70
    sget-object p2, Lxej;->a:Lxej;

    .line 71
    .line 72
    goto :goto_2

    .line 73
    :cond_4
    new-instance v1, Lxad;

    .line 74
    .line 75
    invoke-direct {v1}, Lxad;-><init>()V

    .line 76
    .line 77
    .line 78
    iget-object v3, p0, Lmyx;->m:Lxaf;

    .line 79
    .line 80
    invoke-virtual {v3}, Lxaf;->k()Lxfo;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 85
    .line 86
    .line 87
    move-result v5

    .line 88
    if-eqz v5, :cond_6

    .line 89
    .line 90
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v5

    .line 94
    check-cast v5, Ljava/lang/String;

    .line 95
    .line 96
    iget-object v6, p0, Lmyx;->s:Lacjv;

    .line 97
    .line 98
    invoke-virtual {v6, v5}, Lacjv;->T(Ljava/lang/String;)Z

    .line 99
    .line 100
    .line 101
    move-result v6

    .line 102
    if-eqz v6, :cond_5

    .line 103
    .line 104
    invoke-virtual {v2, v5}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    move-result v6

    .line 108
    if-nez v6, :cond_5

    .line 109
    .line 110
    invoke-virtual {v5, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    move-result v6

    .line 114
    if-nez v6, :cond_5

    .line 115
    .line 116
    invoke-virtual {v1, v5}, Lxad;->h(Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    add-int/lit8 p2, p2, 0x1

    .line 120
    .line 121
    if-eq p2, v0, :cond_6

    .line 122
    .line 123
    :cond_5
    goto :goto_1

    .line 124
    :cond_6
    invoke-virtual {v1}, Lxad;->g()Lxaf;

    .line 125
    .line 126
    .line 127
    move-result-object p2

    .line 128
    :goto_2
    move-object v3, p2

    .line 129
    iget-object p2, p0, Lmyx;->s:Lacjv;

    .line 130
    .line 131
    invoke-virtual {p2}, Lacjv;->Q()I

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    invoke-direct {p0, p1, v0}, Lmyx;->y(Ljava/util/List;I)Lxaf;

    .line 136
    .line 137
    .line 138
    move-result-object v5

    .line 139
    sget-object v0, Lmyx;->o:Lxhg;

    .line 140
    .line 141
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    check-cast v0, Lxhd;

    .line 146
    .line 147
    const/16 v1, 0x11d

    .line 148
    .line 149
    const-string v6, "PersonalizeTopBarHandler.java"

    .line 150
    .line 151
    const-string v7, "com/google/android/libraries/inputmethod/accesspoint/impl/PersonalizeTopBarHandler"

    .line 152
    .line 153
    const-string v8, "getAccessPointsOrder"

    .line 154
    .line 155
    invoke-interface {v0, v7, v8, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    check-cast v0, Lxhd;

    .line 160
    .line 161
    const-string v1, "remainedAccessPoints %s, additionalRemainedAccessPoints %s, highInvestmentFeature %s, previousAccessPointsOnBar %s"

    .line 162
    .line 163
    invoke-interface/range {v0 .. v5}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 164
    .line 165
    .line 166
    new-instance v0, Ljava/util/ArrayList;

    .line 167
    .line 168
    invoke-direct {v0, p1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 169
    .line 170
    .line 171
    new-instance p1, Lmyw;

    .line 172
    .line 173
    invoke-direct {p1, v2, v3, v5}, Lmyw;-><init>(Lxaf;Lxaf;Lxaf;)V

    .line 174
    .line 175
    .line 176
    invoke-static {v0, p1}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 177
    .line 178
    .line 179
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 180
    .line 181
    .line 182
    move-result p1

    .line 183
    if-nez p1, :cond_8

    .line 184
    .line 185
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 186
    .line 187
    .line 188
    move-result p1

    .line 189
    invoke-virtual {p2}, Lacjv;->Q()I

    .line 190
    .line 191
    .line 192
    move-result p2

    .line 193
    invoke-virtual {p0, p2}, Lmyx;->r(I)I

    .line 194
    .line 195
    .line 196
    move-result p0

    .line 197
    invoke-static {p1, p0}, Ljava/lang/Math;->min(II)I

    .line 198
    .line 199
    .line 200
    move-result p0

    .line 201
    if-nez p0, :cond_7

    .line 202
    .line 203
    const/4 p0, 0x0

    .line 204
    goto :goto_3

    .line 205
    :cond_7
    add-int/lit8 p0, p0, -0x1

    .line 206
    .line 207
    div-int/lit8 p0, p0, 0x2

    .line 208
    .line 209
    :goto_3
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 210
    .line 211
    .line 212
    move-result p1

    .line 213
    if-ge p0, p1, :cond_8

    .line 214
    .line 215
    invoke-interface {v0, v4}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 216
    .line 217
    .line 218
    invoke-interface {v0, p0, v4}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 219
    .line 220
    .line 221
    :cond_8
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    return-object p0
.end method

.method private final y(Ljava/util/List;I)Lxaf;
    .locals 4

    .line 1
    new-instance v0, Lxad;

    .line 2
    .line 3
    invoke-direct {v0}, Lxad;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const/4 v1, 0x0

    .line 11
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-eqz v2, :cond_1

    .line 16
    .line 17
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Ljava/lang/String;

    .line 22
    .line 23
    if-ge v1, p2, :cond_1

    .line 24
    .line 25
    iget-object v3, p0, Lmyx;->s:Lacjv;

    .line 26
    .line 27
    invoke-virtual {v3, v2}, Lacjv;->T(Ljava/lang/String;)Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    if-eqz v3, :cond_0

    .line 32
    .line 33
    invoke-virtual {v0, v2}, Lxad;->h(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    add-int/lit8 v1, v1, 0x1

    .line 37
    .line 38
    :cond_0
    goto :goto_0

    .line 39
    :cond_1
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    return-object p0
.end method

.method private final z()Lxaf;
    .locals 2

    .line 1
    iget-object v0, p0, Lmyx;->s:Lacjv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lacjv;->R()Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {p0, v1}, Lmyx;->s(Ljava/util/List;)Lwyx;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v0}, Lacjv;->Q()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    invoke-virtual {p0, v0}, Lmyx;->r(I)I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    invoke-direct {p0, v1, v0}, Lmyx;->y(Ljava/util/List;I)Lxaf;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method


# virtual methods
.method protected final d()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lmwu;->e()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lmyx;->s:Lacjv;

    .line 5
    .line 6
    invoke-virtual {v0}, Lacjv;->Q()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v1, 0x3

    .line 11
    if-le v0, v1, :cond_1

    .line 12
    .line 13
    iget-object v0, p0, Lmyx;->p:Lqzm;

    .line 14
    .line 15
    const v1, 0x7f140a44

    .line 16
    .line 17
    .line 18
    const-wide/16 v2, -0x1

    .line 19
    .line 20
    invoke-virtual {v0, v1, v2, v3}, Lcgm;->m(IJ)J

    .line 21
    .line 22
    .line 23
    move-result-wide v0

    .line 24
    const-wide/16 v2, 0x0

    .line 25
    .line 26
    cmp-long v2, v0, v2

    .line 27
    .line 28
    if-gez v2, :cond_0

    .line 29
    .line 30
    invoke-virtual {p0}, Lmyx;->v()V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    invoke-static {v0, v1}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    new-instance v1, Lmvn;

    .line 39
    .line 40
    const/16 v2, 0xe

    .line 41
    .line 42
    invoke-direct {v1, p0, v2}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0, v0, v1}, Lmwu;->b(Lj$/time/Instant;Ljava/lang/Runnable;)V

    .line 46
    .line 47
    .line 48
    :cond_1
    :goto_0
    return-void
.end method

.method public final i()V
    .locals 0

    .line 1
    invoke-super {p0}, Lmwu;->i()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lmyx;->B()V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Lmwu;->e()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method protected final j(Z)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-static {}, Lmyx;->t()Lxaf;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iput-object p1, p0, Lmyx;->m:Lxaf;

    .line 8
    .line 9
    iget-object p1, p0, Lmyx;->q:Lomf;

    .line 10
    .line 11
    if-nez p1, :cond_1

    .line 12
    .line 13
    new-instance p1, Lfga;

    .line 14
    .line 15
    const/4 v0, 0x7

    .line 16
    invoke-direct {p1, p0, v0}, Lfga;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Lmyx;->q:Lomf;

    .line 20
    .line 21
    sget-object p1, Lmve;->h:Lomh;

    .line 22
    .line 23
    iget-object p0, p0, Lmyx;->q:Lomf;

    .line 24
    .line 25
    invoke-interface {p1, p0}, Lomh;->i(Lomf;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-direct {p0}, Lmyx;->B()V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0}, Lmwu;->e()V

    .line 33
    .line 34
    .line 35
    const/4 p1, 0x0

    .line 36
    iput-object p1, p0, Lmyx;->r:Lxaf;

    .line 37
    .line 38
    iget-object p1, p0, Lmyx;->p:Lqzm;

    .line 39
    .line 40
    const v0, 0x7f140a5b

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1, v0}, Lcgm;->v(I)V

    .line 44
    .line 45
    .line 46
    const v0, 0x7f140a43

    .line 47
    .line 48
    .line 49
    invoke-virtual {p1, v0}, Lcgm;->v(I)V

    .line 50
    .line 51
    .line 52
    const v0, 0x7f140a44

    .line 53
    .line 54
    .line 55
    invoke-virtual {p1, v0}, Lcgm;->v(I)V

    .line 56
    .line 57
    .line 58
    iget-object p0, p0, Lmyx;->s:Lacjv;

    .line 59
    .line 60
    invoke-virtual {p0}, Lacjv;->S()V

    .line 61
    .line 62
    .line 63
    :cond_1
    :goto_0
    return-void
.end method

.method public final r(I)I
    .locals 1

    .line 1
    iget-object v0, p0, Lmyx;->r:Lxaf;

    .line 2
    .line 3
    invoke-direct {p0, v0, p1}, Lmyx;->w(Lxaf;I)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final s(Ljava/util/List;)Lwyx;
    .locals 1

    .line 1
    iget-object v0, p0, Lmyx;->r:Lxaf;

    .line 2
    .line 3
    invoke-direct {p0, p1, v0}, Lmyx;->x(Ljava/util/List;Lxaf;)Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final u(Lxaf;)V
    .locals 5

    .line 1
    invoke-super {p0}, Lmwu;->n()Z

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmyx;->r:Lxaf;

    .line 5
    .line 6
    iget-object v0, p0, Lmyx;->p:Lqzm;

    .line 7
    .line 8
    const v1, 0x7f140a5b

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, v1, p1}, Lcgm;->u(ILjava/util/Set;)V

    .line 12
    .line 13
    .line 14
    sget-object p1, Lmyx;->o:Lxhg;

    .line 15
    .line 16
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    check-cast p1, Lxhd;

    .line 21
    .line 22
    const/16 v1, 0xeb

    .line 23
    .line 24
    const-string v2, "PersonalizeTopBarHandler.java"

    .line 25
    .line 26
    const-string v3, "com/google/android/libraries/inputmethod/accesspoint/impl/PersonalizeTopBarHandler"

    .line 27
    .line 28
    const-string v4, "onReductionTopBarBannerShown"

    .line 29
    .line 30
    invoke-interface {p1, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    check-cast p1, Lxhd;

    .line 35
    .line 36
    const-string v1, "persist the remained access points on banner shown"

    .line 37
    .line 38
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    invoke-static {v0}, Lmyx;->C(Lqzm;)V

    .line 42
    .line 43
    .line 44
    const p1, 0x7f140a42

    .line 45
    .line 46
    .line 47
    const/4 v1, 0x0

    .line 48
    invoke-virtual {v0, p1, v1}, Lcgm;->l(II)I

    .line 49
    .line 50
    .line 51
    move-result v2

    .line 52
    add-int/lit8 v2, v2, 0x1

    .line 53
    .line 54
    invoke-virtual {v0, p1, v2}, Lcgm;->r(II)V

    .line 55
    .line 56
    .line 57
    invoke-static {}, Lqht;->b()Lqhw;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    sget-object v0, Lmzm;->k:Lmzm;

    .line 62
    .line 63
    new-array v1, v1, [Ljava/lang/Object;

    .line 64
    .line 65
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    iget-object p0, p0, Lmyx;->s:Lacjv;

    .line 69
    .line 70
    invoke-virtual {p0}, Lacjv;->S()V

    .line 71
    .line 72
    .line 73
    return-void
.end method

.method public final v()V
    .locals 14

    .line 1
    sget-object v0, Lmyx;->o:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0xa2

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/accesspoint/impl/PersonalizeTopBarHandler"

    .line 12
    .line 13
    const-string v4, "personalizeTopBarOnAccessPointsShowing"

    .line 14
    .line 15
    const-string v5, "PersonalizeTopBarHandler.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "Enable to personalize top bar"

    .line 24
    .line 25
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lmyx;->p:Lqzm;

    .line 29
    .line 30
    invoke-static {v1}, Lmvk;->a(Lqzm;)Ljava/util/Map;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    new-instance v6, Ljava/util/HashSet;

    .line 35
    .line 36
    invoke-direct {v6}, Ljava/util/HashSet;-><init>()V

    .line 37
    .line 38
    .line 39
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 40
    .line 41
    .line 42
    move-result-object v7

    .line 43
    sget-object v8, Lmve;->i:Lomh;

    .line 44
    .line 45
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v8

    .line 49
    check-cast v8, Ljava/lang/Long;

    .line 50
    .line 51
    invoke-virtual {v8}, Ljava/lang/Long;->longValue()J

    .line 52
    .line 53
    .line 54
    move-result-wide v8

    .line 55
    invoke-static {v8, v9}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 56
    .line 57
    .line 58
    move-result-object v8

    .line 59
    invoke-direct {p0}, Lmyx;->z()Lxaf;

    .line 60
    .line 61
    .line 62
    move-result-object v9

    .line 63
    invoke-virtual {v9}, Lxaf;->k()Lxfo;

    .line 64
    .line 65
    .line 66
    move-result-object v9

    .line 67
    :goto_0
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 68
    .line 69
    .line 70
    move-result v10

    .line 71
    const-string v11, "calculateAccessPointsKeptOnBar"

    .line 72
    .line 73
    if-eqz v10, :cond_1

    .line 74
    .line 75
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v10

    .line 79
    check-cast v10, Ljava/lang/String;

    .line 80
    .line 81
    invoke-interface {v2, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v12

    .line 85
    check-cast v12, Ljava/util/ArrayDeque;

    .line 86
    .line 87
    if-eqz v12, :cond_0

    .line 88
    .line 89
    invoke-virtual {v12}, Ljava/util/ArrayDeque;->peekLast()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v12

    .line 93
    check-cast v12, Ljava/lang/Long;

    .line 94
    .line 95
    if-eqz v12, :cond_0

    .line 96
    .line 97
    invoke-virtual {v12}, Ljava/lang/Long;->longValue()J

    .line 98
    .line 99
    .line 100
    move-result-wide v12

    .line 101
    invoke-static {v12, v13}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 102
    .line 103
    .line 104
    move-result-object v12

    .line 105
    invoke-static {v12, v7}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 106
    .line 107
    .line 108
    move-result-object v12

    .line 109
    invoke-virtual {v12, v8}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 110
    .line 111
    .line 112
    move-result v12

    .line 113
    if-gez v12, :cond_0

    .line 114
    .line 115
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object v12

    .line 119
    check-cast v12, Lxhd;

    .line 120
    .line 121
    const/16 v13, 0xd5

    .line 122
    .line 123
    invoke-interface {v12, v3, v11, v13, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 124
    .line 125
    .line 126
    move-result-object v11

    .line 127
    check-cast v11, Lxhd;

    .line 128
    .line 129
    const-string v12, "Keep feature on bar %s"

    .line 130
    .line 131
    invoke-interface {v11, v12, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    invoke-interface {v6, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    :cond_0
    goto :goto_0

    .line 138
    :cond_1
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 139
    .line 140
    .line 141
    move-result-object v2

    .line 142
    check-cast v2, Lxhd;

    .line 143
    .line 144
    const/16 v7, 0xd9

    .line 145
    .line 146
    invoke-interface {v2, v3, v11, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 147
    .line 148
    .line 149
    move-result-object v2

    .line 150
    check-cast v2, Lxhd;

    .line 151
    .line 152
    const-string v7, "Clicked features in recent: %s"

    .line 153
    .line 154
    invoke-interface {v2, v7, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    invoke-interface {v6}, Ljava/util/Set;->size()I

    .line 158
    .line 159
    .line 160
    move-result v2

    .line 161
    const/4 v7, 0x5

    .line 162
    if-lt v2, v7, :cond_2

    .line 163
    .line 164
    const/4 v2, 0x0

    .line 165
    goto :goto_1

    .line 166
    :cond_2
    invoke-static {v6}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 167
    .line 168
    .line 169
    move-result-object v2

    .line 170
    :goto_1
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    check-cast v0, Lxhd;

    .line 175
    .line 176
    const/16 v6, 0xa4

    .line 177
    .line 178
    invoke-interface {v0, v3, v4, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    check-cast v0, Lxhd;

    .line 183
    .line 184
    const-string v3, "Access points kept on bar: %s"

    .line 185
    .line 186
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    if-eqz v2, :cond_5

    .line 190
    .line 191
    iget-object v0, p0, Lmyx;->r:Lxaf;

    .line 192
    .line 193
    invoke-virtual {v2, v0}, Lxaf;->equals(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    move-result v0

    .line 197
    if-nez v0, :cond_5

    .line 198
    .line 199
    const v0, 0x7f140a42

    .line 200
    .line 201
    .line 202
    const/4 v3, 0x0

    .line 203
    invoke-virtual {v1, v0, v3}, Lcgm;->l(II)I

    .line 204
    .line 205
    .line 206
    move-result v0

    .line 207
    int-to-long v3, v0

    .line 208
    sget-object v0, Lmve;->j:Lomh;

    .line 209
    .line 210
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    check-cast v0, Ljava/lang/Long;

    .line 215
    .line 216
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 217
    .line 218
    .line 219
    move-result-wide v5

    .line 220
    cmp-long v0, v3, v5

    .line 221
    .line 222
    const v3, 0x7f140a5b

    .line 223
    .line 224
    .line 225
    if-gez v0, :cond_4

    .line 226
    .line 227
    invoke-direct {p0}, Lmyx;->z()Lxaf;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    iget-object v4, p0, Lmyx;->s:Lacjv;

    .line 232
    .line 233
    invoke-virtual {v4}, Lacjv;->R()Lwyx;

    .line 234
    .line 235
    .line 236
    move-result-object v5

    .line 237
    invoke-direct {p0, v5, v2}, Lmyx;->x(Ljava/util/List;Lxaf;)Lwyx;

    .line 238
    .line 239
    .line 240
    move-result-object v5

    .line 241
    invoke-virtual {v4}, Lacjv;->Q()I

    .line 242
    .line 243
    .line 244
    move-result v4

    .line 245
    invoke-direct {p0, v2, v4}, Lmyx;->w(Lxaf;I)I

    .line 246
    .line 247
    .line 248
    move-result v4

    .line 249
    invoke-direct {p0, v5, v4}, Lmyx;->y(Ljava/util/List;I)Lxaf;

    .line 250
    .line 251
    .line 252
    move-result-object v4

    .line 253
    invoke-virtual {v0, v4}, Lxaf;->equals(Ljava/lang/Object;)Z

    .line 254
    .line 255
    .line 256
    move-result v0

    .line 257
    if-eqz v0, :cond_3

    .line 258
    .line 259
    iput-object v2, p0, Lmyx;->r:Lxaf;

    .line 260
    .line 261
    invoke-static {v1}, Lmyx;->C(Lqzm;)V

    .line 262
    .line 263
    .line 264
    invoke-virtual {v1, v3, v2}, Lcgm;->u(ILjava/util/Set;)V

    .line 265
    .line 266
    .line 267
    goto :goto_2

    .line 268
    :cond_3
    new-instance v0, Lmyv;

    .line 269
    .line 270
    new-instance v1, Llxj;

    .line 271
    .line 272
    const/16 v3, 0xf

    .line 273
    .line 274
    invoke-direct {v1, p0, v2, v3}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 275
    .line 276
    .line 277
    new-instance v2, Lmvn;

    .line 278
    .line 279
    invoke-direct {v2, p0, v3}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 280
    .line 281
    .line 282
    invoke-direct {v0, v1, v2}, Lmyv;-><init>(Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 283
    .line 284
    .line 285
    invoke-virtual {p0, v0}, Lmwu;->k(Lmws;)V

    .line 286
    .line 287
    .line 288
    goto :goto_2

    .line 289
    :cond_4
    iput-object v2, p0, Lmyx;->r:Lxaf;

    .line 290
    .line 291
    invoke-static {v1}, Lmyx;->C(Lqzm;)V

    .line 292
    .line 293
    .line 294
    invoke-virtual {v1, v3, v2}, Lcgm;->u(ILjava/util/Set;)V

    .line 295
    .line 296
    .line 297
    iget-object p0, p0, Lmyx;->s:Lacjv;

    .line 298
    .line 299
    invoke-virtual {p0}, Lacjv;->S()V

    .line 300
    .line 301
    .line 302
    goto :goto_2

    .line 303
    :cond_5
    invoke-static {v1}, Lmyx;->C(Lqzm;)V

    .line 304
    .line 305
    .line 306
    :goto_2
    return-void
.end method
