.class public final Lro;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile a:Lya;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Lash;->b:Lash;

    .line 2
    .line 3
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    new-instance v2, Lrn;

    .line 8
    .line 9
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1, v2}, Lash;->a(Ljava/util/concurrent/Executor;Lbmr;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public static final a(Ljava/lang/Class;)Lase;
    .locals 1

    .line 1
    invoke-static {}, Lro;->b()Lya;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p0}, Lya;->k(Ljava/lang/Class;)Lase;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static final b()Lya;
    .locals 1

    .line 1
    sget-object v0, Lro;->a:Lya;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const-string v0, "all"

    .line 6
    .line 7
    invoke-static {v0}, Lacyo;->j(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    :cond_0
    return-object v0
.end method
