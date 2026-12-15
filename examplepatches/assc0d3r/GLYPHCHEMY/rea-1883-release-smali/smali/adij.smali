.class public final Ladij;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ladhe;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladhe;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Ladij;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ladij;->a:Ladhe;

    .line 4
    .line 5
    iput-object p2, p0, Ladij;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Ladij;->$cid:I

    .line 2
    .line 3
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/high16 v3, -0x80000000

    .line 7
    .line 8
    if-eqz v0, :cond_3

    .line 9
    .line 10
    instance-of v0, p2, Ladhp;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    move-object v0, p2

    .line 15
    check-cast v0, Ladhp;

    .line 16
    .line 17
    iget v4, v0, Ladhp;->b:I

    .line 18
    .line 19
    and-int v5, v4, v3

    .line 20
    .line 21
    if-eqz v5, :cond_0

    .line 22
    .line 23
    sub-int/2addr v4, v3

    .line 24
    iput v4, v0, Ladhp;->b:I

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    new-instance v0, Ladhp;

    .line 28
    .line 29
    invoke-direct {v0, p0, p2}, Ladhp;-><init>(Ladij;Lacvx;)V

    .line 30
    .line 31
    .line 32
    :goto_0
    iget-object p2, v0, Ladhp;->a:Ljava/lang/Object;

    .line 33
    .line 34
    sget-object v3, Lacwf;->a:Lacwf;

    .line 35
    .line 36
    iget v4, v0, Ladhp;->b:I

    .line 37
    .line 38
    if-eqz v4, :cond_2

    .line 39
    .line 40
    if-ne v4, v2, :cond_1

    .line 41
    .line 42
    :try_start_0
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 47
    .line 48
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0

    .line 52
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    :try_start_1
    iget-object p2, p0, Ladij;->a:Ladhe;

    .line 56
    .line 57
    iput v2, v0, Ladhp;->b:I

    .line 58
    .line 59
    invoke-interface {p2, p1, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 63
    if-eq p0, v3, :cond_8

    .line 64
    .line 65
    :goto_1
    sget-object v3, Lactx;->a:Lactx;

    .line 66
    .line 67
    goto :goto_5

    .line 68
    :catchall_0
    move-exception p1

    .line 69
    iget-object p0, p0, Ladij;->b:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast p0, Lacyx;

    .line 72
    .line 73
    iput-object p1, p0, Lacyx;->a:Ljava/lang/Object;

    .line 74
    .line 75
    throw p1

    .line 76
    :cond_3
    instance-of v0, p2, Ladii;

    .line 77
    .line 78
    if-eqz v0, :cond_4

    .line 79
    .line 80
    move-object v0, p2

    .line 81
    check-cast v0, Ladii;

    .line 82
    .line 83
    iget v4, v0, Ladii;->b:I

    .line 84
    .line 85
    and-int v5, v4, v3

    .line 86
    .line 87
    if-eqz v5, :cond_4

    .line 88
    .line 89
    sub-int/2addr v4, v3

    .line 90
    iput v4, v0, Ladii;->b:I

    .line 91
    .line 92
    goto :goto_2

    .line 93
    :cond_4
    new-instance v0, Ladii;

    .line 94
    .line 95
    invoke-direct {v0, p0, p2}, Ladii;-><init>(Ladij;Lacvx;)V

    .line 96
    .line 97
    .line 98
    :goto_2
    iget-object p2, v0, Ladii;->a:Ljava/lang/Object;

    .line 99
    .line 100
    sget-object v3, Lacwf;->a:Lacwf;

    .line 101
    .line 102
    iget v4, v0, Ladii;->b:I

    .line 103
    .line 104
    const/4 v5, 0x2

    .line 105
    if-eqz v4, :cond_7

    .line 106
    .line 107
    if-eq v4, v2, :cond_6

    .line 108
    .line 109
    if-ne v4, v5, :cond_5

    .line 110
    .line 111
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 112
    .line 113
    .line 114
    goto :goto_4

    .line 115
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 116
    .line 117
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    throw p0

    .line 121
    :cond_6
    iget-object p0, v0, Ladii;->e:Ljava/lang/Object;

    .line 122
    .line 123
    iget-object p1, v0, Ladii;->d:Ljava/lang/Object;

    .line 124
    .line 125
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    goto :goto_3

    .line 129
    :cond_7
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    iget-object p2, p0, Ladij;->a:Ladhe;

    .line 133
    .line 134
    iget-object p0, p0, Ladij;->b:Ljava/lang/Object;

    .line 135
    .line 136
    iput-object p1, v0, Ladii;->d:Ljava/lang/Object;

    .line 137
    .line 138
    iput-object p2, v0, Ladii;->e:Ljava/lang/Object;

    .line 139
    .line 140
    iput v2, v0, Ladii;->b:I

    .line 141
    .line 142
    invoke-interface {p0, p1, v0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    if-eq p0, v3, :cond_8

    .line 147
    .line 148
    move-object p0, p2

    .line 149
    :goto_3
    const/4 p2, 0x0

    .line 150
    iput-object p2, v0, Ladii;->d:Ljava/lang/Object;

    .line 151
    .line 152
    iput-object p2, v0, Ladii;->e:Ljava/lang/Object;

    .line 153
    .line 154
    iput v5, v0, Ladii;->b:I

    .line 155
    .line 156
    invoke-interface {p0, p1, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    if-eq p0, v3, :cond_8

    .line 161
    .line 162
    :goto_4
    sget-object v3, Lactx;->a:Lactx;

    .line 163
    .line 164
    :cond_8
    :goto_5
    return-object v3
.end method
