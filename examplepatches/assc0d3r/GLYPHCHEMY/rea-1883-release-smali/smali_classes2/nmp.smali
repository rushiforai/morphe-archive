.class public final synthetic Lnmp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbvw;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lnao;ZI)V
    .locals 0

    .line 1
    iput p3, p0, Lnmp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnmp;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-boolean p2, p0, Lnmp;->a:Z

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(ZLandroid/view/View;I)V
    .locals 0

    .line 11
    iput p3, p0, Lnmp;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-boolean p1, p0, Lnmp;->a:Z

    iput-object p2, p0, Lnmp;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Lbvz;ZFF)V
    .locals 0

    .line 1
    iget p1, p0, Lnmp;->$cid:I

    .line 2
    .line 3
    iget-boolean p3, p0, Lnmp;->a:Z

    .line 4
    .line 5
    if-eqz p1, :cond_3

    .line 6
    .line 7
    iget-object p0, p0, Lnmp;->b:Ljava/lang/Object;

    .line 8
    .line 9
    if-nez p3, :cond_2

    .line 10
    .line 11
    move-object p1, p0

    .line 12
    check-cast p1, Lnao;

    .line 13
    .line 14
    const/4 p3, 0x0

    .line 15
    iput-object p3, p1, Lnao;->g:Lbwe;

    .line 16
    .line 17
    const/4 p3, 0x0

    .line 18
    invoke-virtual {p1, p3}, Lnao;->g(I)V

    .line 19
    .line 20
    .line 21
    if-nez p2, :cond_1

    .line 22
    .line 23
    iget-object p2, p1, Lnao;->i:Lnas;

    .line 24
    .line 25
    if-eqz p2, :cond_1

    .line 26
    .line 27
    new-instance p1, Lmvn;

    .line 28
    .line 29
    const/16 p4, 0x11

    .line 30
    .line 31
    invoke-direct {p1, p0, p4}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p2, Lnas;->d:Lbwe;

    .line 35
    .line 36
    if-eqz p0, :cond_0

    .line 37
    .line 38
    iget-boolean p0, p0, Lbvz;->q:Z

    .line 39
    .line 40
    if-nez p0, :cond_5

    .line 41
    .line 42
    :cond_0
    new-instance p0, Llxj;

    .line 43
    .line 44
    const/16 p4, 0x13

    .line 45
    .line 46
    invoke-direct {p0, p2, p1, p4}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    const/16 p1, 0xff

    .line 50
    .line 51
    invoke-virtual {p2, p1, p3, p0}, Lnas;->a(IILjava/lang/Runnable;)Lbwe;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    iput-object p0, p2, Lnas;->d:Lbwe;

    .line 56
    .line 57
    iget-object p0, p2, Lnas;->d:Lbwe;

    .line 58
    .line 59
    invoke-virtual {p0}, Lbvz;->j()V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    invoke-virtual {p1}, Lnao;->c()V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_2
    check-cast p0, Lnao;

    .line 68
    .line 69
    invoke-virtual {p0, p2}, Lnao;->d(Z)V

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_3
    iget-object p0, p0, Lnmp;->b:Ljava/lang/Object;

    .line 74
    .line 75
    const/4 p1, 0x0

    .line 76
    if-eqz p3, :cond_4

    .line 77
    .line 78
    check-cast p0, Landroid/view/View;

    .line 79
    .line 80
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationX(F)V

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_4
    check-cast p0, Landroid/view/View;

    .line 85
    .line 86
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationY(F)V

    .line 87
    .line 88
    .line 89
    :cond_5
    :goto_0
    return-void
.end method
