.class public final synthetic Lvpa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyak;


# instance fields
.field public final synthetic a:Lvpx;


# direct methods
.method public synthetic constructor <init>(Lvpx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvpa;->a:Lvpx;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lzww;Ljava/lang/Object;)Lyap;
    .locals 4

    .line 1
    check-cast p2, Lvpe;

    .line 2
    .line 3
    new-instance p1, Lacjv;

    .line 4
    .line 5
    iget-object p0, p0, Lvpa;->a:Lvpx;

    .line 6
    .line 7
    invoke-direct {p1, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p2}, Lvpe;->a()V

    .line 11
    .line 12
    .line 13
    sget-object p0, Lwni;->a:Lwnj;

    .line 14
    .line 15
    new-instance v0, Luci;

    .line 16
    .line 17
    iget-object v1, p2, Lvpe;->a:Landroid/database/sqlite/SQLiteDatabase;

    .line 18
    .line 19
    invoke-direct {v0, v1}, Luci;-><init>(Landroid/database/sqlite/SQLiteDatabase;)V

    .line 20
    .line 21
    .line 22
    const-string v1, "Transaction"

    .line 23
    .line 24
    const/4 v2, 0x1

    .line 25
    invoke-static {v1, p0, v2}, Lwcs;->K(Ljava/lang/String;Lwnj;Z)Lwnf;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    :try_start_0
    new-instance v1, Lvpc;

    .line 30
    .line 31
    invoke-direct {v1, p2, p1, v0}, Lvpc;-><init>(Lvpe;Lacjv;Luci;)V

    .line 32
    .line 33
    .line 34
    sget p1, Lwnx;->a:I

    .line 35
    .line 36
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    new-instance v3, Lyai;

    .line 41
    .line 42
    invoke-direct {v3, p1, v1, v2}, Lyai;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    new-instance p1, Lycc;

    .line 46
    .line 47
    invoke-direct {p1, v3}, Lycc;-><init>(Ljava/util/concurrent/Callable;)V

    .line 48
    .line 49
    .line 50
    iget-object p2, p2, Lvpe;->c:Ljava/util/concurrent/Executor;

    .line 51
    .line 52
    invoke-interface {p2, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 53
    .line 54
    .line 55
    new-instance p2, Luzi;

    .line 56
    .line 57
    const/16 v1, 0xa

    .line 58
    .line 59
    invoke-direct {p2, p1, v0, v1}, Luzi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    sget-object v0, Lyav;->a:Lyav;

    .line 63
    .line 64
    invoke-virtual {p1, p2, v0}, Lycc;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0, p1}, Lwnf;->a(Lycb;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 68
    .line 69
    .line 70
    invoke-virtual {p0}, Lwnf;->close()V

    .line 71
    .line 72
    .line 73
    new-instance p0, Lyap;

    .line 74
    .line 75
    invoke-direct {p0, p1}, Lyap;-><init>(Lycb;)V

    .line 76
    .line 77
    .line 78
    return-object p0

    .line 79
    :catchall_0
    move-exception p1

    .line 80
    :try_start_1
    invoke-virtual {p0}, Lwnf;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :catchall_1
    move-exception p0

    .line 85
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 86
    .line 87
    .line 88
    :goto_0
    throw p1
.end method
