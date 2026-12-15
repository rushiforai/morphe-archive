.class public final synthetic Lwiv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwix;


# instance fields
.field public final synthetic a:Lwig;


# direct methods
.method public synthetic constructor <init>(Lwig;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwiv;->a:Lwig;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lwim;)Lwim;
    .locals 2

    .line 1
    sget-wide v0, Lwiy;->a:J

    .line 2
    .line 3
    iget-object p0, p0, Lwiv;->a:Lwig;

    .line 4
    .line 5
    new-instance v0, Lwis;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-direct {v0, p1, p0, v1}, Lwis;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    :try_start_0
    invoke-interface {v0}, Ljava/util/concurrent/Callable;->call()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 15
    check-cast p0, Lwim;

    .line 16
    .line 17
    return-object p0

    .line 18
    :catch_0
    move-exception p0

    .line 19
    new-instance p1, Lwsq;

    .line 20
    .line 21
    invoke-direct {p1, p0}, Lwsq;-><init>(Ljava/lang/Exception;)V

    .line 22
    .line 23
    .line 24
    throw p1

    .line 25
    :catch_1
    move-exception p0

    .line 26
    throw p0
.end method
