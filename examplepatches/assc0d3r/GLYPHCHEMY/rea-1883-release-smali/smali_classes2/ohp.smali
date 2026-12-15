.class public final Lohp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lohr;


# static fields
.field public static final a:Lohp;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lohp;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lohp;->a:Lohp;

    .line 7
    .line 8
    return-void
.end method

.method private static g()Lbxj;
    .locals 4

    .line 1
    invoke-static {}, Lbxj;->g()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    invoke-static {}, Lbxj;->b()Lbxj;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {v0}, Lbxj;->a()I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    const/4 v3, 0x1

    .line 17
    if-ne v2, v3, :cond_0

    .line 18
    .line 19
    invoke-virtual {v0}, Lbxj;->h()Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-nez v2, :cond_1

    .line 24
    .line 25
    move-object v1, v0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-virtual {v0}, Lbxj;->a()I

    .line 28
    .line 29
    .line 30
    :cond_1
    :goto_0
    return-object v1
.end method


# virtual methods
.method public final a(Landroid/widget/EditText;)Lohq;
    .locals 2

    .line 1
    new-instance v0, Lchm;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lchm;-><init>(Landroid/widget/EditText;)V

    .line 4
    .line 5
    .line 6
    new-instance p1, Loho;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-direct {p1, p0, v0, v1}, Loho;-><init>(Lohp;Lchm;I)V

    .line 10
    .line 11
    .line 12
    return-object p1
.end method

.method public final b()Ljava/lang/Class;
    .locals 0

    .line 1
    const-class p0, Lbxm;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c(Ljava/lang/String;I)Z
    .locals 7

    .line 1
    invoke-static {}, Lohp;->g()Lbxj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p0, :cond_4

    .line 7
    .line 8
    invoke-virtual {p0}, Lbxj;->i()Z

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    const-string v2, "Not initialized yet"

    .line 13
    .line 14
    invoke-static {v1, v2}, Lbou;->i(ZLjava/lang/String;)V

    .line 15
    .line 16
    .line 17
    const-string v1, "sequence cannot be null"

    .line 18
    .line 19
    invoke-static {p1, v1}, Lbou;->n(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Lbxj;->e:Lbxf;

    .line 23
    .line 24
    iget-boolean v1, p0, Lbxf;->d:Z

    .line 25
    .line 26
    if-nez v1, :cond_4

    .line 27
    .line 28
    iget-object p0, p0, Lbxf;->a:Lbxl;

    .line 29
    .line 30
    new-instance v1, Lbxk;

    .line 31
    .line 32
    iget-object p0, p0, Lbxl;->a:Lbxt;

    .line 33
    .line 34
    invoke-direct {v1, p0}, Lbxk;-><init>(Lbxt;)V

    .line 35
    .line 36
    .line 37
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    move v2, v0

    .line 42
    move v3, v2

    .line 43
    :goto_0
    const/4 v4, 0x1

    .line 44
    if-ge v2, p0, :cond_3

    .line 45
    .line 46
    invoke-static {p1, v2}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 47
    .line 48
    .line 49
    move-result v5

    .line 50
    invoke-virtual {v1, v5}, Lbxk;->a(I)I

    .line 51
    .line 52
    .line 53
    move-result v6

    .line 54
    if-eq v6, v4, :cond_1

    .line 55
    .line 56
    const/4 v4, 0x2

    .line 57
    if-eq v6, v4, :cond_0

    .line 58
    .line 59
    iget-object v4, v1, Lbxk;->c:Lbxw;

    .line 60
    .line 61
    invoke-virtual {v4}, Lbxw;->e()S

    .line 62
    .line 63
    .line 64
    move-result v4

    .line 65
    if-gt v4, p2, :cond_2

    .line 66
    .line 67
    add-int/lit8 v3, v3, 0x1

    .line 68
    .line 69
    goto :goto_1

    .line 70
    :cond_0
    invoke-static {v5}, Ljava/lang/Character;->charCount(I)I

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    add-int/2addr v2, v4

    .line 75
    invoke-virtual {v1}, Lbxk;->c()Z

    .line 76
    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_1
    invoke-static {v5}, Ljava/lang/Character;->charCount(I)I

    .line 80
    .line 81
    .line 82
    move-result v4

    .line 83
    add-int/2addr v2, v4

    .line 84
    :cond_2
    :goto_1
    goto :goto_0

    .line 85
    :cond_3
    if-nez v3, :cond_4

    .line 86
    .line 87
    invoke-virtual {v1}, Lbxk;->d()Z

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    if-eqz p0, :cond_4

    .line 92
    .line 93
    iget-wide p0, v1, Lbxk;->b:J

    .line 94
    .line 95
    const/16 v1, 0x20

    .line 96
    .line 97
    ushr-long/2addr p0, v1

    .line 98
    const-wide/32 v1, 0xffff

    .line 99
    .line 100
    .line 101
    and-long/2addr p0, v1

    .line 102
    long-to-int p0, p0

    .line 103
    if-gt p0, p2, :cond_4

    .line 104
    .line 105
    move v0, v4

    .line 106
    :cond_4
    return v0
.end method

.method public final d()Z
    .locals 0

    .line 1
    invoke-static {}, Lohp;->g()Lbxj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final e(Ljava/lang/CharSequence;IIZ)Ljava/lang/CharSequence;
    .locals 6

    .line 1
    invoke-static {}, Lohp;->g()Lbxj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    if-eq p0, p4, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x2

    .line 11
    :cond_0
    move v5, p0

    .line 12
    const/4 v2, 0x0

    .line 13
    move-object v1, p1

    .line 14
    move v3, p2

    .line 15
    move v4, p3

    .line 16
    invoke-virtual/range {v0 .. v5}, Lbxj;->d(Ljava/lang/CharSequence;IIII)Ljava/lang/CharSequence;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    if-eqz p0, :cond_1

    .line 21
    .line 22
    move-object p1, p0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    move-object p1, v1

    .line 25
    :cond_2
    :goto_0
    return-object p1
.end method

.method public final f(Landroid/content/Context;Lbma;ZLj$/time/Duration;Lsqe;)V
    .locals 1

    .line 1
    new-instance v0, Lohn;

    .line 2
    .line 3
    invoke-direct {v0, p0, p5}, Lohn;-><init>(Lohp;Lsqe;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lbxj;->g()Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-static {}, Lbxj;->b()Lbxj;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-virtual {p0}, Lbxj;->h()Z

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    if-nez p1, :cond_3

    .line 21
    .line 22
    invoke-virtual {p0, v0}, Lbxj;->j(Lbor;)V

    .line 23
    .line 24
    .line 25
    goto :goto_1

    .line 26
    :cond_0
    new-instance p0, Lbxs;

    .line 27
    .line 28
    invoke-direct {p0, p1, p2}, Lbxs;-><init>(Landroid/content/Context;Lbma;)V

    .line 29
    .line 30
    .line 31
    new-instance p2, Lbxr;

    .line 32
    .line 33
    invoke-virtual {p4}, Lj$/time/Duration;->toMillis()J

    .line 34
    .line 35
    .line 36
    move-result-wide p4

    .line 37
    invoke-direct {p2, p4, p5}, Lbxr;-><init>(J)V

    .line 38
    .line 39
    .line 40
    iget-object p4, p0, Lbxg;->e:Lbxq;

    .line 41
    .line 42
    iget-object p5, p4, Lbxq;->c:Ljava/lang/Object;

    .line 43
    .line 44
    monitor-enter p5

    .line 45
    :try_start_0
    iput-object p2, p4, Lbxq;->f:Lbxr;

    .line 46
    .line 47
    monitor-exit p5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 48
    invoke-static {p1}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    invoke-virtual {p1}, Llut;->p()Lycf;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    iget-object p2, p0, Lbxg;->e:Lbxq;

    .line 57
    .line 58
    iget-object p4, p2, Lbxq;->c:Ljava/lang/Object;

    .line 59
    .line 60
    monitor-enter p4

    .line 61
    :try_start_1
    iput-object p1, p2, Lbxq;->e:Ljava/util/concurrent/Executor;

    .line 62
    .line 63
    monitor-exit p4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 64
    const/4 p1, 0x1

    .line 65
    iput-boolean p1, p0, Lbxg;->d:Z

    .line 66
    .line 67
    iput-boolean p3, p0, Lbxg;->a:Z

    .line 68
    .line 69
    invoke-static {}, Lbor;->f()Ljava/util/concurrent/Executor;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    iget-object p2, p0, Lbxg;->b:Ljava/util/Set;

    .line 74
    .line 75
    if-nez p2, :cond_1

    .line 76
    .line 77
    new-instance p2, Lazq;

    .line 78
    .line 79
    const/4 p3, 0x0

    .line 80
    invoke-direct {p2, p3}, Lazq;-><init>(I)V

    .line 81
    .line 82
    .line 83
    iput-object p2, p0, Lbxg;->b:Ljava/util/Set;

    .line 84
    .line 85
    :cond_1
    iget-object p2, p0, Lbxg;->b:Ljava/util/Set;

    .line 86
    .line 87
    new-instance p3, Lbxi;

    .line 88
    .line 89
    invoke-direct {p3, p1, v0}, Lbxi;-><init>(Ljava/util/concurrent/Executor;Lbor;)V

    .line 90
    .line 91
    .line 92
    invoke-interface {p2, p3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    sget-object p1, Lbxj;->b:Lbxj;

    .line 96
    .line 97
    if-nez p1, :cond_3

    .line 98
    .line 99
    sget-object p1, Lbxj;->a:Ljava/lang/Object;

    .line 100
    .line 101
    monitor-enter p1

    .line 102
    :try_start_2
    sget-object p2, Lbxj;->b:Lbxj;

    .line 103
    .line 104
    if-nez p2, :cond_2

    .line 105
    .line 106
    new-instance p2, Lbxj;

    .line 107
    .line 108
    invoke-direct {p2, p0}, Lbxj;-><init>(Lbxg;)V

    .line 109
    .line 110
    .line 111
    sput-object p2, Lbxj;->b:Lbxj;

    .line 112
    .line 113
    :cond_2
    monitor-exit p1

    .line 114
    goto :goto_1

    .line 115
    :goto_0
    monitor-exit p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 116
    throw p0

    .line 117
    :catchall_0
    move-exception p0

    .line 118
    goto :goto_0

    .line 119
    :cond_3
    :goto_1
    return-void

    .line 120
    :goto_2
    :try_start_3
    monitor-exit p4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 121
    throw p0

    .line 122
    :catchall_1
    move-exception p0

    .line 123
    goto :goto_2

    .line 124
    :goto_3
    :try_start_4
    monitor-exit p5
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 125
    throw p0

    .line 126
    :catchall_2
    move-exception p0

    .line 127
    goto :goto_3
.end method
