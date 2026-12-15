.class public final Lrev;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/recyclerview/RecyclerViewUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrev;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Landroid/support/v7/widget/RecyclerView;)V
    .locals 1

    .line 1
    :goto_0
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->ii()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-lez v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->Z(I)V

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    return-void
.end method

.method public static b(Lkd;)Z
    .locals 7

    .line 1
    const-string v0, "isNearEndOfList"

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/inputmethod/recyclerview/RecyclerViewUtils"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "RecyclerViewUtils.java"

    .line 7
    .line 8
    if-nez p0, :cond_0

    .line 9
    .line 10
    sget-object p0, Lrev;->a:Lxhg;

    .line 11
    .line 12
    sget-object v4, Lood;->a:Lood;

    .line 13
    .line 14
    invoke-virtual {p0, v4}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    const/16 v4, 0x26

    .line 19
    .line 20
    invoke-interface {p0, v1, v0, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lxhd;

    .line 25
    .line 26
    const-string v0, "Received null LayoutManager"

    .line 27
    .line 28
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_0
    instance-of v4, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 33
    .line 34
    invoke-virtual {p0}, Lkd;->aA()I

    .line 35
    .line 36
    .line 37
    move-result v5

    .line 38
    invoke-virtual {p0}, Lkd;->aD()I

    .line 39
    .line 40
    .line 41
    move-result v6

    .line 42
    if-eqz v4, :cond_1

    .line 43
    .line 44
    check-cast p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 45
    .line 46
    const/4 v0, 0x0

    .line 47
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->W([I)[I

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    invoke-static {p0}, Lxku;->aC([I)I

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    goto :goto_0

    .line 56
    :cond_1
    instance-of v4, p0, Landroid/support/v7/widget/LinearLayoutManager;

    .line 57
    .line 58
    if-eqz v4, :cond_3

    .line 59
    .line 60
    check-cast p0, Landroid/support/v7/widget/LinearLayoutManager;

    .line 61
    .line 62
    invoke-virtual {p0}, Landroid/support/v7/widget/LinearLayoutManager;->R()I

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    :goto_0
    const/4 v0, -0x1

    .line 67
    if-ne p0, v0, :cond_2

    .line 68
    .line 69
    move p0, v2

    .line 70
    :cond_2
    if-lez v6, :cond_4

    .line 71
    .line 72
    add-int/2addr v5, p0

    .line 73
    add-int/lit8 v5, v5, 0x5

    .line 74
    .line 75
    if-lt v5, v6, :cond_4

    .line 76
    .line 77
    const/4 v2, 0x1

    .line 78
    goto :goto_1

    .line 79
    :cond_3
    sget-object v4, Lrev;->a:Lxhg;

    .line 80
    .line 81
    sget-object v5, Lood;->a:Lood;

    .line 82
    .line 83
    invoke-virtual {v4, v5}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    const/16 v5, 0x34

    .line 88
    .line 89
    invoke-interface {v4, v1, v0, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    check-cast v0, Lxhd;

    .line 94
    .line 95
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    const-string v1, "Received LayoutManager of unsupported type %s"

    .line 100
    .line 101
    invoke-virtual {p0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    :cond_4
    :goto_1
    return v2
.end method
