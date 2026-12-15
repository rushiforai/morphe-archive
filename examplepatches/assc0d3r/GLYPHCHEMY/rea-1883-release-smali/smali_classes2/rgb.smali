.class public final Lrgb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrft;
.implements Lrfr;
.implements Lcgi;


# static fields
.field public static final synthetic a:I

.field private static final b:Lxaf;

.field private static final c:Lxaf;

.field private static final d:Lxaf;

.field private static final e:Lxaf;

.field private static final f:Lxaf;


# instance fields
.field private final g:Ljava/util/concurrent/Executor;

.field private h:Lrfs;


# direct methods
.method static constructor <clinit>()V
    .locals 9

    .line 1
    const-string v0, "hide_if_preference_is_false"

    .line 2
    .line 3
    const-string v1, "hide_if_preference_is_true"

    .line 4
    .line 5
    const-string v2, "disable_if_preference_is_false"

    .line 6
    .line 7
    const-string v3, "disable_if_preference_is_true"

    .line 8
    .line 9
    invoke-static {v0, v1, v2, v3}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 10
    .line 11
    .line 12
    move-result-object v4

    .line 13
    sput-object v4, Lrgb;->b:Lxaf;

    .line 14
    .line 15
    const-string v4, "hide_if_flag_is_false"

    .line 16
    .line 17
    const-string v5, "hide_if_flag_is_true"

    .line 18
    .line 19
    const-string v6, "disable_if_flag_is_false"

    .line 20
    .line 21
    const-string v7, "disable_if_flag_is_true"

    .line 22
    .line 23
    invoke-static {v4, v5, v6, v7}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 24
    .line 25
    .line 26
    move-result-object v8

    .line 27
    sput-object v8, Lrgb;->c:Lxaf;

    .line 28
    .line 29
    invoke-static {v4, v5, v0, v1}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sput-object v0, Lrgb;->d:Lxaf;

    .line 34
    .line 35
    invoke-static {v6, v7, v2, v3}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Lrgb;->e:Lxaf;

    .line 40
    .line 41
    invoke-static {v5, v1, v7, v3}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    sput-object v0, Lrgb;->f:Lxaf;

    .line 46
    .line 47
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    sget-object v0, Lnqi;->b:Lnqi;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object v0, p0, Lrgb;->g:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    return-void
.end method

.method private final f(Landroidx/preference/Preference;)V
    .locals 4

    .line 1
    iget-object v0, p1, Landroidx/preference/Preference;->u:Landroid/os/Bundle;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    sget-object v2, Lrgb;->b:Lxaf;

    .line 10
    .line 11
    invoke-static {v1, v2}, Lxku;->m(Ljava/util/Set;Ljava/util/Set;)Lxeu;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    new-instance v2, Lmon;

    .line 20
    .line 21
    const/16 v3, 0x13

    .line 22
    .line 23
    invoke-direct {v2, v0, v3}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 24
    .line 25
    .line 26
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    new-instance v1, Lpwx;

    .line 31
    .line 32
    const/16 v2, 0x9

    .line 33
    .line 34
    invoke-direct {v1, v2}, Lpwx;-><init>(I)V

    .line 35
    .line 36
    .line 37
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    new-instance v1, Lrve;

    .line 42
    .line 43
    const/4 v2, 0x1

    .line 44
    const/4 v3, 0x0

    .line 45
    invoke-direct {v1, p0, p1, v2, v3}, Lrve;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 46
    .line 47
    .line 48
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 49
    .line 50
    .line 51
    :cond_0
    return-void
.end method

.method private static g(Landroidx/preference/Preference;Landroid/os/Bundle;ZLxaf;)Z
    .locals 6

    .line 1
    invoke-virtual {p3}, Lxaf;->k()Lxfo;

    .line 2
    .line 3
    .line 4
    move-result-object p3

    .line 5
    :goto_0
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x0

    .line 10
    const/4 v2, 0x1

    .line 11
    if-eqz v0, :cond_4

    .line 12
    .line 13
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    if-nez v4, :cond_3

    .line 28
    .line 29
    sget-object v4, Lrgb;->f:Lxaf;

    .line 30
    .line 31
    invoke-virtual {v4, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v4

    .line 35
    sget-object v5, Lrgb;->c:Lxaf;

    .line 36
    .line 37
    invoke-virtual {v5, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v5

    .line 41
    if-eqz v5, :cond_1

    .line 42
    .line 43
    const-string v0, "$true"

    .line 44
    .line 45
    invoke-static {v3, v0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-nez v0, :cond_0

    .line 50
    .line 51
    const-string v0, "$false"

    .line 52
    .line 53
    invoke-static {v3, v0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    if-nez v0, :cond_0

    .line 58
    .line 59
    const-string v0, "="

    .line 60
    .line 61
    invoke-virtual {v3, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-nez v0, :cond_0

    .line 66
    .line 67
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 68
    .line 69
    const-string p1, "Value: "

    .line 70
    .line 71
    const-string p2, " is invalid. The value must be declared in format: flag=true|false"

    .line 72
    .line 73
    invoke-static {v3, p1, p2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    throw p0

    .line 81
    :cond_0
    invoke-static {v3}, Lomk;->n(Ljava/lang/String;)Lomh;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    check-cast v0, Ljava/lang/Boolean;

    .line 90
    .line 91
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 92
    .line 93
    .line 94
    move-result v0

    .line 95
    if-ne v0, v4, :cond_3

    .line 96
    .line 97
    goto :goto_1

    .line 98
    :cond_1
    sget-object v5, Lrgb;->b:Lxaf;

    .line 99
    .line 100
    invoke-virtual {v5, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    if-eqz v0, :cond_3

    .line 105
    .line 106
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 107
    .line 108
    .line 109
    move-result v0

    .line 110
    if-nez v0, :cond_3

    .line 111
    .line 112
    iget-object v0, p0, Landroidx/preference/Preference;->k:Lcgx;

    .line 113
    .line 114
    invoke-virtual {v0, v3}, Lcgx;->d(Ljava/lang/CharSequence;)Landroidx/preference/Preference;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    if-eqz v0, :cond_3

    .line 119
    .line 120
    instance-of v5, v0, Landroidx/preference/TwoStatePreference;

    .line 121
    .line 122
    if-eqz v5, :cond_2

    .line 123
    .line 124
    check-cast v0, Landroidx/preference/TwoStatePreference;

    .line 125
    .line 126
    invoke-virtual {v0}, Landroidx/preference/TwoStatePreference;->am()Z

    .line 127
    .line 128
    .line 129
    move-result v0

    .line 130
    if-ne v0, v4, :cond_3

    .line 131
    .line 132
    :goto_1
    move p0, v2

    .line 133
    goto :goto_2

    .line 134
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 135
    .line 136
    const-string p1, "Preference "

    .line 137
    .line 138
    const-string p2, " is not a subclass of TwoStatePreference, cannot get boolean value."

    .line 139
    .line 140
    invoke-static {v3, p1, p2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    throw p0

    .line 148
    :cond_3
    goto/16 :goto_0

    .line 149
    .line 150
    :cond_4
    move p0, v1

    .line 151
    :goto_2
    if-ne p0, p2, :cond_5

    .line 152
    .line 153
    move v1, v2

    .line 154
    :cond_5
    return v1
.end method

.method private static final h(Landroidx/preference/Preference;)V
    .locals 3

    .line 1
    iget-object v0, p0, Landroidx/preference/Preference;->u:Landroid/os/Bundle;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean v1, p0, Landroidx/preference/Preference;->z:Z

    .line 6
    .line 7
    sget-object v2, Lrgb;->d:Lxaf;

    .line 8
    .line 9
    invoke-static {p0, v0, v1, v2}, Lrgb;->g(Landroidx/preference/Preference;Landroid/os/Bundle;ZLxaf;)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    xor-int/lit8 v1, v1, 0x1

    .line 16
    .line 17
    invoke-virtual {p0, v1}, Landroidx/preference/Preference;->W(Z)V

    .line 18
    .line 19
    .line 20
    :cond_0
    invoke-virtual {p0}, Landroidx/preference/Preference;->ac()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    sget-object v2, Lrgb;->e:Lxaf;

    .line 25
    .line 26
    invoke-static {p0, v0, v1, v2}, Lrgb;->g(Landroidx/preference/Preference;Landroid/os/Bundle;ZLxaf;)Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-eqz v0, :cond_1

    .line 31
    .line 32
    xor-int/lit8 v1, v1, 0x1

    .line 33
    .line 34
    invoke-virtual {p0, v1}, Landroidx/preference/Preference;->L(Z)V

    .line 35
    .line 36
    .line 37
    :cond_1
    return-void
.end method


# virtual methods
.method public final synthetic a(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Landroid/content/Context;Lrfs;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lrgb;->h:Lrfs;

    .line 2
    .line 3
    invoke-virtual {p2, p0}, Lrfs;->f(Lrfr;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic c(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final d(Landroidx/preference/PreferenceGroup;Landroidx/preference/Preference;)V
    .locals 0

    .line 1
    invoke-static {p2}, Lrgb;->h(Landroidx/preference/Preference;)V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0, p2}, Lrgb;->f(Landroidx/preference/Preference;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final e(Landroidx/preference/PreferenceGroup;Landroidx/preference/PreferenceGroup;)V
    .locals 0

    .line 1
    invoke-static {p2}, Lrgb;->h(Landroidx/preference/Preference;)V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0, p2}, Lrgb;->f(Landroidx/preference/Preference;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final i(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    iget-object p1, p0, Lrgb;->h:Lrfs;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lrgb;->g:Ljava/util/concurrent/Executor;

    .line 6
    .line 7
    new-instance v1, Lqqo;

    .line 8
    .line 9
    const/16 v2, 0xa

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    invoke-direct {v1, p0, p1, v2, v3}, Lqqo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 13
    .line 14
    .line 15
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    const/4 p0, 0x1

    .line 19
    return p0
.end method
