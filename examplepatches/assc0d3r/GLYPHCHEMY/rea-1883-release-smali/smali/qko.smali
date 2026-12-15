.class public final Lqko;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lxaf;

.field public final b:Ljava/lang/String;

.field public final c:Z

.field public final d:Z


# direct methods
.method public constructor <init>(Lqkp;)V
    .locals 9

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p1, Lqkp;->b:Z

    .line 5
    .line 6
    iput-boolean v0, p0, Lqko;->c:Z

    .line 7
    .line 8
    iget-object v0, p1, Lqkp;->a:Ljava/lang/String;

    .line 9
    .line 10
    iput-object v0, p0, Lqko;->b:Ljava/lang/String;

    .line 11
    .line 12
    iget-boolean v0, p1, Lqkp;->c:Z

    .line 13
    .line 14
    iput-boolean v0, p0, Lqko;->d:Z

    .line 15
    .line 16
    new-instance v1, Lxad;

    .line 17
    .line 18
    invoke-direct {v1}, Lxad;-><init>()V

    .line 19
    .line 20
    .line 21
    iget-object v0, p1, Lqkp;->e:Ljava/lang/Object;

    .line 22
    .line 23
    move-object v2, v0

    .line 24
    check-cast v2, Lxed;

    .line 25
    .line 26
    iget v2, v2, Lxed;->d:I

    .line 27
    .line 28
    const/4 v3, 0x0

    .line 29
    :goto_0
    if-ge v3, v2, :cond_1

    .line 30
    .line 31
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    check-cast v4, Ljava/lang/String;

    .line 36
    .line 37
    invoke-static {v4}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 38
    .line 39
    .line 40
    move-result-object v5

    .line 41
    if-nez v5, :cond_0

    .line 42
    .line 43
    new-instance v5, Lsku;

    .line 44
    .line 45
    invoke-direct {v5}, Lsku;-><init>()V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v5, v4}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    :cond_0
    invoke-virtual {v1, v5}, Lxad;->h(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    add-int/lit8 v3, v3, 0x1

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_1
    iget-object p1, p1, Lqkp;->d:Ljava/lang/Object;

    .line 59
    .line 60
    if-eqz p1, :cond_3

    .line 61
    .line 62
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    check-cast p1, Ljava/lang/String;

    .line 67
    .line 68
    sget-object v0, Lqkq;->b:Lwsg;

    .line 69
    .line 70
    invoke-virtual {v0, p1}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 79
    .line 80
    .line 81
    move-result v0

    .line 82
    if-eqz v0, :cond_3

    .line 83
    .line 84
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    check-cast v0, Ljava/lang/String;

    .line 89
    .line 90
    :try_start_0
    invoke-static {v0}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 91
    .line 92
    .line 93
    move-result-object v2

    .line 94
    if-nez v2, :cond_2

    .line 95
    .line 96
    new-instance v2, Lsku;

    .line 97
    .line 98
    invoke-direct {v2}, Lsku;-><init>()V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v2, v0}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    :cond_2
    invoke-virtual {v1, v2}, Lxad;->h(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 106
    .line 107
    .line 108
    goto :goto_2

    .line 109
    :catch_0
    move-exception v0

    .line 110
    move-object v8, v0

    .line 111
    sget-object v0, Lqkq;->a:Lxhg;

    .line 112
    .line 113
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    const/16 v6, 0x230

    .line 118
    .line 119
    const-string v7, "InitializationDependencyDef.java"

    .line 120
    .line 121
    const-string v3, "Invalid language tag"

    .line 122
    .line 123
    const-string v4, "com/google/android/libraries/inputmethod/module/InitializationDependencyDef$KeyboardRule"

    .line 124
    .line 125
    const-string v5, "<init>"

    .line 126
    .line 127
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 128
    .line 129
    .line 130
    :goto_2
    goto :goto_1

    .line 131
    :cond_3
    invoke-virtual {v1}, Lxad;->g()Lxaf;

    .line 132
    .line 133
    .line 134
    move-result-object p1

    .line 135
    iput-object p1, p0, Lqko;->a:Lxaf;

    .line 136
    .line 137
    return-void
.end method
