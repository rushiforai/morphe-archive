.class public final synthetic Lfvc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lfwb;


# instance fields
.field public final synthetic a:Ljava/util/List;

.field public final synthetic b:Lfuw;

.field public final synthetic c:Landroid/content/Context;

.field public final synthetic d:Lcsv;


# direct methods
.method public synthetic constructor <init>(Ljava/util/List;Lcsv;Lfuw;Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfvc;->a:Ljava/util/List;

    .line 5
    .line 6
    iput-object p2, p0, Lfvc;->d:Lcsv;

    .line 7
    .line 8
    iput-object p3, p0, Lfvc;->b:Lfuw;

    .line 9
    .line 10
    iput-object p4, p0, Lfvc;->c:Landroid/content/Context;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 6

    .line 1
    new-instance v4, Lewh;

    .line 2
    .line 3
    iget-object v0, p0, Lfvc;->c:Landroid/content/Context;

    .line 4
    .line 5
    const/16 v1, 0xa

    .line 6
    .line 7
    invoke-direct {v4, v0, v1}, Lewh;-><init>(Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lfvc;->a:Ljava/util/List;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    const/16 v5, 0x1e

    .line 14
    .line 15
    const-string v1, "\n"

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iget-object v1, p0, Lfvc;->d:Lcsv;

    .line 23
    .line 24
    iget-object v2, v1, Lcsv;->d:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-interface {v2}, Lkbf;->d()Lpfg;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    invoke-interface {v3, v0}, Lpfg;->a(Ljava/lang/CharSequence;)V

    .line 31
    .line 32
    .line 33
    iget-object v0, v1, Lcsv;->c:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object p0, p0, Lfvc;->b:Lfuw;

    .line 36
    .line 37
    invoke-interface {v0, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    const/4 p0, 0x0

    .line 41
    invoke-interface {v2, p0}, Lkbf;->g(Z)V

    .line 42
    .line 43
    .line 44
    return-void
.end method
