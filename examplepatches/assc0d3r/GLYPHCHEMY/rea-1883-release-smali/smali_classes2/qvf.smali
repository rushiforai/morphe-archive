.class public final Lqvf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/pksimulator/settings/PkSimulatorLayoutPromoBanner"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqvf;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Z)V
    .locals 3

    .line 1
    sget-object v0, Lnqi;->b:Lnqi;

    .line 2
    .line 3
    new-instance v1, Lkrj;

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    invoke-direct {v1, p0, v2}, Lkrj;-><init>(ZI)V

    .line 7
    .line 8
    .line 9
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method
