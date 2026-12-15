.class public final Lgcr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(Lgam;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgcr;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lgcs;I)V
    .locals 0

    .line 10
    iput p2, p0, Lgcr;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lhcc;I)V
    .locals 0

    .line 11
    iput p2, p0, Lgcr;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Loek;I)V
    .locals 0

    .line 12
    iput p2, p0, Lgcr;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lsay;I)V
    .locals 0

    .line 13
    iput p2, p0, Lgcr;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lsce;I)V
    .locals 0

    .line 14
    iput p2, p0, Lgcr;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lsdd;I)V
    .locals 0

    .line 15
    iput p2, p0, Lgcr;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    iget p0, p0, Lgcr;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_4

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_5

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p0, v0, :cond_3

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    if-eq p0, v0, :cond_2

    .line 13
    .line 14
    const/4 v0, 0x4

    .line 15
    if-eq p0, v0, :cond_1

    .line 16
    .line 17
    const/4 v0, 0x5

    .line 18
    if-eq p0, v0, :cond_0

    .line 19
    .line 20
    sget-object p0, Lsdd;->a:Lxhg;

    .line 21
    .line 22
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    const/16 v4, 0x61

    .line 27
    .line 28
    const-string v5, "DynamicTrainer.java"

    .line 29
    .line 30
    const-string v1, "Failed to configure all trainers."

    .line 31
    .line 32
    const-string v2, "com/google/android/libraries/inputmethod/trainingcache/trainer/dynamictrainer/DynamicTrainer$1"

    .line 33
    .line 34
    const-string v3, "onFailure"

    .line 35
    .line 36
    move-object v6, p1

    .line 37
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    move-object v6, p1

    .line 42
    instance-of p0, v6, Ljava/util/concurrent/CancellationException;

    .line 43
    .line 44
    if-nez p0, :cond_5

    .line 45
    .line 46
    sget-object p0, Lscg;->a:Lxhg;

    .line 47
    .line 48
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    const/16 v4, 0x70

    .line 53
    .line 54
    const-string v5, "DeferredProtoxDbBufferFlushPolicy.java"

    .line 55
    .line 56
    const-string v1, "Failed to run scheduled maybe flush task after input view finished."

    .line 57
    .line 58
    const-string v2, "com/google/android/libraries/inputmethod/trainingcache/storage/DeferredProtoxDbBufferFlushPolicy$1$1"

    .line 59
    .line 60
    const-string v3, "onFailure"

    .line 61
    .line 62
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_1
    move-object v6, p1

    .line 67
    sget-object p0, Lsay;->a:Lxhg;

    .line 68
    .line 69
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    const/16 v4, 0x8b

    .line 74
    .line 75
    const-string v5, "LocalComputationTaskManager.java"

    .line 76
    .line 77
    const-string v1, "Failed to check config or initialize downloader."

    .line 78
    .line 79
    const-string v2, "com/google/android/libraries/inputmethod/trainingcache/localcomputation/LocalComputationTaskManager$1"

    .line 80
    .line 81
    const-string v3, "onFailure"

    .line 82
    .line 83
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 84
    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_2
    move-object v6, p1

    .line 88
    sget-object p0, Loek;->a:Lxhg;

    .line 89
    .line 90
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    const/16 v4, 0x6b

    .line 95
    .line 96
    const-string v5, "GlobalVariantsPreferences.java"

    .line 97
    .line 98
    const-string v1, "Global variant data initialized error."

    .line 99
    .line 100
    const-string v2, "com/google/android/libraries/inputmethod/emoji/data/GlobalVariantsPreferences$1"

    .line 101
    .line 102
    const-string v3, "onFailure"

    .line 103
    .line 104
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 105
    .line 106
    .line 107
    goto :goto_0

    .line 108
    :cond_3
    move-object v6, p1

    .line 109
    sget-object p0, Lhcc;->a:Lxhg;

    .line 110
    .line 111
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    const/16 v4, 0xb2

    .line 116
    .line 117
    const-string v5, "DynamicArtSuperpacksManager.java"

    .line 118
    .line 119
    const-string v1, "Failed to load dynamic art pack"

    .line 120
    .line 121
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/tenoranimation/DynamicArtSuperpacksManager$1"

    .line 122
    .line 123
    const-string v3, "onFailure"

    .line 124
    .line 125
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 126
    .line 127
    .line 128
    goto :goto_0

    .line 129
    :cond_4
    move-object v6, p1

    .line 130
    sget-object p0, Lgcs;->a:Lxhg;

    .line 131
    .line 132
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    const/16 v4, 0x54

    .line 137
    .line 138
    const-string v5, "LmManager.java"

    .line 139
    .line 140
    const-string v1, "Bundled delight sync failed"

    .line 141
    .line 142
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/LmManager$1"

    .line 143
    .line 144
    const-string v3, "onFailure"

    .line 145
    .line 146
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 147
    .line 148
    .line 149
    :cond_5
    :goto_0
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget p0, p0, Lgcr;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_5

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_4

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p0, v0, :cond_3

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    if-eq p0, v0, :cond_2

    .line 13
    .line 14
    const/4 v0, 0x4

    .line 15
    if-eq p0, v0, :cond_1

    .line 16
    .line 17
    const/4 v0, 0x5

    .line 18
    if-eq p0, v0, :cond_0

    .line 19
    .line 20
    check-cast p1, Ljava/lang/Void;

    .line 21
    .line 22
    sget-object p0, Lsdd;->a:Lxhg;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    check-cast p1, Ljava/lang/Void;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    check-cast p1, Ljava/lang/Void;

    .line 29
    .line 30
    sget-object p0, Lsay;->a:Lxhg;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_2
    check-cast p1, Ljava/lang/Void;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_3
    check-cast p1, Lhbx;

    .line 37
    .line 38
    sget-object p0, Lhcc;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {p1}, Lhbx;->a()Lwyx;

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    check-cast p1, Lfza;

    .line 45
    .line 46
    invoke-interface {p1}, Lfza;->o()V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_5
    check-cast p1, Luiu;

    .line 51
    .line 52
    sget-object p0, Lgcs;->a:Lxhg;

    .line 53
    .line 54
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Lxhd;

    .line 59
    .line 60
    const/16 p1, 0x4f

    .line 61
    .line 62
    const-string v0, "LmManager.java"

    .line 63
    .line 64
    const-string v1, "com/google/android/apps/inputmethod/libs/delight5/LmManager$1"

    .line 65
    .line 66
    const-string v2, "onSuccess"

    .line 67
    .line 68
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    check-cast p0, Lxhd;

    .line 73
    .line 74
    const-string p1, "Bundled delight sync success"

    .line 75
    .line 76
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    :goto_0
    return-void
.end method
