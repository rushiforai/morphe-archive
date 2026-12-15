.class public final Ljhy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loev;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/String;

.field private final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/content/Context;I)V
    .locals 0

    .line 24
    iput p2, p0, Ljhy;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const p2, 0x7f1402ea

    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    move-result-object p2

    iput-object p2, p0, Ljhy;->a:Ljava/lang/String;

    .line 25
    invoke-static {p1}, Lgta;->a(Landroid/content/Context;)Lgta;

    move-result-object p1

    iget-object p1, p1, Lgta;->f:Lgsj;

    iput-object p1, p0, Ljhy;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;I[B)V
    .locals 0

    .line 1
    iput p2, p0, Ljhy;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const p2, 0x7f1402ea

    .line 7
    .line 8
    .line 9
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    iput-object p2, p0, Ljhy;->a:Ljava/lang/String;

    .line 14
    .line 15
    invoke-static {p1}, Lgta;->a(Landroid/content/Context;)Lgta;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    iget-object p1, p1, Lgta;->e:Lgsq;

    .line 20
    .line 21
    iput-object p1, p0, Ljhy;->b:Ljava/lang/Object;

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final a()Lorm;
    .locals 2

    .line 1
    iget v0, p0, Ljhy;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Ljhy;->b:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lgsq;

    .line 8
    .line 9
    const-wide/16 v0, 0x64

    .line 10
    .line 11
    invoke-virtual {p0, v0, v1}, Lgsq;->b(J)Lorm;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    check-cast p0, Lgsj;

    .line 17
    .line 18
    invoke-virtual {p0}, Lgsj;->b()Lorm;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method

.method public final synthetic b()Lycb;
    .locals 1

    .line 1
    iget v0, p0, Ljhy;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Ljhy;->a()Lorm;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual {p0}, Ljhy;->a()Lorm;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final synthetic c()Lycb;
    .locals 1

    .line 1
    iget v0, p0, Ljhy;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p0}, Lrfl;->v(Loev;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {p0}, Lrfl;->v(Loev;)Lycb;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final d()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Ljhy;->a:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic e(Loit;)V
    .locals 1

    .line 1
    iget v0, p0, Ljhy;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p0, p1}, Lrfl;->w(Loev;Loit;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-static {p0, p1}, Lrfl;->w(Loev;Loit;)V

    .line 10
    .line 11
    .line 12
    :goto_0
    return-void
.end method

.method public final f(Ljava/lang/String;)V
    .locals 1

    .line 1
    iget v0, p0, Ljhy;->$cid:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Ljhy;->b:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Lgsj;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lgsj;->a(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method
