.class public final synthetic Lfur;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqtb;


# instance fields
.field public final synthetic a:Lfuu;


# direct methods
.method public synthetic constructor <init>(Lfuu;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfur;->a:Lfuu;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Z)V
    .locals 3

    .line 1
    iget-object p0, p0, Lfur;->a:Lfuu;

    .line 2
    .line 3
    const v0, 0x7f1409a2

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    iget-object p1, p0, Lfuu;->d:Lqzm;

    .line 11
    .line 12
    invoke-virtual {p1, v0, v1}, Lcgm;->q(IZ)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lfuu;->e:Lqhw;

    .line 16
    .line 17
    sget-object p1, Lqit;->w:Lqit;

    .line 18
    .line 19
    const/4 v0, 0x3

    .line 20
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    new-array v1, v1, [Ljava/lang/Object;

    .line 25
    .line 26
    aput-object v0, v1, v2

    .line 27
    .line 28
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget-object p1, p0, Lfuu;->d:Lqzm;

    .line 33
    .line 34
    invoke-virtual {p1, v0, v2}, Lcgm;->q(IZ)V

    .line 35
    .line 36
    .line 37
    iget-object p0, p0, Lfuu;->e:Lqhw;

    .line 38
    .line 39
    sget-object p1, Lqit;->w:Lqit;

    .line 40
    .line 41
    const/4 v0, 0x4

    .line 42
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    new-array v1, v1, [Ljava/lang/Object;

    .line 47
    .line 48
    aput-object v0, v1, v2

    .line 49
    .line 50
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    :goto_0
    return-void
.end method
