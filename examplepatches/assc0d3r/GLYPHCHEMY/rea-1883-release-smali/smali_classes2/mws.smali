.class public abstract Lmws;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final d:Lxhg;


# instance fields
.field public final a:Ljava/lang/String;

.field public b:Ljava/lang/Runnable;

.field public c:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/accesspoint/impl/AbstractPersonalizeTopBarBanner"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmws;->d:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method protected constructor <init>(Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmws;->a:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 5

    .line 1
    iget-object v0, p0, Lmws;->b:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lmws;->b:Ljava/lang/Runnable;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Lmws;->c:Z

    .line 13
    .line 14
    sget-object v0, Lmws;->d:Lxhg;

    .line 15
    .line 16
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Lxhd;

    .line 21
    .line 22
    const/16 v1, 0x47

    .line 23
    .line 24
    const-string v2, "AbstractPersonalizeTopBarBanner.java"

    .line 25
    .line 26
    const-string v3, "com/google/android/libraries/inputmethod/accesspoint/impl/AbstractPersonalizeTopBarBanner"

    .line 27
    .line 28
    const-string v4, "dismiss"

    .line 29
    .line 30
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Lxhd;

    .line 35
    .line 36
    iget-object p0, p0, Lmws;->a:Ljava/lang/String;

    .line 37
    .line 38
    const-string v1, "Cancel showing task before actually show for banner: %s"

    .line 39
    .line 40
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    invoke-virtual {p0}, Lmws;->b()V

    .line 45
    .line 46
    .line 47
    :goto_0
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lmws;->c:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Lmws;->c:Z

    .line 7
    .line 8
    iget-object p0, p0, Lmws;->a:Ljava/lang/String;

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    invoke-static {p0, v0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public abstract c(Landroid/view/View;)V
.end method

.method public abstract d()V
.end method

.method public abstract e()V
.end method
