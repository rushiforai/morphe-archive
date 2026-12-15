.class public final synthetic Lyd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laqx;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Laqz;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Larz;Laqz;I)V
    .locals 0

    .line 1
    iput p3, p0, Lyd;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lyd;->a:Laqz;

    .line 7
    .line 8
    iput-object p2, p0, Lyd;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lye;Laqz;I)V
    .locals 0

    .line 11
    iput p3, p0, Lyd;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lyd;->b:Ljava/lang/Object;

    iput-object p2, p0, Lyd;->a:Laqz;

    return-void
.end method


# virtual methods
.method public final a(Laqw;)V
    .locals 2

    .line 1
    iget v0, p0, Lyd;->$cid:I

    .line 2
    .line 3
    const-string v1, "it"

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lyd;->b:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-interface {v0, p1}, Laqz;->V(Laqw;)Laqy;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-interface {v0, p1}, Laqz;->m(Laqw;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iget-object p0, p0, Lyd;->a:Laqz;

    .line 21
    .line 22
    check-cast p0, Larz;

    .line 23
    .line 24
    invoke-virtual {p0, p1, v1, v0}, Larz;->d(Laqw;Laqy;Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    iget-object v0, p0, Lyd;->a:Laqz;

    .line 32
    .line 33
    invoke-interface {v0, p1}, Laqz;->V(Laqw;)Laqy;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-interface {v0, p1}, Laqz;->m(Laqw;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    iget-object p0, p0, Lyd;->b:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Lye;

    .line 44
    .line 45
    iget-object p0, p0, Lye;->a:Larz;

    .line 46
    .line 47
    invoke-virtual {p0, p1, v1, v0}, Larz;->d(Laqw;Laqy;Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    :goto_0
    return-void
.end method
