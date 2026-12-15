.class public abstract Lvss;
.super Lvrp;
.source "PG"


# instance fields
.field public ai:Landroid/view/View;

.field public aj:Landroid/view/View;

.field public ak:Lcom/google/android/libraries/surveys/internal/view/ScrollViewWithSizeCallback;

.field private al:Z

.field private d:Landroid/widget/TextView;

.field private final e:Lvsr;

.field public f:Landroid/view/View;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lvrp;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lvsr;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lvsr;-><init>(Lvss;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lvss;->e:Lvsr;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Lvss;->al:Z

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final J(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;
    .locals 2

    .line 1
    const v0, 0x7f0e07d2

    .line 2
    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-virtual {p1, v0, p2, v1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    const p2, 0x7f0b294d

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object p2

    .line 16
    iput-object p2, p0, Lvss;->f:Landroid/view/View;

    .line 17
    .line 18
    const p2, 0x7f0b294f

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    check-cast p2, Landroid/widget/TextView;

    .line 26
    .line 27
    iput-object p2, p0, Lvss;->d:Landroid/widget/TextView;

    .line 28
    .line 29
    if-eqz p3, :cond_0

    .line 30
    .line 31
    const-string p2, "QuestionTextFromHtml"

    .line 32
    .line 33
    invoke-virtual {p3, p2}, Landroid/os/Bundle;->getCharSequence(Ljava/lang/String;)Ljava/lang/CharSequence;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const/4 p2, 0x0

    .line 39
    :goto_0
    if-nez p2, :cond_1

    .line 40
    .line 41
    invoke-virtual {p0}, Lvss;->aA()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p2

    .line 45
    invoke-static {p2}, Lbon;->o(Ljava/lang/String;)Landroid/text/Spanned;

    .line 46
    .line 47
    .line 48
    move-result-object p2

    .line 49
    :cond_1
    iget-object p3, p0, Lvss;->d:Landroid/widget/TextView;

    .line 50
    .line 51
    invoke-virtual {p3, p2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 52
    .line 53
    .line 54
    iget-object p3, p0, Lvss;->d:Landroid/widget/TextView;

    .line 55
    .line 56
    invoke-interface {p2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object p2

    .line 60
    invoke-virtual {p3, p2}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {p0}, Lvss;->az()Landroid/view/View;

    .line 64
    .line 65
    .line 66
    move-result-object p2

    .line 67
    iput-object p2, p0, Lvss;->aj:Landroid/view/View;

    .line 68
    .line 69
    const p2, 0x7f0b294e

    .line 70
    .line 71
    .line 72
    invoke-virtual {p1, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 73
    .line 74
    .line 75
    move-result-object p2

    .line 76
    check-cast p2, Lcom/google/android/libraries/surveys/internal/view/ScrollViewWithSizeCallback;

    .line 77
    .line 78
    iput-object p2, p0, Lvss;->ak:Lcom/google/android/libraries/surveys/internal/view/ScrollViewWithSizeCallback;

    .line 79
    .line 80
    iget-object p3, p0, Lvss;->aj:Landroid/view/View;

    .line 81
    .line 82
    invoke-virtual {p2, p3}, Lcom/google/android/libraries/surveys/internal/view/ScrollViewWithSizeCallback;->addView(Landroid/view/View;)V

    .line 83
    .line 84
    .line 85
    iget-object p2, p0, Lvss;->ak:Lcom/google/android/libraries/surveys/internal/view/ScrollViewWithSizeCallback;

    .line 86
    .line 87
    iget-object p3, p0, Lvss;->e:Lvsr;

    .line 88
    .line 89
    iput-object p3, p2, Lcom/google/android/libraries/surveys/internal/view/ScrollViewWithSizeCallback;->a:Lvsr;

    .line 90
    .line 91
    iget-boolean v0, p0, Lvss;->al:Z

    .line 92
    .line 93
    if-nez v0, :cond_2

    .line 94
    .line 95
    if-eqz p2, :cond_2

    .line 96
    .line 97
    invoke-virtual {p2}, Lcom/google/android/libraries/surveys/internal/view/ScrollViewWithSizeCallback;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 98
    .line 99
    .line 100
    move-result-object p2

    .line 101
    invoke-virtual {p2, p3}, Landroid/view/ViewTreeObserver;->addOnScrollChangedListener(Landroid/view/ViewTreeObserver$OnScrollChangedListener;)V

    .line 102
    .line 103
    .line 104
    const/4 p2, 0x1

    .line 105
    iput-boolean p2, p0, Lvss;->al:Z

    .line 106
    .line 107
    :cond_2
    const p2, 0x7f0b2944

    .line 108
    .line 109
    .line 110
    invoke-virtual {p1, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 111
    .line 112
    .line 113
    move-result-object p2

    .line 114
    check-cast p2, Landroid/widget/ImageView;

    .line 115
    .line 116
    iget-object p3, p0, Lvss;->c:Ljava/lang/Integer;

    .line 117
    .line 118
    invoke-static {p2, p3}, Lvrc;->c(Landroid/widget/ImageView;Ljava/lang/Integer;)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {p0}, Lvrp;->m()Lvtf;

    .line 122
    .line 123
    .line 124
    move-result-object p2

    .line 125
    if-eqz p2, :cond_4

    .line 126
    .line 127
    invoke-interface {p2}, Lvtf;->aE()Z

    .line 128
    .line 129
    .line 130
    move-result p3

    .line 131
    if-eqz p3, :cond_3

    .line 132
    .line 133
    iget-object p3, p0, Lvss;->ak:Lcom/google/android/libraries/surveys/internal/view/ScrollViewWithSizeCallback;

    .line 134
    .line 135
    invoke-virtual {p3, v1}, Lcom/google/android/libraries/surveys/internal/view/ScrollViewWithSizeCallback;->setVerticalScrollBarEnabled(Z)V

    .line 136
    .line 137
    .line 138
    :cond_3
    invoke-interface {p2}, Lvtf;->m()Landroid/app/Activity;

    .line 139
    .line 140
    .line 141
    move-result-object p2

    .line 142
    const p3, 0x7f0b2932

    .line 143
    .line 144
    .line 145
    invoke-virtual {p2, p3}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    .line 146
    .line 147
    .line 148
    move-result-object p2

    .line 149
    iput-object p2, p0, Lvss;->ai:Landroid/view/View;

    .line 150
    .line 151
    :cond_4
    return-object p1
.end method

.method public abstract aA()Ljava/lang/String;
.end method

.method public final aC()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lac;->w()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lvss;->d:Landroid/widget/TextView;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lvss;->f:Landroid/view/View;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Lvss;->ai:Landroid/view/View;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iget-object v0, p0, Lvss;->aj:Landroid/view/View;

    .line 20
    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    iget-object p0, p0, Lvss;->ak:Lcom/google/android/libraries/surveys/internal/view/ScrollViewWithSizeCallback;

    .line 24
    .line 25
    if-eqz p0, :cond_0

    .line 26
    .line 27
    const/4 p0, 0x1

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const/4 p0, 0x0

    .line 30
    :goto_0
    return p0
.end method

.method public final ay(Ljava/lang/String;)V
    .locals 1

    .line 1
    sget-object v0, Lvri;->c:Lswj;

    .line 2
    .line 3
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v0}, Labyd;->b(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-static {v0}, Lvri;->b(Z)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lvss;->aC()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    :cond_0
    invoke-static {p1}, Lbon;->o(Ljava/lang/String;)Landroid/text/Spanned;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    iget-object v0, p0, Lvss;->d:Landroid/widget/TextView;

    .line 26
    .line 27
    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lvss;->d:Landroid/widget/TextView;

    .line 31
    .line 32
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 37
    .line 38
    .line 39
    iget-object p1, p0, Lac;->R:Landroid/view/View;

    .line 40
    .line 41
    if-eqz p1, :cond_1

    .line 42
    .line 43
    iget-object p0, p0, Lvss;->d:Landroid/widget/TextView;

    .line 44
    .line 45
    invoke-virtual {p0}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-static {p1, p0}, Lboz;->s(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 50
    .line 51
    .line 52
    :cond_1
    return-void
.end method

.method public abstract az()Landroid/view/View;
.end method

.method public final f()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lvss;->al:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lvss;->ak:Lcom/google/android/libraries/surveys/internal/view/ScrollViewWithSizeCallback;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lvss;->e:Lvsr;

    .line 10
    .line 11
    invoke-virtual {v0}, Lcom/google/android/libraries/surveys/internal/view/ScrollViewWithSizeCallback;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0, v1}, Landroid/view/ViewTreeObserver;->removeOnScrollChangedListener(Landroid/view/ViewTreeObserver$OnScrollChangedListener;)V

    .line 16
    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-boolean v0, p0, Lvss;->al:Z

    .line 20
    .line 21
    :cond_0
    invoke-super {p0}, Lvrp;->f()V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public h(Landroid/os/Bundle;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lvss;->d:Landroid/widget/TextView;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string v0, "QuestionTextFromHtml"

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p1, v0, p0}, Landroid/os/Bundle;->putCharSequence(Ljava/lang/String;Ljava/lang/CharSequence;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public p()V
    .locals 1

    .line 1
    sget-object v0, Lvri;->c:Lswj;

    .line 2
    .line 3
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v0}, Labyd;->b(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-static {v0}, Lvri;->b(Z)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lvss;->aC()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    :cond_0
    iget-object v0, p0, Lac;->R:Landroid/view/View;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    iget-object p0, p0, Lvss;->d:Landroid/widget/TextView;

    .line 26
    .line 27
    if-eqz p0, :cond_1

    .line 28
    .line 29
    invoke-virtual {p0}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-static {v0, p0}, Lboz;->s(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 34
    .line 35
    .line 36
    :cond_1
    return-void
.end method
