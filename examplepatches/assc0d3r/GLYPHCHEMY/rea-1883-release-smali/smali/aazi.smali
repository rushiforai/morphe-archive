.class final Laazi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static volatile a:I = 0x64


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public static bridge synthetic b(Ljava/lang/Object;ILaawg;)V
    .locals 0

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    check-cast p0, Laazj;

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    invoke-virtual {p0, p1, p2}, Laazj;->e(ILjava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public static bridge synthetic c(Ljava/lang/Object;IJ)V
    .locals 0

    .line 1
    check-cast p0, Laazj;

    .line 2
    .line 3
    shl-int/lit8 p1, p1, 0x3

    .line 4
    .line 5
    invoke-static {p2, p3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    invoke-virtual {p0, p1, p2}, Laazj;->e(ILjava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public static d(Ljava/lang/Object;)Laazj;
    .locals 0

    .line 1
    check-cast p0, Laaxe;

    .line 2
    .line 3
    iget-object p0, p0, Laaxe;->cR:Laazj;

    .line 4
    .line 5
    return-object p0
.end method

.method public static e(Laazj;Laazj;)Laazj;
    .locals 6

    .line 1
    sget-object v0, Laazj;->a:Laazj;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Laazj;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_1

    .line 8
    .line 9
    invoke-virtual {v0, p0}, Laazj;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x0

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    invoke-virtual {p1, v0}, Laazj;->equals(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-nez v0, :cond_1

    .line 21
    .line 22
    invoke-virtual {p0}, Laazj;->b()V

    .line 23
    .line 24
    .line 25
    iget v0, p0, Laazj;->b:I

    .line 26
    .line 27
    iget v1, p1, Laazj;->b:I

    .line 28
    .line 29
    add-int/2addr v0, v1

    .line 30
    invoke-virtual {p0, v0}, Laazj;->c(I)V

    .line 31
    .line 32
    .line 33
    iget-object v1, p1, Laazj;->c:[I

    .line 34
    .line 35
    iget-object v3, p0, Laazj;->c:[I

    .line 36
    .line 37
    iget v4, p0, Laazj;->b:I

    .line 38
    .line 39
    iget v5, p1, Laazj;->b:I

    .line 40
    .line 41
    invoke-static {v1, v2, v3, v4, v5}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 42
    .line 43
    .line 44
    iget-object v1, p1, Laazj;->d:[Ljava/lang/Object;

    .line 45
    .line 46
    iget-object v3, p0, Laazj;->d:[Ljava/lang/Object;

    .line 47
    .line 48
    iget v4, p0, Laazj;->b:I

    .line 49
    .line 50
    iget p1, p1, Laazj;->b:I

    .line 51
    .line 52
    invoke-static {v1, v2, v3, v4, p1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 53
    .line 54
    .line 55
    iput v0, p0, Laazj;->b:I

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_0
    iget v0, p0, Laazj;->b:I

    .line 59
    .line 60
    iget v1, p1, Laazj;->b:I

    .line 61
    .line 62
    add-int/2addr v0, v1

    .line 63
    iget-object v1, p0, Laazj;->c:[I

    .line 64
    .line 65
    invoke-static {v1, v0}, Ljava/util/Arrays;->copyOf([II)[I

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    iget-object v3, p1, Laazj;->c:[I

    .line 70
    .line 71
    iget v4, p0, Laazj;->b:I

    .line 72
    .line 73
    iget v5, p1, Laazj;->b:I

    .line 74
    .line 75
    invoke-static {v3, v2, v1, v4, v5}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 76
    .line 77
    .line 78
    iget-object v3, p0, Laazj;->d:[Ljava/lang/Object;

    .line 79
    .line 80
    invoke-static {v3, v0}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    iget-object v4, p1, Laazj;->d:[Ljava/lang/Object;

    .line 85
    .line 86
    iget p0, p0, Laazj;->b:I

    .line 87
    .line 88
    iget p1, p1, Laazj;->b:I

    .line 89
    .line 90
    invoke-static {v4, v2, v3, p0, p1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 91
    .line 92
    .line 93
    new-instance p0, Laazj;

    .line 94
    .line 95
    const/4 p1, 0x1

    .line 96
    invoke-direct {p0, v0, v1, v3, p1}, Laazj;-><init>(I[I[Ljava/lang/Object;Z)V

    .line 97
    .line 98
    .line 99
    :cond_1
    :goto_0
    return-object p0
.end method

.method public static f(Ljava/lang/Object;Laazj;)V
    .locals 0

    .line 1
    check-cast p0, Laaxe;

    .line 2
    .line 3
    iput-object p1, p0, Laaxe;->cR:Laazj;

    .line 4
    .line 5
    return-void
.end method

.method public static final g(Ljava/lang/Object;)Laazj;
    .locals 2

    .line 1
    invoke-static {p0}, Laazi;->d(Ljava/lang/Object;)Laazj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Laazj;->a:Laazj;

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    new-instance v0, Laazj;

    .line 10
    .line 11
    invoke-direct {v0}, Laazj;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-static {p0, v0}, Laazi;->f(Ljava/lang/Object;Laazj;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-object v0
.end method

.method public static final h(Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-static {p0}, Laazi;->d(Ljava/lang/Object;)Laazj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Laazj;->d()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public static final synthetic i(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 0

    .line 1
    check-cast p1, Laazj;

    .line 2
    .line 3
    invoke-static {p0, p1}, Laazi;->f(Ljava/lang/Object;Laazj;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method final a(Ljava/lang/Object;Laawk;I)Z
    .locals 7

    .line 1
    iget v0, p2, Laawk;->b:I

    .line 2
    .line 3
    ushr-int/lit8 v1, v0, 0x3

    .line 4
    .line 5
    and-int/lit8 v0, v0, 0x7

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eqz v0, :cond_9

    .line 9
    .line 10
    const/4 v3, 0x3

    .line 11
    if-eq v0, v2, :cond_8

    .line 12
    .line 13
    const/4 v4, 0x2

    .line 14
    if-eq v0, v4, :cond_7

    .line 15
    .line 16
    const-string v4, "Protocol message end-group tag did not match expected tag."

    .line 17
    .line 18
    if-eq v0, v3, :cond_3

    .line 19
    .line 20
    const/4 p0, 0x4

    .line 21
    if-eq v0, p0, :cond_1

    .line 22
    .line 23
    const/4 p0, 0x5

    .line 24
    if-ne v0, p0, :cond_0

    .line 25
    .line 26
    shl-int/2addr v1, v3

    .line 27
    invoke-virtual {p2}, Laawk;->e()I

    .line 28
    .line 29
    .line 30
    move-result p2

    .line 31
    check-cast p1, Laazj;

    .line 32
    .line 33
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    or-int/2addr v1, p0

    .line 38
    invoke-virtual {p1, v1, p2}, Laazj;->e(ILjava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_0
    new-instance p0, Laaxz;

    .line 43
    .line 44
    invoke-direct {p0}, Laaxz;-><init>()V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_1
    if-eqz p3, :cond_2

    .line 49
    .line 50
    const/4 v2, 0x0

    .line 51
    goto :goto_1

    .line 52
    :cond_2
    new-instance p0, Laaya;

    .line 53
    .line 54
    invoke-direct {p0, v4}, Laaya;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw p0

    .line 58
    :cond_3
    shl-int/2addr v1, v3

    .line 59
    new-instance v0, Laazj;

    .line 60
    .line 61
    invoke-direct {v0}, Laazj;-><init>()V

    .line 62
    .line 63
    .line 64
    add-int/2addr p3, v2

    .line 65
    sget v5, Laazi;->a:I

    .line 66
    .line 67
    if-ge p3, v5, :cond_6

    .line 68
    .line 69
    :goto_0
    invoke-virtual {p2}, Laawk;->c()I

    .line 70
    .line 71
    .line 72
    move-result v5

    .line 73
    const v6, 0x7fffffff

    .line 74
    .line 75
    .line 76
    if-eq v5, v6, :cond_4

    .line 77
    .line 78
    invoke-virtual {p0, v0, p2, p3}, Laazi;->a(Ljava/lang/Object;Laawk;I)Z

    .line 79
    .line 80
    .line 81
    move-result v5

    .line 82
    if-eqz v5, :cond_4

    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_4
    or-int/lit8 p0, v1, 0x4

    .line 86
    .line 87
    iget p2, p2, Laawk;->b:I

    .line 88
    .line 89
    if-ne p0, p2, :cond_5

    .line 90
    .line 91
    invoke-virtual {v0}, Laazj;->d()V

    .line 92
    .line 93
    .line 94
    check-cast p1, Laazj;

    .line 95
    .line 96
    or-int/2addr v1, v3

    .line 97
    invoke-virtual {p1, v1, v0}, Laazj;->e(ILjava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_5
    new-instance p0, Laaya;

    .line 102
    .line 103
    invoke-direct {p0, v4}, Laaya;-><init>(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    throw p0

    .line 107
    :cond_6
    new-instance p0, Laaya;

    .line 108
    .line 109
    const-string p1, "Protocol message had too many levels of nesting.  May be malicious.  Use setRecursionLimit() to increase the recursion depth limit."

    .line 110
    .line 111
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    throw p0

    .line 115
    :cond_7
    invoke-virtual {p2}, Laawk;->o()Laawg;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    invoke-static {p1, v1, p0}, Laazi;->b(Ljava/lang/Object;ILaawg;)V

    .line 120
    .line 121
    .line 122
    goto :goto_1

    .line 123
    :cond_8
    shl-int/2addr v1, v3

    .line 124
    invoke-virtual {p2}, Laawk;->j()J

    .line 125
    .line 126
    .line 127
    move-result-wide p2

    .line 128
    check-cast p1, Laazj;

    .line 129
    .line 130
    invoke-static {p2, p3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    or-int/2addr v1, v2

    .line 135
    invoke-virtual {p1, v1, p0}, Laazj;->e(ILjava/lang/Object;)V

    .line 136
    .line 137
    .line 138
    goto :goto_1

    .line 139
    :cond_9
    invoke-virtual {p2}, Laawk;->k()J

    .line 140
    .line 141
    .line 142
    move-result-wide p2

    .line 143
    invoke-static {p1, v1, p2, p3}, Laazi;->c(Ljava/lang/Object;IJ)V

    .line 144
    .line 145
    .line 146
    :goto_1
    return v2
.end method
