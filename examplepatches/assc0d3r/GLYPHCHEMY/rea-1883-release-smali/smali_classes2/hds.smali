.class public final synthetic Lhds;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbms;


# instance fields
.field public final synthetic a:[Lhdn;

.field public final synthetic b:J


# direct methods
.method public synthetic constructor <init>([Lhdn;J)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhds;->a:[Lhdn;

    .line 5
    .line 6
    iput-wide p2, p0, Lhds;->b:J

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 10

    .line 1
    check-cast p1, Lhdo;

    .line 2
    .line 3
    sget v0, Lhdt;->b:I

    .line 4
    .line 5
    new-instance v0, Ljava/util/ArrayList;

    .line 6
    .line 7
    iget-object v1, p1, Lhdo;->b:Laaxu;

    .line 8
    .line 9
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 10
    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    move v2, v1

    .line 14
    :goto_0
    iget-object v3, p0, Lhds;->a:[Lhdn;

    .line 15
    .line 16
    array-length v4, v3

    .line 17
    const/4 v5, 0x1

    .line 18
    if-ge v2, v4, :cond_1

    .line 19
    .line 20
    iget-wide v6, p0, Lhds;->b:J

    .line 21
    .line 22
    aget-object v3, v3, v2

    .line 23
    .line 24
    new-instance v4, Lhdr;

    .line 25
    .line 26
    invoke-direct {v4, v3, v1}, Lhdr;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    invoke-static {v0, v4}, Lwcs;->ar(Ljava/lang/Iterable;Lwrm;)I

    .line 30
    .line 31
    .line 32
    move-result v4

    .line 33
    if-ltz v4, :cond_0

    .line 34
    .line 35
    invoke-interface {v0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    check-cast v3, Lhdl;

    .line 40
    .line 41
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 42
    .line 43
    .line 44
    move-result-object v8

    .line 45
    iget v3, v3, Lhdl;->d:I

    .line 46
    .line 47
    add-int/2addr v3, v5

    .line 48
    invoke-virtual {v8}, Laawz;->O()V

    .line 49
    .line 50
    .line 51
    iget-object v5, v8, Laawz;->b:Laaxe;

    .line 52
    .line 53
    check-cast v5, Lhdl;

    .line 54
    .line 55
    iget v9, v5, Lhdl;->b:I

    .line 56
    .line 57
    or-int/lit8 v9, v9, 0x2

    .line 58
    .line 59
    iput v9, v5, Lhdl;->b:I

    .line 60
    .line 61
    iput v3, v5, Lhdl;->d:I

    .line 62
    .line 63
    invoke-virtual {v8}, Laawz;->O()V

    .line 64
    .line 65
    .line 66
    iget-object v3, v8, Laawz;->b:Laaxe;

    .line 67
    .line 68
    check-cast v3, Lhdl;

    .line 69
    .line 70
    iget v5, v3, Lhdl;->b:I

    .line 71
    .line 72
    or-int/lit8 v5, v5, 0x4

    .line 73
    .line 74
    iput v5, v3, Lhdl;->b:I

    .line 75
    .line 76
    iput-wide v6, v3, Lhdl;->e:J

    .line 77
    .line 78
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    check-cast v3, Lhdl;

    .line 83
    .line 84
    invoke-interface {v0, v4, v3}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_0
    sget-object v4, Lhdl;->a:Lhdl;

    .line 89
    .line 90
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    invoke-virtual {v4}, Laawz;->O()V

    .line 95
    .line 96
    .line 97
    iget-object v8, v4, Laawz;->b:Laaxe;

    .line 98
    .line 99
    check-cast v8, Lhdl;

    .line 100
    .line 101
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    iput-object v3, v8, Lhdl;->c:Lhdn;

    .line 105
    .line 106
    iget v3, v8, Lhdl;->b:I

    .line 107
    .line 108
    or-int/2addr v3, v5

    .line 109
    iput v3, v8, Lhdl;->b:I

    .line 110
    .line 111
    invoke-virtual {v4}, Laawz;->O()V

    .line 112
    .line 113
    .line 114
    iget-object v3, v4, Laawz;->b:Laaxe;

    .line 115
    .line 116
    check-cast v3, Lhdl;

    .line 117
    .line 118
    iget v8, v3, Lhdl;->b:I

    .line 119
    .line 120
    or-int/lit8 v8, v8, 0x2

    .line 121
    .line 122
    iput v8, v3, Lhdl;->b:I

    .line 123
    .line 124
    iput v5, v3, Lhdl;->d:I

    .line 125
    .line 126
    invoke-virtual {v4}, Laawz;->O()V

    .line 127
    .line 128
    .line 129
    iget-object v3, v4, Laawz;->b:Laaxe;

    .line 130
    .line 131
    check-cast v3, Lhdl;

    .line 132
    .line 133
    iget v5, v3, Lhdl;->b:I

    .line 134
    .line 135
    or-int/lit8 v5, v5, 0x4

    .line 136
    .line 137
    iput v5, v3, Lhdl;->b:I

    .line 138
    .line 139
    iput-wide v6, v3, Lhdl;->e:J

    .line 140
    .line 141
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 142
    .line 143
    .line 144
    move-result-object v3

    .line 145
    check-cast v3, Lhdl;

    .line 146
    .line 147
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 148
    .line 149
    .line 150
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 151
    .line 152
    goto/16 :goto_0

    .line 153
    .line 154
    :cond_1
    new-instance p0, Lica;

    .line 155
    .line 156
    invoke-direct {p0, v5}, Lica;-><init>(I)V

    .line 157
    .line 158
    .line 159
    invoke-static {v0, p0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    invoke-virtual {p0}, Laawz;->O()V

    .line 167
    .line 168
    .line 169
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 170
    .line 171
    check-cast p1, Lhdo;

    .line 172
    .line 173
    sget-object v1, Laayr;->a:Laayr;

    .line 174
    .line 175
    iput-object v1, p1, Lhdo;->b:Laaxu;

    .line 176
    .line 177
    invoke-virtual {p0}, Laawz;->O()V

    .line 178
    .line 179
    .line 180
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 181
    .line 182
    check-cast p1, Lhdo;

    .line 183
    .line 184
    iget-object v1, p1, Lhdo;->b:Laaxu;

    .line 185
    .line 186
    invoke-interface {v1}, Laaxu;->c()Z

    .line 187
    .line 188
    .line 189
    move-result v2

    .line 190
    if-nez v2, :cond_2

    .line 191
    .line 192
    invoke-static {v1}, Laaxe;->E(Laaxu;)Laaxu;

    .line 193
    .line 194
    .line 195
    move-result-object v1

    .line 196
    iput-object v1, p1, Lhdo;->b:Laaxu;

    .line 197
    .line 198
    :cond_2
    iget-object p1, p1, Lhdo;->b:Laaxu;

    .line 199
    .line 200
    invoke-static {v0, p1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 201
    .line 202
    .line 203
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    check-cast p0, Lhdo;

    .line 208
    .line 209
    return-object p0
.end method
