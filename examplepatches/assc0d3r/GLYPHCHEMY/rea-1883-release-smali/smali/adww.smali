.class public final Ladww;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field public final synthetic a:Ladwx;

.field private final b:Ladxa;


# direct methods
.method public constructor <init>(Ladwx;Ladxa;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladww;->a:Ladwx;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p2, p0, Ladww;->b:Ladxa;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a()Ljava/lang/Object;
    .locals 5

    .line 1
    sget-object v0, Ladwh;->c:Ladwh;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    :try_start_0
    iget-object v2, p0, Ladww;->b:Ladxa;

    .line 5
    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-virtual {v2, v3, p0}, Ladxa;->a(ZLadww;)Z

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    if-eqz v3, :cond_1

    .line 12
    .line 13
    :goto_0
    const/4 v3, 0x0

    .line 14
    invoke-virtual {v2, v3, p0}, Ladxa;->a(ZLadww;)Z

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    if-nez v3, :cond_0

    .line 19
    .line 20
    sget-object v3, Ladwh;->a:Ladwh;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    :try_start_1
    sget-object v0, Ladwh;->i:Ladwh;
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 23
    .line 24
    iget-object p0, p0, Ladww;->a:Ladwx;

    .line 25
    .line 26
    invoke-virtual {p0, v3, v0, v1}, Ladwx;->c(Ladwh;Ladwh;Ljava/io/IOException;)V

    .line 27
    .line 28
    .line 29
    goto :goto_2

    .line 30
    :catch_0
    move-exception v1

    .line 31
    goto :goto_1

    .line 32
    :cond_0
    goto :goto_0

    .line 33
    :cond_1
    :try_start_2
    new-instance v2, Ljava/io/IOException;

    .line 34
    .line 35
    const-string v3, "Required SETTINGS preface not received"

    .line 36
    .line 37
    invoke-direct {v2, v3}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    throw v2
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 41
    :catchall_0
    move-exception v2

    .line 42
    move-object v3, v0

    .line 43
    goto :goto_3

    .line 44
    :catch_1
    move-exception v1

    .line 45
    move-object v3, v0

    .line 46
    :goto_1
    :try_start_3
    sget-object v0, Ladwh;->b:Ladwh;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 47
    .line 48
    iget-object v2, p0, Ladww;->a:Ladwx;

    .line 49
    .line 50
    invoke-virtual {v2, v0, v0, v1}, Ladwx;->c(Ladwh;Ladwh;Ljava/io/IOException;)V

    .line 51
    .line 52
    .line 53
    iget-object v2, p0, Ladww;->b:Ladxa;

    .line 54
    .line 55
    :goto_2
    sget p0, Ladto;->a:I

    .line 56
    .line 57
    :try_start_4
    invoke-interface {v2}, Ljava/io/Closeable;->close()V
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_2

    .line 58
    .line 59
    .line 60
    :catch_2
    sget-object p0, Lactx;->a:Lactx;

    .line 61
    .line 62
    return-object p0

    .line 63
    :catchall_1
    move-exception v2

    .line 64
    :goto_3
    iget-object v4, p0, Ladww;->a:Ladwx;

    .line 65
    .line 66
    invoke-virtual {v4, v3, v0, v1}, Ladwx;->c(Ladwh;Ladwh;Ljava/io/IOException;)V

    .line 67
    .line 68
    .line 69
    iget-object p0, p0, Ladww;->b:Ladxa;

    .line 70
    .line 71
    sget v0, Ladto;->a:I

    .line 72
    .line 73
    :try_start_5
    invoke-interface {p0}, Ljava/io/Closeable;->close()V
    :try_end_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_4
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_3

    .line 74
    .line 75
    .line 76
    :catch_3
    throw v2

    .line 77
    :catch_4
    move-exception p0

    .line 78
    throw p0
.end method
