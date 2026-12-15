.class public final synthetic Lupu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lupv;

.field public final synthetic b:Lukl;

.field public final synthetic c:Z

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Lurb;

.field public final synthetic f:Lucj;


# direct methods
.method public synthetic constructor <init>(Lupv;Lukl;ZLjava/lang/Object;Lurb;Lucj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lupu;->a:Lupv;

    .line 5
    .line 6
    iput-object p2, p0, Lupu;->b:Lukl;

    .line 7
    .line 8
    iput-boolean p3, p0, Lupu;->c:Z

    .line 9
    .line 10
    iput-object p4, p0, Lupu;->d:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p5, p0, Lupu;->e:Lurb;

    .line 13
    .line 14
    iput-object p6, p0, Lupu;->f:Lucj;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 8

    .line 1
    sget-object v0, Lujt;->a:Lxin;

    .line 2
    .line 3
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p0, Lupu;->c:Z

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v5, p0, Lupu;->d:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v4, p0, Lupu;->b:Lukl;

    .line 14
    .line 15
    iget-object v3, p0, Lupu;->a:Lupv;

    .line 16
    .line 17
    new-instance v2, Lcyc;

    .line 18
    .line 19
    const/16 v6, 0x13

    .line 20
    .line 21
    const/4 v7, 0x0

    .line 22
    invoke-direct/range {v2 .. v7}, Lcyc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 23
    .line 24
    .line 25
    new-instance v0, Lacdp;

    .line 26
    .line 27
    invoke-direct {v0, v1}, Lacdp;-><init>([B)V

    .line 28
    .line 29
    .line 30
    iget-object v6, v3, Lupv;->a:Lupx;

    .line 31
    .line 32
    iget-object v7, v6, Lupx;->a:Lurb;

    .line 33
    .line 34
    iput-object v7, v0, Lacdp;->e:Ljava/lang/Object;

    .line 35
    .line 36
    iget-object v7, v6, Lupx;->c:Lycf;

    .line 37
    .line 38
    iput-object v7, v0, Lacdp;->d:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object v7, v6, Lupx;->e:Lucj;

    .line 41
    .line 42
    iput-object v7, v0, Lacdp;->c:Ljava/lang/Object;

    .line 43
    .line 44
    iget-object v7, v6, Lupx;->b:Luqp;

    .line 45
    .line 46
    iput-object v7, v0, Lacdp;->a:Ljava/lang/Object;

    .line 47
    .line 48
    iput-object v4, v0, Lacdp;->g:Ljava/lang/Object;

    .line 49
    .line 50
    iput-object v2, v0, Lacdp;->b:Ljava/lang/Object;

    .line 51
    .line 52
    iget-object v2, v6, Lupx;->d:Luof;

    .line 53
    .line 54
    iput-object v2, v0, Lacdp;->f:Ljava/lang/Object;

    .line 55
    .line 56
    new-instance v2, Luqy;

    .line 57
    .line 58
    invoke-direct {v2, v0}, Luqy;-><init>(Lacdp;)V

    .line 59
    .line 60
    .line 61
    iget-object v0, v3, Lupv;->b:Lupw;

    .line 62
    .line 63
    invoke-interface {v0, v5}, Lupw;->b(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    move-object v4, v2

    .line 67
    goto :goto_0

    .line 68
    :cond_0
    move-object v4, v1

    .line 69
    :goto_0
    iget-object v3, p0, Lupu;->f:Lucj;

    .line 70
    .line 71
    iget-object v2, p0, Lupu;->e:Lurb;

    .line 72
    .line 73
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 74
    .line 75
    .line 76
    move-result-wide v5

    .line 77
    const-string v7, "job start"

    .line 78
    .line 79
    invoke-static/range {v2 .. v7}, Luqw;->b(Lurb;Lucj;Luqy;JLjava/lang/String;)V

    .line 80
    .line 81
    .line 82
    return-object v1
.end method
