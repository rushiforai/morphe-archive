.class final Laddw;
.super Ladbs;
.source "PG"


# instance fields
.field private final f:Ladef;


# direct methods
.method public constructor <init>(Lacvx;Ladef;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-direct {p0, p1, v0}, Ladbs;-><init>(Lacvx;I)V

    .line 3
    .line 4
    .line 5
    iput-object p2, p0, Laddw;->f:Ladef;

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method protected final r()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "AwaitContinuation"

    .line 2
    .line 3
    return-object p0
.end method

.method public final s(Ladds;)Ljava/lang/Throwable;
    .locals 1

    .line 1
    iget-object p0, p0, Laddw;->f:Ladef;

    .line 2
    .line 3
    invoke-virtual {p0}, Ladef;->F()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    instance-of v0, p0, Laddy;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    move-object v0, p0

    .line 12
    check-cast v0, Laddy;

    .line 13
    .line 14
    invoke-virtual {v0}, Laddy;->d()Ljava/lang/Throwable;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    if-nez v0, :cond_2

    .line 19
    .line 20
    :cond_0
    instance-of v0, p0, Ladca;

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    check-cast p0, Ladca;

    .line 25
    .line 26
    iget-object v0, p0, Ladca;->b:Ljava/lang/Throwable;

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    invoke-interface {p1}, Ladds;->p()Ljava/util/concurrent/CancellationException;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    :cond_2
    :goto_0
    return-object v0
.end method
