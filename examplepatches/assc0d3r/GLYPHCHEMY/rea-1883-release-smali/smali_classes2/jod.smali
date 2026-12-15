.class public final synthetic Ljod;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmgm;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljod;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljod;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lmgt;)V
    .locals 4

    .line 1
    iget v0, p0, Ljod;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v1, p0, Ljod;->a:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    if-eq v0, p0, :cond_0

    .line 9
    .line 10
    check-cast v1, Llrm;

    .line 11
    .line 12
    invoke-virtual {v1}, Llrm;->close()V

    .line 13
    .line 14
    .line 15
    goto :goto_2

    .line 16
    :cond_0
    const-string p0, "QuotaManager.java"

    .line 17
    .line 18
    monitor-enter v1

    .line 19
    :try_start_0
    invoke-virtual {p1}, Lmgt;->g()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    invoke-virtual {p1}, Lmgt;->e()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    if-eqz v0, :cond_1

    .line 30
    .line 31
    invoke-virtual {p1}, Lmgt;->e()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lmhe;

    .line 36
    .line 37
    move-object p1, v1

    .line 38
    check-cast p1, Lflj;

    .line 39
    .line 40
    iput-object p0, p1, Lflj;->e:Lmhe;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_1
    sget-object v0, Lflj;->a:Lxhg;

    .line 44
    .line 45
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Lxhd;

    .line 50
    .line 51
    invoke-virtual {p1}, Lmgt;->d()Ljava/lang/Exception;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    check-cast p1, Lxhd;

    .line 60
    .line 61
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/quota/QuotaManager"

    .line 62
    .line 63
    const-string v2, "activate"

    .line 64
    .line 65
    const/16 v3, 0x69

    .line 66
    .line 67
    invoke-interface {p1, v0, v2, v3, p0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    check-cast p0, Lxhd;

    .line 72
    .line 73
    const-string p1, "Failed to get TrustedTimeClient"

    .line 74
    .line 75
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    :goto_0
    monitor-exit v1

    .line 79
    goto :goto_2

    .line 80
    :goto_1
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 81
    throw p0

    .line 82
    :catchall_0
    move-exception p0

    .line 83
    goto :goto_1

    .line 84
    :cond_2
    sget-object p1, Ljok;->a:Lxhg;

    .line 85
    .line 86
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    check-cast p1, Lxhd;

    .line 91
    .line 92
    const-string v0, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureKeyboardPeer"

    .line 93
    .line 94
    const-string v1, "processBitmap"

    .line 95
    .line 96
    const/16 v2, 0x238

    .line 97
    .line 98
    const-string v3, "OcrCaptureKeyboardPeer.java"

    .line 99
    .line 100
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    check-cast p1, Lxhd;

    .line 105
    .line 106
    const-string v0, "Text recognizer task completed."

    .line 107
    .line 108
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    iget-object p0, p0, Ljod;->a:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast p0, Ljok;

    .line 114
    .line 115
    invoke-virtual {p0}, Ljok;->c()V

    .line 116
    .line 117
    .line 118
    :goto_2
    return-void
.end method
