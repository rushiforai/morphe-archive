.class public final synthetic Lqbg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labso;


# instance fields
.field public final synthetic a:Landroid/content/Context;


# direct methods
.method public synthetic constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqbg;->a:Landroid/content/Context;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 1

    .line 1
    sget-object v0, Lqbj;->a:Lxhg;

    .line 2
    .line 3
    iget-object p0, p0, Lqbg;->a:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {p0}, Lqoc;->a(Landroid/content/Context;)Lorg/chromium/net/CronetEngine;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method
