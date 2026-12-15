.class public final Lijd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lijb;


# instance fields
.field public volatile a:Lijc;

.field public final b:Landroid/content/Context;

.field public final c:Lqkx;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lijd;->a:Lijc;

    .line 6
    .line 7
    iput-object p1, p0, Lijd;->b:Landroid/content/Context;

    .line 8
    .line 9
    new-instance p1, Lgoq;

    .line 10
    .line 11
    const/4 v0, 0x5

    .line 12
    invoke-direct {p1, p0, v0}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    new-instance v0, Lqkx;

    .line 16
    .line 17
    new-instance v1, Lqkw;

    .line 18
    .line 19
    invoke-direct {v1, p1}, Lqkw;-><init>(Ljava/util/function/BiConsumer;)V

    .line 20
    .line 21
    .line 22
    const-class p1, Lijc;

    .line 23
    .line 24
    invoke-direct {v0, p1, v1}, Lqkx;-><init>(Ljava/lang/Class;Lqkw;)V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Lijd;->c:Lqkx;

    .line 28
    .line 29
    return-void
.end method
