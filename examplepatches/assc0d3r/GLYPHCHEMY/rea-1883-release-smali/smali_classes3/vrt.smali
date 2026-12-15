.class final Lvrt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/widget/CompoundButton$OnCheckedChangeListener;


# instance fields
.field final synthetic a:Lvrv;

.field private final b:I


# direct methods
.method public constructor <init>(Lvrv;I)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvrt;->a:Lvrv;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput p2, p0, Lvrt;->b:I

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final onCheckedChanged(Landroid/widget/CompoundButton;Z)V
    .locals 4

    .line 1
    invoke-virtual {p1}, Landroid/widget/CompoundButton;->getTag()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "NoneOfTheAbove"

    .line 6
    .line 7
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v2, 0x0

    .line 12
    if-eqz v0, :cond_2

    .line 13
    .line 14
    iget-object p1, p0, Lvrt;->a:Lvrv;

    .line 15
    .line 16
    iget v0, p0, Lvrt;->b:I

    .line 17
    .line 18
    iget-object v3, p1, Lvrv;->a:[Z

    .line 19
    .line 20
    aput-boolean p2, v3, v0

    .line 21
    .line 22
    if-eqz p2, :cond_6

    .line 23
    .line 24
    invoke-virtual {p1}, Lvrv;->getChildCount()I

    .line 25
    .line 26
    .line 27
    move-result p2

    .line 28
    iget-object v0, p1, Lvrv;->a:[Z

    .line 29
    .line 30
    array-length v0, v0

    .line 31
    add-int/lit8 v0, v0, 0x1

    .line 32
    .line 33
    if-eq p2, v0, :cond_0

    .line 34
    .line 35
    const-string p2, "SurveyMultipleSelectView"

    .line 36
    .line 37
    const-string v0, "Number of children (checkboxes) contained in the answers container was not equal to the number of possible responses including \"None of the Above\". Note this is not expected to happen in prod."

    .line 38
    .line 39
    invoke-static {p2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 40
    .line 41
    .line 42
    :cond_0
    move p2, v2

    .line 43
    :goto_0
    invoke-virtual {p1}, Lvrv;->getChildCount()I

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    if-ge p2, v0, :cond_6

    .line 48
    .line 49
    invoke-virtual {p1, p2}, Lvrv;->getChildAt(I)Landroid/view/View;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    const v3, 0x7f0b293a

    .line 54
    .line 55
    .line 56
    invoke-virtual {v0, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    check-cast v0, Landroid/widget/CheckBox;

    .line 61
    .line 62
    invoke-virtual {v0}, Landroid/widget/CheckBox;->getTag()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    invoke-static {v3, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result v3

    .line 70
    if-nez v3, :cond_1

    .line 71
    .line 72
    invoke-virtual {v0, v2}, Landroid/widget/CheckBox;->setChecked(Z)V

    .line 73
    .line 74
    .line 75
    :cond_1
    add-int/lit8 p2, p2, 0x1

    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_2
    invoke-virtual {p1}, Landroid/widget/CompoundButton;->getTag()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    const-string v0, "OtherPleaseSpecify"

    .line 83
    .line 84
    invoke-static {p1, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    move-result p1

    .line 88
    iget-object v0, p0, Lvrt;->a:Lvrv;

    .line 89
    .line 90
    if-eqz p1, :cond_5

    .line 91
    .line 92
    iget p1, p0, Lvrt;->b:I

    .line 93
    .line 94
    iget-object v3, v0, Lvrv;->a:[Z

    .line 95
    .line 96
    aput-boolean p2, v3, p1

    .line 97
    .line 98
    if-eqz p2, :cond_6

    .line 99
    .line 100
    invoke-virtual {v0, v1}, Lvrv;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    check-cast p1, Landroid/widget/CheckBox;

    .line 105
    .line 106
    if-eqz p1, :cond_3

    .line 107
    .line 108
    invoke-virtual {p1, v2}, Landroid/widget/CheckBox;->setChecked(Z)V

    .line 109
    .line 110
    .line 111
    :cond_3
    :goto_1
    invoke-virtual {v0}, Lvrv;->getChildCount()I

    .line 112
    .line 113
    .line 114
    move-result p1

    .line 115
    if-ge v2, p1, :cond_6

    .line 116
    .line 117
    invoke-virtual {v0, v2}, Lvrv;->getChildAt(I)Landroid/view/View;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    const p2, 0x7f0b293e

    .line 122
    .line 123
    .line 124
    invoke-virtual {p1, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    check-cast p1, Landroid/widget/EditText;

    .line 129
    .line 130
    if-eqz p1, :cond_4

    .line 131
    .line 132
    invoke-virtual {p1}, Landroid/widget/EditText;->requestFocus()Z

    .line 133
    .line 134
    .line 135
    goto :goto_2

    .line 136
    :cond_4
    add-int/lit8 v2, v2, 0x1

    .line 137
    .line 138
    goto :goto_1

    .line 139
    :cond_5
    iget p1, p0, Lvrt;->b:I

    .line 140
    .line 141
    iget-object v3, v0, Lvrv;->a:[Z

    .line 142
    .line 143
    aput-boolean p2, v3, p1

    .line 144
    .line 145
    if-eqz p2, :cond_6

    .line 146
    .line 147
    invoke-virtual {v0, v1}, Lvrv;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;

    .line 148
    .line 149
    .line 150
    move-result-object p1

    .line 151
    check-cast p1, Landroid/widget/CheckBox;

    .line 152
    .line 153
    if-eqz p1, :cond_6

    .line 154
    .line 155
    invoke-virtual {p1, v2}, Landroid/widget/CheckBox;->setChecked(Z)V

    .line 156
    .line 157
    .line 158
    :cond_6
    :goto_2
    iget-object p0, p0, Lvrt;->a:Lvrv;

    .line 159
    .line 160
    iget-object p1, p0, Lvrv;->c:Lvru;

    .line 161
    .line 162
    new-instance p2, Lylb;

    .line 163
    .line 164
    iget-object v0, p0, Lvrv;->b:Ljava/lang/String;

    .line 165
    .line 166
    iget-object p0, p0, Lvrv;->a:[Z

    .line 167
    .line 168
    invoke-direct {p2, v0, p0}, Lylb;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 169
    .line 170
    .line 171
    invoke-interface {p1, p2}, Lvru;->a(Lylb;)V

    .line 172
    .line 173
    .line 174
    return-void
.end method
