.class public final synthetic Lkef;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field public final synthetic a:Lkeh;

.field public final synthetic b:Z

.field public final synthetic c:Lkei;

.field public final synthetic d:Ljava/util/List;

.field public final synthetic e:Ljava/util/List;


# direct methods
.method public synthetic constructor <init>(Lkeh;ZLkei;Ljava/util/List;Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkef;->a:Lkeh;

    .line 5
    .line 6
    iput-boolean p2, p0, Lkef;->b:Z

    .line 7
    .line 8
    iput-object p3, p0, Lkef;->c:Lkei;

    .line 9
    .line 10
    iput-object p4, p0, Lkef;->d:Ljava/util/List;

    .line 11
    .line 12
    iput-object p5, p0, Lkef;->e:Ljava/util/List;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 7

    .line 1
    check-cast p1, Lkej;

    .line 2
    .line 3
    iget-boolean v0, p1, Lkej;->e:Z

    .line 4
    .line 5
    iget-object v1, p0, Lkef;->c:Lkei;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-boolean p0, p0, Lkef;->b:Z

    .line 10
    .line 11
    sget-object p1, Lkeh;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lxhd;

    .line 18
    .line 19
    const-string v2, "reportQualityState"

    .line 20
    .line 21
    const/16 v3, 0xaa

    .line 22
    .line 23
    const-string v4, "com/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReporter"

    .line 24
    .line 25
    const-string v5, "QualityBugReporter.java"

    .line 26
    .line 27
    invoke-interface {v0, v4, v2, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lxhd;

    .line 32
    .line 33
    const-string v2, "Report Quality State cancelled."

    .line 34
    .line 35
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    if-eqz p0, :cond_0

    .line 39
    .line 40
    invoke-static {}, Lqht;->b()Lqhw;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-interface {p0}, Lqhw;->g()Lqii;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    sget-object v2, Lsbp;->a:Lsbp;

    .line 49
    .line 50
    invoke-virtual {v0, v2}, Lqii;->c(Lqid;)Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-nez v0, :cond_0

    .line 55
    .line 56
    invoke-static {}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->f()Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    if-eqz v0, :cond_0

    .line 61
    .line 62
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->C()Z

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    if-eqz v3, :cond_0

    .line 67
    .line 68
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    check-cast p1, Lxhd;

    .line 73
    .line 74
    const-string v3, "maybeRestartSession"

    .line 75
    .line 76
    const/16 v6, 0x26e

    .line 77
    .line 78
    invoke-interface {p1, v4, v3, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Lxhd;

    .line 83
    .line 84
    const-string v3, "Restarting training cache session after QualityBugReporter flow."

    .line 85
    .line 86
    invoke-interface {p1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    invoke-interface {p0, v2}, Lqhw;->h(Lqid;)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->t()V

    .line 93
    .line 94
    .line 95
    :cond_0
    invoke-virtual {v1}, Lkei;->d()V

    .line 96
    .line 97
    .line 98
    sget-object p0, Lkeh;->d:Ljava/util/Set;

    .line 99
    .line 100
    invoke-interface {p0, v1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    goto :goto_0

    .line 104
    :cond_1
    iget-object v0, p0, Lkef;->e:Ljava/util/List;

    .line 105
    .line 106
    iget-object v2, p0, Lkef;->d:Ljava/util/List;

    .line 107
    .line 108
    iget-object p0, p0, Lkef;->a:Lkeh;

    .line 109
    .line 110
    iget-boolean v3, p1, Lkej;->b:Z

    .line 111
    .line 112
    iget-boolean v4, p1, Lkej;->c:Z

    .line 113
    .line 114
    iget-boolean p1, p1, Lkej;->d:Z

    .line 115
    .line 116
    invoke-virtual {p0, v3, v2, v0}, Lkeh;->g(ZLjava/util/List;Ljava/util/List;)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {v1}, Lkei;->d()V

    .line 120
    .line 121
    .line 122
    sget-object p0, Lkeh;->d:Ljava/util/Set;

    .line 123
    .line 124
    invoke-interface {p0, v1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 125
    .line 126
    .line 127
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
