.class final Lthg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field final synthetic a:I

.field final synthetic b:Lacyv;

.field final synthetic c:[B

.field final synthetic d:Ladhe;


# direct methods
.method public constructor <init>(ILacyv;[BLadhe;)V
    .locals 0

    .line 1
    iput p1, p0, Lthg;->a:I

    .line 2
    .line 3
    iput-object p2, p0, Lthg;->b:Lacyv;

    .line 4
    .line 5
    iput-object p3, p0, Lthg;->c:[B

    .line 6
    .line 7
    iput-object p4, p0, Lthg;->d:Ladhe;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, [B

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lthg;->b([BLacvx;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b([BLacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p2, Lthf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lthf;

    .line 7
    .line 8
    iget v1, v0, Lthf;->d:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lthf;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lthf;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lthf;-><init>(Lthg;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lthf;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lthf;->d:I

    .line 30
    .line 31
    const/4 v3, 0x0

    .line 32
    const/4 v4, 0x1

    .line 33
    if-eqz v2, :cond_2

    .line 34
    .line 35
    if-ne v2, v4, :cond_1

    .line 36
    .line 37
    iget p1, v0, Lthf;->a:I

    .line 38
    .line 39
    iget-object v2, v0, Lthf;->e:[B

    .line 40
    .line 41
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_2

    .line 45
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 46
    .line 47
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 48
    .line 49
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0

    .line 53
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    move p2, v3

    .line 57
    :goto_1
    array-length v2, p1

    .line 58
    if-ge p2, v2, :cond_4

    .line 59
    .line 60
    iget v5, p0, Lthg;->a:I

    .line 61
    .line 62
    iget-object v6, p0, Lthg;->b:Lacyv;

    .line 63
    .line 64
    iget v7, v6, Lacyv;->a:I

    .line 65
    .line 66
    sub-int v7, v5, v7

    .line 67
    .line 68
    iget-object v8, p0, Lthg;->c:[B

    .line 69
    .line 70
    sub-int/2addr v2, p2

    .line 71
    invoke-static {v2, v7}, Ljava/lang/Math;->min(II)I

    .line 72
    .line 73
    .line 74
    move-result v2

    .line 75
    add-int v7, p2, v2

    .line 76
    .line 77
    iget v9, v6, Lacyv;->a:I

    .line 78
    .line 79
    invoke-static {p1, v8, v9, p2, v7}, Lacsp;->x([B[BIII)V

    .line 80
    .line 81
    .line 82
    iget p2, v6, Lacyv;->a:I

    .line 83
    .line 84
    add-int/2addr p2, v2

    .line 85
    iput p2, v6, Lacyv;->a:I

    .line 86
    .line 87
    if-ne p2, v5, :cond_3

    .line 88
    .line 89
    iget-object p2, p0, Lthg;->d:Ladhe;

    .line 90
    .line 91
    array-length v2, v8

    .line 92
    invoke-static {v8, v2}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    const-string v5, "copyOf(...)"

    .line 97
    .line 98
    invoke-static {v2, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    iput-object p1, v0, Lthf;->e:[B

    .line 102
    .line 103
    iput v7, v0, Lthf;->a:I

    .line 104
    .line 105
    iput v4, v0, Lthf;->d:I

    .line 106
    .line 107
    invoke-interface {p2, v2, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object p2

    .line 111
    if-eq p2, v1, :cond_5

    .line 112
    .line 113
    move-object v2, p1

    .line 114
    move p1, v7

    .line 115
    :goto_2
    iget-object p2, p0, Lthg;->b:Lacyv;

    .line 116
    .line 117
    iput v3, p2, Lacyv;->a:I

    .line 118
    .line 119
    move p2, p1

    .line 120
    move-object p1, v2

    .line 121
    goto :goto_3

    .line 122
    :cond_3
    move p2, v7

    .line 123
    :goto_3
    goto :goto_1

    .line 124
    :cond_4
    sget-object v1, Lactx;->a:Lactx;

    .line 125
    .line 126
    :cond_5
    return-object v1
.end method
