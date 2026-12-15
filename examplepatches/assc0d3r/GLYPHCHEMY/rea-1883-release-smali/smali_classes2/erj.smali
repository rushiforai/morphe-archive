.class public abstract Lerj;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static i(Lemt;)Lerj;
    .locals 4

    .line 1
    iget v0, p0, Lemt;->b:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 8
    .line 9
    const-string v1, "Unsupported value kind: "

    .line 10
    .line 11
    invoke-static {v0, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    throw p0

    .line 19
    :pswitch_0
    new-instance v0, Lwza;

    .line 20
    .line 21
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0}, Lemt;->a()Lwze;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    if-eqz p0, :cond_0

    .line 29
    .line 30
    invoke-virtual {p0}, Lwze;->js()Lxaf;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-virtual {p0}, Lxaf;->k()Lxfo;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-eqz v1, :cond_0

    .line 43
    .line 44
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    check-cast v1, Ljava/util/Map$Entry;

    .line 49
    .line 50
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    check-cast v2, Ljava/lang/String;

    .line 55
    .line 56
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    check-cast v1, Lemt;

    .line 61
    .line 62
    invoke-static {v1}, Lerj;->i(Lemt;)Lerj;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_0
    const/4 p0, 0x1

    .line 71
    invoke-virtual {v0, p0}, Lwza;->f(Z)Lwze;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    invoke-static {p0}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    new-instance v0, Lerg;

    .line 83
    .line 84
    invoke-direct {v0, p0}, Lerg;-><init>(Lwze;)V

    .line 85
    .line 86
    .line 87
    goto :goto_3

    .line 88
    :pswitch_1
    iget-wide v0, p0, Lemt;->h:J

    .line 89
    .line 90
    new-instance p0, Lerf;

    .line 91
    .line 92
    invoke-direct {p0, v0, v1}, Lerf;-><init>(J)V

    .line 93
    .line 94
    .line 95
    goto :goto_2

    .line 96
    :pswitch_2
    new-instance v0, Lwys;

    .line 97
    .line 98
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 99
    .line 100
    .line 101
    iget-object p0, p0, Lemt;->g:Lwyx;

    .line 102
    .line 103
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 104
    .line 105
    .line 106
    move-result v1

    .line 107
    const/4 v2, 0x0

    .line 108
    :goto_1
    if-ge v2, v1, :cond_1

    .line 109
    .line 110
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v3

    .line 114
    check-cast v3, Lemt;

    .line 115
    .line 116
    invoke-static {v3}, Lerj;->i(Lemt;)Lerj;

    .line 117
    .line 118
    .line 119
    move-result-object v3

    .line 120
    invoke-virtual {v0, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    add-int/lit8 v2, v2, 0x1

    .line 124
    .line 125
    goto :goto_1

    .line 126
    :cond_1
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    new-instance v0, Lere;

    .line 138
    .line 139
    invoke-direct {v0, p0}, Lere;-><init>(Lwyx;)V

    .line 140
    .line 141
    .line 142
    goto :goto_3

    .line 143
    :pswitch_3
    iget-wide v0, p0, Lemt;->f:D

    .line 144
    .line 145
    new-instance p0, Lerc;

    .line 146
    .line 147
    invoke-direct {p0, v0, v1}, Lerc;-><init>(D)V

    .line 148
    .line 149
    .line 150
    :goto_2
    move-object v0, p0

    .line 151
    goto :goto_3

    .line 152
    :pswitch_4
    iget p0, p0, Lemt;->e:I

    .line 153
    .line 154
    new-instance v0, Lerd;

    .line 155
    .line 156
    invoke-direct {v0, p0}, Lerd;-><init>(I)V

    .line 157
    .line 158
    .line 159
    goto :goto_3

    .line 160
    :pswitch_5
    iget-boolean p0, p0, Lemt;->d:Z

    .line 161
    .line 162
    new-instance v0, Lerb;

    .line 163
    .line 164
    invoke-direct {v0, p0}, Lerb;-><init>(Z)V

    .line 165
    .line 166
    .line 167
    goto :goto_3

    .line 168
    :pswitch_6
    iget-object p0, p0, Lemt;->c:Ljava/lang/String;

    .line 169
    .line 170
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    new-instance v0, Lerh;

    .line 174
    .line 175
    invoke-direct {v0, p0}, Lerh;-><init>(Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    :goto_3
    return-object v0

    .line 179
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method


# virtual methods
.method public abstract a()Z
.end method

.method public abstract b()I
.end method

.method public abstract c()D
.end method

.method public abstract d()I
.end method

.method public abstract e()Lwyx;
.end method

.method public abstract f()J
.end method

.method public abstract g()Lwze;
.end method

.method public abstract h()Ljava/lang/String;
.end method
