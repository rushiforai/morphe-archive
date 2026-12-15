.class public final Lskh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lqpc;

.field public static final b:Lqpc;

.field public static final c:Lqpc;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lskg;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lskh;->a:Lqpc;

    .line 7
    .line 8
    new-instance v1, Lske;

    .line 9
    .line 10
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v1, Lskh;->b:Lqpc;

    .line 14
    .line 15
    new-instance v2, Lskf;

    .line 16
    .line 17
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    sput-object v2, Lskh;->c:Lqpc;

    .line 21
    .line 22
    const-string v3, "UserUnlocked"

    .line 23
    .line 24
    invoke-static {v3, v0}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 25
    .line 26
    .line 27
    const-string v0, "FlagUserUnlocked"

    .line 28
    .line 29
    invoke-static {v0, v1}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 30
    .line 31
    .line 32
    const-string v0, "UserUnlockMonitor"

    .line 33
    .line 34
    invoke-static {v0, v2}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 35
    .line 36
    .line 37
    return-void
.end method

.method public static a()Z
    .locals 3

    .line 1
    sget-object v0, Lskh;->a:Lqpc;

    .line 2
    .line 3
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x1

    .line 8
    if-nez v1, :cond_2

    .line 9
    .line 10
    sget-object v1, Lskh;->c:Lqpc;

    .line 11
    .line 12
    invoke-static {v1}, Lqpg;->f(Lqpc;)Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-nez v1, :cond_1

    .line 17
    .line 18
    sget-boolean v1, Lskm;->b:Z

    .line 19
    .line 20
    if-nez v1, :cond_0

    .line 21
    .line 22
    sget-boolean v1, Lnio;->b:Z

    .line 23
    .line 24
    if-nez v1, :cond_0

    .line 25
    .line 26
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 27
    .line 28
    const-string v1, "User unlock monitor hasn\'t started!"

    .line 29
    .line 30
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    throw v0

    .line 34
    :cond_0
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    const/4 v2, 0x0

    .line 39
    :cond_2
    :goto_0
    return v2
.end method
