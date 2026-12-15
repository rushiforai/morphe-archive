.class final Lbuk;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:I

.field final synthetic d:Ljava/lang/Object;

.field final synthetic e:Lbue;


# direct methods
.method public constructor <init>(Lbue;Ljava/lang/Object;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbuk;->e:Lbue;

    .line 2
    .line 3
    iput-object p2, p0, Lbuk;->d:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 p1, 0x1

    .line 6
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Lbuk;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lbuk;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lbuk;->c:I

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lbuk;->b:Ljava/lang/Object;

    .line 8
    .line 9
    iget-object v1, p0, Lbuk;->a:Ljava/lang/Object;

    .line 10
    .line 11
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    :try_start_1
    new-instance p1, Ljava/io/FileOutputStream;

    .line 19
    .line 20
    iget-object v1, p0, Lbuk;->e:Lbue;

    .line 21
    .line 22
    iget-object v1, v1, Lbue;->a:Ljava/io/File;

    .line 23
    .line 24
    invoke-direct {p1, v1}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    .line 25
    .line 26
    .line 27
    iget-object v1, p0, Lbuk;->d:Ljava/lang/Object;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 28
    .line 29
    :try_start_2
    new-instance v2, Lbux;

    .line 30
    .line 31
    invoke-direct {v2, p1}, Lbux;-><init>(Ljava/io/FileOutputStream;)V

    .line 32
    .line 33
    .line 34
    iput-object p1, p0, Lbuk;->a:Ljava/lang/Object;

    .line 35
    .line 36
    iput-object p1, p0, Lbuk;->b:Ljava/lang/Object;

    .line 37
    .line 38
    const/4 v3, 0x1

    .line 39
    iput v3, p0, Lbuk;->c:I

    .line 40
    .line 41
    check-cast v1, Laayi;

    .line 42
    .line 43
    invoke-interface {v1, v2}, Laayi;->i(Ljava/io/OutputStream;)V

    .line 44
    .line 45
    .line 46
    sget-object v1, Lactx;->a:Lactx;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 47
    .line 48
    if-eq v1, v0, :cond_1

    .line 49
    .line 50
    move-object v0, p1

    .line 51
    move-object v1, v0

    .line 52
    :goto_0
    :try_start_3
    check-cast v0, Ljava/io/FileOutputStream;

    .line 53
    .line 54
    invoke-virtual {v0}, Ljava/io/FileOutputStream;->getFD()Ljava/io/FileDescriptor;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    invoke-virtual {p1}, Ljava/io/FileDescriptor;->sync()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 59
    .line 60
    .line 61
    const/4 p1, 0x0

    .line 62
    :try_start_4
    invoke-static {v1, p1}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0

    .line 63
    .line 64
    .line 65
    sget-object v0, Lactx;->a:Lactx;

    .line 66
    .line 67
    goto :goto_1

    .line 68
    :catchall_0
    move-exception p1

    .line 69
    goto :goto_2

    .line 70
    :cond_1
    :goto_1
    return-object v0

    .line 71
    :catchall_1
    move-exception v0

    .line 72
    move-object v1, p1

    .line 73
    move-object p1, v0

    .line 74
    :goto_2
    :try_start_5
    throw p1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 75
    :catchall_2
    move-exception v0

    .line 76
    :try_start_6
    invoke-static {v1, p1}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 77
    .line 78
    .line 79
    throw v0
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_0

    .line 80
    :catch_0
    move-exception p1

    .line 81
    instance-of v0, p1, Ljava/io/FileNotFoundException;

    .line 82
    .line 83
    if-eqz v0, :cond_2

    .line 84
    .line 85
    iget-object p0, p0, Lbuk;->e:Lbue;

    .line 86
    .line 87
    iget-object p0, p0, Lbue;->a:Ljava/io/File;

    .line 88
    .line 89
    invoke-virtual {p0}, Ljava/io/File;->getParent()Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    invoke-static {p0, p1}, Lboq;->j(Ljava/lang/String;Ljava/lang/Exception;)Ljava/lang/Exception;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    throw p0

    .line 98
    :cond_2
    throw p1
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 2

    .line 1
    new-instance v0, Lbuk;

    .line 2
    .line 3
    iget-object v1, p0, Lbuk;->e:Lbue;

    .line 4
    .line 5
    iget-object p0, p0, Lbuk;->d:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-direct {v0, v1, p0, p1}, Lbuk;-><init>(Lbue;Ljava/lang/Object;Lacvx;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method
