.class public final Labqj;
.super Labqz;
.source "PG"


# static fields
.field public static final a:Labqv;


# instance fields
.field private final b:Ljava/lang/Class;

.field private final c:Labqz;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Labqv;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Labqv;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Labqj;->a:Labqv;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/lang/Class;Labqz;)V
    .locals 1

    .line 1
    const-string v0, "elementClass"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Labqz;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Labqj;->b:Ljava/lang/Class;

    .line 10
    .line 11
    iput-object p2, p0, Labqj;->c:Labqz;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Labre;)Ljava/lang/Object;
    .locals 3

    .line 1
    new-instance v0, Lacvd;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lacvd;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p1}, Labre;->f()V

    .line 9
    .line 10
    .line 11
    :goto_0
    invoke-virtual {p1}, Labre;->m()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    iget-object v1, p0, Labqj;->c:Labqz;

    .line 18
    .line 19
    invoke-virtual {v1, p1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-virtual {p1}, Labre;->h()V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0}, Lacvd;->f()Ljava/util/List;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    iget-object p0, p0, Labqj;->b:Ljava/lang/Class;

    .line 35
    .line 36
    check-cast p1, Lacvd;

    .line 37
    .line 38
    iget v0, p1, Lacvd;->b:I

    .line 39
    .line 40
    invoke-static {p0, v0}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    const/4 v0, 0x0

    .line 45
    invoke-virtual {p1, v0}, Lacvd;->listIterator(I)Ljava/util/ListIterator;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    if-eqz v1, :cond_2

    .line 54
    .line 55
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    add-int/lit8 v2, v0, 0x1

    .line 60
    .line 61
    if-gez v0, :cond_1

    .line 62
    .line 63
    invoke-static {}, Lzws;->as()V

    .line 64
    .line 65
    .line 66
    :cond_1
    invoke-static {p0, v0, v1}, Ljava/lang/reflect/Array;->set(Ljava/lang/Object;ILjava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    move v0, v2

    .line 70
    goto :goto_1

    .line 71
    :cond_2
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    return-object p0
.end method

.method public final b(Labrh;Ljava/lang/Object;)V
    .locals 5

    .line 1
    invoke-virtual {p1}, Labrh;->c()V

    .line 2
    .line 3
    .line 4
    if-eqz p2, :cond_8

    .line 5
    .line 6
    instance-of v0, p2, [Z

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    check-cast p2, [Z

    .line 12
    .line 13
    array-length v0, p2

    .line 14
    :goto_0
    if-ge v1, v0, :cond_8

    .line 15
    .line 16
    aget-boolean v2, p2, v1

    .line 17
    .line 18
    iget-object v3, p0, Labqj;->c:Labqz;

    .line 19
    .line 20
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {v3, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    add-int/lit8 v1, v1, 0x1

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    instance-of v0, p2, [B

    .line 31
    .line 32
    if-eqz v0, :cond_1

    .line 33
    .line 34
    check-cast p2, [B

    .line 35
    .line 36
    array-length v0, p2

    .line 37
    :goto_1
    if-ge v1, v0, :cond_8

    .line 38
    .line 39
    aget-byte v2, p2, v1

    .line 40
    .line 41
    iget-object v3, p0, Labqj;->c:Labqz;

    .line 42
    .line 43
    invoke-static {v2}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    invoke-virtual {v3, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    add-int/lit8 v1, v1, 0x1

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_1
    instance-of v0, p2, [C

    .line 54
    .line 55
    if-eqz v0, :cond_2

    .line 56
    .line 57
    check-cast p2, [C

    .line 58
    .line 59
    array-length v0, p2

    .line 60
    :goto_2
    if-ge v1, v0, :cond_8

    .line 61
    .line 62
    aget-char v2, p2, v1

    .line 63
    .line 64
    iget-object v3, p0, Labqj;->c:Labqz;

    .line 65
    .line 66
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    invoke-virtual {v3, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    add-int/lit8 v1, v1, 0x1

    .line 74
    .line 75
    goto :goto_2

    .line 76
    :cond_2
    instance-of v0, p2, [D

    .line 77
    .line 78
    if-eqz v0, :cond_3

    .line 79
    .line 80
    check-cast p2, [D

    .line 81
    .line 82
    array-length v0, p2

    .line 83
    :goto_3
    if-ge v1, v0, :cond_8

    .line 84
    .line 85
    aget-wide v2, p2, v1

    .line 86
    .line 87
    iget-object v4, p0, Labqj;->c:Labqz;

    .line 88
    .line 89
    invoke-static {v2, v3}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 90
    .line 91
    .line 92
    move-result-object v2

    .line 93
    invoke-virtual {v4, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    add-int/lit8 v1, v1, 0x1

    .line 97
    .line 98
    goto :goto_3

    .line 99
    :cond_3
    instance-of v0, p2, [F

    .line 100
    .line 101
    if-eqz v0, :cond_4

    .line 102
    .line 103
    check-cast p2, [F

    .line 104
    .line 105
    array-length v0, p2

    .line 106
    :goto_4
    if-ge v1, v0, :cond_8

    .line 107
    .line 108
    aget v2, p2, v1

    .line 109
    .line 110
    iget-object v3, p0, Labqj;->c:Labqz;

    .line 111
    .line 112
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 113
    .line 114
    .line 115
    move-result-object v2

    .line 116
    invoke-virtual {v3, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    add-int/lit8 v1, v1, 0x1

    .line 120
    .line 121
    goto :goto_4

    .line 122
    :cond_4
    instance-of v0, p2, [I

    .line 123
    .line 124
    if-eqz v0, :cond_5

    .line 125
    .line 126
    check-cast p2, [I

    .line 127
    .line 128
    array-length v0, p2

    .line 129
    :goto_5
    if-ge v1, v0, :cond_8

    .line 130
    .line 131
    aget v2, p2, v1

    .line 132
    .line 133
    iget-object v3, p0, Labqj;->c:Labqz;

    .line 134
    .line 135
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 136
    .line 137
    .line 138
    move-result-object v2

    .line 139
    invoke-virtual {v3, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 140
    .line 141
    .line 142
    add-int/lit8 v1, v1, 0x1

    .line 143
    .line 144
    goto :goto_5

    .line 145
    :cond_5
    instance-of v0, p2, [J

    .line 146
    .line 147
    if-eqz v0, :cond_6

    .line 148
    .line 149
    check-cast p2, [J

    .line 150
    .line 151
    array-length v0, p2

    .line 152
    :goto_6
    if-ge v1, v0, :cond_8

    .line 153
    .line 154
    aget-wide v2, p2, v1

    .line 155
    .line 156
    iget-object v4, p0, Labqj;->c:Labqz;

    .line 157
    .line 158
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 159
    .line 160
    .line 161
    move-result-object v2

    .line 162
    invoke-virtual {v4, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 163
    .line 164
    .line 165
    add-int/lit8 v1, v1, 0x1

    .line 166
    .line 167
    goto :goto_6

    .line 168
    :cond_6
    instance-of v0, p2, [S

    .line 169
    .line 170
    if-eqz v0, :cond_7

    .line 171
    .line 172
    check-cast p2, [S

    .line 173
    .line 174
    array-length v0, p2

    .line 175
    :goto_7
    if-ge v1, v0, :cond_8

    .line 176
    .line 177
    aget-short v2, p2, v1

    .line 178
    .line 179
    iget-object v3, p0, Labqj;->c:Labqz;

    .line 180
    .line 181
    invoke-static {v2}, Ljava/lang/Short;->valueOf(S)Ljava/lang/Short;

    .line 182
    .line 183
    .line 184
    move-result-object v2

    .line 185
    invoke-virtual {v3, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 186
    .line 187
    .line 188
    add-int/lit8 v1, v1, 0x1

    .line 189
    .line 190
    goto :goto_7

    .line 191
    :cond_7
    instance-of v0, p2, [Ljava/lang/Object;

    .line 192
    .line 193
    if-eqz v0, :cond_8

    .line 194
    .line 195
    check-cast p2, [Ljava/lang/Object;

    .line 196
    .line 197
    array-length v0, p2

    .line 198
    :goto_8
    if-ge v1, v0, :cond_8

    .line 199
    .line 200
    aget-object v2, p2, v1

    .line 201
    .line 202
    iget-object v3, p0, Labqj;->c:Labqz;

    .line 203
    .line 204
    invoke-virtual {v3, p1, v2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 205
    .line 206
    .line 207
    add-int/lit8 v1, v1, 0x1

    .line 208
    .line 209
    goto :goto_8

    .line 210
    :cond_8
    check-cast p1, Labrg;

    .line 211
    .line 212
    const/4 p0, 0x2

    .line 213
    const/16 p2, 0x5d

    .line 214
    .line 215
    const/4 v0, 0x1

    .line 216
    invoke-virtual {p1, v0, p0, p2}, Labrg;->h(IIC)V

    .line 217
    .line 218
    .line 219
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Labqj;->c:Labqz;

    .line 2
    .line 3
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    const-string v0, ".array()"

    .line 7
    .line 8
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p0, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method
