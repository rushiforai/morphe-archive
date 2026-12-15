.class public final Lcde;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field private synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lbut;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Lcde;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lcde;->a:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lcdd;Lacvx;I)V
    .locals 0

    .line 10
    iput p3, p0, Lcde;->$cid:I

    iput-object p1, p0, Lcde;->a:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ldmy;Lacvx;I)V
    .locals 0

    .line 11
    iput p3, p0, Lcde;->$cid:I

    iput-object p1, p0, Lcde;->a:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ljcu;Lacvx;I)V
    .locals 0

    .line 12
    iput p3, p0, Lcde;->$cid:I

    iput-object p1, p0, Lcde;->a:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lsgp;Lacvx;I)V
    .locals 0

    .line 13
    iput p3, p0, Lcde;->$cid:I

    iput-object p1, p0, Lcde;->a:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lcde;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    check-cast p1, Lsgp;

    .line 15
    .line 16
    check-cast p2, Lacvx;

    .line 17
    .line 18
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    sget-object p1, Lactx;->a:Lactx;

    .line 23
    .line 24
    check-cast p0, Lcde;

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lcde;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    check-cast p1, Ladci;

    .line 32
    .line 33
    check-cast p2, Lacvx;

    .line 34
    .line 35
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    sget-object p1, Lactx;->a:Lactx;

    .line 40
    .line 41
    check-cast p0, Lcde;

    .line 42
    .line 43
    invoke-virtual {p0, p1}, Lcde;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_0

    .line 48
    :cond_1
    check-cast p1, Ladci;

    .line 49
    .line 50
    check-cast p2, Lacvx;

    .line 51
    .line 52
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    sget-object p1, Lactx;->a:Lactx;

    .line 57
    .line 58
    check-cast p0, Lcde;

    .line 59
    .line 60
    invoke-virtual {p0, p1}, Lcde;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    goto :goto_0

    .line 65
    :cond_2
    check-cast p1, Lbut;

    .line 66
    .line 67
    check-cast p2, Lacvx;

    .line 68
    .line 69
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    sget-object p1, Lactx;->a:Lactx;

    .line 74
    .line 75
    check-cast p0, Lcde;

    .line 76
    .line 77
    invoke-virtual {p0, p1}, Lcde;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    goto :goto_0

    .line 82
    :cond_3
    check-cast p1, Ladci;

    .line 83
    .line 84
    check-cast p2, Lacvx;

    .line 85
    .line 86
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    sget-object p1, Lactx;->a:Lactx;

    .line 91
    .line 92
    check-cast p0, Lcde;

    .line 93
    .line 94
    invoke-virtual {p0, p1}, Lcde;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lcde;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_5

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    const/4 v3, 0x0

    .line 8
    if-eq v0, v2, :cond_2

    .line 9
    .line 10
    const/4 v2, 0x2

    .line 11
    const/4 v4, 0x3

    .line 12
    if-eq v0, v2, :cond_1

    .line 13
    .line 14
    if-eq v0, v4, :cond_0

    .line 15
    .line 16
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Lcde;->b:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p1, Lsgp;

    .line 22
    .line 23
    iget-object p0, p0, Lcde;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Lsgp;

    .line 26
    .line 27
    invoke-static {p1, p0}, Lqev;->G(Lsgp;Lsgp;)Lsgp;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0

    .line 32
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    iget-object p1, p0, Lcde;->b:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p1, Ladci;

    .line 38
    .line 39
    iget-object p0, p0, Lcde;->a:Ljava/lang/Object;

    .line 40
    .line 41
    new-instance v0, Ljcr;

    .line 42
    .line 43
    check-cast p0, Ljcu;

    .line 44
    .line 45
    invoke-direct {v0, p0, v1, v3}, Ljcr;-><init>(Ljcu;Lacvx;I)V

    .line 46
    .line 47
    .line 48
    invoke-static {p1, v1, v3, v0, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 49
    .line 50
    .line 51
    new-instance v0, Ljcr;

    .line 52
    .line 53
    invoke-direct {v0, p0, v1, v2, v1}, Ljcr;-><init>(Ljcu;Lacvx;I[B)V

    .line 54
    .line 55
    .line 56
    invoke-static {p1, v1, v3, v0, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 57
    .line 58
    .line 59
    sget-object p0, Lactx;->a:Lactx;

    .line 60
    .line 61
    return-object p0

    .line 62
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    iget-object p1, p0, Lcde;->b:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast p1, Ladci;

    .line 68
    .line 69
    iget-object p0, p0, Lcde;->a:Ljava/lang/Object;

    .line 70
    .line 71
    new-instance v0, Laha;

    .line 72
    .line 73
    check-cast p0, Ldmy;

    .line 74
    .line 75
    const/16 v2, 0x10

    .line 76
    .line 77
    invoke-direct {v0, p0, v1, v2}, Laha;-><init>(Ldmy;Lacvx;I)V

    .line 78
    .line 79
    .line 80
    invoke-static {p1, v1, v3, v0, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 81
    .line 82
    .line 83
    new-instance v0, Laha;

    .line 84
    .line 85
    const/16 v2, 0x11

    .line 86
    .line 87
    invoke-direct {v0, p0, v1, v2, v1}, Laha;-><init>(Ldmy;Lacvx;I[B)V

    .line 88
    .line 89
    .line 90
    invoke-static {p1, v1, v3, v0, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 91
    .line 92
    .line 93
    new-instance v0, Laha;

    .line 94
    .line 95
    const/16 v2, 0x12

    .line 96
    .line 97
    invoke-direct {v0, p0, v1, v2, v1}, Laha;-><init>(Ldmy;Lacvx;I[C)V

    .line 98
    .line 99
    .line 100
    invoke-static {p1, v1, v3, v0, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 101
    .line 102
    .line 103
    new-instance v0, Laha;

    .line 104
    .line 105
    const/16 v2, 0x13

    .line 106
    .line 107
    invoke-direct {v0, p0, v1, v2, v1}, Laha;-><init>(Ldmy;Lacvx;I[S)V

    .line 108
    .line 109
    .line 110
    invoke-static {p1, v1, v3, v0, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 111
    .line 112
    .line 113
    new-instance v0, Laha;

    .line 114
    .line 115
    const/16 v2, 0x14

    .line 116
    .line 117
    invoke-direct {v0, p0, v1, v2, v1}, Laha;-><init>(Ldmy;Lacvx;I[I)V

    .line 118
    .line 119
    .line 120
    invoke-static {p1, v1, v3, v0, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 121
    .line 122
    .line 123
    sget-object p0, Lactx;->a:Lactx;

    .line 124
    .line 125
    goto :goto_1

    .line 126
    :cond_2
    iget-object v0, p0, Lcde;->b:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast v0, Lbut;

    .line 129
    .line 130
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 131
    .line 132
    .line 133
    instance-of p1, v0, Lbsi;

    .line 134
    .line 135
    if-eqz p1, :cond_3

    .line 136
    .line 137
    check-cast v0, Lbsi;

    .line 138
    .line 139
    iget p1, v0, Lbut;->c:I

    .line 140
    .line 141
    iget-object p0, p0, Lcde;->a:Ljava/lang/Object;

    .line 142
    .line 143
    check-cast p0, Lbsi;

    .line 144
    .line 145
    iget p0, p0, Lbut;->c:I

    .line 146
    .line 147
    if-le p1, p0, :cond_4

    .line 148
    .line 149
    :cond_3
    move v2, v3

    .line 150
    :cond_4
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    goto :goto_1

    .line 155
    :cond_5
    iget-object v0, p0, Lcde;->b:Ljava/lang/Object;

    .line 156
    .line 157
    check-cast v0, Ladci;

    .line 158
    .line 159
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    iget-object p0, p0, Lcde;->a:Ljava/lang/Object;

    .line 163
    .line 164
    move-object p1, p0

    .line 165
    check-cast p1, Lcdd;

    .line 166
    .line 167
    iget-object p1, p1, Lcdd;->a:Lcdc;

    .line 168
    .line 169
    iget-object v2, p1, Lcdc;->c:Lcdb;

    .line 170
    .line 171
    sget-object v3, Lcdb;->b:Lcdb;

    .line 172
    .line 173
    invoke-virtual {v2, v3}, Lcdb;->compareTo(Ljava/lang/Enum;)I

    .line 174
    .line 175
    .line 176
    move-result v2

    .line 177
    if-ltz v2, :cond_6

    .line 178
    .line 179
    invoke-virtual {p1, p0}, Lcdc;->a(Lcdg;)V

    .line 180
    .line 181
    .line 182
    goto :goto_0

    .line 183
    :cond_6
    invoke-interface {v0}, Ladci;->jF()Lacwc;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    invoke-static {p0, v1}, Lacyz;->B(Lacwc;Ljava/util/concurrent/CancellationException;)V

    .line 188
    .line 189
    .line 190
    :goto_0
    sget-object p0, Lactx;->a:Lactx;

    .line 191
    .line 192
    :goto_1
    return-object p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    iget v0, p0, Lcde;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    iget-object p0, p0, Lcde;->a:Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v1, 0x3

    .line 14
    if-eq v0, v1, :cond_0

    .line 15
    .line 16
    new-instance v0, Lcde;

    .line 17
    .line 18
    check-cast p0, Lsgp;

    .line 19
    .line 20
    const/4 v1, 0x4

    .line 21
    invoke-direct {v0, p0, p2, v1}, Lcde;-><init>(Lsgp;Lacvx;I)V

    .line 22
    .line 23
    .line 24
    iput-object p1, v0, Lcde;->b:Ljava/lang/Object;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    new-instance v0, Lcde;

    .line 28
    .line 29
    check-cast p0, Ljcu;

    .line 30
    .line 31
    invoke-direct {v0, p0, p2, v1}, Lcde;-><init>(Ljcu;Lacvx;I)V

    .line 32
    .line 33
    .line 34
    iput-object p1, v0, Lcde;->b:Ljava/lang/Object;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    iget-object p0, p0, Lcde;->a:Ljava/lang/Object;

    .line 38
    .line 39
    new-instance v0, Lcde;

    .line 40
    .line 41
    check-cast p0, Ldmy;

    .line 42
    .line 43
    invoke-direct {v0, p0, p2, v1}, Lcde;-><init>(Ldmy;Lacvx;I)V

    .line 44
    .line 45
    .line 46
    iput-object p1, v0, Lcde;->b:Ljava/lang/Object;

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_2
    iget-object p0, p0, Lcde;->a:Ljava/lang/Object;

    .line 50
    .line 51
    new-instance v0, Lcde;

    .line 52
    .line 53
    check-cast p0, Lbut;

    .line 54
    .line 55
    invoke-direct {v0, p0, p2, v1}, Lcde;-><init>(Lbut;Lacvx;I)V

    .line 56
    .line 57
    .line 58
    iput-object p1, v0, Lcde;->b:Ljava/lang/Object;

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_3
    iget-object p0, p0, Lcde;->a:Ljava/lang/Object;

    .line 62
    .line 63
    new-instance v0, Lcde;

    .line 64
    .line 65
    check-cast p0, Lcdd;

    .line 66
    .line 67
    const/4 v1, 0x0

    .line 68
    invoke-direct {v0, p0, p2, v1}, Lcde;-><init>(Lcdd;Lacvx;I)V

    .line 69
    .line 70
    .line 71
    iput-object p1, v0, Lcde;->b:Ljava/lang/Object;

    .line 72
    .line 73
    :goto_0
    return-object v0
.end method
