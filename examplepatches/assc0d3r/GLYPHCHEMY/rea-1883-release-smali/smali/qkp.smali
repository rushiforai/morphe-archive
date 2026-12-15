.class public final Lqkp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Z

.field public final c:Z

.field public final d:Ljava/lang/Object;

.field public final e:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/content/Context;Ljava/lang/String;Lcla;ZZ)V
    .locals 1

    if-nez p1, :cond_0

    .line 85
    const-string v0, "context"

    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqkp;->d:Ljava/lang/Object;

    iput-object p2, p0, Lqkp;->a:Ljava/lang/String;

    iput-object p3, p0, Lqkp;->e:Ljava/lang/Object;

    iput-boolean p4, p0, Lqkp;->c:Z

    iput-boolean p5, p0, Lqkp;->b:Z

    return-void
.end method

.method public constructor <init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqkp;->d:Ljava/lang/Object;

    .line 5
    .line 6
    iput-boolean p4, p0, Lqkp;->b:Z

    .line 7
    .line 8
    if-eqz p4, :cond_0

    .line 9
    .line 10
    if-eqz p5, :cond_0

    .line 11
    .line 12
    sget-object p1, Lqkq;->a:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    check-cast p1, Lxhd;

    .line 19
    .line 20
    const/16 p4, 0x1eb

    .line 21
    .line 22
    const-string v0, "InitializationDependencyDef.java"

    .line 23
    .line 24
    const-string v1, "com/google/android/libraries/inputmethod/module/InitializationDependencyDef$KeyboardRuleDef"

    .line 25
    .line 26
    const-string v2, "<init>"

    .line 27
    .line 28
    invoke-interface {p1, v1, v2, p4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    check-cast p1, Lxhd;

    .line 33
    .line 34
    const-string p4, "Forced KeyboardRuleDef only works with non-exclude rules. Ignoring this forced field."

    .line 35
    .line 36
    invoke-interface {p1, p4}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    :cond_0
    iput-boolean p5, p0, Lqkp;->c:Z

    .line 40
    .line 41
    if-nez p3, :cond_1

    .line 42
    .line 43
    const-string p3, ""

    .line 44
    .line 45
    :cond_1
    iput-object p3, p0, Lqkp;->a:Ljava/lang/String;

    .line 46
    .line 47
    if-eqz p2, :cond_4

    .line 48
    .line 49
    new-instance p1, Lwys;

    .line 50
    .line 51
    const/4 p3, 0x4

    .line 52
    invoke-direct {p1, p3}, Lwym;-><init>(I)V

    .line 53
    .line 54
    .line 55
    const/4 p3, 0x0

    .line 56
    :goto_0
    array-length p4, p2

    .line 57
    if-ge p3, p4, :cond_3

    .line 58
    .line 59
    aget-object p4, p2, p3

    .line 60
    .line 61
    invoke-static {p4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 62
    .line 63
    .line 64
    move-result p5

    .line 65
    if-nez p5, :cond_2

    .line 66
    .line 67
    invoke-virtual {p1, p4}, Lwys;->h(Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    :cond_2
    add-int/lit8 p3, p3, 0x1

    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_3
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    iput-object p1, p0, Lqkp;->e:Ljava/lang/Object;

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_4
    sget-object p1, Lxed;->a:Lwyx;

    .line 81
    .line 82
    iput-object p1, p0, Lqkp;->e:Ljava/lang/Object;

    .line 83
    .line 84
    :goto_1
    return-void
.end method
