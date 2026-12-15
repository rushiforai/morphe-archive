.class public final Ljco;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxx;


# instance fields
.field a:I

.field synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljcp;

.field private synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljcp;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ljco;->c:Ljcp;

    .line 2
    .line 3
    const/4 p1, 0x3

    .line 4
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    check-cast p1, Ladhe;

    .line 2
    .line 3
    check-cast p2, Ljcj;

    .line 4
    .line 5
    check-cast p3, Lacvx;

    .line 6
    .line 7
    new-instance v0, Ljco;

    .line 8
    .line 9
    iget-object p0, p0, Ljco;->c:Ljcp;

    .line 10
    .line 11
    invoke-direct {v0, p0, p3}, Ljco;-><init>(Ljcp;Lacvx;)V

    .line 12
    .line 13
    .line 14
    iput-object p1, v0, Ljco;->d:Ljava/lang/Object;

    .line 15
    .line 16
    iput-object p2, v0, Ljco;->b:Ljava/lang/Object;

    .line 17
    .line 18
    sget-object p0, Lactx;->a:Lactx;

    .line 19
    .line 20
    invoke-virtual {v0, p0}, Ljco;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Ljco;->a:I

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    const/4 v3, 0x2

    .line 7
    const/4 v4, 0x1

    .line 8
    const/4 v5, 0x0

    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    if-eq v1, v4, :cond_0

    .line 12
    .line 13
    if-eq v1, v3, :cond_0

    .line 14
    .line 15
    if-ne v1, v2, :cond_0

    .line 16
    .line 17
    iget-object v1, p0, Ljco;->b:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object v2, p0, Ljco;->d:Ljava/lang/Object;

    .line 20
    .line 21
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    goto/16 :goto_0

    .line 25
    .line 26
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    goto/16 :goto_1

    .line 30
    .line 31
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    iget-object p1, p0, Ljco;->d:Ljava/lang/Object;

    .line 35
    .line 36
    iget-object v1, p0, Ljco;->b:Ljava/lang/Object;

    .line 37
    .line 38
    sget-object v6, Ljcp;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v6

    .line 44
    const/16 v7, 0x81

    .line 45
    .line 46
    const-string v8, "MythweaverClientDataSource.kt"

    .line 47
    .line 48
    const-string v9, "com/google/android/apps/inputmethod/libs/search/customsticker/data/repository/MythweaverClientDataSource"

    .line 49
    .line 50
    const-string v10, "stickers$<anonymous>"

    .line 51
    .line 52
    invoke-interface {v6, v9, v10, v7, v8}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object v6

    .line 56
    check-cast v6, Lxhd;

    .line 57
    .line 58
    const-string v7, "processing fetch sticker request"

    .line 59
    .line 60
    invoke-interface {v6, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    if-eqz v1, :cond_6

    .line 64
    .line 65
    instance-of v6, v1, Ljcg;

    .line 66
    .line 67
    if-eqz v6, :cond_2

    .line 68
    .line 69
    sget-object v1, Ljby;->a:Ljby;

    .line 70
    .line 71
    iput-object v5, p0, Ljco;->d:Ljava/lang/Object;

    .line 72
    .line 73
    iput v4, p0, Ljco;->a:I

    .line 74
    .line 75
    invoke-interface {p1, v1, p0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    if-ne p0, v0, :cond_4

    .line 80
    .line 81
    goto :goto_2

    .line 82
    :cond_2
    instance-of v6, v1, Ljch;

    .line 83
    .line 84
    if-eqz v6, :cond_3

    .line 85
    .line 86
    iget-object v1, p0, Ljco;->c:Ljcp;

    .line 87
    .line 88
    sget-object v2, Lgyq;->f:Lgyq;

    .line 89
    .line 90
    new-instance v6, Ljava/lang/Integer;

    .line 91
    .line 92
    const/4 v7, 0x7

    .line 93
    invoke-direct {v6, v7}, Ljava/lang/Integer;-><init>(I)V

    .line 94
    .line 95
    .line 96
    new-array v7, v4, [Ljava/lang/Object;

    .line 97
    .line 98
    const/4 v8, 0x0

    .line 99
    aput-object v6, v7, v8

    .line 100
    .line 101
    iget-object v1, v1, Ljcp;->f:Lqhw;

    .line 102
    .line 103
    invoke-interface {v1, v2, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    new-instance v1, Ljbx;

    .line 107
    .line 108
    invoke-direct {v1, v4, v5}, Ljbx;-><init>(ILjava/lang/Throwable;)V

    .line 109
    .line 110
    .line 111
    iput-object v5, p0, Ljco;->d:Ljava/lang/Object;

    .line 112
    .line 113
    iput v3, p0, Ljco;->a:I

    .line 114
    .line 115
    invoke-interface {p1, v1, p0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    if-ne p0, v0, :cond_4

    .line 120
    .line 121
    goto :goto_2

    .line 122
    :cond_3
    instance-of v3, v1, Ljci;

    .line 123
    .line 124
    if-eqz v3, :cond_6

    .line 125
    .line 126
    sget-object v3, Ljby;->a:Ljby;

    .line 127
    .line 128
    iput-object p1, p0, Ljco;->d:Ljava/lang/Object;

    .line 129
    .line 130
    iput-object v1, p0, Ljco;->b:Ljava/lang/Object;

    .line 131
    .line 132
    iput v2, p0, Ljco;->a:I

    .line 133
    .line 134
    invoke-interface {p1, v3, p0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object v2

    .line 138
    if-eq v2, v0, :cond_5

    .line 139
    .line 140
    move-object v2, p1

    .line 141
    :goto_0
    iget-object p1, p0, Ljco;->c:Ljcp;

    .line 142
    .line 143
    check-cast v1, Ljci;

    .line 144
    .line 145
    iget-object v1, v1, Ljci;->a:Lkxb;

    .line 146
    .line 147
    new-instance v3, Ljcl;

    .line 148
    .line 149
    invoke-direct {v3, v1, p1, v5}, Ljcl;-><init>(Lkxb;Ljcp;Lacvx;)V

    .line 150
    .line 151
    .line 152
    new-instance p1, Ladgv;

    .line 153
    .line 154
    invoke-direct {p1, v3}, Ladgv;-><init>(Lacxw;)V

    .line 155
    .line 156
    .line 157
    iput-object v5, p0, Ljco;->d:Ljava/lang/Object;

    .line 158
    .line 159
    iput-object v5, p0, Ljco;->b:Ljava/lang/Object;

    .line 160
    .line 161
    const/4 v1, 0x4

    .line 162
    iput v1, p0, Ljco;->a:I

    .line 163
    .line 164
    invoke-static {v2, p1, p0}, Laegz;->B(Ladhe;Ladhd;Lacvx;)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    if-eq p0, v0, :cond_5

    .line 169
    .line 170
    :cond_4
    :goto_1
    sget-object v0, Lactx;->a:Lactx;

    .line 171
    .line 172
    :cond_5
    :goto_2
    return-object v0

    .line 173
    :cond_6
    new-instance p0, Lacti;

    .line 174
    .line 175
    invoke-direct {p0}, Lacti;-><init>()V

    .line 176
    .line 177
    .line 178
    throw p0
.end method
