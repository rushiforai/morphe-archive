.class public final Ltip;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;

.field static final c:Lj$/time/Duration;

.field static final d:Lj$/time/Duration;

.field public static final e:Lj$/util/concurrent/ConcurrentHashMap;


# instance fields
.field public final f:Labso;

.field public final g:Lycf;

.field public final h:Ljava/util/concurrent/Executor;

.field public final i:Lmph;

.field public final j:Ljava/util/Map;

.field private final k:Landroid/content/Context;

.field private l:Lwmp;

.field private final m:Ljava/util/concurrent/atomic/AtomicLong;

.field private final n:Ltfc;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ltip;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0xa

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Ltip;->b:Lj$/time/Duration;

    .line 16
    .line 17
    const-wide/16 v0, 0x1e

    .line 18
    .line 19
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Ltip;->c:Lj$/time/Duration;

    .line 24
    .line 25
    const-wide/16 v0, 0x1

    .line 26
    .line 27
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Ltip;->d:Lj$/time/Duration;

    .line 32
    .line 33
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 34
    .line 35
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 36
    .line 37
    .line 38
    sput-object v0, Ltip;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 39
    .line 40
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ltfc;Labso;Lycf;Lmph;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Ltip;->j:Ljava/util/Map;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Ltip;->l:Lwmp;

    .line 13
    .line 14
    new-instance v0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 15
    .line 16
    const-wide/16 v1, 0x1

    .line 17
    .line 18
    invoke-direct {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicLong;-><init>(J)V

    .line 19
    .line 20
    .line 21
    iput-object v0, p0, Ltip;->m:Ljava/util/concurrent/atomic/AtomicLong;

    .line 22
    .line 23
    iput-object p1, p0, Ltip;->k:Landroid/content/Context;

    .line 24
    .line 25
    iput-object p2, p0, Ltip;->n:Ltfc;

    .line 26
    .line 27
    iput-object p4, p0, Ltip;->g:Lycf;

    .line 28
    .line 29
    iput-object p3, p0, Ltip;->f:Labso;

    .line 30
    .line 31
    new-instance p1, Lycn;

    .line 32
    .line 33
    invoke-direct {p1, p4}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    .line 34
    .line 35
    .line 36
    iput-object p1, p0, Ltip;->h:Ljava/util/concurrent/Executor;

    .line 37
    .line 38
    iput-object p5, p0, Ltip;->i:Lmph;

    .line 39
    .line 40
    return-void
.end method

.method public static h(Lvkp;)Ljava/lang/String;
    .locals 2

    .line 1
    iget v0, p0, Lvkp;->c:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    if-ne v0, v1, :cond_1

    .line 5
    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lvkp;->d:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lvkm;

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    sget-object p0, Lvkm;->b:Lvkm;

    .line 14
    .line 15
    :goto_0
    iget-object p0, p0, Lvkm;->c:Ljava/lang/String;

    .line 16
    .line 17
    goto :goto_1

    .line 18
    :cond_1
    iget-object p0, p0, Lvkp;->e:Ljava/lang/String;

    .line 19
    .line 20
    :goto_1
    return-object p0
.end method

.method public static j(Ljava/lang/String;I)V
    .locals 5

    .line 1
    sget-object v0, Ltip;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x204

    .line 10
    .line 11
    const-string v2, "SbgChecker.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 14
    .line 15
    const-string v4, "updateLanguagePackVersion"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "updateLanguagePackVersion(): locale %s [SD]"

    .line 24
    .line 25
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Ltip;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 29
    .line 30
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-virtual {v0, p0, p1}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    return-void
.end method

.method public static final n(Ltio;Ljava/lang/String;)Lkzh;
    .locals 2

    .line 1
    iget-object p0, p0, Ltio;->a:Lwze;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ltin;

    .line 8
    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lkzh;->d:Lkzh;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object v0, p0, Ltin;->a:Lkzh;

    .line 15
    .line 16
    sget-object v1, Lkzh;->b:Lkzh;

    .line 17
    .line 18
    if-ne v0, v1, :cond_1

    .line 19
    .line 20
    iget p0, p0, Ltin;->b:I

    .line 21
    .line 22
    invoke-static {p1, p0}, Ltip;->j(Ljava/lang/String;I)V

    .line 23
    .line 24
    .line 25
    :cond_1
    move-object p0, v0

    .line 26
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a(Ljava/lang/String;)I
    .locals 1

    .line 1
    const/4 p0, 0x1

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    sget-object v0, Ltip;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 5
    .line 6
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-static {v0, p1, p0}, Lj$/util/concurrent/ConcurrentMap$-EL;->getOrDefault(Ljava/util/concurrent/ConcurrentMap;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Ljava/lang/Integer;

    .line 15
    .line 16
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    :cond_0
    return p0
.end method

.method public final b()Lvko;
    .locals 4

    .line 1
    sget-object v0, Lvko;->a:Lvko;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Laaxb;

    .line 8
    .line 9
    sget-object v1, Lvkb;->a:Lvkb;

    .line 10
    .line 11
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    iget-object p0, p0, Ltip;->k:Landroid/content/Context;

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-virtual {v1}, Laawz;->O()V

    .line 22
    .line 23
    .line 24
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 25
    .line 26
    check-cast v2, Lvkb;

    .line 27
    .line 28
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    iget v3, v2, Lvkb;->b:I

    .line 32
    .line 33
    or-int/lit8 v3, v3, 0x1

    .line 34
    .line 35
    iput v3, v2, Lvkb;->b:I

    .line 36
    .line 37
    iput-object p0, v2, Lvkb;->c:Ljava/lang/String;

    .line 38
    .line 39
    invoke-virtual {v0}, Laawz;->O()V

    .line 40
    .line 41
    .line 42
    iget-object p0, v0, Laaxb;->b:Laaxe;

    .line 43
    .line 44
    check-cast p0, Lvko;

    .line 45
    .line 46
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    check-cast v1, Lvkb;

    .line 51
    .line 52
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    iput-object v1, p0, Lvko;->e:Lvkb;

    .line 56
    .line 57
    iget v1, p0, Lvko;->b:I

    .line 58
    .line 59
    or-int/lit8 v1, v1, 0x1

    .line 60
    .line 61
    iput v1, p0, Lvko;->b:I

    .line 62
    .line 63
    sget-object p0, Ltiq;->a:Lwyx;

    .line 64
    .line 65
    invoke-virtual {v0}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 69
    .line 70
    check-cast v1, Lvko;

    .line 71
    .line 72
    iget-object v2, v1, Lvko;->g:Laaxl;

    .line 73
    .line 74
    invoke-interface {v2}, Laaxl;->c()Z

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    if-nez v3, :cond_0

    .line 79
    .line 80
    invoke-interface {v2}, Laaxl;->size()I

    .line 81
    .line 82
    .line 83
    move-result v3

    .line 84
    shl-int/lit8 v3, v3, 0x1

    .line 85
    .line 86
    invoke-interface {v2, v3}, Laaxl;->f(I)Laaxl;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    iput-object v2, v1, Lvko;->g:Laaxl;

    .line 91
    .line 92
    :cond_0
    const/4 v2, 0x0

    .line 93
    invoke-virtual {p0, v2}, Lwyx;->E(I)Lxfp;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 98
    .line 99
    .line 100
    move-result v2

    .line 101
    if-eqz v2, :cond_1

    .line 102
    .line 103
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v2

    .line 107
    check-cast v2, Labbm;

    .line 108
    .line 109
    iget-object v3, v1, Lvko;->g:Laaxl;

    .line 110
    .line 111
    iget v2, v2, Labbm;->r:I

    .line 112
    .line 113
    invoke-interface {v3, v2}, Laaxl;->g(I)V

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_1
    sget-object p0, Labbm;->c:Labbm;

    .line 118
    .line 119
    invoke-virtual {v0}, Laawz;->O()V

    .line 120
    .line 121
    .line 122
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 123
    .line 124
    check-cast v1, Lvko;

    .line 125
    .line 126
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    iget-object v2, v1, Lvko;->h:Laaxl;

    .line 130
    .line 131
    invoke-interface {v2}, Laaxl;->c()Z

    .line 132
    .line 133
    .line 134
    move-result v3

    .line 135
    if-nez v3, :cond_2

    .line 136
    .line 137
    invoke-interface {v2}, Laaxl;->size()I

    .line 138
    .line 139
    .line 140
    move-result v3

    .line 141
    shl-int/lit8 v3, v3, 0x1

    .line 142
    .line 143
    invoke-interface {v2, v3}, Laaxl;->f(I)Laaxl;

    .line 144
    .line 145
    .line 146
    move-result-object v2

    .line 147
    iput-object v2, v1, Lvko;->h:Laaxl;

    .line 148
    .line 149
    :cond_2
    iget-object v1, v1, Lvko;->h:Laaxl;

    .line 150
    .line 151
    iget p0, p0, Labbm;->r:I

    .line 152
    .line 153
    invoke-interface {v1, p0}, Laaxl;->g(I)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {v0}, Laawz;->O()V

    .line 157
    .line 158
    .line 159
    iget-object p0, v0, Laaxb;->b:Laaxe;

    .line 160
    .line 161
    check-cast p0, Lvko;

    .line 162
    .line 163
    const/4 v1, 0x2

    .line 164
    iput v1, p0, Lvko;->f:I

    .line 165
    .line 166
    iget v2, p0, Lvko;->b:I

    .line 167
    .line 168
    or-int/2addr v2, v1

    .line 169
    iput v2, p0, Lvko;->b:I

    .line 170
    .line 171
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    check-cast p0, Lvko;

    .line 176
    .line 177
    return-object p0
.end method

.method public final c(Ljava/lang/Object;Ljava/util/function/Predicate;)Lwmp;
    .locals 5

    .line 1
    iget-object v0, p0, Ltip;->l:Lwmp;

    .line 2
    .line 3
    const-string v1, "getOrStartModelAvailabilityCheck"

    .line 4
    .line 5
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 6
    .line 7
    const-string v3, "SbgChecker.java"

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-virtual {v0}, Lwmp;->c()Z

    .line 12
    .line 13
    .line 14
    move-result v4

    .line 15
    if-nez v4, :cond_0

    .line 16
    .line 17
    sget-object p0, Ltip;->a:Lxhg;

    .line 18
    .line 19
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const/16 p2, 0x11b

    .line 26
    .line 27
    invoke-interface {p0, v2, v1, p2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const-string p2, "SbG availability check is already running. Reusing in-flight check for \'%s\'. [SD]"

    .line 34
    .line 35
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    :try_start_0
    invoke-virtual {v0}, Lwmp;->a()Lycb;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    invoke-static {v4}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    check-cast v4, Ltio;

    .line 48
    .line 49
    invoke-static {p2, v4}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Predicate;Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result p2
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 53
    if-eqz p2, :cond_1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :catch_0
    sget-object p2, Ltip;->a:Lxhg;

    .line 57
    .line 58
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object p2

    .line 62
    check-cast p2, Lxhd;

    .line 63
    .line 64
    const/16 v0, 0x128

    .line 65
    .line 66
    invoke-interface {p2, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object p2

    .line 70
    check-cast p2, Lxhd;

    .line 71
    .line 72
    const-string v0, "Previous SbG availability check failed or was cancelled. Trying again for \'%s\'. [SD]"

    .line 73
    .line 74
    invoke-interface {p2, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    :cond_1
    sget-object p2, Ltip;->a:Lxhg;

    .line 78
    .line 79
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object p2

    .line 83
    check-cast p2, Lxhd;

    .line 84
    .line 85
    const/16 v0, 0x12d

    .line 86
    .line 87
    invoke-interface {p2, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object p2

    .line 91
    check-cast p2, Lxhd;

    .line 92
    .line 93
    const-string v0, "Run SbG availability check for \'%s\'. [SD]"

    .line 94
    .line 95
    invoke-interface {p2, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    new-instance v0, Lwmp;

    .line 99
    .line 100
    new-instance p2, Ltim;

    .line 101
    .line 102
    const/4 v1, 0x0

    .line 103
    invoke-direct {p2, p0, p1, v1}, Ltim;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 104
    .line 105
    .line 106
    iget-object p1, p0, Ltip;->g:Lycf;

    .line 107
    .line 108
    invoke-direct {v0, p2, p1}, Lwmp;-><init>(Lyag;Ljava/util/concurrent/Executor;)V

    .line 109
    .line 110
    .line 111
    iput-object v0, p0, Ltip;->l:Lwmp;

    .line 112
    .line 113
    :goto_0
    return-object v0
.end method

.method public final d(Ltic;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lnsz;

    .line 2
    .line 3
    const/16 v1, 0xc

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, p0, p1, v1, v2}, Lnsz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 7
    .line 8
    .line 9
    sget p1, Lwnx;->a:I

    .line 10
    .line 11
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    new-instance v1, Lybc;

    .line 16
    .line 17
    const/4 v2, 0x1

    .line 18
    invoke-direct {v1, p1, v0, v2}, Lybc;-><init>(Lwnp;Lyag;I)V

    .line 19
    .line 20
    .line 21
    new-instance p1, Lycw;

    .line 22
    .line 23
    invoke-direct {p1, v1}, Lycw;-><init>(Lyag;)V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Ltip;->h:Ljava/util/concurrent/Executor;

    .line 27
    .line 28
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 29
    .line 30
    .line 31
    return-object p1
.end method

.method public final e(Ljava/util/Collection;Ljava/util/Collection;)Lycb;
    .locals 2

    .line 1
    sget-object v0, Lsnk;->ah:Lomh;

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
    if-nez v0, :cond_0

    .line 14
    .line 15
    sget-object p0, Lxei;->b:Lwze;

    .line 16
    .line 17
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-eqz v0, :cond_1

    .line 31
    .line 32
    sget-object p0, Lxei;->b:Lwze;

    .line 33
    .line 34
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    invoke-static {p2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    new-instance v0, Lsqh;

    .line 44
    .line 45
    const/4 v1, 0x5

    .line 46
    invoke-direct {v0, p0, p1, p2, v1}, Lsqh;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Ltip;->h:Ljava/util/concurrent/Executor;

    .line 50
    .line 51
    invoke-static {v0, p0}, Lwcs;->G(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    :goto_0
    return-object p0
.end method

.method public final f(Ltic;)Lycb;
    .locals 5

    .line 1
    sget-object v0, Ltip;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xe9

    .line 10
    .line 11
    const-string v2, "SbgChecker.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 14
    .line 15
    const-string v4, "runAvailabilityCheckAndSetCache"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "Run SbG availability check for \'%s\'. [SD]"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Lwmp;

    .line 29
    .line 30
    new-instance v1, Lnsz;

    .line 31
    .line 32
    const/16 v2, 0xd

    .line 33
    .line 34
    const/4 v3, 0x0

    .line 35
    invoke-direct {v1, p0, p1, v2, v3}, Lnsz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 36
    .line 37
    .line 38
    iget-object v2, p0, Ltip;->g:Lycf;

    .line 39
    .line 40
    invoke-direct {v0, v1, v2}, Lwmp;-><init>(Lyag;Ljava/util/concurrent/Executor;)V

    .line 41
    .line 42
    .line 43
    iget-object v1, p0, Ltip;->j:Ljava/util/Map;

    .line 44
    .line 45
    invoke-interface {v1, p1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0}, Lwmp;->a()Lycb;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    invoke-virtual {p0, p1}, Ltip;->g(Lycb;)Lycb;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    return-object p0
.end method

.method public final g(Lycb;)Lycb;
    .locals 3

    .line 1
    invoke-static {p1}, Lxku;->aj(Lycb;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    sget-object v0, Ltip;->b:Lj$/time/Duration;

    .line 6
    .line 7
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 12
    .line 13
    iget-object p0, p0, Ltip;->g:Lycf;

    .line 14
    .line 15
    invoke-static {p1, v0, v1, v2, p0}, Lxku;->ar(Lycb;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    new-instance v0, Lrhm;

    .line 20
    .line 21
    const/16 v1, 0xa

    .line 22
    .line 23
    invoke-direct {v0, v1}, Lrhm;-><init>(I)V

    .line 24
    .line 25
    .line 26
    sget v1, Lwnx;->a:I

    .line 27
    .line 28
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    new-instance v2, Lwnv;

    .line 33
    .line 34
    invoke-direct {v2, v1, v0}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 35
    .line 36
    .line 37
    sget v0, Lxzi;->d:I

    .line 38
    .line 39
    new-instance v0, Lxzh;

    .line 40
    .line 41
    const-class v1, Ljava/lang/Throwable;

    .line 42
    .line 43
    invoke-direct {v0, p1, v1, v2}, Lxzh;-><init>(Lycb;Ljava/lang/Class;Lwqz;)V

    .line 44
    .line 45
    .line 46
    invoke-static {p0, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    invoke-interface {p1, v0, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 51
    .line 52
    .line 53
    return-object v0
.end method

.method public final i(Ljava/lang/Object;)V
    .locals 6

    .line 1
    iget-object p0, p0, Ltip;->m:Ljava/util/concurrent/atomic/AtomicLong;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicLong;->getAndIncrement()J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    sget-object p0, Ltip;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 v2, 0x15e

    .line 16
    .line 17
    const-string v3, "SbgChecker.java"

    .line 18
    .line 19
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 20
    .line 21
    const-string v5, "logAndIncrementCheckId"

    .line 22
    .line 23
    invoke-interface {p0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    new-instance v2, Luug;

    .line 30
    .line 31
    invoke-direct {v2, v0, v1}, Luug;-><init>(J)V

    .line 32
    .line 33
    .line 34
    const-string v0, "Starting SbG availability check #%s for \'%s\'. [SD]"

    .line 35
    .line 36
    invoke-interface {p0, v0, v2, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method public final k(Z)V
    .locals 4

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Ltip;->n:Ltfc;

    .line 4
    .line 5
    sget-object p1, Ltfc;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const/16 v0, 0x83

    .line 12
    .line 13
    const-string v1, "MultilangConditionManagerImpl.kt"

    .line 14
    .line 15
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/multilang/MultilangConditionManagerImpl"

    .line 16
    .line 17
    const-string v3, "onLangIdAvailable"

    .line 18
    .line 19
    invoke-interface {p1, v2, v3, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Lxhd;

    .line 24
    .line 25
    const-string v0, "Automatic language switching and lang-id is available [SD]"

    .line 26
    .line 27
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    iget-object p0, p0, Ltfc;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 31
    .line 32
    const/4 p1, 0x1

    .line 33
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    sget-object p1, Ltip;->a:Lxhg;

    .line 38
    .line 39
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    check-cast p1, Lxhd;

    .line 44
    .line 45
    const/16 v0, 0x1cc

    .line 46
    .line 47
    const-string v1, "SbgChecker.java"

    .line 48
    .line 49
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 50
    .line 51
    const-string v3, "updateMultilangCondition"

    .line 52
    .line 53
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    check-cast p1, Lxhd;

    .line 58
    .line 59
    const-string v0, "LangId is not available for SBG [SD]"

    .line 60
    .line 61
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    iget-object p0, p0, Ltip;->n:Ltfc;

    .line 65
    .line 66
    invoke-virtual {p0}, Ltfc;->c()V

    .line 67
    .line 68
    .line 69
    :goto_0
    return-void
.end method

.method public final l(Ltio;Ljava/util/Collection;)V
    .locals 7

    .line 1
    invoke-interface {p2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    const/4 v0, 0x1

    .line 6
    const/4 v1, 0x0

    .line 7
    move v3, v0

    .line 8
    move v2, v1

    .line 9
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v4

    .line 13
    if-eqz v4, :cond_2

    .line 14
    .line 15
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v4

    .line 19
    check-cast v4, Ljava/util/Locale;

    .line 20
    .line 21
    iget-object v5, p1, Ltio;->a:Lwze;

    .line 22
    .line 23
    invoke-virtual {v4}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    invoke-virtual {v5, v4}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    check-cast v4, Ltin;

    .line 32
    .line 33
    if-eqz v4, :cond_1

    .line 34
    .line 35
    iget-object v5, v4, Ltin;->a:Lkzh;

    .line 36
    .line 37
    sget-object v6, Lkzh;->b:Lkzh;

    .line 38
    .line 39
    if-ne v5, v6, :cond_1

    .line 40
    .line 41
    iget-boolean v2, v4, Ltin;->c:Z

    .line 42
    .line 43
    if-nez v2, :cond_0

    .line 44
    .line 45
    move v2, v0

    .line 46
    move v3, v1

    .line 47
    goto :goto_1

    .line 48
    :cond_0
    move v2, v0

    .line 49
    :cond_1
    :goto_1
    goto :goto_0

    .line 50
    :cond_2
    if-eqz v2, :cond_3

    .line 51
    .line 52
    invoke-virtual {p0, v3}, Ltip;->k(Z)V

    .line 53
    .line 54
    .line 55
    :cond_3
    return-void
.end method

.method public final m(Ltio;Ljava/lang/String;)Z
    .locals 5

    .line 1
    iget-object p0, p0, Ltip;->i:Lmph;

    .line 2
    .line 3
    invoke-interface {p0}, Lmph;->b()J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    iget-wide v2, p1, Ltio;->b:J

    .line 8
    .line 9
    sub-long/2addr v0, v2

    .line 10
    sget-object p0, Ltip;->c:Lj$/time/Duration;

    .line 11
    .line 12
    invoke-virtual {p0}, Lj$/time/Duration;->toNanos()J

    .line 13
    .line 14
    .line 15
    move-result-wide v2

    .line 16
    cmp-long p0, v0, v2

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    if-gez p0, :cond_1

    .line 20
    .line 21
    sget-object p0, Ltip;->d:Lj$/time/Duration;

    .line 22
    .line 23
    invoke-virtual {p0}, Lj$/time/Duration;->toNanos()J

    .line 24
    .line 25
    .line 26
    move-result-wide v3

    .line 27
    cmp-long p0, v0, v3

    .line 28
    .line 29
    const/4 v0, 0x1

    .line 30
    if-ltz p0, :cond_0

    .line 31
    .line 32
    iget-object p0, p1, Ltio;->a:Lwze;

    .line 33
    .line 34
    invoke-virtual {p0}, Lwze;->isEmpty()Z

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    if-nez p1, :cond_1

    .line 39
    .line 40
    invoke-virtual {p0, p2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Ltin;

    .line 45
    .line 46
    if-eqz p0, :cond_1

    .line 47
    .line 48
    iget-object p0, p0, Ltin;->a:Lkzh;

    .line 49
    .line 50
    sget-object p1, Lkzh;->b:Lkzh;

    .line 51
    .line 52
    if-ne p0, p1, :cond_1

    .line 53
    .line 54
    :cond_0
    move v2, v0

    .line 55
    :cond_1
    return v2
.end method
