.class public final Lstu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lstr;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lssw;

.field public static final c:[Ljava/lang/String;


# instance fields
.field public final d:Ljava/util/Locale;

.field public final e:Ltea;

.field public final f:Ltby;

.field public final g:Lsza;

.field public final h:Z

.field public final i:Ljava/util/concurrent/Executor;

.field public final j:Lwmp;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/emoji/impl/EmojiFulfillmentHandlerImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lstu;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lssw;

    .line 10
    .line 11
    sget-object v1, Lkzp;->a:Lkzp;

    .line 12
    .line 13
    invoke-direct {v0, v1}, Lssw;-><init>(Lkzp;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lstu;->b:Lssw;

    .line 17
    .line 18
    const-string v0, "emoji"

    .line 19
    .line 20
    filled-new-array {v0}, [Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    sput-object v0, Lstu;->c:[Ljava/lang/String;

    .line 25
    .line 26
    return-void
.end method

.method public constructor <init>(Ljava/util/Locale;Letd;Ltea;Ltby;Lstw;Lsza;Ltfc;Ljava/util/concurrent/Executor;)V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lstu;->d:Ljava/util/Locale;

    .line 5
    .line 6
    iput-object p3, p0, Lstu;->e:Ltea;

    .line 7
    .line 8
    iput-object p4, p0, Lstu;->f:Ltby;

    .line 9
    .line 10
    iput-object p6, p0, Lstu;->g:Lsza;

    .line 11
    .line 12
    iget-object p3, p2, Letd;->c:Lesx;

    .line 13
    .line 14
    if-nez p3, :cond_0

    .line 15
    .line 16
    sget-object p3, Lesx;->a:Lesx;

    .line 17
    .line 18
    :cond_0
    invoke-virtual {p7, p1, p3}, Ltfc;->d(Ljava/util/Locale;Lesx;)Z

    .line 19
    .line 20
    .line 21
    move-result p3

    .line 22
    iput-boolean p3, p0, Lstu;->h:Z

    .line 23
    .line 24
    iput-object p8, p0, Lstu;->i:Ljava/util/concurrent/Executor;

    .line 25
    .line 26
    new-instance p4, Lwmp;

    .line 27
    .line 28
    new-instance v0, Lsqh;

    .line 29
    .line 30
    const/4 v4, 0x3

    .line 31
    const/4 v5, 0x0

    .line 32
    move-object v2, p1

    .line 33
    move-object v3, p2

    .line 34
    move-object v1, p5

    .line 35
    invoke-direct/range {v0 .. v5}, Lsqh;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 36
    .line 37
    .line 38
    invoke-direct {p4, v0, p8}, Lwmp;-><init>(Lyag;Ljava/util/concurrent/Executor;)V

    .line 39
    .line 40
    .line 41
    iput-object p4, p0, Lstu;->j:Lwmp;

    .line 42
    .line 43
    if-eqz p3, :cond_1

    .line 44
    .line 45
    invoke-virtual {p4}, Lwmp;->a()Lycb;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    const/4 p1, 0x0

    .line 50
    new-array p1, p1, [Ljava/lang/Object;

    .line 51
    .line 52
    const-string p2, "Failed to load emoji NLU handler [SD]"

    .line 53
    .line 54
    invoke-static {p0, p2, p1}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    :cond_1
    return-void
.end method

.method public static a(Ljava/util/List;)Lwyx;
    .locals 2

    .line 1
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lssl;

    .line 6
    .line 7
    const/4 v1, 0x6

    .line 8
    invoke-direct {v0, v1}, Lssl;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    new-instance v0, Lsqm;

    .line 16
    .line 17
    invoke-direct {v0, v1}, Lsqm;-><init>(I)V

    .line 18
    .line 19
    .line 20
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 25
    .line 26
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lwyx;

    .line 31
    .line 32
    return-object p0
.end method

.method public static b(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;IZZ)Lwoh;
    .locals 2

    .line 1
    sget-object v0, Lkzr;->a:Lkzr;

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
    check-cast v1, Lkzr;

    .line 13
    .line 14
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    iput-object p0, v1, Lkzr;->b:Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {v0}, Laawz;->O()V

    .line 20
    .line 21
    .line 22
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 23
    .line 24
    check-cast p0, Lkzr;

    .line 25
    .line 26
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    iput-object p1, p0, Lkzr;->c:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {v0}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast p0, Lkzr;

    .line 37
    .line 38
    invoke-static {p3}, La;->aq(I)I

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    iput p1, p0, Lkzr;->e:I

    .line 43
    .line 44
    invoke-virtual {v0}, Laawz;->O()V

    .line 45
    .line 46
    .line 47
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 48
    .line 49
    check-cast p0, Lkzr;

    .line 50
    .line 51
    iget-object p1, p0, Lkzr;->d:Laaxu;

    .line 52
    .line 53
    invoke-interface {p1}, Laaxu;->c()Z

    .line 54
    .line 55
    .line 56
    move-result p3

    .line 57
    if-nez p3, :cond_0

    .line 58
    .line 59
    invoke-static {p1}, Laaxe;->E(Laaxu;)Laaxu;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    iput-object p1, p0, Lkzr;->d:Laaxu;

    .line 64
    .line 65
    :cond_0
    iget-object p0, p0, Lkzr;->d:Laaxu;

    .line 66
    .line 67
    invoke-static {p2, p0}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0}, Laawz;->O()V

    .line 71
    .line 72
    .line 73
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 74
    .line 75
    check-cast p0, Lkzr;

    .line 76
    .line 77
    iput-boolean p5, p0, Lkzr;->f:Z

    .line 78
    .line 79
    invoke-virtual {v0}, Laawz;->O()V

    .line 80
    .line 81
    .line 82
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 83
    .line 84
    check-cast p0, Lkzr;

    .line 85
    .line 86
    iput-boolean p4, p0, Lkzr;->g:Z

    .line 87
    .line 88
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    check-cast p0, Lkzr;

    .line 93
    .line 94
    sget-object p1, Lwoj;->a:Lwoj;

    .line 95
    .line 96
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    invoke-virtual {p1}, Laawz;->O()V

    .line 101
    .line 102
    .line 103
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 104
    .line 105
    check-cast p2, Lwoj;

    .line 106
    .line 107
    const-string p3, "java.com.google.android.apps.search.assistant.surfaces.dictation.proto.internal.SuggestEmojiClientOpArgs"

    .line 108
    .line 109
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    iget p4, p2, Lwoj;->b:I

    .line 113
    .line 114
    or-int/lit8 p4, p4, 0x1

    .line 115
    .line 116
    iput p4, p2, Lwoj;->b:I

    .line 117
    .line 118
    iput-object p3, p2, Lwoj;->c:Ljava/lang/String;

    .line 119
    .line 120
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    invoke-virtual {p1}, Laawz;->O()V

    .line 125
    .line 126
    .line 127
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 128
    .line 129
    check-cast p2, Lwoj;

    .line 130
    .line 131
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    iget p3, p2, Lwoj;->b:I

    .line 135
    .line 136
    or-int/lit8 p3, p3, 0x2

    .line 137
    .line 138
    iput p3, p2, Lwoj;->b:I

    .line 139
    .line 140
    iput-object p0, p2, Lwoj;->d:Laawg;

    .line 141
    .line 142
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    check-cast p0, Lwoj;

    .line 147
    .line 148
    const-string p1, "keyboard.SUGGEST_EMOJI"

    .line 149
    .line 150
    const-string p2, "suggest_emoji_args"

    .line 151
    .line 152
    invoke-static {p1, p2, p0}, Lswj;->d(Ljava/lang/String;Ljava/lang/String;Lwoj;)Lwoh;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    return-object p0
.end method
