.class public final Lgkp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgjm;


# instance fields
.field private final a:Lactd;


# direct methods
.method public constructor <init>(Lactd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgkp;->a:Lactd;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Landroid/view/inputmethod/EditorInfo;Lwyx;ILgju;)Lgjl;
    .locals 9

    .line 1
    iget-object p0, p0, Lgkp;->a:Lactd;

    .line 2
    .line 3
    check-cast p0, Lqzt;

    .line 4
    .line 5
    invoke-virtual {p0}, Lqzt;->a()Lqzm;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {p0}, Lpjh;->K(Lqzm;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    const/4 p1, 0x0

    .line 14
    if-eqz p0, :cond_7

    .line 15
    .line 16
    new-instance p0, Lgko;

    .line 17
    .line 18
    const/4 p4, 0x0

    .line 19
    invoke-direct {p0, p4}, Lgko;-><init>(I)V

    .line 20
    .line 21
    .line 22
    invoke-static {p2, p0}, Lwcs;->aF(Ljava/lang/Iterable;Lwrm;)Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    new-instance v0, Lgko;

    .line 27
    .line 28
    const/4 v1, 0x2

    .line 29
    invoke-direct {v0, v1}, Lgko;-><init>(I)V

    .line 30
    .line 31
    .line 32
    invoke-static {p2, v0}, Lwcs;->aF(Ljava/lang/Iterable;Lwrm;)Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz p0, :cond_0

    .line 37
    .line 38
    sget-object v1, Lgjf;->n:Lomh;

    .line 39
    .line 40
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    check-cast v1, Ljava/lang/Long;

    .line 45
    .line 46
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 47
    .line 48
    .line 49
    move-result-wide v1

    .line 50
    goto :goto_0

    .line 51
    :cond_0
    const-wide/16 v1, 0x2

    .line 52
    .line 53
    :goto_0
    sget-object v3, Lgjf;->l:Lomh;

    .line 54
    .line 55
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    check-cast v3, Ljava/lang/Boolean;

    .line 60
    .line 61
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 66
    .line 67
    .line 68
    move-result v4

    .line 69
    move-object v5, p1

    .line 70
    :goto_1
    if-ge p4, v4, :cond_6

    .line 71
    .line 72
    invoke-interface {p2, p4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v6

    .line 76
    check-cast v6, Lzeg;

    .line 77
    .line 78
    iget v7, v6, Lzeg;->d:I

    .line 79
    .line 80
    invoke-static {v7}, Lzdq;->b(I)Lzdq;

    .line 81
    .line 82
    .line 83
    move-result-object v7

    .line 84
    if-nez v7, :cond_1

    .line 85
    .line 86
    sget-object v7, Lzdq;->a:Lzdq;

    .line 87
    .line 88
    :cond_1
    invoke-virtual {v7}, Lzdq;->ordinal()I

    .line 89
    .line 90
    .line 91
    move-result v7

    .line 92
    const/4 v8, 0x3

    .line 93
    if-eq v7, v8, :cond_3

    .line 94
    .line 95
    const/16 v8, 0x12

    .line 96
    .line 97
    if-ne v7, v8, :cond_5

    .line 98
    .line 99
    if-eqz v3, :cond_5

    .line 100
    .line 101
    if-eqz v5, :cond_2

    .line 102
    .line 103
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 104
    .line 105
    .line 106
    move-result v7

    .line 107
    if-eqz v7, :cond_5

    .line 108
    .line 109
    :cond_2
    invoke-static {}, Lgkn;->g()Lnri;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    invoke-virtual {p1, v6}, Lnri;->g(Lzeg;)V

    .line 114
    .line 115
    .line 116
    invoke-static {v6}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 117
    .line 118
    .line 119
    move-result-object p2

    .line 120
    invoke-virtual {p1, p2}, Lnri;->h(Lwyx;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {p1, p0}, Lnri;->i(Z)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {p1, v0}, Lnri;->j(Z)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {p1}, Lnri;->e()Lgkn;

    .line 130
    .line 131
    .line 132
    move-result-object p1

    .line 133
    goto :goto_2

    .line 134
    :cond_3
    if-nez v5, :cond_4

    .line 135
    .line 136
    new-instance v5, Ljava/util/ArrayList;

    .line 137
    .line 138
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 139
    .line 140
    .line 141
    :cond_4
    invoke-interface {v5, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 142
    .line 143
    .line 144
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 145
    .line 146
    .line 147
    move-result v6

    .line 148
    int-to-long v6, v6

    .line 149
    cmp-long v6, v6, v1

    .line 150
    .line 151
    if-ltz v6, :cond_5

    .line 152
    .line 153
    invoke-static {v5, p0, v0, p3}, Lgkn;->e(Ljava/lang/Iterable;ZZI)Lgkn;

    .line 154
    .line 155
    .line 156
    move-result-object p1

    .line 157
    goto :goto_2

    .line 158
    :cond_5
    add-int/lit8 p4, p4, 0x1

    .line 159
    .line 160
    goto :goto_1

    .line 161
    :cond_6
    if-eqz v5, :cond_7

    .line 162
    .line 163
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 164
    .line 165
    .line 166
    move-result p2

    .line 167
    if-nez p2, :cond_7

    .line 168
    .line 169
    invoke-static {v5, p0, v0, p3}, Lgkn;->e(Ljava/lang/Iterable;ZZI)Lgkn;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    :cond_7
    :goto_2
    return-object p1
.end method

.method public final close()V
    .locals 0

    .line 1
    return-void
.end method
