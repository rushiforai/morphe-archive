.class public final synthetic Luky;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lmtx;Lmvd;Lmuk;Lmuw;I)V
    .locals 0

    .line 1
    iput p5, p0, Luky;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luky;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Luky;->a:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Luky;->d:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Luky;->b:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lysr;Lukz;Lula;Ljava/lang/Object;I)V
    .locals 0

    .line 15
    iput p5, p0, Luky;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luky;->b:Ljava/lang/Object;

    iput-object p2, p0, Luky;->c:Ljava/lang/Object;

    iput-object p3, p0, Luky;->d:Ljava/lang/Object;

    iput-object p4, p0, Luky;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 10

    .line 1
    iget v0, p0, Luky;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_8

    .line 4
    .line 5
    iget-object v0, p0, Luky;->a:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object v1, p0, Luky;->c:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast v1, Lmtx;

    .line 10
    .line 11
    move-object v3, v0

    .line 12
    check-cast v3, Lmvd;

    .line 13
    .line 14
    invoke-virtual {v1, v3}, Lmtx;->s(Lmvd;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    const/4 v1, 0x0

    .line 19
    if-eqz v0, :cond_7

    .line 20
    .line 21
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    new-instance v8, Ljava/util/ArrayList;

    .line 26
    .line 27
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    .line 28
    .line 29
    .line 30
    sget-object v2, Lqdz;->a:Lqdz;

    .line 31
    .line 32
    invoke-virtual {v3, v2}, Lmvd;->e(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    if-eqz v2, :cond_0

    .line 37
    .line 38
    invoke-interface {v8, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    sget-object v2, Lqdz;->h:Lqdz;

    .line 43
    .line 44
    invoke-virtual {v3, v2}, Lmvd;->e(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    if-eqz v2, :cond_1

    .line 49
    .line 50
    invoke-interface {v8, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    :cond_1
    sget-object v2, Lqdz;->i:Lqdz;

    .line 54
    .line 55
    invoke-virtual {v3, v2}, Lmvd;->e(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    if-eqz v2, :cond_2

    .line 60
    .line 61
    invoke-interface {v8, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    :cond_2
    :goto_0
    invoke-interface {v8}, Ljava/util/List;->isEmpty()Z

    .line 65
    .line 66
    .line 67
    move-result v2

    .line 68
    if-nez v2, :cond_7

    .line 69
    .line 70
    iget-object v2, p0, Luky;->d:Ljava/lang/Object;

    .line 71
    .line 72
    if-eqz v0, :cond_4

    .line 73
    .line 74
    sget-object v0, Lmsb;->o:Lomh;

    .line 75
    .line 76
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    check-cast v0, Ljava/lang/Boolean;

    .line 81
    .line 82
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    if-nez v0, :cond_3

    .line 87
    .line 88
    move-object v0, v2

    .line 89
    check-cast v0, Lmyl;

    .line 90
    .line 91
    invoke-virtual {v0}, Lmyl;->f()Lmrd;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    invoke-interface {v0}, Lmrd;->v()Z

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    if-nez v0, :cond_5

    .line 100
    .line 101
    :cond_3
    iget-object v0, v3, Lmvd;->k:Lmtu;

    .line 102
    .line 103
    if-eqz v0, :cond_5

    .line 104
    .line 105
    invoke-static {v0}, Lmtu;->c(Lmtu;)V

    .line 106
    .line 107
    .line 108
    goto :goto_1

    .line 109
    :cond_4
    move-object v0, v2

    .line 110
    check-cast v0, Lmyl;

    .line 111
    .line 112
    invoke-virtual {v0}, Lmyl;->w()V

    .line 113
    .line 114
    .line 115
    :cond_5
    :goto_1
    iget-object p0, p0, Luky;->b:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast v2, Lmyl;

    .line 118
    .line 119
    const/4 v0, 0x5

    .line 120
    invoke-virtual {v2, v3, v0}, Lmyl;->y(Lmvd;I)V

    .line 121
    .line 122
    .line 123
    check-cast p0, Lmuw;

    .line 124
    .line 125
    iget-object v0, p0, Lmuw;->d:[I

    .line 126
    .line 127
    array-length v4, v0

    .line 128
    const/4 v9, 0x1

    .line 129
    shr-int/2addr v4, v9

    .line 130
    shl-int/2addr v4, v9

    .line 131
    new-instance v7, Lrhh;

    .line 132
    .line 133
    add-int/lit8 v4, v4, -0x2

    .line 134
    .line 135
    aget v0, v0, v4

    .line 136
    .line 137
    iget p0, p0, Lmuw;->c:I

    .line 138
    .line 139
    invoke-direct {v7, p0, v0}, Lrhh;-><init>(II)V

    .line 140
    .line 141
    .line 142
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 143
    .line 144
    .line 145
    move-result p0

    .line 146
    :goto_2
    if-ge v1, p0, :cond_6

    .line 147
    .line 148
    invoke-interface {v8, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    move-object v4, v0

    .line 153
    check-cast v4, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 154
    .line 155
    const-wide/16 v5, 0x0

    .line 156
    .line 157
    invoke-virtual/range {v2 .. v7}, Lmyl;->A(Lmvd;Lcom/google/android/libraries/inputmethod/metadata/ActionDef;JLjava/lang/Object;)V

    .line 158
    .line 159
    .line 160
    add-int/lit8 v1, v1, 0x1

    .line 161
    .line 162
    goto :goto_2

    .line 163
    :cond_6
    move v1, v9

    .line 164
    :cond_7
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    goto :goto_3

    .line 169
    :cond_8
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 170
    .line 171
    .line 172
    iget-object v0, p0, Luky;->d:Ljava/lang/Object;

    .line 173
    .line 174
    check-cast v0, Lula;

    .line 175
    .line 176
    iget-object v0, v0, Lula;->c:Lujh;

    .line 177
    .line 178
    iget-object v1, p0, Luky;->c:Ljava/lang/Object;

    .line 179
    .line 180
    invoke-interface {v1, v0}, Lukz;->a(Lujh;)Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    sget-object v1, Lujt;->a:Lxin;

    .line 185
    .line 186
    iget-object v1, p0, Luky;->a:Ljava/lang/Object;

    .line 187
    .line 188
    iget-object p0, p0, Luky;->b:Ljava/lang/Object;

    .line 189
    .line 190
    check-cast p0, Lysr;

    .line 191
    .line 192
    invoke-virtual {p0, v1}, Lysr;->t(Ljava/lang/Object;)V

    .line 193
    .line 194
    .line 195
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 196
    .line 197
    .line 198
    move-object p0, v0

    .line 199
    :goto_3
    return-object p0
.end method
