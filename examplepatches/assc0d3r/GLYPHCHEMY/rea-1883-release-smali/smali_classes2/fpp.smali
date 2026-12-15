.class public final Lfpp;
.super Lfpm;
.source "PG"


# static fields
.field public static a:Lfpp;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lfpm;-><init>(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final g()V
    .locals 2

    .line 1
    iget-object p0, p0, Lfpp;->j:Landroid/app/Application;

    .line 2
    .line 3
    invoke-static {p0}, Lhkw;->c(Landroid/content/Context;)Lhkw;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Lfpp;->a:Lfpp;

    .line 8
    .line 9
    const-string v1, "zh_HK"

    .line 10
    .line 11
    invoke-virtual {p0, v0, v1, v1}, Lhkw;->i(Lhkv;Ljava/lang/String;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
