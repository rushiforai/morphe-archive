.class public final Lohm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lohr;


# static fields
.field public static final a:Lohm;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lohm;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lohm;->a:Lohm;

    .line 7
    .line 8
    return-void
.end method

.method private static g()Lbwl;
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    invoke-static {}, Lbwl;->b()Lbwl;

    .line 3
    .line 4
    .line 5
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 6
    goto :goto_0

    .line 7
    :catch_0
    move-object v1, v0

    .line 8
    :goto_0
    if-eqz v1, :cond_1

    .line 9
    .line 10
    invoke-virtual {v1}, Lbwl;->a()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    const/4 v3, 0x1

    .line 15
    if-ne v2, v3, :cond_0

    .line 16
    .line 17
    move-object v0, v1

    .line 18
    goto :goto_1

    .line 19
    :cond_0
    invoke-virtual {v1}, Lbwl;->a()I

    .line 20
    .line 21
    .line 22
    :cond_1
    :goto_1
    return-object v0
.end method


# virtual methods
.method public final a(Landroid/widget/EditText;)Lohq;
    .locals 2

    .line 1
    new-instance v0, Lbxi;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lbxi;-><init>(Landroid/widget/EditText;)V

    .line 4
    .line 5
    .line 6
    new-instance p1, Loho;

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    invoke-direct {p1, p0, v0, v1}, Loho;-><init>(Lohm;Lbxi;I)V

    .line 10
    .line 11
    .line 12
    return-object p1
.end method

.method public final b()Ljava/lang/Class;
    .locals 0

    .line 1
    const-class p0, Lbwp;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c(Ljava/lang/String;I)Z
    .locals 7

    .line 1
    invoke-static {}, Lohm;->g()Lbwl;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p0, :cond_5

    .line 7
    .line 8
    invoke-virtual {p0}, Lbwl;->e()Z

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-eqz v1, :cond_4

    .line 13
    .line 14
    if-eqz p1, :cond_3

    .line 15
    .line 16
    iget-object p0, p0, Lbwl;->g:Lbwh;

    .line 17
    .line 18
    iget-object p0, p0, Lbwh;->c:Ljcv;

    .line 19
    .line 20
    new-instance v1, Lbwo;

    .line 21
    .line 22
    iget-object p0, p0, Ljcv;->b:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lbwv;

    .line 25
    .line 26
    iget-object p0, p0, Lbwv;->b:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p0, Lgdv;

    .line 29
    .line 30
    invoke-direct {v1, p0}, Lbwo;-><init>(Lgdv;)V

    .line 31
    .line 32
    .line 33
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    move v2, v0

    .line 38
    :goto_0
    const/4 v3, 0x0

    .line 39
    if-ge v2, p0, :cond_0

    .line 40
    .line 41
    invoke-static {p1, v2}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    invoke-virtual {v1, v4}, Lbwo;->a(I)I

    .line 46
    .line 47
    .line 48
    move-result v5

    .line 49
    const/4 v6, 0x2

    .line 50
    if-ne v5, v6, :cond_1

    .line 51
    .line 52
    invoke-static {v4}, Ljava/lang/Character;->charCount(I)I

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    add-int/2addr v2, v3

    .line 57
    goto :goto_0

    .line 58
    :cond_0
    invoke-virtual {v1}, Lbwo;->d()Z

    .line 59
    .line 60
    .line 61
    move-result p0

    .line 62
    if-eqz p0, :cond_1

    .line 63
    .line 64
    invoke-virtual {v1}, Lbwo;->b()Lbwm;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    :cond_1
    if-eqz v3, :cond_5

    .line 69
    .line 70
    invoke-virtual {v3}, Lbwm;->e()Lcmo;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    const/16 p1, 0xa

    .line 75
    .line 76
    invoke-virtual {p0, p1}, Lcmo;->a(I)I

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    if-eqz p1, :cond_2

    .line 81
    .line 82
    iget-object v1, p0, Lcmo;->b:Ljava/nio/ByteBuffer;

    .line 83
    .line 84
    iget p0, p0, Lcmo;->a:I

    .line 85
    .line 86
    add-int/2addr p1, p0

    .line 87
    invoke-virtual {v1, p1}, Ljava/nio/ByteBuffer;->getShort(I)S

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    goto :goto_1

    .line 92
    :cond_2
    move p0, v0

    .line 93
    :goto_1
    if-gt p0, p2, :cond_5

    .line 94
    .line 95
    const/4 v0, 0x1

    .line 96
    goto :goto_2

    .line 97
    :cond_3
    new-instance p0, Ljava/lang/NullPointerException;

    .line 98
    .line 99
    const-string p1, "sequence cannot be null"

    .line 100
    .line 101
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    throw p0

    .line 105
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 106
    .line 107
    const-string p1, "Not initialized yet"

    .line 108
    .line 109
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    throw p0

    .line 113
    :cond_5
    :goto_2
    return v0
.end method

.method public final d()Z
    .locals 0

    .line 1
    invoke-static {}, Lohm;->g()Lbwl;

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
    invoke-static {}, Lohm;->g()Lbwl;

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
    invoke-virtual/range {v0 .. v5}, Lbwl;->c(Ljava/lang/CharSequence;IIII)Ljava/lang/CharSequence;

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
    new-instance v0, Lohl;

    .line 2
    .line 3
    invoke-direct {v0, p0, p5}, Lohl;-><init>(Lohm;Lsqe;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-static {}, Lbwl;->b()Lbwl;

    .line 7
    .line 8
    .line 9
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 10
    goto :goto_0

    .line 11
    :catch_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Lbwl;->f(Lccz;)V

    .line 15
    .line 16
    .line 17
    goto :goto_3

    .line 18
    :cond_0
    new-instance p0, Lbwu;

    .line 19
    .line 20
    invoke-direct {p0, p1, p2}, Lbwu;-><init>(Landroid/content/Context;Lbma;)V

    .line 21
    .line 22
    .line 23
    new-instance p1, Lbwt;

    .line 24
    .line 25
    invoke-virtual {p4}, Lj$/time/Duration;->toMillis()J

    .line 26
    .line 27
    .line 28
    move-result-wide p4

    .line 29
    invoke-direct {p1, p4, p5}, Lbwt;-><init>(J)V

    .line 30
    .line 31
    .line 32
    iget-object p2, p0, Lbwi;->d:Lbws;

    .line 33
    .line 34
    iget-object p4, p2, Lbws;->a:Ljava/lang/Object;

    .line 35
    .line 36
    monitor-enter p4

    .line 37
    :try_start_1
    iput-object p1, p2, Lbws;->d:Lbwt;

    .line 38
    .line 39
    monitor-exit p4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 40
    iput-boolean p3, p0, Lbwi;->a:Z

    .line 41
    .line 42
    iget-object p1, p0, Lbwi;->b:Ljava/util/Set;

    .line 43
    .line 44
    if-nez p1, :cond_1

    .line 45
    .line 46
    new-instance p1, Lazq;

    .line 47
    .line 48
    const/4 p2, 0x0

    .line 49
    invoke-direct {p1, p2}, Lazq;-><init>(I)V

    .line 50
    .line 51
    .line 52
    iput-object p1, p0, Lbwi;->b:Ljava/util/Set;

    .line 53
    .line 54
    :cond_1
    iget-object p1, p0, Lbwi;->b:Ljava/util/Set;

    .line 55
    .line 56
    invoke-interface {p1, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    sget-object p1, Lbwl;->b:Lbwl;

    .line 60
    .line 61
    if-nez p1, :cond_3

    .line 62
    .line 63
    sget-object p1, Lbwl;->a:Ljava/lang/Object;

    .line 64
    .line 65
    monitor-enter p1

    .line 66
    :try_start_2
    sget-object p2, Lbwl;->b:Lbwl;

    .line 67
    .line 68
    if-nez p2, :cond_2

    .line 69
    .line 70
    new-instance p2, Lbwl;

    .line 71
    .line 72
    invoke-direct {p2, p0}, Lbwl;-><init>(Lbwi;)V

    .line 73
    .line 74
    .line 75
    sput-object p2, Lbwl;->b:Lbwl;

    .line 76
    .line 77
    :cond_2
    monitor-exit p1

    .line 78
    goto :goto_2

    .line 79
    :goto_1
    monitor-exit p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 80
    throw p0

    .line 81
    :catchall_0
    move-exception p0

    .line 82
    goto :goto_1

    .line 83
    :cond_3
    :goto_2
    sget-object p0, Lbwl;->b:Lbwl;

    .line 84
    .line 85
    :goto_3
    return-void

    .line 86
    :goto_4
    :try_start_3
    monitor-exit p4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 87
    throw p0

    .line 88
    :catchall_1
    move-exception p0

    .line 89
    goto :goto_4
.end method
