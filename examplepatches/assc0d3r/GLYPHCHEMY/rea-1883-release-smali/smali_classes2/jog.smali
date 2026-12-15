.class public final synthetic Ljog;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmgo;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljog;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljog;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final d(Ljava/lang/Exception;)V
    .locals 11

    .line 1
    iget v0, p0, Ljog;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    if-eq v0, v3, :cond_1

    .line 9
    .line 10
    const/4 v3, 0x2

    .line 11
    if-eq v0, v3, :cond_0

    .line 12
    .line 13
    sget-object v0, Lcom/google/android/libraries/inputmethod/launcher/LauncherActivity;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    const/16 v7, 0x59

    .line 20
    .line 21
    const-string v8, "LauncherActivity.java"

    .line 22
    .line 23
    const-string v4, "Failed to get dynamic link"

    .line 24
    .line 25
    const-string v5, "com/google/android/libraries/inputmethod/launcher/LauncherActivity"

    .line 26
    .line 27
    const-string v6, "handleDynamicLink"

    .line 28
    .line 29
    move-object v9, p1

    .line 30
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 31
    .line 32
    .line 33
    iget-object p0, p0, Ljog;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p0, Lcom/google/android/libraries/inputmethod/launcher/LauncherActivity;

    .line 36
    .line 37
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/launcher/LauncherActivity;->b(Z)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    move-object v10, p1

    .line 42
    iget-object p0, p0, Ljog;->a:Ljava/lang/Object;

    .line 43
    .line 44
    sget-object p1, Lnqi;->b:Lnqi;

    .line 45
    .line 46
    new-instance v0, Logt;

    .line 47
    .line 48
    const/4 v2, 0x0

    .line 49
    invoke-direct {v0, p0, v10, v1, v2}, Logt;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 50
    .line 51
    .line 52
    invoke-interface {p1, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    move-object v10, p1

    .line 57
    sget-object p1, Ljnw;->a:Lxhg;

    .line 58
    .line 59
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    const/16 v8, 0x5d

    .line 64
    .line 65
    const-string v9, "MlKitModuleManager.java"

    .line 66
    .line 67
    const-string v5, "Modules install request has failed."

    .line 68
    .line 69
    const-string v6, "com/google/android/apps/inputmethod/libs/search/ocr/MlKitModuleManager"

    .line 70
    .line 71
    const-string v7, "tryToInstallModules"

    .line 72
    .line 73
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 74
    .line 75
    .line 76
    sget-object p1, Ljow;->n:Ljow;

    .line 77
    .line 78
    new-array v0, v3, [Ljava/lang/Object;

    .line 79
    .line 80
    sget-object v1, Ljoy;->g:Ljoy;

    .line 81
    .line 82
    aput-object v1, v0, v2

    .line 83
    .line 84
    iget-object p0, p0, Ljog;->a:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p0, Ljnw;

    .line 87
    .line 88
    iget-object p0, p0, Ljnw;->c:Lqhw;

    .line 89
    .line 90
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_2
    move-object v10, p1

    .line 95
    sget-object p1, Ljok;->a:Lxhg;

    .line 96
    .line 97
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object v4

    .line 101
    const/16 v8, 0x22c

    .line 102
    .line 103
    const-string v9, "OcrCaptureKeyboardPeer.java"

    .line 104
    .line 105
    const-string v5, "Failed to process results."

    .line 106
    .line 107
    const-string v6, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureKeyboardPeer"

    .line 108
    .line 109
    const-string v7, "processBitmap"

    .line 110
    .line 111
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 112
    .line 113
    .line 114
    iget-object p0, p0, Ljog;->a:Ljava/lang/Object;

    .line 115
    .line 116
    check-cast p0, Ljok;

    .line 117
    .line 118
    iput v1, p0, Ljok;->w:I

    .line 119
    .line 120
    sget-object p1, Ljow;->n:Ljow;

    .line 121
    .line 122
    new-array v0, v3, [Ljava/lang/Object;

    .line 123
    .line 124
    sget-object v1, Ljoy;->b:Ljoy;

    .line 125
    .line 126
    aput-object v1, v0, v2

    .line 127
    .line 128
    iget-object v1, p0, Ljok;->m:Lqhw;

    .line 129
    .line 130
    invoke-interface {v1, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 131
    .line 132
    .line 133
    iget-object p1, p0, Ljok;->j:Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

    .line 134
    .line 135
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;->b()V

    .line 136
    .line 137
    .line 138
    iget-object p1, p0, Ljok;->b:Landroid/content/Context;

    .line 139
    .line 140
    const v0, 0x7f14116a

    .line 141
    .line 142
    .line 143
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    invoke-static {p1, v0}, Lkvl;->af(Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {p0}, Ljok;->d()V

    .line 151
    .line 152
    .line 153
    :goto_0
    return-void
.end method
