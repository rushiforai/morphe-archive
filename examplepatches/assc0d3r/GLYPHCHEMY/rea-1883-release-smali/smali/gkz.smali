.class public final synthetic Lgkz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lglf;


# direct methods
.method public synthetic constructor <init>(Lglf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgkz;->a:Lglf;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 2

    .line 1
    iget-object p0, p0, Lgkz;->a:Lglf;

    .line 2
    .line 3
    iget-object v0, p0, Lglf;->c:Landroid/content/Context;

    .line 4
    .line 5
    iget-object v1, p0, Lglf;->g:Ljava/io/File;

    .line 6
    .line 7
    iget-object p0, p0, Lglf;->d:Lqhw;

    .line 8
    .line 9
    invoke-static {v0, v1, p0}, Lgma;->a(Landroid/content/Context;Ljava/io/File;Lqhw;)Lgma;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method
