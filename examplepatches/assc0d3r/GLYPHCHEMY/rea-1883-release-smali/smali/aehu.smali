.class final Laehu;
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

.method public static bridge synthetic b(Ljava/lang/Object;IJ)V
    .locals 0

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    invoke-static {p2, p3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    check-cast p0, Laehv;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Laehv;->e(ILjava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public static c(Ljava/lang/Object;)Laehv;
    .locals 0

    .line 1
    check-cast p0, Laegl;

    .line 2
    .line 3
    iget-object p0, p0, Laegl;->unknownFields:Laehv;

    .line 4
    .line 5
    return-object p0
.end method

.method public static d(Ljava/lang/Object;Laehv;)V
    .locals 0

    .line 1
    check-cast p0, Laegl;

    .line 2
    .line 3
    iput-object p1, p0, Laegl;->unknownFields:Laehv;

    .line 4
    .line 5
    return-void
.end method

.method public static final e(Ljava/lang/Object;)Laehv;
    .locals 2

    .line 1
    invoke-static {p0}, Laehu;->c(Ljava/lang/Object;)Laehv;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Laehv;->a:Laehv;

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    new-instance v0, Laehv;

    .line 10
    .line 11
    invoke-direct {v0}, Laehv;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-static {p0, v0}, Laehu;->d(Ljava/lang/Object;Laehv;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-object v0
.end method


# virtual methods
.method final a(Ljava/lang/Object;Laefy;I)Z
    .locals 7

    .line 1
    iget v0, p2, Laefy;->b:I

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
    invoke-virtual {p2}, Laefy;->e()I

    .line 28
    .line 29
    .line 30
    move-result p2

    .line 31
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object p2

    .line 35
    check-cast p1, Laehv;

    .line 36
    .line 37
    or-int/2addr v1, p0

    .line 38
    invoke-virtual {p1, v1, p2}, Laehv;->e(ILjava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_0
    new-instance p0, Laegr;

    .line 43
    .line 44
    invoke-direct {p0}, Laegr;-><init>()V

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
    new-instance p0, Laegs;

    .line 53
    .line 54
    invoke-direct {p0, v4}, Laegs;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw p0

    .line 58
    :cond_3
    shl-int/2addr v1, v3

    .line 59
    new-instance v0, Laehv;

    .line 60
    .line 61
    invoke-direct {v0}, Laehv;-><init>()V

    .line 62
    .line 63
    .line 64
    add-int/2addr p3, v2

    .line 65
    sget v5, Laehu;->a:I

    .line 66
    .line 67
    if-ge p3, v5, :cond_6

    .line 68
    .line 69
    :goto_0
    invoke-virtual {p2}, Laefy;->c()I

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
    invoke-virtual {p0, v0, p2, p3}, Laehu;->a(Ljava/lang/Object;Laefy;I)Z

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
    iget p2, p2, Laefy;->b:I

    .line 88
    .line 89
    if-ne p0, p2, :cond_5

    .line 90
    .line 91
    invoke-virtual {v0}, Laehv;->d()V

    .line 92
    .line 93
    .line 94
    or-int/2addr v1, v3

    .line 95
    check-cast p1, Laehv;

    .line 96
    .line 97
    invoke-virtual {p1, v1, v0}, Laehv;->e(ILjava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_5
    new-instance p0, Laegs;

    .line 102
    .line 103
    invoke-direct {p0, v4}, Laegs;-><init>(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    throw p0

    .line 107
    :cond_6
    new-instance p0, Laegs;

    .line 108
    .line 109
    const-string p1, "Protocol message had too many levels of nesting.  May be malicious.  Use setRecursionLimit() to increase the recursion depth limit."

    .line 110
    .line 111
    invoke-direct {p0, p1}, Laegs;-><init>(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    throw p0

    .line 115
    :cond_7
    shl-int/2addr v1, v3

    .line 116
    invoke-virtual {p2}, Laefy;->s()Laefu;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    check-cast p1, Laehv;

    .line 121
    .line 122
    or-int/2addr v1, v4

    .line 123
    invoke-virtual {p1, v1, p0}, Laehv;->e(ILjava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    goto :goto_1

    .line 127
    :cond_8
    shl-int/2addr v1, v3

    .line 128
    invoke-virtual {p2}, Laefy;->j()J

    .line 129
    .line 130
    .line 131
    move-result-wide p2

    .line 132
    invoke-static {p2, p3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    or-int/2addr v1, v2

    .line 137
    check-cast p1, Laehv;

    .line 138
    .line 139
    invoke-virtual {p1, v1, p0}, Laehv;->e(ILjava/lang/Object;)V

    .line 140
    .line 141
    .line 142
    goto :goto_1

    .line 143
    :cond_9
    invoke-virtual {p2}, Laefy;->k()J

    .line 144
    .line 145
    .line 146
    move-result-wide p2

    .line 147
    invoke-static {p1, v1, p2, p3}, Laehu;->b(Ljava/lang/Object;IJ)V

    .line 148
    .line 149
    .line 150
    :goto_1
    return v2
.end method
