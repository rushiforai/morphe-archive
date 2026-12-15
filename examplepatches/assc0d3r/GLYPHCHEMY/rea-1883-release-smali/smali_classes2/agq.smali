.class public Lagq;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>([B[B)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance p0, Ljava/util/LinkedHashMap;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance p0, Ljava/util/LinkedHashSet;

    .line 10
    .line 11
    invoke-direct {p0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public static a(Ljava/lang/StringBuilder;Ljava/lang/String;Ljava/util/Map;)V
    .locals 4

    .line 1
    invoke-interface {p2}, Ljava/util/Map;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const-string p2, ": (None)\n"

    .line 8
    .line 9
    invoke-virtual {p1, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :cond_0
    const-string v0, "\n"

    .line 18
    .line 19
    invoke-virtual {p1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 24
    .line 25
    .line 26
    new-instance p1, Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-interface {p2}, Ljava/util/Map;->size()I

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    invoke-direct {p1, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 33
    .line 34
    .line 35
    invoke-interface {p2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    invoke-interface {p2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    if-eqz v0, :cond_4

    .line 48
    .line 49
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    check-cast v0, Ljava/util/Map$Entry;

    .line 54
    .line 55
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    instance-of v2, v1, Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 60
    .line 61
    const-string v3, "getName(...)"

    .line 62
    .line 63
    if-eqz v2, :cond_1

    .line 64
    .line 65
    check-cast v1, Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 66
    .line 67
    invoke-virtual {v1}, Landroid/hardware/camera2/CameraCharacteristics$Key;->getName()Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    goto :goto_1

    .line 75
    :cond_1
    instance-of v2, v1, Landroid/hardware/camera2/CaptureRequest$Key;

    .line 76
    .line 77
    if-eqz v2, :cond_2

    .line 78
    .line 79
    check-cast v1, Landroid/hardware/camera2/CaptureRequest$Key;

    .line 80
    .line 81
    invoke-virtual {v1}, Landroid/hardware/camera2/CaptureRequest$Key;->getName()Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_2
    instance-of v2, v1, Landroid/hardware/camera2/CaptureResult$Key;

    .line 90
    .line 91
    if-eqz v2, :cond_3

    .line 92
    .line 93
    check-cast v1, Landroid/hardware/camera2/CaptureResult$Key;

    .line 94
    .line 95
    invoke-virtual {v1}, Landroid/hardware/camera2/CaptureResult$Key;->getName()Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_3
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    :goto_1
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    invoke-static {v0}, Lagq;->b(Ljava/lang/Object;)Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    new-instance v2, Lactk;

    .line 116
    .line 117
    invoke-direct {v2, v1, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 118
    .line 119
    .line 120
    invoke-interface {p1, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 121
    .line 122
    .line 123
    goto :goto_0

    .line 124
    :cond_4
    new-instance p2, Lagm;

    .line 125
    .line 126
    const/4 v0, 0x0

    .line 127
    invoke-direct {p2, v0}, Lagm;-><init>(I)V

    .line 128
    .line 129
    .line 130
    invoke-static {p1, p2}, Lzws;->ba(Ljava/lang/Iterable;Ljava/util/Comparator;)Ljava/util/List;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 139
    .line 140
    .line 141
    move-result p2

    .line 142
    if-eqz p2, :cond_5

    .line 143
    .line 144
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object p2

    .line 148
    check-cast p2, Lactk;

    .line 149
    .line 150
    iget-object v0, p2, Lactk;->a:Ljava/lang/Object;

    .line 151
    .line 152
    check-cast v0, Ljava/lang/String;

    .line 153
    .line 154
    const/16 v1, 0x32

    .line 155
    .line 156
    invoke-static {v0, v1}, Lacyo;->au(Ljava/lang/String;I)Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    iget-object p2, p2, Lactk;->b:Ljava/lang/Object;

    .line 161
    .line 162
    new-instance v1, Ljava/lang/StringBuilder;

    .line 163
    .line 164
    const-string v2, "  "

    .line 165
    .line 166
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 170
    .line 171
    .line 172
    const/16 v0, 0x20

    .line 173
    .line 174
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 175
    .line 176
    .line 177
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 178
    .line 179
    .line 180
    const/16 p2, 0xa

    .line 181
    .line 182
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 183
    .line 184
    .line 185
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object p2

    .line 189
    invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 190
    .line 191
    .line 192
    goto :goto_2

    .line 193
    :cond_5
    return-void
.end method

.method public static b(Ljava/lang/Object;)Ljava/lang/String;
    .locals 4

    .line 1
    instance-of v0, p0, [Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, [Ljava/lang/Object;

    .line 6
    .line 7
    new-instance v0, Lpl;

    .line 8
    .line 9
    const/16 v1, 0x9

    .line 10
    .line 11
    invoke-direct {v0, v1}, Lpl;-><init>(I)V

    .line 12
    .line 13
    .line 14
    const-string v1, "]"

    .line 15
    .line 16
    const/16 v2, 0x19

    .line 17
    .line 18
    const-string v3, "["

    .line 19
    .line 20
    invoke-static {p0, v3, v1, v0, v2}, Lacsp;->J([Ljava/lang/Object;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    :goto_0
    return-object p0
.end method

.method public static c(Ljava/lang/Object;Ljava/util/Collection;)Z
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-interface {p1, p0}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x1

    .line 9
    :goto_0
    return p0
.end method

.method public static synthetic d(Laib;)V
    .locals 1

    .line 1
    iget-object p0, p0, Laib;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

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
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Laic;

    .line 23
    .line 24
    invoke-static {v0}, Lagq;->e(Laic;)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    return-void
.end method

.method public static synthetic e(Laic;)V
    .locals 4

    .line 1
    iget-object v0, p0, Laic;->e:Ladby;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 5
    .line 6
    .line 7
    new-instance v1, Labj;

    .line 8
    .line 9
    const/4 v2, 0x3

    .line 10
    const/4 v3, 0x2

    .line 11
    invoke-direct {v1, v2, v0, v3}, Labj;-><init>(ILadco;I)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Laic;->d:Ladby;

    .line 15
    .line 16
    invoke-virtual {p0, v1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public static f(Ljava/util/concurrent/CopyOnWriteArrayList;II)Ljava/lang/Object;
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p2, :cond_1

    .line 3
    .line 4
    rem-int/2addr p1, p2

    .line 5
    if-gez p1, :cond_0

    .line 6
    .line 7
    add-int/2addr p1, p2

    .line 8
    :cond_0
    :try_start_0
    invoke-virtual {p0, p1}, Ljava/util/concurrent/CopyOnWriteArrayList;->get(I)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 12
    :catch_0
    :cond_1
    return-object v0
.end method

.method public static g()I
    .locals 1

    .line 1
    sget-object v0, Laih;->e:Ladbe;

    .line 2
    .line 3
    invoke-virtual {v0}, Ladbe;->c()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    return v0
.end method

.method public static h(Ljava/util/Map;)Lacxs;
    .locals 2

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ladp;

    .line 7
    .line 8
    const/4 v1, 0x4

    .line 9
    invoke-direct {v0, p0, v1}, Ladp;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method public static i(Lsl;Ladci;Lacxw;)V
    .locals 2

    .line 1
    new-instance v0, Lagp;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p0, p2, v1}, Lagp;-><init>(Lsl;Lacxw;Lacvx;)V

    .line 5
    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    const/4 p2, 0x4

    .line 9
    invoke-static {p1, v1, p2, v0, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public static j(JLadba;)J
    .locals 2

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    iget-wide v0, p2, Ladba;->a:J

    .line 4
    .line 5
    invoke-static {p0, p1, v0, v1}, Ladba;->b(JJ)I

    .line 6
    .line 7
    .line 8
    move-result p2

    .line 9
    if-ltz p2, :cond_0

    .line 10
    .line 11
    move-wide p0, v0

    .line 12
    :cond_0
    return-wide p0
.end method

.method public static k(ZI)Z
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_1

    .line 3
    .line 4
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 5
    .line 6
    const/16 v1, 0x1d

    .line 7
    .line 8
    if-lt p0, v1, :cond_1

    .line 9
    .line 10
    const/16 v1, 0x21

    .line 11
    .line 12
    if-ge p0, v1, :cond_1

    .line 13
    .line 14
    const/4 p0, 0x1

    .line 15
    invoke-static {p1, p0}, Lrfl;->T(II)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    const/4 v1, 0x2

    .line 22
    invoke-static {p1, v1}, Lrfl;->T(II)Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-nez v1, :cond_0

    .line 27
    .line 28
    const/4 v1, 0x6

    .line 29
    invoke-static {p1, v1}, Lrfl;->T(II)Z

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    if-eqz p1, :cond_1

    .line 34
    .line 35
    :cond_0
    move v0, p0

    .line 36
    :cond_1
    return v0
.end method

.method public static synthetic l(I)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_4

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_3

    .line 6
    .line 7
    const/4 v0, 0x3

    .line 8
    if-eq p0, v0, :cond_2

    .line 9
    .line 10
    const/4 v0, 0x4

    .line 11
    if-eq p0, v0, :cond_1

    .line 12
    .line 13
    const/4 v0, 0x5

    .line 14
    if-eq p0, v0, :cond_0

    .line 15
    .line 16
    const-string p0, "CAMERA2_EXCEPTION"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const-string p0, "CAMERA2_ERROR"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    const-string p0, "CAMERA2_DISCONNECTED"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_2
    const-string p0, "CAMERA2_CLOSED"

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_3
    const-string p0, "APP_DISCONNECTED"

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_4
    const-string p0, "APP_CLOSED"

    .line 32
    .line 33
    :goto_0
    return-object p0
.end method

.method public static synthetic m(I)Ljava/lang/String;
    .locals 0

    .line 1
    packed-switch p0, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    const-string p0, "null"

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :pswitch_0
    const-string p0, "CLOSED"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :pswitch_1
    const-string p0, "CLOSING"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :pswitch_2
    const-string p0, "STARTED"

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :pswitch_3
    const-string p0, "CREATED"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :pswitch_4
    const-string p0, "CREATING"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_5
    const-string p0, "PENDING"

    .line 23
    .line 24
    :goto_0
    return-object p0

    .line 25
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static n(Lzb;Laih;Ljava/util/Map;)Lafn;
    .locals 33

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-object/from16 v3, p2

    .line 6
    .line 7
    const-string v0, "surfaces"

    .line 8
    .line 9
    invoke-static {v3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    new-instance v4, Ljava/util/ArrayList;

    .line 13
    .line 14
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 15
    .line 16
    .line 17
    new-instance v5, Ljava/util/LinkedHashMap;

    .line 18
    .line 19
    invoke-direct {v5}, Ljava/util/LinkedHashMap;-><init>()V

    .line 20
    .line 21
    .line 22
    new-instance v6, Ljava/util/LinkedHashMap;

    .line 23
    .line 24
    invoke-direct {v6}, Ljava/util/LinkedHashMap;-><init>()V

    .line 25
    .line 26
    .line 27
    new-instance v7, Ljava/util/LinkedHashMap;

    .line 28
    .line 29
    invoke-direct {v7}, Ljava/util/LinkedHashMap;-><init>()V

    .line 30
    .line 31
    .line 32
    iget-object v0, v2, Laih;->k:Ljava/util/Map;

    .line 33
    .line 34
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 43
    .line 44
    .line 45
    move-result v8

    .line 46
    const-string v9, "Required value was null."

    .line 47
    .line 48
    const/4 v10, 0x0

    .line 49
    const/4 v11, 0x1

    .line 50
    if-eqz v8, :cond_3

    .line 51
    .line 52
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v8

    .line 56
    check-cast v8, Ljava/util/Map$Entry;

    .line 57
    .line 58
    invoke-interface {v8}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v12

    .line 62
    check-cast v12, Labm;

    .line 63
    .line 64
    iget v12, v12, Labm;->a:I

    .line 65
    .line 66
    invoke-interface {v8}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v8

    .line 70
    check-cast v8, Lajk;

    .line 71
    .line 72
    invoke-static {v2, v12}, Ljz;->L(Labl;I)Lzt;

    .line 73
    .line 74
    .line 75
    move-result-object v8

    .line 76
    if-eqz v8, :cond_2

    .line 77
    .line 78
    iget-object v8, v8, Lzt;->b:Ljava/util/List;

    .line 79
    .line 80
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 81
    .line 82
    .line 83
    move-result v8

    .line 84
    if-eq v8, v11, :cond_1

    .line 85
    .line 86
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 87
    .line 88
    const/16 v1, 0x1f

    .line 89
    .line 90
    if-lt v0, v1, :cond_0

    .line 91
    .line 92
    throw v10

    .line 93
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 94
    .line 95
    const-string v1, "Cannot configure multiple outputs pre-S!"

    .line 96
    .line 97
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    throw v0

    .line 101
    :cond_1
    goto :goto_0

    .line 102
    :cond_2
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 103
    .line 104
    invoke-direct {v0, v9}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    throw v0

    .line 108
    :cond_3
    iget-object v0, v2, Laih;->m:Ljava/util/List;

    .line 109
    .line 110
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 115
    .line 116
    .line 117
    move-result v8

    .line 118
    if-eqz v8, :cond_9

    .line 119
    .line 120
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v8

    .line 124
    check-cast v8, Lzt;

    .line 125
    .line 126
    iget-object v12, v8, Lzt;->b:Ljava/util/List;

    .line 127
    .line 128
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 129
    .line 130
    .line 131
    move-result v13

    .line 132
    if-ne v13, v11, :cond_4

    .line 133
    .line 134
    iget v8, v8, Lzt;->a:I

    .line 135
    .line 136
    new-instance v13, Labm;

    .line 137
    .line 138
    invoke-direct {v13, v8}, Labm;-><init>(I)V

    .line 139
    .line 140
    .line 141
    invoke-interface {v3, v13}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v8

    .line 145
    check-cast v8, Landroid/view/Surface;

    .line 146
    .line 147
    if-eqz v8, :cond_8

    .line 148
    .line 149
    invoke-static {v12}, Lzws;->aT(Ljava/util/List;)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v12

    .line 153
    check-cast v12, Laig;

    .line 154
    .line 155
    iget v12, v12, Laig;->a:I

    .line 156
    .line 157
    new-instance v13, Laap;

    .line 158
    .line 159
    invoke-direct {v13, v12}, Laap;-><init>(I)V

    .line 160
    .line 161
    .line 162
    invoke-interface {v6, v13, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    goto :goto_4

    .line 166
    :cond_4
    invoke-interface {v12}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 167
    .line 168
    .line 169
    move-result-object v12

    .line 170
    :goto_2
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 171
    .line 172
    .line 173
    move-result v13

    .line 174
    if-eqz v13, :cond_8

    .line 175
    .line 176
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v13

    .line 180
    check-cast v13, Laig;

    .line 181
    .line 182
    iget-object v14, v2, Laih;->j:Ljava/util/Map;

    .line 183
    .line 184
    invoke-interface {v14, v13}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object v14

    .line 188
    if-eqz v14, :cond_7

    .line 189
    .line 190
    check-cast v14, Laif;

    .line 191
    .line 192
    invoke-interface {v7, v14}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object v14

    .line 196
    invoke-static {v14}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/hardware/camera2/params/OutputConfiguration;

    .line 197
    .line 198
    .line 199
    move-result-object v14

    .line 200
    if-eqz v14, :cond_5

    .line 201
    .line 202
    invoke-static {v14}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/hardware/camera2/params/OutputConfiguration;)Landroid/view/Surface;

    .line 203
    .line 204
    .line 205
    move-result-object v14

    .line 206
    goto :goto_3

    .line 207
    :cond_5
    iget v14, v8, Lzt;->a:I

    .line 208
    .line 209
    new-instance v15, Labm;

    .line 210
    .line 211
    invoke-direct {v15, v14}, Labm;-><init>(I)V

    .line 212
    .line 213
    .line 214
    invoke-interface {v3, v15}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    move-result-object v14

    .line 218
    check-cast v14, Landroid/view/Surface;

    .line 219
    .line 220
    :goto_3
    if-eqz v14, :cond_6

    .line 221
    .line 222
    iget v13, v13, Laig;->a:I

    .line 223
    .line 224
    new-instance v15, Laap;

    .line 225
    .line 226
    invoke-direct {v15, v13}, Laap;-><init>(I)V

    .line 227
    .line 228
    .line 229
    invoke-interface {v6, v15, v14}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    :cond_6
    goto :goto_2

    .line 233
    :cond_7
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 234
    .line 235
    invoke-direct {v0, v9}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    throw v0

    .line 239
    :cond_8
    :goto_4
    goto :goto_1

    .line 240
    :cond_9
    iget-object v0, v2, Laih;->i:Ljava/util/List;

    .line 241
    .line 242
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 243
    .line 244
    .line 245
    move-result-object v8

    .line 246
    move-object v9, v10

    .line 247
    :goto_5
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 248
    .line 249
    .line 250
    move-result v0

    .line 251
    if-eqz v0, :cond_22

    .line 252
    .line 253
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    check-cast v0, Laif;

    .line 258
    .line 259
    iget-object v12, v0, Laif;->n:Ljava/util/List;

    .line 260
    .line 261
    new-instance v13, Ljava/util/ArrayList;

    .line 262
    .line 263
    invoke-direct {v13}, Ljava/util/ArrayList;-><init>()V

    .line 264
    .line 265
    .line 266
    invoke-interface {v12}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 267
    .line 268
    .line 269
    move-result-object v14

    .line 270
    :goto_6
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    .line 271
    .line 272
    .line 273
    move-result v15

    .line 274
    if-eqz v15, :cond_b

    .line 275
    .line 276
    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 277
    .line 278
    .line 279
    move-result-object v15

    .line 280
    check-cast v15, Lzt;

    .line 281
    .line 282
    iget v15, v15, Lzt;->a:I

    .line 283
    .line 284
    new-instance v10, Labm;

    .line 285
    .line 286
    invoke-direct {v10, v15}, Labm;-><init>(I)V

    .line 287
    .line 288
    .line 289
    invoke-interface {v3, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 290
    .line 291
    .line 292
    move-result-object v10

    .line 293
    check-cast v10, Landroid/view/Surface;

    .line 294
    .line 295
    if-eqz v10, :cond_a

    .line 296
    .line 297
    invoke-interface {v13, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 298
    .line 299
    .line 300
    :cond_a
    goto :goto_6

    .line 301
    :cond_b
    iget-object v10, v0, Laif;->e:Landroid/hardware/camera2/params/OutputConfiguration;

    .line 302
    .line 303
    invoke-interface {v7, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    move-result-object v10

    .line 307
    invoke-static {v10}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/hardware/camera2/params/OutputConfiguration;

    .line 308
    .line 309
    .line 310
    move-result-object v10

    .line 311
    const-string v14, "! Missing surfaces for "

    .line 312
    .line 313
    const-string v15, "Surfaces are not yet available for "

    .line 314
    .line 315
    const/16 v11, 0x21

    .line 316
    .line 317
    if-eqz v10, :cond_f

    .line 318
    .line 319
    invoke-interface {v13}, Ljava/util/List;->size()I

    .line 320
    .line 321
    .line 322
    move-result v13

    .line 323
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 324
    .line 325
    .line 326
    move-result v12

    .line 327
    if-ne v13, v12, :cond_c

    .line 328
    .line 329
    new-instance v0, Lach;

    .line 330
    .line 331
    invoke-direct {v0, v10}, Lach;-><init>(Landroid/hardware/camera2/params/OutputConfiguration;)V

    .line 332
    .line 333
    .line 334
    invoke-virtual {v4, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 335
    .line 336
    .line 337
    move-object/from16 v18, v7

    .line 338
    .line 339
    move-object/from16 v32, v8

    .line 340
    .line 341
    goto/16 :goto_f

    .line 342
    .line 343
    :cond_c
    iget-object v1, v0, Laif;->n:Ljava/util/List;

    .line 344
    .line 345
    new-instance v2, Ljava/util/ArrayList;

    .line 346
    .line 347
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 348
    .line 349
    .line 350
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 351
    .line 352
    .line 353
    move-result-object v1

    .line 354
    :goto_7
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 355
    .line 356
    .line 357
    move-result v4

    .line 358
    if-eqz v4, :cond_e

    .line 359
    .line 360
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 361
    .line 362
    .line 363
    move-result-object v4

    .line 364
    move-object v5, v4

    .line 365
    check-cast v5, Lzt;

    .line 366
    .line 367
    iget v5, v5, Lzt;->a:I

    .line 368
    .line 369
    new-instance v6, Labm;

    .line 370
    .line 371
    invoke-direct {v6, v5}, Labm;-><init>(I)V

    .line 372
    .line 373
    .line 374
    invoke-interface {v3, v6}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 375
    .line 376
    .line 377
    move-result v5

    .line 378
    if-nez v5, :cond_d

    .line 379
    .line 380
    invoke-interface {v2, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 381
    .line 382
    .line 383
    :cond_d
    goto :goto_7

    .line 384
    :cond_e
    invoke-static {v11, v2, v0, v15, v14}, La;->cr(BLjava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 385
    .line 386
    .line 387
    move-result-object v0

    .line 388
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 389
    .line 390
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 391
    .line 392
    .line 393
    throw v1

    .line 394
    :cond_f
    invoke-virtual {v0}, Laif;->a()Z

    .line 395
    .line 396
    .line 397
    move-result v10

    .line 398
    const-string v11, "Failed to create AndroidOutputConfiguration for "

    .line 399
    .line 400
    const/16 v17, -0x1

    .line 401
    .line 402
    move-object/from16 v18, v7

    .line 403
    .line 404
    const-string v7, "CXCP"

    .line 405
    .line 406
    if-eqz v10, :cond_13

    .line 407
    .line 408
    invoke-interface {v13}, Ljava/util/List;->isEmpty()Z

    .line 409
    .line 410
    .line 411
    move-result v10

    .line 412
    if-eqz v10, :cond_13

    .line 413
    .line 414
    iget-object v10, v0, Laif;->a:Landroid/util/Size;

    .line 415
    .line 416
    iget-object v13, v0, Laif;->f:Laaw;

    .line 417
    .line 418
    invoke-static {v13}, Lacyo;->c(Ljava/lang/Object;)V

    .line 419
    .line 420
    .line 421
    iget-object v14, v0, Laif;->g:Laav;

    .line 422
    .line 423
    iget-object v15, v0, Laif;->h:Laba;

    .line 424
    .line 425
    move-object/from16 v32, v8

    .line 426
    .line 427
    iget-object v8, v0, Laif;->i:Laau;

    .line 428
    .line 429
    move-object/from16 v24, v8

    .line 430
    .line 431
    iget-object v8, v0, Laif;->j:Laay;

    .line 432
    .line 433
    move-object/from16 v25, v8

    .line 434
    .line 435
    iget-object v8, v0, Laif;->l:Ljava/util/List;

    .line 436
    .line 437
    invoke-virtual {v0}, Laif;->b()Z

    .line 438
    .line 439
    .line 440
    move-result v28

    .line 441
    move-object/from16 v26, v8

    .line 442
    .line 443
    iget-object v8, v0, Laif;->d:Ljava/lang/Integer;

    .line 444
    .line 445
    if-eqz v8, :cond_10

    .line 446
    .line 447
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 448
    .line 449
    .line 450
    move-result v17

    .line 451
    :cond_10
    move/from16 v29, v17

    .line 452
    .line 453
    iget-object v8, v0, Laif;->c:Ljava/lang/String;

    .line 454
    .line 455
    move-object/from16 v27, v10

    .line 456
    .line 457
    iget-object v10, v1, Lzb;->a:Ljava/lang/String;

    .line 458
    .line 459
    invoke-static {v8, v10}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 460
    .line 461
    .line 462
    move-result v10

    .line 463
    move-object/from16 v16, v8

    .line 464
    .line 465
    const/4 v8, 0x1

    .line 466
    if-ne v8, v10, :cond_11

    .line 467
    .line 468
    const/16 v30, 0x0

    .line 469
    .line 470
    goto :goto_8

    .line 471
    :cond_11
    move-object/from16 v30, v16

    .line 472
    .line 473
    :goto_8
    iget-object v8, v0, Laif;->m:Ljava/lang/Boolean;

    .line 474
    .line 475
    const/16 v20, 0x0

    .line 476
    .line 477
    const/16 v31, 0x2

    .line 478
    .line 479
    const/16 v19, 0x0

    .line 480
    .line 481
    move-object/from16 v21, v13

    .line 482
    .line 483
    move-object/from16 v22, v14

    .line 484
    .line 485
    move-object/from16 v23, v15

    .line 486
    .line 487
    invoke-static/range {v19 .. v31}, Ljz;->K(Landroid/view/Surface;Ljava/lang/Integer;Laaw;Laav;Laba;Laau;Laay;Ljava/util/List;Landroid/util/Size;ZILjava/lang/String;I)Lach;

    .line 488
    .line 489
    .line 490
    move-result-object v8

    .line 491
    if-nez v8, :cond_12

    .line 492
    .line 493
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 494
    .line 495
    .line 496
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 497
    .line 498
    .line 499
    move-result-object v0

    .line 500
    invoke-virtual {v11, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 501
    .line 502
    .line 503
    move-result-object v0

    .line 504
    invoke-static {v7, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 505
    .line 506
    .line 507
    goto/16 :goto_f

    .line 508
    .line 509
    :cond_12
    invoke-virtual {v4, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 510
    .line 511
    .line 512
    invoke-interface {v12}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 513
    .line 514
    .line 515
    move-result-object v0

    .line 516
    :goto_9
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 517
    .line 518
    .line 519
    move-result v7

    .line 520
    if-eqz v7, :cond_21

    .line 521
    .line 522
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 523
    .line 524
    .line 525
    move-result-object v7

    .line 526
    check-cast v7, Lzt;

    .line 527
    .line 528
    iget v7, v7, Lzt;->a:I

    .line 529
    .line 530
    new-instance v10, Labm;

    .line 531
    .line 532
    invoke-direct {v10, v7}, Labm;-><init>(I)V

    .line 533
    .line 534
    .line 535
    invoke-interface {v5, v10, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 536
    .line 537
    .line 538
    goto :goto_9

    .line 539
    :cond_13
    move-object/from16 v32, v8

    .line 540
    .line 541
    invoke-virtual {v0}, Laif;->a()Z

    .line 542
    .line 543
    .line 544
    move-result v8

    .line 545
    if-nez v8, :cond_16

    .line 546
    .line 547
    invoke-interface {v13}, Ljava/util/List;->size()I

    .line 548
    .line 549
    .line 550
    move-result v8

    .line 551
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 552
    .line 553
    .line 554
    move-result v10

    .line 555
    if-eq v8, v10, :cond_16

    .line 556
    .line 557
    iget-object v1, v0, Laif;->n:Ljava/util/List;

    .line 558
    .line 559
    new-instance v2, Ljava/util/ArrayList;

    .line 560
    .line 561
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 562
    .line 563
    .line 564
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 565
    .line 566
    .line 567
    move-result-object v1

    .line 568
    :goto_a
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 569
    .line 570
    .line 571
    move-result v4

    .line 572
    if-eqz v4, :cond_15

    .line 573
    .line 574
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 575
    .line 576
    .line 577
    move-result-object v4

    .line 578
    move-object v5, v4

    .line 579
    check-cast v5, Lzt;

    .line 580
    .line 581
    iget v5, v5, Lzt;->a:I

    .line 582
    .line 583
    new-instance v6, Labm;

    .line 584
    .line 585
    invoke-direct {v6, v5}, Labm;-><init>(I)V

    .line 586
    .line 587
    .line 588
    invoke-interface {v3, v6}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 589
    .line 590
    .line 591
    move-result v5

    .line 592
    if-nez v5, :cond_14

    .line 593
    .line 594
    invoke-interface {v2, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 595
    .line 596
    .line 597
    :cond_14
    goto :goto_a

    .line 598
    :cond_15
    const/16 v4, 0x21

    .line 599
    .line 600
    invoke-static {v4, v2, v0, v15, v14}, La;->cr(BLjava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 601
    .line 602
    .line 603
    move-result-object v0

    .line 604
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 605
    .line 606
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 607
    .line 608
    .line 609
    throw v1

    .line 610
    :cond_16
    invoke-static {v13}, Lzws;->aM(Ljava/util/List;)Ljava/lang/Object;

    .line 611
    .line 612
    .line 613
    move-result-object v8

    .line 614
    move-object/from16 v19, v8

    .line 615
    .line 616
    check-cast v19, Landroid/view/Surface;

    .line 617
    .line 618
    iget-object v8, v0, Laif;->g:Laav;

    .line 619
    .line 620
    iget-object v10, v0, Laif;->h:Laba;

    .line 621
    .line 622
    iget-object v14, v0, Laif;->i:Laau;

    .line 623
    .line 624
    iget-object v15, v0, Laif;->j:Laay;

    .line 625
    .line 626
    move-object/from16 v22, v8

    .line 627
    .line 628
    iget-object v8, v0, Laif;->l:Ljava/util/List;

    .line 629
    .line 630
    move-object/from16 v26, v8

    .line 631
    .line 632
    iget-object v8, v0, Laif;->a:Landroid/util/Size;

    .line 633
    .line 634
    invoke-virtual {v0}, Laif;->b()Z

    .line 635
    .line 636
    .line 637
    move-result v28

    .line 638
    move-object/from16 v27, v8

    .line 639
    .line 640
    iget-object v8, v0, Laif;->d:Ljava/lang/Integer;

    .line 641
    .line 642
    if-eqz v8, :cond_17

    .line 643
    .line 644
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 645
    .line 646
    .line 647
    move-result v17

    .line 648
    :cond_17
    move/from16 v29, v17

    .line 649
    .line 650
    iget-object v8, v0, Laif;->c:Ljava/lang/String;

    .line 651
    .line 652
    move-object/from16 v23, v10

    .line 653
    .line 654
    iget-object v10, v1, Lzb;->a:Ljava/lang/String;

    .line 655
    .line 656
    invoke-static {v8, v10}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 657
    .line 658
    .line 659
    move-result v10

    .line 660
    move-object/from16 v16, v8

    .line 661
    .line 662
    const/4 v8, 0x1

    .line 663
    if-ne v8, v10, :cond_18

    .line 664
    .line 665
    const/16 v30, 0x0

    .line 666
    .line 667
    goto :goto_b

    .line 668
    :cond_18
    move-object/from16 v30, v16

    .line 669
    .line 670
    :goto_b
    iget-object v8, v0, Laif;->m:Ljava/lang/Boolean;

    .line 671
    .line 672
    const/16 v21, 0x0

    .line 673
    .line 674
    const/16 v31, 0x6

    .line 675
    .line 676
    const/16 v20, 0x0

    .line 677
    .line 678
    move-object/from16 v24, v14

    .line 679
    .line 680
    move-object/from16 v25, v15

    .line 681
    .line 682
    invoke-static/range {v19 .. v31}, Ljz;->K(Landroid/view/Surface;Ljava/lang/Integer;Laaw;Laav;Laba;Laau;Laay;Ljava/util/List;Landroid/util/Size;ZILjava/lang/String;I)Lach;

    .line 683
    .line 684
    .line 685
    move-result-object v8

    .line 686
    if-nez v8, :cond_19

    .line 687
    .line 688
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 689
    .line 690
    .line 691
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 692
    .line 693
    .line 694
    move-result-object v0

    .line 695
    invoke-virtual {v11, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 696
    .line 697
    .line 698
    move-result-object v0

    .line 699
    invoke-static {v7, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 700
    .line 701
    .line 702
    goto/16 :goto_f

    .line 703
    .line 704
    :cond_19
    const/4 v10, 0x1

    .line 705
    :try_start_0
    invoke-static {v13, v10}, Lzws;->aV(Ljava/lang/Iterable;I)Ljava/util/List;

    .line 706
    .line 707
    .line 708
    move-result-object v0

    .line 709
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 710
    .line 711
    .line 712
    move-result-object v0

    .line 713
    :goto_c
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 714
    .line 715
    .line 716
    move-result v11

    .line 717
    if-eqz v11, :cond_1a

    .line 718
    .line 719
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 720
    .line 721
    .line 722
    move-result-object v11

    .line 723
    check-cast v11, Landroid/view/Surface;

    .line 724
    .line 725
    invoke-virtual {v8, v11}, Lach;->a(Landroid/view/Surface;)V
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 726
    .line 727
    .line 728
    goto :goto_c

    .line 729
    :cond_1a
    new-instance v0, Ljava/util/ArrayList;

    .line 730
    .line 731
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 732
    .line 733
    .line 734
    invoke-interface {v12}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 735
    .line 736
    .line 737
    move-result-object v7

    .line 738
    :goto_d
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 739
    .line 740
    .line 741
    move-result v11

    .line 742
    if-eqz v11, :cond_1c

    .line 743
    .line 744
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 745
    .line 746
    .line 747
    move-result-object v11

    .line 748
    move-object v13, v11

    .line 749
    check-cast v13, Lzt;

    .line 750
    .line 751
    iget v13, v13, Lzt;->a:I

    .line 752
    .line 753
    new-instance v14, Labm;

    .line 754
    .line 755
    invoke-direct {v14, v13}, Labm;-><init>(I)V

    .line 756
    .line 757
    .line 758
    invoke-interface {v3, v14}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 759
    .line 760
    .line 761
    move-result v13

    .line 762
    if-nez v13, :cond_1b

    .line 763
    .line 764
    invoke-interface {v0, v11}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 765
    .line 766
    .line 767
    :cond_1b
    goto :goto_d

    .line 768
    :cond_1c
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 769
    .line 770
    .line 771
    move-result-object v0

    .line 772
    :goto_e
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 773
    .line 774
    .line 775
    move-result v7

    .line 776
    if-eqz v7, :cond_1d

    .line 777
    .line 778
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 779
    .line 780
    .line 781
    move-result-object v7

    .line 782
    check-cast v7, Lzt;

    .line 783
    .line 784
    iget v7, v7, Lzt;->a:I

    .line 785
    .line 786
    new-instance v11, Labm;

    .line 787
    .line 788
    invoke-direct {v11, v7}, Labm;-><init>(I)V

    .line 789
    .line 790
    .line 791
    invoke-interface {v5, v11, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 792
    .line 793
    .line 794
    goto :goto_e

    .line 795
    :cond_1d
    iget-object v0, v1, Lzb;->e:Lzs;

    .line 796
    .line 797
    if-eqz v0, :cond_20

    .line 798
    .line 799
    invoke-virtual {v2, v0}, Laih;->a(Lzs;)Lzt;

    .line 800
    .line 801
    .line 802
    move-result-object v0

    .line 803
    if-eqz v0, :cond_1f

    .line 804
    .line 805
    if-nez v9, :cond_1e

    .line 806
    .line 807
    invoke-interface {v12, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 808
    .line 809
    .line 810
    move-result v0

    .line 811
    if-eqz v0, :cond_1e

    .line 812
    .line 813
    move-object v9, v8

    .line 814
    goto :goto_f

    .line 815
    :cond_1e
    invoke-virtual {v4, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 816
    .line 817
    .line 818
    goto :goto_f

    .line 819
    :cond_1f
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 820
    .line 821
    const-string v1, "Postview Stream in StreamGraph cannot be null for reprocessing request"

    .line 822
    .line 823
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 824
    .line 825
    .line 826
    throw v0

    .line 827
    :cond_20
    invoke-virtual {v4, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 828
    .line 829
    .line 830
    goto :goto_f

    .line 831
    :catch_0
    move-exception v0

    .line 832
    invoke-static {v8}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 833
    .line 834
    .line 835
    invoke-virtual {v8}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 836
    .line 837
    .line 838
    move-result-object v8

    .line 839
    const-string v11, "Failed to add Surfaces to "

    .line 840
    .line 841
    invoke-virtual {v11, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 842
    .line 843
    .line 844
    move-result-object v8

    .line 845
    invoke-static {v7, v8, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 846
    .line 847
    .line 848
    :cond_21
    :goto_f
    move-object/from16 v7, v18

    .line 849
    .line 850
    move-object/from16 v8, v32

    .line 851
    .line 852
    goto/16 :goto_5

    .line 853
    .line 854
    :cond_22
    new-instance v0, Lafn;

    .line 855
    .line 856
    invoke-direct {v0, v4, v5, v9, v6}, Lafn;-><init>(Ljava/util/List;Ljava/util/Map;Lach;Ljava/util/Map;)V

    .line 857
    .line 858
    .line 859
    return-object v0
.end method

.method public static o(Landroid/hardware/camera2/CameraManager;Ljava/util/concurrent/Executor;Landroid/hardware/camera2/CameraManager$AvailabilityCallback;)V
    .locals 1

    .line 1
    const-string v0, "cameraManager"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "executor"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-static {p0, p1, p2}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/hardware/camera2/CameraManager;Ljava/util/concurrent/Executor;Landroid/hardware/camera2/CameraManager$AvailabilityCallback;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public static p(Landroid/hardware/camera2/params/SessionConfiguration;Landroid/hardware/camera2/CaptureRequest;)V
    .locals 1

    .line 1
    const-string v0, "sessionConfig"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "params"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-static {p0, p1}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/hardware/camera2/params/SessionConfiguration;Landroid/hardware/camera2/CaptureRequest;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
