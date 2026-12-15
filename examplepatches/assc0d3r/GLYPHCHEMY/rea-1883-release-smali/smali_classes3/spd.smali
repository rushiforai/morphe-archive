.class public final Lspd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsos;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lj$/util/Optional;

.field final c:Lluk;

.field private final d:Ljava/util/concurrent/Executor;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/biasing/learning/correctioncache/ProtoDataCorrectionCacheImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lspd;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lluk;Lj$/util/Optional;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lspd;->c:Lluk;

    .line 5
    .line 6
    iput-object p2, p0, Lspd;->b:Lj$/util/Optional;

    .line 7
    .line 8
    iput-object p3, p0, Lspd;->d:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Lwyx;)Lycb;
    .locals 4

    .line 1
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lybx;->a:Lycb;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lspd;->c:Lluk;

    .line 11
    .line 12
    new-instance v1, Lhge;

    .line 13
    .line 14
    const/4 v2, 0x4

    .line 15
    invoke-direct {v1, p0, p1, v2}, Lhge;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, v1}, Lluk;->i(Lbms;)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v1, Lrzm;

    .line 23
    .line 24
    const/16 v2, 0x14

    .line 25
    .line 26
    invoke-direct {v1, v2}, Lrzm;-><init>(I)V

    .line 27
    .line 28
    .line 29
    iget-object v2, p0, Lspd;->d:Ljava/util/concurrent/Executor;

    .line 30
    .line 31
    invoke-static {v0, v1, v2}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    new-instance v1, Liwe;

    .line 36
    .line 37
    const/16 v3, 0x11

    .line 38
    .line 39
    invoke-direct {v1, p0, p1, v3}, Liwe;-><init>(Lspd;Lwyx;I)V

    .line 40
    .line 41
    .line 42
    invoke-static {v0, v1, v2}, Lwcs;->J(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 43
    .line 44
    .line 45
    move-object p0, v0

    .line 46
    :goto_0
    return-object p0
.end method

.method public final b()Lycb;
    .locals 3

    .line 1
    new-instance v0, Lfht;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    invoke-direct {v0, v1}, Lfht;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lspd;->c:Lluk;

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Lluk;->i(Lbms;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Lrzm;

    .line 14
    .line 15
    const/16 v2, 0x13

    .line 16
    .line 17
    invoke-direct {v1, v2}, Lrzm;-><init>(I)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Lspd;->d:Ljava/util/concurrent/Executor;

    .line 21
    .line 22
    invoke-static {v0, v1, p0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method

.method public final c()Lycb;
    .locals 3

    .line 1
    new-instance v0, Lfld;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lfld;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lspd;->c:Lluk;

    .line 9
    .line 10
    invoke-virtual {v1, v0}, Lluk;->i(Lbms;)Lycb;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    new-instance v1, Lspc;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    invoke-direct {v1, v2}, Lspc;-><init>(I)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Lspd;->d:Ljava/util/concurrent/Executor;

    .line 21
    .line 22
    invoke-static {v0, v1, p0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method

.method public final d()Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Lspd;->c:Lluk;

    .line 2
    .line 3
    invoke-virtual {v0}, Lluk;->h()Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lspc;

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    invoke-direct {v1, v2}, Lspc;-><init>(I)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lspd;->d:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    invoke-static {v0, v1, p0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method
