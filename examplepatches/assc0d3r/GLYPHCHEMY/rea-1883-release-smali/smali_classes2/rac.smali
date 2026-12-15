.class public final Lrac;
.super La;
.source "PG"


# instance fields
.field public final synthetic a:Lrad;


# direct methods
.method public constructor <init>(Lrad;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrac;->a:Lrad;

    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    invoke-direct {p0, p1}, La;-><init>([B)V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final bf(Lac;)V
    .locals 5

    .line 1
    instance-of v0, p1, Lnco;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lnco;

    .line 7
    .line 8
    invoke-interface {p1}, Lnco;->aH()Ljava/lang/CharSequence;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    instance-of v0, p1, Lcgs;

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    check-cast p1, Lcgs;

    .line 18
    .line 19
    invoke-virtual {p1}, Lcgs;->n()Landroidx/preference/PreferenceScreen;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    if-eqz p1, :cond_1

    .line 24
    .line 25
    iget-object p1, p1, Landroidx/preference/Preference;->q:Ljava/lang/CharSequence;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    move-object p1, v1

    .line 29
    :goto_0
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-nez v0, :cond_4

    .line 34
    .line 35
    iget-object v0, p0, Lrac;->a:Lrad;

    .line 36
    .line 37
    iget-boolean v2, v0, Lnex;->A:Z

    .line 38
    .line 39
    const/4 v3, 0x1

    .line 40
    const/4 v4, 0x0

    .line 41
    if-eqz v2, :cond_2

    .line 42
    .line 43
    new-array v2, v3, [Ljava/lang/Object;

    .line 44
    .line 45
    aput-object p1, v2, v4

    .line 46
    .line 47
    const p1, 0x7f1406f5

    .line 48
    .line 49
    .line 50
    invoke-virtual {v0, p1, v2}, Lrad;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    goto :goto_1

    .line 55
    :cond_2
    new-array v2, v3, [Ljava/lang/Object;

    .line 56
    .line 57
    aput-object p1, v2, v4

    .line 58
    .line 59
    const p1, 0x7f1406f4

    .line 60
    .line 61
    .line 62
    invoke-virtual {v0, p1, v2}, Lrad;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    :goto_1
    sget-boolean v2, Lmqs;->a:Z

    .line 67
    .line 68
    if-eqz v2, :cond_3

    .line 69
    .line 70
    sget-object v0, Lnqi;->b:Lnqi;

    .line 71
    .line 72
    new-instance v1, Lqqo;

    .line 73
    .line 74
    const/16 v2, 0x8

    .line 75
    .line 76
    invoke-direct {v1, p0, p1, v2}, Lqqo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 77
    .line 78
    .line 79
    const-wide/16 p0, 0xc8

    .line 80
    .line 81
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 82
    .line 83
    invoke-interface {v0, v1, p0, p1, v2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 84
    .line 85
    .line 86
    goto :goto_2

    .line 87
    :cond_3
    iget-object p0, v0, Lrad;->C:Lmrb;

    .line 88
    .line 89
    const/4 v0, 0x2

    .line 90
    invoke-virtual {p0, v1, p1, v0, v4}, Lmrb;->t(Landroid/content/Context;Ljava/lang/CharSequence;II)Lycb;

    .line 91
    .line 92
    .line 93
    :cond_4
    :goto_2
    return-void
.end method
