.class public final Lnzd;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:I

.field final synthetic d:Lcdb;

.field final synthetic e:Lcdc;

.field final synthetic f:Lacxw;

.field private synthetic g:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcdb;Lcdc;Lacxw;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lnzd;->d:Lcdb;

    .line 2
    .line 3
    iput-object p2, p0, Lnzd;->e:Lcdc;

    .line 4
    .line 5
    iput-object p3, p0, Lnzd;->f:Lacxw;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lnzd;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lnzd;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lnzd;->c:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-object v1, p0, Lnzd;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iget-object v3, p0, Lnzd;->a:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object v0, p0, Lnzd;->g:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v0, Ladci;

    .line 15
    .line 16
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    .line 19
    goto/16 :goto_2

    .line 20
    .line 21
    :catchall_0
    move-exception v0

    .line 22
    move-object p1, v0

    .line 23
    goto/16 :goto_3

    .line 24
    .line 25
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    iget-object p1, p0, Lnzd;->g:Ljava/lang/Object;

    .line 29
    .line 30
    move-object v6, p1

    .line 31
    check-cast v6, Ladci;

    .line 32
    .line 33
    new-instance v5, Lacyx;

    .line 34
    .line 35
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 36
    .line 37
    .line 38
    new-instance v1, Lacyx;

    .line 39
    .line 40
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 41
    .line 42
    .line 43
    :try_start_1
    iget-object p1, p0, Lnzd;->d:Lcdb;

    .line 44
    .line 45
    iget-object v11, p0, Lnzd;->e:Lcdc;

    .line 46
    .line 47
    iget-object v10, p0, Lnzd;->f:Lacxw;

    .line 48
    .line 49
    iput-object v6, p0, Lnzd;->g:Ljava/lang/Object;

    .line 50
    .line 51
    iput-object v5, p0, Lnzd;->a:Ljava/lang/Object;

    .line 52
    .line 53
    iput-object v1, p0, Lnzd;->b:Ljava/lang/Object;

    .line 54
    .line 55
    const/4 v3, 0x1

    .line 56
    iput v3, p0, Lnzd;->c:I

    .line 57
    .line 58
    new-instance v8, Ladbs;

    .line 59
    .line 60
    invoke-static {p0}, Lzws;->D(Lacvx;)Lacvx;

    .line 61
    .line 62
    .line 63
    move-result-object v4

    .line 64
    invoke-direct {v8, v4, v3}, Ladbs;-><init>(Lacvx;I)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v8}, Ladbs;->A()V

    .line 68
    .line 69
    .line 70
    sget-object v4, Lcda;->Companion:Lccz;

    .line 71
    .line 72
    invoke-virtual {p1}, Lcdb;->ordinal()I

    .line 73
    .line 74
    .line 75
    move-result v4

    .line 76
    if-eqz v4, :cond_4

    .line 77
    .line 78
    if-eq v4, v3, :cond_4

    .line 79
    .line 80
    const/4 v3, 0x2

    .line 81
    if-eq v4, v3, :cond_3

    .line 82
    .line 83
    const/4 v3, 0x3

    .line 84
    if-eq v4, v3, :cond_2

    .line 85
    .line 86
    const/4 v3, 0x4

    .line 87
    if-ne v4, v3, :cond_1

    .line 88
    .line 89
    sget-object v3, Lcda;->ON_RESUME:Lcda;

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_1
    new-instance p1, Lacti;

    .line 93
    .line 94
    invoke-direct {p1}, Lacti;-><init>()V

    .line 95
    .line 96
    .line 97
    throw p1

    .line 98
    :cond_2
    sget-object v3, Lcda;->ON_START:Lcda;

    .line 99
    .line 100
    goto :goto_0

    .line 101
    :cond_3
    sget-object v3, Lcda;->ON_CREATE:Lcda;

    .line 102
    .line 103
    :goto_0
    move-object v4, v3

    .line 104
    goto :goto_1

    .line 105
    :cond_4
    move-object v4, v2

    .line 106
    :goto_1
    invoke-static {p1}, Lccz;->e(Lcdb;)Lcda;

    .line 107
    .line 108
    .line 109
    move-result-object v7

    .line 110
    new-instance v9, Ladno;

    .line 111
    .line 112
    invoke-direct {v9}, Ladno;-><init>()V

    .line 113
    .line 114
    .line 115
    new-instance v3, Lnzc;

    .line 116
    .line 117
    invoke-direct/range {v3 .. v10}, Lnzc;-><init>(Lcda;Lacyx;Ladci;Lcda;Ladbr;Ladno;Lacxw;)V

    .line 118
    .line 119
    .line 120
    iput-object v3, v1, Lacyx;->a:Ljava/lang/Object;

    .line 121
    .line 122
    iget-object p1, v1, Lacyx;->a:Ljava/lang/Object;

    .line 123
    .line 124
    const-string v3, "null cannot be cast to non-null type androidx.lifecycle.LifecycleEventObserver"

    .line 125
    .line 126
    invoke-static {p1, v3}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    check-cast p1, Lcdf;

    .line 130
    .line 131
    invoke-virtual {v11, p1}, Lcdc;->a(Lcdg;)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {v8}, Ladbs;->n()Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 138
    if-eq p1, v0, :cond_7

    .line 139
    .line 140
    move-object v3, v5

    .line 141
    :goto_2
    check-cast v3, Lacyx;

    .line 142
    .line 143
    iget-object p1, v3, Lacyx;->a:Ljava/lang/Object;

    .line 144
    .line 145
    check-cast p1, Ladds;

    .line 146
    .line 147
    if-eqz p1, :cond_5

    .line 148
    .line 149
    invoke-interface {p1, v2}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 150
    .line 151
    .line 152
    :cond_5
    check-cast v1, Lacyx;

    .line 153
    .line 154
    iget-object p1, v1, Lacyx;->a:Ljava/lang/Object;

    .line 155
    .line 156
    check-cast p1, Lcdf;

    .line 157
    .line 158
    if-eqz p1, :cond_6

    .line 159
    .line 160
    iget-object p0, p0, Lnzd;->e:Lcdc;

    .line 161
    .line 162
    invoke-virtual {p0, p1}, Lcdc;->c(Lcdg;)V

    .line 163
    .line 164
    .line 165
    :cond_6
    sget-object v0, Lactx;->a:Lactx;

    .line 166
    .line 167
    :cond_7
    return-object v0

    .line 168
    :catchall_1
    move-exception v0

    .line 169
    move-object p1, v0

    .line 170
    move-object v3, v5

    .line 171
    :goto_3
    check-cast v3, Lacyx;

    .line 172
    .line 173
    iget-object v0, v3, Lacyx;->a:Ljava/lang/Object;

    .line 174
    .line 175
    check-cast v0, Ladds;

    .line 176
    .line 177
    if-eqz v0, :cond_8

    .line 178
    .line 179
    invoke-interface {v0, v2}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 180
    .line 181
    .line 182
    :cond_8
    check-cast v1, Lacyx;

    .line 183
    .line 184
    iget-object v0, v1, Lacyx;->a:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast v0, Lcdf;

    .line 187
    .line 188
    if-eqz v0, :cond_9

    .line 189
    .line 190
    iget-object p0, p0, Lnzd;->e:Lcdc;

    .line 191
    .line 192
    invoke-virtual {p0, v0}, Lcdc;->c(Lcdg;)V

    .line 193
    .line 194
    .line 195
    :cond_9
    throw p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Lnzd;

    .line 2
    .line 3
    iget-object v1, p0, Lnzd;->d:Lcdb;

    .line 4
    .line 5
    iget-object v2, p0, Lnzd;->e:Lcdc;

    .line 6
    .line 7
    iget-object p0, p0, Lnzd;->f:Lacxw;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p2}, Lnzd;-><init>(Lcdb;Lcdc;Lacxw;Lacvx;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, v0, Lnzd;->g:Ljava/lang/Object;

    .line 13
    .line 14
    return-object v0
.end method
