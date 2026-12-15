.class final Ladbx;
.super Laddv;
.source "PG"

# interfaces
.implements Ladbw;


# instance fields
.field public final a:Ladef;


# direct methods
.method public constructor <init>(Ladef;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Laddv;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladbx;->a:Ladef;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 1

    .line 1
    iget-object p1, p0, Ladbx;->a:Ladef;

    .line 2
    .line 3
    invoke-virtual {p0}, Laddv;->e()Ladef;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p1, p0, v0}, Ladef;->O(Ljava/lang/Object;Ladeq;)Z

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final b()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final c()Ladds;
    .locals 0

    .line 1
    invoke-virtual {p0}, Laddv;->e()Ladef;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final d(Ljava/lang/Throwable;)Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Laddv;->e()Ladef;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1}, Ladef;->P(Ljava/lang/Throwable;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method
