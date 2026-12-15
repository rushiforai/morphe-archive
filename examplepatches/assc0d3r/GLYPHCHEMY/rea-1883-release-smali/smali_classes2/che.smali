.class public final Lche;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/widget/CompoundButton$OnCheckedChangeListener;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroidx/preference/TwoStatePreference;I)V
    .locals 0

    .line 13
    iput p2, p0, Lche;->$cid:I

    iput-object p1, p0, Lche;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Ligk;Ligm;I)V
    .locals 0

    .line 1
    iput p3, p0, Lche;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lche;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lche;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lche;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onCheckedChanged(Landroid/widget/CompoundButton;Z)V
    .locals 3

    .line 1
    iget v0, p0, Lche;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lche;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lcom/google/android/material/chip/Chip;

    .line 11
    .line 12
    iget-object p0, p0, Lcom/google/android/material/chip/Chip;->c:Landroid/widget/CompoundButton$OnCheckedChangeListener;

    .line 13
    .line 14
    if-eqz p0, :cond_3

    .line 15
    .line 16
    invoke-interface {p0, p1, p2}, Landroid/widget/CompoundButton$OnCheckedChangeListener;->onCheckedChanged(Landroid/widget/CompoundButton;Z)V

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :pswitch_0
    const-string v0, "<unused var>"

    .line 21
    .line 22
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Lche;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p0, Lonh;

    .line 28
    .line 29
    iget-object p0, p0, Lonh;->aj:Landroid/widget/EditText;

    .line 30
    .line 31
    if-eqz p0, :cond_3

    .line 32
    .line 33
    invoke-static {p2}, Ljava/lang/String;->valueOf(Z)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    sget-object p2, Landroid/widget/TextView$BufferType;->NORMAL:Landroid/widget/TextView$BufferType;

    .line 38
    .line 39
    invoke-virtual {p0, p1, p2}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;Landroid/widget/TextView$BufferType;)V

    .line 40
    .line 41
    .line 42
    return-void

    .line 43
    :pswitch_1
    sget-object p1, Lrvs;->p:Lrvs;

    .line 44
    .line 45
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    new-array v2, v2, [Ljava/lang/Object;

    .line 50
    .line 51
    aput-object v0, v2, v1

    .line 52
    .line 53
    iget-object p0, p0, Lche;->a:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Lkhe;

    .line 56
    .line 57
    iget-object v0, p0, Lkhe;->d:Lqhw;

    .line 58
    .line 59
    invoke-interface {v0, p1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    iget-object p1, p0, Lkhe;->b:Landroid/content/Context;

    .line 63
    .line 64
    invoke-static {p1, p2}, Lpjh;->bG(Landroid/content/Context;Z)I

    .line 65
    .line 66
    .line 67
    move-result p1

    .line 68
    iput p1, p0, Lkhe;->j:I

    .line 69
    .line 70
    iget-object p2, p0, Lkhe;->i:Lkhh;

    .line 71
    .line 72
    invoke-virtual {p2, p1}, Lkhh;->c(I)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {p0}, Lkhe;->a()V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :pswitch_2
    iget-object p0, p0, Lche;->a:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast p0, Ligm;

    .line 82
    .line 83
    iput-boolean p2, p0, Ligm;->b:Z

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :pswitch_3
    iget-object p0, p0, Lche;->a:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast p0, Libl;

    .line 89
    .line 90
    invoke-virtual {p0}, Libl;->b()V

    .line 91
    .line 92
    .line 93
    iget-object p0, p0, Libl;->h:Lacjv;

    .line 94
    .line 95
    if-eqz p0, :cond_3

    .line 96
    .line 97
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast p0, Liaq;

    .line 100
    .line 101
    invoke-virtual {p0, v1}, Liaq;->t(Z)V

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :pswitch_4
    iget-object p0, p0, Lche;->a:Ljava/lang/Object;

    .line 106
    .line 107
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    move-object v1, p0

    .line 112
    check-cast v1, Landroidx/preference/Preference;

    .line 113
    .line 114
    invoke-virtual {v1, v0}, Landroidx/preference/Preference;->Z(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result v0

    .line 118
    if-nez v0, :cond_0

    .line 119
    .line 120
    xor-int/2addr p2, v2

    .line 121
    invoke-virtual {p1, p2}, Landroid/widget/CompoundButton;->setChecked(Z)V

    .line 122
    .line 123
    .line 124
    goto :goto_0

    .line 125
    :cond_0
    check-cast p0, Landroidx/preference/TwoStatePreference;

    .line 126
    .line 127
    invoke-virtual {p0, p2}, Landroidx/preference/TwoStatePreference;->k(Z)V

    .line 128
    .line 129
    .line 130
    goto :goto_0

    .line 131
    :pswitch_5
    iget-object p0, p0, Lche;->a:Ljava/lang/Object;

    .line 132
    .line 133
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    move-object v1, p0

    .line 138
    check-cast v1, Landroidx/preference/Preference;

    .line 139
    .line 140
    invoke-virtual {v1, v0}, Landroidx/preference/Preference;->Z(Ljava/lang/Object;)Z

    .line 141
    .line 142
    .line 143
    move-result v0

    .line 144
    if-nez v0, :cond_1

    .line 145
    .line 146
    xor-int/2addr p2, v2

    .line 147
    invoke-virtual {p1, p2}, Landroid/widget/CompoundButton;->setChecked(Z)V

    .line 148
    .line 149
    .line 150
    goto :goto_0

    .line 151
    :cond_1
    check-cast p0, Landroidx/preference/TwoStatePreference;

    .line 152
    .line 153
    invoke-virtual {p0, p2}, Landroidx/preference/TwoStatePreference;->k(Z)V

    .line 154
    .line 155
    .line 156
    goto :goto_0

    .line 157
    :pswitch_6
    iget-object p0, p0, Lche;->a:Ljava/lang/Object;

    .line 158
    .line 159
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    move-object v1, p0

    .line 164
    check-cast v1, Landroidx/preference/Preference;

    .line 165
    .line 166
    invoke-virtual {v1, v0}, Landroidx/preference/Preference;->Z(Ljava/lang/Object;)Z

    .line 167
    .line 168
    .line 169
    move-result v0

    .line 170
    if-nez v0, :cond_2

    .line 171
    .line 172
    xor-int/2addr p2, v2

    .line 173
    invoke-virtual {p1, p2}, Landroid/widget/CompoundButton;->setChecked(Z)V

    .line 174
    .line 175
    .line 176
    goto :goto_0

    .line 177
    :cond_2
    check-cast p0, Landroidx/preference/TwoStatePreference;

    .line 178
    .line 179
    invoke-virtual {p0, p2}, Landroidx/preference/TwoStatePreference;->k(Z)V

    .line 180
    .line 181
    .line 182
    :cond_3
    :goto_0
    return-void

    .line 183
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
