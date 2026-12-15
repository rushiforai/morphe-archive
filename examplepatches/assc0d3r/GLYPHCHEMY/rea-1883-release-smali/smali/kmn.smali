.class public final synthetic Lkmn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkmn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkmn;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget v0, p0, Lkmn;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_4

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_3

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    check-cast p1, Lacwc;

    .line 15
    .line 16
    check-cast p2, Lacwa;

    .line 17
    .line 18
    instance-of v0, p2, Ladcc;

    .line 19
    .line 20
    if-eqz v0, :cond_7

    .line 21
    .line 22
    iget-object p0, p0, Lkmn;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lacyx;

    .line 25
    .line 26
    iget-object v0, p0, Lacyx;->a:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v0, Lacwc;

    .line 29
    .line 30
    invoke-interface {p2}, Lacwa;->getKey()Lacwb;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    invoke-interface {v0, v1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    if-nez v0, :cond_0

    .line 39
    .line 40
    check-cast p2, Ladcc;

    .line 41
    .line 42
    invoke-interface {p2}, Ladcc;->a()Ladcc;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    invoke-interface {p1, p0}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    return-object p1

    .line 51
    :cond_0
    iget-object v0, p0, Lacyx;->a:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast v0, Lacwc;

    .line 54
    .line 55
    invoke-interface {p2}, Lacwa;->getKey()Lacwb;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    invoke-interface {v0, v1}, Lacwc;->minusKey(Lacwb;)Lacwc;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    iput-object v0, p0, Lacyx;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast p2, Ladcc;

    .line 66
    .line 67
    invoke-interface {p2}, Ladcc;->b()Lacwc;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-interface {p1, p0}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    return-object p1

    .line 76
    :cond_1
    check-cast p1, Ljava/lang/Boolean;

    .line 77
    .line 78
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 79
    .line 80
    .line 81
    move-result p1

    .line 82
    check-cast p2, Ljava/lang/Boolean;

    .line 83
    .line 84
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 85
    .line 86
    .line 87
    move-result p2

    .line 88
    iget-object p0, p0, Lkmn;->a:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast p0, Lseg;

    .line 91
    .line 92
    iget-boolean v0, p0, Lseg;->f:Z

    .line 93
    .line 94
    if-eq v0, p1, :cond_2

    .line 95
    .line 96
    iput-boolean p1, p0, Lseg;->f:Z

    .line 97
    .line 98
    iget-object p1, p0, Lseg;->c:Lseu;

    .line 99
    .line 100
    invoke-virtual {p1}, Lseu;->d()V

    .line 101
    .line 102
    .line 103
    iget-boolean p1, p0, Lseg;->f:Z

    .line 104
    .line 105
    if-nez p1, :cond_2

    .line 106
    .line 107
    iget-object p1, p0, Lseg;->d:Lpfx;

    .line 108
    .line 109
    const/4 v0, 0x0

    .line 110
    iput-object v0, p0, Lseg;->d:Lpfx;

    .line 111
    .line 112
    if-eqz p2, :cond_2

    .line 113
    .line 114
    if-eqz p1, :cond_2

    .line 115
    .line 116
    invoke-virtual {p0, p1}, Lseg;->t(Lpfx;)V

    .line 117
    .line 118
    .line 119
    :cond_2
    sget-object p1, Lactx;->a:Lactx;

    .line 120
    .line 121
    goto :goto_0

    .line 122
    :cond_3
    check-cast p1, Ljava/lang/Integer;

    .line 123
    .line 124
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 125
    .line 126
    .line 127
    move-result p1

    .line 128
    check-cast p2, Ljava/lang/Integer;

    .line 129
    .line 130
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 131
    .line 132
    .line 133
    move-result p2

    .line 134
    sget-object v0, Lnqi;->b:Lnqi;

    .line 135
    .line 136
    new-instance v1, Lnlt;

    .line 137
    .line 138
    iget-object p0, p0, Lkmn;->a:Ljava/lang/Object;

    .line 139
    .line 140
    const/4 v2, 0x6

    .line 141
    invoke-direct {v1, p0, p1, p2, v2}, Lnlt;-><init>(Ljava/lang/Object;III)V

    .line 142
    .line 143
    .line 144
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 145
    .line 146
    .line 147
    sget-object p1, Lactx;->a:Lactx;

    .line 148
    .line 149
    goto :goto_0

    .line 150
    :cond_4
    check-cast p1, Ljava/lang/Boolean;

    .line 151
    .line 152
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 153
    .line 154
    .line 155
    move-result p1

    .line 156
    check-cast p2, Ljava/lang/Boolean;

    .line 157
    .line 158
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 159
    .line 160
    .line 161
    iget-object p0, p0, Lkmn;->a:Ljava/lang/Object;

    .line 162
    .line 163
    move-object p2, p0

    .line 164
    check-cast p2, Lkme;

    .line 165
    .line 166
    iget-boolean v0, p2, Lkme;->a:Z

    .line 167
    .line 168
    if-eq v0, p1, :cond_5

    .line 169
    .line 170
    iput-boolean p1, p2, Lkme;->a:Z

    .line 171
    .line 172
    check-cast p0, Lmvt;

    .line 173
    .line 174
    iget-object p0, p0, Lmvt;->e:Lmvx;

    .line 175
    .line 176
    if-eqz p0, :cond_5

    .line 177
    .line 178
    invoke-virtual {p0}, Lmvx;->d()V

    .line 179
    .line 180
    .line 181
    :cond_5
    sget-object p1, Lactx;->a:Lactx;

    .line 182
    .line 183
    goto :goto_0

    .line 184
    :cond_6
    check-cast p1, Ljava/lang/Boolean;

    .line 185
    .line 186
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 187
    .line 188
    .line 189
    move-result p1

    .line 190
    check-cast p2, Ljava/lang/Boolean;

    .line 191
    .line 192
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 193
    .line 194
    .line 195
    iget-object p0, p0, Lkmn;->a:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast p0, Lkmr;

    .line 198
    .line 199
    iput-boolean p1, p0, Lkmr;->k:Z

    .line 200
    .line 201
    invoke-virtual {p0}, Lkmr;->e()V

    .line 202
    .line 203
    .line 204
    sget-object p1, Lactx;->a:Lactx;

    .line 205
    .line 206
    :cond_7
    :goto_0
    return-object p1
.end method
