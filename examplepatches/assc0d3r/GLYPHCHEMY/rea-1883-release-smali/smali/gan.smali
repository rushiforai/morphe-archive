.class public final synthetic Lgan;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnzs;


# instance fields
.field public final synthetic a:Landroid/app/Application;

.field public final synthetic b:Lgcc;


# direct methods
.method public synthetic constructor <init>(Lgcc;Landroid/app/Application;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgan;->b:Lgcc;

    .line 5
    .line 6
    iput-object p2, p0, Lgan;->a:Landroid/app/Application;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/List;Ljava/util/List;)V
    .locals 0

    .line 1
    iget-object p1, p0, Lgan;->a:Landroid/app/Application;

    .line 2
    .line 3
    invoke-static {p1}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p1}, Lnzo;->h()Lwze;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    iget-object p0, p0, Lgan;->b:Lgcc;

    .line 12
    .line 13
    iput-object p1, p0, Lgcc;->a:Ljava/lang/Object;

    .line 14
    .line 15
    return-void
.end method
