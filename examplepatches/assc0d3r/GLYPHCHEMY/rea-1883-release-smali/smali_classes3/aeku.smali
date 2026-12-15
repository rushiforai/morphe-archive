.class public final Laeku;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    if-eqz p2, :cond_1

    .line 5
    .line 6
    const v0, 0x1010153

    .line 7
    .line 8
    .line 9
    filled-new-array {v0}, [I

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {p1, p2, v0}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    const/4 p2, 0x0

    .line 18
    invoke-virtual {p1, p2}, Landroid/content/res/TypedArray;->hasValue(I)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    const/16 v0, 0x64

    .line 25
    .line 26
    invoke-virtual {p1, p2, v0}, Landroid/content/res/TypedArray;->getInteger(II)I

    .line 27
    .line 28
    .line 29
    move-result p2

    .line 30
    :cond_0
    iput p2, p0, Laeku;->a:I

    .line 31
    .line 32
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->recycle()V

    .line 33
    .line 34
    .line 35
    :cond_1
    return-void
.end method

.method public constructor <init>([B[B)V
    .locals 0

    .line 36
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 p1, -0x1

    iput p1, p0, Laeku;->a:I

    return-void
.end method

.method private final declared-synchronized e()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Laeku;->a:I

    .line 3
    .line 4
    add-int/lit8 v0, v0, 0x1

    .line 5
    .line 6
    iput v0, p0, Laeku;->a:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    monitor-exit p0

    .line 9
    return-void

    .line 10
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 11
    throw v0

    .line 12
    :catchall_0
    move-exception v0

    .line 13
    goto :goto_0
.end method


# virtual methods
.method public final a()Z
    .locals 0

    .line 1
    iget p0, p0, Laeku;->a:I

    .line 2
    .line 3
    if-lez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final b(Lwze;IILabfv;)I
    .locals 3

    .line 1
    iget v0, p4, Labfv;->c:I

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    iget-object v0, p4, Labfv;->d:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v0, Labfx;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    sget-object v0, Labfx;->a:Labfx;

    .line 12
    .line 13
    :goto_0
    iget-object v0, v0, Labfx;->g:Laaxu;

    .line 14
    .line 15
    invoke-interface {v0}, Laaxu;->size()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_9

    .line 20
    .line 21
    iget v0, p4, Labfv;->c:I

    .line 22
    .line 23
    if-ne v0, v1, :cond_1

    .line 24
    .line 25
    iget-object p4, p4, Labfv;->d:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p4, Labfx;

    .line 28
    .line 29
    goto :goto_1

    .line 30
    :cond_1
    sget-object p4, Labfx;->a:Labfx;

    .line 31
    .line 32
    :goto_1
    iget-object p4, p4, Labfx;->g:Laaxu;

    .line 33
    .line 34
    invoke-interface {p4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 35
    .line 36
    .line 37
    move-result-object p4

    .line 38
    :goto_2
    invoke-interface {p4}, Ljava/util/Iterator;->hasNext()Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    if-eqz v0, :cond_9

    .line 43
    .line 44
    invoke-interface {p4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    check-cast v0, Labfw;

    .line 49
    .line 50
    iget-object v1, v0, Labfw;->b:Laaxl;

    .line 51
    .line 52
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    :goto_3
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    if-eqz v2, :cond_8

    .line 61
    .line 62
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    check-cast v2, Ljava/lang/Integer;

    .line 67
    .line 68
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    if-ne v2, p3, :cond_7

    .line 73
    .line 74
    iget-object p3, v0, Labfw;->c:Labeo;

    .line 75
    .line 76
    if-nez p3, :cond_2

    .line 77
    .line 78
    sget-object p3, Labeo;->a:Labeo;

    .line 79
    .line 80
    :cond_2
    iget p3, p3, Labeo;->b:I

    .line 81
    .line 82
    invoke-static {p3}, La;->aw(I)I

    .line 83
    .line 84
    .line 85
    move-result p3

    .line 86
    const/4 p4, 0x1

    .line 87
    if-nez p3, :cond_3

    .line 88
    .line 89
    move p3, p4

    .line 90
    :cond_3
    add-int/lit8 p3, p3, -0x2

    .line 91
    .line 92
    const/4 v1, 0x2

    .line 93
    if-eq p3, v1, :cond_4

    .line 94
    .line 95
    const/4 p1, 0x3

    .line 96
    if-ne p3, p1, :cond_9

    .line 97
    .line 98
    add-int/2addr p2, p4

    .line 99
    iput p2, p0, Laeku;->a:I

    .line 100
    .line 101
    goto :goto_4

    .line 102
    :cond_4
    iget-object p2, v0, Labfw;->c:Labeo;

    .line 103
    .line 104
    if-nez p2, :cond_5

    .line 105
    .line 106
    sget-object p2, Labeo;->a:Labeo;

    .line 107
    .line 108
    :cond_5
    iget-object p2, p2, Labeo;->c:Ljava/lang/String;

    .line 109
    .line 110
    invoke-virtual {p1, p2}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    move-result p2

    .line 114
    if-eqz p2, :cond_9

    .line 115
    .line 116
    iget-object p2, v0, Labfw;->c:Labeo;

    .line 117
    .line 118
    if-nez p2, :cond_6

    .line 119
    .line 120
    sget-object p2, Labeo;->a:Labeo;

    .line 121
    .line 122
    :cond_6
    iget-object p2, p2, Labeo;->c:Ljava/lang/String;

    .line 123
    .line 124
    invoke-virtual {p1, p2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    check-cast p1, Ljava/lang/Integer;

    .line 129
    .line 130
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 131
    .line 132
    .line 133
    move-result p1

    .line 134
    iput p1, p0, Laeku;->a:I

    .line 135
    .line 136
    goto :goto_4

    .line 137
    :cond_7
    goto :goto_3

    .line 138
    :cond_8
    goto :goto_2

    .line 139
    :cond_9
    :goto_4
    iget p0, p0, Laeku;->a:I

    .line 140
    .line 141
    return p0
.end method

.method public final c()Llqo;
    .locals 1

    .line 1
    invoke-direct {p0}, Laeku;->e()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Llqo;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Llqo;-><init>(Laeku;)V

    .line 7
    .line 8
    .line 9
    return-object v0
.end method

.method public final declared-synchronized d(Llqo;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p1, Llqo;->a:Z

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    iput-boolean v0, p1, Llqo;->a:Z

    .line 8
    .line 9
    iget p1, p0, Laeku;->a:I

    .line 10
    .line 11
    add-int/lit8 p1, p1, -0x1

    .line 12
    .line 13
    iput p1, p0, Laeku;->a:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    :cond_0
    monitor-exit p0

    .line 16
    return-void

    .line 17
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    throw p1

    .line 19
    :catchall_0
    move-exception p1

    .line 20
    goto :goto_0
.end method
