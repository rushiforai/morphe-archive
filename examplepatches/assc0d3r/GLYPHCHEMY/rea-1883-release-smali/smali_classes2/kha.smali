.class public final synthetic Lkha;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/widget/AdapterView$OnItemClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcc;Lcf;I)V
    .locals 0

    .line 1
    iput p3, p0, Lkha;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lkha;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p1, p0, Lkha;->a:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lkhe;Lwyx;I)V
    .locals 0

    .line 11
    iput p3, p0, Lkha;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkha;->a:Ljava/lang/Object;

    iput-object p2, p0, Lkha;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onItemClick(Landroid/widget/AdapterView;Landroid/view/View;IJ)V
    .locals 0

    .line 1
    iget p1, p0, Lkha;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, Lkha;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p1, Lcc;

    .line 8
    .line 9
    iget-object p2, p1, Lcc;->r:Landroid/content/DialogInterface$OnClickListener;

    .line 10
    .line 11
    iget-object p0, p0, Lkha;->b:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Lcf;

    .line 14
    .line 15
    iget-object p0, p0, Lcf;->b:Ldc;

    .line 16
    .line 17
    invoke-interface {p2, p0, p3}, Landroid/content/DialogInterface$OnClickListener;->onClick(Landroid/content/DialogInterface;I)V

    .line 18
    .line 19
    .line 20
    iget-boolean p1, p1, Lcc;->w:Z

    .line 21
    .line 22
    if-nez p1, :cond_1

    .line 23
    .line 24
    invoke-virtual {p0}, Ldc;->dismiss()V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    iget-object p1, p0, Lkha;->b:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p1, Lwyx;

    .line 31
    .line 32
    invoke-virtual {p1, p3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    check-cast p1, Lkhd;

    .line 37
    .line 38
    iget p1, p1, Lkhd;->b:I

    .line 39
    .line 40
    iget-object p0, p0, Lkha;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Lkhe;

    .line 43
    .line 44
    iput p1, p0, Lkhe;->j:I

    .line 45
    .line 46
    iget-object p2, p0, Lkhe;->i:Lkhh;

    .line 47
    .line 48
    invoke-virtual {p2, p1}, Lkhh;->c(I)V

    .line 49
    .line 50
    .line 51
    const/4 p2, 0x2

    .line 52
    if-ne p1, p2, :cond_1

    .line 53
    .line 54
    iget-object p0, p0, Lkhe;->c:Lqzm;

    .line 55
    .line 56
    const p1, 0x7f140aaa

    .line 57
    .line 58
    .line 59
    const/4 p2, 0x1

    .line 60
    invoke-virtual {p0, p1, p2}, Lcgm;->q(IZ)V

    .line 61
    .line 62
    .line 63
    :cond_1
    :goto_0
    return-void
.end method
