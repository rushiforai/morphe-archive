.class public final Lcom/google/android/libraries/social/licenses/LicenseMenuActivity;
.super Lck;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lck;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected final onCreate(Landroid/os/Bundle;)V
    .locals 8

    .line 1
    invoke-static {p0}, Lmu;->a(Lmr;)V

    .line 2
    .line 3
    .line 4
    invoke-super {p0, p1}, Lck;->onCreate(Landroid/os/Bundle;)V

    .line 5
    .line 6
    .line 7
    const p1, 0x7f0e05bf

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lmr;->setContentView(I)V

    .line 11
    .line 12
    .line 13
    const p1, 0x7f0b062d

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, p1}, Lck;->findViewById(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    move-object v1, p1

    .line 21
    check-cast v1, Landroid/support/v7/widget/Toolbar;

    .line 22
    .line 23
    invoke-virtual {p0, v1}, Lck;->j(Landroid/support/v7/widget/Toolbar;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0}, Lcom/google/android/libraries/social/licenses/LicenseMenuActivity;->getTitle()Ljava/lang/CharSequence;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    new-instance v0, Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 33
    .line 34
    .line 35
    const/4 v7, 0x1

    .line 36
    invoke-virtual {v1, v0, p1, v7}, Landroid/support/v7/widget/Toolbar;->findViewsWithText(Ljava/util/ArrayList;Ljava/lang/CharSequence;I)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 40
    .line 41
    .line 42
    move-result p1

    .line 43
    if-ne p1, v7, :cond_0

    .line 44
    .line 45
    const/4 p1, 0x0

    .line 46
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    check-cast p1, Landroid/view/View;

    .line 51
    .line 52
    invoke-static {p1, v7}, Lboz;->r(Landroid/view/View;Z)V

    .line 53
    .line 54
    .line 55
    :cond_0
    invoke-virtual {p0}, Lck;->h()Lbz;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    if-eqz p1, :cond_1

    .line 60
    .line 61
    invoke-virtual {p0}, Lck;->h()Lbz;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    invoke-virtual {p1, v7}, Lbz;->g(Z)V

    .line 66
    .line 67
    .line 68
    :cond_1
    invoke-static {v1}, Lcom/google/android/libraries/social/licenses/LicenseActivity;->t(Landroid/support/v7/widget/Toolbar;)V

    .line 69
    .line 70
    .line 71
    const p1, 0x7f0b062b

    .line 72
    .line 73
    .line 74
    invoke-virtual {p0, p1}, Lck;->findViewById(I)Landroid/view/View;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    invoke-virtual {v1}, Landroid/support/v7/widget/Toolbar;->getPaddingLeft()I

    .line 79
    .line 80
    .line 81
    move-result v2

    .line 82
    invoke-virtual {v1}, Landroid/support/v7/widget/Toolbar;->getPaddingTop()I

    .line 83
    .line 84
    .line 85
    move-result v3

    .line 86
    invoke-virtual {v1}, Landroid/support/v7/widget/Toolbar;->getPaddingRight()I

    .line 87
    .line 88
    .line 89
    move-result v4

    .line 90
    invoke-virtual {v1}, Landroid/support/v7/widget/Toolbar;->getPaddingBottom()I

    .line 91
    .line 92
    .line 93
    move-result v5

    .line 94
    new-instance v0, Lvjm;

    .line 95
    .line 96
    const/4 v6, 0x1

    .line 97
    invoke-direct/range {v0 .. v6}, Lvjm;-><init>(Landroid/view/View;IIIII)V

    .line 98
    .line 99
    .line 100
    sget-object v1, Lboz;->a:[I

    .line 101
    .line 102
    invoke-static {p1, v0}, Lbop;->c(Landroid/view/View;Lbnw;)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    const p1, 0x7f0b062c

    .line 110
    .line 111
    .line 112
    invoke-virtual {p0, p1}, Laz;->d(I)Lac;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    instance-of v0, v0, Lvjo;

    .line 117
    .line 118
    if-nez v0, :cond_2

    .line 119
    .line 120
    new-instance v0, Lvjo;

    .line 121
    .line 122
    invoke-direct {v0}, Lvjo;-><init>()V

    .line 123
    .line 124
    .line 125
    new-instance v1, Lc;

    .line 126
    .line 127
    invoke-direct {v1, p0}, Lc;-><init>(Laz;)V

    .line 128
    .line 129
    .line 130
    const/4 p0, 0x0

    .line 131
    invoke-virtual {v1, p1, v0, p0, v7}, Lbj;->e(ILac;Ljava/lang/String;I)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {v1}, Lbj;->c()V

    .line 135
    .line 136
    .line 137
    :cond_2
    return-void
.end method

.method public final onOptionsItemSelected(Landroid/view/MenuItem;)Z
    .locals 2

    .line 1
    invoke-interface {p1}, Landroid/view/MenuItem;->getItemId()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const v1, 0x102002c

    .line 6
    .line 7
    .line 8
    if-ne v0, v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lcom/google/android/libraries/social/licenses/LicenseMenuActivity;->finish()V

    .line 11
    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-super {p0, p1}, Lck;->onOptionsItemSelected(Landroid/view/MenuItem;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    :goto_0
    return p0
.end method
