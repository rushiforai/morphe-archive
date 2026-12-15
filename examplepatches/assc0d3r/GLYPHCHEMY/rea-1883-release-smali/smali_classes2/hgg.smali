.class public final synthetic Lhgg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loyy;


# instance fields
.field public final synthetic a:Lhgh;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:Z

.field public final synthetic d:Lhfm;

.field public final synthetic e:Lhfz;


# direct methods
.method public synthetic constructor <init>(Lhgh;Ljava/lang/String;ZLhfm;Lhfz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhgg;->a:Lhgh;

    .line 5
    .line 6
    iput-object p2, p0, Lhgg;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-boolean p3, p0, Lhgg;->c:Z

    .line 9
    .line 10
    iput-object p4, p0, Lhgg;->d:Lhfm;

    .line 11
    .line 12
    iput-object p5, p0, Lhgg;->e:Lhfz;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;)V
    .locals 6

    .line 1
    sget-object v0, Lhgh;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x115

    .line 10
    .line 11
    const-string v2, "PromoUiManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/PromoUiManager"

    .line 14
    .line 15
    const-string v4, "createOnPromoBannerViewInflatedCallback"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "SmartEdit promo banner inflated"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Loza;

    .line 29
    .line 30
    invoke-direct {v0}, Loza;-><init>()V

    .line 31
    .line 32
    .line 33
    iget-object v1, p0, Lhgg;->b:Ljava/lang/String;

    .line 34
    .line 35
    const/4 v2, 0x1

    .line 36
    new-array v3, v2, [Ljava/lang/Object;

    .line 37
    .line 38
    const/4 v4, 0x0

    .line 39
    aput-object v1, v3, v4

    .line 40
    .line 41
    iget-boolean v1, p0, Lhgg;->c:Z

    .line 42
    .line 43
    if-eq v2, v1, :cond_0

    .line 44
    .line 45
    const v1, 0x7f140d58

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    const v1, 0x7f1416dd

    .line 50
    .line 51
    .line 52
    :goto_0
    iget-object v2, p0, Lhgg;->a:Lhgh;

    .line 53
    .line 54
    iget-object v2, v2, Lhgh;->e:Landroid/content/Context;

    .line 55
    .line 56
    invoke-virtual {v2, v1, v3}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    iput-object v1, v0, Loza;->c:Ljava/lang/CharSequence;

    .line 61
    .line 62
    iget-object v1, p0, Lhgg;->e:Lhfz;

    .line 63
    .line 64
    new-instance v3, Lfbp;

    .line 65
    .line 66
    iget-object p0, p0, Lhgg;->d:Lhfm;

    .line 67
    .line 68
    const/16 v4, 0x13

    .line 69
    .line 70
    const/4 v5, 0x0

    .line 71
    invoke-direct {v3, p0, v1, v4, v5}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 72
    .line 73
    .line 74
    const p0, 0x7f140d5f

    .line 75
    .line 76
    .line 77
    invoke-virtual {v0, p0, v3}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 78
    .line 79
    .line 80
    new-instance p0, Lfep;

    .line 81
    .line 82
    const/16 v1, 0x9

    .line 83
    .line 84
    invoke-direct {p0, v1}, Lfep;-><init>(I)V

    .line 85
    .line 86
    .line 87
    iput-object p0, v0, Loza;->g:Landroid/view/View$OnClickListener;

    .line 88
    .line 89
    const p0, 0x7f140d56

    .line 90
    .line 91
    .line 92
    invoke-virtual {v2, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    iput-object p0, v0, Loza;->h:Ljava/lang/CharSequence;

    .line 97
    .line 98
    invoke-virtual {v0, p1}, Loza;->a(Landroid/view/View;)V

    .line 99
    .line 100
    .line 101
    return-void
.end method
