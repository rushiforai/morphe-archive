.class public final synthetic Loau;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/IntFunction;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Loau;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Loau;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(I)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Loau;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_2

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Loau;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Landroid/text/Layout;

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Landroid/text/Layout;->getLineWidth(I)F

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    sget-object v0, Ltax;->a:Ljava/util/regex/Pattern;

    .line 31
    .line 32
    iget-object p0, p0, Loau;->a:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Lkxw;

    .line 35
    .line 36
    iget-object p0, p0, Lkxw;->c:Laaxu;

    .line 37
    .line 38
    invoke-interface {p0, p1}, Laaxu;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    check-cast p0, Labib;

    .line 43
    .line 44
    iget-object p0, p0, Labib;->c:Ljava/lang/String;

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_1
    iget-object p0, p0, Loau;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast p0, Lac;

    .line 50
    .line 51
    invoke-virtual {p0, p1}, Lac;->S(I)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :cond_2
    iget-object p0, p0, Loau;->a:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast p0, Landroidx/preference/Preference;

    .line 59
    .line 60
    iget-object p0, p0, Landroidx/preference/Preference;->j:Landroid/content/Context;

    .line 61
    .line 62
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    goto :goto_0

    .line 67
    :cond_3
    iget-object p0, p0, Loau;->a:Ljava/lang/Object;

    .line 68
    .line 69
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    check-cast p0, Lxdz;

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_4
    sget v0, Loaw;->g:I

    .line 77
    .line 78
    new-instance v0, Lozj;

    .line 79
    .line 80
    invoke-direct {v0}, Lozj;-><init>()V

    .line 81
    .line 82
    .line 83
    iget-object p0, p0, Loau;->a:Ljava/lang/Object;

    .line 84
    .line 85
    check-cast p0, Lwyx;

    .line 86
    .line 87
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    check-cast v1, Ljava/lang/CharSequence;

    .line 92
    .line 93
    iput-object v1, v0, Lozj;->a:Ljava/lang/CharSequence;

    .line 94
    .line 95
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    check-cast p0, Ljava/lang/CharSequence;

    .line 100
    .line 101
    iput-object p0, v0, Lozj;->b:Ljava/lang/CharSequence;

    .line 102
    .line 103
    iput p1, v0, Lozj;->l:I

    .line 104
    .line 105
    iput p1, v0, Lozj;->k:I

    .line 106
    .line 107
    invoke-virtual {v0}, Lozj;->a()Lozm;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    :goto_0
    return-object p0
.end method
