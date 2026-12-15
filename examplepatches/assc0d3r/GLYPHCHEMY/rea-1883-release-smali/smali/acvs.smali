.class public Lacvs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacwa;


# instance fields
.field private final key:Lacwb;


# direct methods
.method public constructor <init>(Lacwb;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "key"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lacvs;->key:Lacwb;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public fold(Ljava/lang/Object;Lacxw;)Ljava/lang/Object;
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "operation"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-interface {p2, p1, p0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public bridge get(Lacwb;)Lacwa;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lzws;->E(Lacwa;Lacwb;)Lacwa;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public getKey()Lacwb;
    .locals 0

    .line 1
    iget-object p0, p0, Lacvs;->key:Lacwb;

    .line 2
    .line 3
    return-object p0
.end method

.method public bridge minusKey(Lacwb;)Lacwc;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lzws;->F(Lacwa;Lacwb;)Lacwc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public plus(Lacwc;)Lacwc;
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "context"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-static {p0, p1}, Lzws;->H(Lacwc;Lacwc;)Lacwc;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method
