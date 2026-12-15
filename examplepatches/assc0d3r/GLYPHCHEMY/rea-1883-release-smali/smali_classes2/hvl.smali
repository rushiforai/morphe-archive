.class public final synthetic Lhvl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lhvo;

.field public final synthetic b:Z


# direct methods
.method public synthetic constructor <init>(Lhvo;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhvl;->a:Lhvo;

    .line 5
    .line 6
    iput-boolean p2, p0, Lhvl;->b:Z

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lhvl;->b:Z

    .line 2
    .line 3
    iget-object p0, p0, Lhvl;->a:Lhvo;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    new-instance v2, Lhvh;

    .line 12
    .line 13
    invoke-direct {v2, p0}, Lhvh;-><init>(Lhvo;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    const v4, 0x7f140542

    .line 21
    .line 22
    .line 23
    invoke-static {v1, v4, v2, v3}, Lmvo;->c(Landroid/content/Context;ILjava/lang/Runnable;Loki;)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-nez v1, :cond_5

    .line 28
    .line 29
    :cond_0
    invoke-static {}, Lfhf;->bH()Z

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-nez v1, :cond_2

    .line 34
    .line 35
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    if-nez v0, :cond_1

    .line 40
    .line 41
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    :cond_1
    invoke-static {v0}, Lhvd;->c(Landroid/content/Context;)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_2
    invoke-static {}, Lmtq;->y()Z

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    if-nez v1, :cond_4

    .line 54
    .line 55
    if-nez v0, :cond_3

    .line 56
    .line 57
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    const/16 v1, -0x274c

    .line 62
    .line 63
    const/4 v2, 0x0

    .line 64
    invoke-static {v1, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    invoke-virtual {v0, v1}, Loki;->O(Lojj;)V

    .line 69
    .line 70
    .line 71
    sget-object v0, Lojw;->d:Lojw;

    .line 72
    .line 73
    sget-object v1, Lxtw;->m:Lxtw;

    .line 74
    .line 75
    invoke-static {v1}, Lrco;->t(Lxtw;)Lrco;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    new-instance v3, Lhvj;

    .line 80
    .line 81
    invoke-direct {v3, p0}, Lhvj;-><init>(Lhvo;)V

    .line 82
    .line 83
    .line 84
    const/4 p0, 0x0

    .line 85
    invoke-static {v0, v1, p0, v2, v3}, Lfhf;->bF(Lojw;Lrco;ZLovu;Ljava/util/function/Consumer;)V

    .line 86
    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_3
    invoke-virtual {p0}, Lhvo;->t()V

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_4
    invoke-virtual {p0}, Lhvo;->w()V

    .line 94
    .line 95
    .line 96
    :cond_5
    :goto_0
    return-void
.end method
