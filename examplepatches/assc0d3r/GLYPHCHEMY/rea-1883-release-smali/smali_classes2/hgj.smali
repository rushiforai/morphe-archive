.class public final Lhgj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lhfy;

.field public final c:Lhfy;

.field public final d:Lhgf;

.field public final e:Lhgh;

.field public volatile f:Lhfm;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/PromotionManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhgj;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Lqhw;Lhgf;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lhfq;

    .line 5
    .line 6
    invoke-direct {v0, p1, p2, p4}, Lhfq;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Lqhw;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lhgj;->b:Lhfy;

    .line 10
    .line 11
    new-instance p2, Lhfr;

    .line 12
    .line 13
    invoke-direct {p2}, Lhfr;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p2, p0, Lhgj;->c:Lhfy;

    .line 17
    .line 18
    new-instance p2, Lhgh;

    .line 19
    .line 20
    invoke-direct {p2, p1, p3, p4}, Lhgh;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Lqhw;)V

    .line 21
    .line 22
    .line 23
    iput-object p2, p0, Lhgj;->e:Lhgh;

    .line 24
    .line 25
    iput-object p5, p0, Lhgj;->d:Lhgf;

    .line 26
    .line 27
    return-void
.end method
