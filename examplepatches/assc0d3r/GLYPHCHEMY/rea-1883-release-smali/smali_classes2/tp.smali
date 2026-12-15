.class public final Ltp;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Lbdi;

.field final synthetic d:Luj;

.field final synthetic e:I

.field final synthetic f:I


# direct methods
.method public constructor <init>(Lbdi;Lacvx;Luj;III)V
    .locals 0

    .line 1
    iput p6, p0, Ltp;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ltp;->c:Lbdi;

    .line 4
    .line 5
    iput-object p3, p0, Ltp;->d:Luj;

    .line 6
    .line 7
    iput p4, p0, Ltp;->e:I

    .line 8
    .line 9
    iput p5, p0, Ltp;->f:I

    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Lbdi;Lacvx;Luj;III[B)V
    .locals 0

    .line 16
    iput p6, p0, Ltp;->$cid:I

    iput-object p1, p0, Ltp;->c:Lbdi;

    iput-object p3, p0, Ltp;->d:Luj;

    iput p4, p0, Ltp;->e:I

    iput p5, p0, Ltp;->f:I

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Ltp;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ladci;

    .line 6
    .line 7
    check-cast p2, Lacvx;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    check-cast p0, Ltp;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Ltp;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Ladci;

    .line 23
    .line 24
    check-cast p2, Lacvx;

    .line 25
    .line 26
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    check-cast p0, Ltp;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Ltp;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Ltp;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x2

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    sget-object v0, Lacwf;->a:Lacwf;

    .line 9
    .line 10
    iget v4, p0, Ltp;->b:I

    .line 11
    .line 12
    if-eqz v4, :cond_0

    .line 13
    .line 14
    iget-object v5, p0, Ltp;->a:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    if-ne v4, v3, :cond_1

    .line 20
    .line 21
    move-object v13, p0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    iget-object v5, p0, Ltp;->c:Lbdi;

    .line 27
    .line 28
    iget-object v6, p0, Ltp;->d:Luj;

    .line 29
    .line 30
    sget-object p1, Ltk;->c:Ltk;

    .line 31
    .line 32
    invoke-static {p1}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 33
    .line 34
    .line 35
    move-result-object v7

    .line 36
    iget v8, p0, Ltp;->e:I

    .line 37
    .line 38
    iget v9, p0, Ltp;->f:I

    .line 39
    .line 40
    iput-object v5, p0, Ltp;->a:Ljava/lang/Object;

    .line 41
    .line 42
    iput v3, p0, Ltp;->b:I

    .line 43
    .line 44
    const/4 v11, 0x0

    .line 45
    const/4 v12, 0x0

    .line 46
    const/4 v10, 0x1

    .line 47
    move-object v13, p0

    .line 48
    invoke-virtual/range {v6 .. v13}, Luj;->h(Ljava/util/List;IIILtj;ZLacvx;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    if-eq p1, v0, :cond_5

    .line 53
    .line 54
    :goto_0
    check-cast p1, Ljava/util/Collection;

    .line 55
    .line 56
    iput-object v5, v13, Ltp;->a:Ljava/lang/Object;

    .line 57
    .line 58
    iput v2, v13, Ltp;->b:I

    .line 59
    .line 60
    invoke-static {p1, v13}, Lzyt;->e(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    if-eq p0, v0, :cond_5

    .line 65
    .line 66
    :cond_1
    check-cast v5, Lbdi;

    .line 67
    .line 68
    invoke-virtual {v5, v1}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    sget-object v0, Lactx;->a:Lactx;

    .line 72
    .line 73
    goto :goto_2

    .line 74
    :cond_2
    move-object v13, p0

    .line 75
    sget-object v0, Lacwf;->a:Lacwf;

    .line 76
    .line 77
    iget p0, v13, Ltp;->b:I

    .line 78
    .line 79
    if-eqz p0, :cond_3

    .line 80
    .line 81
    iget-object v4, v13, Ltp;->a:Ljava/lang/Object;

    .line 82
    .line 83
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    if-eq p0, v3, :cond_4

    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    iget-object v4, v13, Ltp;->c:Lbdi;

    .line 93
    .line 94
    iget-object v6, v13, Ltp;->d:Luj;

    .line 95
    .line 96
    sget-object p0, Ltk;->a:Ltk;

    .line 97
    .line 98
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 99
    .line 100
    .line 101
    move-result-object v7

    .line 102
    iget v8, v13, Ltp;->e:I

    .line 103
    .line 104
    iget v9, v13, Ltp;->f:I

    .line 105
    .line 106
    iput-object v4, v13, Ltp;->a:Ljava/lang/Object;

    .line 107
    .line 108
    iput v3, v13, Ltp;->b:I

    .line 109
    .line 110
    const/4 v11, 0x0

    .line 111
    const/4 v12, 0x0

    .line 112
    const/4 v10, 0x1

    .line 113
    invoke-virtual/range {v6 .. v13}, Luj;->h(Ljava/util/List;IIILtj;ZLacvx;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    if-eq p1, v0, :cond_5

    .line 118
    .line 119
    :cond_4
    check-cast p1, Ljava/util/Collection;

    .line 120
    .line 121
    iput-object v4, v13, Ltp;->a:Ljava/lang/Object;

    .line 122
    .line 123
    iput v2, v13, Ltp;->b:I

    .line 124
    .line 125
    invoke-static {p1, v13}, Lzyt;->e(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    if-eq p0, v0, :cond_5

    .line 130
    .line 131
    :goto_1
    check-cast v4, Lbdi;

    .line 132
    .line 133
    invoke-virtual {v4, v1}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    sget-object v0, Lactx;->a:Lactx;

    .line 137
    .line 138
    :cond_5
    :goto_2
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 8

    .line 1
    iget p1, p0, Ltp;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    new-instance v0, Ltp;

    .line 6
    .line 7
    iget-object v1, p0, Ltp;->c:Lbdi;

    .line 8
    .line 9
    iget-object v3, p0, Ltp;->d:Luj;

    .line 10
    .line 11
    iget v4, p0, Ltp;->e:I

    .line 12
    .line 13
    iget v5, p0, Ltp;->f:I

    .line 14
    .line 15
    const/4 v6, 0x1

    .line 16
    const/4 v7, 0x0

    .line 17
    move-object v2, p2

    .line 18
    invoke-direct/range {v0 .. v7}, Ltp;-><init>(Lbdi;Lacvx;Luj;III[B)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move-object v2, p2

    .line 23
    new-instance v0, Ltp;

    .line 24
    .line 25
    iget-object v1, p0, Ltp;->c:Lbdi;

    .line 26
    .line 27
    iget-object v3, p0, Ltp;->d:Luj;

    .line 28
    .line 29
    iget v4, p0, Ltp;->e:I

    .line 30
    .line 31
    iget v5, p0, Ltp;->f:I

    .line 32
    .line 33
    const/4 v6, 0x0

    .line 34
    invoke-direct/range {v0 .. v6}, Ltp;-><init>(Lbdi;Lacvx;Luj;III)V

    .line 35
    .line 36
    .line 37
    :goto_0
    return-object v0
.end method
