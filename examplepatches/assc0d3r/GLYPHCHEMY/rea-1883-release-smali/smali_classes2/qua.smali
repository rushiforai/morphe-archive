.class public final synthetic Lqua;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static a:Lmmr;


# direct methods
.method public static synthetic a(Ljava/lang/Iterable;)Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    check-cast p0, Lwyx;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-virtual {p0, v1}, Lwyx;->E(I)Lxfp;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Ljava/lang/CharSequence;

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-eqz v1, :cond_0

    .line 33
    .line 34
    const-string v1, "\t"

    .line 35
    .line 36
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    check-cast v1, Ljava/lang/CharSequence;

    .line 44
    .line 45
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    return-object p0
.end method

.method public static synthetic b(Ljava/io/FileInputStream;)Ljava/nio/channels/FileChannel;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ljava/io/FileInputStream;->getChannel()Ljava/nio/channels/FileChannel;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static c(Ljava/io/InputStream;)Lwyx;
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    :goto_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    sget-object v2, Labec;->a:Labec;

    .line 11
    .line 12
    invoke-static {v2, p0, v1}, Laaxe;->y(Laaxe;Ljava/io/InputStream;Laawt;)Laaxe;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-static {v1}, Laaxe;->S(Laaxe;)V

    .line 17
    .line 18
    .line 19
    check-cast v1, Labec;

    .line 20
    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method

.method public static d(Lqpi;Landroid/util/Printer;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public static e(Ljava/lang/String;)V
    .locals 2

    .line 1
    if-eqz p0, :cond_2

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, -0x476180ab

    .line 8
    .line 9
    .line 10
    if-eq v0, v1, :cond_0

    .line 11
    .line 12
    const v1, 0x5de39ed

    .line 13
    .line 14
    .line 15
    if-ne v0, v1, :cond_1

    .line 16
    .line 17
    const-string v0, "globe"

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    sget-object p0, Lkyl;->c:Lkyl;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const-string v0, "language_picker"

    .line 29
    .line 30
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    if-eqz p0, :cond_1

    .line 35
    .line 36
    sget-object p0, Lkyl;->d:Lkyl;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    sget-object p0, Lkyl;->a:Lkyl;

    .line 40
    .line 41
    :goto_0
    invoke-static {p0}, Lqor;->a(Lkyl;)V

    .line 42
    .line 43
    .line 44
    :cond_2
    return-void
.end method

.method public static synthetic f(Lqdz;[Lqdz;[ZILjava/lang/String;)Z
    .locals 2

    .line 1
    aget-boolean v0, p2, p3

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    :try_start_0
    invoke-static {p4}, Lqdz;->a(Ljava/lang/String;)Lqdz;

    .line 7
    .line 8
    .line 9
    move-result-object p4

    .line 10
    aput-object p4, p1, p3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    :catchall_0
    aput-boolean v1, p2, p3

    .line 13
    .line 14
    :cond_0
    const/4 p2, 0x0

    .line 15
    if-eqz p1, :cond_1

    .line 16
    .line 17
    aget-object p1, p1, p3

    .line 18
    .line 19
    if-eq p0, p1, :cond_2

    .line 20
    .line 21
    :cond_1
    move v1, p2

    .line 22
    :cond_2
    return v1
.end method

.method public static g(Lqjx;)Lxwg;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lqjx;->i:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 4
    .line 5
    iget-object v2, v0, Lqjx;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 6
    .line 7
    iget-object v3, v0, Lqjx;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 8
    .line 9
    iget-object v4, v0, Lqjx;->f:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 10
    .line 11
    iget-object v5, v0, Lqjx;->e:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 12
    .line 13
    iget-object v6, v0, Lqjx;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 14
    .line 15
    iget-object v7, v0, Lqjx;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 16
    .line 17
    iget-object v0, v0, Lqjx;->b:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 18
    .line 19
    const/4 v8, 0x0

    .line 20
    invoke-virtual {v0, v8}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndSet(I)I

    .line 21
    .line 22
    .line 23
    move-result v9

    .line 24
    invoke-virtual {v7, v8}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndSet(I)I

    .line 25
    .line 26
    .line 27
    move-result v10

    .line 28
    invoke-virtual {v6, v8}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndSet(I)I

    .line 29
    .line 30
    .line 31
    move-result v11

    .line 32
    invoke-virtual {v5, v8}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndSet(I)I

    .line 33
    .line 34
    .line 35
    move-result v12

    .line 36
    invoke-virtual {v4, v8}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndSet(I)I

    .line 37
    .line 38
    .line 39
    move-result v13

    .line 40
    invoke-virtual {v3, v8}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndSet(I)I

    .line 41
    .line 42
    .line 43
    move-result v14

    .line 44
    invoke-virtual {v2, v8}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndSet(I)I

    .line 45
    .line 46
    .line 47
    move-result v15

    .line 48
    invoke-virtual {v1, v8}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndSet(I)I

    .line 49
    .line 50
    .line 51
    move-result v16

    .line 52
    invoke-static/range {v9 .. v16}, Lqua;->h(IIIIIIII)Lxwg;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    return-object v0
.end method

.method public static h(IIIIIIII)Lxwg;
    .locals 3

    .line 1
    sget-object v0, Lxwg;->a:Lxwg;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-lez p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 13
    .line 14
    check-cast v1, Lxwg;

    .line 15
    .line 16
    iget v2, v1, Lxwg;->b:I

    .line 17
    .line 18
    or-int/lit8 v2, v2, 0x1

    .line 19
    .line 20
    iput v2, v1, Lxwg;->b:I

    .line 21
    .line 22
    iput p0, v1, Lxwg;->c:I

    .line 23
    .line 24
    :cond_0
    if-lez p1, :cond_1

    .line 25
    .line 26
    invoke-virtual {v0}, Laawz;->O()V

    .line 27
    .line 28
    .line 29
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 30
    .line 31
    check-cast p0, Lxwg;

    .line 32
    .line 33
    iget v1, p0, Lxwg;->b:I

    .line 34
    .line 35
    or-int/lit8 v1, v1, 0x2

    .line 36
    .line 37
    iput v1, p0, Lxwg;->b:I

    .line 38
    .line 39
    iput p1, p0, Lxwg;->d:I

    .line 40
    .line 41
    :cond_1
    if-lez p2, :cond_2

    .line 42
    .line 43
    invoke-virtual {v0}, Laawz;->O()V

    .line 44
    .line 45
    .line 46
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 47
    .line 48
    check-cast p0, Lxwg;

    .line 49
    .line 50
    iget p1, p0, Lxwg;->b:I

    .line 51
    .line 52
    or-int/lit8 p1, p1, 0x4

    .line 53
    .line 54
    iput p1, p0, Lxwg;->b:I

    .line 55
    .line 56
    iput p2, p0, Lxwg;->e:I

    .line 57
    .line 58
    :cond_2
    if-lez p3, :cond_3

    .line 59
    .line 60
    invoke-virtual {v0}, Laawz;->O()V

    .line 61
    .line 62
    .line 63
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 64
    .line 65
    check-cast p0, Lxwg;

    .line 66
    .line 67
    iget p1, p0, Lxwg;->b:I

    .line 68
    .line 69
    or-int/lit8 p1, p1, 0x8

    .line 70
    .line 71
    iput p1, p0, Lxwg;->b:I

    .line 72
    .line 73
    iput p3, p0, Lxwg;->f:I

    .line 74
    .line 75
    :cond_3
    if-lez p4, :cond_4

    .line 76
    .line 77
    invoke-virtual {v0}, Laawz;->O()V

    .line 78
    .line 79
    .line 80
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 81
    .line 82
    check-cast p0, Lxwg;

    .line 83
    .line 84
    iget p1, p0, Lxwg;->b:I

    .line 85
    .line 86
    or-int/lit8 p1, p1, 0x10

    .line 87
    .line 88
    iput p1, p0, Lxwg;->b:I

    .line 89
    .line 90
    iput p4, p0, Lxwg;->g:I

    .line 91
    .line 92
    :cond_4
    if-lez p5, :cond_5

    .line 93
    .line 94
    invoke-virtual {v0}, Laawz;->O()V

    .line 95
    .line 96
    .line 97
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 98
    .line 99
    check-cast p0, Lxwg;

    .line 100
    .line 101
    iget p1, p0, Lxwg;->b:I

    .line 102
    .line 103
    or-int/lit8 p1, p1, 0x20

    .line 104
    .line 105
    iput p1, p0, Lxwg;->b:I

    .line 106
    .line 107
    iput p5, p0, Lxwg;->h:I

    .line 108
    .line 109
    :cond_5
    if-lez p6, :cond_6

    .line 110
    .line 111
    invoke-virtual {v0}, Laawz;->O()V

    .line 112
    .line 113
    .line 114
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 115
    .line 116
    check-cast p0, Lxwg;

    .line 117
    .line 118
    iget p1, p0, Lxwg;->b:I

    .line 119
    .line 120
    or-int/lit8 p1, p1, 0x40

    .line 121
    .line 122
    iput p1, p0, Lxwg;->b:I

    .line 123
    .line 124
    iput p6, p0, Lxwg;->i:I

    .line 125
    .line 126
    :cond_6
    if-lez p7, :cond_7

    .line 127
    .line 128
    invoke-virtual {v0}, Laawz;->O()V

    .line 129
    .line 130
    .line 131
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 132
    .line 133
    check-cast p0, Lxwg;

    .line 134
    .line 135
    iget p1, p0, Lxwg;->b:I

    .line 136
    .line 137
    or-int/lit16 p1, p1, 0x80

    .line 138
    .line 139
    iput p1, p0, Lxwg;->b:I

    .line 140
    .line 141
    iput p7, p0, Lxwg;->j:I

    .line 142
    .line 143
    :cond_7
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    check-cast p0, Lxwg;

    .line 148
    .line 149
    return-object p0
.end method

.method public static final i(Ljava/lang/String;)V
    .locals 1

    .line 1
    sget-object v0, Lrxm;->a:Ljava/lang/ThreadLocal;

    .line 2
    .line 3
    invoke-static {p0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    sget-object v0, Lrxm;->a:Ljava/lang/ThreadLocal;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Ljava/util/ArrayDeque;

    .line 17
    .line 18
    invoke-virtual {v0, p0}, Ljava/util/ArrayDeque;->push(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    invoke-static {p0}, Lrxm;->a(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public static synthetic j(Ladci;Lacxw;)Lorm;
    .locals 2

    .line 1
    sget-object v0, Lacwd;->a:Lacwd;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {p0, v0, v1, p1}, Lacyz;->s(Ladci;Lacwc;ILacxw;)Lycb;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    const-string p1, "from(...)"

    .line 13
    .line 14
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    return-object p0
.end method

.method public static final k(Landroid/content/Context;)Z
    .locals 8

    .line 1
    const-string v0, "isBroadcastSupported"

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/inputmethod/conversationid/impl/ConversationIdReceiver$Companion"

    .line 4
    .line 5
    const-string v2, "com.google.android.apps.miphone.astrea.permission.RECEIVE_CONVERSATION_ID"

    .line 6
    .line 7
    const-string v3, "context"

    .line 8
    .line 9
    invoke-static {p0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    sget-object v3, Lnyi;->a:Lomh;

    .line 13
    .line 14
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    check-cast v3, Ljava/lang/Boolean;

    .line 19
    .line 20
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    const-string v4, "ConversationIdReceiver.kt"

    .line 25
    .line 26
    const/4 v5, 0x0

    .line 27
    if-eqz v3, :cond_1

    .line 28
    .line 29
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-virtual {p0, v2, v5}, Landroid/content/pm/PackageManager;->getPermissionInfo(Ljava/lang/String;I)Landroid/content/pm/PermissionInfo;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    iget-object v3, p0, Landroid/content/pm/PermissionInfo;->packageName:Ljava/lang/String;

    .line 38
    .line 39
    const-string v6, "com.google.android.as.oss"

    .line 40
    .line 41
    invoke-static {v3, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    if-nez v3, :cond_0

    .line 46
    .line 47
    sget-object v6, Lnyk;->a:Lxhg;

    .line 48
    .line 49
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object v6

    .line 53
    const/16 v7, 0x7e

    .line 54
    .line 55
    invoke-interface {v6, v1, v0, v7, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object v6

    .line 59
    check-cast v6, Lxhd;

    .line 60
    .line 61
    const-string v7, "Permission %s is declared by unexpected package %s; falling back to bindService()"

    .line 62
    .line 63
    iget-object p0, p0, Landroid/content/pm/PermissionInfo;->packageName:Ljava/lang/String;

    .line 64
    .line 65
    invoke-interface {v6, v7, v2, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 66
    .line 67
    .line 68
    :cond_0
    move v5, v3

    .line 69
    goto :goto_0

    .line 70
    :catch_0
    sget-object p0, Lnyk;->a:Lxhg;

    .line 71
    .line 72
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    const/16 v3, 0x88

    .line 77
    .line 78
    invoke-interface {p0, v1, v0, v3, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    check-cast p0, Lxhd;

    .line 83
    .line 84
    const-string v0, "Permission %s not found on device (Astrea pre-B.31); falling back to bindService()"

    .line 85
    .line 86
    invoke-interface {p0, v0, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    :cond_1
    :goto_0
    return v5
.end method

.method public static l(Lnxl;)Lnxc;
    .locals 1

    .line 1
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    new-instance v0, Lnww;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lnww;-><init>(Lnxl;)V

    .line 7
    .line 8
    .line 9
    return-object v0
.end method

.method public static m(Lntb;Lnvo;)Lorm;
    .locals 2

    .line 1
    invoke-interface {p0}, Lntb;->i()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Locl;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-direct {v0, p1, v1}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    sget-object p1, Lyav;->a:Lyav;

    .line 12
    .line 13
    invoke-virtual {p0, v0, p1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public static n(Lntb;Ljava/util/concurrent/Executor;)Lorm;
    .locals 2

    .line 1
    new-instance v0, Lnsz;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p0, p1, v1}, Lnsz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    invoke-static {v0, p1}, Lorm;->o(Lyag;Ljava/util/concurrent/Executor;)Lorm;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public static o(Lwyx;Lntm;)Lwyx;
    .locals 2

    .line 1
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lmon;

    .line 6
    .line 7
    const/16 v1, 0x8

    .line 8
    .line 9
    invoke-direct {v0, p1, v1}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 17
    .line 18
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Lwyx;

    .line 23
    .line 24
    return-object p0
.end method

.method public static p(Lycb;Loee;Ljava/util/concurrent/Executor;)Lorm;
    .locals 2

    .line 1
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Ljzj;

    .line 6
    .line 7
    const/16 v1, 0xb

    .line 8
    .line 9
    invoke-direct {v0, p1, v1}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0, v0, p2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public static q(Landroid/content/Context;)Lljg;
    .locals 5

    .line 1
    sget-object v0, Lmbl;->b:Lqua;

    .line 2
    .line 3
    sget-object v0, Ltwk;->a:Ljava/lang/Integer;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 10
    instance-of v1, p0, Ltwl;

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    check-cast p0, Ltwl;

    .line 15
    .line 16
    invoke-interface {p0}, Ltwl;->a()Ljava/lang/Integer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :catch_0
    :cond_0
    move-object p0, v0

    .line 22
    :goto_0
    const/4 v1, -0x1

    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    goto :goto_1

    .line 30
    :cond_1
    move p0, v1

    .line 31
    :goto_1
    new-instance v2, Llji;

    .line 32
    .line 33
    const/4 v3, 0x1

    .line 34
    const/4 v4, 0x0

    .line 35
    invoke-direct {v2, p0, v1, v4, v3}, Llji;-><init>(IIIZ)V

    .line 36
    .line 37
    .line 38
    sget-object p0, Lljg;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 39
    .line 40
    invoke-static {v2, v4, v0, v4}, Lkwf;->d(Llji;ZLljx;Z)Lljg;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0
.end method

.method public static r(Landroid/content/Context;)Lljg;
    .locals 3

    .line 1
    invoke-static {p0}, Lqua;->q(Landroid/content/Context;)Lljg;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-object v0, p0, Lljg;->b:Llji;

    .line 6
    .line 7
    iget-object v1, p0, Lljg;->d:Lljx;

    .line 8
    .line 9
    iget-boolean p0, p0, Lljg;->e:Z

    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    invoke-static {v0, v2, v1, p0}, Lkwf;->d(Llji;ZLljx;Z)Lljg;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public static synthetic s(I)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_0

    .line 3
    .line 4
    const-string p0, "PERSONALIZED_TRAINING_OPTIONS"

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const-string p0, "FEDERATED_TRAINING_OPTIONS"

    .line 8
    .line 9
    :goto_0
    return-object p0
.end method

.method public static t(Lufg;)Llxp;
    .locals 1

    .line 1
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    new-instance v0, Llwa;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Llwa;-><init>(Lufg;)V

    .line 7
    .line 8
    .line 9
    return-object v0
.end method

.method public static u(Lufi;)Llxp;
    .locals 1

    .line 1
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    new-instance v0, Llwb;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Llwb;-><init>(Lufi;)V

    .line 7
    .line 8
    .line 9
    return-object v0
.end method

.method public static final v(Ljava/lang/Runnable;)V
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/Thread;

    .line 2
    .line 3
    const-string v1, "PsdCollector"

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const/4 p0, 0x4

    .line 9
    invoke-virtual {v0, p0}, Ljava/lang/Thread;->setPriority(I)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Thread;->start()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public static w(Ljava/lang/Exception;ILjava/lang/String;)Lljf;
    .locals 3

    .line 1
    invoke-virtual {p0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const-string v0, ""

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual {p0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    const-string v1, ": "

    .line 19
    .line 20
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    :goto_0
    invoke-virtual {p2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    new-instance v0, Lljf;

    .line 29
    .line 30
    new-instance v1, Lcom/google/android/gms/common/api/Status;

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    invoke-direct {v1, p1, p2, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 34
    .line 35
    .line 36
    invoke-direct {v0, v1}, Lljf;-><init>(Lcom/google/android/gms/common/api/Status;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v0, p0}, Lljf;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 40
    .line 41
    .line 42
    return-object v0
.end method

.method public static x(Landroid/os/RemoteException;Ljava/lang/String;)Lljf;
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    instance-of v1, p0, Landroid/os/DeadObjectException;

    .line 3
    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    const/16 v0, 0x13

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/16 v0, 0x14

    .line 10
    .line 11
    :goto_0
    invoke-static {p0, v0, p1}, Lqua;->w(Ljava/lang/Exception;ILjava/lang/String;)Lljf;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public static declared-synchronized y(Landroid/content/Context;)Lmmr;
    .locals 6

    .line 1
    const-class v0, Lqua;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lqua;->a:Lmmr;

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    new-instance v1, Landroid/os/HandlerThread;

    .line 9
    .line 10
    const-string v2, "DG"

    .line 11
    .line 12
    invoke-direct {v1, v2}, Landroid/os/HandlerThread;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v1}, Landroid/os/HandlerThread;->start()V

    .line 16
    .line 17
    .line 18
    new-instance v2, Lmbs;

    .line 19
    .line 20
    invoke-virtual {v1}, Landroid/os/HandlerThread;->getLooper()Landroid/os/Looper;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-direct {v2, v1}, Lmbs;-><init>(Landroid/os/Looper;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    new-instance v3, Llrd;

    .line 32
    .line 33
    invoke-direct {v3}, Llrd;-><init>()V

    .line 34
    .line 35
    .line 36
    new-instance v4, Llrc;

    .line 37
    .line 38
    invoke-virtual {v2}, Landroid/os/Handler;->getLooper()Landroid/os/Looper;

    .line 39
    .line 40
    .line 41
    move-result-object v5

    .line 42
    invoke-direct {v4, v1, v5, v3, v3}, Llrc;-><init>(Landroid/content/Context;Landroid/os/Looper;Llkr;Llls;)V

    .line 43
    .line 44
    .line 45
    new-instance v1, Lmbk;

    .line 46
    .line 47
    invoke-direct {v1, v2, v4, v3}, Lmbk;-><init>(Landroid/os/Handler;Llna;Llrd;)V

    .line 48
    .line 49
    .line 50
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    new-instance v3, Lbxd;

    .line 54
    .line 55
    const/4 v4, 0x4

    .line 56
    invoke-direct {v3, v2, v4}, Lbxd;-><init>(Ljava/lang/Object;I)V

    .line 57
    .line 58
    .line 59
    new-instance v2, Llrf;

    .line 60
    .line 61
    invoke-direct {v2, p0}, Llrf;-><init>(Landroid/content/Context;)V

    .line 62
    .line 63
    .line 64
    new-instance p0, Lmmr;

    .line 65
    .line 66
    invoke-static {}, Labql;->u()Labql;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    invoke-direct {p0, v1, v3, v2, v4}, Lmmr;-><init>(Lmbk;Ljava/util/concurrent/Executor;Llrf;Labql;)V

    .line 71
    .line 72
    .line 73
    sput-object p0, Lqua;->a:Lmmr;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 74
    .line 75
    move-object v1, p0

    .line 76
    :cond_0
    monitor-exit v0

    .line 77
    return-object v1

    .line 78
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 79
    throw p0

    .line 80
    :catchall_0
    move-exception p0

    .line 81
    goto :goto_0
.end method
