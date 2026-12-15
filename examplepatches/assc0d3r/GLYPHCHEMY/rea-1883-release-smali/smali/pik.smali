.class final Lpik;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lpho;

.field final synthetic b:Lpib;

.field final synthetic c:J

.field final synthetic d:Ljava/lang/Runnable;

.field final synthetic e:Lpiq;


# direct methods
.method public constructor <init>(Lpiq;Lpho;Lpib;JLjava/lang/Runnable;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lpik;->a:Lpho;

    .line 2
    .line 3
    iput-object p3, p0, Lpik;->b:Lpib;

    .line 4
    .line 5
    iput-wide p4, p0, Lpik;->c:J

    .line 6
    .line 7
    iput-object p6, p0, Lpik;->d:Ljava/lang/Runnable;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lpik;->e:Lpiq;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method private final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Lpik;->d:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 5

    .line 1
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 2
    .line 3
    const-string v1, "onFailure"

    .line 4
    .line 5
    const-string v2, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager$6"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const-string v4, "InputMethodEntryManager.java"

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    sget-object p1, Lpiq;->a:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    check-cast p1, Lxhd;

    .line 19
    .line 20
    const/16 v0, 0xcde

    .line 21
    .line 22
    invoke-interface {p1, v2, v1, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    iget-object v0, p0, Lpik;->a:Lpho;

    .line 29
    .line 30
    const-string v1, "Task for loading additional ImeDefs for %s has been cancelled, pending=%s"

    .line 31
    .line 32
    invoke-interface {p1, v1, v0, v3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    iget-object p1, p0, Lpik;->e:Lpiq;

    .line 36
    .line 37
    iget-wide v0, p0, Lpik;->c:J

    .line 38
    .line 39
    sget-object v2, Lpis;->c:Lpis;

    .line 40
    .line 41
    invoke-virtual {p1, v2, v0, v1}, Lpiq;->aa(Lqif;J)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    sget-object v0, Lpiq;->a:Lxhg;

    .line 46
    .line 47
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Lxhd;

    .line 52
    .line 53
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    check-cast p1, Lxhd;

    .line 58
    .line 59
    const/16 v0, 0xce5

    .line 60
    .line 61
    invoke-interface {p1, v2, v1, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    check-cast p1, Lxhd;

    .line 66
    .line 67
    iget-object v0, p0, Lpik;->a:Lpho;

    .line 68
    .line 69
    const-string v1, "Failed to load additional ImeDefs for %s, pending=%s"

    .line 70
    .line 71
    invoke-interface {p1, v1, v0, v3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    iget-object p1, p0, Lpik;->e:Lpiq;

    .line 75
    .line 76
    iget-wide v0, p0, Lpik;->c:J

    .line 77
    .line 78
    sget-object v2, Lpis;->b:Lpis;

    .line 79
    .line 80
    invoke-virtual {p1, v2, v0, v1}, Lpiq;->aa(Lqif;J)V

    .line 81
    .line 82
    .line 83
    :goto_0
    iget-object p1, p0, Lpik;->a:Lpho;

    .line 84
    .line 85
    invoke-virtual {p1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result p1

    .line 89
    if-eqz p1, :cond_1

    .line 90
    .line 91
    iget-object p1, p0, Lpik;->e:Lpiq;

    .line 92
    .line 93
    iput-object v3, p1, Lpiq;->I:Lpho;

    .line 94
    .line 95
    iput-object v3, p1, Lpiq;->J:Lpib;

    .line 96
    .line 97
    :cond_1
    invoke-direct {p0}, Lpik;->c()V

    .line 98
    .line 99
    .line 100
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 8

    .line 1
    check-cast p1, Lwyx;

    .line 2
    .line 3
    iget-object v0, p0, Lpik;->e:Lpiq;

    .line 4
    .line 5
    iget-object v1, v0, Lpiq;->K:Lwyx;

    .line 6
    .line 7
    invoke-static {p1, v1}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    xor-int/lit8 v2, v1, 0x1

    .line 12
    .line 13
    sget-object v3, Lpiq;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    check-cast v3, Lxhd;

    .line 20
    .line 21
    const/16 v4, 0xccd

    .line 22
    .line 23
    const-string v5, "InputMethodEntryManager.java"

    .line 24
    .line 25
    const-string v6, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager$6"

    .line 26
    .line 27
    const-string v7, "onSuccess"

    .line 28
    .line 29
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    check-cast v3, Lxhd;

    .line 34
    .line 35
    iget-boolean v4, v0, Lpiq;->L:Z

    .line 36
    .line 37
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    const-string v5, "Success load additional ImeDefs, entryChanged=%s, additionalImeDefsChanged=%s, %s"

    .line 46
    .line 47
    invoke-interface {v3, v5, v4, v2, p1}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    const/4 p1, 0x0

    .line 51
    if-nez v1, :cond_1

    .line 52
    .line 53
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    const-class v2, Lphf;

    .line 58
    .line 59
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    check-cast v1, Lphf;

    .line 64
    .line 65
    if-eqz v1, :cond_0

    .line 66
    .line 67
    iget-object v1, v1, Lphf;->a:Lpho;

    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_0
    move-object v1, p1

    .line 71
    :goto_0
    iget-object v2, p0, Lpik;->a:Lpho;

    .line 72
    .line 73
    invoke-virtual {v2, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    if-eqz v1, :cond_1

    .line 78
    .line 79
    iget-object v1, p0, Lpik;->b:Lpib;

    .line 80
    .line 81
    const/4 v3, 0x1

    .line 82
    invoke-virtual {v0, v2, v1, v3}, Lpiq;->X(Lpho;Lpib;Z)V

    .line 83
    .line 84
    .line 85
    :cond_1
    const/4 v1, 0x0

    .line 86
    iput-boolean v1, v0, Lpiq;->L:Z

    .line 87
    .line 88
    iput-object p1, v0, Lpiq;->K:Lwyx;

    .line 89
    .line 90
    iget-wide v1, p0, Lpik;->c:J

    .line 91
    .line 92
    sget-object p1, Lpis;->a:Lpis;

    .line 93
    .line 94
    invoke-virtual {v0, p1, v1, v2}, Lpiq;->aa(Lqif;J)V

    .line 95
    .line 96
    .line 97
    invoke-direct {p0}, Lpik;->c()V

    .line 98
    .line 99
    .line 100
    return-void
.end method
