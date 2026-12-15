.class public final Lkgd;
.super Lcqb;
.source "PG"


# static fields
.field private static final d:[I


# instance fields
.field public final b:Lkgf;

.field public final c:[Lkge;

.field private final e:[Landroid/view/View;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const v0, 0x7f0e07dd

    .line 2
    .line 3
    .line 4
    const v1, 0x7f0e07dc

    .line 5
    .line 6
    .line 7
    filled-new-array {v0, v1}, [I

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Lkgd;->d:[I

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lkgc;Lkgf;I)V
    .locals 10

    .line 1
    invoke-direct {p0}, Lcqb;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    new-array v1, v0, [Lkge;

    .line 6
    .line 7
    iput-object v1, p0, Lkgd;->c:[Lkge;

    .line 8
    .line 9
    new-array v0, v0, [Landroid/view/View;

    .line 10
    .line 11
    iput-object v0, p0, Lkgd;->e:[Landroid/view/View;

    .line 12
    .line 13
    iput-object p3, p0, Lkgd;->b:Lkgf;

    .line 14
    .line 15
    new-instance p0, Lrrp;

    .line 16
    .line 17
    const-string v2, ""

    .line 18
    .line 19
    invoke-direct {p0, v2}, Lrrp;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    const v2, 0x7f1503ad

    .line 23
    .line 24
    .line 25
    const/4 v3, 0x1

    .line 26
    invoke-static {p1, p0, v3, v2}, Lfhf;->bo(Landroid/content/Context;Lrrp;II)Lidi;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object v2, Lrxd;->a:Lrxd;

    .line 31
    .line 32
    invoke-static {p1, v2}, Lpjh;->bF(Landroid/content/Context;Lrxd;)I

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    invoke-virtual {p0, v2}, Lidi;->c(I)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {p0}, Lidi;->a()Lrvr;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    new-instance v6, Landroid/view/ContextThemeWrapper;

    .line 44
    .line 45
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    const v4, 0x7f1502a7

    .line 50
    .line 51
    .line 52
    invoke-direct {v6, v2, v4}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 53
    .line 54
    .line 55
    invoke-static {p0, v6}, Lnrp;->am(Lrrc;Landroid/content/Context;)V

    .line 56
    .line 57
    .line 58
    sget-object p0, Lkgd;->d:[I

    .line 59
    .line 60
    const/4 v2, 0x0

    .line 61
    aget v4, p0, v2

    .line 62
    .line 63
    const/4 v5, 0x0

    .line 64
    invoke-static {p1, v4, v5}, Landroid/view/View;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    aput-object v4, v0, v2

    .line 69
    .line 70
    aget p0, p0, v3

    .line 71
    .line 72
    invoke-static {p1, p0, v5}, Landroid/view/View;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    aput-object p0, v0, v3

    .line 77
    .line 78
    new-instance p0, Lkgb;

    .line 79
    .line 80
    aget-object p1, v0, v2

    .line 81
    .line 82
    invoke-direct {p0, p1, v6, p2, p3}, Lkgb;-><init>(Landroid/view/View;Landroid/content/Context;Lkgc;Lkgf;)V

    .line 83
    .line 84
    .line 85
    aput-object p0, v1, v2

    .line 86
    .line 87
    new-instance v4, Lkfy;

    .line 88
    .line 89
    aget-object v5, v0, v3

    .line 90
    .line 91
    move-object v7, p2

    .line 92
    move-object v8, p3

    .line 93
    move v9, p4

    .line 94
    invoke-direct/range {v4 .. v9}, Lkfy;-><init>(Landroid/view/View;Landroid/content/Context;Lkgc;Lkgf;I)V

    .line 95
    .line 96
    .line 97
    aput-object v4, v1, v3

    .line 98
    .line 99
    return-void
.end method


# virtual methods
.method public final b(Landroid/view/ViewGroup;I)Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object p0, p0, Lkgd;->e:[Landroid/view/View;

    .line 2
    .line 3
    aget-object v0, p0, p2

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-eq v0, p1, :cond_0

    .line 10
    .line 11
    aget-object v0, p0, p2

    .line 12
    .line 13
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    aget-object p0, p0, p2

    .line 17
    .line 18
    return-object p0
.end method

.method public final c(Landroid/view/ViewGroup;ILjava/lang/Object;)V
    .locals 0

    .line 1
    check-cast p3, Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {p1, p3}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final f(Landroid/view/View;Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-static {p1, p2}, La;->ag(Landroid/view/View;Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final i()I
    .locals 0

    .line 1
    const/4 p0, 0x2

    .line 2
    return p0
.end method
