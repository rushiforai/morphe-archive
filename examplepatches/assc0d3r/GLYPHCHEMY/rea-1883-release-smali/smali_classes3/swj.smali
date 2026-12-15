.class public final Lswj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static a:Lacjv;

.field private static volatile b:Ltlb;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static a(ZLkyd;Ltjc;)Lxwq;
    .locals 1

    .line 1
    sget-object v0, Lsnk;->Q:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_4

    .line 14
    .line 15
    invoke-virtual {p1}, Lkyd;->ordinal()I

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    const/4 v0, 0x1

    .line 20
    if-eq p1, v0, :cond_4

    .line 21
    .line 22
    const/4 p0, 0x2

    .line 23
    if-eq p1, p0, :cond_0

    .line 24
    .line 25
    sget-object p0, Lxwq;->a:Lxwq;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-virtual {p2}, Ltjc;->c()Lkxe;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    sget-object p1, Lkxe;->e:Lkxe;

    .line 33
    .line 34
    if-ne p0, p1, :cond_1

    .line 35
    .line 36
    sget-object p0, Lxwq;->k:Lxwq;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    sget-object p1, Lkxe;->f:Lkxe;

    .line 40
    .line 41
    if-ne p0, p1, :cond_2

    .line 42
    .line 43
    sget-object p0, Lxwq;->l:Lxwq;

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_2
    sget-object p1, Lkxe;->g:Lkxe;

    .line 47
    .line 48
    if-ne p0, p1, :cond_3

    .line 49
    .line 50
    sget-object p0, Lxwq;->m:Lxwq;

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_3
    sget-object p0, Lxwq;->n:Lxwq;

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_4
    if-eqz p0, :cond_5

    .line 57
    .line 58
    sget-object p0, Lxwq;->j:Lxwq;

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_5
    sget-object p0, Lxwq;->g:Lxwq;

    .line 62
    .line 63
    :goto_0
    return-object p0
.end method

.method public static b()Ljava/io/InputStream;
    .locals 1

    .line 1
    new-instance v0, Labnj;

    .line 2
    .line 3
    invoke-direct {v0}, Labnj;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method

.method public static c(Ljava/lang/String;)Lwoh;
    .locals 3

    .line 1
    sget-object v0, Lwoh;->a:Lwoh;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lwoh;

    .line 13
    .line 14
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    iget v2, v1, Lwoh;->b:I

    .line 18
    .line 19
    or-int/lit8 v2, v2, 0x1

    .line 20
    .line 21
    iput v2, v1, Lwoh;->b:I

    .line 22
    .line 23
    iput-object p0, v1, Lwoh;->c:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lwoh;

    .line 30
    .line 31
    return-object p0
.end method

.method public static d(Ljava/lang/String;Ljava/lang/String;Lwoj;)Lwoh;
    .locals 4

    .line 1
    sget-object v0, Lwoh;->a:Lwoh;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lwoh;

    .line 13
    .line 14
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    iget v2, v1, Lwoh;->b:I

    .line 18
    .line 19
    or-int/lit8 v2, v2, 0x1

    .line 20
    .line 21
    iput v2, v1, Lwoh;->b:I

    .line 22
    .line 23
    iput-object p0, v1, Lwoh;->c:Ljava/lang/String;

    .line 24
    .line 25
    sget-object p0, Lwog;->a:Lwog;

    .line 26
    .line 27
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    sget-object v1, Lwok;->a:Lwok;

    .line 32
    .line 33
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-virtual {v1}, Laawz;->O()V

    .line 38
    .line 39
    .line 40
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 41
    .line 42
    check-cast v2, Lwok;

    .line 43
    .line 44
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    iget v3, v2, Lwok;->b:I

    .line 48
    .line 49
    or-int/lit8 v3, v3, 0x1

    .line 50
    .line 51
    iput v3, v2, Lwok;->b:I

    .line 52
    .line 53
    iput-object p1, v2, Lwok;->c:Ljava/lang/String;

    .line 54
    .line 55
    invoke-virtual {v1}, Laawz;->O()V

    .line 56
    .line 57
    .line 58
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 59
    .line 60
    check-cast p1, Lwok;

    .line 61
    .line 62
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    iput-object p2, p1, Lwok;->d:Lwoj;

    .line 66
    .line 67
    iget p2, p1, Lwok;->b:I

    .line 68
    .line 69
    or-int/lit8 p2, p2, 0x2

    .line 70
    .line 71
    iput p2, p1, Lwok;->b:I

    .line 72
    .line 73
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    check-cast p1, Lwok;

    .line 78
    .line 79
    invoke-virtual {p0}, Laawz;->O()V

    .line 80
    .line 81
    .line 82
    iget-object p2, p0, Laawz;->b:Laaxe;

    .line 83
    .line 84
    check-cast p2, Lwog;

    .line 85
    .line 86
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    iget-object v1, p2, Lwog;->b:Laaxu;

    .line 90
    .line 91
    invoke-interface {v1}, Laaxu;->c()Z

    .line 92
    .line 93
    .line 94
    move-result v2

    .line 95
    if-nez v2, :cond_0

    .line 96
    .line 97
    invoke-static {v1}, Laaxe;->E(Laaxu;)Laaxu;

    .line 98
    .line 99
    .line 100
    move-result-object v1

    .line 101
    iput-object v1, p2, Lwog;->b:Laaxu;

    .line 102
    .line 103
    :cond_0
    iget-object p2, p2, Lwog;->b:Laaxu;

    .line 104
    .line 105
    invoke-interface {p2, p1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 106
    .line 107
    .line 108
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    check-cast p0, Lwog;

    .line 113
    .line 114
    invoke-virtual {v0}, Laawz;->O()V

    .line 115
    .line 116
    .line 117
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 118
    .line 119
    check-cast p1, Lwoh;

    .line 120
    .line 121
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    iput-object p0, p1, Lwoh;->d:Lwog;

    .line 125
    .line 126
    iget p0, p1, Lwoh;->b:I

    .line 127
    .line 128
    or-int/lit8 p0, p0, 0x2

    .line 129
    .line 130
    iput p0, p1, Lwoh;->b:I

    .line 131
    .line 132
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    check-cast p0, Lwoh;

    .line 137
    .line 138
    return-object p0
.end method

.method public static e(Ljava/lang/String;Labhy;)Lwoh;
    .locals 3

    .line 1
    sget-object v0, Lkzo;->a:Lkzo;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lkzo;

    .line 13
    .line 14
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    iput-object p0, v1, Lkzo;->b:Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {v0}, Laawz;->O()V

    .line 20
    .line 21
    .line 22
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 23
    .line 24
    check-cast p0, Lkzo;

    .line 25
    .line 26
    iget p1, p1, Labhy;->p:I

    .line 27
    .line 28
    iput p1, p0, Lkzo;->c:I

    .line 29
    .line 30
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lkzo;

    .line 35
    .line 36
    sget-object p1, Lwoj;->a:Lwoj;

    .line 37
    .line 38
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-virtual {p1}, Laawz;->O()V

    .line 43
    .line 44
    .line 45
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 46
    .line 47
    check-cast v0, Lwoj;

    .line 48
    .line 49
    const-string v1, "java.com.google.android.apps.search.assistant.surfaces.dictation.proto.internal.DictateEmojiClientOpArgs"

    .line 50
    .line 51
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    iget v2, v0, Lwoj;->b:I

    .line 55
    .line 56
    or-int/lit8 v2, v2, 0x1

    .line 57
    .line 58
    iput v2, v0, Lwoj;->b:I

    .line 59
    .line 60
    iput-object v1, v0, Lwoj;->c:Ljava/lang/String;

    .line 61
    .line 62
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    invoke-virtual {p1}, Laawz;->O()V

    .line 67
    .line 68
    .line 69
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 70
    .line 71
    check-cast v0, Lwoj;

    .line 72
    .line 73
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    iget v1, v0, Lwoj;->b:I

    .line 77
    .line 78
    or-int/lit8 v1, v1, 0x2

    .line 79
    .line 80
    iput v1, v0, Lwoj;->b:I

    .line 81
    .line 82
    iput-object p0, v0, Lwoj;->d:Laawg;

    .line 83
    .line 84
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    check-cast p0, Lwoj;

    .line 89
    .line 90
    const-string p1, "text.DICTATE_EMOJI"

    .line 91
    .line 92
    const-string v0, "dictate_emoji_args"

    .line 93
    .line 94
    invoke-static {p1, v0, p0}, Lswj;->d(Ljava/lang/String;Ljava/lang/String;Lwoj;)Lwoh;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    return-object p0
.end method

.method public static f(Lwoh;Ljava/lang/String;Laayo;)Laayi;
    .locals 2

    .line 1
    iget-object p0, p0, Lwoh;->d:Lwog;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lwog;->a:Lwog;

    .line 6
    .line 7
    :cond_0
    iget-object p0, p0, Lwog;->b:Laaxu;

    .line 8
    .line 9
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_3

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lwok;

    .line 24
    .line 25
    iget-object v1, v0, Lwok;->c:Ljava/lang/String;

    .line 26
    .line 27
    invoke-virtual {p1, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-eqz v1, :cond_2

    .line 32
    .line 33
    :try_start_0
    iget-object p0, v0, Lwok;->d:Lwoj;

    .line 34
    .line 35
    if-nez p0, :cond_1

    .line 36
    .line 37
    sget-object p0, Lwoj;->a:Lwoj;

    .line 38
    .line 39
    :cond_1
    iget-object p0, p0, Lwoj;->d:Laawg;

    .line 40
    .line 41
    invoke-static {}, Laawt;->a()Laawt;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-interface {p2, p0, v0}, Laayo;->g(Laawg;Laawt;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object p0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 49
    return-object p0

    .line 50
    :catch_0
    move-exception p0

    .line 51
    const-string p2, "Error parsing the arg with key="

    .line 52
    .line 53
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    new-instance p2, Ljava/lang/IllegalArgumentException;

    .line 58
    .line 59
    invoke-direct {p2, p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 60
    .line 61
    .line 62
    throw p2

    .line 63
    :cond_2
    goto :goto_0

    .line 64
    :cond_3
    const-string p0, "Couldn\'t find the arg with key="

    .line 65
    .line 66
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 71
    .line 72
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    throw p1
.end method

.method public static g()Lwoh;
    .locals 5

    .line 1
    sget-object v0, Labam;->a:Labam;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Labam;

    .line 13
    .line 14
    const/16 v2, 0xb

    .line 15
    .line 16
    iput v2, v1, Labam;->b:I

    .line 17
    .line 18
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Labam;

    .line 23
    .line 24
    sget-object v1, Lwoj;->a:Lwoj;

    .line 25
    .line 26
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    invoke-virtual {v1}, Laawz;->O()V

    .line 31
    .line 32
    .line 33
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 34
    .line 35
    check-cast v2, Lwoj;

    .line 36
    .line 37
    const-string v3, "assistant.api.client_op.text.ActionArgs"

    .line 38
    .line 39
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    iget v4, v2, Lwoj;->b:I

    .line 43
    .line 44
    or-int/lit8 v4, v4, 0x1

    .line 45
    .line 46
    iput v4, v2, Lwoj;->b:I

    .line 47
    .line 48
    iput-object v3, v2, Lwoj;->c:Ljava/lang/String;

    .line 49
    .line 50
    invoke-virtual {v0}, Laavp;->h()Laawg;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-virtual {v1}, Laawz;->O()V

    .line 55
    .line 56
    .line 57
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 58
    .line 59
    check-cast v2, Lwoj;

    .line 60
    .line 61
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    iget v3, v2, Lwoj;->b:I

    .line 65
    .line 66
    or-int/lit8 v3, v3, 0x2

    .line 67
    .line 68
    iput v3, v2, Lwoj;->b:I

    .line 69
    .line 70
    iput-object v0, v2, Lwoj;->d:Laawg;

    .line 71
    .line 72
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lwoj;

    .line 77
    .line 78
    const-string v1, "text.ACTION"

    .line 79
    .line 80
    const-string v2, "action_args"

    .line 81
    .line 82
    invoke-static {v1, v2, v0}, Lswj;->d(Ljava/lang/String;Ljava/lang/String;Lwoj;)Lwoh;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    return-object v0
.end method

.method public static final h(Ljava/lang/Throwable;)Luui;
    .locals 1

    .line 1
    invoke-static {p0}, Lswj;->i(Ljava/lang/Throwable;)Lacdg;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lacdg;->o:Lacdd;

    .line 8
    .line 9
    new-instance v0, Luuk;

    .line 10
    .line 11
    invoke-direct {v0, p0}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    :goto_0
    return-object v0
.end method

.method public static final i(Ljava/lang/Throwable;)Lacdg;
    .locals 1

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    instance-of v0, p0, Lacdh;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lacdh;

    .line 8
    .line 9
    iget-object p0, p0, Lacdh;->a:Lacdg;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    instance-of v0, p0, Lacdj;

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    check-cast p0, Lacdj;

    .line 17
    .line 18
    iget-object p0, p0, Lacdj;->a:Lacdg;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    const/4 p0, 0x0

    .line 22
    :goto_0
    return-object p0
.end method

.method public static j(Labfe;)Labch;
    .locals 3

    .line 1
    sget-object v0, Labch;->a:Labch;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget v1, p0, Labfe;->b:I

    .line 8
    .line 9
    invoke-virtual {v0}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 13
    .line 14
    check-cast v2, Labch;

    .line 15
    .line 16
    iput v1, v2, Labch;->b:I

    .line 17
    .line 18
    iget v1, p0, Labfe;->c:I

    .line 19
    .line 20
    invoke-virtual {v0}, Laawz;->O()V

    .line 21
    .line 22
    .line 23
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 24
    .line 25
    check-cast v2, Labch;

    .line 26
    .line 27
    iput v1, v2, Labch;->c:I

    .line 28
    .line 29
    iget-object p0, p0, Labfe;->d:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {v0}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v1, Labch;

    .line 37
    .line 38
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    iput-object p0, v1, Labch;->d:Ljava/lang/String;

    .line 42
    .line 43
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Labch;

    .line 48
    .line 49
    return-object p0
.end method

.method public static k(Labek;Label;Ladnf;Landroid/content/Context;Ljava/lang/String;)V
    .locals 17

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    .line 1
    sget-object v2, Lvri;->c:Lswj;

    sget-object v2, Lvri;->b:Landroid/content/Context;

    invoke-static {v2}, Labxh;->a(Landroid/content/Context;)Z

    move-result v2

    .line 2
    invoke-static {v2}, Lvri;->c(Z)Z

    move-result v2

    if-eqz v2, :cond_36

    .line 3
    sget-object v2, Labdq;->a:Labdq;

    .line 4
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    iget v3, v0, Labek;->b:I

    const/4 v4, 0x1

    and-int/2addr v3, v4

    if-eqz v3, :cond_2

    iget-object v0, v0, Labek;->c:Labgi;

    if-nez v0, :cond_0

    .line 5
    sget-object v0, Labgi;->a:Labgi;

    .line 6
    :cond_0
    sget-object v3, Labdv;->a:Labdv;

    .line 7
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    iget-object v5, v0, Labgi;->b:Ljava/lang/String;

    .line 8
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 9
    check-cast v6, Labdv;

    .line 10
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v6, Labdv;->b:Ljava/lang/String;

    iget-object v5, v0, Labgi;->c:Laaxu;

    .line 11
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 12
    check-cast v6, Labdv;

    iget-object v7, v6, Labdv;->c:Laaxu;

    .line 13
    invoke-interface {v7}, Laaxu;->c()Z

    move-result v8

    if-nez v8, :cond_1

    .line 14
    invoke-static {v7}, Laaxe;->E(Laaxu;)Laaxu;

    move-result-object v7

    iput-object v7, v6, Labdv;->c:Laaxu;

    :cond_1
    iget-object v6, v6, Labdv;->c:Laaxu;

    .line 15
    invoke-static {v5, v6}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    iget-boolean v0, v0, Labgi;->d:Z

    .line 16
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 17
    check-cast v5, Labdv;

    iput-boolean v0, v5, Labdv;->d:Z

    .line 18
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Labdv;

    .line 19
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 20
    check-cast v3, Labdq;

    .line 21
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v3, Labdq;->c:Labdv;

    iget v0, v3, Labdq;->b:I

    or-int/2addr v0, v4

    iput v0, v3, Labdq;->b:I

    .line 22
    :cond_2
    sget-object v0, Labds;->a:Labds;

    .line 23
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    iget-object v3, v1, Label;->e:Ljava/lang/String;

    .line 24
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 25
    check-cast v5, Labds;

    .line 26
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v3, v5, Labds;->e:Ljava/lang/String;

    iget-object v3, v1, Label;->g:Ljava/lang/String;

    .line 27
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 28
    check-cast v5, Labds;

    .line 29
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v3, v5, Labds;->g:Ljava/lang/String;

    iget v3, v1, Label;->b:I

    and-int/2addr v3, v4

    if-eqz v3, :cond_4

    iget-object v3, v1, Label;->c:Labge;

    if-nez v3, :cond_3

    .line 30
    sget-object v3, Labge;->a:Labge;

    .line 31
    :cond_3
    sget-object v5, Labdm;->a:Labdm;

    .line 32
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    iget-object v6, v3, Labge;->b:Ljava/lang/String;

    .line 33
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 34
    check-cast v7, Labdm;

    .line 35
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v6, v7, Labdm;->b:Ljava/lang/String;

    iget-object v3, v3, Labge;->c:Laawg;

    .line 36
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 37
    check-cast v6, Labdm;

    .line 38
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v3, v6, Labdm;->c:Laawg;

    .line 39
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 40
    check-cast v3, Labds;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Labdm;

    .line 41
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v3, Labds;->c:Labdm;

    iget v5, v3, Labds;->b:I

    or-int/2addr v5, v4

    iput v5, v3, Labds;->b:I

    :cond_4
    iget v3, v1, Label;->b:I

    const/4 v5, 0x2

    and-int/2addr v3, v5

    const/4 v6, 0x4

    if-eqz v3, :cond_32

    iget-object v3, v1, Label;->d:Labfp;

    if-nez v3, :cond_5

    .line 42
    sget-object v3, Labfp;->a:Labfp;

    .line 43
    :cond_5
    sget-object v7, Labda;->a:Labda;

    .line 44
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    move-result-object v7

    iget v8, v3, Labfp;->b:I

    and-int/2addr v8, v4

    if-eqz v8, :cond_7

    iget-object v8, v3, Labfp;->c:Labfl;

    if-nez v8, :cond_6

    .line 45
    sget-object v8, Labfl;->a:Labfl;

    .line 46
    :cond_6
    sget-object v9, Labcp;->a:Labcp;

    .line 47
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    move-result-object v9

    iget-boolean v10, v8, Labfl;->b:Z

    .line 48
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 49
    check-cast v11, Labcp;

    iput-boolean v10, v11, Labcp;->b:Z

    iget-object v8, v8, Labfl;->c:Ljava/lang/String;

    .line 50
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 51
    check-cast v10, Labcp;

    .line 52
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v8, v10, Labcp;->c:Ljava/lang/String;

    .line 53
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 54
    check-cast v8, Labda;

    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v9

    check-cast v9, Labcp;

    .line 55
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v9, v8, Labda;->c:Labcp;

    iget v9, v8, Labda;->b:I

    or-int/2addr v9, v4

    iput v9, v8, Labda;->b:I

    :cond_7
    iget v8, v3, Labfp;->b:I

    and-int/2addr v8, v5

    if-eqz v8, :cond_b

    iget-object v8, v3, Labfp;->d:Labew;

    if-nez v8, :cond_8

    .line 56
    sget-object v8, Labew;->b:Labew;

    .line 57
    :cond_8
    sget-object v9, Labca;->a:Labca;

    .line 58
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    move-result-object v9

    iget-object v10, v8, Labew;->c:Ljava/lang/String;

    .line 59
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 60
    check-cast v11, Labca;

    .line 61
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v10, v11, Labca;->b:Ljava/lang/String;

    iget-object v10, v8, Labew;->d:Ljava/lang/String;

    .line 62
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 63
    check-cast v11, Labca;

    .line 64
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v10, v11, Labca;->c:Ljava/lang/String;

    iget-object v10, v8, Labew;->e:Ljava/lang/String;

    .line 65
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 66
    check-cast v11, Labca;

    .line 67
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v10, v11, Labca;->d:Ljava/lang/String;

    sget-object v10, Lvri;->c:Lswj;

    sget-object v10, Lvri;->b:Landroid/content/Context;

    .line 68
    invoke-static {v10}, Labyf;->a(Landroid/content/Context;)Z

    move-result v10

    .line 69
    invoke-static {v10}, Lvri;->c(Z)Z

    move-result v10

    if-eqz v10, :cond_a

    iget-object v10, v8, Labew;->f:Laaxl;

    .line 70
    invoke-interface {v10}, Laaxl;->size()I

    move-result v10

    if-lez v10, :cond_a

    iget-object v8, v8, Labew;->f:Laaxl;

    .line 71
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 72
    check-cast v10, Labca;

    iget-object v11, v10, Labca;->e:Laaxl;

    .line 73
    invoke-interface {v11}, Laaxl;->c()Z

    move-result v12

    if-nez v12, :cond_9

    .line 74
    invoke-static {v11}, Laaxe;->C(Laaxl;)Laaxl;

    move-result-object v11

    iput-object v11, v10, Labca;->e:Laaxl;

    .line 75
    :cond_9
    invoke-interface {v8}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_a

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Ljava/lang/Integer;

    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    move-result v11

    iget-object v12, v10, Labca;->e:Laaxl;

    .line 76
    invoke-interface {v12, v11}, Laaxl;->g(I)V

    goto :goto_0

    .line 77
    :cond_a
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 78
    check-cast v8, Labda;

    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v9

    check-cast v9, Labca;

    .line 79
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v9, v8, Labda;->d:Labca;

    iget v9, v8, Labda;->b:I

    or-int/2addr v9, v5

    iput v9, v8, Labda;->b:I

    :cond_b
    iget v8, v3, Labfp;->b:I

    and-int/2addr v8, v6

    if-eqz v8, :cond_13

    iget-object v8, v3, Labfp;->e:Labez;

    if-nez v8, :cond_c

    .line 80
    sget-object v8, Labez;->b:Labez;

    .line 81
    :cond_c
    sget-object v9, Labcc;->a:Labcc;

    .line 82
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    move-result-object v9

    iget v10, v8, Labez;->e:I

    .line 83
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 84
    check-cast v11, Labcc;

    iput v10, v11, Labcc;->d:I

    iget v10, v8, Labez;->c:I

    and-int/2addr v10, v4

    if-eqz v10, :cond_10

    iget-object v10, v8, Labez;->d:Labex;

    if-nez v10, :cond_d

    .line 85
    sget-object v10, Labex;->a:Labex;

    .line 86
    :cond_d
    sget-object v11, Labcb;->a:Labcb;

    .line 87
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    move-result-object v11

    iget-object v12, v10, Labex;->b:Laawq;

    if-nez v12, :cond_e

    .line 88
    sget-object v12, Laawq;->a:Laawq;

    .line 89
    :cond_e
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v13, v11, Laawz;->b:Laaxe;

    .line 90
    check-cast v13, Labcb;

    .line 91
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v12, v13, Labcb;->c:Laawq;

    iget v12, v13, Labcb;->b:I

    or-int/2addr v12, v4

    iput v12, v13, Labcb;->b:I

    iget-object v10, v10, Labex;->c:Laawq;

    if-nez v10, :cond_f

    sget-object v10, Laawq;->a:Laawq;

    .line 92
    :cond_f
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 93
    check-cast v12, Labcb;

    .line 94
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v10, v12, Labcb;->d:Laawq;

    iget v10, v12, Labcb;->b:I

    or-int/2addr v10, v5

    iput v10, v12, Labcb;->b:I

    .line 95
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 96
    check-cast v10, Labcc;

    invoke-virtual {v11}, Laawz;->J()Laaxe;

    move-result-object v11

    check-cast v11, Labcb;

    .line 97
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v11, v10, Labcc;->c:Labcb;

    iget v11, v10, Labcc;->b:I

    or-int/2addr v11, v4

    iput v11, v10, Labcc;->b:I

    :cond_10
    sget-object v10, Lvri;->c:Lswj;

    sget-object v10, Lvri;->b:Landroid/content/Context;

    .line 98
    invoke-static {v10}, Labyf;->a(Landroid/content/Context;)Z

    move-result v10

    .line 99
    invoke-static {v10}, Lvri;->c(Z)Z

    move-result v10

    if-eqz v10, :cond_12

    iget-object v10, v8, Labez;->f:Laaxl;

    .line 100
    invoke-interface {v10}, Laaxl;->size()I

    move-result v10

    if-lez v10, :cond_12

    iget-object v8, v8, Labez;->f:Laaxl;

    .line 101
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 102
    check-cast v10, Labcc;

    iget-object v11, v10, Labcc;->e:Laaxl;

    .line 103
    invoke-interface {v11}, Laaxl;->c()Z

    move-result v12

    if-nez v12, :cond_11

    .line 104
    invoke-static {v11}, Laaxe;->C(Laaxl;)Laaxl;

    move-result-object v11

    iput-object v11, v10, Labcc;->e:Laaxl;

    .line 105
    :cond_11
    invoke-interface {v8}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_1
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_12

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Ljava/lang/Integer;

    invoke-virtual {v11}, Ljava/lang/Integer;->intValue()I

    move-result v11

    iget-object v12, v10, Labcc;->e:Laaxl;

    .line 106
    invoke-interface {v12, v11}, Laaxl;->g(I)V

    goto :goto_1

    .line 107
    :cond_12
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 108
    check-cast v8, Labda;

    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v9

    check-cast v9, Labcc;

    .line 109
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v9, v8, Labda;->e:Labcc;

    iget v9, v8, Labda;->b:I

    or-int/2addr v9, v6

    iput v9, v8, Labda;->b:I

    :cond_13
    iget v8, v3, Labfp;->b:I

    and-int/lit8 v8, v8, 0x8

    if-eqz v8, :cond_15

    iget-object v8, v3, Labfp;->f:Labfq;

    if-nez v8, :cond_14

    .line 110
    sget-object v8, Labfq;->a:Labfq;

    .line 111
    :cond_14
    sget-object v9, Labdb;->a:Labdb;

    .line 112
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    move-result-object v9

    iget-boolean v10, v8, Labfq;->b:Z

    .line 113
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 114
    check-cast v11, Labdb;

    iput-boolean v10, v11, Labdb;->b:Z

    iget-boolean v8, v8, Labfq;->c:Z

    .line 115
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 116
    check-cast v10, Labdb;

    iput-boolean v8, v10, Labdb;->c:Z

    .line 117
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 118
    check-cast v8, Labda;

    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v9

    check-cast v9, Labdb;

    .line 119
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v9, v8, Labda;->f:Labdb;

    iget v9, v8, Labda;->b:I

    or-int/lit8 v9, v9, 0x8

    iput v9, v8, Labda;->b:I

    :cond_15
    iget-object v8, v3, Labfp;->g:Laaxu;

    .line 120
    invoke-interface {v8}, Laaxu;->size()I

    move-result v8

    if-lez v8, :cond_2f

    iget-object v8, v3, Labfp;->g:Laaxu;

    .line 121
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_2
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_2f

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Labfv;

    .line 122
    sget-object v10, Labde;->a:Labde;

    .line 123
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    move-result-object v10

    iget v11, v9, Labfv;->e:I

    .line 124
    invoke-virtual {v10}, Laawz;->O()V

    iget-object v12, v10, Laawz;->b:Laaxe;

    .line 125
    check-cast v12, Labde;

    iput v11, v12, Labde;->d:I

    iget-object v11, v9, Labfv;->f:Ljava/lang/String;

    .line 126
    invoke-virtual {v10}, Laawz;->O()V

    iget-object v12, v10, Laawz;->b:Laaxe;

    .line 127
    check-cast v12, Labde;

    .line 128
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v11, v12, Labde;->e:Ljava/lang/String;

    iget-object v11, v9, Labfv;->g:Ljava/lang/String;

    .line 129
    invoke-virtual {v10}, Laawz;->O()V

    iget-object v12, v10, Laawz;->b:Laaxe;

    .line 130
    check-cast v12, Labde;

    .line 131
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v11, v12, Labde;->f:Ljava/lang/String;

    iget v11, v9, Labfv;->i:I

    .line 132
    invoke-virtual {v10}, Laawz;->O()V

    iget-object v12, v10, Laawz;->b:Laaxe;

    .line 133
    check-cast v12, Labde;

    iput v11, v12, Labde;->h:I

    iget-boolean v11, v9, Labfv;->j:Z

    .line 134
    invoke-virtual {v10}, Laawz;->O()V

    iget-object v12, v10, Laawz;->b:Laaxe;

    .line 135
    check-cast v12, Labde;

    iput-boolean v11, v12, Labde;->i:Z

    iget-object v11, v9, Labfv;->h:Laaxu;

    .line 136
    invoke-interface {v11}, Laaxu;->size()I

    move-result v11

    if-lez v11, :cond_19

    iget-object v11, v9, Labfv;->h:Laaxu;

    .line 137
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v11

    :goto_3
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    if-eqz v12, :cond_19

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Labgh;

    .line 138
    sget-object v13, Labdu;->a:Labdu;

    .line 139
    invoke-virtual {v13}, Laaxe;->n()Laawz;

    move-result-object v13

    iget-object v14, v12, Labgh;->d:Ljava/lang/String;

    .line 140
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v15, v13, Laawz;->b:Laaxe;

    .line 141
    check-cast v15, Labdu;

    .line 142
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v14, v15, Labdu;->d:Ljava/lang/String;

    iget v14, v12, Labgh;->b:I

    if-ne v14, v5, :cond_17

    .line 143
    sget-object v14, Labdt;->a:Labdt;

    .line 144
    invoke-virtual {v14}, Laaxe;->n()Laawz;

    move-result-object v14

    iget v15, v12, Labgh;->b:I

    if-ne v15, v5, :cond_16

    iget-object v12, v12, Labgh;->c:Ljava/lang/Object;

    .line 145
    check-cast v12, Labgg;

    goto :goto_4

    .line 146
    :cond_16
    sget-object v12, Labgg;->a:Labgg;

    .line 147
    :goto_4
    iget v12, v12, Labgg;->b:I

    .line 148
    invoke-virtual {v14}, Laawz;->O()V

    iget-object v15, v14, Laawz;->b:Laaxe;

    .line 149
    check-cast v15, Labdt;

    iput v12, v15, Labdt;->b:I

    .line 150
    invoke-virtual {v13}, Laawz;->O()V

    iget-object v12, v13, Laawz;->b:Laaxe;

    .line 151
    check-cast v12, Labdu;

    invoke-virtual {v14}, Laawz;->J()Laaxe;

    move-result-object v14

    check-cast v14, Labdt;

    .line 152
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v14, v12, Labdu;->c:Ljava/lang/Object;

    iput v5, v12, Labdu;->b:I

    .line 153
    :cond_17
    invoke-virtual {v10}, Laawz;->O()V

    iget-object v12, v10, Laawz;->b:Laaxe;

    .line 154
    check-cast v12, Labde;

    invoke-virtual {v13}, Laawz;->J()Laaxe;

    move-result-object v13

    check-cast v13, Labdu;

    .line 155
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget-object v14, v12, Labde;->g:Laaxu;

    .line 156
    invoke-interface {v14}, Laaxu;->c()Z

    move-result v15

    if-nez v15, :cond_18

    .line 157
    invoke-static {v14}, Laaxe;->E(Laaxu;)Laaxu;

    move-result-object v14

    iput-object v14, v12, Labde;->g:Laaxu;

    :cond_18
    iget-object v12, v12, Labde;->g:Laaxu;

    .line 158
    invoke-interface {v12, v13}, Laaxu;->add(Ljava/lang/Object;)Z

    goto :goto_3

    .line 159
    :cond_19
    iget v11, v9, Labfv;->c:I

    const/4 v12, 0x3

    const/4 v13, 0x7

    const/4 v14, 0x6

    const/4 v15, 0x5

    if-eqz v11, :cond_1e

    if-eq v11, v6, :cond_1d

    if-eq v11, v15, :cond_1c

    if-eq v11, v14, :cond_1b

    if-eq v11, v13, :cond_1a

    const/16 v16, 0x0

    goto :goto_5

    :cond_1a
    move/from16 v16, v6

    goto :goto_5

    :cond_1b
    move/from16 v16, v12

    goto :goto_5

    :cond_1c
    move/from16 v16, v5

    goto :goto_5

    :cond_1d
    move/from16 v16, v4

    goto :goto_5

    :cond_1e
    move/from16 v16, v15

    :goto_5
    add-int/lit8 v6, v16, -0x1

    if-eqz v16, :cond_2e

    if-eqz v6, :cond_28

    if-eq v6, v4, :cond_24

    if-eq v6, v5, :cond_20

    if-ne v6, v12, :cond_2c

    if-ne v11, v13, :cond_1f

    .line 160
    iget-object v6, v9, Labfv;->d:Ljava/lang/Object;

    .line 161
    check-cast v6, Labfo;

    goto :goto_6

    .line 162
    :cond_1f
    sget-object v6, Labfo;->a:Labfo;

    .line 163
    :goto_6
    sget-object v9, Labcz;->a:Labcz;

    .line 164
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    move-result-object v9

    iget-object v11, v6, Labfo;->b:Ljava/lang/String;

    .line 165
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v12, v9, Laawz;->b:Laaxe;

    .line 166
    check-cast v12, Labcz;

    .line 167
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v11, v12, Labcz;->b:Ljava/lang/String;

    iget-object v6, v6, Labfo;->c:Ljava/lang/String;

    .line 168
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 169
    check-cast v11, Labcz;

    .line 170
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v6, v11, Labcz;->c:Ljava/lang/String;

    .line 171
    invoke-virtual {v10}, Laawz;->O()V

    iget-object v6, v10, Laawz;->b:Laaxe;

    .line 172
    check-cast v6, Labde;

    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v9

    check-cast v9, Labcz;

    .line 173
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v9, v6, Labde;->c:Ljava/lang/Object;

    iput v13, v6, Labde;->b:I

    goto/16 :goto_a

    :cond_20
    if-ne v11, v14, :cond_21

    .line 174
    iget-object v6, v9, Labfv;->d:Ljava/lang/Object;

    .line 175
    check-cast v6, Labfx;

    goto :goto_7

    .line 176
    :cond_21
    sget-object v6, Labfx;->a:Labfx;

    .line 177
    :goto_7
    sget-object v9, Labdf;->a:Labdf;

    .line 178
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    move-result-object v9

    iget v11, v6, Labfx;->b:I

    .line 179
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v12, v9, Laawz;->b:Laaxe;

    .line 180
    check-cast v12, Labdf;

    iput v11, v12, Labdf;->b:I

    iget v11, v6, Labfx;->c:I

    .line 181
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v12, v9, Laawz;->b:Laaxe;

    .line 182
    check-cast v12, Labdf;

    iput v11, v12, Labdf;->c:I

    iget-object v11, v6, Labfx;->e:Ljava/lang/String;

    .line 183
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v12, v9, Laawz;->b:Laaxe;

    .line 184
    check-cast v12, Labdf;

    .line 185
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v11, v12, Labdf;->e:Ljava/lang/String;

    iget-object v11, v6, Labfx;->f:Ljava/lang/String;

    .line 186
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v12, v9, Laawz;->b:Laaxe;

    .line 187
    check-cast v12, Labdf;

    .line 188
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v11, v12, Labdf;->f:Ljava/lang/String;

    iget-object v11, v6, Labfx;->d:Laaxl;

    .line 189
    invoke-interface {v11}, Laaxl;->size()I

    move-result v11

    if-lez v11, :cond_23

    iget-object v6, v6, Labfx;->d:Laaxl;

    .line 190
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 191
    check-cast v11, Labdf;

    iget-object v12, v11, Labdf;->d:Laaxl;

    .line 192
    invoke-interface {v12}, Laaxl;->c()Z

    move-result v13

    if-nez v13, :cond_22

    .line 193
    invoke-static {v12}, Laaxe;->C(Laaxl;)Laaxl;

    move-result-object v12

    iput-object v12, v11, Labdf;->d:Laaxl;

    :cond_22
    iget-object v11, v11, Labdf;->d:Laaxl;

    .line 194
    invoke-static {v6, v11}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 195
    :cond_23
    invoke-virtual {v10}, Laawz;->O()V

    iget-object v6, v10, Laawz;->b:Laaxe;

    .line 196
    check-cast v6, Labde;

    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v9

    check-cast v9, Labdf;

    .line 197
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v9, v6, Labde;->c:Ljava/lang/Object;

    iput v14, v6, Labde;->b:I

    goto/16 :goto_a

    :cond_24
    if-ne v11, v15, :cond_25

    .line 198
    iget-object v6, v9, Labfv;->d:Ljava/lang/Object;

    .line 199
    check-cast v6, Labfn;

    goto :goto_8

    .line 200
    :cond_25
    sget-object v6, Labfn;->a:Labfn;

    .line 201
    :goto_8
    sget-object v9, Labcy;->a:Labcy;

    .line 202
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    move-result-object v9

    iget v11, v6, Labfn;->b:I

    and-int/2addr v11, v4

    if-eqz v11, :cond_27

    iget-object v6, v6, Labfn;->c:Laben;

    if-nez v6, :cond_26

    .line 203
    sget-object v6, Laben;->a:Laben;

    .line 204
    :cond_26
    invoke-static {v6}, Lswj;->x(Laben;)Labbt;

    move-result-object v6

    .line 205
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 206
    check-cast v11, Labcy;

    .line 207
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v6, v11, Labcy;->c:Labbt;

    iget v6, v11, Labcy;->b:I

    or-int/2addr v6, v4

    iput v6, v11, Labcy;->b:I

    .line 208
    :cond_27
    invoke-virtual {v10}, Laawz;->O()V

    iget-object v6, v10, Laawz;->b:Laaxe;

    .line 209
    check-cast v6, Labde;

    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v9

    check-cast v9, Labcy;

    .line 210
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v9, v6, Labde;->c:Ljava/lang/Object;

    iput v15, v6, Labde;->b:I

    goto :goto_a

    :cond_28
    const/4 v6, 0x4

    if-ne v11, v6, :cond_29

    .line 211
    iget-object v6, v9, Labfv;->d:Ljava/lang/Object;

    .line 212
    check-cast v6, Labgf;

    goto :goto_9

    .line 213
    :cond_29
    sget-object v6, Labgf;->a:Labgf;

    .line 214
    :goto_9
    sget-object v9, Labdn;->a:Labdn;

    .line 215
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    move-result-object v9

    iget v11, v6, Labgf;->d:I

    .line 216
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v12, v9, Laawz;->b:Laaxe;

    .line 217
    check-cast v12, Labdn;

    iput v11, v12, Labdn;->d:I

    iget v11, v6, Labgf;->b:I

    and-int/2addr v11, v4

    if-eqz v11, :cond_2b

    iget-object v6, v6, Labgf;->c:Laben;

    if-nez v6, :cond_2a

    .line 218
    sget-object v6, Laben;->a:Laben;

    .line 219
    :cond_2a
    invoke-static {v6}, Lswj;->x(Laben;)Labbt;

    move-result-object v6

    .line 220
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 221
    check-cast v11, Labdn;

    .line 222
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v6, v11, Labdn;->c:Labbt;

    iget v6, v11, Labdn;->b:I

    or-int/2addr v6, v4

    iput v6, v11, Labdn;->b:I

    .line 223
    :cond_2b
    invoke-virtual {v10}, Laawz;->O()V

    iget-object v6, v10, Laawz;->b:Laaxe;

    .line 224
    check-cast v6, Labde;

    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v9

    check-cast v9, Labdn;

    .line 225
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v9, v6, Labde;->c:Ljava/lang/Object;

    const/4 v9, 0x4

    iput v9, v6, Labde;->b:I

    .line 226
    :cond_2c
    :goto_a
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v6, v7, Laawz;->b:Laaxe;

    .line 227
    check-cast v6, Labda;

    invoke-virtual {v10}, Laawz;->J()Laaxe;

    move-result-object v9

    check-cast v9, Labde;

    .line 228
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget-object v10, v6, Labda;->g:Laaxu;

    .line 229
    invoke-interface {v10}, Laaxu;->c()Z

    move-result v11

    if-nez v11, :cond_2d

    .line 230
    invoke-static {v10}, Laaxe;->E(Laaxu;)Laaxu;

    move-result-object v10

    iput-object v10, v6, Labda;->g:Laaxu;

    :cond_2d
    iget-object v6, v6, Labda;->g:Laaxu;

    .line 231
    invoke-interface {v6, v9}, Laaxu;->add(Ljava/lang/Object;)Z

    const/4 v6, 0x4

    goto/16 :goto_2

    :cond_2e
    const/4 v0, 0x0

    .line 232
    throw v0

    .line 233
    :cond_2f
    iget-object v4, v3, Labfp;->h:Laaxl;

    .line 234
    invoke-interface {v4}, Laaxl;->size()I

    move-result v4

    if-lez v4, :cond_31

    iget-object v3, v3, Labfp;->h:Laaxl;

    .line 235
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v3

    :goto_b
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_31

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Integer;

    .line 236
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    move-result v4

    .line 237
    invoke-virtual {v7}, Laawz;->O()V

    iget-object v6, v7, Laawz;->b:Laaxe;

    .line 238
    check-cast v6, Labda;

    iget-object v8, v6, Labda;->h:Laaxl;

    .line 239
    invoke-interface {v8}, Laaxl;->c()Z

    move-result v9

    if-nez v9, :cond_30

    .line 240
    invoke-static {v8}, Laaxe;->C(Laaxl;)Laaxl;

    move-result-object v8

    iput-object v8, v6, Labda;->h:Laaxl;

    :cond_30
    iget-object v6, v6, Labda;->h:Laaxl;

    .line 241
    invoke-interface {v6, v4}, Laaxl;->g(I)V

    goto :goto_b

    .line 242
    :cond_31
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 243
    check-cast v3, Labds;

    invoke-virtual {v7}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Labda;

    .line 244
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v3, Labds;->d:Labda;

    iget v4, v3, Labds;->b:I

    or-int/2addr v4, v5

    iput v4, v3, Labds;->b:I

    :cond_32
    iget-object v3, v1, Label;->f:Laaxu;

    .line 245
    invoke-interface {v3}, Laaxu;->size()I

    move-result v3

    if-lez v3, :cond_35

    iget-object v1, v1, Label;->f:Laaxu;

    .line 246
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_c
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_35

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/String;

    .line 247
    invoke-virtual {v3}, Ljava/lang/String;->hashCode()I

    move-result v4

    sparse-switch v4, :sswitch_data_0

    goto :goto_d

    .line 248
    :sswitch_0
    const-string v4, "TRIGGER_ID_NOT_SET"

    .line 249
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_33

    .line 250
    sget-object v3, Labdr;->e:Labdr;

    goto :goto_e

    .line 251
    :sswitch_1
    const-string v4, "NO_AVAILABLE_SURVEY"

    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_33

    .line 252
    sget-object v3, Labdr;->d:Labdr;

    goto :goto_e

    .line 253
    :sswitch_2
    const-string v4, "BACKEND_TIMEOUT"

    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_33

    .line 254
    sget-object v3, Labdr;->b:Labdr;

    goto :goto_e

    .line 255
    :sswitch_3
    const-string v4, "UNSUPPORTED_CRONET_ENGINE"

    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_33

    .line 256
    sget-object v3, Labdr;->f:Labdr;

    goto :goto_e

    .line 257
    :sswitch_4
    const-string v4, "FAILED_TO_FETCH_SURVEY"

    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_33

    .line 258
    sget-object v3, Labdr;->c:Labdr;

    goto :goto_e

    .line 259
    :cond_33
    :goto_d
    sget-object v3, Labdr;->a:Labdr;

    .line 260
    :goto_e
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 261
    check-cast v4, Labds;

    .line 262
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget-object v6, v4, Labds;->f:Laaxl;

    .line 263
    invoke-interface {v6}, Laaxl;->c()Z

    move-result v7

    if-nez v7, :cond_34

    .line 264
    invoke-static {v6}, Laaxe;->C(Laaxl;)Laaxl;

    move-result-object v6

    iput-object v6, v4, Labds;->f:Laaxl;

    :cond_34
    iget-object v4, v4, Labds;->f:Laaxl;

    .line 265
    invoke-virtual {v3}, Labdr;->a()I

    move-result v3

    invoke-interface {v4, v3}, Laaxl;->g(I)V

    goto :goto_c

    .line 266
    :cond_35
    invoke-static {}, Lvrj;->a()Lvrj;

    move-result-object v6

    .line 267
    sget-object v1, Labco;->a:Labco;

    .line 268
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    .line 269
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 270
    check-cast v3, Labco;

    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Labdq;

    .line 271
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v3, Labco;->c:Ljava/lang/Object;

    iput v5, v3, Labco;->b:I

    .line 272
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 273
    check-cast v2, Labco;

    invoke-virtual {v0}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Labds;

    .line 274
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v2, Labco;->e:Ljava/lang/Object;

    const/4 v9, 0x4

    iput v9, v2, Labco;->d:I

    .line 275
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v0

    move-object v7, v0

    check-cast v7, Labco;

    .line 276
    invoke-virtual/range {p2 .. p2}, Ladnf;->b()Laazg;

    move-result-object v8

    .line 277
    invoke-virtual/range {p2 .. p2}, Ladnf;->a()Laawq;

    move-result-object v9

    move-object/from16 v10, p3

    move-object/from16 v11, p4

    .line 278
    invoke-virtual/range {v6 .. v11}, Lvrj;->b(Labco;Laazg;Laawq;Landroid/content/Context;Ljava/lang/String;)V

    :cond_36
    return-void

    :sswitch_data_0
    .sparse-switch
        -0x7bc6f41f -> :sswitch_4
        -0x7a9a63a6 -> :sswitch_3
        -0x738ba18a -> :sswitch_2
        0x5e0a506e -> :sswitch_1
        0x7bc27699 -> :sswitch_0
    .end sparse-switch
.end method

.method public static l(Ladnf;Landroid/content/Context;Ljava/lang/String;)V
    .locals 6

    .line 1
    sget-object v0, Lvri;->c:Lswj;

    .line 2
    .line 3
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v0}, Labxh;->a(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-static {v0}, Lvri;->c(Z)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {}, Lvrj;->a()Lvrj;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sget-object v1, Labdx;->a:Labdx;

    .line 20
    .line 21
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {v1}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast v2, Labdx;

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-static {v3}, La;->ar(I)I

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    iput v3, v2, Labdx;->b:I

    .line 38
    .line 39
    invoke-virtual {v1}, Laawz;->O()V

    .line 40
    .line 41
    .line 42
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 43
    .line 44
    check-cast v2, Labdx;

    .line 45
    .line 46
    const/4 v3, 0x6

    .line 47
    invoke-static {v3}, La;->ao(I)I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    iput v3, v2, Labdx;->c:I

    .line 52
    .line 53
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    check-cast v1, Labdx;

    .line 58
    .line 59
    invoke-virtual {p0}, Ladnf;->b()Laazg;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    invoke-virtual {p0}, Ladnf;->a()Laawq;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    move-object v4, p1

    .line 68
    move-object v5, p2

    .line 69
    invoke-virtual/range {v0 .. v5}, Lvrj;->d(Labdx;Laazg;Laawq;Landroid/content/Context;Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    :cond_0
    return-void
.end method

.method public static m(Ladnf;Landroid/content/Context;Ljava/lang/String;)V
    .locals 6

    .line 1
    sget-object v0, Lvri;->c:Lswj;

    .line 2
    .line 3
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v0}, Labxh;->a(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-static {v0}, Lvri;->c(Z)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {}, Lvrj;->a()Lvrj;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sget-object v1, Labdx;->a:Labdx;

    .line 20
    .line 21
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {v1}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast v2, Labdx;

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-static {v3}, La;->ar(I)I

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    iput v3, v2, Labdx;->b:I

    .line 38
    .line 39
    invoke-virtual {v1}, Laawz;->O()V

    .line 40
    .line 41
    .line 42
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 43
    .line 44
    check-cast v2, Labdx;

    .line 45
    .line 46
    const/16 v3, 0x8

    .line 47
    .line 48
    invoke-static {v3}, La;->ao(I)I

    .line 49
    .line 50
    .line 51
    move-result v3

    .line 52
    iput v3, v2, Labdx;->c:I

    .line 53
    .line 54
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    check-cast v1, Labdx;

    .line 59
    .line 60
    invoke-virtual {p0}, Ladnf;->b()Laazg;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    invoke-virtual {p0}, Ladnf;->a()Laawq;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    move-object v4, p1

    .line 69
    move-object v5, p2

    .line 70
    invoke-virtual/range {v0 .. v5}, Lvrj;->d(Labdx;Laazg;Laawq;Landroid/content/Context;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    :cond_0
    return-void
.end method

.method public static n(Ladnf;Landroid/content/Context;Ljava/lang/String;)V
    .locals 6

    .line 1
    sget-object v0, Lvri;->c:Lswj;

    .line 2
    .line 3
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v0}, Labxh;->a(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-static {v0}, Lvri;->c(Z)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {}, Lvrj;->a()Lvrj;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sget-object v1, Labdx;->a:Labdx;

    .line 20
    .line 21
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {v1}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast v2, Labdx;

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-static {v3}, La;->ar(I)I

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    iput v3, v2, Labdx;->b:I

    .line 38
    .line 39
    invoke-virtual {v1}, Laawz;->O()V

    .line 40
    .line 41
    .line 42
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 43
    .line 44
    check-cast v2, Labdx;

    .line 45
    .line 46
    const/4 v3, 0x7

    .line 47
    invoke-static {v3}, La;->ao(I)I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    iput v3, v2, Labdx;->c:I

    .line 52
    .line 53
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    check-cast v1, Labdx;

    .line 58
    .line 59
    invoke-virtual {p0}, Ladnf;->b()Laazg;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    invoke-virtual {p0}, Ladnf;->a()Laawq;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    move-object v4, p1

    .line 68
    move-object v5, p2

    .line 69
    invoke-virtual/range {v0 .. v5}, Lvrj;->d(Labdx;Laazg;Laawq;Landroid/content/Context;Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    :cond_0
    return-void
.end method

.method public static o(Landroid/widget/EditText;Landroid/widget/TextView;)V
    .locals 1

    .line 1
    new-instance v0, Lvrh;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1}, Lvrh;-><init>(Landroid/widget/EditText;Landroid/widget/TextView;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0, v0}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public static p(Landroid/graphics/drawable/Drawable;Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->getConstantState()Landroid/graphics/drawable/Drawable$ConstantState;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/Drawable$ConstantState;->newDrawable(Landroid/content/res/Resources;)Landroid/graphics/drawable/Drawable;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    sget-object p1, Landroid/graphics/PorterDuff$Mode;->SRC_ATOP:Landroid/graphics/PorterDuff$Mode;

    .line 18
    .line 19
    invoke-virtual {p0, p2, p1}, Landroid/graphics/drawable/Drawable;->setColorFilter(ILandroid/graphics/PorterDuff$Mode;)V

    .line 20
    .line 21
    .line 22
    return-object p0
.end method

.method public static q(Landroid/content/Context;Ljava/lang/String;Landroid/os/Bundle;)Ljava/util/List;
    .locals 17

    .line 1
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static/range {p0 .. p0}, Lvrk;->d(Landroid/content/Context;)Labeu;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object v2, v1, Labeu;->c:Labes;

    .line 10
    .line 11
    if-nez v2, :cond_0

    .line 12
    .line 13
    sget-object v2, Labes;->a:Labes;

    .line 14
    .line 15
    :cond_0
    iget-object v3, v2, Labes;->e:Laawq;

    .line 16
    .line 17
    if-nez v3, :cond_1

    .line 18
    .line 19
    sget-object v3, Laawq;->a:Laawq;

    .line 20
    .line 21
    :cond_1
    iget-object v4, v2, Labes;->c:Labeq;

    .line 22
    .line 23
    if-nez v4, :cond_2

    .line 24
    .line 25
    sget-object v4, Labeq;->a:Labeq;

    .line 26
    .line 27
    :cond_2
    iget-object v2, v2, Labes;->d:Laber;

    .line 28
    .line 29
    if-nez v2, :cond_3

    .line 30
    .line 31
    sget-object v2, Laber;->a:Laber;

    .line 32
    .line 33
    :cond_3
    iget-object v1, v1, Labeu;->d:Labet;

    .line 34
    .line 35
    if-nez v1, :cond_4

    .line 36
    .line 37
    sget-object v1, Labet;->a:Labet;

    .line 38
    .line 39
    :cond_4
    new-instance v5, Ljava/util/ArrayList;

    .line 40
    .line 41
    const/16 v6, 0xf

    .line 42
    .line 43
    invoke-direct {v5, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 44
    .line 45
    .line 46
    sget-object v6, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 47
    .line 48
    iget-wide v7, v3, Laawq;->b:J

    .line 49
    .line 50
    invoke-virtual {v6, v7, v8}, Ljava/util/concurrent/TimeUnit;->toNanos(J)J

    .line 51
    .line 52
    .line 53
    move-result-wide v6

    .line 54
    iget v3, v3, Laawq;->c:I

    .line 55
    .line 56
    int-to-long v8, v3

    .line 57
    add-long/2addr v6, v8

    .line 58
    const v3, 0x7f1410d5

    .line 59
    .line 60
    .line 61
    move-object/from16 v8, p1

    .line 62
    .line 63
    invoke-static {v3, v8, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 64
    .line 65
    .line 66
    sget-object v3, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 67
    .line 68
    const-wide v8, 0x34630b8a000L

    .line 69
    .line 70
    .line 71
    .line 72
    .line 73
    div-long v8, v6, v8

    .line 74
    .line 75
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 76
    .line 77
    .line 78
    move-result-object v3

    .line 79
    const/4 v10, 0x3

    .line 80
    new-array v11, v10, [Ljava/lang/Object;

    .line 81
    .line 82
    const/4 v12, 0x0

    .line 83
    aput-object v3, v11, v12

    .line 84
    .line 85
    sget-object v3, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 86
    .line 87
    const-wide v13, 0xdf8475800L

    .line 88
    .line 89
    .line 90
    .line 91
    .line 92
    div-long v13, v6, v13

    .line 93
    .line 94
    sget-object v3, Ljava/util/concurrent/TimeUnit;->HOURS:Ljava/util/concurrent/TimeUnit;

    .line 95
    .line 96
    sget-object v15, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 97
    .line 98
    invoke-virtual {v3, v8, v9}, Ljava/util/concurrent/TimeUnit;->toMinutes(J)J

    .line 99
    .line 100
    .line 101
    move-result-wide v8

    .line 102
    sub-long v8, v13, v8

    .line 103
    .line 104
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 105
    .line 106
    .line 107
    move-result-object v3

    .line 108
    const/4 v8, 0x1

    .line 109
    aput-object v3, v11, v8

    .line 110
    .line 111
    sget-object v3, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 112
    .line 113
    const-wide/32 v15, 0x3b9aca00

    .line 114
    .line 115
    .line 116
    div-long/2addr v6, v15

    .line 117
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 118
    .line 119
    sget-object v9, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 120
    .line 121
    invoke-virtual {v3, v13, v14}, Ljava/util/concurrent/TimeUnit;->toSeconds(J)J

    .line 122
    .line 123
    .line 124
    move-result-wide v13

    .line 125
    sub-long/2addr v6, v13

    .line 126
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    const/4 v6, 0x2

    .line 131
    aput-object v3, v11, v6

    .line 132
    .line 133
    const-string v3, "%02d:%02d:%02d"

    .line 134
    .line 135
    invoke-static {v3, v11}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v3

    .line 139
    const v7, 0x7f1410f3

    .line 140
    .line 141
    .line 142
    invoke-static {v7, v3, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 143
    .line 144
    .line 145
    const v3, 0x7f1410f5

    .line 146
    .line 147
    .line 148
    iget-object v7, v4, Labeq;->b:Ljava/lang/String;

    .line 149
    .line 150
    invoke-static {v3, v7, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 151
    .line 152
    .line 153
    const v3, 0x7f1410f4

    .line 154
    .line 155
    .line 156
    iget-object v4, v4, Labeq;->c:Ljava/lang/String;

    .line 157
    .line 158
    invoke-static {v3, v4, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 159
    .line 160
    .line 161
    const v3, 0x7f1410d4

    .line 162
    .line 163
    .line 164
    iget-object v4, v2, Laber;->b:Ljava/lang/String;

    .line 165
    .line 166
    invoke-static {v3, v4, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 167
    .line 168
    .line 169
    const v3, 0x7f1410d1

    .line 170
    .line 171
    .line 172
    iget-object v4, v2, Laber;->c:Ljava/lang/String;

    .line 173
    .line 174
    invoke-static {v3, v4, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 175
    .line 176
    .line 177
    const v3, 0x7f1410e5

    .line 178
    .line 179
    .line 180
    iget-object v4, v2, Laber;->e:Ljava/lang/String;

    .line 181
    .line 182
    invoke-static {v3, v4, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 183
    .line 184
    .line 185
    const v3, 0x7f1410ce

    .line 186
    .line 187
    .line 188
    iget-object v4, v2, Laber;->f:Ljava/lang/String;

    .line 189
    .line 190
    invoke-static {v3, v4, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 191
    .line 192
    .line 193
    const v3, 0x7f1410cd

    .line 194
    .line 195
    .line 196
    iget-object v4, v2, Laber;->g:Ljava/lang/String;

    .line 197
    .line 198
    invoke-static {v3, v4, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 199
    .line 200
    .line 201
    const v3, 0x7f1410cf

    .line 202
    .line 203
    .line 204
    iget-object v4, v2, Laber;->h:Ljava/lang/String;

    .line 205
    .line 206
    invoke-static {v3, v4, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 207
    .line 208
    .line 209
    const v3, 0x7f1410d9

    .line 210
    .line 211
    .line 212
    iget-object v4, v2, Laber;->i:Ljava/lang/String;

    .line 213
    .line 214
    invoke-static {v3, v4, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 215
    .line 216
    .line 217
    iget v2, v2, Laber;->d:I

    .line 218
    .line 219
    invoke-static {v2}, La;->au(I)I

    .line 220
    .line 221
    .line 222
    move-result v2

    .line 223
    const/4 v3, 0x4

    .line 224
    const-string v4, "UNRECOGNIZED"

    .line 225
    .line 226
    if-eqz v2, :cond_5

    .line 227
    .line 228
    if-eq v2, v6, :cond_8

    .line 229
    .line 230
    if-eq v2, v10, :cond_7

    .line 231
    .line 232
    if-eq v2, v3, :cond_6

    .line 233
    .line 234
    :cond_5
    move-object v2, v4

    .line 235
    goto :goto_0

    .line 236
    :cond_6
    const-string v2, "OS_TYPE_IOS"

    .line 237
    .line 238
    goto :goto_0

    .line 239
    :cond_7
    const-string v2, "OS_TYPE_ANDROID"

    .line 240
    .line 241
    goto :goto_0

    .line 242
    :cond_8
    const-string v2, "OS_TYPE_UNKNOWN"

    .line 243
    .line 244
    :goto_0
    const v7, 0x7f1410e4

    .line 245
    .line 246
    .line 247
    invoke-static {v7, v2, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 248
    .line 249
    .line 250
    iget v2, v1, Labet;->b:I

    .line 251
    .line 252
    invoke-static {v2}, La;->aw(I)I

    .line 253
    .line 254
    .line 255
    move-result v2

    .line 256
    if-eqz v2, :cond_c

    .line 257
    .line 258
    if-eq v2, v6, :cond_b

    .line 259
    .line 260
    if-eq v2, v10, :cond_a

    .line 261
    .line 262
    if-eq v2, v3, :cond_9

    .line 263
    .line 264
    const/4 v3, 0x5

    .line 265
    if-ne v2, v3, :cond_c

    .line 266
    .line 267
    const-string v4, "PLATFORM_IOS"

    .line 268
    .line 269
    goto :goto_1

    .line 270
    :cond_9
    const-string v4, "PLATFORM_ANDROID"

    .line 271
    .line 272
    goto :goto_1

    .line 273
    :cond_a
    const-string v4, "PLATFORM_WEB"

    .line 274
    .line 275
    goto :goto_1

    .line 276
    :cond_b
    const-string v4, "PLATFORM_UNKNOWN"

    .line 277
    .line 278
    :cond_c
    :goto_1
    const v2, 0x7f1410e7

    .line 279
    .line 280
    .line 281
    invoke-static {v2, v4, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 282
    .line 283
    .line 284
    const v2, 0x7f1410dc

    .line 285
    .line 286
    .line 287
    iget-object v1, v1, Labet;->c:Ljava/lang/String;

    .line 288
    .line 289
    invoke-static {v2, v1, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 290
    .line 291
    .line 292
    new-instance v1, Ljava/lang/StringBuilder;

    .line 293
    .line 294
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 295
    .line 296
    .line 297
    invoke-virtual/range {p2 .. p2}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 298
    .line 299
    .line 300
    move-result-object v2

    .line 301
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 302
    .line 303
    .line 304
    move-result-object v2

    .line 305
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 306
    .line 307
    .line 308
    move-result v3

    .line 309
    if-eqz v3, :cond_d

    .line 310
    .line 311
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    move-result-object v3

    .line 315
    check-cast v3, Ljava/lang/String;

    .line 316
    .line 317
    const v4, 0x7f1410eb

    .line 318
    .line 319
    .line 320
    move-object/from16 v7, p0

    .line 321
    .line 322
    invoke-virtual {v7, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 323
    .line 324
    .line 325
    move-result-object v4

    .line 326
    new-array v9, v10, [Ljava/lang/Object;

    .line 327
    .line 328
    aput-object v4, v9, v8

    .line 329
    .line 330
    move-object/from16 v4, p2

    .line 331
    .line 332
    invoke-virtual {v4, v3}, Landroid/os/Bundle;->get(Ljava/lang/String;)Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    move-result-object v11

    .line 336
    aput-object v3, v9, v12

    .line 337
    .line 338
    aput-object v11, v9, v6

    .line 339
    .line 340
    const-string v3, "%s %s %s\n"

    .line 341
    .line 342
    invoke-static {v3, v9}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 343
    .line 344
    .line 345
    move-result-object v3

    .line 346
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 347
    .line 348
    .line 349
    goto :goto_2

    .line 350
    :cond_d
    const v2, 0x7f1410d0

    .line 351
    .line 352
    .line 353
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 354
    .line 355
    .line 356
    move-result-object v1

    .line 357
    invoke-static {v2, v1, v5, v0}, Lswj;->y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V

    .line 358
    .line 359
    .line 360
    return-object v5
.end method

.method public static r(Landroid/view/View;Lwdf;)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lcom/google/android/material/focus/FocusRingDrawable;->b(Landroid/graphics/drawable/Drawable;)Lcom/google/android/material/focus/FocusRingDrawable;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-nez v1, :cond_3

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    move-object v1, v0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    new-instance v1, Landroid/graphics/drawable/ColorDrawable;

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    invoke-direct {v1, v2}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    .line 19
    .line 20
    .line 21
    :goto_0
    const/4 v2, 0x0

    .line 22
    invoke-virtual {p0, v2}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-static {v2, v1}, Lcom/google/android/material/focus/FocusRingDrawable;->a(Landroid/content/Context;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    instance-of v2, v1, Lcom/google/android/material/focus/FocusRingDrawable;

    .line 34
    .line 35
    if-eqz v2, :cond_2

    .line 36
    .line 37
    move-object v0, v1

    .line 38
    check-cast v0, Lcom/google/android/material/focus/FocusRingDrawable;

    .line 39
    .line 40
    if-eqz p1, :cond_1

    .line 41
    .line 42
    invoke-virtual {v0, p1}, Lcom/google/android/material/focus/FocusRingDrawable;->e(Lwdd;)V

    .line 43
    .line 44
    .line 45
    :cond_1
    invoke-virtual {p0, v1}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 46
    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_2
    invoke-virtual {p0, v0}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 50
    .line 51
    .line 52
    :cond_3
    :goto_1
    return-void
.end method

.method public static s(Landroid/app/Activity;Landroid/widget/TextView;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lvrg;)V
    .locals 7

    .line 1
    invoke-virtual {p0}, Landroid/app/Activity;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-wide v1, Lvrk;->a:J

    .line 6
    .line 7
    new-instance v1, Luwp;

    .line 8
    .line 9
    const/4 v2, 0x6

    .line 10
    invoke-direct {v1, p0, v2}, Luwp;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    invoke-static {v1}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Landroid/app/UiModeManager;

    .line 22
    .line 23
    invoke-virtual {v1}, Landroid/app/UiModeManager;->getCurrentModeType()I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    const/4 v2, 0x0

    .line 28
    const/4 v3, 0x3

    .line 29
    if-ne v1, v3, :cond_0

    .line 30
    .line 31
    const p2, 0x7f1410db

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0, p2}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p2

    .line 38
    invoke-virtual {p1, p2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    const v1, 0x7f1410cb

    .line 43
    .line 44
    .line 45
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    const v4, 0x7f1410e8

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0, v4}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v4

    .line 56
    const v5, 0x7f1410f1

    .line 57
    .line 58
    .line 59
    invoke-virtual {v0, v5}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    new-array v3, v3, [Ljava/lang/Object;

    .line 64
    .line 65
    aput-object v1, v3, v2

    .line 66
    .line 67
    const/4 v6, 0x1

    .line 68
    aput-object v4, v3, v6

    .line 69
    .line 70
    const/4 v6, 0x2

    .line 71
    aput-object v5, v3, v6

    .line 72
    .line 73
    const v6, 0x7f1410da

    .line 74
    .line 75
    .line 76
    invoke-virtual {v0, v6, v3}, Landroid/content/res/Resources;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    if-eqz p3, :cond_1

    .line 81
    .line 82
    const-string v3, "Google"

    .line 83
    .line 84
    invoke-virtual {v0, v3, p3}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    :cond_1
    new-instance p3, Landroid/text/SpannableString;

    .line 89
    .line 90
    invoke-direct {p3, v0}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 91
    .line 92
    .line 93
    new-instance v0, Lvrd;

    .line 94
    .line 95
    invoke-direct {v0, p6}, Lvrd;-><init>(Lvrg;)V

    .line 96
    .line 97
    .line 98
    invoke-static {p3, v1, v0}, Lswj;->z(Landroid/text/Spannable;Ljava/lang/String;Landroid/text/style/ClickableSpan;)V

    .line 99
    .line 100
    .line 101
    new-instance p6, Lvre;

    .line 102
    .line 103
    invoke-direct {p6, p4, p0, p2}, Lvre;-><init>(Ljava/lang/String;Landroid/app/Activity;Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    invoke-static {p3, v4, p6}, Lswj;->z(Landroid/text/Spannable;Ljava/lang/String;Landroid/text/style/ClickableSpan;)V

    .line 107
    .line 108
    .line 109
    new-instance p4, Lvrf;

    .line 110
    .line 111
    invoke-direct {p4, p0, p5, p2}, Lvrf;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    invoke-static {p3, v5, p4}, Lswj;->z(Landroid/text/Spannable;Ljava/lang/String;Landroid/text/style/ClickableSpan;)V

    .line 115
    .line 116
    .line 117
    invoke-static {}, Landroid/text/method/LinkMovementMethod;->getInstance()Landroid/text/method/MovementMethod;

    .line 118
    .line 119
    .line 120
    move-result-object p2

    .line 121
    invoke-virtual {p1, p2}, Landroid/widget/TextView;->setMovementMethod(Landroid/text/method/MovementMethod;)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {p1, p3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 125
    .line 126
    .line 127
    :goto_0
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 128
    .line 129
    .line 130
    move-result-object p2

    .line 131
    :goto_1
    if-eqz p2, :cond_3

    .line 132
    .line 133
    instance-of p3, p2, Lcom/google/android/material/card/MaterialCardView;

    .line 134
    .line 135
    if-eqz p3, :cond_2

    .line 136
    .line 137
    check-cast p2, Lcom/google/android/material/card/MaterialCardView;

    .line 138
    .line 139
    iget-object p2, p2, Lcom/google/android/material/card/MaterialCardView;->f:Lvwm;

    .line 140
    .line 141
    iget-object p2, p2, Lvwm;->d:Lwcw;

    .line 142
    .line 143
    invoke-virtual {p2}, Lwcw;->u()F

    .line 144
    .line 145
    .line 146
    move-result p2

    .line 147
    goto :goto_2

    .line 148
    :cond_2
    invoke-interface {p2}, Landroid/view/ViewParent;->getParent()Landroid/view/ViewParent;

    .line 149
    .line 150
    .line 151
    move-result-object p2

    .line 152
    goto :goto_1

    .line 153
    :cond_3
    const/4 p2, 0x0

    .line 154
    :goto_2
    new-instance p3, Lwde;

    .line 155
    .line 156
    invoke-direct {p3}, Lwde;-><init>()V

    .line 157
    .line 158
    .line 159
    invoke-virtual {p3, p2}, Lwde;->a(F)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {p3, p2}, Lwde;->b(F)V

    .line 163
    .line 164
    .line 165
    new-instance p2, Lwdf;

    .line 166
    .line 167
    invoke-direct {p2, p3}, Lwdf;-><init>(Lwde;)V

    .line 168
    .line 169
    .line 170
    invoke-static {p1, p2}, Lswj;->r(Landroid/view/View;Lwdf;)V

    .line 171
    .line 172
    .line 173
    sget-object p2, Lvri;->c:Lswj;

    .line 174
    .line 175
    sget-object p2, Lvri;->b:Landroid/content/Context;

    .line 176
    .line 177
    sget-object p3, Labyj;->a:Labyj;

    .line 178
    .line 179
    iget-object p3, p3, Labyj;->b:Labyk;

    .line 180
    .line 181
    sget-object p3, Labyk;->d:Lveg;

    .line 182
    .line 183
    invoke-virtual {p3, p2}, Lveg;->k(Landroid/content/Context;)Z

    .line 184
    .line 185
    .line 186
    move-result p2

    .line 187
    invoke-static {p2}, Lvri;->c(Z)Z

    .line 188
    .line 189
    .line 190
    move-result p2

    .line 191
    if-eqz p2, :cond_6

    .line 192
    .line 193
    invoke-virtual {p0}, Landroid/app/Activity;->getPackageName()Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    sget-object p2, Lvri;->c:Lswj;

    .line 198
    .line 199
    sget-object p2, Lvri;->b:Landroid/content/Context;

    .line 200
    .line 201
    sget-object p3, Labyk;->a:Lveu;

    .line 202
    .line 203
    invoke-interface {p3, p2}, Lveu;->je(Landroid/content/Context;)Ljava/lang/Object;

    .line 204
    .line 205
    .line 206
    move-result-object p2

    .line 207
    check-cast p2, Ljava/lang/String;

    .line 208
    .line 209
    const-string p3, ","

    .line 210
    .line 211
    invoke-static {p2, p3}, Landroid/text/TextUtils;->split(Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;

    .line 212
    .line 213
    .line 214
    move-result-object p2

    .line 215
    move p3, v2

    .line 216
    :goto_3
    array-length p4, p2

    .line 217
    if-ge p3, p4, :cond_4

    .line 218
    .line 219
    aget-object p4, p2, p3

    .line 220
    .line 221
    invoke-virtual {p4}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 222
    .line 223
    .line 224
    move-result-object p4

    .line 225
    aput-object p4, p2, p3

    .line 226
    .line 227
    add-int/lit8 p3, p3, 0x1

    .line 228
    .line 229
    goto :goto_3

    .line 230
    :cond_4
    :goto_4
    if-ge v2, p4, :cond_6

    .line 231
    .line 232
    aget-object p3, p2, v2

    .line 233
    .line 234
    invoke-static {p3, p0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 235
    .line 236
    .line 237
    move-result p3

    .line 238
    if-eqz p3, :cond_5

    .line 239
    .line 240
    new-instance p0, Lvrl;

    .line 241
    .line 242
    invoke-direct {p0, p1}, Lvrl;-><init>(Landroid/widget/TextView;)V

    .line 243
    .line 244
    .line 245
    invoke-static {p1, p0}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 246
    .line 247
    .line 248
    goto :goto_5

    .line 249
    :cond_5
    add-int/lit8 v2, v2, 0x1

    .line 250
    .line 251
    goto :goto_4

    .line 252
    :cond_6
    :goto_5
    return-void
.end method

.method public static t(Landroid/content/Context;Ljava/lang/String;)V
    .locals 3

    .line 1
    const-string v0, "connectivity"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Landroid/net/ConnectivityManager;

    .line 8
    .line 9
    invoke-virtual {v0}, Landroid/net/ConnectivityManager;->getActiveNetworkInfo()Landroid/net/NetworkInfo;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {v0}, Landroid/net/NetworkInfo;->isConnectedOrConnecting()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    new-instance v0, Labql;

    .line 22
    .line 23
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 24
    .line 25
    .line 26
    const v1, -0x111112

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, v1}, Labql;->r(I)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0}, Labql;->s()Lsl;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    new-instance v1, Low;

    .line 37
    .line 38
    invoke-direct {v1}, Low;-><init>()V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v0}, Lsl;->d()Landroid/os/Bundle;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    iput-object v0, v1, Low;->a:Landroid/os/Bundle;

    .line 46
    .line 47
    invoke-virtual {v1}, Low;->a()Lapc;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-static {p0}, Lvrk;->j(Landroid/content/Context;)Z

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    if-eqz v1, :cond_0

    .line 56
    .line 57
    iget-object v1, v0, Lapc;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast v1, Landroid/content/Intent;

    .line 60
    .line 61
    const/high16 v2, 0x10000000

    .line 62
    .line 63
    invoke-virtual {v1, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 64
    .line 65
    .line 66
    :cond_0
    :try_start_0
    invoke-static {p1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    invoke-virtual {v0, p0, v1}, Lapc;->b(Landroid/content/Context;Landroid/net/Uri;)V
    :try_end_0
    .catch Landroid/content/ActivityNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 71
    .line 72
    .line 73
    goto :goto_0

    .line 74
    :catch_0
    const-string p0, "No app found to open URL: "

    .line 75
    .line 76
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    const-string p1, "ResourceUtils"

    .line 81
    .line 82
    invoke-static {p1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 83
    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_1
    const p1, 0x7f1410dd

    .line 87
    .line 88
    .line 89
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    const/4 v0, 0x0

    .line 94
    invoke-static {p0, p1, v0}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    .line 99
    .line 100
    .line 101
    :goto_0
    return-void
.end method

.method public static u(Landroid/widget/ImageView;Landroid/content/Context;I)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/widget/ImageView;->getDrawable()Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {v0, p1, p2}, Lswj;->p(Landroid/graphics/drawable/Drawable;Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {p0, p1}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public static v(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;
    .locals 2

    .line 1
    const v0, 0x7f08076a

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const v1, 0x7f060b87

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0, v1}, Landroid/content/Context;->getColor(I)I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-static {v0, p0, v1}, Lswj;->p(Landroid/graphics/drawable/Drawable;Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public static w(Landroid/content/Context;)Lcg;
    .locals 3

    .line 1
    invoke-static {}, La;->I()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Lvxr;

    .line 8
    .line 9
    new-instance v1, Landroid/view/ContextThemeWrapper;

    .line 10
    .line 11
    const v2, 0x7f1507b5

    .line 12
    .line 13
    .line 14
    invoke-direct {v1, p0, v2}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 15
    .line 16
    .line 17
    const p0, 0x7f1507b3

    .line 18
    .line 19
    .line 20
    invoke-direct {v0, v1, p0}, Lvxr;-><init>(Landroid/content/Context;I)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance v0, Lcg;

    .line 25
    .line 26
    const v1, 0x7f1507ac

    .line 27
    .line 28
    .line 29
    invoke-direct {v0, p0, v1}, Lcg;-><init>(Landroid/content/Context;I)V

    .line 30
    .line 31
    .line 32
    :goto_0
    return-object v0
.end method

.method private static x(Laben;)Labbt;
    .locals 5

    .line 1
    sget-object v0, Labbt;->a:Labbt;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object p0, p0, Laben;->b:Laaxu;

    .line 8
    .line 9
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Labem;

    .line 24
    .line 25
    sget-object v2, Labbs;->a:Labbs;

    .line 26
    .line 27
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    iget v3, v1, Labem;->c:I

    .line 32
    .line 33
    invoke-virtual {v2}, Laawz;->O()V

    .line 34
    .line 35
    .line 36
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 37
    .line 38
    check-cast v4, Labbs;

    .line 39
    .line 40
    iput v3, v4, Labbs;->b:I

    .line 41
    .line 42
    iget v3, v1, Labem;->d:I

    .line 43
    .line 44
    invoke-virtual {v2}, Laawz;->O()V

    .line 45
    .line 46
    .line 47
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 48
    .line 49
    check-cast v4, Labbs;

    .line 50
    .line 51
    iput v3, v4, Labbs;->c:I

    .line 52
    .line 53
    iget-object v3, v1, Labem;->e:Ljava/lang/String;

    .line 54
    .line 55
    invoke-virtual {v2}, Laawz;->O()V

    .line 56
    .line 57
    .line 58
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 59
    .line 60
    check-cast v4, Labbs;

    .line 61
    .line 62
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    iput-object v3, v4, Labbs;->d:Ljava/lang/String;

    .line 66
    .line 67
    iget-boolean v1, v1, Labem;->f:Z

    .line 68
    .line 69
    invoke-virtual {v2}, Laawz;->O()V

    .line 70
    .line 71
    .line 72
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 73
    .line 74
    check-cast v3, Labbs;

    .line 75
    .line 76
    iput-boolean v1, v3, Labbs;->e:Z

    .line 77
    .line 78
    invoke-virtual {v0}, Laawz;->O()V

    .line 79
    .line 80
    .line 81
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 82
    .line 83
    check-cast v1, Labbt;

    .line 84
    .line 85
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    check-cast v2, Labbs;

    .line 90
    .line 91
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    iget-object v3, v1, Labbt;->b:Laaxu;

    .line 95
    .line 96
    invoke-interface {v3}, Laaxu;->c()Z

    .line 97
    .line 98
    .line 99
    move-result v4

    .line 100
    if-nez v4, :cond_0

    .line 101
    .line 102
    invoke-static {v3}, Laaxe;->E(Laaxu;)Laaxu;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    iput-object v3, v1, Labbt;->b:Laaxu;

    .line 107
    .line 108
    :cond_0
    iget-object v1, v1, Labbt;->b:Laaxu;

    .line 109
    .line 110
    invoke-interface {v1, v2}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_1
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    check-cast p0, Labbt;

    .line 119
    .line 120
    return-object p0
.end method

.method private static y(ILjava/lang/String;Ljava/util/List;Landroid/content/res/Resources;)V
    .locals 1

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Lbmt;

    .line 8
    .line 9
    invoke-virtual {p3, p0}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-direct {v0, p0, p1}, Lbmt;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    invoke-interface {p2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method private static z(Landroid/text/Spannable;Ljava/lang/String;Landroid/text/style/ClickableSpan;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    add-int/2addr p1, v0

    .line 14
    if-ltz v0, :cond_0

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    invoke-interface {p0, p2, v0, p1, v1}, Landroid/text/Spannable;->setSpan(Ljava/lang/Object;III)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method
