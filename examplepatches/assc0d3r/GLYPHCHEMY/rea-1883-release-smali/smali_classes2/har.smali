.class public final Lhar;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lwsj;

.field public final b:Lwsj;

.field public final c:Lwqz;

.field public final d:Lmph;

.field public final e:Lvlt;

.field private final inputSessionListener:Lpmi;

.field private final trimMemoryListener:Lqco;


# direct methods
.method public constructor <init>(Lvlt;Lwsj;Lwsj;Lwqz;Lmph;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhar;->e:Lvlt;

    .line 5
    .line 6
    iput-object p2, p0, Lhar;->a:Lwsj;

    .line 7
    .line 8
    iput-object p3, p0, Lhar;->b:Lwsj;

    .line 9
    .line 10
    iput-object p4, p0, Lhar;->c:Lwqz;

    .line 11
    .line 12
    iput-object p5, p0, Lhar;->d:Lmph;

    .line 13
    .line 14
    sget-object p2, Lhat;->a:Lxhg;

    .line 15
    .line 16
    new-instance p2, Lhap;

    .line 17
    .line 18
    invoke-direct {p2, p1}, Lhap;-><init>(Lvlt;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p2, p6}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 22
    .line 23
    .line 24
    iput-object p2, p0, Lhar;->inputSessionListener:Lpmi;

    .line 25
    .line 26
    new-instance p2, Lfts;

    .line 27
    .line 28
    const/16 p3, 0x10

    .line 29
    .line 30
    invoke-direct {p2, p1, p3}, Lfts;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    invoke-static {p2, p6}, Lpjh;->n(Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)Lqco;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    iput-object p1, p0, Lhar;->trimMemoryListener:Lqco;

    .line 38
    .line 39
    return-void
.end method
