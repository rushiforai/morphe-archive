.class public final synthetic Loax;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpdx;


# instance fields
.field public final synthetic a:Loaz;

.field public final synthetic b:Lskw;


# direct methods
.method public synthetic constructor <init>(Loaz;Lskw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loax;->a:Loaz;

    .line 5
    .line 6
    iput-object p2, p0, Loax;->b:Lskw;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lqge;)V
    .locals 12

    .line 1
    if-eqz p2, :cond_5

    .line 2
    .line 3
    sget-object p1, Lobb;->a:Lwyx;

    .line 4
    .line 5
    new-instance p1, Ljava/util/HashMap;

    .line 6
    .line 7
    invoke-direct {p1}, Ljava/util/HashMap;-><init>()V

    .line 8
    .line 9
    .line 10
    sget-object p3, Lqgi;->b:Lqgi;

    .line 11
    .line 12
    const v0, 0x7f0b021e

    .line 13
    .line 14
    .line 15
    invoke-virtual {p2, p3, v0}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->a(Lqgi;I)Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 16
    .line 17
    .line 18
    move-result-object p2

    .line 19
    if-eqz p2, :cond_4

    .line 20
    .line 21
    const/4 p3, 0x0

    .line 22
    move v0, p3

    .line 23
    :goto_0
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 24
    .line 25
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 26
    .line 27
    invoke-virtual {v1}, Landroid/util/SparseArray;->size()I

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    if-ge v0, v2, :cond_4

    .line 32
    .line 33
    invoke-virtual {v1, v0}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    check-cast v1, Lqhc;

    .line 38
    .line 39
    sget-object v2, Lobb;->a:Lwyx;

    .line 40
    .line 41
    move-object v3, v2

    .line 42
    check-cast v3, Lxed;

    .line 43
    .line 44
    iget v3, v3, Lxed;->d:I

    .line 45
    .line 46
    move v4, p3

    .line 47
    :goto_1
    if-ge v4, v3, :cond_3

    .line 48
    .line 49
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    check-cast v5, Ljava/lang/Long;

    .line 54
    .line 55
    invoke-virtual {v5}, Ljava/lang/Long;->longValue()J

    .line 56
    .line 57
    .line 58
    move-result-wide v5

    .line 59
    invoke-virtual {v1, v5, v6}, Lqhc;->b(J)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    check-cast v5, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 64
    .line 65
    if-eqz v5, :cond_2

    .line 66
    .line 67
    iget-object v6, v5, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g:Lwyx;

    .line 68
    .line 69
    invoke-virtual {v6}, Lwyx;->isEmpty()Z

    .line 70
    .line 71
    .line 72
    move-result v7

    .line 73
    const/4 v8, 0x0

    .line 74
    if-nez v7, :cond_0

    .line 75
    .line 76
    invoke-virtual {v6, p3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    check-cast v7, Ljava/lang/CharSequence;

    .line 81
    .line 82
    invoke-interface {v7}, Ljava/lang/CharSequence;->length()I

    .line 83
    .line 84
    .line 85
    move-result v7

    .line 86
    if-eqz v7, :cond_0

    .line 87
    .line 88
    invoke-virtual {v6, p3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v6

    .line 92
    check-cast v6, Ljava/lang/CharSequence;

    .line 93
    .line 94
    invoke-interface {v6}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v8

    .line 98
    :cond_0
    invoke-static {v8}, Lobb;->a(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    move-result v6

    .line 102
    if-eqz v6, :cond_2

    .line 103
    .line 104
    iget-object v5, v5, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 105
    .line 106
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 107
    .line 108
    .line 109
    move-result v6

    .line 110
    move v7, p3

    .line 111
    :goto_2
    if-ge v7, v6, :cond_2

    .line 112
    .line 113
    invoke-interface {v5, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v9

    .line 117
    check-cast v9, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 118
    .line 119
    iget-object v10, v9, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 120
    .line 121
    if-eqz v10, :cond_1

    .line 122
    .line 123
    sget-object v11, Lqdz;->b:Lqdz;

    .line 124
    .line 125
    if-ne v10, v11, :cond_1

    .line 126
    .line 127
    iget-object v5, v9, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 128
    .line 129
    invoke-static {v5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 130
    .line 131
    .line 132
    move-result-object v5

    .line 133
    new-instance v6, Lnuz;

    .line 134
    .line 135
    const/4 v7, 0x6

    .line 136
    invoke-direct {v6, v7}, Lnuz;-><init>(I)V

    .line 137
    .line 138
    .line 139
    invoke-interface {v5, v6}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 140
    .line 141
    .line 142
    move-result-object v5

    .line 143
    new-instance v6, Lnve;

    .line 144
    .line 145
    invoke-direct {v6, v7}, Lnve;-><init>(I)V

    .line 146
    .line 147
    .line 148
    invoke-interface {v5, v6}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 149
    .line 150
    .line 151
    move-result-object v5

    .line 152
    sget-object v6, Lwwd;->a:Lj$/util/stream/Collector;

    .line 153
    .line 154
    invoke-interface {v5, v6}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v5

    .line 158
    check-cast v5, Lwyx;

    .line 159
    .line 160
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 161
    .line 162
    .line 163
    move-result v6

    .line 164
    if-nez v6, :cond_2

    .line 165
    .line 166
    invoke-interface {p1, v8, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    goto :goto_3

    .line 170
    :cond_1
    add-int/lit8 v7, v7, 0x1

    .line 171
    .line 172
    goto :goto_2

    .line 173
    :cond_2
    :goto_3
    add-int/lit8 v4, v4, 0x1

    .line 174
    .line 175
    goto :goto_1

    .line 176
    :cond_3
    add-int/lit8 v0, v0, 0x1

    .line 177
    .line 178
    goto/16 :goto_0

    .line 179
    .line 180
    :cond_4
    iget-object p2, p0, Loax;->b:Lskw;

    .line 181
    .line 182
    iget-object p0, p0, Loax;->a:Loaz;

    .line 183
    .line 184
    iput-object p1, p0, Loaz;->d:Ljava/util/Map;

    .line 185
    .line 186
    iget-object p1, p0, Loaz;->d:Ljava/util/Map;

    .line 187
    .line 188
    iget-object p0, p0, Loaz;->b:Landroid/util/LruCache;

    .line 189
    .line 190
    invoke-virtual {p0, p2, p1}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    :cond_5
    return-void
.end method
