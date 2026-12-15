.class public final Levf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/crossprofile/CrossProfileSetup"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Levf;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Landroid/content/Context;)V
    .locals 4

    .line 1
    new-instance v0, Leve;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Leve;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ldtk;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    invoke-direct {v1, v2}, Ldtk;-><init>([B)V

    .line 10
    .line 11
    .line 12
    new-instance v2, Lkps;

    .line 13
    .line 14
    invoke-direct {v2, p0}, Lkps;-><init>(Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    invoke-static {}, Lttq;->e()Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-eqz v3, :cond_0

    .line 22
    .line 23
    sput-object v0, Lvki;->o:Leve;

    .line 24
    .line 25
    sput-object v1, Lvki;->q:Ldtk;

    .line 26
    .line 27
    sput-object v2, Lvki;->n:Lsgs;

    .line 28
    .line 29
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    new-instance v2, Lttf;

    .line 34
    .line 35
    invoke-direct {v2, p0, v1}, Lttf;-><init>(Landroid/content/Context;Ldtk;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0, v2}, Lqzm;->ae(Ljava/util/function/UnaryOperator;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    return-void
.end method
