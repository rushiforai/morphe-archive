.class public final synthetic Lvnl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lvnl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvnl;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 5

    .line 1
    iget v0, p0, Lvnl;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object p0, p0, Lvnl;->a:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    check-cast p0, Lvnn;

    .line 11
    .line 12
    iget-object v0, p0, Lvnn;->f:Lylb;

    .line 13
    .line 14
    iget-object v1, v0, Lylb;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast v1, Lvow;

    .line 17
    .line 18
    invoke-virtual {v1}, Lvow;->d()Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    new-instance v2, Lubq;

    .line 23
    .line 24
    iget-object v3, p0, Lvnn;->a:Landroid/net/Uri;

    .line 25
    .line 26
    const/16 v4, 0x12

    .line 27
    .line 28
    invoke-direct {v2, v3, v4}, Lubq;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    iget-object v0, v0, Lylb;->b:Ljava/lang/Object;

    .line 32
    .line 33
    invoke-static {v1, v2, v0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    new-instance v1, Lvnj;

    .line 38
    .line 39
    const/4 v2, 0x0

    .line 40
    invoke-direct {v1, v2}, Lvnj;-><init>(I)V

    .line 41
    .line 42
    .line 43
    iget-object p0, p0, Lvnn;->b:Ljava/util/concurrent/Executor;

    .line 44
    .line 45
    invoke-static {v0, v1, p0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    goto :goto_0

    .line 50
    :cond_0
    check-cast p0, Luzz;

    .line 51
    .line 52
    invoke-virtual {p0}, Luzz;->c()Lycb;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    goto :goto_0

    .line 57
    :cond_1
    iget-object p0, p0, Lvnl;->a:Ljava/lang/Object;

    .line 58
    .line 59
    move-object v0, p0

    .line 60
    check-cast v0, Lvnn;

    .line 61
    .line 62
    iget-object v1, v0, Lvnn;->a:Landroid/net/Uri;

    .line 63
    .line 64
    iget-object v2, v0, Lvnn;->f:Lylb;

    .line 65
    .line 66
    invoke-virtual {v2, v1}, Lylb;->i(Landroid/net/Uri;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    new-instance v2, Lubi;

    .line 71
    .line 72
    const/16 v3, 0x14

    .line 73
    .line 74
    invoke-direct {v2, p0, v3}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 75
    .line 76
    .line 77
    iget-object p0, v0, Lvnn;->b:Ljava/util/concurrent/Executor;

    .line 78
    .line 79
    invoke-static {v1, v2, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    :goto_0
    return-object p0
.end method
