.class public final synthetic Lrap;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/content/DialogInterface$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lndy;


# direct methods
.method public synthetic constructor <init>(Lndy;I)V
    .locals 0

    .line 1
    iput p2, p0, Lrap;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrap;->a:Lndy;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/content/DialogInterface;I)V
    .locals 3

    .line 1
    iget v0, p0, Lrap;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    const/4 p2, 0x1

    .line 6
    if-eq v0, p2, :cond_4

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_2

    .line 10
    .line 11
    const/4 p1, 0x3

    .line 12
    const/4 v2, 0x0

    .line 13
    if-eq v0, p1, :cond_1

    .line 14
    .line 15
    const/4 p1, 0x4

    .line 16
    if-eq v0, p1, :cond_0

    .line 17
    .line 18
    iget-object p0, p0, Lrap;->a:Lndy;

    .line 19
    .line 20
    check-cast p0, Lree;

    .line 21
    .line 22
    iget-object p0, p0, Lree;->a:Ltdz;

    .line 23
    .line 24
    invoke-virtual {p0}, Ltdz;->b()V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :cond_0
    sget-object v0, Lrec;->a:Lrec;

    .line 29
    .line 30
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    new-array v1, v1, [Ljava/lang/Object;

    .line 35
    .line 36
    aput-object p1, v1, v2

    .line 37
    .line 38
    iget-object p0, p0, Lrap;->a:Lndy;

    .line 39
    .line 40
    check-cast p0, Lred;

    .line 41
    .line 42
    iget-object p0, p0, Lred;->a:Ltdz;

    .line 43
    .line 44
    iget-object p1, p0, Ltdz;->c:Ljava/lang/Object;

    .line 45
    .line 46
    aput-object p1, v1, p2

    .line 47
    .line 48
    iget-object p1, p0, Ltdz;->f:Ljava/lang/Object;

    .line 49
    .line 50
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iget-object p0, p0, Ltdz;->b:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Landroid/content/Context;

    .line 56
    .line 57
    const-string p1, "com.google.android.inputmethod.latin.RATE_US"

    .line 58
    .line 59
    invoke-static {p0, v2, p1}, Lkwf;->x(Landroid/content/Context;ZLjava/lang/String;)Llsl;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    invoke-static {p0, p1}, Lkwf;->z(Landroid/content/Context;Llsl;)V

    .line 64
    .line 65
    .line 66
    return-void

    .line 67
    :cond_1
    sget-object p1, Lrec;->a:Lrec;

    .line 68
    .line 69
    const/4 v0, 0x5

    .line 70
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    new-array v1, v1, [Ljava/lang/Object;

    .line 75
    .line 76
    aput-object v0, v1, v2

    .line 77
    .line 78
    iget-object p0, p0, Lrap;->a:Lndy;

    .line 79
    .line 80
    check-cast p0, Lred;

    .line 81
    .line 82
    iget-object p0, p0, Lred;->a:Ltdz;

    .line 83
    .line 84
    iget-object v0, p0, Ltdz;->c:Ljava/lang/Object;

    .line 85
    .line 86
    aput-object v0, v1, p2

    .line 87
    .line 88
    iget-object p2, p0, Ltdz;->f:Ljava/lang/Object;

    .line 89
    .line 90
    invoke-interface {p2, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    sget-object p1, Lnds;->a:Lndt;

    .line 94
    .line 95
    iget-object p2, p0, Ltdz;->e:Ljava/lang/Object;

    .line 96
    .line 97
    check-cast p2, Lndy;

    .line 98
    .line 99
    iget-object p2, p2, Lndy;->f:Ljava/lang/String;

    .line 100
    .line 101
    iget-object p0, p0, Ltdz;->b:Ljava/lang/Object;

    .line 102
    .line 103
    check-cast p0, Landroid/content/Context;

    .line 104
    .line 105
    invoke-interface {p1, p0, p2}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_2
    iget-object p0, p0, Lrap;->a:Lndy;

    .line 110
    .line 111
    check-cast p0, Lras;

    .line 112
    .line 113
    iget-object p2, p0, Lras;->a:Ljava/util/Set;

    .line 114
    .line 115
    iget-object p0, p0, Lras;->b:Lcom/google/android/libraries/inputmethod/preferencewidgets/list/MultiSelectListPreference;

    .line 116
    .line 117
    invoke-virtual {p0, p2}, Landroidx/preference/Preference;->Z(Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    move-result v0

    .line 121
    if-eqz v0, :cond_3

    .line 122
    .line 123
    new-instance v0, Ljava/util/HashSet;

    .line 124
    .line 125
    invoke-direct {v0, p2}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {p0, v0}, Landroidx/preference/MultiSelectListPreference;->k(Ljava/util/Set;)V

    .line 129
    .line 130
    .line 131
    :cond_3
    invoke-interface {p1}, Landroid/content/DialogInterface;->dismiss()V

    .line 132
    .line 133
    .line 134
    goto :goto_0

    .line 135
    :cond_4
    iget-object p0, p0, Lrap;->a:Lndy;

    .line 136
    .line 137
    check-cast p0, Lqvq;

    .line 138
    .line 139
    iget-object p0, p0, Lqvq;->a:Lcom/google/android/libraries/inputmethod/pksimulator/settings/PkSimulatorToggleActivity;

    .line 140
    .line 141
    invoke-static {p0, p2}, Lpyw;->d(Landroid/content/Context;Z)Z

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    if-nez p0, :cond_7

    .line 146
    .line 147
    sget-object p0, Lcom/google/android/libraries/inputmethod/pksimulator/settings/PkSimulatorToggleActivity;->o:Lxhg;

    .line 148
    .line 149
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    check-cast p0, Lxhd;

    .line 154
    .line 155
    const/16 p1, 0x35

    .line 156
    .line 157
    const-string p2, "PkSimulatorToggleActivity.java"

    .line 158
    .line 159
    const-string v0, "com/google/android/libraries/inputmethod/pksimulator/settings/PkSimulatorToggleActivity$1"

    .line 160
    .line 161
    const-string v1, "onPrepare"

    .line 162
    .line 163
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    check-cast p0, Lxhd;

    .line 168
    .line 169
    const-string p1, "Activation page is not shown."

    .line 170
    .line 171
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 172
    .line 173
    .line 174
    goto :goto_0

    .line 175
    :cond_5
    if-ltz p2, :cond_6

    .line 176
    .line 177
    iget-object p0, p0, Lrap;->a:Lndy;

    .line 178
    .line 179
    check-cast p0, Lraq;

    .line 180
    .line 181
    iget v0, p0, Lraq;->a:I

    .line 182
    .line 183
    if-eq p2, v0, :cond_6

    .line 184
    .line 185
    iget-object p0, p0, Lraq;->b:Lcom/google/android/libraries/inputmethod/preferencewidgets/list/ListPreference;

    .line 186
    .line 187
    iget-object v0, p0, Landroidx/preference/ListPreference;->h:[Ljava/lang/CharSequence;

    .line 188
    .line 189
    aget-object p2, v0, p2

    .line 190
    .line 191
    invoke-interface {p2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object p2

    .line 195
    invoke-virtual {p0, p2}, Landroidx/preference/Preference;->Z(Ljava/lang/Object;)Z

    .line 196
    .line 197
    .line 198
    move-result v0

    .line 199
    if-eqz v0, :cond_6

    .line 200
    .line 201
    invoke-virtual {p0, p2}, Landroidx/preference/ListPreference;->o(Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    :cond_6
    invoke-interface {p1}, Landroid/content/DialogInterface;->dismiss()V

    .line 205
    .line 206
    .line 207
    :cond_7
    :goto_0
    return-void
.end method
