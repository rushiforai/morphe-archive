.class public interface abstract Lqhw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final d:Lqhw;

.field public static final e:Ljava/util/concurrent/atomic/AtomicReference;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lqhu;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lqhw;->d:Lqhw;

    .line 7
    .line 8
    new-instance v1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 9
    .line 10
    invoke-direct {v1, v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    sput-object v1, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public abstract a(Lqhv;)Lqhw;
.end method

.method public abstract b(Ljava/util/Collection;)Lqhw;
.end method

.method public abstract c(Ljava/lang/Class;)Lqhw;
.end method

.method public abstract d(Ljava/util/Collection;)Lqhw;
.end method

.method public abstract e(Lqif;)Lqib;
.end method

.method public abstract f(Lqid;)Lqih;
.end method

.method public abstract g()Lqii;
.end method

.method public abstract h(Lqid;)V
.end method

.method public abstract i(Lqid;Lqih;)V
.end method

.method public abstract j(Lqid;)V
.end method

.method public varargs abstract n(Lqic;[Ljava/lang/Object;)V
.end method

.method public varargs abstract o(Lqic;Lqii;[Ljava/lang/Object;)V
.end method

.method public abstract p(Lqif;J)V
.end method

.method public abstract r(Z)V
.end method
