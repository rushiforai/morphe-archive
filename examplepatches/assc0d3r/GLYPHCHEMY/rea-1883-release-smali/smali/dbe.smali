.class public final Ldbe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldbd;


# instance fields
.field private final a:Lcig;


# direct methods
.method public constructor <init>(Lcig;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldbe;->a:Lcig;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)V
    .locals 3

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "workSpecId"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Ldbe;->a:Lcig;

    .line 9
    .line 10
    new-instance v0, Ldan;

    .line 11
    .line 12
    const/4 v1, 0x7

    .line 13
    const/4 v2, 0x0

    .line 14
    invoke-direct {v0, p1, v1, v2}, Ldan;-><init>(Ljava/lang/String;I[S)V

    .line 15
    .line 16
    .line 17
    const/4 p1, 0x0

    .line 18
    const/4 v1, 0x1

    .line 19
    invoke-static {p0, p1, v1, v0}, Lcii;->k(Lcig;ZZLacxs;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public final b()V
    .locals 3

    .line 1
    new-instance v0, Lckv;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-direct {v0, v1, v2}, Lckv;-><init>(I[B)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ldbe;->a:Lcig;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    const/4 v2, 0x1

    .line 12
    invoke-static {p0, v1, v2, v0}, Lcii;->k(Lcig;ZZLacxs;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    return-void
.end method
