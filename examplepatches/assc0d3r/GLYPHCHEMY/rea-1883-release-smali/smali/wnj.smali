.class public Lwnj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final e:Lwcs;


# instance fields
.field private final a:Lwnj;

.field public final c:Lbar;

.field public d:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lwcs;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lwcs;-><init>([C)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lwnj;->e:Lwcs;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lwnj;Lbar;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lwnj;->d:Z

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget-boolean v0, p1, Lwnj;->d:Z

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 14
    .line 15
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 16
    .line 17
    .line 18
    throw p0

    .line 19
    :cond_0
    iput-object p1, p0, Lwnj;->a:Lwnj;

    .line 20
    .line 21
    iput-object p2, p0, Lwnj;->c:Lbar;

    .line 22
    .line 23
    return-void
.end method

.method public static b()Lwnh;
    .locals 4

    .line 1
    sget-object v0, Lwni;->a:Lwnj;

    .line 2
    .line 3
    new-instance v1, Lwni;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    invoke-virtual {v0}, Lwnj;->e()Z

    .line 7
    .line 8
    .line 9
    move-result v3

    .line 10
    if-ne v2, v3, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    :cond_0
    new-instance v2, Lbar;

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    invoke-direct {v2, v3}, Lbar;-><init>(I)V

    .line 17
    .line 18
    .line 19
    invoke-direct {v1, v0, v2}, Lwnj;-><init>(Lwnj;Lbar;)V

    .line 20
    .line 21
    .line 22
    return-object v1
.end method

.method static c(Lwnj;Lwnj;)Lwnj;
    .locals 7

    .line 1
    invoke-virtual {p0}, Lwnj;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    move-object p0, p1

    .line 8
    return-object p0

    .line 9
    :cond_0
    invoke-virtual {p1}, Lwnj;->e()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_a

    .line 14
    .line 15
    invoke-static {p0, p1}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-interface {p0}, Ljava/util/Set;->isEmpty()Z

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    if-eqz p1, :cond_1

    .line 24
    .line 25
    sget-object p0, Lwni;->a:Lwnj;

    .line 26
    .line 27
    return-object p0

    .line 28
    :cond_1
    invoke-interface {p0}, Ljava/util/Set;->size()I

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    const/4 v0, 0x1

    .line 33
    if-ne p1, v0, :cond_2

    .line 34
    .line 35
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Lwnj;

    .line 44
    .line 45
    goto :goto_6

    .line 46
    :cond_2
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    const/4 v1, 0x0

    .line 51
    move v2, v1

    .line 52
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    if-eqz v3, :cond_4

    .line 57
    .line 58
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    check-cast v3, Lwnj;

    .line 63
    .line 64
    :goto_1
    iget-object v4, v3, Lwnj;->c:Lbar;

    .line 65
    .line 66
    iget v4, v4, Lbar;->d:I

    .line 67
    .line 68
    add-int/2addr v2, v4

    .line 69
    iget-object v3, v3, Lwnj;->a:Lwnj;

    .line 70
    .line 71
    if-nez v3, :cond_3

    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_3
    goto :goto_1

    .line 75
    :cond_4
    if-nez v2, :cond_5

    .line 76
    .line 77
    sget-object p0, Lwni;->a:Lwnj;

    .line 78
    .line 79
    goto :goto_6

    .line 80
    :cond_5
    new-instance p1, Lbar;

    .line 81
    .line 82
    invoke-direct {p1, v2}, Lbar;-><init>(I)V

    .line 83
    .line 84
    .line 85
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 90
    .line 91
    .line 92
    move-result v2

    .line 93
    if-eqz v2, :cond_9

    .line 94
    .line 95
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    check-cast v2, Lwnj;

    .line 100
    .line 101
    :goto_3
    move v3, v1

    .line 102
    :goto_4
    iget-object v4, v2, Lwnj;->c:Lbar;

    .line 103
    .line 104
    iget v5, v4, Lbar;->d:I

    .line 105
    .line 106
    if-ge v3, v5, :cond_7

    .line 107
    .line 108
    invoke-virtual {v4, v3}, Lbar;->d(I)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v5

    .line 112
    check-cast v5, Lwcs;

    .line 113
    .line 114
    invoke-virtual {v4, v3}, Lbar;->g(I)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v6

    .line 118
    invoke-virtual {p1, v5, v6}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v5

    .line 122
    if-nez v5, :cond_6

    .line 123
    .line 124
    move v5, v0

    .line 125
    goto :goto_5

    .line 126
    :cond_6
    move v5, v1

    .line 127
    :goto_5
    invoke-virtual {v4, v3}, Lbar;->d(I)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v4

    .line 131
    const-string v6, "Duplicate bindings: %s"

    .line 132
    .line 133
    invoke-static {v5, v6, v4}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 134
    .line 135
    .line 136
    add-int/lit8 v3, v3, 0x1

    .line 137
    .line 138
    goto :goto_4

    .line 139
    :cond_7
    iget-object v2, v2, Lwnj;->a:Lwnj;

    .line 140
    .line 141
    if-nez v2, :cond_8

    .line 142
    .line 143
    goto :goto_2

    .line 144
    :cond_8
    goto :goto_3

    .line 145
    :cond_9
    new-instance p0, Lwni;

    .line 146
    .line 147
    const/4 v0, 0x0

    .line 148
    invoke-direct {p0, v0, p1}, Lwnj;-><init>(Lwnj;Lbar;)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {p0}, Lwnj;->d()Lwnj;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    :cond_a
    :goto_6
    return-object p0
.end method


# virtual methods
.method public final d()Lwnj;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lwnj;->d:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lwnj;->d:Z

    .line 7
    .line 8
    iget-object v0, p0, Lwnj;->c:Lbar;

    .line 9
    .line 10
    invoke-virtual {v0}, Lbar;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget-object p0, p0, Lwnj;->a:Lwnj;

    .line 17
    .line 18
    if-nez p0, :cond_0

    .line 19
    .line 20
    sget-object p0, Lwni;->a:Lwnj;

    .line 21
    .line 22
    :cond_0
    return-object p0

    .line 23
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 24
    .line 25
    const-string v0, "Already frozen"

    .line 26
    .line 27
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    throw p0
.end method

.method public final e()Z
    .locals 1

    .line 1
    sget-object v0, Lwni;->a:Lwnj;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final f(Lwcs;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lwnj;->d:Z

    .line 2
    .line 3
    invoke-static {v0}, Lwcs;->bt(Z)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lwnj;->c:Lbar;

    .line 7
    .line 8
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    iget-object p0, p0, Lwnj;->a:Lwnj;

    .line 15
    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lwnj;->f(Lwcs;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    :cond_0
    return-object v0
.end method

.method final g(Lwcs;)Z
    .locals 2

    .line 1
    iget-object v0, p0, Lwnj;->c:Lbar;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbar;->containsKey(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-nez v0, :cond_1

    .line 9
    .line 10
    iget-object p0, p0, Lwnj;->a:Lwnj;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0, p1}, Lwnj;->g(Lwcs;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_1

    .line 20
    .line 21
    :cond_0
    move v1, v0

    .line 22
    :cond_1
    return v1
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "SpanExtras<"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    move-object v1, p0

    .line 9
    :goto_0
    if-eqz v1, :cond_1

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    :goto_1
    iget-object v3, v1, Lwnj;->c:Lbar;

    .line 13
    .line 14
    iget v3, v3, Lbar;->d:I

    .line 15
    .line 16
    if-ge v2, v3, :cond_0

    .line 17
    .line 18
    const/16 v3, 0x5b

    .line 19
    .line 20
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    iget-object v3, p0, Lwnj;->c:Lbar;

    .line 24
    .line 25
    invoke-virtual {v3, v2}, Lbar;->g(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    const-string v3, "], "

    .line 33
    .line 34
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    add-int/lit8 v2, v2, 0x1

    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_0
    iget-object v1, v1, Lwnj;->a:Lwnj;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_1
    const/16 p0, 0x3e

    .line 44
    .line 45
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    return-object p0
.end method
