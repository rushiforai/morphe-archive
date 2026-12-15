.class public final Lkfb;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final i:Lxhg;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Loyz;

.field public final c:Lqzm;

.field public final d:Lqhw;

.field public final e:Lifm;

.field public f:Z

.field public final g:Lphq;

.field public final h:Loki;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/systemglobekeypromo/SystemGlobeKeyBanner"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkfb;->i:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Loki;Lqxf;Lqhw;Lpjq;Lphq;)V
    .locals 7

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkfb;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lkfb;->h:Loki;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-boolean v0, p0, Lkfb;->f:Z

    .line 10
    .line 11
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    iput-object v1, p0, Lkfb;->c:Lqzm;

    .line 16
    .line 17
    iput-object p4, p0, Lkfb;->d:Lqhw;

    .line 18
    .line 19
    iput-object p6, p0, Lkfb;->g:Lphq;

    .line 20
    .line 21
    sget-object p4, Lkfb;->i:Lxhg;

    .line 22
    .line 23
    invoke-virtual {p4}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p4

    .line 27
    check-cast p4, Lxhd;

    .line 28
    .line 29
    const/16 p6, 0x82

    .line 30
    .line 31
    const-string v1, "SystemGlobeKeyBanner.java"

    .line 32
    .line 33
    const-string v2, "com/google/android/apps/inputmethod/libs/systemglobekeypromo/SystemGlobeKeyBanner"

    .line 34
    .line 35
    const-string v3, "createSystemGlobeKeyBanner"

    .line 36
    .line 37
    invoke-interface {p4, v2, v3, p6, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p4

    .line 41
    check-cast p4, Lxhd;

    .line 42
    .line 43
    const-string p6, "Create system globe key banner"

    .line 44
    .line 45
    invoke-interface {p4, p6}, Lxhd;->t(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    invoke-static {}, Lnrp;->I()Loyq;

    .line 49
    .line 50
    .line 51
    move-result-object p4

    .line 52
    const-string p6, "system_globe_key_prompt"

    .line 53
    .line 54
    invoke-virtual {p4, p6}, Loyq;->s(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    const p6, 0x7f141111

    .line 58
    .line 59
    .line 60
    invoke-virtual {p1, p6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object p6

    .line 64
    invoke-virtual {p4, p6}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 65
    .line 66
    .line 67
    new-instance p6, Lffj;

    .line 68
    .line 69
    const/16 v1, 0x11

    .line 70
    .line 71
    invoke-direct {p6, p0, v1}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 72
    .line 73
    .line 74
    iput-object p6, p4, Loyq;->b:Loyy;

    .line 75
    .line 76
    const/4 p6, 0x1

    .line 77
    invoke-virtual {p4, p6}, Loyq;->y(Z)V

    .line 78
    .line 79
    .line 80
    new-instance p6, Lkfa;

    .line 81
    .line 82
    invoke-direct {p6, p0, v0}, Lkfa;-><init>(Ljava/lang/Object;I)V

    .line 83
    .line 84
    .line 85
    iput-object p6, p4, Loyq;->k:Ljava/lang/Runnable;

    .line 86
    .line 87
    new-instance p6, Lkak;

    .line 88
    .line 89
    const/16 v0, 0x9

    .line 90
    .line 91
    invoke-direct {p6, p0, v0}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 92
    .line 93
    .line 94
    iput-object p6, p4, Loyq;->j:Ljava/util/function/Consumer;

    .line 95
    .line 96
    invoke-virtual {p4}, Loyq;->a()Loyz;

    .line 97
    .line 98
    .line 99
    move-result-object p4

    .line 100
    iput-object p4, p0, Lkfb;->b:Loyz;

    .line 101
    .line 102
    invoke-virtual {p2}, Loki;->l()Landroid/view/View;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    if-eqz v3, :cond_0

    .line 107
    .line 108
    new-instance v0, Lifm;

    .line 109
    .line 110
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 111
    .line 112
    .line 113
    move-result-object v1

    .line 114
    const/4 v5, 0x1

    .line 115
    const/4 v6, 0x0

    .line 116
    move-object v2, p3

    .line 117
    move-object v4, p5

    .line 118
    invoke-direct/range {v0 .. v6}, Lifm;-><init>(Lqzm;Lqxf;Landroid/view/View;Lpjq;ZZ)V

    .line 119
    .line 120
    .line 121
    iput-object v0, p0, Lkfb;->e:Lifm;

    .line 122
    .line 123
    goto :goto_0

    .line 124
    :cond_0
    const/4 p1, 0x0

    .line 125
    iput-object p1, p0, Lkfb;->e:Lifm;

    .line 126
    .line 127
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-boolean p0, p0, Lkfb;->f:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string p0, "system_globe_key_prompt"

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    invoke-static {p0, v0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method
