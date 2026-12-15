.class public final Lcom/google/android/libraries/inputmethod/rateus/RateUsPreference;
.super Lcom/google/android/libraries/inputmethod/settings/widget/HeaderPreference;
.source "PG"


# instance fields
.field private final c:Ltdz;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/settings/widget/HeaderPreference;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 2
    .line 3
    .line 4
    new-instance p2, Ltdz;

    .line 5
    .line 6
    invoke-static {}, Lqht;->b()Lqhw;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    new-instance v1, Lreb;

    .line 11
    .line 12
    invoke-direct {v1}, Lreb;-><init>()V

    .line 13
    .line 14
    .line 15
    invoke-direct {p2, p1, v0, v1}, Ltdz;-><init>(Landroid/content/Context;Lqhw;Lreb;)V

    .line 16
    .line 17
    .line 18
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/rateus/RateUsPreference;->c:Ltdz;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final D()V
    .locals 1

    .line 1
    invoke-super {p0}, Landroidx/preference/Preference;->J()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/rateus/RateUsPreference;->c:Ltdz;

    .line 5
    .line 6
    iget-object v0, p0, Ltdz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v0, Lndy;

    .line 9
    .line 10
    invoke-virtual {v0}, Lndy;->g()V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Ltdz;->e:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lndy;

    .line 16
    .line 17
    invoke-virtual {p0}, Lndy;->g()V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final F()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/rateus/RateUsPreference;->c:Ltdz;

    .line 2
    .line 3
    iget-object v1, v0, Ltdz;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v1, Lndy;

    .line 6
    .line 7
    invoke-virtual {v1}, Lndy;->h()V

    .line 8
    .line 9
    .line 10
    iget-object v0, v0, Ltdz;->e:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v0, Lndy;

    .line 13
    .line 14
    invoke-virtual {v0}, Lndy;->h()V

    .line 15
    .line 16
    .line 17
    invoke-super {p0}, Landroidx/preference/Preference;->Y()V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method protected final c()V
    .locals 5

    .line 1
    iget-object v0, p0, Landroidx/preference/Preference;->u:Landroid/os/Bundle;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const-string v1, "POLICY_TRANSPARENCY"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_1

    .line 12
    .line 13
    :cond_0
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/rateus/RateUsPreference;->c:Ltdz;

    .line 14
    .line 15
    iget-object v0, p0, Ltdz;->f:Ljava/lang/Object;

    .line 16
    .line 17
    sget-object v1, Lrec;->a:Lrec;

    .line 18
    .line 19
    const/4 v2, 0x2

    .line 20
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    new-array v2, v2, [Ljava/lang/Object;

    .line 25
    .line 26
    const/4 v4, 0x0

    .line 27
    aput-object v3, v2, v4

    .line 28
    .line 29
    iget-object v3, p0, Ltdz;->c:Ljava/lang/Object;

    .line 30
    .line 31
    const/4 v4, 0x1

    .line 32
    aput-object v3, v2, v4

    .line 33
    .line 34
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    iget-object v0, p0, Ltdz;->b:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast v0, Landroid/content/Context;

    .line 40
    .line 41
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    const v2, 0x7f1409a1

    .line 46
    .line 47
    .line 48
    invoke-virtual {v1, v2, v4}, Lcgm;->q(IZ)V

    .line 49
    .line 50
    .line 51
    sget-object v1, Lnds;->a:Lndt;

    .line 52
    .line 53
    iget-object p0, p0, Ltdz;->a:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Lndy;

    .line 56
    .line 57
    iget-object p0, p0, Lndy;->f:Ljava/lang/String;

    .line 58
    .line 59
    invoke-interface {v1, v0, p0}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    :cond_1
    return-void
.end method
