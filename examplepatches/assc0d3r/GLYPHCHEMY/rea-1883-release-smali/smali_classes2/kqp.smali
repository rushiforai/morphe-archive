.class public final synthetic Lkqp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lkqt;

.field public final synthetic b:Lktt;

.field public final synthetic c:[B

.field public final synthetic d:[B

.field public final synthetic e:Lkti;

.field public final synthetic f:Lktf;

.field public final synthetic g:Lksl;


# direct methods
.method public synthetic constructor <init>(Lkqt;Lktt;[B[BLkti;Lksl;Lktf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkqp;->a:Lkqt;

    .line 5
    .line 6
    iput-object p2, p0, Lkqp;->b:Lktt;

    .line 7
    .line 8
    iput-object p3, p0, Lkqp;->c:[B

    .line 9
    .line 10
    iput-object p4, p0, Lkqp;->d:[B

    .line 11
    .line 12
    iput-object p5, p0, Lkqp;->e:Lkti;

    .line 13
    .line 14
    iput-object p6, p0, Lkqp;->g:Lksl;

    .line 15
    .line 16
    iput-object p7, p0, Lkqp;->f:Lktf;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 10

    .line 1
    new-instance v0, Lktr;

    .line 2
    .line 3
    iget-object v1, p0, Lkqp;->b:Lktt;

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lktr;-><init>(Lktt;)V

    .line 6
    .line 7
    .line 8
    sget-object v2, Lkts;->a:Lkts;

    .line 9
    .line 10
    invoke-virtual {v0, v2}, Lktr;->f(Lkts;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Lktr;->a()Lktt;

    .line 14
    .line 15
    .line 16
    move-result-object v7

    .line 17
    new-instance v0, Lktr;

    .line 18
    .line 19
    invoke-direct {v0, v1}, Lktr;-><init>(Lktt;)V

    .line 20
    .line 21
    .line 22
    sget-object v2, Lkts;->e:Lkts;

    .line 23
    .line 24
    invoke-virtual {v0, v2}, Lktr;->f(Lkts;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0}, Lktr;->a()Lktt;

    .line 28
    .line 29
    .line 30
    move-result-object v8

    .line 31
    iget-object v0, p0, Lkqp;->a:Lkqt;

    .line 32
    .line 33
    iget-object v2, v0, Lkqt;->c:Lkqu;

    .line 34
    .line 35
    iget-object v3, v0, Lkqt;->f:Lsmi;

    .line 36
    .line 37
    move-object v4, v3

    .line 38
    invoke-virtual {v2, v7, v4}, Lkqu;->c(Lktt;Lsmi;)Lkth;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    invoke-virtual {v2, v8, v4}, Lkqu;->b(Lktt;Lsmi;)Lkth;

    .line 43
    .line 44
    .line 45
    move-result-object v4

    .line 46
    iget-object v5, p0, Lkqp;->c:[B

    .line 47
    .line 48
    iget-object v6, p0, Lkqp;->d:[B

    .line 49
    .line 50
    iget-object v9, p0, Lkqp;->e:Lkti;

    .line 51
    .line 52
    new-instance v2, Lkqk;

    .line 53
    .line 54
    invoke-direct/range {v2 .. v9}, Lkqk;-><init>(Lkth;Lkth;[B[BLktt;Lktt;Lkti;)V

    .line 55
    .line 56
    .line 57
    const/4 v3, 0x1

    .line 58
    invoke-virtual {v0, v2, v3}, Lkqt;->d(Lkth;Z)V

    .line 59
    .line 60
    .line 61
    iput-boolean v3, v0, Lkqt;->e:Z

    .line 62
    .line 63
    if-nez v5, :cond_0

    .line 64
    .line 65
    const/4 v0, 0x0

    .line 66
    new-array v5, v0, [B

    .line 67
    .line 68
    :cond_0
    iget-object v0, p0, Lkqp;->f:Lktf;

    .line 69
    .line 70
    iget-object p0, p0, Lkqp;->g:Lksl;

    .line 71
    .line 72
    invoke-virtual {v2, v5, v1, p0, v0}, Lkqk;->n([BLktt;Lksl;Lktf;)V

    .line 73
    .line 74
    .line 75
    return-void
.end method
