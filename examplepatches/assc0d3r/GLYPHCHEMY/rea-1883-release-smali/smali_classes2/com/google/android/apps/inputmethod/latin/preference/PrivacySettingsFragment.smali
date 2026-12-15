.class public final Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;
.super Lcom/google/android/apps/inputmethod/latin/preference/dictionary/AbstractDictionarySettingsFragment;
.source "PG"


# static fields
.field private static final ak:Lxhg;


# instance fields
.field private al:Lqpd;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;->ak:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/preference/dictionary/AbstractDictionarySettingsFragment;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final aD()I
    .locals 0

    .line 1
    const p0, 0x7f170ee9

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final aF(Z)V
    .locals 1

    .line 1
    const v0, 0x7f140978

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aX(I)Landroidx/preference/Preference;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Landroidx/preference/TwoStatePreference;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Landroidx/preference/Preference;->L(Z)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final aa()V
    .locals 1

    .line 1
    invoke-super {p0}, Lcom/google/android/apps/inputmethod/latin/preference/dictionary/AbstractDictionarySettingsFragment;->aa()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;->al:Lqpd;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {v0}, Lqpd;->g()V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;->al:Lqpd;

    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final ab()V
    .locals 6

    .line 1
    invoke-super {p0}, Lcom/google/android/apps/inputmethod/latin/preference/dictionary/AbstractDictionarySettingsFragment;->ab()V

    .line 2
    .line 3
    .line 4
    const v0, 0x7f140978

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aX(I)Landroidx/preference/Preference;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lcom/google/android/libraries/inputmethod/preferencewidgets/LinkableSwitchPreference;

    .line 12
    .line 13
    if-eqz v0, :cond_4

    .line 14
    .line 15
    invoke-virtual {p0}, Lac;->D()Laf;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    sget-object p0, Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;->ak:Lxhg;

    .line 22
    .line 23
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const/16 v0, 0x45

    .line 30
    .line 31
    const-string v1, "PrivacySettingsFragment.java"

    .line 32
    .line 33
    const-string v2, "com/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment"

    .line 34
    .line 35
    const-string v3, "setupVoiceDonationPref"

    .line 36
    .line 37
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    check-cast p0, Lxhd;

    .line 42
    .line 43
    const-string v0, "No activity associated with fragment."

    .line 44
    .line 45
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    invoke-static {v1}, Lkrd;->f(Landroid/content/Context;)V

    .line 50
    .line 51
    .line 52
    new-instance v2, Lfco;

    .line 53
    .line 54
    const/4 v3, 0x2

    .line 55
    invoke-direct {v2, v1, v3}, Lfco;-><init>(Ljava/lang/Object;I)V

    .line 56
    .line 57
    .line 58
    iput-object v2, v0, Landroidx/preference/Preference;->n:Lcgi;

    .line 59
    .line 60
    sget-object v1, Lnbr;->a:Lqpc;

    .line 61
    .line 62
    invoke-static {v1}, Lqpg;->f(Lqpc;)Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    const/4 v3, 0x0

    .line 67
    if-nez v2, :cond_1

    .line 68
    .line 69
    invoke-virtual {v0, v3}, Landroidx/preference/Preference;->L(Z)V

    .line 70
    .line 71
    .line 72
    :cond_1
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    const v4, 0x7f140cc5

    .line 77
    .line 78
    .line 79
    invoke-virtual {v2, v4}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    .line 80
    .line 81
    .line 82
    move-result-object v4

    .line 83
    const/4 v5, 0x0

    .line 84
    invoke-static {v2, v4, v3, v5}, Lslt;->h(Landroid/content/Context;Ljava/lang/CharSequence;ZLjava/lang/Runnable;)Ljava/lang/CharSequence;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/preferencewidgets/LinkableSwitchPreference;->an(Ljava/lang/CharSequence;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    invoke-static {v2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    const v4, 0x7f140979

    .line 100
    .line 101
    .line 102
    invoke-virtual {v2, v4, v3}, Lcgm;->x(IZ)Z

    .line 103
    .line 104
    .line 105
    move-result v2

    .line 106
    if-nez v2, :cond_2

    .line 107
    .line 108
    iput-boolean v3, v0, Landroidx/preference/Preference;->w:Z

    .line 109
    .line 110
    invoke-virtual {v0, v3}, Landroidx/preference/TwoStatePreference;->k(Z)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v0, v3}, Landroidx/preference/Preference;->L(Z)V

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_2
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;->al:Lqpd;

    .line 118
    .line 119
    if-nez v0, :cond_3

    .line 120
    .line 121
    new-instance v0, Ldsw;

    .line 122
    .line 123
    const/16 v2, 0x14

    .line 124
    .line 125
    invoke-direct {v0, p0, v2}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 126
    .line 127
    .line 128
    new-instance v2, Lfcw;

    .line 129
    .line 130
    const/4 v3, 0x1

    .line 131
    invoke-direct {v2, p0, v3}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 132
    .line 133
    .line 134
    invoke-static {v0, v2, v1}, Lqpg;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;Lqpc;)Lqpd;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;->al:Lqpd;

    .line 139
    .line 140
    :cond_3
    sget-object p0, Lnqi;->b:Lnqi;

    .line 141
    .line 142
    invoke-virtual {v0, p0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 143
    .line 144
    .line 145
    :cond_4
    :goto_0
    return-void
.end method
