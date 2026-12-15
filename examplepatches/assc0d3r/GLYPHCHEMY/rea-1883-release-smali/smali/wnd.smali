.class public final Lwnd;
.super Lwmu;
.source "PG"

# interfaces
.implements Lwmt;


# instance fields
.field private final a:Ljava/lang/Exception;

.field private final b:Z


# direct methods
.method public constructor <init>(Ljava/lang/String;Lwmt;Lwnj;ZLwno;)V
    .locals 1

    .line 1
    sget-object v0, Lwni;->b:Lwnj;

    .line 2
    .line 3
    invoke-static {p3, v0}, Lwnj;->c(Lwnj;Lwnj;)Lwnj;

    .line 4
    .line 5
    .line 6
    move-result-object p3

    .line 7
    const-string v0, "<missing root>:"

    .line 8
    .line 9
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-direct {p0, p1, p2, p3, p5}, Lwmu;-><init>(Ljava/lang/String;Lwnp;Lwnj;Lwno;)V

    .line 14
    .line 15
    .line 16
    invoke-interface {p2}, Lwmt;->g()Ljava/lang/Exception;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    iput-object p1, p0, Lwnd;->a:Ljava/lang/Exception;

    .line 21
    .line 22
    iput-boolean p4, p0, Lwnd;->b:Z

    .line 23
    .line 24
    return-void
.end method

.method public constructor <init>(Ljava/util/UUID;Ljava/lang/String;Lwnj;Ljava/lang/Exception;ZLwno;)V
    .locals 6

    .line 25
    sget-object v0, Lwni;->b:Lwnj;

    .line 26
    invoke-static {p3, v0}, Lwnj;->c(Lwnj;Lwnj;)Lwnj;

    move-result-object v4

    const-string p3, "<missing root>:"

    invoke-virtual {p3, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    const/4 v3, 0x0

    move-object v0, p0

    move-object v2, p1

    move-object v5, p6

    .line 27
    invoke-direct/range {v0 .. v5}, Lwmu;-><init>(Ljava/lang/String;Ljava/util/UUID;Ljava/lang/String;Lwnj;Lwno;)V

    iput-object p4, v0, Lwnd;->a:Ljava/lang/Exception;

    iput-boolean p5, v0, Lwnd;->b:Z

    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/String;Lwnj;ZLwno;)Lwnp;
    .locals 6

    .line 1
    if-eqz p3, :cond_0

    .line 2
    .line 3
    iget-boolean v0, p0, Lwnd;->b:Z

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lwmz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 8
    .line 9
    :cond_0
    new-instance v0, Lwnd;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    if-eqz p3, :cond_1

    .line 13
    .line 14
    iget-boolean p3, p0, Lwnd;->b:Z

    .line 15
    .line 16
    if-eqz p3, :cond_2

    .line 17
    .line 18
    :cond_1
    iget-boolean p3, p0, Lwnd;->b:Z

    .line 19
    .line 20
    if-nez p3, :cond_2

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    :cond_2
    move-object v2, p0

    .line 24
    move-object v3, p2

    .line 25
    move-object v5, p4

    .line 26
    move v4, v1

    .line 27
    move-object v1, p1

    .line 28
    invoke-direct/range {v0 .. v5}, Lwnd;-><init>(Ljava/lang/String;Lwmt;Lwnj;ZLwno;)V

    .line 29
    .line 30
    .line 31
    return-object v0
.end method

.method public final g()Ljava/lang/Exception;
    .locals 0

    .line 1
    iget-object p0, p0, Lwnd;->a:Ljava/lang/Exception;

    .line 2
    .line 3
    return-object p0
.end method

.method public final i()Lwnj;
    .locals 0

    .line 1
    sget-object p0, Lwni;->a:Lwnj;

    .line 2
    .line 3
    return-object p0
.end method

.method public final j(Ljava/lang/String;Lwnj;Lwno;)Lwnp;
    .locals 1

    .line 1
    sget-object v0, Lwmz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    invoke-virtual {p0, p1, p2, v0, p3}, Lwnd;->b(Ljava/lang/String;Lwnj;ZLwno;)Lwnp;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public final k()V
    .locals 0

    .line 1
    return-void
.end method
