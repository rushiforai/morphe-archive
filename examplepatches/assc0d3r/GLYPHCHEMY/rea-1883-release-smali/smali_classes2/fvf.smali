.class public final synthetic Lfvf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/view/View;Lqhw;I)V
    .locals 0

    .line 18
    iput p6, p0, Lfvf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfvf;->d:Ljava/lang/Object;

    iput-object p2, p0, Lfvf;->e:Ljava/lang/Object;

    iput-object p3, p0, Lfvf;->b:Ljava/lang/Object;

    iput-object p4, p0, Lfvf;->a:Ljava/lang/Object;

    iput-object p5, p0, Lfvf;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lkbf;Lfvx;Ljava/lang/String;Lzzx;I)V
    .locals 0

    .line 1
    iput p5, p0, Lfvf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfvf;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfvf;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lfvf;->c:Ljava/lang/Object;

    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    iput-object p1, p0, Lfvf;->d:Ljava/lang/Object;

    .line 14
    .line 15
    iput-object p4, p0, Lfvf;->e:Ljava/lang/Object;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 5

    .line 1
    iget v0, p0, Lfvf;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lfvf;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iget-object v2, p0, Lfvf;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iget-object v3, p0, Lfvf;->e:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object v4, p0, Lfvf;->d:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v4, Landroid/view/View;

    .line 15
    .line 16
    check-cast v3, Landroid/view/View;

    .line 17
    .line 18
    check-cast v2, Landroid/view/View;

    .line 19
    .line 20
    check-cast v0, Landroid/view/View;

    .line 21
    .line 22
    invoke-static {p1, v4, v3, v2, v0}, Lftc;->a(Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/view/View;)V

    .line 23
    .line 24
    .line 25
    sget-object p1, Lfty;->m:Lfty;

    .line 26
    .line 27
    const/4 v0, 0x2

    .line 28
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    const/4 v2, 0x1

    .line 33
    new-array v2, v2, [Ljava/lang/Object;

    .line 34
    .line 35
    aput-object v0, v2, v1

    .line 36
    .line 37
    iget-object p0, p0, Lfvf;->c:Ljava/lang/Object;

    .line 38
    .line 39
    invoke-interface {p0, p1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    iget-object p1, p0, Lfvf;->b:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p1, Lfvx;

    .line 46
    .line 47
    iget p1, p1, Lfvx;->c:I

    .line 48
    .line 49
    iget-object v0, p0, Lfvf;->a:Ljava/lang/Object;

    .line 50
    .line 51
    iget-object p0, p0, Lfvf;->c:Ljava/lang/Object;

    .line 52
    .line 53
    invoke-interface {v0}, Lkbf;->d()Lpfg;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    invoke-interface {v2, p1, v1, p0}, Lpfg;->i(IILjava/lang/CharSequence;)Z

    .line 58
    .line 59
    .line 60
    invoke-interface {v0, v1}, Lkbf;->g(Z)V

    .line 61
    .line 62
    .line 63
    :goto_0
    return-void
.end method
