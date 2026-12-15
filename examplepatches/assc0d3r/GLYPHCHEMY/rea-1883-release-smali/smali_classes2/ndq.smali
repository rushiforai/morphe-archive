.class public abstract Lndq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lndr;


# static fields
.field public static final a:Lxhg;


# instance fields
.field protected final b:I

.field private e:Landroid/os/IBinder;

.field private f:Z

.field private g:Z

.field private h:Z

.field private i:Z

.field private j:F

.field private k:Ljava/lang/Boolean;

.field private l:Lpmi;

.field private m:Lriv;

.field private n:Landroid/content/BroadcastReceiver;

.field private final o:Lpjq;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/alertdialog/AbstractAlertDialogBuilder"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lndq;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method protected constructor <init>(I)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lndq;->f:Z

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    iput-boolean v1, p0, Lndq;->g:Z

    .line 9
    .line 10
    iput-boolean v1, p0, Lndq;->h:Z

    .line 11
    .line 12
    iput-boolean v0, p0, Lndq;->i:Z

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Lndq;->k:Ljava/lang/Boolean;

    .line 16
    .line 17
    new-instance v0, Lpjr;

    .line 18
    .line 19
    invoke-direct {v0}, Lpjq;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lndq;->o:Lpjq;

    .line 23
    .line 24
    iput p1, p0, Lndq;->b:I

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Z)Landroid/app/Dialog;
    .locals 6

    .line 1
    invoke-static {p1}, Lndz;->a(Ljava/lang/String;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_9

    .line 6
    .line 7
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    new-instance v1, Lndz;

    .line 12
    .line 13
    const/4 v2, 0x1

    .line 14
    const/4 v3, 0x0

    .line 15
    invoke-direct {v1, p1, v2, p0, v3}, Lndz;-><init>(Ljava/lang/String;ILndr;Landroid/app/Dialog;)V

    .line 16
    .line 17
    .line 18
    const-string v2, "AlertDialogLifecycleNotification.notifyOnPrepare->NotificationCenter.notify"

    .line 19
    .line 20
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    .line 26
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0}, Lndq;->b()Landroid/app/Dialog;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {v0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    iget-object v2, p0, Lndq;->e:Landroid/os/IBinder;

    .line 38
    .line 39
    const/4 v3, 0x2

    .line 40
    if-eqz v1, :cond_3

    .line 41
    .line 42
    if-eqz v2, :cond_3

    .line 43
    .line 44
    invoke-virtual {v1}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    iput-object v2, v4, Landroid/view/WindowManager$LayoutParams;->token:Landroid/os/IBinder;

    .line 49
    .line 50
    const/16 v2, 0x3eb

    .line 51
    .line 52
    iput v2, v4, Landroid/view/WindowManager$LayoutParams;->type:I

    .line 53
    .line 54
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 55
    .line 56
    const/16 v5, 0x1c

    .line 57
    .line 58
    if-lt v2, v5, :cond_0

    .line 59
    .line 60
    iget-object v2, p0, Lndq;->o:Lpjq;

    .line 61
    .line 62
    invoke-virtual {v2}, Lpjq;->e()Landroid/view/Window;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    if-eqz v2, :cond_0

    .line 67
    .line 68
    invoke-virtual {v2}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    if-eqz v2, :cond_0

    .line 73
    .line 74
    invoke-static {v2}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowManager$LayoutParams;)I

    .line 75
    .line 76
    .line 77
    move-result v2

    .line 78
    invoke-static {v4, v2}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowManager$LayoutParams;I)V

    .line 79
    .line 80
    .line 81
    :cond_0
    invoke-virtual {v1, v4}, Landroid/view/Window;->setAttributes(Landroid/view/WindowManager$LayoutParams;)V

    .line 82
    .line 83
    .line 84
    iget-boolean v2, p0, Lndq;->f:Z

    .line 85
    .line 86
    if-nez v2, :cond_1

    .line 87
    .line 88
    const/16 v2, 0x8

    .line 89
    .line 90
    invoke-virtual {v1, v2}, Landroid/view/Window;->addFlags(I)V

    .line 91
    .line 92
    .line 93
    :cond_1
    iget v2, p0, Lndq;->j:F

    .line 94
    .line 95
    const/4 v4, 0x0

    .line 96
    cmpl-float v4, v2, v4

    .line 97
    .line 98
    if-lez v4, :cond_2

    .line 99
    .line 100
    invoke-virtual {v1, v2}, Landroid/view/Window;->setDimAmount(F)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v1, v3}, Landroid/view/Window;->addFlags(I)V

    .line 104
    .line 105
    .line 106
    :cond_2
    iget-boolean v2, p0, Lndq;->g:Z

    .line 107
    .line 108
    if-eqz v2, :cond_3

    .line 109
    .line 110
    const/high16 v2, 0x20000

    .line 111
    .line 112
    invoke-virtual {v1, v2}, Landroid/view/Window;->addFlags(I)V

    .line 113
    .line 114
    .line 115
    :cond_3
    iget-object v1, p0, Lndq;->k:Ljava/lang/Boolean;

    .line 116
    .line 117
    if-eqz v1, :cond_4

    .line 118
    .line 119
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 120
    .line 121
    .line 122
    move-result v1

    .line 123
    invoke-virtual {v0, v1}, Landroid/app/Dialog;->setCanceledOnTouchOutside(Z)V

    .line 124
    .line 125
    .line 126
    :cond_4
    invoke-virtual {v0}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    .line 127
    .line 128
    .line 129
    move-result-object v1

    .line 130
    invoke-static {v1}, Lpjh;->aR(Landroid/content/Context;)Z

    .line 131
    .line 132
    .line 133
    move-result v1

    .line 134
    if-nez v1, :cond_6

    .line 135
    .line 136
    new-instance v1, Lnbe;

    .line 137
    .line 138
    invoke-direct {v1, v0, v3}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 139
    .line 140
    .line 141
    iget-boolean v2, p0, Lndq;->i:Z

    .line 142
    .line 143
    if-eqz v2, :cond_5

    .line 144
    .line 145
    new-instance v2, Lndn;

    .line 146
    .line 147
    invoke-direct {v2, p0, v1}, Lndn;-><init>(Lndq;Ljava/lang/Runnable;)V

    .line 148
    .line 149
    .line 150
    iput-object v2, p0, Lndq;->l:Lpmi;

    .line 151
    .line 152
    sget-object v4, Lyav;->a:Lyav;

    .line 153
    .line 154
    invoke-virtual {v2, v4}, Lpmi;->e(Ljava/util/concurrent/Executor;)V

    .line 155
    .line 156
    .line 157
    :cond_5
    new-instance v2, Lndo;

    .line 158
    .line 159
    invoke-direct {v2, p0, v1}, Lndo;-><init>(Lndq;Ljava/lang/Runnable;)V

    .line 160
    .line 161
    .line 162
    iput-object v2, p0, Lndq;->m:Lriv;

    .line 163
    .line 164
    sget-object v1, Lnqi;->b:Lnqi;

    .line 165
    .line 166
    invoke-virtual {v2, v1}, Lriv;->d(Ljava/util/concurrent/Executor;)V

    .line 167
    .line 168
    .line 169
    :cond_6
    iget-boolean v1, p0, Lndq;->h:Z

    .line 170
    .line 171
    if-eqz v1, :cond_7

    .line 172
    .line 173
    new-instance v1, Lndp;

    .line 174
    .line 175
    invoke-direct {v1, p0, v0}, Lndp;-><init>(Lndq;Landroid/app/Dialog;)V

    .line 176
    .line 177
    .line 178
    iput-object v1, p0, Lndq;->n:Landroid/content/BroadcastReceiver;

    .line 179
    .line 180
    invoke-virtual {v0}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    .line 181
    .line 182
    .line 183
    move-result-object v1

    .line 184
    iget-object v2, p0, Lndq;->n:Landroid/content/BroadcastReceiver;

    .line 185
    .line 186
    new-instance v4, Landroid/content/IntentFilter;

    .line 187
    .line 188
    const-string v5, "android.intent.action.CLOSE_SYSTEM_DIALOGS"

    .line 189
    .line 190
    invoke-direct {v4, v5}, Landroid/content/IntentFilter;-><init>(Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    const/4 v5, 0x0

    .line 194
    invoke-static {v1, v2, v4, v5}, Lpjh;->aS(Landroid/content/Context;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;Z)Landroid/content/Intent;

    .line 195
    .line 196
    .line 197
    :cond_7
    invoke-static {v3, p1, v0}, Lndz;->c(ILjava/lang/String;Landroid/app/Dialog;)V

    .line 198
    .line 199
    .line 200
    new-instance v1, Lndk;

    .line 201
    .line 202
    invoke-direct {v1, p0, v0, p2, p1}, Lndk;-><init>(Lndq;Landroid/app/Dialog;ZLjava/lang/String;)V

    .line 203
    .line 204
    .line 205
    invoke-virtual {v0, v1}, Landroid/app/Dialog;->setOnShowListener(Landroid/content/DialogInterface$OnShowListener;)V

    .line 206
    .line 207
    .line 208
    if-nez p2, :cond_8

    .line 209
    .line 210
    new-instance p2, Lndl;

    .line 211
    .line 212
    invoke-direct {p2, p0, p1, v0}, Lndl;-><init>(Lndq;Ljava/lang/String;Landroid/app/Dialog;)V

    .line 213
    .line 214
    .line 215
    invoke-virtual {v0, p2}, Landroid/app/Dialog;->setOnCancelListener(Landroid/content/DialogInterface$OnCancelListener;)V

    .line 216
    .line 217
    .line 218
    new-instance p2, Lndm;

    .line 219
    .line 220
    invoke-direct {p2, p0, p1, v0}, Lndm;-><init>(Lndq;Ljava/lang/String;Landroid/app/Dialog;)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v0, p2}, Landroid/app/Dialog;->setOnDismissListener(Landroid/content/DialogInterface$OnDismissListener;)V

    .line 224
    .line 225
    .line 226
    :cond_8
    return-object v0

    .line 227
    :catchall_0
    move-exception p0

    .line 228
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 229
    .line 230
    .line 231
    throw p0

    .line 232
    :cond_9
    const-string p0, "Alert dialog lifecycle listener not found for "

    .line 233
    .line 234
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 239
    .line 240
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    throw p1
.end method

.method protected abstract b()Landroid/app/Dialog;
.end method

.method public final synthetic c(I)Lndr;
    .locals 1

    .line 1
    invoke-interface {p0}, Lndr;->p()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p1}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0, v0}, Lndr;->o(Landroid/graphics/drawable/Drawable;)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-interface {p0, p1}, Lndr;->t(I)V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-object p0
.end method

.method final d(Ljava/lang/String;Landroid/app/Dialog;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lndq;->l:Lpmi;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Lpmi;->g()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lndq;->l:Lpmi;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lndq;->m:Lriv;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {v0}, Lriv;->f()V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lndq;->m:Lriv;

    .line 19
    .line 20
    :cond_1
    iget-object v0, p0, Lndq;->n:Landroid/content/BroadcastReceiver;

    .line 21
    .line 22
    if-eqz v0, :cond_2

    .line 23
    .line 24
    invoke-virtual {p2}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    iget-object v2, p0, Lndq;->n:Landroid/content/BroadcastReceiver;

    .line 29
    .line 30
    invoke-virtual {v0, v2}, Landroid/content/Context;->unregisterReceiver(Landroid/content/BroadcastReceiver;)V

    .line 31
    .line 32
    .line 33
    iput-object v1, p0, Lndq;->n:Landroid/content/BroadcastReceiver;

    .line 34
    .line 35
    :cond_2
    const/4 p0, 0x5

    .line 36
    invoke-static {p0, p1, p2}, Lndz;->c(ILjava/lang/String;Landroid/app/Dialog;)V

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method protected e(Landroid/app/Dialog;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final f(Ljava/lang/String;)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lndq;->p()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-class v1, Landroid/app/Activity;

    .line 6
    .line 7
    invoke-static {v0, v1}, Lpjh;->aK(Landroid/content/Context;Ljava/lang/Class;)Landroid/content/ContextWrapper;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Landroid/app/Activity;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0, p1, v0}, Lndq;->g(Ljava/lang/String;Landroid/app/Activity;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget-object v0, p0, Lndq;->o:Lpjq;

    .line 20
    .line 21
    invoke-virtual {v0}, Lpjq;->b()Landroid/os/IBinder;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    iput-object v1, p0, Lndq;->e:Landroid/os/IBinder;

    .line 26
    .line 27
    invoke-virtual {v0}, Lpjq;->d()Landroid/view/View;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iget-object v1, p0, Lndq;->e:Landroid/os/IBinder;

    .line 32
    .line 33
    const-string v2, "showDialog"

    .line 34
    .line 35
    const-string v3, "com/google/android/libraries/inputmethod/alertdialog/AbstractAlertDialogBuilder"

    .line 36
    .line 37
    const-string v4, "AbstractAlertDialogBuilder.java"

    .line 38
    .line 39
    if-nez v1, :cond_1

    .line 40
    .line 41
    sget-object p0, Lndq;->a:Lxhg;

    .line 42
    .line 43
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Lxhd;

    .line 48
    .line 49
    const/16 p1, 0xaf

    .line 50
    .line 51
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    check-cast p0, Lxhd;

    .line 56
    .line 57
    const-string p1, "null window token"

    .line 58
    .line 59
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    if-eqz v0, :cond_2

    .line 64
    .line 65
    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 66
    .line 67
    .line 68
    move-result v0

    .line 69
    if-eqz v0, :cond_2

    .line 70
    .line 71
    const/4 v0, 0x0

    .line 72
    invoke-virtual {p0, p1, v0}, Lndq;->a(Ljava/lang/String;Z)Landroid/app/Dialog;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-virtual {p0}, Landroid/app/Dialog;->show()V

    .line 77
    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_2
    sget-object p0, Lndq;->a:Lxhg;

    .line 81
    .line 82
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    check-cast p0, Lxhd;

    .line 87
    .line 88
    const/16 p1, 0xb1

    .line 89
    .line 90
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    check-cast p0, Lxhd;

    .line 95
    .line 96
    const-string p1, "Input window not shown"

    .line 97
    .line 98
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    :goto_0
    return-void
.end method

.method protected g(Ljava/lang/String;Landroid/app/Activity;)V
    .locals 2

    .line 1
    new-instance v0, Lndu;

    .line 2
    .line 3
    invoke-direct {v0}, Lndu;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Lndw;

    .line 7
    .line 8
    iget p0, p0, Lndq;->b:I

    .line 9
    .line 10
    invoke-direct {v1, p1, p0}, Lndw;-><init>(Ljava/lang/String;I)V

    .line 11
    .line 12
    .line 13
    iput-object v1, v0, Lndu;->a:Lndw;

    .line 14
    .line 15
    invoke-virtual {p2}, Landroid/app/Activity;->getFragmentManager()Landroid/app/FragmentManager;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    const-string p1, ""

    .line 20
    .line 21
    invoke-virtual {v0, p0, p1}, Lndu;->show(Landroid/app/FragmentManager;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final h()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lndq;->g:Z

    .line 3
    .line 4
    return-void
.end method

.method public final synthetic i(Landroid/content/DialogInterface$OnClickListener;)V
    .locals 1

    .line 1
    const v0, 0x7f140c0b

    .line 2
    .line 3
    .line 4
    invoke-interface {p0, v0, p1}, Lndr;->A(ILandroid/content/DialogInterface$OnClickListener;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final j()V
    .locals 1

    .line 1
    const/high16 v0, 0x3f000000    # 0.5f

    .line 2
    .line 3
    iput v0, p0, Lndq;->j:F

    .line 4
    .line 5
    return-void
.end method

.method public final k()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lndq;->h:Z

    .line 3
    .line 4
    return-void
.end method

.method public final l()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lndq;->i:Z

    .line 3
    .line 4
    return-void
.end method

.method public final m(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lndq;->f:Z

    .line 2
    .line 3
    return-void
.end method

.method public final n(Z)V
    .locals 0

    .line 1
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Lndq;->k:Ljava/lang/Boolean;

    .line 6
    .line 7
    return-void
.end method

.method public final synthetic o(Landroid/graphics/drawable/Drawable;)V
    .locals 4

    .line 1
    invoke-virtual {p1}, Landroid/graphics/drawable/Drawable;->getConstantState()Landroid/graphics/drawable/Drawable$ConstantState;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-interface {p0, p1}, Lndr;->u(Landroid/graphics/drawable/Drawable;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    new-instance p1, Landroid/util/TypedValue;

    .line 12
    .line 13
    invoke-direct {p1}, Landroid/util/TypedValue;-><init>()V

    .line 14
    .line 15
    .line 16
    invoke-interface {p0}, Lndr;->p()Landroid/content/Context;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-virtual {v1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    const v2, 0x7f0404c8

    .line 25
    .line 26
    .line 27
    const/4 v3, 0x1

    .line 28
    invoke-virtual {v1, v2, p1, v3}, Landroid/content/res/Resources$Theme;->resolveAttribute(ILandroid/util/TypedValue;Z)Z

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable$ConstantState;->newDrawable()Landroid/graphics/drawable/Drawable;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    iget p1, p1, Landroid/util/TypedValue;->data:I

    .line 36
    .line 37
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/Drawable;->setTint(I)V

    .line 38
    .line 39
    .line 40
    invoke-interface {p0, v0}, Lndr;->u(Landroid/graphics/drawable/Drawable;)V

    .line 41
    .line 42
    .line 43
    :goto_0
    return-void
.end method
