.class public final synthetic Lwnt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyak;


# instance fields
.field public final synthetic a:Lwnp;

.field public final synthetic b:Lyak;


# direct methods
.method public synthetic constructor <init>(Lwnp;Lyak;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwnt;->a:Lwnp;

    .line 5
    .line 6
    iput-object p2, p0, Lwnt;->b:Lyak;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lzww;Ljava/lang/Object;)Lyap;
    .locals 3

    .line 1
    sget v0, Lwnx;->a:I

    .line 2
    .line 3
    iget-object v0, p0, Lwnt;->b:Lyak;

    .line 4
    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    const-string v1, "closer"

    .line 8
    .line 9
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Lwnt;->a:Lwnp;

    .line 13
    .line 14
    sget-object v1, Lwmz;->c:Lwmy;

    .line 15
    .line 16
    invoke-virtual {v1}, Lwmy;->get()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lwno;

    .line 21
    .line 22
    iget-object v2, v1, Lwno;->c:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-static {v1, p0}, Lwmz;->c(Lwno;Lwnp;)Lwnp;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :try_start_0
    invoke-interface {v0, p1, p2}, Lyak;->a(Lzww;Ljava/lang/Object;)Lyap;

    .line 29
    .line 30
    .line 31
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    iget-object p2, v1, Lwno;->c:Ljava/lang/Object;

    .line 33
    .line 34
    invoke-static {v1, p0}, Lwmz;->c(Lwno;Lwnp;)Lwnp;

    .line 35
    .line 36
    .line 37
    return-object p1

    .line 38
    :catchall_0
    move-exception p1

    .line 39
    :try_start_1
    invoke-static {p1}, Lwmv;->a(Ljava/lang/Throwable;)V

    .line 40
    .line 41
    .line 42
    throw p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 43
    :catchall_1
    move-exception p1

    .line 44
    iget-object p2, v1, Lwno;->c:Ljava/lang/Object;

    .line 45
    .line 46
    invoke-static {v1, p0}, Lwmz;->c(Lwno;Lwnp;)Lwnp;

    .line 47
    .line 48
    .line 49
    throw p1
.end method
