.class public final synthetic Lxol;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Lxoq;


# direct methods
.method public synthetic constructor <init>(Lxoq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lxol;->a:Lxoq;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Lxol;->a:Lxoq;

    .line 2
    .line 3
    iget p1, p0, Lxoq;->h:I

    .line 4
    .line 5
    add-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    iput p1, p0, Lxoq;->h:I

    .line 8
    .line 9
    :try_start_0
    iget-object p1, p0, Lxoq;->b:Lwsj;

    .line 10
    .line 11
    invoke-interface {p1}, Lwsj;->get()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 15
    goto :goto_0

    .line 16
    :catch_0
    move-exception p1

    .line 17
    invoke-virtual {p0, p1}, Lxzq;->o(Ljava/lang/Throwable;)Z

    .line 18
    .line 19
    .line 20
    sget-object p0, Lybx;->a:Lycb;

    .line 21
    .line 22
    :goto_0
    return-object p0
.end method
