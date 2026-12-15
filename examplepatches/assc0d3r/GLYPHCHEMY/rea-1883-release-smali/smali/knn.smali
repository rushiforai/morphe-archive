.class public final Lknn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkpk;


# instance fields
.field public a:Lkpl;

.field private b:Lqzm;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    const p0, 0x7f0e0072

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final synthetic b()Lj$/util/Optional;
    .locals 0

    .line 1
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final c(Lkpl;Landroid/view/View;Landroid/content/Context;)V
    .locals 3

    .line 1
    iput-object p1, p0, Lknn;->a:Lkpl;

    .line 2
    .line 3
    invoke-static {p3}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iput-object v0, p0, Lknn;->b:Lqzm;

    .line 8
    .line 9
    new-instance p0, Loza;

    .line 10
    .line 11
    invoke-direct {p0}, Loza;-><init>()V

    .line 12
    .line 13
    .line 14
    const v0, 0x7f14169b

    .line 15
    .line 16
    .line 17
    iput v0, p0, Loza;->b:I

    .line 18
    .line 19
    new-instance v0, Ljxq;

    .line 20
    .line 21
    const/4 v1, 0x7

    .line 22
    const/4 v2, 0x0

    .line 23
    invoke-direct {v0, p3, p1, v1, v2}, Ljxq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Loza;->e:Landroid/view/View$OnClickListener;

    .line 27
    .line 28
    new-instance p3, Lkhb;

    .line 29
    .line 30
    const/4 v0, 0x6

    .line 31
    invoke-direct {p3, p1, v0}, Lkhb;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    iput-object p3, p0, Loza;->g:Landroid/view/View$OnClickListener;

    .line 35
    .line 36
    invoke-virtual {p0, p2}, Loza;->a(Landroid/view/View;)V

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lknn;->a:Lkpl;

    .line 3
    .line 4
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    iget-object p0, p0, Lknn;->b:Lqzm;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string v0, "voice_data_collection_banner_shown"

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-virtual {p0, v0, v1}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method
