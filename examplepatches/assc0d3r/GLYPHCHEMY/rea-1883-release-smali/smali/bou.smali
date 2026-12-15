.class public Lbou;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>([B[B[C)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object p0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 5
    .line 6
    sget-object p0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>([C)V
    .locals 0

    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static A(Landroid/content/Context;Ljava/lang/String;)I
    .locals 3

    .line 1
    invoke-static {}, Landroid/os/Process;->myPid()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {}, Landroid/os/Process;->myUid()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-static {p0, p1, v0, v1, v2}, Lbou;->z(Landroid/content/Context;Ljava/lang/String;IILjava/lang/String;)I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    return p0
.end method

.method public static B(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)I
    .locals 1

    .line 1
    const-class v0, Landroid/app/AppOpsManager;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Landroid/app/AppOpsManager;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Landroid/app/AppOpsManager;->noteProxyOpNoThrow(Ljava/lang/String;Ljava/lang/String;)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public static C(Lbdk;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lbdi;

    .line 2
    .line 3
    invoke-direct {v0}, Lbdi;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Lbdm;

    .line 7
    .line 8
    invoke-direct {v1, v0}, Lbdm;-><init>(Lbdi;)V

    .line 9
    .line 10
    .line 11
    iput-object v1, v0, Lbdi;->b:Lbdm;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    iput-object v2, v0, Lbdi;->a:Ljava/lang/Object;

    .line 18
    .line 19
    :try_start_0
    invoke-interface {p0, v0}, Lbdk;->a(Lbdi;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    iput-object p0, v0, Lbdi;->a:Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :catch_0
    move-exception p0

    .line 29
    invoke-virtual {v1, p0}, Lbdm;->a(Ljava/lang/Throwable;)Z

    .line 30
    .line 31
    .line 32
    :cond_0
    :goto_0
    return-object v1
.end method

.method public static D(Lazq;I)I
    .locals 1

    .line 1
    :try_start_0
    iget-object v0, p0, Lazq;->a:[I

    .line 2
    .line 3
    iget p0, p0, Lazq;->c:I

    .line 4
    .line 5
    invoke-static {v0, p0, p1}, Lbav;->a([III)I

    .line 6
    .line 7
    .line 8
    move-result p0
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 9
    return p0

    .line 10
    :catch_0
    new-instance p0, Ljava/util/ConcurrentModificationException;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/util/ConcurrentModificationException;-><init>()V

    .line 13
    .line 14
    .line 15
    throw p0
.end method

.method public static E(Lazq;Ljava/lang/Object;I)I
    .locals 5

    .line 1
    iget v0, p0, Lazq;->c:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-eqz v0, :cond_5

    .line 5
    .line 6
    invoke-static {p0, p2}, Lbou;->D(Lazq;I)I

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    if-ltz v2, :cond_0

    .line 11
    .line 12
    iget-object v3, p0, Lazq;->b:[Ljava/lang/Object;

    .line 13
    .line 14
    aget-object v3, v3, v2

    .line 15
    .line 16
    invoke-static {p1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    if-eqz v3, :cond_1

    .line 21
    .line 22
    :cond_0
    move v1, v2

    .line 23
    goto :goto_2

    .line 24
    :cond_1
    add-int/lit8 v3, v2, 0x1

    .line 25
    .line 26
    :goto_0
    if-ge v3, v0, :cond_3

    .line 27
    .line 28
    iget-object v4, p0, Lazq;->a:[I

    .line 29
    .line 30
    aget v4, v4, v3

    .line 31
    .line 32
    if-ne v4, p2, :cond_3

    .line 33
    .line 34
    iget-object v4, p0, Lazq;->b:[Ljava/lang/Object;

    .line 35
    .line 36
    aget-object v4, v4, v3

    .line 37
    .line 38
    invoke-static {p1, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    if-eqz v4, :cond_2

    .line 43
    .line 44
    move v1, v3

    .line 45
    goto :goto_2

    .line 46
    :cond_2
    add-int/lit8 v3, v3, 0x1

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_3
    add-int/2addr v2, v1

    .line 50
    move v1, v2

    .line 51
    :goto_1
    if-ltz v1, :cond_4

    .line 52
    .line 53
    iget-object v0, p0, Lazq;->a:[I

    .line 54
    .line 55
    aget v0, v0, v1

    .line 56
    .line 57
    if-ne v0, p2, :cond_4

    .line 58
    .line 59
    iget-object v0, p0, Lazq;->b:[Ljava/lang/Object;

    .line 60
    .line 61
    aget-object v0, v0, v1

    .line 62
    .line 63
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    if-nez v0, :cond_5

    .line 68
    .line 69
    add-int/lit8 v1, v1, -0x1

    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_4
    not-int v1, v3

    .line 73
    :cond_5
    :goto_2
    return v1
.end method

.method public static synthetic F(Ljcv;Lbva;Ladci;Lacxh;I)Lbua;
    .locals 3

    .line 1
    sget-object v0, Lacuo;->a:Lacuo;

    .line 2
    .line 3
    new-instance v1, Lbuf;

    .line 4
    .line 5
    invoke-direct {v1, p0, p3}, Lbuf;-><init>(Ljcv;Lacxh;)V

    .line 6
    .line 7
    .line 8
    new-instance p0, Lbsn;

    .line 9
    .line 10
    sget-object p3, Ladds;->d:Lcin;

    .line 11
    .line 12
    check-cast p2, Ladlb;

    .line 13
    .line 14
    iget-object p2, p2, Ladlb;->a:Lacwc;

    .line 15
    .line 16
    invoke-interface {p2, p3}, Lacwc;->get(Lacwb;)Lacwa;

    .line 17
    .line 18
    .line 19
    move-result-object p3

    .line 20
    const/4 v2, 0x0

    .line 21
    if-nez p3, :cond_0

    .line 22
    .line 23
    new-instance p3, Laddu;

    .line 24
    .line 25
    invoke-direct {p3, v2}, Laddu;-><init>(Ladds;)V

    .line 26
    .line 27
    .line 28
    invoke-interface {p2, p3}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 29
    .line 30
    .line 31
    move-result-object p2

    .line 32
    :cond_0
    and-int/lit8 p4, p4, 0x2

    .line 33
    .line 34
    if-eqz p4, :cond_1

    .line 35
    .line 36
    move-object p1, v2

    .line 37
    :cond_1
    invoke-direct {p0, v1, p2}, Lbsn;-><init>(Lbuu;Lacwc;)V

    .line 38
    .line 39
    .line 40
    if-eqz p1, :cond_2

    .line 41
    .line 42
    iput-object p1, p0, Lbsn;->a:Lbsh;

    .line 43
    .line 44
    :cond_2
    invoke-virtual {p0, v0}, Lbsn;->b(Ljava/util/List;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0}, Lbsn;->a()Lbua;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    return-object p0
.end method

.method public static G(Lcwi;)I
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "state"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0}, Lcwi;->ordinal()I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    if-ltz p0, :cond_1

    .line 13
    .line 14
    const/4 v0, 0x5

    .line 15
    if-gt p0, v0, :cond_1

    .line 16
    .line 17
    return p0

    .line 18
    :cond_1
    new-instance p0, Lacti;

    .line 19
    .line 20
    invoke-direct {p0}, Lacti;-><init>()V

    .line 21
    .line 22
    .line 23
    throw p0
.end method

.method public static H(I)Lcwi;
    .locals 3

    .line 1
    if-eqz p0, :cond_5

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p0, v0, :cond_4

    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    if-eq p0, v0, :cond_3

    .line 8
    .line 9
    const/4 v0, 0x3

    .line 10
    if-eq p0, v0, :cond_2

    .line 11
    .line 12
    const/4 v0, 0x4

    .line 13
    if-eq p0, v0, :cond_1

    .line 14
    .line 15
    const/4 v0, 0x5

    .line 16
    if-ne p0, v0, :cond_0

    .line 17
    .line 18
    sget-object p0, Lcwi;->f:Lcwi;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 22
    .line 23
    const-string v1, "Could not convert "

    .line 24
    .line 25
    const-string v2, " to State"

    .line 26
    .line 27
    invoke-static {p0, v1, v2}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    throw v0

    .line 35
    :cond_1
    sget-object p0, Lcwi;->e:Lcwi;

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_2
    sget-object p0, Lcwi;->d:Lcwi;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_3
    sget-object p0, Lcwi;->c:Lcwi;

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    sget-object p0, Lcwi;->b:Lcwi;

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_5
    sget-object p0, Lcwi;->a:Lcwi;

    .line 48
    .line 49
    :goto_0
    return-object p0
.end method

.method public static I([B)Ldcb;
    .locals 15

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "bytes"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 9
    .line 10
    const/16 v1, 0x1c

    .line 11
    .line 12
    if-lt v0, v1, :cond_7

    .line 13
    .line 14
    array-length v0, p0

    .line 15
    if-eqz v0, :cond_7

    .line 16
    .line 17
    new-instance v0, Ljava/io/ByteArrayInputStream;

    .line 18
    .line 19
    invoke-direct {v0, p0}, Ljava/io/ByteArrayInputStream;-><init>([B)V

    .line 20
    .line 21
    .line 22
    :try_start_0
    new-instance p0, Ljava/io/ObjectInputStream;

    .line 23
    .line 24
    invoke-direct {p0, v0}, Ljava/io/ObjectInputStream;-><init>(Ljava/io/InputStream;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 25
    .line 26
    .line 27
    :try_start_1
    invoke-virtual {p0}, Ljava/io/ObjectInputStream;->readInt()I

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    new-array v2, v1, [I

    .line 32
    .line 33
    const/4 v3, 0x0

    .line 34
    move v4, v3

    .line 35
    :goto_0
    if-ge v4, v1, :cond_1

    .line 36
    .line 37
    invoke-virtual {p0}, Ljava/io/ObjectInputStream;->readInt()I

    .line 38
    .line 39
    .line 40
    move-result v5

    .line 41
    aput v5, v2, v4

    .line 42
    .line 43
    add-int/lit8 v4, v4, 0x1

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    invoke-virtual {p0}, Ljava/io/ObjectInputStream;->readInt()I

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    new-array v5, v4, [I

    .line 51
    .line 52
    move v6, v3

    .line 53
    :goto_1
    if-ge v6, v4, :cond_2

    .line 54
    .line 55
    invoke-virtual {p0}, Ljava/io/ObjectInputStream;->readInt()I

    .line 56
    .line 57
    .line 58
    move-result v7

    .line 59
    aput v7, v5, v6

    .line 60
    .line 61
    add-int/lit8 v6, v6, 0x1

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_2
    sget-object v6, Ldca;->a:[I

    .line 65
    .line 66
    new-instance v6, Ldcb;

    .line 67
    .line 68
    new-instance v7, Landroid/net/NetworkRequest$Builder;

    .line 69
    .line 70
    invoke-direct {v7}, Landroid/net/NetworkRequest$Builder;-><init>()V

    .line 71
    .line 72
    .line 73
    move v8, v3

    .line 74
    :goto_2
    const/16 v9, 0x27

    .line 75
    .line 76
    if-ge v8, v4, :cond_3

    .line 77
    .line 78
    aget v10, v5, v8
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 79
    .line 80
    :try_start_2
    invoke-virtual {v7, v10}, Landroid/net/NetworkRequest$Builder;->addCapability(I)Landroid/net/NetworkRequest$Builder;
    :try_end_2
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 81
    .line 82
    .line 83
    goto :goto_3

    .line 84
    :catch_0
    move-exception v11

    .line 85
    :try_start_3
    invoke-static {}, Lcvy;->b()V

    .line 86
    .line 87
    .line 88
    sget-object v12, Ldcb;->a:Ljava/lang/String;

    .line 89
    .line 90
    const-string v13, "Ignoring adding capability \'"

    .line 91
    .line 92
    invoke-static {v9, v10, v13}, La;->cm(BILjava/lang/String;)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v9

    .line 96
    invoke-static {v12, v9, v11}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 97
    .line 98
    .line 99
    :goto_3
    add-int/lit8 v8, v8, 0x1

    .line 100
    .line 101
    goto :goto_2

    .line 102
    :cond_3
    sget-object v4, Ldca;->a:[I

    .line 103
    .line 104
    array-length v8, v4

    .line 105
    move v10, v3

    .line 106
    :goto_4
    if-ge v10, v8, :cond_5

    .line 107
    .line 108
    aget v11, v4, v10

    .line 109
    .line 110
    invoke-static {v5, v11}, Lacsp;->v([II)Z

    .line 111
    .line 112
    .line 113
    move-result v12
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 114
    if-nez v12, :cond_4

    .line 115
    .line 116
    :try_start_4
    invoke-virtual {v7, v11}, Landroid/net/NetworkRequest$Builder;->removeCapability(I)Landroid/net/NetworkRequest$Builder;
    :try_end_4
    .catch Ljava/lang/IllegalArgumentException; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 117
    .line 118
    .line 119
    goto :goto_5

    .line 120
    :catch_1
    move-exception v12

    .line 121
    :try_start_5
    invoke-static {}, Lcvy;->b()V

    .line 122
    .line 123
    .line 124
    sget-object v13, Ldcb;->a:Ljava/lang/String;

    .line 125
    .line 126
    const-string v14, "Ignoring removing default capability \'"

    .line 127
    .line 128
    invoke-static {v9, v11, v14}, La;->cm(BILjava/lang/String;)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object v11

    .line 132
    invoke-static {v13, v11, v12}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 133
    .line 134
    .line 135
    :cond_4
    :goto_5
    add-int/lit8 v10, v10, 0x1

    .line 136
    .line 137
    goto :goto_4

    .line 138
    :cond_5
    :goto_6
    if-ge v3, v1, :cond_6

    .line 139
    .line 140
    aget v4, v2, v3

    .line 141
    .line 142
    invoke-virtual {v7, v4}, Landroid/net/NetworkRequest$Builder;->addTransportType(I)Landroid/net/NetworkRequest$Builder;

    .line 143
    .line 144
    .line 145
    add-int/lit8 v3, v3, 0x1

    .line 146
    .line 147
    goto :goto_6

    .line 148
    :cond_6
    invoke-virtual {v7}, Landroid/net/NetworkRequest$Builder;->build()Landroid/net/NetworkRequest;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    const-string v2, "build(...)"

    .line 153
    .line 154
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    invoke-direct {v6, v1}, Ldcb;-><init>(Ljava/lang/Object;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 158
    .line 159
    .line 160
    :try_start_6
    invoke-interface {p0}, Ljava/io/Closeable;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 161
    .line 162
    .line 163
    invoke-interface {v0}, Ljava/io/Closeable;->close()V

    .line 164
    .line 165
    .line 166
    goto :goto_9

    .line 167
    :catchall_0
    move-exception v1

    .line 168
    :try_start_7
    throw v1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 169
    :catchall_1
    move-exception v2

    .line 170
    :try_start_8
    invoke-interface {p0}, Ljava/io/Closeable;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 171
    .line 172
    .line 173
    goto :goto_7

    .line 174
    :catchall_2
    move-exception p0

    .line 175
    :try_start_9
    invoke-static {v1, p0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 176
    .line 177
    .line 178
    :goto_7
    throw v2
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 179
    :catchall_3
    move-exception p0

    .line 180
    :try_start_a
    throw p0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 181
    :catchall_4
    move-exception v1

    .line 182
    :try_start_b
    invoke-interface {v0}, Ljava/io/Closeable;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 183
    .line 184
    .line 185
    goto :goto_8

    .line 186
    :catchall_5
    move-exception v0

    .line 187
    invoke-static {p0, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 188
    .line 189
    .line 190
    :goto_8
    throw v1

    .line 191
    :cond_7
    new-instance v6, Ldcb;

    .line 192
    .line 193
    const/4 p0, 0x0

    .line 194
    invoke-direct {v6, p0}, Ldcb;-><init>(Ljava/lang/Object;)V

    .line 195
    .line 196
    .line 197
    :goto_9
    return-object v6
.end method

.method public static J([B)Ljava/util/Set;
    .locals 7

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "bytes"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 11
    .line 12
    .line 13
    array-length v1, p0

    .line 14
    if-eqz v1, :cond_3

    .line 15
    .line 16
    new-instance v1, Ljava/io/ByteArrayInputStream;

    .line 17
    .line 18
    invoke-direct {v1, p0}, Ljava/io/ByteArrayInputStream;-><init>([B)V

    .line 19
    .line 20
    .line 21
    :try_start_0
    new-instance p0, Ljava/io/ObjectInputStream;

    .line 22
    .line 23
    invoke-direct {p0, v1}, Ljava/io/ObjectInputStream;-><init>(Ljava/io/InputStream;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 24
    .line 25
    .line 26
    :try_start_1
    invoke-virtual {p0}, Ljava/io/ObjectInputStream;->readInt()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    const/4 v3, 0x0

    .line 31
    :goto_0
    if-ge v3, v2, :cond_2

    .line 32
    .line 33
    invoke-virtual {p0}, Ljava/io/ObjectInputStream;->readUTF()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    invoke-static {v4}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    invoke-virtual {p0}, Ljava/io/ObjectInputStream;->readBoolean()Z

    .line 42
    .line 43
    .line 44
    move-result v5

    .line 45
    new-instance v6, Lcvi;

    .line 46
    .line 47
    if-nez v4, :cond_1

    .line 48
    .line 49
    invoke-static {}, Lacyo;->g()V

    .line 50
    .line 51
    .line 52
    :cond_1
    invoke-direct {v6, v4, v5}, Lcvi;-><init>(Landroid/net/Uri;Z)V

    .line 53
    .line 54
    .line 55
    invoke-interface {v0, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 56
    .line 57
    .line 58
    add-int/lit8 v3, v3, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_2
    :try_start_2
    invoke-interface {p0}, Ljava/io/Closeable;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 62
    .line 63
    .line 64
    goto :goto_2

    .line 65
    :catchall_0
    move-exception v2

    .line 66
    :try_start_3
    throw v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 67
    :catchall_1
    move-exception v3

    .line 68
    :try_start_4
    invoke-interface {p0}, Ljava/io/Closeable;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 69
    .line 70
    .line 71
    goto :goto_1

    .line 72
    :catchall_2
    move-exception p0

    .line 73
    :try_start_5
    invoke-static {v2, p0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 74
    .line 75
    .line 76
    :goto_1
    throw v3
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 77
    :catch_0
    move-exception p0

    .line 78
    :try_start_6
    invoke-virtual {p0}, Ljava/io/IOException;->printStackTrace()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 79
    .line 80
    .line 81
    :goto_2
    invoke-interface {v1}, Ljava/io/Closeable;->close()V

    .line 82
    .line 83
    .line 84
    :cond_3
    return-object v0

    .line 85
    :catchall_3
    move-exception p0

    .line 86
    :try_start_7
    throw p0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 87
    :catchall_4
    move-exception v0

    .line 88
    :try_start_8
    invoke-interface {v1}, Ljava/io/Closeable;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 89
    .line 90
    .line 91
    goto :goto_3

    .line 92
    :catchall_5
    move-exception v1

    .line 93
    invoke-static {p0, v1}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 94
    .line 95
    .line 96
    :goto_3
    throw v0
.end method

.method public static K(Ldcb;)[B
    .locals 9

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "requestCompat"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 9
    .line 10
    const/16 v1, 0x1c

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    if-lt v0, v1, :cond_6

    .line 14
    .line 15
    iget-object p0, p0, Ldcb;->b:Ljava/lang/Object;

    .line 16
    .line 17
    if-eqz p0, :cond_6

    .line 18
    .line 19
    new-instance v0, Ljava/io/ByteArrayOutputStream;

    .line 20
    .line 21
    invoke-direct {v0}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 22
    .line 23
    .line 24
    :try_start_0
    new-instance v1, Ljava/io/ObjectOutputStream;

    .line 25
    .line 26
    invoke-direct {v1, v0}, Ljava/io/ObjectOutputStream;-><init>(Ljava/io/OutputStream;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 27
    .line 28
    .line 29
    :try_start_1
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 30
    .line 31
    const/16 v4, 0x1f

    .line 32
    .line 33
    if-lt v3, v4, :cond_1

    .line 34
    .line 35
    move-object v3, p0

    .line 36
    check-cast v3, Landroid/net/NetworkRequest;

    .line 37
    .line 38
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/net/NetworkRequest;)[I

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    const-string v4, "getTransportTypes(...)"

    .line 43
    .line 44
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_1
    const/16 v3, 0xa

    .line 49
    .line 50
    new-array v4, v3, [I

    .line 51
    .line 52
    fill-array-data v4, :array_0

    .line 53
    .line 54
    .line 55
    new-instance v5, Ljava/util/ArrayList;

    .line 56
    .line 57
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 58
    .line 59
    .line 60
    move v6, v2

    .line 61
    :goto_0
    if-ge v6, v3, :cond_3

    .line 62
    .line 63
    aget v7, v4, v6

    .line 64
    .line 65
    sget-object v8, Ldca;->a:[I

    .line 66
    .line 67
    move-object v8, p0

    .line 68
    check-cast v8, Landroid/net/NetworkRequest;

    .line 69
    .line 70
    invoke-static {v8, v7}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/net/NetworkRequest;I)Z

    .line 71
    .line 72
    .line 73
    move-result v8

    .line 74
    if-eqz v8, :cond_2

    .line 75
    .line 76
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    invoke-interface {v5, v7}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 81
    .line 82
    .line 83
    :cond_2
    add-int/lit8 v6, v6, 0x1

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_3
    invoke-static {v5}, Lzws;->bn(Ljava/util/Collection;)[I

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    :goto_1
    check-cast p0, Landroid/net/NetworkRequest;

    .line 91
    .line 92
    invoke-static {p0}, Lfhf;->aK(Landroid/net/NetworkRequest;)[I

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    array-length v4, v3

    .line 97
    invoke-virtual {v1, v4}, Ljava/io/ObjectOutputStream;->writeInt(I)V

    .line 98
    .line 99
    .line 100
    move v5, v2

    .line 101
    :goto_2
    if-ge v5, v4, :cond_4

    .line 102
    .line 103
    aget v6, v3, v5

    .line 104
    .line 105
    invoke-virtual {v1, v6}, Ljava/io/ObjectOutputStream;->writeInt(I)V

    .line 106
    .line 107
    .line 108
    add-int/lit8 v5, v5, 0x1

    .line 109
    .line 110
    goto :goto_2

    .line 111
    :cond_4
    array-length v3, p0

    .line 112
    invoke-virtual {v1, v3}, Ljava/io/ObjectOutputStream;->writeInt(I)V

    .line 113
    .line 114
    .line 115
    :goto_3
    if-ge v2, v3, :cond_5

    .line 116
    .line 117
    aget v4, p0, v2

    .line 118
    .line 119
    invoke-virtual {v1, v4}, Ljava/io/ObjectOutputStream;->writeInt(I)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 120
    .line 121
    .line 122
    add-int/lit8 v2, v2, 0x1

    .line 123
    .line 124
    goto :goto_3

    .line 125
    :cond_5
    :try_start_2
    invoke-interface {v1}, Ljava/io/Closeable;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 126
    .line 127
    .line 128
    invoke-interface {v0}, Ljava/io/Closeable;->close()V

    .line 129
    .line 130
    .line 131
    invoke-virtual {v0}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    const-string v0, "toByteArray(...)"

    .line 136
    .line 137
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    return-object p0

    .line 141
    :catchall_0
    move-exception p0

    .line 142
    :try_start_3
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 143
    :catchall_1
    move-exception v2

    .line 144
    :try_start_4
    invoke-interface {v1}, Ljava/io/Closeable;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 145
    .line 146
    .line 147
    goto :goto_4

    .line 148
    :catchall_2
    move-exception v1

    .line 149
    :try_start_5
    invoke-static {p0, v1}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 150
    .line 151
    .line 152
    :goto_4
    throw v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 153
    :catchall_3
    move-exception p0

    .line 154
    :try_start_6
    throw p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 155
    :catchall_4
    move-exception v1

    .line 156
    :try_start_7
    invoke-interface {v0}, Ljava/io/Closeable;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 157
    .line 158
    .line 159
    goto :goto_5

    .line 160
    :catchall_5
    move-exception v0

    .line 161
    invoke-static {p0, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 162
    .line 163
    .line 164
    :goto_5
    throw v1

    .line 165
    :cond_6
    new-array p0, v2, [B

    .line 166
    .line 167
    return-object p0

    .line 168
    nop

    .line 169
    :array_0
    .array-data 4
        0x2
        0x0
        0x3
        0x6
        0xa
        0x9
        0x8
        0x4
        0x1
        0x5
    .end array-data
.end method

.method public static L(Ljava/util/Set;)[B
    .locals 4

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "triggers"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-interface {p0}, Ljava/util/Set;->isEmpty()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    const/4 p0, 0x0

    .line 15
    new-array p0, p0, [B

    .line 16
    .line 17
    return-object p0

    .line 18
    :cond_1
    new-instance v0, Ljava/io/ByteArrayOutputStream;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 21
    .line 22
    .line 23
    :try_start_0
    new-instance v1, Ljava/io/ObjectOutputStream;

    .line 24
    .line 25
    invoke-direct {v1, v0}, Ljava/io/ObjectOutputStream;-><init>(Ljava/io/OutputStream;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 26
    .line 27
    .line 28
    :try_start_1
    invoke-interface {p0}, Ljava/util/Set;->size()I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    invoke-virtual {v1, v2}, Ljava/io/ObjectOutputStream;->writeInt(I)V

    .line 33
    .line 34
    .line 35
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-eqz v2, :cond_2

    .line 44
    .line 45
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    check-cast v2, Lcvi;

    .line 50
    .line 51
    iget-object v3, v2, Lcvi;->a:Landroid/net/Uri;

    .line 52
    .line 53
    invoke-virtual {v3}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    invoke-virtual {v1, v3}, Ljava/io/ObjectOutputStream;->writeUTF(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    iget-boolean v2, v2, Lcvi;->b:Z

    .line 61
    .line 62
    invoke-virtual {v1, v2}, Ljava/io/ObjectOutputStream;->writeBoolean(Z)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    :try_start_2
    invoke-interface {v1}, Ljava/io/Closeable;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 67
    .line 68
    .line 69
    invoke-interface {v0}, Ljava/io/Closeable;->close()V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v0}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    const-string v0, "toByteArray(...)"

    .line 77
    .line 78
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    return-object p0

    .line 82
    :catchall_0
    move-exception p0

    .line 83
    :try_start_3
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 84
    :catchall_1
    move-exception v2

    .line 85
    :try_start_4
    invoke-interface {v1}, Ljava/io/Closeable;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :catchall_2
    move-exception v1

    .line 90
    :try_start_5
    invoke-static {p0, v1}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 91
    .line 92
    .line 93
    :goto_1
    throw v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 94
    :catchall_3
    move-exception p0

    .line 95
    :try_start_6
    throw p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 96
    :catchall_4
    move-exception v1

    .line 97
    :try_start_7
    invoke-interface {v0}, Ljava/io/Closeable;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 98
    .line 99
    .line 100
    goto :goto_2

    .line 101
    :catchall_5
    move-exception v0

    .line 102
    invoke-static {p0, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 103
    .line 104
    .line 105
    :goto_2
    throw v1
.end method

.method public static M(I)I
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-nez p0, :cond_0

    .line 3
    .line 4
    const-string p0, "backoffPolicy"

    .line 5
    .line 6
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    move p0, v0

    .line 10
    :cond_0
    if-eqz p0, :cond_2

    .line 11
    .line 12
    add-int/lit8 p0, p0, -0x1

    .line 13
    .line 14
    if-eqz p0, :cond_1

    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    if-eq p0, v0, :cond_1

    .line 18
    .line 19
    new-instance p0, Lacti;

    .line 20
    .line 21
    invoke-direct {p0}, Lacti;-><init>()V

    .line 22
    .line 23
    .line 24
    throw p0

    .line 25
    :cond_1
    return v0

    .line 26
    :cond_2
    const/4 p0, 0x0

    .line 27
    throw p0
.end method

.method public static N(I)I
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-nez p0, :cond_0

    .line 3
    .line 4
    const-string p0, "networkType"

    .line 5
    .line 6
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    move p0, v0

    .line 10
    :cond_0
    if-eqz p0, :cond_4

    .line 11
    .line 12
    add-int/lit8 v1, p0, -0x1

    .line 13
    .line 14
    if-lez v1, :cond_1

    .line 15
    .line 16
    const/4 v2, 0x4

    .line 17
    if-gt v1, v2, :cond_1

    .line 18
    .line 19
    move v0, v1

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    if-eqz v1, :cond_3

    .line 22
    .line 23
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 24
    .line 25
    const/16 v1, 0x1e

    .line 26
    .line 27
    if-lt v0, v1, :cond_2

    .line 28
    .line 29
    const/4 v0, 0x6

    .line 30
    if-ne p0, v0, :cond_2

    .line 31
    .line 32
    const/4 v0, 0x5

    .line 33
    goto :goto_0

    .line 34
    :cond_2
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 35
    .line 36
    new-instance v1, Ljava/lang/StringBuilder;

    .line 37
    .line 38
    const-string v2, "Could not convert "

    .line 39
    .line 40
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    invoke-static {p0}, Lbou;->W(I)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    const-string p0, " to int"

    .line 51
    .line 52
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    throw v0

    .line 63
    :cond_3
    :goto_0
    return v0

    .line 64
    :cond_4
    const/4 p0, 0x0

    .line 65
    throw p0
.end method

.method public static O(I)I
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-nez p0, :cond_0

    .line 3
    .line 4
    const-string p0, "policy"

    .line 5
    .line 6
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    move p0, v0

    .line 10
    :cond_0
    if-eqz p0, :cond_2

    .line 11
    .line 12
    add-int/lit8 p0, p0, -0x1

    .line 13
    .line 14
    if-eqz p0, :cond_1

    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    if-eq p0, v0, :cond_1

    .line 18
    .line 19
    new-instance p0, Lacti;

    .line 20
    .line 21
    invoke-direct {p0}, Lacti;-><init>()V

    .line 22
    .line 23
    .line 24
    throw p0

    .line 25
    :cond_1
    return v0

    .line 26
    :cond_2
    const/4 p0, 0x0

    .line 27
    throw p0
.end method

.method public static P(I)I
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eqz p0, :cond_1

    .line 3
    .line 4
    if-ne p0, v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 9
    .line 10
    const-string v1, "Could not convert "

    .line 11
    .line 12
    const-string v2, " to BackoffPolicy"

    .line 13
    .line 14
    invoke-static {p0, v1, v2}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    throw v0

    .line 22
    :cond_1
    :goto_0
    return v0
.end method

.method public static Q(I)I
    .locals 3

    .line 1
    if-ltz p0, :cond_0

    .line 2
    .line 3
    const/4 v0, 0x4

    .line 4
    if-gt p0, v0, :cond_0

    .line 5
    .line 6
    add-int/lit8 p0, p0, 0x1

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 10
    .line 11
    const/16 v1, 0x1e

    .line 12
    .line 13
    if-lt v0, v1, :cond_1

    .line 14
    .line 15
    const/4 v0, 0x5

    .line 16
    if-ne p0, v0, :cond_1

    .line 17
    .line 18
    const/4 p0, 0x6

    .line 19
    :goto_0
    return p0

    .line 20
    :cond_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 21
    .line 22
    const-string v1, "Could not convert "

    .line 23
    .line 24
    const-string v2, " to NetworkType"

    .line 25
    .line 26
    invoke-static {p0, v1, v2}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    throw v0
.end method

.method public static R(I)I
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eqz p0, :cond_1

    .line 3
    .line 4
    if-ne p0, v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 9
    .line 10
    const-string v1, "Could not convert "

    .line 11
    .line 12
    const-string v2, " to OutOfQuotaPolicy"

    .line 13
    .line 14
    invoke-static {p0, v1, v2}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    throw v0

    .line 22
    :cond_1
    :goto_0
    return v0
.end method

.method public static S(Ldbg;)Ldaz;
    .locals 2

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "<this>"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget v0, p0, Ldbg;->s:I

    .line 9
    .line 10
    new-instance v1, Ldaz;

    .line 11
    .line 12
    iget-object p0, p0, Ldbg;->b:Ljava/lang/String;

    .line 13
    .line 14
    invoke-direct {v1, p0, v0}, Ldaz;-><init>(Ljava/lang/String;I)V

    .line 15
    .line 16
    .line 17
    return-object v1
.end method

.method public static T(Ldam;Ljava/lang/String;)Ljava/util/List;
    .locals 2

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p1, :cond_1

    .line 9
    .line 10
    const-string v1, "id"

    .line 11
    .line 12
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    new-instance v1, Ljava/util/LinkedHashSet;

    .line 16
    .line 17
    invoke-direct {v1}, Ljava/util/LinkedHashSet;-><init>()V

    .line 18
    .line 19
    .line 20
    invoke-interface {p0, p1}, Ldam;->a(Ljava/lang/String;)Ljava/util/List;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    if-nez p1, :cond_2

    .line 25
    .line 26
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    :cond_2
    new-instance v0, Ljava/util/ArrayList;

    .line 30
    .line 31
    invoke-direct {v0, p1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 32
    .line 33
    .line 34
    :goto_0
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    if-nez p1, :cond_3

    .line 39
    .line 40
    invoke-static {v0}, Lzws;->ay(Ljava/util/List;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    check-cast p1, Ljava/lang/String;

    .line 45
    .line 46
    invoke-interface {v1, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    invoke-interface {p0, p1}, Ldam;->a(Ljava/lang/String;)Ljava/util/List;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    invoke-interface {v0, p1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_3
    invoke-static {v1}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    return-object p0
.end method

.method public static U(Landroid/content/Context;)Ljava/io/File;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "context"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-string v0, "androidx.work.workdb"

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Landroid/content/Context;->getDatabasePath(Ljava/lang/String;)Ljava/io/File;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    const-string v0, "getDatabasePath(...)"

    .line 15
    .line 16
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    return-object p0
.end method

.method public static V(Landroid/content/Context;)Lcwj;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "context"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-static {p0}, Lcyd;->d(Landroid/content/Context;)Lcyd;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public static synthetic W(I)Ljava/lang/String;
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
    const-string p0, "TEMPORARILY_UNMETERED"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :pswitch_1
    const-string p0, "METERED"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :pswitch_2
    const-string p0, "NOT_ROAMING"

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :pswitch_3
    const-string p0, "UNMETERED"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :pswitch_4
    const-string p0, "CONNECTED"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_5
    const-string p0, "NOT_REQUIRED"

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

.method public static X(Lacwc;ILacxw;)Lycb;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string p1, "context"

    .line 4
    .line 5
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance p1, Lcvt;

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    invoke-direct {p1, p0, v0, p2}, Lcvt;-><init>(Lacwc;ILacxw;)V

    .line 12
    .line 13
    .line 14
    invoke-static {p1}, Lbou;->C(Lbdk;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public static Y([B)Lcvl;
    .locals 13

    .line 1
    const-string v0, "Error in Data#fromByteArray: "

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const-string v1, "bytes"

    .line 6
    .line 7
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    array-length v1, p0

    .line 11
    const/16 v2, 0x2800

    .line 12
    .line 13
    if-gt v1, v2, :cond_1f

    .line 14
    .line 15
    if-nez v1, :cond_1

    .line 16
    .line 17
    sget-object p0, Lcvl;->a:Lcvl;

    .line 18
    .line 19
    return-object p0

    .line 20
    :cond_1
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 21
    .line 22
    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 23
    .line 24
    .line 25
    :try_start_0
    new-instance v2, Ljava/io/ByteArrayInputStream;

    .line 26
    .line 27
    invoke-direct {v2, p0}, Ljava/io/ByteArrayInputStream;-><init>([B)V

    .line 28
    .line 29
    .line 30
    const/4 p0, 0x2

    .line 31
    new-array v3, p0, [B

    .line 32
    .line 33
    invoke-virtual {v2, v3}, Ljava/io/ByteArrayInputStream;->read([B)I

    .line 34
    .line 35
    .line 36
    const/4 v4, 0x0

    .line 37
    aget-byte v5, v3, v4

    .line 38
    .line 39
    const/16 v6, -0x54

    .line 40
    .line 41
    const/4 v7, 0x1

    .line 42
    if-ne v5, v6, :cond_2

    .line 43
    .line 44
    aget-byte v3, v3, v7

    .line 45
    .line 46
    const/16 v5, -0x13

    .line 47
    .line 48
    if-ne v3, v5, :cond_2

    .line 49
    .line 50
    move v3, v7

    .line 51
    goto :goto_0

    .line 52
    :cond_2
    move v3, v4

    .line 53
    :goto_0
    invoke-virtual {v2}, Ljava/io/ByteArrayInputStream;->reset()V

    .line 54
    .line 55
    .line 56
    if-eqz v3, :cond_4

    .line 57
    .line 58
    new-instance p0, Ljava/io/ObjectInputStream;

    .line 59
    .line 60
    invoke-direct {p0, v2}, Ljava/io/ObjectInputStream;-><init>(Ljava/io/InputStream;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/ClassNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 61
    .line 62
    .line 63
    :try_start_1
    invoke-virtual {p0}, Ljava/io/ObjectInputStream;->readInt()I

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    :goto_1
    if-ge v4, v2, :cond_3

    .line 68
    .line 69
    invoke-virtual {p0}, Ljava/io/ObjectInputStream;->readUTF()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    invoke-virtual {p0}, Ljava/io/ObjectInputStream;->readObject()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v5

    .line 77
    invoke-interface {v1, v3, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 78
    .line 79
    .line 80
    add-int/lit8 v4, v4, 0x1

    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_3
    :try_start_2
    invoke-interface {p0}, Ljava/io/Closeable;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/ClassNotFoundException; {:try_start_2 .. :try_end_2} :catch_0

    .line 84
    .line 85
    .line 86
    goto/16 :goto_d

    .line 87
    .line 88
    :catchall_0
    move-exception v2

    .line 89
    :try_start_3
    throw v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 90
    :catchall_1
    move-exception v3

    .line 91
    :try_start_4
    invoke-interface {p0}, Ljava/io/Closeable;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 92
    .line 93
    .line 94
    goto :goto_2

    .line 95
    :catchall_2
    move-exception p0

    .line 96
    :try_start_5
    invoke-static {v2, p0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 97
    .line 98
    .line 99
    :goto_2
    throw v3

    .line 100
    :cond_4
    new-instance v3, Ljava/io/DataInputStream;

    .line 101
    .line 102
    invoke-direct {v3, v2}, Ljava/io/DataInputStream;-><init>(Ljava/io/InputStream;)V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1
    .catch Ljava/lang/ClassNotFoundException; {:try_start_5 .. :try_end_5} :catch_0

    .line 103
    .line 104
    .line 105
    :try_start_6
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readShort()S

    .line 106
    .line 107
    .line 108
    move-result v2

    .line 109
    const/16 v5, -0x5411

    .line 110
    .line 111
    if-ne v2, v5, :cond_1e

    .line 112
    .line 113
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readShort()S

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    if-ne v2, v7, :cond_1d

    .line 118
    .line 119
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readInt()I

    .line 120
    .line 121
    .line 122
    move-result v2

    .line 123
    move v5, v4

    .line 124
    :goto_3
    if-ge v5, v2, :cond_1c

    .line 125
    .line 126
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readByte()B

    .line 127
    .line 128
    .line 129
    move-result v6

    .line 130
    const/4 v8, 0x0

    .line 131
    if-eqz v6, :cond_1a

    .line 132
    .line 133
    if-ne v6, v7, :cond_5

    .line 134
    .line 135
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readBoolean()Z

    .line 136
    .line 137
    .line 138
    move-result v6

    .line 139
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 140
    .line 141
    .line 142
    move-result-object v8

    .line 143
    goto/16 :goto_b

    .line 144
    .line 145
    :cond_5
    if-ne v6, p0, :cond_6

    .line 146
    .line 147
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readByte()B

    .line 148
    .line 149
    .line 150
    move-result v6

    .line 151
    invoke-static {v6}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 152
    .line 153
    .line 154
    move-result-object v8

    .line 155
    goto/16 :goto_b

    .line 156
    .line 157
    :cond_6
    const/4 v9, 0x3

    .line 158
    if-ne v6, v9, :cond_7

    .line 159
    .line 160
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readInt()I

    .line 161
    .line 162
    .line 163
    move-result v6

    .line 164
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 165
    .line 166
    .line 167
    move-result-object v8

    .line 168
    goto/16 :goto_b

    .line 169
    .line 170
    :cond_7
    const/4 v9, 0x4

    .line 171
    if-ne v6, v9, :cond_8

    .line 172
    .line 173
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readLong()J

    .line 174
    .line 175
    .line 176
    move-result-wide v8

    .line 177
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 178
    .line 179
    .line 180
    move-result-object v8

    .line 181
    goto/16 :goto_b

    .line 182
    .line 183
    :cond_8
    const/4 v9, 0x5

    .line 184
    if-ne v6, v9, :cond_9

    .line 185
    .line 186
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readFloat()F

    .line 187
    .line 188
    .line 189
    move-result v6

    .line 190
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 191
    .line 192
    .line 193
    move-result-object v8

    .line 194
    goto/16 :goto_b

    .line 195
    .line 196
    :cond_9
    const/4 v9, 0x6

    .line 197
    if-ne v6, v9, :cond_a

    .line 198
    .line 199
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readDouble()D

    .line 200
    .line 201
    .line 202
    move-result-wide v8

    .line 203
    invoke-static {v8, v9}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 204
    .line 205
    .line 206
    move-result-object v8

    .line 207
    goto/16 :goto_b

    .line 208
    .line 209
    :cond_a
    const/4 v9, 0x7

    .line 210
    if-ne v6, v9, :cond_b

    .line 211
    .line 212
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readUTF()Ljava/lang/String;

    .line 213
    .line 214
    .line 215
    move-result-object v8

    .line 216
    goto/16 :goto_b

    .line 217
    .line 218
    :cond_b
    const/16 v9, 0x8

    .line 219
    .line 220
    if-ne v6, v9, :cond_d

    .line 221
    .line 222
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readInt()I

    .line 223
    .line 224
    .line 225
    move-result v6

    .line 226
    new-array v8, v6, [Ljava/lang/Boolean;

    .line 227
    .line 228
    move v9, v4

    .line 229
    :goto_4
    if-ge v9, v6, :cond_c

    .line 230
    .line 231
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readBoolean()Z

    .line 232
    .line 233
    .line 234
    move-result v10

    .line 235
    invoke-static {v10}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 236
    .line 237
    .line 238
    move-result-object v10

    .line 239
    aput-object v10, v8, v9

    .line 240
    .line 241
    add-int/lit8 v9, v9, 0x1

    .line 242
    .line 243
    goto :goto_4

    .line 244
    :cond_c
    check-cast v8, Ljava/io/Serializable;

    .line 245
    .line 246
    goto/16 :goto_b

    .line 247
    .line 248
    :cond_d
    const/16 v9, 0x9

    .line 249
    .line 250
    if-ne v6, v9, :cond_f

    .line 251
    .line 252
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readInt()I

    .line 253
    .line 254
    .line 255
    move-result v6

    .line 256
    new-array v8, v6, [Ljava/lang/Byte;

    .line 257
    .line 258
    move v9, v4

    .line 259
    :goto_5
    if-ge v9, v6, :cond_e

    .line 260
    .line 261
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readByte()B

    .line 262
    .line 263
    .line 264
    move-result v10

    .line 265
    invoke-static {v10}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 266
    .line 267
    .line 268
    move-result-object v10

    .line 269
    aput-object v10, v8, v9

    .line 270
    .line 271
    add-int/lit8 v9, v9, 0x1

    .line 272
    .line 273
    goto :goto_5

    .line 274
    :cond_e
    check-cast v8, Ljava/io/Serializable;

    .line 275
    .line 276
    goto/16 :goto_b

    .line 277
    .line 278
    :cond_f
    const/16 v9, 0xa

    .line 279
    .line 280
    if-ne v6, v9, :cond_11

    .line 281
    .line 282
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readInt()I

    .line 283
    .line 284
    .line 285
    move-result v6

    .line 286
    new-array v8, v6, [Ljava/lang/Integer;

    .line 287
    .line 288
    move v9, v4

    .line 289
    :goto_6
    if-ge v9, v6, :cond_10

    .line 290
    .line 291
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readInt()I

    .line 292
    .line 293
    .line 294
    move-result v10

    .line 295
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 296
    .line 297
    .line 298
    move-result-object v10

    .line 299
    aput-object v10, v8, v9

    .line 300
    .line 301
    add-int/lit8 v9, v9, 0x1

    .line 302
    .line 303
    goto :goto_6

    .line 304
    :cond_10
    check-cast v8, Ljava/io/Serializable;

    .line 305
    .line 306
    goto/16 :goto_b

    .line 307
    .line 308
    :cond_11
    const/16 v9, 0xb

    .line 309
    .line 310
    if-ne v6, v9, :cond_13

    .line 311
    .line 312
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readInt()I

    .line 313
    .line 314
    .line 315
    move-result v6

    .line 316
    new-array v8, v6, [Ljava/lang/Long;

    .line 317
    .line 318
    move v9, v4

    .line 319
    :goto_7
    if-ge v9, v6, :cond_12

    .line 320
    .line 321
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readLong()J

    .line 322
    .line 323
    .line 324
    move-result-wide v10

    .line 325
    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 326
    .line 327
    .line 328
    move-result-object v10

    .line 329
    aput-object v10, v8, v9

    .line 330
    .line 331
    add-int/lit8 v9, v9, 0x1

    .line 332
    .line 333
    goto :goto_7

    .line 334
    :cond_12
    check-cast v8, Ljava/io/Serializable;

    .line 335
    .line 336
    goto :goto_b

    .line 337
    :cond_13
    const/16 v9, 0xc

    .line 338
    .line 339
    if-ne v6, v9, :cond_15

    .line 340
    .line 341
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readInt()I

    .line 342
    .line 343
    .line 344
    move-result v6

    .line 345
    new-array v8, v6, [Ljava/lang/Float;

    .line 346
    .line 347
    move v9, v4

    .line 348
    :goto_8
    if-ge v9, v6, :cond_14

    .line 349
    .line 350
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readFloat()F

    .line 351
    .line 352
    .line 353
    move-result v10

    .line 354
    invoke-static {v10}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 355
    .line 356
    .line 357
    move-result-object v10

    .line 358
    aput-object v10, v8, v9

    .line 359
    .line 360
    add-int/lit8 v9, v9, 0x1

    .line 361
    .line 362
    goto :goto_8

    .line 363
    :cond_14
    check-cast v8, Ljava/io/Serializable;

    .line 364
    .line 365
    goto :goto_b

    .line 366
    :cond_15
    const/16 v9, 0xd

    .line 367
    .line 368
    if-ne v6, v9, :cond_17

    .line 369
    .line 370
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readInt()I

    .line 371
    .line 372
    .line 373
    move-result v6

    .line 374
    new-array v8, v6, [Ljava/lang/Double;

    .line 375
    .line 376
    move v9, v4

    .line 377
    :goto_9
    if-ge v9, v6, :cond_16

    .line 378
    .line 379
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readDouble()D

    .line 380
    .line 381
    .line 382
    move-result-wide v10

    .line 383
    invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 384
    .line 385
    .line 386
    move-result-object v10

    .line 387
    aput-object v10, v8, v9

    .line 388
    .line 389
    add-int/lit8 v9, v9, 0x1

    .line 390
    .line 391
    goto :goto_9

    .line 392
    :cond_16
    check-cast v8, Ljava/io/Serializable;

    .line 393
    .line 394
    goto :goto_b

    .line 395
    :cond_17
    const/16 v9, 0xe

    .line 396
    .line 397
    if-ne v6, v9, :cond_1b

    .line 398
    .line 399
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readInt()I

    .line 400
    .line 401
    .line 402
    move-result v6

    .line 403
    new-array v9, v6, [Ljava/lang/String;

    .line 404
    .line 405
    move v10, v4

    .line 406
    :goto_a
    if-ge v10, v6, :cond_19

    .line 407
    .line 408
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readUTF()Ljava/lang/String;

    .line 409
    .line 410
    .line 411
    move-result-object v11

    .line 412
    const-string v12, "androidx.work.Data-95ed6082-b8e9-46e8-a73f-ff56f00f5d9d"

    .line 413
    .line 414
    invoke-static {v11, v12}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 415
    .line 416
    .line 417
    move-result v12

    .line 418
    if-ne v7, v12, :cond_18

    .line 419
    .line 420
    move-object v11, v8

    .line 421
    :cond_18
    aput-object v11, v9, v10

    .line 422
    .line 423
    add-int/lit8 v10, v10, 0x1

    .line 424
    .line 425
    goto :goto_a

    .line 426
    :cond_19
    move-object v8, v9

    .line 427
    check-cast v8, Ljava/io/Serializable;

    .line 428
    .line 429
    :cond_1a
    :goto_b
    invoke-virtual {v3}, Ljava/io/DataInputStream;->readUTF()Ljava/lang/String;

    .line 430
    .line 431
    .line 432
    move-result-object v6

    .line 433
    invoke-interface {v1, v6, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 434
    .line 435
    .line 436
    add-int/lit8 v5, v5, 0x1

    .line 437
    .line 438
    goto/16 :goto_3

    .line 439
    .line 440
    :cond_1b
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 441
    .line 442
    const-string v2, "Unsupported type "

    .line 443
    .line 444
    invoke-static {v6, v2}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 445
    .line 446
    .line 447
    move-result-object v2

    .line 448
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 449
    .line 450
    .line 451
    throw p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 452
    :cond_1c
    :try_start_7
    invoke-interface {v3}, Ljava/io/Closeable;->close()V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_1
    .catch Ljava/lang/ClassNotFoundException; {:try_start_7 .. :try_end_7} :catch_0

    .line 453
    .line 454
    .line 455
    goto :goto_d

    .line 456
    :cond_1d
    :try_start_8
    const-string p0, "Unsupported version number: "

    .line 457
    .line 458
    invoke-static {v2, p0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 459
    .line 460
    .line 461
    move-result-object p0

    .line 462
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 463
    .line 464
    invoke-direct {v2, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 465
    .line 466
    .line 467
    throw v2

    .line 468
    :cond_1e
    const-string p0, "Magic number doesn\'t match: "

    .line 469
    .line 470
    invoke-static {v2, p0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 471
    .line 472
    .line 473
    move-result-object p0

    .line 474
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 475
    .line 476
    invoke-direct {v2, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 477
    .line 478
    .line 479
    throw v2
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 480
    :catchall_3
    move-exception p0

    .line 481
    :try_start_9
    throw p0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 482
    :catchall_4
    move-exception v2

    .line 483
    :try_start_a
    invoke-interface {v3}, Ljava/io/Closeable;->close()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 484
    .line 485
    .line 486
    goto :goto_c

    .line 487
    :catchall_5
    move-exception v3

    .line 488
    :try_start_b
    invoke-static {p0, v3}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 489
    .line 490
    .line 491
    :goto_c
    throw v2
    :try_end_b
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_1
    .catch Ljava/lang/ClassNotFoundException; {:try_start_b .. :try_end_b} :catch_0

    .line 492
    :catch_0
    move-exception p0

    .line 493
    sget-object v2, Lcvm;->a:Ljava/lang/String;

    .line 494
    .line 495
    invoke-static {}, Lcvy;->b()V

    .line 496
    .line 497
    .line 498
    invoke-static {v2, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 499
    .line 500
    .line 501
    goto :goto_d

    .line 502
    :catch_1
    move-exception p0

    .line 503
    sget-object v2, Lcvm;->a:Ljava/lang/String;

    .line 504
    .line 505
    invoke-static {}, Lcvy;->b()V

    .line 506
    .line 507
    .line 508
    invoke-static {v2, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 509
    .line 510
    .line 511
    :goto_d
    new-instance p0, Lcvl;

    .line 512
    .line 513
    invoke-direct {p0, v1}, Lcvl;-><init>(Ljava/util/Map;)V

    .line 514
    .line 515
    .line 516
    return-object p0

    .line 517
    :cond_1f
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 518
    .line 519
    const-string v0, "Data cannot occupy more than 10240 bytes when serialized"

    .line 520
    .line 521
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 522
    .line 523
    .line 524
    throw p0
.end method

.method public static Z(Lcvl;)[B
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const-string v1, "data"

    .line 6
    .line 7
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    const/4 v1, 0x0

    .line 11
    :try_start_0
    new-instance v2, Ljava/io/ByteArrayOutputStream;

    .line 12
    .line 13
    invoke-direct {v2}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 14
    .line 15
    .line 16
    new-instance v3, Ljava/io/DataOutputStream;

    .line 17
    .line 18
    invoke-direct {v3, v2}, Ljava/io/DataOutputStream;-><init>(Ljava/io/OutputStream;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 19
    .line 20
    .line 21
    const/16 v4, -0x5411

    .line 22
    .line 23
    :try_start_1
    invoke-virtual {v3, v4}, Ljava/io/DataOutputStream;->writeShort(I)V

    .line 24
    .line 25
    .line 26
    const/4 v4, 0x1

    .line 27
    invoke-virtual {v3, v4}, Ljava/io/DataOutputStream;->writeShort(I)V

    .line 28
    .line 29
    .line 30
    iget-object v0, v0, Lcvl;->b:Ljava/util/Map;

    .line 31
    .line 32
    invoke-interface {v0}, Ljava/util/Map;->size()I

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    invoke-virtual {v3, v5}, Ljava/io/DataOutputStream;->writeInt(I)V

    .line 37
    .line 38
    .line 39
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 48
    .line 49
    .line 50
    move-result v5

    .line 51
    if-eqz v5, :cond_26

    .line 52
    .line 53
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v5

    .line 57
    check-cast v5, Ljava/util/Map$Entry;

    .line 58
    .line 59
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v6

    .line 63
    check-cast v6, Ljava/lang/String;

    .line 64
    .line 65
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v5

    .line 69
    if-nez v5, :cond_1

    .line 70
    .line 71
    invoke-virtual {v3, v1}, Ljava/io/DataOutputStream;->writeByte(I)V

    .line 72
    .line 73
    .line 74
    goto/16 :goto_a

    .line 75
    .line 76
    :cond_1
    instance-of v7, v5, Ljava/lang/Boolean;

    .line 77
    .line 78
    if-eqz v7, :cond_2

    .line 79
    .line 80
    invoke-virtual {v3, v4}, Ljava/io/DataOutputStream;->writeByte(I)V

    .line 81
    .line 82
    .line 83
    check-cast v5, Ljava/lang/Boolean;

    .line 84
    .line 85
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 86
    .line 87
    .line 88
    move-result v5

    .line 89
    invoke-virtual {v3, v5}, Ljava/io/DataOutputStream;->writeBoolean(Z)V

    .line 90
    .line 91
    .line 92
    goto/16 :goto_a

    .line 93
    .line 94
    :cond_2
    instance-of v7, v5, Ljava/lang/Byte;

    .line 95
    .line 96
    if-eqz v7, :cond_3

    .line 97
    .line 98
    const/4 v7, 0x2

    .line 99
    invoke-virtual {v3, v7}, Ljava/io/DataOutputStream;->writeByte(I)V

    .line 100
    .line 101
    .line 102
    check-cast v5, Ljava/lang/Number;

    .line 103
    .line 104
    invoke-virtual {v5}, Ljava/lang/Number;->byteValue()B

    .line 105
    .line 106
    .line 107
    move-result v5

    .line 108
    invoke-virtual {v3, v5}, Ljava/io/DataOutputStream;->writeByte(I)V

    .line 109
    .line 110
    .line 111
    goto/16 :goto_a

    .line 112
    .line 113
    :cond_3
    instance-of v7, v5, Ljava/lang/Integer;

    .line 114
    .line 115
    if-eqz v7, :cond_4

    .line 116
    .line 117
    const/4 v7, 0x3

    .line 118
    invoke-virtual {v3, v7}, Ljava/io/DataOutputStream;->writeByte(I)V

    .line 119
    .line 120
    .line 121
    check-cast v5, Ljava/lang/Number;

    .line 122
    .line 123
    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    .line 124
    .line 125
    .line 126
    move-result v5

    .line 127
    invoke-virtual {v3, v5}, Ljava/io/DataOutputStream;->writeInt(I)V

    .line 128
    .line 129
    .line 130
    goto/16 :goto_a

    .line 131
    .line 132
    :cond_4
    instance-of v7, v5, Ljava/lang/Long;

    .line 133
    .line 134
    if-eqz v7, :cond_5

    .line 135
    .line 136
    const/4 v7, 0x4

    .line 137
    invoke-virtual {v3, v7}, Ljava/io/DataOutputStream;->writeByte(I)V

    .line 138
    .line 139
    .line 140
    check-cast v5, Ljava/lang/Number;

    .line 141
    .line 142
    invoke-virtual {v5}, Ljava/lang/Number;->longValue()J

    .line 143
    .line 144
    .line 145
    move-result-wide v7

    .line 146
    invoke-virtual {v3, v7, v8}, Ljava/io/DataOutputStream;->writeLong(J)V

    .line 147
    .line 148
    .line 149
    goto/16 :goto_a

    .line 150
    .line 151
    :cond_5
    instance-of v7, v5, Ljava/lang/Float;

    .line 152
    .line 153
    if-eqz v7, :cond_6

    .line 154
    .line 155
    const/4 v7, 0x5

    .line 156
    invoke-virtual {v3, v7}, Ljava/io/DataOutputStream;->writeByte(I)V

    .line 157
    .line 158
    .line 159
    check-cast v5, Ljava/lang/Number;

    .line 160
    .line 161
    invoke-virtual {v5}, Ljava/lang/Number;->floatValue()F

    .line 162
    .line 163
    .line 164
    move-result v5

    .line 165
    invoke-virtual {v3, v5}, Ljava/io/DataOutputStream;->writeFloat(F)V

    .line 166
    .line 167
    .line 168
    goto/16 :goto_a

    .line 169
    .line 170
    :cond_6
    instance-of v7, v5, Ljava/lang/Double;

    .line 171
    .line 172
    if-eqz v7, :cond_7

    .line 173
    .line 174
    const/4 v7, 0x6

    .line 175
    invoke-virtual {v3, v7}, Ljava/io/DataOutputStream;->writeByte(I)V

    .line 176
    .line 177
    .line 178
    check-cast v5, Ljava/lang/Number;

    .line 179
    .line 180
    invoke-virtual {v5}, Ljava/lang/Number;->doubleValue()D

    .line 181
    .line 182
    .line 183
    move-result-wide v7

    .line 184
    invoke-virtual {v3, v7, v8}, Ljava/io/DataOutputStream;->writeDouble(D)V

    .line 185
    .line 186
    .line 187
    goto/16 :goto_a

    .line 188
    .line 189
    :cond_7
    instance-of v7, v5, Ljava/lang/String;

    .line 190
    .line 191
    if-eqz v7, :cond_8

    .line 192
    .line 193
    const/4 v7, 0x7

    .line 194
    invoke-virtual {v3, v7}, Ljava/io/DataOutputStream;->writeByte(I)V

    .line 195
    .line 196
    .line 197
    check-cast v5, Ljava/lang/String;

    .line 198
    .line 199
    invoke-virtual {v3, v5}, Ljava/io/DataOutputStream;->writeUTF(Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    goto/16 :goto_a

    .line 203
    .line 204
    :cond_8
    instance-of v7, v5, [Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 205
    .line 206
    const-string v8, "Unsupported value type "

    .line 207
    .line 208
    if-eqz v7, :cond_25

    .line 209
    .line 210
    :try_start_2
    check-cast v5, [Ljava/lang/Object;

    .line 211
    .line 212
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 213
    .line 214
    .line 215
    move-result-object v7

    .line 216
    sget v9, Lacyy;->a:I

    .line 217
    .line 218
    new-instance v9, Lacyj;

    .line 219
    .line 220
    invoke-direct {v9, v7}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 221
    .line 222
    .line 223
    const-class v7, [Ljava/lang/Boolean;

    .line 224
    .line 225
    new-instance v10, Lacyj;

    .line 226
    .line 227
    invoke-direct {v10, v7}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 228
    .line 229
    .line 230
    invoke-static {v9, v10}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    move-result v7

    .line 234
    const/16 v10, 0xd

    .line 235
    .line 236
    const/16 v11, 0xc

    .line 237
    .line 238
    const/16 v12, 0xb

    .line 239
    .line 240
    const/16 v13, 0xa

    .line 241
    .line 242
    const/16 v14, 0x9

    .line 243
    .line 244
    const/16 v15, 0x8

    .line 245
    .line 246
    if-eqz v7, :cond_9

    .line 247
    .line 248
    move v4, v15

    .line 249
    goto :goto_1

    .line 250
    :cond_9
    const-class v7, [Ljava/lang/Byte;

    .line 251
    .line 252
    new-instance v4, Lacyj;

    .line 253
    .line 254
    invoke-direct {v4, v7}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 255
    .line 256
    .line 257
    invoke-static {v9, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 258
    .line 259
    .line 260
    move-result v4

    .line 261
    if-eqz v4, :cond_a

    .line 262
    .line 263
    move v4, v14

    .line 264
    goto :goto_1

    .line 265
    :cond_a
    const-class v4, [Ljava/lang/Integer;

    .line 266
    .line 267
    new-instance v7, Lacyj;

    .line 268
    .line 269
    invoke-direct {v7, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 270
    .line 271
    .line 272
    invoke-static {v9, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 273
    .line 274
    .line 275
    move-result v4

    .line 276
    if-eqz v4, :cond_b

    .line 277
    .line 278
    move v4, v13

    .line 279
    goto :goto_1

    .line 280
    :cond_b
    const-class v4, [Ljava/lang/Long;

    .line 281
    .line 282
    new-instance v7, Lacyj;

    .line 283
    .line 284
    invoke-direct {v7, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 285
    .line 286
    .line 287
    invoke-static {v9, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 288
    .line 289
    .line 290
    move-result v4

    .line 291
    if-eqz v4, :cond_c

    .line 292
    .line 293
    move v4, v12

    .line 294
    goto :goto_1

    .line 295
    :cond_c
    const-class v4, [Ljava/lang/Float;

    .line 296
    .line 297
    new-instance v7, Lacyj;

    .line 298
    .line 299
    invoke-direct {v7, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 300
    .line 301
    .line 302
    invoke-static {v9, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 303
    .line 304
    .line 305
    move-result v4

    .line 306
    if-eqz v4, :cond_d

    .line 307
    .line 308
    move v4, v11

    .line 309
    goto :goto_1

    .line 310
    :cond_d
    const-class v4, [Ljava/lang/Double;

    .line 311
    .line 312
    new-instance v7, Lacyj;

    .line 313
    .line 314
    invoke-direct {v7, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 315
    .line 316
    .line 317
    invoke-static {v9, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 318
    .line 319
    .line 320
    move-result v4

    .line 321
    if-eqz v4, :cond_e

    .line 322
    .line 323
    move v4, v10

    .line 324
    goto :goto_1

    .line 325
    :cond_e
    const-class v4, [Ljava/lang/String;

    .line 326
    .line 327
    new-instance v7, Lacyj;

    .line 328
    .line 329
    invoke-direct {v7, v4}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 330
    .line 331
    .line 332
    invoke-static {v9, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 333
    .line 334
    .line 335
    move-result v4

    .line 336
    if-eqz v4, :cond_24

    .line 337
    .line 338
    const/16 v4, 0xe

    .line 339
    .line 340
    :goto_1
    invoke-virtual {v3, v4}, Ljava/io/DataOutputStream;->writeByte(I)V

    .line 341
    .line 342
    .line 343
    array-length v7, v5

    .line 344
    invoke-virtual {v3, v7}, Ljava/io/DataOutputStream;->writeInt(I)V

    .line 345
    .line 346
    .line 347
    move v8, v1

    .line 348
    :goto_2
    if-ge v8, v7, :cond_23

    .line 349
    .line 350
    aget-object v9, v5, v8

    .line 351
    .line 352
    const/16 v16, 0x0

    .line 353
    .line 354
    if-ne v4, v15, :cond_11

    .line 355
    .line 356
    instance-of v15, v9, Ljava/lang/Boolean;

    .line 357
    .line 358
    if-eqz v15, :cond_f

    .line 359
    .line 360
    move-object/from16 v16, v9

    .line 361
    .line 362
    check-cast v16, Ljava/lang/Boolean;

    .line 363
    .line 364
    :cond_f
    if-eqz v16, :cond_10

    .line 365
    .line 366
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Boolean;->booleanValue()Z

    .line 367
    .line 368
    .line 369
    move-result v9

    .line 370
    goto :goto_3

    .line 371
    :cond_10
    move v9, v1

    .line 372
    :goto_3
    invoke-virtual {v3, v9}, Ljava/io/DataOutputStream;->writeBoolean(Z)V

    .line 373
    .line 374
    .line 375
    goto/16 :goto_9

    .line 376
    .line 377
    :cond_11
    if-ne v4, v14, :cond_14

    .line 378
    .line 379
    instance-of v15, v9, Ljava/lang/Byte;

    .line 380
    .line 381
    if-eqz v15, :cond_12

    .line 382
    .line 383
    move-object/from16 v16, v9

    .line 384
    .line 385
    check-cast v16, Ljava/lang/Byte;

    .line 386
    .line 387
    :cond_12
    if-eqz v16, :cond_13

    .line 388
    .line 389
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Byte;->byteValue()B

    .line 390
    .line 391
    .line 392
    move-result v9

    .line 393
    goto :goto_4

    .line 394
    :cond_13
    move v9, v1

    .line 395
    :goto_4
    invoke-virtual {v3, v9}, Ljava/io/DataOutputStream;->writeByte(I)V

    .line 396
    .line 397
    .line 398
    goto/16 :goto_9

    .line 399
    .line 400
    :cond_14
    if-ne v4, v13, :cond_17

    .line 401
    .line 402
    instance-of v15, v9, Ljava/lang/Integer;

    .line 403
    .line 404
    if-eqz v15, :cond_15

    .line 405
    .line 406
    move-object/from16 v16, v9

    .line 407
    .line 408
    check-cast v16, Ljava/lang/Integer;

    .line 409
    .line 410
    :cond_15
    if-eqz v16, :cond_16

    .line 411
    .line 412
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Integer;->intValue()I

    .line 413
    .line 414
    .line 415
    move-result v9

    .line 416
    goto :goto_5

    .line 417
    :cond_16
    move v9, v1

    .line 418
    :goto_5
    invoke-virtual {v3, v9}, Ljava/io/DataOutputStream;->writeInt(I)V

    .line 419
    .line 420
    .line 421
    goto :goto_9

    .line 422
    :cond_17
    if-ne v4, v12, :cond_1a

    .line 423
    .line 424
    instance-of v15, v9, Ljava/lang/Long;

    .line 425
    .line 426
    if-eqz v15, :cond_18

    .line 427
    .line 428
    move-object/from16 v16, v9

    .line 429
    .line 430
    check-cast v16, Ljava/lang/Long;

    .line 431
    .line 432
    :cond_18
    if-eqz v16, :cond_19

    .line 433
    .line 434
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Long;->longValue()J

    .line 435
    .line 436
    .line 437
    move-result-wide v16

    .line 438
    goto :goto_6

    .line 439
    :cond_19
    const-wide/16 v16, 0x0

    .line 440
    .line 441
    :goto_6
    move-wide/from16 v12, v16

    .line 442
    .line 443
    invoke-virtual {v3, v12, v13}, Ljava/io/DataOutputStream;->writeLong(J)V

    .line 444
    .line 445
    .line 446
    goto :goto_9

    .line 447
    :cond_1a
    if-ne v4, v11, :cond_1d

    .line 448
    .line 449
    instance-of v12, v9, Ljava/lang/Float;

    .line 450
    .line 451
    if-eqz v12, :cond_1b

    .line 452
    .line 453
    move-object/from16 v16, v9

    .line 454
    .line 455
    check-cast v16, Ljava/lang/Float;

    .line 456
    .line 457
    :cond_1b
    if-eqz v16, :cond_1c

    .line 458
    .line 459
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Float;->floatValue()F

    .line 460
    .line 461
    .line 462
    move-result v9

    .line 463
    goto :goto_7

    .line 464
    :cond_1c
    const/4 v9, 0x0

    .line 465
    :goto_7
    invoke-virtual {v3, v9}, Ljava/io/DataOutputStream;->writeFloat(F)V

    .line 466
    .line 467
    .line 468
    goto :goto_9

    .line 469
    :cond_1d
    if-ne v4, v10, :cond_20

    .line 470
    .line 471
    instance-of v12, v9, Ljava/lang/Double;

    .line 472
    .line 473
    if-eqz v12, :cond_1e

    .line 474
    .line 475
    move-object/from16 v16, v9

    .line 476
    .line 477
    check-cast v16, Ljava/lang/Double;

    .line 478
    .line 479
    :cond_1e
    if-eqz v16, :cond_1f

    .line 480
    .line 481
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Double;->doubleValue()D

    .line 482
    .line 483
    .line 484
    move-result-wide v12

    .line 485
    goto :goto_8

    .line 486
    :cond_1f
    const-wide/16 v12, 0x0

    .line 487
    .line 488
    :goto_8
    invoke-virtual {v3, v12, v13}, Ljava/io/DataOutputStream;->writeDouble(D)V

    .line 489
    .line 490
    .line 491
    goto :goto_9

    .line 492
    :cond_20
    instance-of v12, v9, Ljava/lang/String;

    .line 493
    .line 494
    if-eqz v12, :cond_21

    .line 495
    .line 496
    move-object/from16 v16, v9

    .line 497
    .line 498
    check-cast v16, Ljava/lang/String;

    .line 499
    .line 500
    :cond_21
    const-string v9, "androidx.work.Data-95ed6082-b8e9-46e8-a73f-ff56f00f5d9d"

    .line 501
    .line 502
    if-eqz v16, :cond_22

    .line 503
    .line 504
    move-object/from16 v9, v16

    .line 505
    .line 506
    :cond_22
    invoke-virtual {v3, v9}, Ljava/io/DataOutputStream;->writeUTF(Ljava/lang/String;)V

    .line 507
    .line 508
    .line 509
    :goto_9
    add-int/lit8 v8, v8, 0x1

    .line 510
    .line 511
    const/16 v12, 0xb

    .line 512
    .line 513
    const/16 v13, 0xa

    .line 514
    .line 515
    const/16 v15, 0x8

    .line 516
    .line 517
    goto/16 :goto_2

    .line 518
    .line 519
    :cond_23
    :goto_a
    invoke-virtual {v3, v6}, Ljava/io/DataOutputStream;->writeUTF(Ljava/lang/String;)V

    .line 520
    .line 521
    .line 522
    const/4 v4, 0x1

    .line 523
    goto/16 :goto_0

    .line 524
    .line 525
    :cond_24
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 526
    .line 527
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 528
    .line 529
    .line 530
    move-result-object v2

    .line 531
    new-instance v4, Lacyj;

    .line 532
    .line 533
    invoke-direct {v4, v2}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 534
    .line 535
    .line 536
    invoke-interface {v4}, Laczr;->b()Ljava/lang/String;

    .line 537
    .line 538
    .line 539
    move-result-object v2

    .line 540
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 541
    .line 542
    .line 543
    move-result-object v2

    .line 544
    invoke-virtual {v8, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 545
    .line 546
    .line 547
    move-result-object v2

    .line 548
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 549
    .line 550
    .line 551
    throw v0

    .line 552
    :cond_25
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 553
    .line 554
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 555
    .line 556
    .line 557
    move-result-object v2

    .line 558
    sget v4, Lacyy;->a:I

    .line 559
    .line 560
    new-instance v4, Lacyj;

    .line 561
    .line 562
    invoke-direct {v4, v2}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 563
    .line 564
    .line 565
    invoke-interface {v4}, Laczr;->c()Ljava/lang/String;

    .line 566
    .line 567
    .line 568
    move-result-object v2

    .line 569
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 570
    .line 571
    .line 572
    move-result-object v2

    .line 573
    invoke-virtual {v8, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 574
    .line 575
    .line 576
    move-result-object v2

    .line 577
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 578
    .line 579
    .line 580
    throw v0

    .line 581
    :cond_26
    invoke-virtual {v3}, Ljava/io/DataOutputStream;->flush()V

    .line 582
    .line 583
    .line 584
    invoke-virtual {v3}, Ljava/io/DataOutputStream;->size()I

    .line 585
    .line 586
    .line 587
    move-result v0

    .line 588
    const/16 v4, 0x2800

    .line 589
    .line 590
    if-gt v0, v4, :cond_28

    .line 591
    .line 592
    invoke-virtual {v2}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 593
    .line 594
    .line 595
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 596
    :try_start_3
    invoke-interface {v3}, Ljava/io/Closeable;->close()V

    .line 597
    .line 598
    .line 599
    if-nez v0, :cond_27

    .line 600
    .line 601
    invoke-static {}, Lacyo;->g()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0

    .line 602
    .line 603
    .line 604
    :cond_27
    return-object v0

    .line 605
    :cond_28
    :try_start_4
    const-string v0, "Data cannot occupy more than 10240 bytes when serialized"

    .line 606
    .line 607
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 608
    .line 609
    invoke-direct {v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 610
    .line 611
    .line 612
    throw v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 613
    :catchall_0
    move-exception v0

    .line 614
    move-object v2, v0

    .line 615
    :try_start_5
    throw v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 616
    :catchall_1
    move-exception v0

    .line 617
    move-object v4, v0

    .line 618
    :try_start_6
    invoke-interface {v3}, Ljava/io/Closeable;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 619
    .line 620
    .line 621
    goto :goto_b

    .line 622
    :catchall_2
    move-exception v0

    .line 623
    :try_start_7
    invoke-static {v2, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 624
    .line 625
    .line 626
    :goto_b
    throw v4
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_0

    .line 627
    :catch_0
    move-exception v0

    .line 628
    sget-object v2, Lcvm;->a:Ljava/lang/String;

    .line 629
    .line 630
    invoke-static {}, Lcvy;->b()V

    .line 631
    .line 632
    .line 633
    const-string v3, "Error in Data#toByteArray: "

    .line 634
    .line 635
    invoke-static {v2, v3, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 636
    .line 637
    .line 638
    new-array v0, v1, [B

    .line 639
    .line 640
    return-object v0
.end method

.method public static aa(Lcii;Ljava/lang/String;Ljava/util/concurrent/Executor;Lacxh;)Lcwd;
    .locals 6

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string p0, "executor"

    .line 4
    .line 5
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance v4, Lcdr;

    .line 9
    .line 10
    sget-object p0, Lcwd;->b:Lcwb;

    .line 11
    .line 12
    invoke-direct {v4, p0}, Lcdo;-><init>(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    new-instance v0, Lquw;

    .line 16
    .line 17
    const/4 v5, 0x1

    .line 18
    move-object v2, p1

    .line 19
    move-object v1, p2

    .line 20
    move-object v3, p3

    .line 21
    invoke-direct/range {v0 .. v5}, Lquw;-><init>(Ljava/util/concurrent/Executor;Ljava/lang/String;Lacxh;Lcdr;I)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    new-instance p1, Lcwe;

    .line 29
    .line 30
    invoke-direct {p1, p0}, Lcwe;-><init>(Lycb;)V

    .line 31
    .line 32
    .line 33
    return-object p1
.end method

.method private static c([Ljava/lang/String;)Ljava/util/List;
    .locals 5

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    array-length v1, p0

    .line 7
    const/4 v2, 0x0

    .line 8
    move v3, v2

    .line 9
    :goto_0
    if-ge v3, v1, :cond_0

    .line 10
    .line 11
    aget-object v4, p0, v3

    .line 12
    .line 13
    invoke-static {v4, v2}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B

    .line 14
    .line 15
    .line 16
    move-result-object v4

    .line 17
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    add-int/lit8 v3, v3, 0x1

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    return-object v0
.end method

.method static d(Landroid/view/View;)Landroid/view/View$AccessibilityDelegate;
    .locals 0

    .line 1
    invoke-static {p0}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;)Landroid/view/View$AccessibilityDelegate;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method static e(Landroid/view/View;Landroid/content/Context;[ILandroid/util/AttributeSet;Landroid/content/res/TypedArray;II)V
    .locals 0

    .line 1
    invoke-static/range {p0 .. p6}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;Landroid/content/Context;[ILandroid/util/AttributeSet;Landroid/content/res/TypedArray;II)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static f(Landroid/view/View;Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;Ljava/util/List;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static g(Z)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    return-void

    .line 4
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 7
    .line 8
    .line 9
    throw p0
.end method

.method public static h(ZLjava/lang/Object;)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    return-void

    .line 4
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 5
    .line 6
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public static i(ZLjava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    return-void

    .line 4
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 5
    .line 6
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    throw p0
.end method

.method public static j(IIILjava/lang/String;)V
    .locals 5

    .line 1
    const/4 v0, 0x2

    .line 2
    const/4 v1, 0x0

    .line 3
    const/4 v2, 0x1

    .line 4
    const/4 v3, 0x3

    .line 5
    if-lt p0, p1, :cond_1

    .line 6
    .line 7
    if-gt p0, p2, :cond_0

    .line 8
    .line 9
    return-void

    .line 10
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 11
    .line 12
    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 13
    .line 14
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    new-array v3, v3, [Ljava/lang/Object;

    .line 19
    .line 20
    aput-object p1, v3, v2

    .line 21
    .line 22
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    aput-object p3, v3, v1

    .line 27
    .line 28
    aput-object p1, v3, v0

    .line 29
    .line 30
    const-string p1, "%s is out of range of [%d, %d] (too high)"

    .line 31
    .line 32
    invoke-static {v4, p1, v3}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    throw p0

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 41
    .line 42
    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 43
    .line 44
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    new-array v3, v3, [Ljava/lang/Object;

    .line 49
    .line 50
    aput-object p1, v3, v2

    .line 51
    .line 52
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    aput-object p3, v3, v1

    .line 57
    .line 58
    aput-object p1, v3, v0

    .line 59
    .line 60
    const-string p1, "%s is out of range of [%d, %d] (too low)"

    .line 61
    .line 62
    invoke-static {v4, p1, v3}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    throw p0
.end method

.method public static k(I)V
    .locals 0

    .line 1
    if-ltz p0, :cond_0

    .line 2
    .line 3
    return-void

    .line 4
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 7
    .line 8
    .line 9
    throw p0
.end method

.method public static l(ILjava/lang/String;)V
    .locals 0

    .line 1
    if-ltz p0, :cond_0

    .line 2
    .line 3
    return-void

    .line 4
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 5
    .line 6
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    throw p0
.end method

.method public static m(Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static n(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    return-void

    .line 4
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 5
    .line 6
    check-cast p1, Ljava/lang/String;

    .line 7
    .line 8
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    throw p0
.end method

.method public static p(Landroid/os/Looper;)Landroid/os/Handler;
    .locals 7

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1c

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Looper;)Landroid/os/Handler;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_2

    .line 12
    :cond_0
    :try_start_0
    const-class v0, Landroid/os/Handler;

    .line 13
    .line 14
    const/4 v1, 0x3

    .line 15
    new-array v2, v1, [Ljava/lang/Class;

    .line 16
    .line 17
    const-class v3, Landroid/os/Looper;

    .line 18
    .line 19
    const/4 v4, 0x0

    .line 20
    aput-object v3, v2, v4

    .line 21
    .line 22
    const-class v3, Landroid/os/Handler$Callback;

    .line 23
    .line 24
    const/4 v5, 0x1

    .line 25
    aput-object v3, v2, v5

    .line 26
    .line 27
    sget-object v3, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 28
    .line 29
    const/4 v6, 0x2

    .line 30
    aput-object v3, v2, v6

    .line 31
    .line 32
    invoke-virtual {v0, v2}, Ljava/lang/Class;->getDeclaredConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    new-array v1, v1, [Ljava/lang/Object;

    .line 37
    .line 38
    aput-object p0, v1, v4

    .line 39
    .line 40
    const/4 v2, 0x0

    .line 41
    aput-object v2, v1, v5

    .line 42
    .line 43
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 44
    .line 45
    aput-object v2, v1, v6

    .line 46
    .line 47
    invoke-virtual {v0, v1}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Landroid/os/Handler;
    :try_end_0
    .catch Ljava/lang/IllegalAccessException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/InstantiationException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_0

    .line 52
    .line 53
    goto :goto_1

    .line 54
    :catch_0
    move-exception p0

    .line 55
    invoke-virtual {p0}, Ljava/lang/reflect/InvocationTargetException;->getCause()Ljava/lang/Throwable;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    instance-of v0, p0, Ljava/lang/RuntimeException;

    .line 60
    .line 61
    if-nez v0, :cond_2

    .line 62
    .line 63
    instance-of v0, p0, Ljava/lang/Error;

    .line 64
    .line 65
    if-eqz v0, :cond_1

    .line 66
    .line 67
    check-cast p0, Ljava/lang/Error;

    .line 68
    .line 69
    throw p0

    .line 70
    :cond_1
    new-instance v0, Ljava/lang/RuntimeException;

    .line 71
    .line 72
    invoke-direct {v0, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 73
    .line 74
    .line 75
    throw v0

    .line 76
    :cond_2
    check-cast p0, Ljava/lang/RuntimeException;

    .line 77
    .line 78
    throw p0

    .line 79
    :catch_1
    move-exception v0

    .line 80
    goto :goto_0

    .line 81
    :catch_2
    move-exception v0

    .line 82
    goto :goto_0

    .line 83
    :catch_3
    move-exception v0

    .line 84
    :goto_0
    const-string v1, "HandlerCompat"

    .line 85
    .line 86
    const-string v2, "Unable to invoke Handler(Looper, Callback, boolean) constructor"

    .line 87
    .line 88
    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 89
    .line 90
    .line 91
    new-instance v0, Landroid/os/Handler;

    .line 92
    .line 93
    invoke-direct {v0, p0}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 94
    .line 95
    .line 96
    :goto_1
    move-object p0, v0

    .line 97
    :goto_2
    return-object p0
.end method

.method public static q(FFF)F
    .locals 1

    .line 1
    cmpg-float v0, p0, p1

    .line 2
    .line 3
    if-gez v0, :cond_0

    .line 4
    .line 5
    move p0, p1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    cmpl-float p1, p0, p2

    .line 8
    .line 9
    if-lez p1, :cond_1

    .line 10
    .line 11
    move p0, p2

    .line 12
    :cond_1
    :goto_0
    return p0
.end method

.method public static r(III)I
    .locals 0

    .line 1
    if-ge p0, p1, :cond_0

    .line 2
    .line 3
    move p0, p1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    if-le p0, p2, :cond_1

    .line 6
    .line 7
    move p0, p2

    .line 8
    :cond_1
    :goto_0
    return p0
.end method

.method public static s(Landroid/content/Context;)Ljava/io/File;
    .locals 5

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p0, :cond_1

    .line 7
    .line 8
    new-instance v1, Ljava/lang/StringBuilder;

    .line 9
    .line 10
    const-string v2, ".font"

    .line 11
    .line 12
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    invoke-static {}, Landroid/os/Process;->myPid()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    const/16 v2, 0x2d

    .line 23
    .line 24
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    invoke-static {}, Landroid/os/Process;->myTid()I

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    const/4 v2, 0x0

    .line 42
    :goto_0
    const/16 v3, 0x64

    .line 43
    .line 44
    if-ge v2, v3, :cond_1

    .line 45
    .line 46
    new-instance v3, Ljava/io/File;

    .line 47
    .line 48
    new-instance v4, Ljava/lang/StringBuilder;

    .line 49
    .line 50
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    invoke-direct {v3, p0, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    :try_start_0
    invoke-virtual {v3}, Ljava/io/File;->createNewFile()Z

    .line 67
    .line 68
    .line 69
    move-result v4
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 70
    if-eqz v4, :cond_0

    .line 71
    .line 72
    move-object v0, v3

    .line 73
    goto :goto_1

    .line 74
    :catch_0
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_1
    :goto_1
    return-object v0
.end method

.method public static t(Ljava/io/Closeable;)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    :try_start_0
    invoke-interface {p0}, Ljava/io/Closeable;->close()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    :catch_0
    :cond_0
    return-void
.end method

.method public static u(Ljava/io/File;Ljava/io/InputStream;)Z
    .locals 5

    .line 1
    invoke-static {}, Landroid/os/StrictMode;->allowThreadDiskWrites()Landroid/os/StrictMode$ThreadPolicy;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x0

    .line 7
    :try_start_0
    new-instance v3, Ljava/io/FileOutputStream;

    .line 8
    .line 9
    invoke-direct {v3, p0, v2}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;Z)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 10
    .line 11
    .line 12
    const/16 p0, 0x400

    .line 13
    .line 14
    :try_start_1
    new-array p0, p0, [B

    .line 15
    .line 16
    :goto_0
    invoke-virtual {p1, p0}, Ljava/io/InputStream;->read([B)I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    const/4 v4, -0x1

    .line 21
    if-eq v1, v4, :cond_0

    .line 22
    .line 23
    invoke-virtual {v3, p0, v2, v1}, Ljava/io/FileOutputStream;->write([BII)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-static {v3}, Lbou;->t(Ljava/io/Closeable;)V

    .line 28
    .line 29
    .line 30
    invoke-static {v0}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 31
    .line 32
    .line 33
    const/4 v2, 0x1

    .line 34
    goto :goto_2

    .line 35
    :catchall_0
    move-exception p0

    .line 36
    move-object v1, v3

    .line 37
    goto :goto_3

    .line 38
    :catch_0
    move-exception p0

    .line 39
    move-object v1, v3

    .line 40
    goto :goto_1

    .line 41
    :catch_1
    move-exception p0

    .line 42
    :goto_1
    :try_start_2
    const-string p1, "TypefaceCompatUtil"

    .line 43
    .line 44
    new-instance v3, Ljava/lang/StringBuilder;

    .line 45
    .line 46
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 47
    .line 48
    .line 49
    const-string v4, "Error copying resource contents to temp file: "

    .line 50
    .line 51
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0}, Ljava/io/IOException;->getMessage()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    invoke-static {p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 66
    .line 67
    .line 68
    invoke-static {v1}, Lbou;->t(Ljava/io/Closeable;)V

    .line 69
    .line 70
    .line 71
    invoke-static {v0}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 72
    .line 73
    .line 74
    :goto_2
    return v2

    .line 75
    :catchall_1
    move-exception p0

    .line 76
    :goto_3
    invoke-static {v1}, Lbou;->t(Ljava/io/Closeable;)V

    .line 77
    .line 78
    .line 79
    invoke-static {v0}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 80
    .line 81
    .line 82
    throw p0
.end method

.method public static v(Ljava/io/File;Landroid/content/res/Resources;I)Z
    .locals 0

    .line 1
    :try_start_0
    invoke-virtual {p1, p2}, Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;

    .line 2
    .line 3
    .line 4
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    :try_start_1
    invoke-static {p0, p1}, Lbou;->u(Ljava/io/File;Ljava/io/InputStream;)Z

    .line 6
    .line 7
    .line 8
    move-result p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 9
    invoke-static {p1}, Lbou;->t(Ljava/io/Closeable;)V

    .line 10
    .line 11
    .line 12
    return p0

    .line 13
    :catchall_0
    move-exception p0

    .line 14
    goto :goto_0

    .line 15
    :catchall_1
    move-exception p0

    .line 16
    const/4 p1, 0x0

    .line 17
    :goto_0
    invoke-static {p1}, Lbou;->t(Ljava/io/Closeable;)V

    .line 18
    .line 19
    .line 20
    throw p0
.end method

.method public static w(Landroid/content/Context;Landroid/net/Uri;)Ljava/nio/ByteBuffer;
    .locals 8

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v1, 0x0

    .line 6
    :try_start_0
    const-string v0, "r"

    .line 7
    .line 8
    invoke-virtual {p0, p1, v0, v1}, Landroid/content/ContentResolver;->openFileDescriptor(Landroid/net/Uri;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/os/ParcelFileDescriptor;

    .line 9
    .line 10
    .line 11
    move-result-object p0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    :try_start_1
    new-instance p1, Ljava/io/FileInputStream;

    .line 15
    .line 16
    invoke-virtual {p0}, Landroid/os/ParcelFileDescriptor;->getFileDescriptor()Ljava/io/FileDescriptor;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-direct {p1, v0}, Ljava/io/FileInputStream;-><init>(Ljava/io/FileDescriptor;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 21
    .line 22
    .line 23
    :try_start_2
    invoke-virtual {p1}, Ljava/io/FileInputStream;->getChannel()Ljava/nio/channels/FileChannel;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-static {v0}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    invoke-virtual {v2}, Ljava/nio/channels/FileChannel;->size()J

    .line 32
    .line 33
    .line 34
    move-result-wide v6

    .line 35
    sget-object v3, Ljava/nio/channels/FileChannel$MapMode;->READ_ONLY:Ljava/nio/channels/FileChannel$MapMode;

    .line 36
    .line 37
    const-wide/16 v4, 0x0

    .line 38
    .line 39
    invoke-virtual/range {v2 .. v7}, Ljava/nio/channels/FileChannel;->map(Ljava/nio/channels/FileChannel$MapMode;JJ)Ljava/nio/MappedByteBuffer;

    .line 40
    .line 41
    .line 42
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 43
    :try_start_3
    invoke-virtual {p1}, Ljava/io/FileInputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 44
    .line 45
    .line 46
    :try_start_4
    invoke-virtual {p0}, Landroid/os/ParcelFileDescriptor;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 47
    .line 48
    .line 49
    move-object v1, v0

    .line 50
    goto :goto_2

    .line 51
    :catchall_0
    move-exception v0

    .line 52
    move-object v2, v0

    .line 53
    :try_start_5
    invoke-virtual {p1}, Ljava/io/FileInputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :catchall_1
    move-exception v0

    .line 58
    move-object p1, v0

    .line 59
    :try_start_6
    invoke-virtual {v2, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 60
    .line 61
    .line 62
    :goto_0
    throw v2
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 63
    :catchall_2
    move-exception v0

    .line 64
    move-object p1, v0

    .line 65
    :try_start_7
    invoke-virtual {p0}, Landroid/os/ParcelFileDescriptor;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :catchall_3
    move-exception v0

    .line 70
    move-object p0, v0

    .line 71
    :try_start_8
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 72
    .line 73
    .line 74
    :goto_1
    throw p1
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_0

    .line 75
    :catch_0
    :cond_0
    :goto_2
    return-object v1
.end method

.method public static x(Landroid/content/res/Resources;I)Ljava/util/List;
    .locals 5

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    sget-object p0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 4
    .line 5
    goto :goto_1

    .line 6
    :cond_0
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->obtainTypedArray(I)Landroid/content/res/TypedArray;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    :try_start_0
    invoke-virtual {v0}, Landroid/content/res/TypedArray;->length()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_1

    .line 15
    .line 16
    sget-object p0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/content/res/TypedArray;->recycle()V

    .line 19
    .line 20
    .line 21
    goto :goto_1

    .line 22
    :cond_1
    :try_start_1
    new-instance v1, Ljava/util/ArrayList;

    .line 23
    .line 24
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 25
    .line 26
    .line 27
    const/4 v2, 0x0

    .line 28
    invoke-virtual {v0, v2}, Landroid/content/res/TypedArray;->getType(I)I

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    const/4 v4, 0x1

    .line 33
    if-ne v3, v4, :cond_3

    .line 34
    .line 35
    move p1, v2

    .line 36
    :goto_0
    invoke-virtual {v0}, Landroid/content/res/TypedArray;->length()I

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    if-ge p1, v3, :cond_4

    .line 41
    .line 42
    invoke-virtual {v0, p1, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    if-eqz v3, :cond_2

    .line 47
    .line 48
    invoke-virtual {p0, v3}, Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    invoke-static {v3}, Lbou;->c([Ljava/lang/String;)Ljava/util/List;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    :cond_2
    add-int/lit8 p1, p1, 0x1

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_3
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    invoke-static {p0}, Lbou;->c([Ljava/lang/String;)Ljava/util/List;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 71
    .line 72
    .line 73
    :cond_4
    invoke-virtual {v0}, Landroid/content/res/TypedArray;->recycle()V

    .line 74
    .line 75
    .line 76
    move-object p0, v1

    .line 77
    :goto_1
    return-object p0

    .line 78
    :catchall_0
    move-exception p0

    .line 79
    invoke-virtual {v0}, Landroid/content/res/TypedArray;->recycle()V

    .line 80
    .line 81
    .line 82
    throw p0
.end method

.method public static y(Lorg/xmlpull/v1/XmlPullParser;)V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    :goto_0
    if-lez v0, :cond_2

    .line 3
    .line 4
    invoke-interface {p0}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v1, v2, :cond_0

    .line 10
    .line 11
    const/4 v2, 0x3

    .line 12
    if-ne v1, v2, :cond_1

    .line 13
    .line 14
    add-int/lit8 v0, v0, -0x1

    .line 15
    .line 16
    goto :goto_1

    .line 17
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 18
    .line 19
    :cond_1
    :goto_1
    goto :goto_0

    .line 20
    :cond_2
    return-void
.end method

.method public static z(Landroid/content/Context;Ljava/lang/String;IILjava/lang/String;)I
    .locals 2

    .line 1
    invoke-virtual {p0, p1, p2, p3}, Landroid/content/Context;->checkPermission(Ljava/lang/String;II)I

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    const/4 v0, -0x1

    .line 6
    if-eq p2, v0, :cond_6

    .line 7
    .line 8
    invoke-static {p1}, Landroid/app/AppOpsManager;->permissionToOp(Ljava/lang/String;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    const/4 p2, 0x0

    .line 13
    if-eqz p1, :cond_4

    .line 14
    .line 15
    if-nez p4, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 18
    .line 19
    .line 20
    move-result-object p4

    .line 21
    invoke-virtual {p4, p3}, Landroid/content/pm/PackageManager;->getPackagesForUid(I)[Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p4

    .line 25
    if-eqz p4, :cond_6

    .line 26
    .line 27
    array-length v1, p4

    .line 28
    if-lez v1, :cond_6

    .line 29
    .line 30
    aget-object p4, p4, p2

    .line 31
    .line 32
    :cond_0
    invoke-static {}, Landroid/os/Process;->myUid()I

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    if-ne v0, p3, :cond_2

    .line 41
    .line 42
    invoke-static {v1, p4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_2

    .line 47
    .line 48
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 49
    .line 50
    const/16 v1, 0x1d

    .line 51
    .line 52
    if-lt v0, v1, :cond_1

    .line 53
    .line 54
    const-class v0, Landroid/app/AppOpsManager;

    .line 55
    .line 56
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    check-cast v0, Landroid/app/AppOpsManager;

    .line 61
    .line 62
    invoke-static {}, Landroid/os/Binder;->getCallingUid()I

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    invoke-static {v0, p1, v1, p4}, Lbbx;->r(Landroid/app/AppOpsManager;Ljava/lang/String;ILjava/lang/String;)I

    .line 67
    .line 68
    .line 69
    move-result p4

    .line 70
    if-nez p4, :cond_3

    .line 71
    .line 72
    invoke-static {p0}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Context;)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-static {v0, p1, p3, p0}, Lbbx;->r(Landroid/app/AppOpsManager;Ljava/lang/String;ILjava/lang/String;)I

    .line 77
    .line 78
    .line 79
    move-result p4

    .line 80
    goto :goto_0

    .line 81
    :cond_1
    invoke-static {p0, p1, p4}, Lbou;->B(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)I

    .line 82
    .line 83
    .line 84
    move-result p4

    .line 85
    goto :goto_0

    .line 86
    :cond_2
    invoke-static {p0, p1, p4}, Lbou;->B(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)I

    .line 87
    .line 88
    .line 89
    move-result p4

    .line 90
    :cond_3
    :goto_0
    if-nez p4, :cond_5

    .line 91
    .line 92
    :cond_4
    move v0, p2

    .line 93
    goto :goto_1

    .line 94
    :cond_5
    const/4 v0, -0x2

    .line 95
    :cond_6
    :goto_1
    return v0
.end method


# virtual methods
.method public a(Landroid/text/StaticLayout$Builder;Landroid/widget/TextView;)V
    .locals 1

    .line 1
    const-string p0, "getTextDirectionHeuristic"

    .line 2
    .line 3
    sget-object v0, Landroid/text/TextDirectionHeuristics;->FIRSTSTRONG_LTR:Landroid/text/TextDirectionHeuristic;

    .line 4
    .line 5
    invoke-static {p2, p0, v0}, Lia;->d(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Landroid/text/TextDirectionHeuristic;

    .line 10
    .line 11
    invoke-virtual {p1, p0}, Landroid/text/StaticLayout$Builder;->setTextDirection(Landroid/text/TextDirectionHeuristic;)Landroid/text/StaticLayout$Builder;

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public b(Landroid/widget/TextView;)Z
    .locals 1

    .line 1
    const-string p0, "getHorizontallyScrolling"

    .line 2
    .line 3
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 4
    .line 5
    invoke-static {p1, p0, v0}, Lia;->d(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public final o(Ljava/util/List;Lbsq;Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p3, Lbsk;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Lbsk;

    .line 7
    .line 8
    iget v1, v0, Lbsk;->d:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lbsk;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lbsk;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Lbsk;-><init>(Lbou;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p0, v0, Lbsk;->c:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object p3, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v1, v0, Lbsk;->d:I

    .line 30
    .line 31
    const/4 v2, 0x0

    .line 32
    const/4 v3, 0x2

    .line 33
    const/4 v4, 0x1

    .line 34
    if-eqz v1, :cond_3

    .line 35
    .line 36
    if-eq v1, v4, :cond_2

    .line 37
    .line 38
    if-ne v1, v3, :cond_1

    .line 39
    .line 40
    iget-object p1, v0, Lbsk;->b:Ljava/lang/Object;

    .line 41
    .line 42
    iget-object p2, v0, Lbsk;->e:Lacyx;

    .line 43
    .line 44
    :try_start_0
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    .line 46
    .line 47
    goto :goto_2

    .line 48
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 49
    .line 50
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 51
    .line 52
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    throw p0

    .line 56
    :cond_2
    iget-object p1, v0, Lbsk;->a:Ljava/lang/Object;

    .line 57
    .line 58
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_3
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    new-instance p0, Ljava/util/ArrayList;

    .line 66
    .line 67
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 68
    .line 69
    .line 70
    new-instance v1, Lbsl;

    .line 71
    .line 72
    invoke-direct {v1, p1, p0, v2}, Lbsl;-><init>(Ljava/util/List;Ljava/util/List;Lacvx;)V

    .line 73
    .line 74
    .line 75
    iput-object p0, v0, Lbsk;->a:Ljava/lang/Object;

    .line 76
    .line 77
    iput v4, v0, Lbsk;->d:I

    .line 78
    .line 79
    invoke-virtual {p2, v1, v0}, Lbsq;->a(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    if-eq p1, p3, :cond_8

    .line 84
    .line 85
    move-object p1, p0

    .line 86
    :goto_1
    new-instance p0, Lacyx;

    .line 87
    .line 88
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 89
    .line 90
    .line 91
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    move-object p2, p0

    .line 96
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    if-eqz p0, :cond_6

    .line 101
    .line 102
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    check-cast p0, Lacxs;

    .line 107
    .line 108
    :try_start_1
    iput-object v2, v0, Lbsk;->a:Ljava/lang/Object;

    .line 109
    .line 110
    iput-object p2, v0, Lbsk;->e:Lacyx;

    .line 111
    .line 112
    iput-object p1, v0, Lbsk;->b:Ljava/lang/Object;

    .line 113
    .line 114
    iput v3, v0, Lbsk;->d:I

    .line 115
    .line 116
    invoke-interface {p0, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 120
    if-ne p0, p3, :cond_5

    .line 121
    .line 122
    goto :goto_4

    .line 123
    :catchall_0
    move-exception p0

    .line 124
    iget-object v1, p2, Lacyx;->a:Ljava/lang/Object;

    .line 125
    .line 126
    if-nez v1, :cond_4

    .line 127
    .line 128
    iput-object p0, p2, Lacyx;->a:Ljava/lang/Object;

    .line 129
    .line 130
    goto :goto_3

    .line 131
    :cond_4
    check-cast v1, Ljava/lang/Throwable;

    .line 132
    .line 133
    invoke-static {v1, p0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 134
    .line 135
    .line 136
    :cond_5
    :goto_3
    goto :goto_2

    .line 137
    :cond_6
    iget-object p0, p2, Lacyx;->a:Ljava/lang/Object;

    .line 138
    .line 139
    check-cast p0, Ljava/lang/Throwable;

    .line 140
    .line 141
    if-nez p0, :cond_7

    .line 142
    .line 143
    sget-object p3, Lactx;->a:Lactx;

    .line 144
    .line 145
    goto :goto_4

    .line 146
    :cond_7
    throw p0

    .line 147
    :cond_8
    :goto_4
    return-object p3
.end method
