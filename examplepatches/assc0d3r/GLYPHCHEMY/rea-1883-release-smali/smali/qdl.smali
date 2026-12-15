.class public final Lqdl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lqpc;

.field public static final b:Lqpc;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lqdk;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lqdl;->a:Lqpc;

    .line 7
    .line 8
    new-instance v1, Lqdj;

    .line 9
    .line 10
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v1, Lqdl;->b:Lqpc;

    .line 14
    .line 15
    const-string v2, "UiVisibility_Visible"

    .line 16
    .line 17
    invoke-static {v2, v0}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 18
    .line 19
    .line 20
    const-string v0, "UiVisibility_HiddenIdle"

    .line 21
    .line 22
    invoke-static {v0, v1}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public static a()Z
    .locals 1

    .line 1
    sget-object v0, Lqdl;->b:Lqpc;

    .line 2
    .line 3
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    return v0
.end method
