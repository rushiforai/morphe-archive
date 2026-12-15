.class public final Lstp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lssz;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lstp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lstp;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/util/Locale;Letd;Ltev;)Lsta;
    .locals 10

    .line 1
    iget v0, p0, Lstp;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lstp;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Lvet;

    .line 8
    .line 9
    iget-object v0, p0, Lvet;->c:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v0, Lsuv;

    .line 12
    .line 13
    invoke-virtual {v0}, Lsuv;->a()Lsuu;

    .line 14
    .line 15
    .line 16
    move-result-object v4

    .line 17
    iget-object v0, p0, Lvet;->d:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v0, Labuc;

    .line 20
    .line 21
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 22
    .line 23
    move-object v5, v0

    .line 24
    check-cast v5, Llhc;

    .line 25
    .line 26
    iget-object v0, p0, Lvet;->e:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v0, Lsxi;

    .line 29
    .line 30
    invoke-virtual {v0}, Lsxi;->a()Lylb;

    .line 31
    .line 32
    .line 33
    move-result-object v6

    .line 34
    iget-object v0, p0, Lvet;->b:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast v0, Lsts;

    .line 37
    .line 38
    invoke-virtual {v0}, Lsts;->a()Lsl;

    .line 39
    .line 40
    .line 41
    move-result-object v7

    .line 42
    iget-object p0, p0, Lvet;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Ltkk;

    .line 45
    .line 46
    invoke-virtual {p0}, Ltkk;->a()Lya;

    .line 47
    .line 48
    .line 49
    move-result-object v8

    .line 50
    invoke-static {}, Lnqj;->c()Lycf;

    .line 51
    .line 52
    .line 53
    move-result-object v9

    .line 54
    new-instance v0, Lstc;

    .line 55
    .line 56
    move-object v1, p1

    .line 57
    move-object v2, p2

    .line 58
    move-object v3, p3

    .line 59
    invoke-direct/range {v0 .. v9}, Lstc;-><init>(Ljava/util/Locale;Letd;Ltev;Lsuu;Llhc;Lylb;Lsl;Lya;Ljava/util/concurrent/Executor;)V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_0
    move-object v2, p2

    .line 64
    move-object v3, p3

    .line 65
    new-instance v0, Lstn;

    .line 66
    .line 67
    invoke-direct {v0, v2, v3}, Lstn;-><init>(Letd;Ltev;)V

    .line 68
    .line 69
    .line 70
    :goto_0
    return-object v0
.end method
