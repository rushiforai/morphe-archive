.class public final synthetic Lfen;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loyt;


# instance fields
.field public final synthetic a:Lfeo;

.field public final synthetic b:I

.field public final synthetic c:Landroid/content/Context;


# direct methods
.method public synthetic constructor <init>(Lfeo;ILandroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfen;->a:Lfeo;

    .line 5
    .line 6
    iput p2, p0, Lfen;->b:I

    .line 7
    .line 8
    iput-object p3, p0, Lfen;->c:Landroid/content/Context;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 4

    .line 1
    const/4 v0, 0x6

    .line 2
    if-eq p1, v0, :cond_0

    .line 3
    .line 4
    const/4 v0, 0x7

    .line 5
    if-eq p1, v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x5

    .line 8
    if-ne p1, v0, :cond_1

    .line 9
    .line 10
    :cond_0
    iget-object p1, p0, Lfen;->c:Landroid/content/Context;

    .line 11
    .line 12
    iget v0, p0, Lfen;->b:I

    .line 13
    .line 14
    iget-object p0, p0, Lfen;->a:Lfeo;

    .line 15
    .line 16
    sget-object v1, Lnqi;->b:Lnqi;

    .line 17
    .line 18
    new-instance v2, Lmp;

    .line 19
    .line 20
    const/16 v3, 0xa

    .line 21
    .line 22
    invoke-direct {v2, p0, v0, p1, v3}, Lmp;-><init>(Ljava/lang/Object;ILjava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    invoke-interface {v1, v2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 26
    .line 27
    .line 28
    :cond_1
    return-void
.end method
