.class public Ltts;
.super Lqhk;
.source "PG"


# static fields
.field public static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/workprofile/WorkProfileTimerProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ltts;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqhs;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lqhk;-><init>(Lqhs;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static e(Lycb;Lttt;Ljava/lang/String;)V
    .locals 3

    .line 1
    invoke-static {}, Lqht;->b()Lqhw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {v0, p1}, Lqhw;->e(Lqif;)Lqib;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    new-instance v1, Lmps;

    .line 10
    .line 11
    const/4 v2, 0x3

    .line 12
    invoke-direct {v1, v0, p1, p2, v2}, Lmps;-><init>(Lqib;Lttt;Ljava/lang/String;I)V

    .line 13
    .line 14
    .line 15
    sget-object p1, Lyav;->a:Lyav;

    .line 16
    .line 17
    invoke-static {p0, v1, p1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final c()Lxaf;
    .locals 0

    .line 1
    invoke-static {}, Lttt;->values()[Lttt;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lxaf;->o([Ljava/lang/Object;)Lxaf;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method
