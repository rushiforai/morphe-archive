.class public Ljob;
.super Lojv;
.source "PG"

# interfaces
.implements Ljnq;
.implements Lpns;
.implements Lobz;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Ljok;

.field private final c:Lqhw;

.field private final d:Lgxl;

.field private final e:Lpoa;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljob;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Llhc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Ljob;->c:Lqhw;

    .line 5
    .line 6
    new-instance p2, Ljoa;

    .line 7
    .line 8
    invoke-direct {p2, p0, p3}, Ljoa;-><init>(Ljob;Llhc;)V

    .line 9
    .line 10
    .line 11
    iput-object p2, p0, Ljob;->d:Lgxl;

    .line 12
    .line 13
    new-instance p2, Lpoa;

    .line 14
    .line 15
    const p3, 0x7f170eca

    .line 16
    .line 17
    .line 18
    invoke-direct {p2, p0, p1, p3}, Lpoa;-><init>(Ljava/lang/Object;Landroid/content/Context;I)V

    .line 19
    .line 20
    .line 21
    iput-object p2, p0, Ljob;->e:Lpoa;

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final H(Lqge;)Z
    .locals 0

    .line 1
    sget-object p0, Lhab;->g:Lqge;

    .line 2
    .line 3
    invoke-virtual {p1, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final J(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 2

    .line 1
    iget-object v0, p0, Ljob;->d:Lgxl;

    .line 2
    .line 3
    move-object v1, p7

    .line 4
    new-instance p7, Lgxm;

    .line 5
    .line 6
    invoke-direct {p7, v1, v0}, Lgxm;-><init>(Lpnr;Lgxl;)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Ljob;->e:Lpoa;

    .line 10
    .line 11
    invoke-virtual/range {p0 .. p7}, Lpoa;->a(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final synthetic K(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final a(Ljok;)V
    .locals 8

    .line 1
    sget-object v0, Ljob;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0x62

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureExtension"

    .line 12
    .line 13
    const-string v4, "onKeyboardActivated"

    .line 14
    .line 15
    const-string v5, "OcrCaptureExtension.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    invoke-interface {v1}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    iput-object p1, p0, Ljob;->b:Ljok;

    .line 27
    .line 28
    new-instance v1, Ljnn;

    .line 29
    .line 30
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    invoke-virtual {v2}, Loki;->j()Landroid/content/Context;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    sget-object v6, Lnds;->a:Lndt;

    .line 39
    .line 40
    iget-object v7, p0, Ljob;->c:Lqhw;

    .line 41
    .line 42
    invoke-direct {v1, v2, p0, v6, v7}, Ljnn;-><init>(Landroid/content/Context;Ljob;Lndt;Lqhw;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-virtual {p0}, Loki;->n()Landroid/view/inputmethod/EditorInfo;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    sget-object v2, Ljoo;->e:Lomh;

    .line 54
    .line 55
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    check-cast v2, Ljava/lang/Boolean;

    .line 60
    .line 61
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    if-eqz v2, :cond_0

    .line 66
    .line 67
    iget-object v2, v1, Ljnn;->b:Landroid/content/Context;

    .line 68
    .line 69
    const-string v6, "android.permission.CAMERA"

    .line 70
    .line 71
    filled-new-array {v6}, [Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    invoke-static {v2, v7}, Lqtj;->c(Landroid/content/Context;[Ljava/lang/String;)Z

    .line 76
    .line 77
    .line 78
    move-result v2

    .line 79
    if-nez v2, :cond_0

    .line 80
    .line 81
    iget-object v2, v1, Ljnn;->c:Lqte;

    .line 82
    .line 83
    invoke-virtual {v2, v6}, Lqte;->r(Ljava/lang/String;)Z

    .line 84
    .line 85
    .line 86
    move-result v2

    .line 87
    if-eqz v2, :cond_0

    .line 88
    .line 89
    sget-object p1, Ljnn;->a:Lxhg;

    .line 90
    .line 91
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    check-cast p1, Lxhd;

    .line 96
    .line 97
    const/16 v0, 0x3a

    .line 98
    .line 99
    const-string v2, "CameraPermissionsManager.java"

    .line 100
    .line 101
    const-string v3, "com/google/android/apps/inputmethod/libs/search/ocr/CameraPermissionsManager"

    .line 102
    .line 103
    const-string v4, "checkAndRequestPermission"

    .line 104
    .line 105
    invoke-interface {p1, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    check-cast p1, Lxhd;

    .line 110
    .line 111
    const-string v0, "Permission was denied. Show camera permission promo."

    .line 112
    .line 113
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    sget-object p1, Lnqi;->b:Lnqi;

    .line 117
    .line 118
    new-instance v0, Liwx;

    .line 119
    .line 120
    const/16 v2, 0xc

    .line 121
    .line 122
    const/4 v3, 0x0

    .line 123
    invoke-direct {v0, v1, p0, v2, v3}, Liwx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 124
    .line 125
    .line 126
    invoke-interface {p1, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 127
    .line 128
    .line 129
    goto :goto_0

    .line 130
    :cond_0
    invoke-virtual {v1, p0}, Ljnn;->a(Landroid/view/inputmethod/EditorInfo;)Z

    .line 131
    .line 132
    .line 133
    move-result p0

    .line 134
    if-eqz p0, :cond_1

    .line 135
    .line 136
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    check-cast p0, Lxhd;

    .line 141
    .line 142
    const/16 v0, 0x68

    .line 143
    .line 144
    invoke-interface {p0, v3, v4, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    check-cast p0, Lxhd;

    .line 149
    .line 150
    const-string v0, "Camera permission granted."

    .line 151
    .line 152
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {p1}, Ljok;->f()V

    .line 156
    .line 157
    .line 158
    :cond_1
    :goto_0
    return-void
.end method

.method public final c()V
    .locals 0

    .line 1
    const-string p0, "Must be created on UI thread"

    .line 2
    .line 3
    invoke-static {p0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d()V
    .locals 5

    .line 1
    sget-object v0, Ljob;->a:Lxhg;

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
    const/16 v1, 0xa3

    .line 10
    .line 11
    const-string v2, "OcrCaptureExtension.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureExtension"

    .line 14
    .line 15
    const-string v4, "onKeyboardDeactivate"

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
    invoke-interface {v0}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    iput-object v0, p0, Ljob;->b:Ljok;

    .line 28
    .line 29
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "OcrCaptureExtension"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic hi(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final declared-synchronized if()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "Must be created on UI thread"

    .line 3
    .line 4
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw v0

    .line 11
    :catchall_0
    move-exception v0

    .line 12
    goto :goto_0
.end method
