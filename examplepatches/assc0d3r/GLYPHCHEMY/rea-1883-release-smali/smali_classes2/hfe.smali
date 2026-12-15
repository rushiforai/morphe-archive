.class public final Lhfe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lhfk;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Z

.field public final c:Ljava/lang/String;

.field public d:Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/Interpreter;

.field public final e:Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

.field public f:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/CompositeIntentClassifier"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhfe;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lovx;->b:Lomh;

    .line 5
    .line 6
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Ljava/lang/Boolean;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    iput-boolean v0, p0, Lhfe;->b:Z

    .line 17
    .line 18
    sget-object v0, Lovx;->m:Lomh;

    .line 19
    .line 20
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Ljava/lang/String;

    .line 25
    .line 26
    iput-object v0, p0, Lhfe;->c:Ljava/lang/String;

    .line 27
    .line 28
    sget-object v0, Lovx;->q:Lomh;

    .line 29
    .line 30
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Ljava/lang/Double;

    .line 35
    .line 36
    invoke-virtual {v0}, Ljava/lang/Double;->doubleValue()D

    .line 37
    .line 38
    .line 39
    move-result-wide v1

    .line 40
    sget-object v3, Lhfe;->a:Lxhg;

    .line 41
    .line 42
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    check-cast v3, Lxhd;

    .line 47
    .line 48
    const/16 v4, 0x30

    .line 49
    .line 50
    const-string v5, "CompositeIntentClassifier.java"

    .line 51
    .line 52
    const-string v6, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/CompositeIntentClassifier"

    .line 53
    .line 54
    const-string v7, "<init>"

    .line 55
    .line 56
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    check-cast v3, Lxhd;

    .line 61
    .line 62
    const-string v4, "Determined SmartEdit intent-classifier threshold: %f [SDG]"

    .line 63
    .line 64
    invoke-interface {v3, v4, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    new-instance v3, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

    .line 68
    .line 69
    invoke-static {v1, v2}, Ljava/lang/Double;->isInfinite(D)Z

    .line 70
    .line 71
    .line 72
    move-result v4

    .line 73
    if-nez v4, :cond_0

    .line 74
    .line 75
    invoke-static {v1, v2}, Ljava/lang/Double;->isNaN(D)Z

    .line 76
    .line 77
    .line 78
    move-result v1

    .line 79
    if-nez v1, :cond_0

    .line 80
    .line 81
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    goto :goto_0

    .line 86
    :cond_0
    sget-object v0, Lwpr;->a:Lwpr;

    .line 87
    .line 88
    :goto_0
    invoke-direct {v3, v0}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;-><init>(Lwrk;)V

    .line 89
    .line 90
    .line 91
    iput-object v3, p0, Lhfe;->e:Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

    .line 92
    .line 93
    invoke-static {}, Lhes;->b()Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    iput-object v0, p0, Lhfe;->f:Ljava/lang/String;

    .line 98
    .line 99
    if-nez v0, :cond_1

    .line 100
    .line 101
    const-string v0, ""

    .line 102
    .line 103
    iput-object v0, p0, Lhfe;->f:Ljava/lang/String;

    .line 104
    .line 105
    :cond_1
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;)Lycb;
    .locals 9

    .line 1
    invoke-virtual {p0}, Lhfe;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_4

    .line 6
    .line 7
    sget-object v0, Lovx;->a:Lomh;

    .line 8
    .line 9
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const/4 v1, 0x0

    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    :try_start_0
    new-instance v0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/Interpreter;

    .line 23
    .line 24
    invoke-direct {v0}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/Interpreter;-><init>()V
    :try_end_0
    .catch Lwsr; {:try_start_0 .. :try_end_0} :catch_0

    .line 25
    .line 26
    .line 27
    move-object v1, v0

    .line 28
    goto :goto_0

    .line 29
    :catch_0
    move-exception v0

    .line 30
    move-object v8, v0

    .line 31
    sget-object v0, Lhfe;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    const-string v3, "Failed to initialize SmartEdit interpreter"

    .line 38
    .line 39
    const-string v4, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/CompositeIntentClassifier"

    .line 40
    .line 41
    const-string v5, "initializeInterpreter"

    .line 42
    .line 43
    const/16 v6, 0x51

    .line 44
    .line 45
    const-string v7, "CompositeIntentClassifier.java"

    .line 46
    .line 47
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 48
    .line 49
    .line 50
    :cond_0
    :goto_0
    iput-object v1, p0, Lhfe;->d:Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/Interpreter;

    .line 51
    .line 52
    iget-object p0, p0, Lhfe;->e:Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

    .line 53
    .line 54
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->b:Ljava/lang/Object;

    .line 55
    .line 56
    monitor-enter v1

    .line 57
    :try_start_1
    iget v0, p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->h:I

    .line 58
    .line 59
    const/4 v2, 0x3

    .line 60
    if-ne v0, v2, :cond_1

    .line 61
    .line 62
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 63
    .line 64
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    monitor-exit v1

    .line 69
    goto :goto_2

    .line 70
    :cond_1
    iget v0, p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->h:I

    .line 71
    .line 72
    const/4 v3, 0x2

    .line 73
    if-ne v0, v3, :cond_3

    .line 74
    .line 75
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->g:Lycb;

    .line 76
    .line 77
    if-nez p0, :cond_2

    .line 78
    .line 79
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 80
    .line 81
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    :cond_2
    monitor-exit v1

    .line 86
    goto :goto_2

    .line 87
    :cond_3
    iput v3, p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->h:I

    .line 88
    .line 89
    invoke-static {p1}, Lhfh;->b(Landroid/content/Context;)Lycb;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    const-string v4, "com.google.android.apps.inputmethod.libs.ngalab.smartedit_model"

    .line 94
    .line 95
    sget-object v5, Lovx;->w:Lomh;

    .line 96
    .line 97
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v5

    .line 101
    check-cast v5, Ljava/lang/String;

    .line 102
    .line 103
    const-string v6, "mobilebert.quantized.tflite_nocompress"

    .line 104
    .line 105
    sget-object v7, Lovx;->v:Lomh;

    .line 106
    .line 107
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v7

    .line 111
    check-cast v7, Ljava/lang/String;

    .line 112
    .line 113
    invoke-static {p1, v4, v5, v6, v7}, Lhfh;->a(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lycb;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    new-array v3, v3, [Lycb;

    .line 118
    .line 119
    const/4 v4, 0x0

    .line 120
    aput-object v0, v3, v4

    .line 121
    .line 122
    const/4 v4, 0x1

    .line 123
    aput-object p1, v3, v4

    .line 124
    .line 125
    invoke-static {v3}, Lxku;->aK([Lycb;)Laccp;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    new-instance v4, Lftq;

    .line 130
    .line 131
    invoke-direct {v4, p0, v0, p1, v2}, Lftq;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 132
    .line 133
    .line 134
    sget-object p1, Lyav;->a:Lyav;

    .line 135
    .line 136
    invoke-virtual {v3, v4, p1}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->g:Lycb;

    .line 141
    .line 142
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->g:Lycb;

    .line 143
    .line 144
    monitor-exit v1

    .line 145
    goto :goto_2

    .line 146
    :goto_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 147
    throw p0

    .line 148
    :catchall_0
    move-exception v0

    .line 149
    move-object p0, v0

    .line 150
    goto :goto_1

    .line 151
    :cond_4
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 152
    .line 153
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    :goto_2
    return-object p0
.end method

.method public final b()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhfe;->e:Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->b()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
