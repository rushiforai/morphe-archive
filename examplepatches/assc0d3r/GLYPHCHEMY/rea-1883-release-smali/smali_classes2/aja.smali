.class public final Laja;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ladbf;


# instance fields
.field public final b:J

.field public final c:J

.field public final d:Laiw;

.field public final e:Ljava/util/List;

.field public final f:Ljava/util/List;

.field public final g:Ljava/util/List;

.field public final h:Ladbg;

.field public final i:Ladbe;

.field public final j:Ljava/util/concurrent/CopyOnWriteArrayList;

.field private final k:Labf;

.field private final l:J


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Ladbh;->a:Ladbh;

    .line 2
    .line 3
    new-instance v1, Ladbf;

    .line 4
    .line 5
    const-wide/16 v2, 0x0

    .line 6
    .line 7
    invoke-direct {v1, v2, v3, v0}, Ladbf;-><init>(JLacyz;)V

    .line 8
    .line 9
    .line 10
    sput-object v1, Laja;->a:Ladbf;

    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>(Labf;JJLjava/util/Set;)V
    .locals 6

    .line 1
    const-string v0, "requestMetadata"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Laja;->k:Labf;

    .line 10
    .line 11
    iput-wide p2, p0, Laja;->b:J

    .line 12
    .line 13
    iput-wide p4, p0, Laja;->c:J

    .line 14
    .line 15
    sget-object p2, Laja;->a:Ladbf;

    .line 16
    .line 17
    invoke-virtual {p2}, Ladbf;->c()J

    .line 18
    .line 19
    .line 20
    move-result-wide p2

    .line 21
    iput-wide p2, p0, Laja;->l:J

    .line 22
    .line 23
    new-instance p2, Laiw;

    .line 24
    .line 25
    invoke-direct {p2, p0}, Laiw;-><init>(Laja;)V

    .line 26
    .line 27
    .line 28
    iput-object p2, p0, Laja;->d:Laiw;

    .line 29
    .line 30
    new-instance p2, Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 33
    .line 34
    .line 35
    new-instance p3, Ljava/util/ArrayList;

    .line 36
    .line 37
    invoke-direct {p3}, Ljava/util/ArrayList;-><init>()V

    .line 38
    .line 39
    .line 40
    new-instance p4, Ljava/util/ArrayList;

    .line 41
    .line 42
    invoke-direct {p4}, Ljava/util/ArrayList;-><init>()V

    .line 43
    .line 44
    .line 45
    invoke-interface {p1}, Labf;->f()Ljava/util/Map;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 58
    .line 59
    .line 60
    move-result p5

    .line 61
    if-eqz p5, :cond_3

    .line 62
    .line 63
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p5

    .line 67
    check-cast p5, Labm;

    .line 68
    .line 69
    iget p5, p5, Labm;->a:I

    .line 70
    .line 71
    invoke-interface {p6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 76
    .line 77
    .line 78
    move-result v1

    .line 79
    if-eqz v1, :cond_0

    .line 80
    .line 81
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    move-object v2, v1

    .line 86
    check-cast v2, Lzt;

    .line 87
    .line 88
    iget v2, v2, Lzt;->a:I

    .line 89
    .line 90
    invoke-static {v2, p5}, Lrfl;->T(II)Z

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    if-nez v2, :cond_1

    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_0
    const/4 v1, 0x0

    .line 98
    :cond_1
    check-cast v1, Lzt;

    .line 99
    .line 100
    if-eqz v1, :cond_2

    .line 101
    .line 102
    iget-object v0, v1, Lzt;->b:Ljava/util/List;

    .line 103
    .line 104
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 105
    .line 106
    .line 107
    move-result v1

    .line 108
    sget-object v2, Ladbh;->a:Ladbh;

    .line 109
    .line 110
    new-instance v3, Ladbe;

    .line 111
    .line 112
    invoke-direct {v3, v1, v2}, Ladbe;-><init>(ILacyz;)V

    .line 113
    .line 114
    .line 115
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    .line 116
    .line 117
    .line 118
    move-result v1

    .line 119
    const/4 v2, 0x0

    .line 120
    :goto_2
    if-ge v2, v1, :cond_2

    .line 121
    .line 122
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v4

    .line 126
    check-cast v4, Laig;

    .line 127
    .line 128
    iget-boolean v4, v4, Laig;->k:Z

    .line 129
    .line 130
    new-instance v4, Laiy;

    .line 131
    .line 132
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v5

    .line 136
    check-cast v5, Laig;

    .line 137
    .line 138
    iget v5, v5, Laig;->a:I

    .line 139
    .line 140
    invoke-direct {v4, p0, p5, v5, v3}, Laiy;-><init>(Laja;IILadbe;)V

    .line 141
    .line 142
    .line 143
    invoke-interface {p2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    invoke-interface {p4, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    add-int/lit8 v2, v2, 0x1

    .line 150
    .line 151
    goto :goto_2

    .line 152
    :cond_2
    goto :goto_0

    .line 153
    :cond_3
    iput-object p2, p0, Laja;->e:Ljava/util/List;

    .line 154
    .line 155
    iput-object p3, p0, Laja;->f:Ljava/util/List;

    .line 156
    .line 157
    iput-object p4, p0, Laja;->g:Ljava/util/List;

    .line 158
    .line 159
    invoke-interface {p4}, Ljava/util/List;->isEmpty()Z

    .line 160
    .line 161
    .line 162
    move-result p1

    .line 163
    if-eqz p1, :cond_4

    .line 164
    .line 165
    sget-object p1, Laiz;->c:Laiz;

    .line 166
    .line 167
    goto :goto_3

    .line 168
    :cond_4
    sget-object p1, Laiz;->a:Laiz;

    .line 169
    .line 170
    :goto_3
    sget-object p2, Ladbh;->a:Ladbh;

    .line 171
    .line 172
    new-instance p3, Ladbg;

    .line 173
    .line 174
    invoke-direct {p3, p1, p2}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 175
    .line 176
    .line 177
    iput-object p3, p0, Laja;->h:Ladbg;

    .line 178
    .line 179
    new-instance p1, Ljava/util/ArrayList;

    .line 180
    .line 181
    const/16 p3, 0xa

    .line 182
    .line 183
    invoke-static {p4, p3}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 184
    .line 185
    .line 186
    move-result p3

    .line 187
    invoke-direct {p1, p3}, Ljava/util/ArrayList;-><init>(I)V

    .line 188
    .line 189
    .line 190
    invoke-interface {p4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 191
    .line 192
    .line 193
    move-result-object p3

    .line 194
    :goto_4
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 195
    .line 196
    .line 197
    move-result p4

    .line 198
    if-eqz p4, :cond_5

    .line 199
    .line 200
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object p4

    .line 204
    check-cast p4, Laiy;

    .line 205
    .line 206
    iget p4, p4, Laiy;->a:I

    .line 207
    .line 208
    new-instance p5, Labm;

    .line 209
    .line 210
    invoke-direct {p5, p4}, Labm;-><init>(I)V

    .line 211
    .line 212
    .line 213
    invoke-interface {p1, p5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 214
    .line 215
    .line 216
    goto :goto_4

    .line 217
    :cond_5
    invoke-static {p1}, Lzws;->aU(Ljava/lang/Iterable;)Ljava/util/List;

    .line 218
    .line 219
    .line 220
    move-result-object p1

    .line 221
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 222
    .line 223
    .line 224
    move-result p1

    .line 225
    new-instance p3, Ladbe;

    .line 226
    .line 227
    invoke-direct {p3, p1, p2}, Ladbe;-><init>(ILacyz;)V

    .line 228
    .line 229
    .line 230
    iput-object p3, p0, Laja;->i:Ladbe;

    .line 231
    .line 232
    new-instance p1, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 233
    .line 234
    invoke-direct {p1}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 235
    .line 236
    .line 237
    iput-object p1, p0, Laja;->j:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 238
    .line 239
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object p0, p0, Laja;->j:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string v0, "iterator(...)"

    .line 8
    .line 9
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-nez v0, :cond_0

    .line 17
    .line 18
    return-void

    .line 19
    :cond_0
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Laki;

    .line 24
    .line 25
    const/4 p0, 0x0

    .line 26
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "FrameId(value="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-wide v1, p0, Laja;->l:J

    .line 9
    .line 10
    invoke-virtual {v0, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const/16 v1, 0x29

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v2, Ljava/lang/StringBuilder;

    .line 23
    .line 24
    const-string v3, "Frame-"

    .line 25
    .line 26
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    const/16 v0, 0x28

    .line 33
    .line 34
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    iget-wide v3, p0, Laja;->b:J

    .line 38
    .line 39
    invoke-virtual {v2, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    const/16 v0, 0x40

    .line 43
    .line 44
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    iget-wide v3, p0, Laja;->c:J

    .line 48
    .line 49
    invoke-virtual {v2, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 50
    .line 51
    .line 52
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    return-object p0
.end method
