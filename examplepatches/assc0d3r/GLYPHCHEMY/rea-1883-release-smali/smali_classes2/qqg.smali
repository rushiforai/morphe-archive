.class public final Lqqg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrft;
.implements Lrfr;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lqqg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance p1, Ljava/util/WeakHashMap;

    .line 7
    .line 8
    invoke-direct {p1}, Ljava/util/WeakHashMap;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-static {p1}, Ljava/util/Collections;->newSetFromMap(Ljava/util/Map;)Ljava/util/Set;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Lqqg;->a:Ljava/lang/Object;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;I)V
    .locals 0

    .line 18
    iput p2, p0, Lqqg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    move-result-object p1

    iput-object p1, p0, Lqqg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;I[B)V
    .locals 0

    .line 19
    iput p2, p0, Lqqg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    move-result-object p1

    iput-object p1, p0, Lqqg;->a:Ljava/lang/Object;

    return-void
.end method

.method private final f(Landroidx/preference/Preference;)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroidx/preference/Preference;->ab()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lqqg;->a:Ljava/lang/Object;

    .line 8
    .line 9
    iget-object v0, p1, Landroidx/preference/Preference;->r:Ljava/lang/String;

    .line 10
    .line 11
    check-cast p0, Lqzm;

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Lqzm;->aq(Ljava/lang/String;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x0

    .line 20
    invoke-virtual {p1, p0}, Landroidx/preference/Preference;->W(Z)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method private final g(Landroidx/preference/Preference;)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroidx/preference/Preference;->ab()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lqqg;->a:Ljava/lang/Object;

    .line 8
    .line 9
    iget-object v0, p1, Landroidx/preference/Preference;->r:Ljava/lang/String;

    .line 10
    .line 11
    check-cast p0, Lqzm;

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Lqzm;->ao(Ljava/lang/String;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    invoke-static {p1}, Lnrp;->u(Landroidx/preference/Preference;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method


# virtual methods
.method public final synthetic a(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Landroid/content/Context;Lrfs;)V
    .locals 1

    .line 1
    iget p1, p0, Lqqg;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p1, v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p2, p0}, Lrfs;->f(Lrfr;)V

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p2, p0}, Lrfs;->f(Lrfr;)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_1
    invoke-virtual {p2, p0}, Lrfs;->f(Lrfr;)V

    .line 17
    .line 18
    .line 19
    :goto_0
    return-void
.end method

.method public final synthetic c(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final d(Landroidx/preference/PreferenceGroup;Landroidx/preference/Preference;)V
    .locals 2

    .line 1
    iget v0, p0, Lqqg;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    iget-boolean p2, p2, Landroidx/preference/Preference;->z:Z

    .line 9
    .line 10
    if-eqz p2, :cond_2

    .line 11
    .line 12
    :goto_0
    if-eqz p1, :cond_2

    .line 13
    .line 14
    iget-object p2, p0, Lqqg;->a:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-interface {p2, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result p2

    .line 20
    if-eqz p2, :cond_2

    .line 21
    .line 22
    invoke-virtual {p1, v1}, Landroidx/preference/Preference;->W(Z)V

    .line 23
    .line 24
    .line 25
    iget-object p1, p1, Landroidx/preference/Preference;->G:Landroidx/preference/PreferenceGroup;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-direct {p0, p2}, Lqqg;->g(Landroidx/preference/Preference;)V

    .line 29
    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_1
    invoke-direct {p0, p2}, Lqqg;->f(Landroidx/preference/Preference;)V

    .line 33
    .line 34
    .line 35
    :cond_2
    :goto_1
    return-void
.end method

.method public final e(Landroidx/preference/PreferenceGroup;Landroidx/preference/PreferenceGroup;)V
    .locals 6

    .line 1
    iget v0, p0, Lqqg;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_4

    .line 7
    .line 8
    iget-boolean v0, p2, Landroidx/preference/Preference;->z:Z

    .line 9
    .line 10
    if-eqz v0, :cond_6

    .line 11
    .line 12
    :goto_0
    if-eqz p2, :cond_6

    .line 13
    .line 14
    invoke-virtual {p2}, Landroidx/preference/PreferenceGroup;->k()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    const/4 v1, 0x0

    .line 19
    move v2, v1

    .line 20
    move v3, v2

    .line 21
    :goto_1
    if-ge v2, v0, :cond_1

    .line 22
    .line 23
    invoke-virtual {p2, v2}, Landroidx/preference/PreferenceGroup;->o(I)Landroidx/preference/Preference;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    iget-boolean v4, v4, Landroidx/preference/Preference;->z:Z

    .line 28
    .line 29
    if-eqz v4, :cond_0

    .line 30
    .line 31
    add-int/lit8 v3, v3, 0x1

    .line 32
    .line 33
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_1
    if-gtz v3, :cond_6

    .line 37
    .line 38
    iget-object v0, p2, Landroidx/preference/Preference;->u:Landroid/os/Bundle;

    .line 39
    .line 40
    if-eqz v0, :cond_2

    .line 41
    .line 42
    const-string v2, "DO_NOT_HIDE_EMPTY_GROUP"

    .line 43
    .line 44
    invoke-virtual {v0, v2}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-nez v0, :cond_6

    .line 49
    .line 50
    :cond_2
    iget-object v0, p0, Lqqg;->a:Ljava/lang/Object;

    .line 51
    .line 52
    invoke-interface {v0, p2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-eqz v0, :cond_6

    .line 57
    .line 58
    invoke-virtual {p2, v1}, Landroidx/preference/Preference;->W(Z)V

    .line 59
    .line 60
    .line 61
    if-eqz p1, :cond_3

    .line 62
    .line 63
    iget-object p2, p1, Landroidx/preference/Preference;->G:Landroidx/preference/PreferenceGroup;

    .line 64
    .line 65
    goto :goto_2

    .line 66
    :cond_3
    move-object p2, p1

    .line 67
    :goto_2
    move-object v5, p2

    .line 68
    move-object p2, p1

    .line 69
    move-object p1, v5

    .line 70
    goto :goto_0

    .line 71
    :cond_4
    invoke-direct {p0, p2}, Lqqg;->g(Landroidx/preference/Preference;)V

    .line 72
    .line 73
    .line 74
    goto :goto_3

    .line 75
    :cond_5
    invoke-direct {p0, p2}, Lqqg;->f(Landroidx/preference/Preference;)V

    .line 76
    .line 77
    .line 78
    :cond_6
    :goto_3
    return-void
.end method
