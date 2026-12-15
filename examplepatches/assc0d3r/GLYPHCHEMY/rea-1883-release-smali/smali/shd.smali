.class public final Lshd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field final synthetic a:Ljava/util/function/Supplier;

.field private b:Lsic;

.field private c:Lwyx;


# direct methods
.method public constructor <init>(Ljava/util/function/Supplier;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lshd;->a:Ljava/util/function/Supplier;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object p1, Lxed;->a:Lwyx;

    .line 7
    .line 8
    iput-object p1, p0, Lshd;->c:Lwyx;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()Lwyx;
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-static {}, Lshf;->d()Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    const/4 v1, 0x0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iput-object v1, p0, Lshd;->b:Lsic;

    .line 10
    .line 11
    sget-object v0, Lxed;->a:Lwyx;

    .line 12
    .line 13
    iput-object v0, p0, Lshd;->c:Lwyx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    monitor-exit p0

    .line 16
    return-object v0

    .line 17
    :cond_0
    :try_start_1
    iget-object v0, p0, Lshd;->a:Ljava/util/function/Supplier;

    .line 18
    .line 19
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lsjz;

    .line 24
    .line 25
    if-nez v0, :cond_1

    .line 26
    .line 27
    iput-object v1, p0, Lshd;->b:Lsic;

    .line 28
    .line 29
    sget-object v0, Lxed;->a:Lwyx;

    .line 30
    .line 31
    iput-object v0, p0, Lshd;->c:Lwyx;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 32
    .line 33
    monitor-exit p0

    .line 34
    goto :goto_3

    .line 35
    :cond_1
    :try_start_2
    sget-object v2, Lsji;->u:Lsji;

    .line 36
    .line 37
    const-class v3, Lsic;

    .line 38
    .line 39
    invoke-interface {v0, v2, v3}, Lsjz;->d(Lsji;Ljava/lang/Class;)Laayi;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lsic;

    .line 44
    .line 45
    if-nez v0, :cond_2

    .line 46
    .line 47
    iput-object v1, p0, Lshd;->b:Lsic;

    .line 48
    .line 49
    sget-object v0, Lxed;->a:Lwyx;

    .line 50
    .line 51
    iput-object v0, p0, Lshd;->c:Lwyx;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 52
    .line 53
    monitor-exit p0

    .line 54
    goto :goto_3

    .line 55
    :cond_2
    :try_start_3
    iget-object v1, p0, Lshd;->b:Lsic;

    .line 56
    .line 57
    if-eq v0, v1, :cond_7

    .line 58
    .line 59
    iput-object v0, p0, Lshd;->b:Lsic;

    .line 60
    .line 61
    iget-object v0, v0, Lsic;->i:Laaxu;

    .line 62
    .line 63
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    if-eqz v1, :cond_3

    .line 68
    .line 69
    sget-object v0, Lxed;->a:Lwyx;

    .line 70
    .line 71
    goto :goto_2

    .line 72
    :cond_3
    new-instance v1, Ljava/util/ArrayList;

    .line 73
    .line 74
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 75
    .line 76
    .line 77
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 82
    .line 83
    .line 84
    move-result v2

    .line 85
    if-eqz v2, :cond_5

    .line 86
    .line 87
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    check-cast v2, Lsib;

    .line 92
    .line 93
    if-eqz v2, :cond_4

    .line 94
    .line 95
    iget-object v3, v2, Lsib;->c:Ljava/lang/String;

    .line 96
    .line 97
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 98
    .line 99
    .line 100
    move-result v3

    .line 101
    if-nez v3, :cond_4

    .line 102
    .line 103
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    :cond_4
    goto :goto_0

    .line 107
    :cond_5
    sget-object v0, Lshf;->e:Ljava/util/Comparator;

    .line 108
    .line 109
    invoke-static {v1, v0}, Lj$/util/List$-EL;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 110
    .line 111
    .line 112
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 113
    .line 114
    .line 115
    move-result v0

    .line 116
    invoke-static {v0}, Lwyx;->f(I)Lwys;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 121
    .line 122
    .line 123
    move-result v2

    .line 124
    const/4 v3, 0x0

    .line 125
    :goto_1
    if-ge v3, v2, :cond_6

    .line 126
    .line 127
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v4

    .line 131
    check-cast v4, Lsib;

    .line 132
    .line 133
    iget-object v4, v4, Lsib;->c:Ljava/lang/String;

    .line 134
    .line 135
    invoke-virtual {v0, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 136
    .line 137
    .line 138
    add-int/lit8 v3, v3, 0x1

    .line 139
    .line 140
    goto :goto_1

    .line 141
    :cond_6
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    :goto_2
    iput-object v0, p0, Lshd;->c:Lwyx;

    .line 146
    .line 147
    :cond_7
    iget-object v0, p0, Lshd;->c:Lwyx;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 148
    .line 149
    monitor-exit p0

    .line 150
    :goto_3
    return-object v0

    .line 151
    :goto_4
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 152
    throw v0

    .line 153
    :catchall_0
    move-exception v0

    .line 154
    goto :goto_4
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lshd;->a()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
