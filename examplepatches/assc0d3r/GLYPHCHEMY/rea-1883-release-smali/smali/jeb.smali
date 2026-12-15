.class public final synthetic Ljeb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Ljee;


# direct methods
.method public synthetic constructor <init>(Ljee;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljeb;->a:Ljee;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    .line 1
    iget-object p0, p0, Ljeb;->a:Ljee;

    .line 2
    .line 3
    iget-object v0, p0, Ljee;->c:Loki;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v0, 0x0

    .line 13
    :goto_0
    new-instance v1, Ljea;

    .line 14
    .line 15
    invoke-direct {v1, p0}, Ljea;-><init>(Ljee;)V

    .line 16
    .line 17
    .line 18
    iget-object v2, p0, Ljee;->c:Loki;

    .line 19
    .line 20
    const v3, 0x7f1405ed

    .line 21
    .line 22
    .line 23
    invoke-static {v0, v3, v1, v2}, Lmvo;->c(Landroid/content/Context;ILjava/lang/Runnable;Loki;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-nez v0, :cond_1

    .line 28
    .line 29
    invoke-virtual {p0}, Ljee;->c()V

    .line 30
    .line 31
    .line 32
    :cond_1
    return-void
.end method
