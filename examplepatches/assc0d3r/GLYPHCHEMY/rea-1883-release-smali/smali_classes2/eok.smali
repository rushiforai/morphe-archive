.class public final Leok;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/String;

.field public b:Leol;

.field public c:Ljava/util/List;

.field public d:Ljava/util/List;

.field public e:Ljava/util/List;

.field public f:Ljava/lang/String;

.field public g:Ljava/util/Map;

.field private h:I

.field private i:B


# virtual methods
.method public final a()Leol;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-byte v1, v0, Leok;->i:B

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-ne v1, v2, :cond_7

    .line 7
    .line 8
    iget v1, v0, Leok;->h:I

    .line 9
    .line 10
    iget-object v3, v0, Leok;->a:Ljava/lang/String;

    .line 11
    .line 12
    iget-object v6, v0, Leok;->b:Leol;

    .line 13
    .line 14
    iget-object v2, v0, Leok;->c:Ljava/util/List;

    .line 15
    .line 16
    iget-object v4, v0, Leok;->d:Ljava/util/List;

    .line 17
    .line 18
    iget-object v5, v0, Leok;->e:Ljava/util/List;

    .line 19
    .line 20
    iget-object v7, v0, Leok;->f:Ljava/lang/String;

    .line 21
    .line 22
    iget-object v0, v0, Leok;->g:Ljava/util/Map;

    .line 23
    .line 24
    const/4 v8, 0x0

    .line 25
    if-eqz v2, :cond_2

    .line 26
    .line 27
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 28
    .line 29
    .line 30
    move-result v9

    .line 31
    if-nez v9, :cond_2

    .line 32
    .line 33
    if-eqz v0, :cond_1

    .line 34
    .line 35
    move-object v9, v2

    .line 36
    check-cast v9, Lwyx;

    .line 37
    .line 38
    invoke-virtual {v9, v8}, Lwyx;->E(I)Lxfp;

    .line 39
    .line 40
    .line 41
    move-result-object v9

    .line 42
    :goto_0
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 43
    .line 44
    .line 45
    move-result v10

    .line 46
    if-eqz v10, :cond_2

    .line 47
    .line 48
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v10

    .line 52
    check-cast v10, Ljava/lang/String;

    .line 53
    .line 54
    invoke-interface {v0, v10}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v11

    .line 58
    if-eqz v11, :cond_0

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 62
    .line 63
    const-string v1, "Required property \'"

    .line 64
    .line 65
    const-string v2, "\' is not present in properties."

    .line 66
    .line 67
    invoke-static {v10, v1, v2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    throw v0

    .line 75
    :cond_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 76
    .line 77
    const-string v1, "Required property is set but properties are null or empty."

    .line 78
    .line 79
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    throw v0

    .line 83
    :cond_2
    move-object v9, v0

    .line 84
    new-instance v0, Leol;

    .line 85
    .line 86
    const/4 v10, 0x0

    .line 87
    if-nez v2, :cond_3

    .line 88
    .line 89
    move-object v2, v10

    .line 90
    goto :goto_1

    .line 91
    :cond_3
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    :goto_1
    if-nez v4, :cond_4

    .line 96
    .line 97
    move-object/from16 v17, v10

    .line 98
    .line 99
    goto :goto_2

    .line 100
    :cond_4
    invoke-static {v4}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 101
    .line 102
    .line 103
    move-result-object v4

    .line 104
    move-object/from16 v17, v4

    .line 105
    .line 106
    :goto_2
    if-nez v5, :cond_5

    .line 107
    .line 108
    move-object/from16 v18, v10

    .line 109
    .line 110
    goto :goto_3

    .line 111
    :cond_5
    invoke-static {v5}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 112
    .line 113
    .line 114
    move-result-object v4

    .line 115
    move-object/from16 v18, v4

    .line 116
    .line 117
    :goto_3
    if-eqz v9, :cond_6

    .line 118
    .line 119
    invoke-interface {v9}, Ljava/util/Map;->isEmpty()Z

    .line 120
    .line 121
    .line 122
    move-result v4

    .line 123
    if-nez v4, :cond_6

    .line 124
    .line 125
    new-instance v10, Landroid/os/Bundle;

    .line 126
    .line 127
    invoke-direct {v10}, Landroid/os/Bundle;-><init>()V

    .line 128
    .line 129
    .line 130
    move-object v4, v9

    .line 131
    check-cast v4, Lxei;

    .line 132
    .line 133
    invoke-virtual {v4}, Lxei;->js()Lxaf;

    .line 134
    .line 135
    .line 136
    move-result-object v4

    .line 137
    check-cast v4, Lxef;

    .line 138
    .line 139
    invoke-virtual {v4}, Lxef;->k()Lxfo;

    .line 140
    .line 141
    .line 142
    move-result-object v4

    .line 143
    :goto_4
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 144
    .line 145
    .line 146
    move-result v5

    .line 147
    if-eqz v5, :cond_6

    .line 148
    .line 149
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v5

    .line 153
    check-cast v5, Ljava/util/Map$Entry;

    .line 154
    .line 155
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v9

    .line 159
    check-cast v9, Leol;

    .line 160
    .line 161
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v5

    .line 165
    check-cast v5, Ljava/lang/String;

    .line 166
    .line 167
    new-instance v11, Landroid/os/Bundle;

    .line 168
    .line 169
    invoke-direct {v11}, Landroid/os/Bundle;-><init>()V

    .line 170
    .line 171
    .line 172
    invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

    .line 173
    .line 174
    .line 175
    move-result-object v12

    .line 176
    invoke-interface {v9, v12, v8}, Lloi;->writeToParcel(Landroid/os/Parcel;I)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v12}, Landroid/os/Parcel;->marshall()[B

    .line 180
    .line 181
    .line 182
    move-result-object v9

    .line 183
    const-string v13, "schema_data"

    .line 184
    .line 185
    invoke-virtual {v11, v13, v9}, Landroid/os/Bundle;->putByteArray(Ljava/lang/String;[B)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {v12}, Landroid/os/Parcel;->recycle()V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v10, v5, v11}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 192
    .line 193
    .line 194
    goto :goto_4

    .line 195
    :cond_6
    move-object/from16 v20, v10

    .line 196
    .line 197
    const/4 v15, 0x0

    .line 198
    const/16 v16, 0x0

    .line 199
    .line 200
    move-object v9, v2

    .line 201
    const/4 v2, 0x0

    .line 202
    const/4 v4, 0x0

    .line 203
    const/4 v5, 0x0

    .line 204
    move-object/from16 v19, v7

    .line 205
    .line 206
    const/4 v7, 0x0

    .line 207
    const/4 v8, 0x0

    .line 208
    const/4 v10, 0x0

    .line 209
    const/4 v11, 0x0

    .line 210
    const/4 v12, 0x0

    .line 211
    const/4 v13, 0x0

    .line 212
    const/4 v14, 0x0

    .line 213
    invoke-direct/range {v0 .. v20}, Leol;-><init>(ILjava/lang/String;Ljava/lang/String;Ljava/lang/Boolean;Ljava/util/List;Leol;Ljava/lang/Long;Ljava/lang/Long;Ljava/util/List;Ljava/lang/Long;Ljava/lang/Long;Ljava/lang/Double;Ljava/lang/Double;Ljava/lang/Long;Ljava/lang/Long;Ljava/lang/String;Ljava/util/List;Ljava/util/List;Ljava/lang/String;Landroid/os/Bundle;)V

    .line 214
    .line 215
    .line 216
    return-object v0

    .line 217
    :cond_7
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 218
    .line 219
    const-string v1, "Missing required properties: type"

    .line 220
    .line 221
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 222
    .line 223
    .line 224
    throw v0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    iput p1, p0, Leok;->h:I

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    iput-byte p1, p0, Leok;->i:B

    .line 5
    .line 6
    return-void
.end method
