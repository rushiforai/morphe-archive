.class public final synthetic Llrh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Llrb;


# instance fields
.field public final synthetic a:Ljava/lang/String;

.field public final synthetic b:Llqy;

.field public final synthetic c:Llqw;

.field public final synthetic d:Lmmr;


# direct methods
.method public synthetic constructor <init>(Lmmr;Ljava/lang/String;Llqy;Llqw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llrh;->d:Lmmr;

    .line 5
    .line 6
    iput-object p2, p0, Llrh;->a:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Llrh;->b:Llqy;

    .line 9
    .line 10
    iput-object p4, p0, Llrh;->c:Llqw;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Llna;)Ljava/lang/Object;
    .locals 10

    .line 1
    iget-object v0, p0, Llrh;->d:Lmmr;

    .line 2
    .line 3
    iget-object v1, v0, Lmmr;->a:Ljava/lang/Object;

    .line 4
    .line 5
    move-object v2, v1

    .line 6
    check-cast v2, Lmbk;

    .line 7
    .line 8
    iget-object v5, p0, Llrh;->a:Ljava/lang/String;

    .line 9
    .line 10
    iget-object v6, p0, Llrh;->b:Llqy;

    .line 11
    .line 12
    invoke-virtual {v2}, Lmbk;->c()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    iget-object v7, p0, Llrh;->c:Llqw;

    .line 17
    .line 18
    invoke-static {p1, v5, v6, v1, v7}, Lmmr;->b(Llna;Ljava/lang/String;Llqy;ILlqw;)Llrj;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    iget-object p1, v0, Lmmr;->d:Ljava/lang/Object;

    .line 23
    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    iget-object v1, v0, Lmmr;->b:Ljava/lang/Object;

    .line 27
    .line 28
    iget-object v3, v0, Lmmr;->c:Ljava/lang/Object;

    .line 29
    .line 30
    iget-object v9, p0, Llrj;->a:Llqk;

    .line 31
    .line 32
    move-object p0, v1

    .line 33
    new-instance v1, Llrm;

    .line 34
    .line 35
    move-object v4, p0

    .line 36
    check-cast v4, Llrf;

    .line 37
    .line 38
    move-object v8, p1

    .line 39
    check-cast v8, Labql;

    .line 40
    .line 41
    invoke-direct/range {v1 .. v9}, Llrm;-><init>(Lmbk;Ljava/util/concurrent/Executor;Llrf;Ljava/lang/String;Llqy;Llqw;Labql;Llqk;)V

    .line 42
    .line 43
    .line 44
    return-object v1

    .line 45
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 46
    .line 47
    const-string p1, "Null eventCollectorProvider"

    .line 48
    .line 49
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0
.end method
