.class public final Laati;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laata;


# instance fields
.field private a:Lyuk;

.field private final b:Lyuk;

.field private final c:Laatb;


# direct methods
.method public constructor <init>(Landroid/content/Context;Laatb;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Laati;->c:Laatb;

    .line 5
    .line 6
    sget-object p2, Llah;->a:Llah;

    .line 7
    .line 8
    if-nez p2, :cond_1

    .line 9
    .line 10
    const-class p2, Llah;

    .line 11
    .line 12
    monitor-enter p2

    .line 13
    :try_start_0
    sget-object v0, Llah;->a:Llah;

    .line 14
    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    new-instance v0, Llah;

    .line 18
    .line 19
    invoke-direct {v0, p1}, Llah;-><init>(Landroid/content/Context;)V

    .line 20
    .line 21
    .line 22
    sput-object v0, Llah;->a:Llah;

    .line 23
    .line 24
    :cond_0
    monitor-exit p2

    .line 25
    goto :goto_1

    .line 26
    :goto_0
    monitor-exit p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    throw p0

    .line 28
    :catchall_0
    move-exception p0

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    :goto_1
    sget-object p1, Llah;->a:Llah;

    .line 31
    .line 32
    if-eqz p1, :cond_3

    .line 33
    .line 34
    new-instance p2, Lkpp;

    .line 35
    .line 36
    iget-object p1, p1, Llah;->b:Landroid/content/Context;

    .line 37
    .line 38
    invoke-direct {p2, p1}, Lkpp;-><init>(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    new-instance p1, Llad;

    .line 42
    .line 43
    const-string v0, "proto"

    .line 44
    .line 45
    invoke-direct {p1, v0}, Llad;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    invoke-static {p1}, Ljava/util/Collections;->singleton(Ljava/lang/Object;)Ljava/util/Set;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    new-instance v0, Llad;

    .line 53
    .line 54
    const-string v1, "json"

    .line 55
    .line 56
    invoke-direct {v0, v1}, Llad;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    if-eqz p1, :cond_2

    .line 64
    .line 65
    new-instance p1, Lyrz;

    .line 66
    .line 67
    new-instance v0, Laatg;

    .line 68
    .line 69
    const/4 v1, 0x1

    .line 70
    invoke-direct {v0, p2, v1}, Laatg;-><init>(Lkpp;I)V

    .line 71
    .line 72
    .line 73
    invoke-direct {p1, v0}, Lyrz;-><init>(Lyuk;)V

    .line 74
    .line 75
    .line 76
    iput-object p1, p0, Laati;->a:Lyuk;

    .line 77
    .line 78
    :cond_2
    new-instance p1, Lyrz;

    .line 79
    .line 80
    new-instance v0, Laatg;

    .line 81
    .line 82
    const/4 v1, 0x0

    .line 83
    invoke-direct {v0, p2, v1}, Laatg;-><init>(Lkpp;I)V

    .line 84
    .line 85
    .line 86
    invoke-direct {p1, v0}, Lyrz;-><init>(Lyuk;)V

    .line 87
    .line 88
    .line 89
    iput-object p1, p0, Laati;->b:Lyuk;

    .line 90
    .line 91
    return-void

    .line 92
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 93
    .line 94
    const-string p1, "Not initialized!"

    .line 95
    .line 96
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    throw p0
.end method

.method static b(Laatb;Laatf;)Llae;
    .locals 1

    .line 1
    iget p0, p0, Laatb;->c:I

    .line 2
    .line 3
    iget v0, p1, Laatf;->a:I

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1, p0}, Laatf;->a(I)[B

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    new-instance p1, Llae;

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    invoke-direct {p1, p0, v0}, Llae;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {p1, p0}, Laatf;->a(I)[B

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    new-instance p1, Llae;

    .line 23
    .line 24
    const/4 v0, 0x2

    .line 25
    invoke-direct {p1, p0, v0}, Llae;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    :goto_0
    return-object p1
.end method


# virtual methods
.method public final a(Laatf;)V
    .locals 2

    .line 1
    iget-object v0, p0, Laati;->c:Laatb;

    .line 2
    .line 3
    iget v1, v0, Laatb;->c:I

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Laati;->a:Lyuk;

    .line 8
    .line 9
    if-eqz p0, :cond_1

    .line 10
    .line 11
    invoke-interface {p0}, Lyuk;->a()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lkpp;

    .line 16
    .line 17
    invoke-static {v0, p1}, Laati;->b(Laatb;Laatf;)Llae;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-virtual {p0, p1}, Lkpp;->a(Llae;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Laati;->b:Lyuk;

    .line 26
    .line 27
    invoke-interface {p0}, Lyuk;->a()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lkpp;

    .line 32
    .line 33
    invoke-static {v0, p1}, Laati;->b(Laatb;Laatf;)Llae;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-virtual {p0, p1}, Lkpp;->a(Llae;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    :goto_0
    return-void
.end method
