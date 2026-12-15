.class public Lcom/android/settingslib/widget/SelectorWithWidgetPreference;
.super Landroidx/preference/CheckBoxPreference;
.source "PG"


# instance fields
.field private J:I

.field public c:Ldsq;

.field private d:Landroid/view/View;

.field private e:I

.field private f:Landroid/view/View;

.field private g:Landroid/view/View;

.field private h:Z

.field private i:Landroid/view/View$OnClickListener;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x0

    .line 17
    invoke-direct {p0, p1, v0}, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    .line 1
    invoke-direct {p0, p1, p2}, Landroidx/preference/CheckBoxPreference;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->c:Ldsq;

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    iput v0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->e:I

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-boolean v0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->h:Z

    .line 12
    .line 13
    invoke-direct {p0, p1, p2, v0}, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->ao(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 1

    .line 18
    invoke-direct {p0, p1, p2, p3}, Landroidx/preference/CheckBoxPreference;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    const/4 v0, 0x0

    iput-object v0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->c:Ldsq;

    const/4 v0, -0x1

    iput v0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->e:I

    const/4 v0, 0x0

    iput-boolean v0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->h:Z

    .line 19
    invoke-direct {p0, p1, p2, p3}, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->ao(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Z)V
    .locals 2

    const/4 v0, 0x0

    .line 20
    invoke-direct {p0, p1, v0}, Landroidx/preference/CheckBoxPreference;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    iput-object v0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->c:Ldsq;

    const/4 v1, -0x1

    iput v1, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->e:I

    iput-boolean p2, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->h:Z

    const/4 p2, 0x0

    .line 21
    invoke-direct {p0, p1, v0, p2}, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->ao(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method private final ao(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iget-boolean v1, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->h:Z

    .line 3
    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    const v0, 0x7f0e06d0

    .line 7
    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const v0, 0x7f0e06cf

    .line 11
    .line 12
    .line 13
    :goto_0
    iput v0, p0, Landroidx/preference/Preference;->F:I

    .line 14
    .line 15
    const v0, 0x7f0e06cb

    .line 16
    .line 17
    .line 18
    iput v0, p0, Landroidx/preference/Preference;->E:I

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->O(Z)V

    .line 22
    .line 23
    .line 24
    sget-object v1, Ldtd;->a:[I

    .line 25
    .line 26
    invoke-virtual {p1, p2, v1, p3, v0}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    const/4 p3, 0x2

    .line 31
    invoke-virtual {p2, v0, p3}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 32
    .line 33
    .line 34
    move-result p3

    .line 35
    iput p3, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->J:I

    .line 36
    .line 37
    invoke-virtual {p2}, Landroid/content/res/TypedArray;->recycle()V

    .line 38
    .line 39
    .line 40
    const p0, 0x7f080741

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1, p0}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 44
    .line 45
    .line 46
    const p0, 0x7f080740

    .line 47
    .line 48
    .line 49
    invoke-virtual {p1, p0}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 50
    .line 51
    .line 52
    return-void
.end method


# virtual methods
.method public final G(Lbqr;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->h:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const-class v0, Landroid/widget/CheckBox;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {p1, v0}, Lbqr;->q(Ljava/lang/CharSequence;)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const-class v0, Landroid/widget/RadioButton;

    .line 16
    .line 17
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-virtual {p1, v0}, Lbqr;->q(Ljava/lang/CharSequence;)V

    .line 22
    .line 23
    .line 24
    :goto_0
    const/4 v0, 0x1

    .line 25
    invoke-virtual {p1, v0}, Lbqr;->o(Z)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Landroidx/preference/TwoStatePreference;->am()Z

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    invoke-virtual {p1, p0}, Lbqr;->p(Z)V

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method public a(Lcha;)V
    .locals 5

    .line 1
    invoke-super {p0, p1}, Landroidx/preference/CheckBoxPreference;->a(Lcha;)V

    .line 2
    .line 3
    .line 4
    const v0, 0x1020001

    .line 5
    .line 6
    .line 7
    invoke-virtual {p1, v0}, Lcha;->F(I)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v1, p1, Lcha;->a:Landroid/view/View;

    .line 14
    .line 15
    invoke-static {v0}, Lboz;->h(Landroid/view/View;)Ljava/lang/CharSequence;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-static {v1, v0}, Lboz;->w(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    const v0, 0x1020016

    .line 23
    .line 24
    .line 25
    invoke-virtual {p1, v0}, Lcha;->F(I)Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Landroid/widget/TextView;

    .line 30
    .line 31
    iget v1, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->J:I

    .line 32
    .line 33
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setMaxLines(I)V

    .line 34
    .line 35
    .line 36
    const v0, 0x7f0b2919

    .line 37
    .line 38
    .line 39
    invoke-virtual {p1, v0}, Lcha;->F(I)Landroid/view/View;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    const/4 v1, 0x0

    .line 44
    const/16 v2, 0x8

    .line 45
    .line 46
    if-eqz v0, :cond_2

    .line 47
    .line 48
    invoke-virtual {p0}, Landroidx/preference/Preference;->m()Ljava/lang/CharSequence;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    const/4 v4, 0x1

    .line 57
    if-eq v4, v3, :cond_1

    .line 58
    .line 59
    move v3, v1

    .line 60
    goto :goto_0

    .line 61
    :cond_1
    move v3, v2

    .line 62
    :goto_0
    invoke-virtual {v0, v3}, Landroid/view/View;->setVisibility(I)V

    .line 63
    .line 64
    .line 65
    const v0, 0x7f0b0115

    .line 66
    .line 67
    .line 68
    invoke-virtual {p1, v0}, Lcha;->F(I)Landroid/view/View;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    iput-object v0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->d:Landroid/view/View;

    .line 73
    .line 74
    if-eqz v0, :cond_2

    .line 75
    .line 76
    iget v3, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->e:I

    .line 77
    .line 78
    const/4 v4, -0x1

    .line 79
    if-eq v3, v4, :cond_2

    .line 80
    .line 81
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 82
    .line 83
    .line 84
    :cond_2
    const v0, 0x7f0b07b9

    .line 85
    .line 86
    .line 87
    invoke-virtual {p1, v0}, Lcha;->F(I)Landroid/view/View;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    iput-object v0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->f:Landroid/view/View;

    .line 92
    .line 93
    iget-object v3, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->i:Landroid/view/View$OnClickListener;

    .line 94
    .line 95
    if-eqz v3, :cond_3

    .line 96
    .line 97
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 98
    .line 99
    .line 100
    const v0, 0x7f0b07bb

    .line 101
    .line 102
    .line 103
    invoke-virtual {p1, v0}, Lcha;->F(I)Landroid/view/View;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    invoke-virtual {v0, v2}, Landroid/view/View;->setVisibility(I)V

    .line 108
    .line 109
    .line 110
    const v3, 0x7f0b07ba

    .line 111
    .line 112
    .line 113
    invoke-virtual {p1, v3}, Lcha;->F(I)Landroid/view/View;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    invoke-virtual {p1, v2}, Landroid/view/View;->setVisibility(I)V

    .line 118
    .line 119
    .line 120
    iput-object v0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->g:Landroid/view/View;

    .line 121
    .line 122
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 123
    .line 124
    .line 125
    iget-object p1, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->g:Landroid/view/View;

    .line 126
    .line 127
    iget-object v0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->i:Landroid/view/View$OnClickListener;

    .line 128
    .line 129
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 130
    .line 131
    .line 132
    iget-object p1, p0, Landroidx/preference/Preference;->j:Landroid/content/Context;

    .line 133
    .line 134
    const v0, 0x7f140ce0

    .line 135
    .line 136
    .line 137
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    iget-object p0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->g:Landroid/view/View;

    .line 142
    .line 143
    invoke-virtual {p0, p1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 144
    .line 145
    .line 146
    goto :goto_1

    .line 147
    :cond_3
    invoke-virtual {v0, v2}, Landroid/view/View;->setVisibility(I)V

    .line 148
    .line 149
    .line 150
    :goto_1
    return-void
.end method

.method public final an(Landroid/view/View$OnClickListener;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->i:Landroid/view/View$OnClickListener;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroidx/preference/Preference;->d()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->c:Ldsq;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Ldsq;->a()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method
