.class public final Lvri;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/lang/Object;

.field public static volatile b:Landroid/content/Context;

.field public static volatile c:Lswj;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ljava/lang/Object;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lvri;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method public static a()Z
    .locals 1

    .line 1
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Labxn;->a(Landroid/content/Context;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    invoke-static {v0}, Lvri;->c(Z)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 14
    .line 15
    invoke-static {v0}, Labxn;->b(Landroid/content/Context;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    invoke-static {v0}, Lvri;->c(Z)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-nez v0, :cond_0

    .line 24
    .line 25
    const/4 v0, 0x0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/4 v0, 0x1

    .line 28
    :goto_0
    return v0
.end method

.method public static b(Z)Z
    .locals 1

    .line 1
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Labxj;->a(Landroid/content/Context;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    :cond_0
    return p0
.end method

.method public static c(Z)Z
    .locals 1

    .line 1
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Labxj;->a(Landroid/content/Context;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    :cond_0
    return p0
.end method

.method public static d()Z
    .locals 2

    .line 1
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 8
    .line 9
    sget-object v1, Labxz;->a:Labxz;

    .line 10
    .line 11
    iget-object v1, v1, Labxz;->b:Labya;

    .line 12
    .line 13
    sget-object v1, Labya;->b:Lveg;

    .line 14
    .line 15
    invoke-virtual {v1, v0}, Lveg;->k(Landroid/content/Context;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    :goto_0
    return v0
.end method
