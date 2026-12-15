.class public final synthetic Lfda;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcgj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Landroidx/preference/Preference;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Landroidx/preference/TwoStatePreference;Landroidx/preference/TwoStatePreference;I)V
    .locals 0

    .line 1
    iput p3, p0, Lfda;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfda;->a:Landroidx/preference/Preference;

    .line 7
    .line 8
    iput-object p2, p0, Lfda;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Lcgv;Landroidx/preference/PreferenceGroup;I)V
    .locals 0

    .line 11
    iput p3, p0, Lfda;->$cid:I

    iput-object p2, p0, Lfda;->a:Landroidx/preference/Preference;

    iput-object p1, p0, Lfda;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Lihf;Landroidx/preference/SwitchPreferenceCompat;I)V
    .locals 0

    .line 12
    iput p3, p0, Lfda;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfda;->b:Ljava/lang/Object;

    iput-object p2, p0, Lfda;->a:Landroidx/preference/Preference;

    return-void
.end method


# virtual methods
.method public final b(Landroidx/preference/Preference;)Z
    .locals 6

    .line 1
    iget v0, p0, Lfda;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    if-eq v0, v2, :cond_1

    .line 8
    .line 9
    iget-object p1, p0, Lfda;->b:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p1, Lihf;

    .line 12
    .line 13
    iput-boolean v2, p1, Lihf;->g:Z

    .line 14
    .line 15
    iget-object p1, p1, Lihf;->b:Landroidx/preference/PreferenceGroup;

    .line 16
    .line 17
    iget-object p0, p0, Lfda;->a:Landroidx/preference/Preference;

    .line 18
    .line 19
    move-object v0, p0

    .line 20
    check-cast v0, Landroidx/preference/TwoStatePreference;

    .line 21
    .line 22
    iget-boolean v0, v0, Landroidx/preference/TwoStatePreference;->a:Z

    .line 23
    .line 24
    invoke-virtual {p1}, Landroidx/preference/PreferenceGroup;->k()I

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    move v4, v2

    .line 29
    :goto_0
    if-ge v4, v3, :cond_0

    .line 30
    .line 31
    invoke-virtual {p1, v4}, Landroidx/preference/PreferenceGroup;->o(I)Landroidx/preference/Preference;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    invoke-virtual {v5, v0}, Landroidx/preference/Preference;->W(Z)V

    .line 36
    .line 37
    .line 38
    add-int/lit8 v4, v4, 0x1

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    check-cast p0, Landroidx/preference/SwitchPreferenceCompat;

    .line 42
    .line 43
    invoke-static {p0}, Lihf;->b(Landroidx/preference/SwitchPreferenceCompat;)V

    .line 44
    .line 45
    .line 46
    invoke-static {}, Lqht;->b()Lqhw;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    sget-object p1, Lpxx;->a:Lpxx;

    .line 51
    .line 52
    const/16 v0, 0x8

    .line 53
    .line 54
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    new-array v3, v2, [Ljava/lang/Object;

    .line 59
    .line 60
    aput-object v0, v3, v1

    .line 61
    .line 62
    invoke-interface {p0, p1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_1
    iget-object v0, p0, Lfda;->a:Landroidx/preference/Preference;

    .line 67
    .line 68
    check-cast v0, Landroidx/preference/PreferenceGroup;

    .line 69
    .line 70
    const v1, 0x7fffffff

    .line 71
    .line 72
    .line 73
    invoke-virtual {v0, v1}, Landroidx/preference/PreferenceGroup;->al(I)V

    .line 74
    .line 75
    .line 76
    iget-object p0, p0, Lfda;->b:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast p0, Lcgv;

    .line 79
    .line 80
    invoke-virtual {p0, p1}, Lcgv;->A(Landroidx/preference/Preference;)V

    .line 81
    .line 82
    .line 83
    goto :goto_1

    .line 84
    :cond_2
    iget-object v0, p0, Lfda;->a:Landroidx/preference/Preference;

    .line 85
    .line 86
    check-cast v0, Landroidx/preference/TwoStatePreference;

    .line 87
    .line 88
    invoke-virtual {v0}, Landroidx/preference/TwoStatePreference;->am()Z

    .line 89
    .line 90
    .line 91
    move-result v3

    .line 92
    if-nez v3, :cond_4

    .line 93
    .line 94
    iget-object p0, p0, Lfda;->b:Ljava/lang/Object;

    .line 95
    .line 96
    move-object v3, p0

    .line 97
    check-cast v3, Landroidx/preference/TwoStatePreference;

    .line 98
    .line 99
    invoke-virtual {v3}, Landroidx/preference/TwoStatePreference;->am()Z

    .line 100
    .line 101
    .line 102
    move-result v4

    .line 103
    if-eqz v4, :cond_4

    .line 104
    .line 105
    if-ne p1, p0, :cond_3

    .line 106
    .line 107
    invoke-virtual {v0, v2}, Landroidx/preference/TwoStatePreference;->k(Z)V

    .line 108
    .line 109
    .line 110
    goto :goto_1

    .line 111
    :cond_3
    invoke-virtual {v3, v1}, Landroidx/preference/TwoStatePreference;->k(Z)V

    .line 112
    .line 113
    .line 114
    :cond_4
    :goto_1
    return v2
.end method
