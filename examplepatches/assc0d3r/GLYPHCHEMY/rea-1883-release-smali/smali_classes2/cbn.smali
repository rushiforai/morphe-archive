.class public final Lcbn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcbi;


# instance fields
.field private final a:Lcbs;

.field private final b:Ljava/util/HashMap;

.field private final c:Ljava/util/HashMap;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lcbs;

    .line 5
    .line 6
    invoke-direct {v0}, Lcbs;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lcbn;->a:Lcbs;

    .line 10
    .line 11
    new-instance v0, Ljava/util/HashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lcbn;->b:Ljava/util/HashMap;

    .line 17
    .line 18
    new-instance v0, Ljava/util/HashMap;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lcbn;->c:Ljava/util/HashMap;

    .line 24
    .line 25
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 15

    .line 1
    iget-object v0, p0, Lcbn;->c:Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    const-string v3, "next(...)"

    .line 16
    .line 17
    if-eqz v2, :cond_2

    .line 18
    .line 19
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    check-cast v2, Lcbj;

    .line 27
    .line 28
    iget-object v3, p0, Lcbn;->b:Ljava/util/HashMap;

    .line 29
    .line 30
    invoke-virtual {v3, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    check-cast v3, Lni;

    .line 35
    .line 36
    if-eqz v3, :cond_1

    .line 37
    .line 38
    const/4 v4, -0x1

    .line 39
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 40
    .line 41
    .line 42
    move-result-object v5

    .line 43
    invoke-static {v0, v2, v5}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v5

    .line 47
    const-string v6, "getOrDefault(...)"

    .line 48
    .line 49
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    check-cast v5, Ljava/lang/Number;

    .line 53
    .line 54
    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    .line 55
    .line 56
    .line 57
    move-result v14

    .line 58
    if-eq v14, v4, :cond_1

    .line 59
    .line 60
    const/4 v4, 0x4

    .line 61
    if-eq v14, v4, :cond_0

    .line 62
    .line 63
    const/4 v4, 0x7

    .line 64
    if-eq v14, v4, :cond_0

    .line 65
    .line 66
    iget v4, v3, Lni;->a:I

    .line 67
    .line 68
    iget v5, v3, Lni;->b:I

    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_0
    iget v4, v3, Lni;->b:I

    .line 72
    .line 73
    iget v5, v3, Lni;->a:I

    .line 74
    .line 75
    :goto_1
    move v12, v4

    .line 76
    move v13, v5

    .line 77
    iget-object v4, p0, Lcbn;->a:Lcbs;

    .line 78
    .line 79
    sget-object v5, Lcbo;->a:Landroid/hardware/HardwareBuffer;

    .line 80
    .line 81
    invoke-static {v2}, Lbor;->i(Lcbj;)Lcbt;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    iget v10, v3, Lni;->a:I

    .line 86
    .line 87
    iget v11, v3, Lni;->b:I

    .line 88
    .line 89
    sget-object v5, Landroidx/graphics/surface/JniBindings;->Companion:Landroidx/graphics/surface/JniBindings$Companion;

    .line 90
    .line 91
    iget-wide v6, v4, Lcbs;->a:J

    .line 92
    .line 93
    iget-wide v8, v2, Lcbt;->a:J

    .line 94
    .line 95
    invoke-virtual/range {v5 .. v14}, Landroidx/graphics/surface/JniBindings$Companion;->nSetGeometry(JJIIIII)V

    .line 96
    .line 97
    .line 98
    :cond_1
    goto :goto_0

    .line 99
    :cond_2
    new-instance v1, Ljava/util/ArrayList;

    .line 100
    .line 101
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 102
    .line 103
    .line 104
    iget-object v2, p0, Lcbn;->b:Ljava/util/HashMap;

    .line 105
    .line 106
    invoke-virtual {v2}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 107
    .line 108
    .line 109
    move-result-object v4

    .line 110
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 111
    .line 112
    .line 113
    move-result-object v4

    .line 114
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 115
    .line 116
    .line 117
    move-result v5

    .line 118
    if-eqz v5, :cond_5

    .line 119
    .line 120
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v5

    .line 124
    invoke-static {v5, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    check-cast v5, Lcbj;

    .line 128
    .line 129
    instance-of v6, v5, Lcbo;

    .line 130
    .line 131
    if-eqz v6, :cond_3

    .line 132
    .line 133
    move-object v6, v5

    .line 134
    check-cast v6, Lcbo;

    .line 135
    .line 136
    goto :goto_3

    .line 137
    :cond_3
    const/4 v6, 0x0

    .line 138
    :goto_3
    if-eqz v6, :cond_4

    .line 139
    .line 140
    invoke-virtual {v2, v5}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v5

    .line 144
    check-cast v5, Lni;

    .line 145
    .line 146
    if-eqz v5, :cond_4

    .line 147
    .line 148
    iget-object v5, v5, Lni;->c:Ljava/lang/Object;

    .line 149
    .line 150
    new-instance v7, Lcbl;

    .line 151
    .line 152
    invoke-direct {v7, v6, v5}, Lcbl;-><init>(Lcbo;Lacxs;)V

    .line 153
    .line 154
    .line 155
    invoke-interface {v1, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    :cond_4
    goto :goto_2

    .line 159
    :cond_5
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 160
    .line 161
    .line 162
    move-result v3

    .line 163
    if-lez v3, :cond_6

    .line 164
    .line 165
    new-instance v3, Lcbm;

    .line 166
    .line 167
    invoke-direct {v3, v1}, Lcbm;-><init>(Ljava/util/List;)V

    .line 168
    .line 169
    .line 170
    iget-object v1, p0, Lcbn;->a:Lcbs;

    .line 171
    .line 172
    sget-object v4, Landroidx/graphics/surface/JniBindings;->Companion:Landroidx/graphics/surface/JniBindings$Companion;

    .line 173
    .line 174
    iget-wide v5, v1, Lcbs;->a:J

    .line 175
    .line 176
    invoke-virtual {v4, v5, v6, v3}, Landroidx/graphics/surface/JniBindings$Companion;->nTransactionSetOnComplete(JLandroidx/graphics/surface/SurfaceControlCompat$TransactionCompletedListener;)V

    .line 177
    .line 178
    .line 179
    :cond_6
    invoke-virtual {v2}, Ljava/util/HashMap;->clear()V

    .line 180
    .line 181
    .line 182
    invoke-virtual {v0}, Ljava/util/HashMap;->clear()V

    .line 183
    .line 184
    .line 185
    iget-object p0, p0, Lcbn;->a:Lcbs;

    .line 186
    .line 187
    sget-object v0, Landroidx/graphics/surface/JniBindings;->Companion:Landroidx/graphics/surface/JniBindings$Companion;

    .line 188
    .line 189
    iget-wide v1, p0, Lcbs;->a:J

    .line 190
    .line 191
    invoke-virtual {v0, v1, v2}, Landroidx/graphics/surface/JniBindings$Companion;->nTransactionApply(J)V

    .line 192
    .line 193
    .line 194
    return-void
.end method

.method public final b(Lcbj;Landroid/hardware/HardwareBuffer;Lcby;Lacxs;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lcbn;->b:Ljava/util/HashMap;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    new-instance v1, Lni;

    .line 6
    .line 7
    invoke-static {p2}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/hardware/HardwareBuffer;)I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    invoke-static {p2}, Lck$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/hardware/HardwareBuffer;)I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    const/4 v4, 0x0

    .line 16
    invoke-direct {v1, v2, v3, p4, v4}, Lni;-><init>(IILacxs;[B)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, p1, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p4

    .line 23
    check-cast p4, Lni;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    invoke-virtual {v0, p1}, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p4

    .line 30
    check-cast p4, Lni;

    .line 31
    .line 32
    :goto_0
    if-eqz p4, :cond_1

    .line 33
    .line 34
    iget-object p4, p4, Lni;->c:Ljava/lang/Object;

    .line 35
    .line 36
    if-eqz p4, :cond_1

    .line 37
    .line 38
    sget-object v0, Lcbo;->b:Lcbw;

    .line 39
    .line 40
    invoke-interface {p4, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    :cond_1
    if-nez p2, :cond_2

    .line 44
    .line 45
    sget-object p2, Lcbo;->a:Landroid/hardware/HardwareBuffer;

    .line 46
    .line 47
    :cond_2
    iget-object p0, p0, Lcbn;->a:Lcbs;

    .line 48
    .line 49
    if-nez p3, :cond_3

    .line 50
    .line 51
    sget-object p3, Lcbo;->a:Landroid/hardware/HardwareBuffer;

    .line 52
    .line 53
    invoke-static {p1}, Lbor;->i(Lcbj;)Lcbt;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    new-instance p3, Landroidx/hardware/SyncFenceV19;

    .line 58
    .line 59
    const/4 p4, -0x1

    .line 60
    invoke-direct {p3, p4}, Landroidx/hardware/SyncFenceV19;-><init>(I)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {p0, p1, p2, p3}, Lcbs;->b(Lcbt;Landroid/hardware/HardwareBuffer;Landroidx/hardware/SyncFenceV19;)V

    .line 64
    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_3
    sget-object p4, Lcbo;->a:Landroid/hardware/HardwareBuffer;

    .line 68
    .line 69
    invoke-static {p1}, Lbor;->i(Lcbj;)Lcbt;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    instance-of p4, p3, Landroidx/hardware/SyncFenceV19;

    .line 74
    .line 75
    if-eqz p4, :cond_4

    .line 76
    .line 77
    check-cast p3, Landroidx/hardware/SyncFenceV19;

    .line 78
    .line 79
    invoke-virtual {p0, p1, p2, p3}, Lcbs;->b(Lcbt;Landroid/hardware/HardwareBuffer;Landroidx/hardware/SyncFenceV19;)V

    .line 80
    .line 81
    .line 82
    :goto_1
    return-void

    .line 83
    :cond_4
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 84
    .line 85
    const-string p1, "Expected SyncFenceCompat implementation for API level 19"

    .line 86
    .line 87
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    throw p0
.end method

.method public final synthetic c(Lcbj;I)V
    .locals 6

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1f

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lcbn;->a:Lcbs;

    .line 8
    .line 9
    sget-object v0, Lcbo;->a:Landroid/hardware/HardwareBuffer;

    .line 10
    .line 11
    invoke-static {p1}, Lbor;->i(Lcbj;)Lcbt;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    sget-object v0, Landroidx/graphics/surface/JniBindings;->Companion:Landroidx/graphics/surface/JniBindings$Companion;

    .line 16
    .line 17
    iget-wide v1, p0, Lcbs;->a:J

    .line 18
    .line 19
    iget-wide v3, p1, Lcbt;->a:J

    .line 20
    .line 21
    move v5, p2

    .line 22
    invoke-virtual/range {v0 .. v5}, Landroidx/graphics/surface/JniBindings$Companion;->nSetBufferTransform(JJI)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    move v5, p2

    .line 27
    iget-object p0, p0, Lcbn;->c:Ljava/util/HashMap;

    .line 28
    .line 29
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    invoke-interface {p0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    :goto_0
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Lcbn;->a:Lcbs;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcbs;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic d(Lcbj;)V
    .locals 8

    .line 1
    sget-object v0, Lcbo;->a:Landroid/hardware/HardwareBuffer;

    .line 2
    .line 3
    invoke-static {p1}, Lbor;->i(Lcbj;)Lcbt;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    sget-object v0, Landroidx/graphics/surface/JniBindings;->Companion:Landroidx/graphics/surface/JniBindings$Companion;

    .line 8
    .line 9
    iget-object p0, p0, Lcbn;->a:Lcbs;

    .line 10
    .line 11
    iget-wide v1, p0, Lcbs;->a:J

    .line 12
    .line 13
    iget-wide v3, p1, Lcbt;->a:J

    .line 14
    .line 15
    const/4 v6, 0x0

    .line 16
    const/4 v7, 0x0

    .line 17
    const/high16 v5, 0x447a0000    # 1000.0f

    .line 18
    .line 19
    invoke-virtual/range {v0 .. v7}, Landroidx/graphics/surface/JniBindings$Companion;->nSetFrameRate(JJFII)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public final e(Lcbj;)V
    .locals 6

    .line 1
    sget-object v0, Lcbo;->a:Landroid/hardware/HardwareBuffer;

    .line 2
    .line 3
    invoke-static {p1}, Lbor;->i(Lcbj;)Lcbt;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    sget-object v0, Landroidx/graphics/surface/JniBindings;->Companion:Landroidx/graphics/surface/JniBindings$Companion;

    .line 8
    .line 9
    iget-object p0, p0, Lcbn;->a:Lcbs;

    .line 10
    .line 11
    iget-wide v1, p0, Lcbs;->a:J

    .line 12
    .line 13
    iget-wide v3, p1, Lcbt;->a:J

    .line 14
    .line 15
    const v5, 0x7fffffff

    .line 16
    .line 17
    .line 18
    invoke-virtual/range {v0 .. v5}, Landroidx/graphics/surface/JniBindings$Companion;->nSetZOrder(JJI)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final f(Lcbj;Z)V
    .locals 6

    .line 1
    sget-object v0, Lcbo;->a:Landroid/hardware/HardwareBuffer;

    .line 2
    .line 3
    invoke-static {p1}, Lbor;->i(Lcbj;)Lcbt;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    sget-object v0, Landroidx/graphics/surface/JniBindings;->Companion:Landroidx/graphics/surface/JniBindings$Companion;

    .line 8
    .line 9
    iget-object p0, p0, Lcbn;->a:Lcbs;

    .line 10
    .line 11
    iget-wide v1, p0, Lcbs;->a:J

    .line 12
    .line 13
    iget-wide v3, p1, Lcbt;->a:J

    .line 14
    .line 15
    move v5, p2

    .line 16
    invoke-virtual/range {v0 .. v5}, Landroidx/graphics/surface/JniBindings$Companion;->nSetVisibility(JJB)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final g(Lcbj;)V
    .locals 7

    .line 1
    sget-object v0, Lcbo;->a:Landroid/hardware/HardwareBuffer;

    .line 2
    .line 3
    invoke-static {p1}, Lbor;->i(Lcbj;)Lcbt;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    sget-object v0, Landroidx/graphics/surface/JniBindings;->Companion:Landroidx/graphics/surface/JniBindings$Companion;

    .line 8
    .line 9
    iget-object p0, p0, Lcbn;->a:Lcbs;

    .line 10
    .line 11
    iget-wide v1, p0, Lcbs;->a:J

    .line 12
    .line 13
    iget-wide v3, p1, Lcbt;->a:J

    .line 14
    .line 15
    const-wide/16 v5, 0x0

    .line 16
    .line 17
    invoke-virtual/range {v0 .. v6}, Landroidx/graphics/surface/JniBindings$Companion;->nTransactionReparent(JJJ)V

    .line 18
    .line 19
    .line 20
    return-void
.end method
