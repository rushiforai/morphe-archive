.class public final synthetic Ljnt;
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
    iput p2, p0, Ljnt;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljnt;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final d(Ljava/lang/Exception;)V
    .locals 9

    .line 1
    iget v0, p0, Ljnt;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_3

    .line 5
    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    iget-object p0, p0, Ljnt;->a:Ljava/lang/Object;

    .line 15
    .line 16
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 17
    .line 18
    check-cast p0, Lqip;

    .line 19
    .line 20
    iget-object p0, p0, Lqip;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 21
    .line 22
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    sget-object p0, Lqip;->a:Lxhg;

    .line 26
    .line 27
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    const/16 v4, 0xfa

    .line 32
    .line 33
    const-string v5, "BaseClearcutAdapter.java"

    .line 34
    .line 35
    const-string v1, "Failed to check checkbox status."

    .line 36
    .line 37
    const-string v2, "com/google/android/libraries/inputmethod/metrics/clearcut/BaseClearcutAdapter"

    .line 38
    .line 39
    const-string v3, "queryAndUpdateUserCheckboxOptIn"

    .line 40
    .line 41
    move-object v6, p1

    .line 42
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 43
    .line 44
    .line 45
    return-void

    .line 46
    :cond_0
    move-object v6, p1

    .line 47
    nop

    .line 48
    instance-of p1, v6, Lljf;

    .line 49
    .line 50
    if-eqz p1, :cond_4

    .line 51
    .line 52
    move-object p1, v6

    .line 53
    check-cast p1, Lljf;

    .line 54
    .line 55
    iget-object p1, p1, Lljf;->a:Lcom/google/android/gms/common/api/Status;

    .line 56
    .line 57
    iget-object p1, p1, Lcom/google/android/gms/common/api/Status;->i:Llhx;

    .line 58
    .line 59
    if-eqz p1, :cond_4

    .line 60
    .line 61
    iget p1, p1, Llhx;->c:I

    .line 62
    .line 63
    const/16 v0, 0x18

    .line 64
    .line 65
    if-ne p1, v0, :cond_4

    .line 66
    .line 67
    iget-object p0, p0, Ljnt;->a:Ljava/lang/Object;

    .line 68
    .line 69
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 70
    .line 71
    .line 72
    move-result-wide v0

    .line 73
    check-cast p0, Lmca;

    .line 74
    .line 75
    iget-object p0, p0, Lmca;->c:Ljava/util/concurrent/atomic/AtomicLong;

    .line 76
    .line 77
    invoke-virtual {p0, v0, v1}, Ljava/util/concurrent/atomic/AtomicLong;->set(J)V

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_1
    move-object v6, p1

    .line 82
    sget-object p1, Ljxw;->a:Lxhg;

    .line 83
    .line 84
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    const/16 v4, 0x68

    .line 89
    .line 90
    const-string v5, "SharingLinkReceiveModule.java"

    .line 91
    .line 92
    const-string v1, "Failed to get dynamic link"

    .line 93
    .line 94
    const-string v2, "com/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveModule"

    .line 95
    .line 96
    const-string v3, "getPendingDynamicLinkAndMaybeShowDialog"

    .line 97
    .line 98
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 99
    .line 100
    .line 101
    iget-object p0, p0, Ljnt;->a:Ljava/lang/Object;

    .line 102
    .line 103
    check-cast p0, Ljxw;

    .line 104
    .line 105
    invoke-virtual {p0}, Ljxw;->c()V

    .line 106
    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_2
    move-object v6, p1

    .line 110
    sget-object p1, Like;->a:Lxhg;

    .line 111
    .line 112
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    const/16 v4, 0x5d

    .line 117
    .line 118
    const-string v5, "MigrationModule.java"

    .line 119
    .line 120
    const-string v1, "Failed to get dynamic link"

    .line 121
    .line 122
    const-string v2, "com/google/android/apps/inputmethod/libs/migration/MigrationModule"

    .line 123
    .line 124
    const-string v3, "getPendingDynamicLinkAndMaybeShowDialog"

    .line 125
    .line 126
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 127
    .line 128
    .line 129
    iget-object p0, p0, Ljnt;->a:Ljava/lang/Object;

    .line 130
    .line 131
    check-cast p0, Like;

    .line 132
    .line 133
    invoke-virtual {p0}, Like;->b()V

    .line 134
    .line 135
    .line 136
    goto :goto_0

    .line 137
    :cond_3
    move-object v6, p1

    .line 138
    sget-object p1, Ljnw;->a:Lxhg;

    .line 139
    .line 140
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 141
    .line 142
    .line 143
    move-result-object v2

    .line 144
    move-object v8, v6

    .line 145
    const/16 v6, 0x3c

    .line 146
    .line 147
    const-string v7, "MlKitModuleManager.java"

    .line 148
    .line 149
    const-string v3, "Failed to get module availability."

    .line 150
    .line 151
    const-string v4, "com/google/android/apps/inputmethod/libs/search/ocr/MlKitModuleManager"

    .line 152
    .line 153
    const-string v5, "onCreate"

    .line 154
    .line 155
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 156
    .line 157
    .line 158
    sget-object p1, Ljow;->n:Ljow;

    .line 159
    .line 160
    new-array v0, v1, [Ljava/lang/Object;

    .line 161
    .line 162
    sget-object v1, Ljoy;->d:Ljoy;

    .line 163
    .line 164
    const/4 v2, 0x0

    .line 165
    aput-object v1, v0, v2

    .line 166
    .line 167
    iget-object p0, p0, Ljnt;->a:Ljava/lang/Object;

    .line 168
    .line 169
    check-cast p0, Ljnw;

    .line 170
    .line 171
    iget-object p0, p0, Ljnw;->c:Lqhw;

    .line 172
    .line 173
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    :cond_4
    :goto_0
    return-void
.end method
