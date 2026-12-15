.class public final Lcdc;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Z

.field public final b:Ljava/util/List;

.field public c:Lcdb;

.field public final d:Ladjd;

.field public e:Lnok;

.field public final f:Llhc;

.field private final g:Z

.field private h:I

.field private i:Z

.field private final j:Llut;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 67
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Llhc;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Llhc;-><init>([S)V

    iput-object v0, p0, Lcdc;->f:Llhc;

    new-instance v0, Lmm;

    const/4 v1, 0x5

    invoke-direct {v0, p0, v1}, Lmm;-><init>(Ljava/lang/Object;I)V

    const/4 p0, 0x3

    .line 68
    invoke-static {p0, v0}, Lacsp;->Q(ILacxh;)Lacth;

    return-void
.end method

.method public constructor <init>(Lcdh;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Llhc;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Llhc;-><init>([S)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lcdc;->f:Llhc;

    .line 11
    .line 12
    new-instance v0, Lmm;

    .line 13
    .line 14
    const/4 v2, 0x5

    .line 15
    invoke-direct {v0, p0, v2}, Lmm;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    const/4 v2, 0x3

    .line 19
    invoke-static {v2, v0}, Lacsp;->Q(ILacxh;)Lacth;

    .line 20
    .line 21
    .line 22
    const/4 v0, 0x1

    .line 23
    iput-boolean v0, p0, Lcdc;->g:Z

    .line 24
    .line 25
    new-instance v0, Lnok;

    .line 26
    .line 27
    invoke-direct {v0, v1}, Lnok;-><init>([B)V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lcdc;->e:Lnok;

    .line 31
    .line 32
    new-instance v0, Llut;

    .line 33
    .line 34
    invoke-direct {v0, p1}, Llut;-><init>(Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    iput-object v0, p0, Lcdc;->j:Llut;

    .line 38
    .line 39
    new-instance p1, Ljava/util/ArrayList;

    .line 40
    .line 41
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 42
    .line 43
    .line 44
    iput-object p1, p0, Lcdc;->b:Ljava/util/List;

    .line 45
    .line 46
    sget-object p1, Lcdb;->b:Lcdb;

    .line 47
    .line 48
    iput-object p1, p0, Lcdc;->c:Lcdb;

    .line 49
    .line 50
    invoke-static {p1}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    iput-object p1, p0, Lcdc;->d:Ladjd;

    .line 55
    .line 56
    new-instance p1, Lacy;

    .line 57
    .line 58
    const/16 v0, 0xa

    .line 59
    .line 60
    invoke-direct {p1, p0, v0}, Lacy;-><init>(Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    invoke-static {v2, p1}, Lacsp;->Q(ILacxh;)Lacth;

    .line 64
    .line 65
    .line 66
    return-void
.end method

.method private final e(Lcdg;)Lcdb;
    .locals 2

    .line 1
    iget-object v0, p0, Lcdc;->e:Lnok;

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    const-string v1, "key"

    .line 6
    .line 7
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v0, v0, Lnok;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v0, Lbao;

    .line 13
    .line 14
    invoke-virtual {v0, p1}, Lbao;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    check-cast p1, Lccw;

    .line 19
    .line 20
    if-eqz p1, :cond_1

    .line 21
    .line 22
    iget-object p1, p1, Lccw;->c:Lccw;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    const/4 p1, 0x0

    .line 26
    :goto_0
    if-eqz p1, :cond_2

    .line 27
    .line 28
    iget-object p1, p1, Lccw;->a:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p1, Lyay;

    .line 31
    .line 32
    iget-object p1, p1, Lyay;->c:Ljava/lang/Object;

    .line 33
    .line 34
    if-nez p1, :cond_3

    .line 35
    .line 36
    :cond_2
    sget-object p1, Lcdb;->e:Lcdb;

    .line 37
    .line 38
    :cond_3
    iget-object v0, p0, Lcdc;->b:Ljava/util/List;

    .line 39
    .line 40
    invoke-static {v0}, Lzws;->aR(Ljava/util/List;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Lcdb;

    .line 45
    .line 46
    if-nez v0, :cond_4

    .line 47
    .line 48
    sget-object v0, Lcdb;->e:Lcdb;

    .line 49
    .line 50
    :cond_4
    iget-object p0, p0, Lcdc;->c:Lcdb;

    .line 51
    .line 52
    if-nez p0, :cond_5

    .line 53
    .line 54
    const-string v1, "a"

    .line 55
    .line 56
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    :cond_5
    if-nez p1, :cond_6

    .line 60
    .line 61
    const-string v1, "b"

    .line 62
    .line 63
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    :cond_6
    invoke-static {p1, v0}, Lzws;->L(Ljava/lang/Comparable;Ljava/lang/Comparable;)Ljava/lang/Comparable;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    invoke-static {p0, p1}, Lzws;->L(Ljava/lang/Comparable;Ljava/lang/Comparable;)Ljava/lang/Comparable;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    check-cast p0, Lcdb;

    .line 75
    .line 76
    return-object p0
.end method

.method private final f(Ljava/lang/String;)V
    .locals 1

    .line 1
    iget-boolean p0, p0, Lcdc;->g:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Log;->c()Log;

    .line 6
    .line 7
    .line 8
    invoke-static {}, La;->ak()Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    if-nez p0, :cond_0

    .line 13
    .line 14
    const-string p0, "Method "

    .line 15
    .line 16
    const-string v0, " must be called on the main thread"

    .line 17
    .line 18
    invoke-static {p1, p0, v0}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 23
    .line 24
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    throw p1

    .line 28
    :cond_0
    return-void
.end method

.method private final g(Lcdb;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lcdc;->c:Lcdb;

    .line 2
    .line 3
    if-eq v0, p1, :cond_3

    .line 4
    .line 5
    iget-object v0, p0, Lcdc;->j:Llut;

    .line 6
    .line 7
    invoke-virtual {v0}, Llut;->S()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lcdh;

    .line 12
    .line 13
    iget-object v1, p0, Lcdc;->c:Lcdb;

    .line 14
    .line 15
    sget-object v2, Lcdb;->b:Lcdb;

    .line 16
    .line 17
    if-ne v1, v2, :cond_0

    .line 18
    .line 19
    sget-object v2, Lcdb;->a:Lcdb;

    .line 20
    .line 21
    if-ne p1, v2, :cond_0

    .line 22
    .line 23
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 24
    .line 25
    sget-object v1, Lcdb;->c:Lcdb;

    .line 26
    .line 27
    new-instance v2, Ljava/lang/StringBuilder;

    .line 28
    .line 29
    const-string v3, "State must be at least \'"

    .line 30
    .line 31
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    const-string v1, "\' to be moved to \'"

    .line 38
    .line 39
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    const-string p1, "\' in component "

    .line 46
    .line 47
    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    throw p0

    .line 61
    :cond_0
    sget-object v2, Lcdb;->a:Lcdb;

    .line 62
    .line 63
    if-ne v1, v2, :cond_1

    .line 64
    .line 65
    if-eq v1, p1, :cond_1

    .line 66
    .line 67
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 68
    .line 69
    new-instance v1, Ljava/lang/StringBuilder;

    .line 70
    .line 71
    const-string v3, "State is \'"

    .line 72
    .line 73
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 77
    .line 78
    .line 79
    const-string v2, "\' and cannot be moved to `"

    .line 80
    .line 81
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 85
    .line 86
    .line 87
    const-string p1, "` in component "

    .line 88
    .line 89
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 93
    .line 94
    .line 95
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    throw p0

    .line 103
    :cond_1
    iput-object p1, p0, Lcdc;->c:Lcdb;

    .line 104
    .line 105
    iget-boolean p1, p0, Lcdc;->i:Z

    .line 106
    .line 107
    const/4 v0, 0x1

    .line 108
    if-nez p1, :cond_2

    .line 109
    .line 110
    iget p1, p0, Lcdc;->h:I

    .line 111
    .line 112
    if-nez p1, :cond_2

    .line 113
    .line 114
    iput-boolean v0, p0, Lcdc;->i:Z

    .line 115
    .line 116
    invoke-direct {p0}, Lcdc;->h()V

    .line 117
    .line 118
    .line 119
    const/4 p1, 0x0

    .line 120
    iput-boolean p1, p0, Lcdc;->i:Z

    .line 121
    .line 122
    iget-object p1, p0, Lcdc;->c:Lcdb;

    .line 123
    .line 124
    if-ne p1, v2, :cond_3

    .line 125
    .line 126
    new-instance p1, Lnok;

    .line 127
    .line 128
    const/4 v0, 0x0

    .line 129
    invoke-direct {p1, v0}, Lnok;-><init>([B)V

    .line 130
    .line 131
    .line 132
    iput-object p1, p0, Lcdc;->e:Lnok;

    .line 133
    .line 134
    goto :goto_0

    .line 135
    :cond_2
    iput-boolean v0, p0, Lcdc;->a:Z

    .line 136
    .line 137
    :cond_3
    :goto_0
    return-void
.end method

.method private final h()V
    .locals 5

    .line 1
    iget-object v0, p0, Lcdc;->j:Llut;

    .line 2
    .line 3
    invoke-virtual {v0}, Llut;->S()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_8

    .line 8
    .line 9
    check-cast v0, Lcdh;

    .line 10
    .line 11
    :goto_0
    iget-object v1, p0, Lcdc;->e:Lnok;

    .line 12
    .line 13
    iget-object v2, v1, Lnok;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v2, Lbao;

    .line 16
    .line 17
    iget v2, v2, Lbao;->e:I

    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    if-eqz v2, :cond_0

    .line 21
    .line 22
    invoke-virtual {v1}, Lnok;->c()Ljava/util/Map$Entry;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Lccw;

    .line 27
    .line 28
    iget-object v1, v1, Lccw;->a:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast v1, Lyay;

    .line 31
    .line 32
    iget-object v1, v1, Lyay;->c:Ljava/lang/Object;

    .line 33
    .line 34
    iget-object v2, p0, Lcdc;->e:Lnok;

    .line 35
    .line 36
    iget-object v4, v2, Lnok;->b:Ljava/lang/Object;

    .line 37
    .line 38
    if-eqz v4, :cond_7

    .line 39
    .line 40
    check-cast v4, Lccw;

    .line 41
    .line 42
    iget-object v4, v4, Lccw;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast v4, Lyay;

    .line 45
    .line 46
    iget-object v4, v4, Lyay;->c:Ljava/lang/Object;

    .line 47
    .line 48
    if-ne v1, v4, :cond_1

    .line 49
    .line 50
    iget-object v1, p0, Lcdc;->c:Lcdb;

    .line 51
    .line 52
    if-ne v1, v4, :cond_1

    .line 53
    .line 54
    :cond_0
    iput-boolean v3, p0, Lcdc;->a:Z

    .line 55
    .line 56
    iget-object v0, p0, Lcdc;->d:Ladjd;

    .line 57
    .line 58
    iget-object p0, p0, Lcdc;->c:Lcdb;

    .line 59
    .line 60
    invoke-virtual {v0, p0}, Ladjd;->e(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    return-void

    .line 64
    :cond_1
    iput-boolean v3, p0, Lcdc;->a:Z

    .line 65
    .line 66
    iget-object v1, p0, Lcdc;->c:Lcdb;

    .line 67
    .line 68
    invoke-virtual {v2}, Lnok;->c()Ljava/util/Map$Entry;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    check-cast v2, Lccw;

    .line 73
    .line 74
    iget-object v2, v2, Lccw;->a:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast v2, Lyay;

    .line 77
    .line 78
    iget-object v2, v2, Lyay;->c:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast v2, Ljava/lang/Enum;

    .line 81
    .line 82
    invoke-virtual {v1, v2}, Lcdb;->compareTo(Ljava/lang/Enum;)I

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    if-gez v1, :cond_3

    .line 87
    .line 88
    iget-object v1, p0, Lcdc;->e:Lnok;

    .line 89
    .line 90
    new-instance v2, Lpw;

    .line 91
    .line 92
    const/4 v3, 0x7

    .line 93
    invoke-direct {v2, p0, v0, v3}, Lpw;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 94
    .line 95
    .line 96
    iget-object v1, v1, Lnok;->b:Ljava/lang/Object;

    .line 97
    .line 98
    :goto_1
    if-eqz v1, :cond_3

    .line 99
    .line 100
    move-object v3, v1

    .line 101
    check-cast v3, Lccw;

    .line 102
    .line 103
    iget-boolean v4, v3, Lccw;->d:Z

    .line 104
    .line 105
    if-nez v4, :cond_2

    .line 106
    .line 107
    invoke-interface {v2, v1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    :cond_2
    iget-object v1, v3, Lccw;->c:Lccw;

    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_3
    iget-object v1, p0, Lcdc;->e:Lnok;

    .line 114
    .line 115
    iget-object v1, v1, Lnok;->b:Ljava/lang/Object;

    .line 116
    .line 117
    if-eqz v1, :cond_4

    .line 118
    .line 119
    check-cast v1, Lccw;

    .line 120
    .line 121
    iget-object v1, v1, Lccw;->a:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast v1, Lyay;

    .line 124
    .line 125
    iget-object v1, v1, Lyay;->c:Ljava/lang/Object;

    .line 126
    .line 127
    goto :goto_2

    .line 128
    :cond_4
    const/4 v1, 0x0

    .line 129
    :goto_2
    iget-boolean v2, p0, Lcdc;->a:Z

    .line 130
    .line 131
    if-nez v2, :cond_6

    .line 132
    .line 133
    if-eqz v1, :cond_6

    .line 134
    .line 135
    iget-object v2, p0, Lcdc;->c:Lcdb;

    .line 136
    .line 137
    check-cast v1, Ljava/lang/Enum;

    .line 138
    .line 139
    invoke-virtual {v2, v1}, Lcdb;->compareTo(Ljava/lang/Enum;)I

    .line 140
    .line 141
    .line 142
    move-result v1

    .line 143
    if-lez v1, :cond_6

    .line 144
    .line 145
    iget-object v1, p0, Lcdc;->e:Lnok;

    .line 146
    .line 147
    new-instance v2, Lpw;

    .line 148
    .line 149
    const/16 v3, 0x8

    .line 150
    .line 151
    invoke-direct {v2, p0, v0, v3}, Lpw;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 152
    .line 153
    .line 154
    iget-object v1, v1, Lnok;->c:Ljava/lang/Object;

    .line 155
    .line 156
    :goto_3
    if-eqz v1, :cond_6

    .line 157
    .line 158
    move-object v3, v1

    .line 159
    check-cast v3, Lccw;

    .line 160
    .line 161
    iget-boolean v4, v3, Lccw;->d:Z

    .line 162
    .line 163
    if-nez v4, :cond_5

    .line 164
    .line 165
    invoke-interface {v2, v1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    :cond_5
    iget-object v1, v3, Lccw;->b:Lccw;

    .line 169
    .line 170
    goto :goto_3

    .line 171
    :cond_6
    goto/16 :goto_0

    .line 172
    .line 173
    :cond_7
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 174
    .line 175
    const-string v0, "Collection is empty."

    .line 176
    .line 177
    invoke-direct {p0, v0}, Ljava/util/NoSuchElementException;-><init>(Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    throw p0

    .line 181
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 182
    .line 183
    const-string v0, "LifecycleOwner of this LifecycleRegistry is already garbage collected. It is too late to change lifecycle state."

    .line 184
    .line 185
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    throw p0
.end method


# virtual methods
.method public final a(Lcdg;)V
    .locals 6

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "observer"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-string v0, "addObserver"

    .line 9
    .line 10
    invoke-direct {p0, v0}, Lcdc;->f(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lcdc;->c:Lcdb;

    .line 14
    .line 15
    sget-object v1, Lcdb;->a:Lcdb;

    .line 16
    .line 17
    if-eq v0, v1, :cond_1

    .line 18
    .line 19
    sget-object v1, Lcdb;->b:Lcdb;

    .line 20
    .line 21
    :cond_1
    new-instance v0, Lyay;

    .line 22
    .line 23
    invoke-direct {v0, p1, v1}, Lyay;-><init>(Lcdg;Lcdb;)V

    .line 24
    .line 25
    .line 26
    iget-object v1, p0, Lcdc;->e:Lnok;

    .line 27
    .line 28
    if-nez p1, :cond_2

    .line 29
    .line 30
    const-string v2, "key"

    .line 31
    .line 32
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    :cond_2
    iget-object v2, v1, Lnok;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast v2, Lbao;

    .line 38
    .line 39
    invoke-virtual {v2, p1}, Lbao;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    check-cast v3, Lccw;

    .line 44
    .line 45
    if-eqz v3, :cond_3

    .line 46
    .line 47
    iget-object v1, v3, Lccw;->a:Ljava/lang/Object;

    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_3
    new-instance v3, Lccw;

    .line 51
    .line 52
    invoke-direct {v3, p1, v0}, Lccw;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v2, p1, v3}, Lbao;->f(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    iget-object v2, v1, Lnok;->b:Ljava/lang/Object;

    .line 59
    .line 60
    const/4 v4, 0x0

    .line 61
    if-nez v2, :cond_4

    .line 62
    .line 63
    iput-object v3, v1, Lnok;->c:Ljava/lang/Object;

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_4
    check-cast v2, Lccw;

    .line 67
    .line 68
    iput-object v3, v2, Lccw;->b:Lccw;

    .line 69
    .line 70
    iput-object v2, v3, Lccw;->c:Lccw;

    .line 71
    .line 72
    :goto_0
    iput-object v3, v1, Lnok;->b:Ljava/lang/Object;

    .line 73
    .line 74
    move-object v1, v4

    .line 75
    :goto_1
    if-nez v1, :cond_9

    .line 76
    .line 77
    iget-object v1, p0, Lcdc;->j:Llut;

    .line 78
    .line 79
    invoke-virtual {v1}, Llut;->S()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    check-cast v1, Lcdh;

    .line 84
    .line 85
    if-eqz v1, :cond_9

    .line 86
    .line 87
    iget v2, p0, Lcdc;->h:I

    .line 88
    .line 89
    const/4 v3, 0x1

    .line 90
    if-nez v2, :cond_5

    .line 91
    .line 92
    iget-boolean v2, p0, Lcdc;->i:Z

    .line 93
    .line 94
    if-nez v2, :cond_5

    .line 95
    .line 96
    const/4 v2, 0x0

    .line 97
    goto :goto_2

    .line 98
    :cond_5
    move v2, v3

    .line 99
    :goto_2
    invoke-direct {p0, p1}, Lcdc;->e(Lcdg;)Lcdb;

    .line 100
    .line 101
    .line 102
    move-result-object v4

    .line 103
    iget v5, p0, Lcdc;->h:I

    .line 104
    .line 105
    add-int/2addr v5, v3

    .line 106
    iput v5, p0, Lcdc;->h:I

    .line 107
    .line 108
    :goto_3
    iget-object v3, v0, Lyay;->c:Ljava/lang/Object;

    .line 109
    .line 110
    check-cast v3, Lcdb;

    .line 111
    .line 112
    invoke-virtual {v3, v4}, Lcdb;->compareTo(Ljava/lang/Enum;)I

    .line 113
    .line 114
    .line 115
    move-result v3

    .line 116
    if-gez v3, :cond_7

    .line 117
    .line 118
    iget-object v3, p0, Lcdc;->e:Lnok;

    .line 119
    .line 120
    invoke-virtual {v3, p1}, Lnok;->d(Ljava/lang/Object;)Z

    .line 121
    .line 122
    .line 123
    move-result v3

    .line 124
    if-eqz v3, :cond_7

    .line 125
    .line 126
    iget-object v3, p0, Lcdc;->b:Ljava/util/List;

    .line 127
    .line 128
    iget-object v4, v0, Lyay;->c:Ljava/lang/Object;

    .line 129
    .line 130
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 131
    .line 132
    .line 133
    sget-object v4, Lcda;->Companion:Lccz;

    .line 134
    .line 135
    iget-object v4, v0, Lyay;->c:Ljava/lang/Object;

    .line 136
    .line 137
    check-cast v4, Lcdb;

    .line 138
    .line 139
    invoke-static {v4}, Lccz;->f(Lcdb;)Lcda;

    .line 140
    .line 141
    .line 142
    move-result-object v4

    .line 143
    if-eqz v4, :cond_6

    .line 144
    .line 145
    invoke-virtual {v0, v1, v4}, Lyay;->a(Lcdh;Lcda;)V

    .line 146
    .line 147
    .line 148
    invoke-static {v3}, Lzws;->aG(Ljava/util/List;)V

    .line 149
    .line 150
    .line 151
    invoke-direct {p0, p1}, Lcdc;->e(Lcdg;)Lcdb;

    .line 152
    .line 153
    .line 154
    move-result-object v4

    .line 155
    goto :goto_3

    .line 156
    :cond_6
    iget-object p0, v0, Lyay;->c:Ljava/lang/Object;

    .line 157
    .line 158
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 166
    .line 167
    const-string v0, "no event up from "

    .line 168
    .line 169
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    throw p1

    .line 177
    :cond_7
    if-nez v2, :cond_8

    .line 178
    .line 179
    invoke-direct {p0}, Lcdc;->h()V

    .line 180
    .line 181
    .line 182
    :cond_8
    iget p1, p0, Lcdc;->h:I

    .line 183
    .line 184
    add-int/lit8 p1, p1, -0x1

    .line 185
    .line 186
    iput p1, p0, Lcdc;->h:I

    .line 187
    .line 188
    :cond_9
    return-void
.end method

.method public final b(Lcda;)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "event"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-string v0, "handleLifecycleEvent"

    .line 9
    .line 10
    invoke-direct {p0, v0}, Lcdc;->f(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lcdc;->j:Llut;

    .line 14
    .line 15
    invoke-virtual {v0}, Llut;->S()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lcdh;

    .line 20
    .line 21
    sget-object v0, Lcnk;->a:Lcnk;

    .line 22
    .line 23
    const-string v1, "androidx.lifecycle"

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Lcnk;->a(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sget-object v1, Lair;->a:Lair;

    .line 29
    .line 30
    :try_start_0
    invoke-virtual {p1}, Lcda;->a()Lcdb;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-direct {p0, p1}, Lcdc;->g(Lcdb;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    .line 36
    .line 37
    invoke-static {v1}, Laakf;->q(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    return-void

    .line 41
    :catchall_0
    move-exception p0

    .line 42
    :try_start_1
    invoke-static {v0, p0}, Lbqi;->k(Lcnk;Ljava/lang/Throwable;)V

    .line 43
    .line 44
    .line 45
    new-instance p0, Lactg;

    .line 46
    .line 47
    invoke-direct {p0}, Lactg;-><init>()V

    .line 48
    .line 49
    .line 50
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 51
    :catchall_1
    move-exception p0

    .line 52
    invoke-static {v1}, Laakf;->q(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    throw p0
.end method

.method public final c(Lcdg;)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "observer"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-string v0, "removeObserver"

    .line 9
    .line 10
    invoke-direct {p0, v0}, Lcdc;->f(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lcdc;->e:Lnok;

    .line 14
    .line 15
    if-nez p1, :cond_1

    .line 16
    .line 17
    const-string v0, "key"

    .line 18
    .line 19
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_1
    iget-object v0, p0, Lnok;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast v0, Lbao;

    .line 25
    .line 26
    invoke-virtual {v0, p1}, Lbao;->e(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    check-cast p1, Lccw;

    .line 31
    .line 32
    if-eqz p1, :cond_4

    .line 33
    .line 34
    iget-object v0, p1, Lccw;->c:Lccw;

    .line 35
    .line 36
    iget-object v1, p1, Lccw;->b:Lccw;

    .line 37
    .line 38
    if-nez v0, :cond_2

    .line 39
    .line 40
    iput-object v1, p0, Lnok;->c:Ljava/lang/Object;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_2
    iput-object v1, v0, Lccw;->b:Lccw;

    .line 44
    .line 45
    :goto_0
    iget-object v1, p1, Lccw;->b:Lccw;

    .line 46
    .line 47
    if-nez v1, :cond_3

    .line 48
    .line 49
    iput-object v0, p0, Lnok;->b:Ljava/lang/Object;

    .line 50
    .line 51
    goto :goto_1

    .line 52
    :cond_3
    iput-object v0, v1, Lccw;->c:Lccw;

    .line 53
    .line 54
    :goto_1
    const/4 p0, 0x1

    .line 55
    iput-boolean p0, p1, Lccw;->d:Z

    .line 56
    .line 57
    :cond_4
    return-void
.end method

.method public final d(Lcdb;)V
    .locals 1

    .line 1
    const-string v0, "setCurrentState"

    .line 2
    .line 3
    invoke-direct {p0, v0}, Lcdc;->f(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0, p1}, Lcdc;->g(Lcdb;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method
