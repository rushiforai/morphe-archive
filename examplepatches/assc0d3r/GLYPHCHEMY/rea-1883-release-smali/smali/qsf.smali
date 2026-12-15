.class public final synthetic Lqsf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lojl;


# instance fields
.field public final synthetic a:Lqsh;


# direct methods
.method public synthetic constructor <init>(Lqsh;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqsf;->a:Lqsh;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final m(Lojj;)Z
    .locals 5

    .line 1
    invoke-virtual {p1}, Lojj;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/16 v1, -0x2749

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-ne v0, v1, :cond_2

    .line 9
    .line 10
    iget-object p0, p0, Lqsf;->a:Lqsh;

    .line 11
    .line 12
    iget-object v0, p1, Lojj;->l:Ljava/lang/Object;

    .line 13
    .line 14
    if-eq v0, p0, :cond_2

    .line 15
    .line 16
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    if-eqz v0, :cond_2

    .line 21
    .line 22
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    const-string v1, "one_handed_dialog_show_count"

    .line 27
    .line 28
    invoke-virtual {v0, v1, v2}, Lcgm;->b(Ljava/lang/String;I)I

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    int-to-long v0, v0

    .line 33
    sget-object v3, Lqse;->b:Lomh;

    .line 34
    .line 35
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    check-cast v3, Ljava/lang/Long;

    .line 40
    .line 41
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 42
    .line 43
    .line 44
    move-result-wide v3

    .line 45
    cmp-long v0, v0, v3

    .line 46
    .line 47
    if-gez v0, :cond_2

    .line 48
    .line 49
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    if-nez v0, :cond_0

    .line 54
    .line 55
    sget-object v0, Lpvm;->a:Lpvm;

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_0
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 59
    .line 60
    instance-of v1, v0, Ljava/lang/String;

    .line 61
    .line 62
    if-eqz v1, :cond_1

    .line 63
    .line 64
    check-cast v0, Ljava/lang/String;

    .line 65
    .line 66
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    invoke-static {v1, v0}, Lpvr;->l(Landroid/content/Context;Ljava/lang/String;)Lpvm;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    goto :goto_0

    .line 75
    :cond_1
    sget-object v0, Lpvm;->a:Lpvm;

    .line 76
    .line 77
    :goto_0
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    sget-object v3, Lpvm;->a:Lpvm;

    .line 82
    .line 83
    if-eq v0, v3, :cond_2

    .line 84
    .line 85
    if-eqz v1, :cond_2

    .line 86
    .line 87
    invoke-virtual {p0, v1, p1}, Lqsh;->e(Landroid/content/Context;Lojj;)Z

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    :cond_2
    return v2
.end method
