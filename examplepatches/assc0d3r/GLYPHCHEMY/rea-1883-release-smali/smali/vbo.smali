.class public final Lvbo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I

.field private final a:Labug;

.field private final b:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;I)V
    .locals 0

    .line 1
    iput p3, p0, Lvbo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvbo;->a:Labug;

    .line 7
    .line 8
    iput-object p2, p0, Lvbo;->b:Labug;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Labug;Labug;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lvbo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvbo;->b:Labug;

    iput-object p2, p0, Lvbo;->a:Labug;

    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lvbo;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lvbo;->b:Labug;

    .line 6
    .line 7
    check-cast v0, Labuc;

    .line 8
    .line 9
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v0, Lwrk;

    .line 12
    .line 13
    iget-object p0, p0, Lvbo;->a:Labug;

    .line 14
    .line 15
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Ljava/util/Random;

    .line 20
    .line 21
    new-instance v1, Lvba;

    .line 22
    .line 23
    invoke-virtual {v0, p0}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Ljava/util/Random;

    .line 28
    .line 29
    invoke-direct {v1, p0}, Lvba;-><init>(Ljava/util/Random;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget-object v0, p0, Lvbo;->a:Labug;

    .line 34
    .line 35
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Lmph;

    .line 40
    .line 41
    iget-object p0, p0, Lvbo;->b:Labug;

    .line 42
    .line 43
    check-cast p0, Labuc;

    .line 44
    .line 45
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Lwrk;

    .line 48
    .line 49
    new-instance v1, Laccp;

    .line 50
    .line 51
    invoke-direct {v1, v0, p0}, Laccp;-><init>(Lmph;Lwrk;)V

    .line 52
    .line 53
    .line 54
    :goto_0
    return-object v1
.end method
