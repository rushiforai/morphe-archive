.class public final synthetic Lpse;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lpse;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 3

    .line 1
    iget p0, p0, Lpse;->$cid:I

    .line 2
    .line 3
    const/high16 v0, 0x3f800000    # 1.0f

    .line 4
    .line 5
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    packed-switch p0, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 18
    .line 19
    goto :goto_1

    .line 20
    :pswitch_0
    new-instance v0, Llav;

    .line 21
    .line 22
    const-string p0, ""

    .line 23
    .line 24
    const-wide/16 v1, 0x0

    .line 25
    .line 26
    invoke-direct {v0, p0, v1, v2}, Llav;-><init>(Ljava/lang/String;J)V

    .line 27
    .line 28
    .line 29
    goto :goto_1

    .line 30
    :pswitch_1
    invoke-static {}, Landroid/app/ActivityManager;->isUserAMonkey()Z

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    if-eqz p0, :cond_0

    .line 35
    .line 36
    const/4 p0, 0x1

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 39
    .line 40
    const/16 v0, 0x1d

    .line 41
    .line 42
    if-ge p0, v0, :cond_1

    .line 43
    .line 44
    invoke-static {}, Landroid/app/ActivityManager;->isRunningInTestHarness()Z

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    goto :goto_0

    .line 49
    :cond_1
    invoke-static {}, Ley$$ExternalSyntheticApiModelOutline0;->m()Z

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    :goto_0
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    goto :goto_1

    .line 58
    :pswitch_2
    sget-object v0, Lwpr;->a:Lwpr;

    .line 59
    .line 60
    goto :goto_1

    .line 61
    :pswitch_3
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 62
    .line 63
    .line 64
    move-result-wide v0

    .line 65
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    goto :goto_1

    .line 70
    :pswitch_4
    new-instance v0, Ljava/util/zip/CRC32;

    .line 71
    .line 72
    invoke-direct {v0}, Ljava/util/zip/CRC32;-><init>()V

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :pswitch_5
    new-instance v0, Ljava/util/zip/Adler32;

    .line 77
    .line 78
    invoke-direct {v0}, Ljava/util/zip/Adler32;-><init>()V

    .line 79
    .line 80
    .line 81
    goto :goto_1

    .line 82
    :pswitch_6
    sget-object v0, Lmrd;->c:Lmrd;

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :pswitch_7
    sget-object p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->a:Lomh;

    .line 86
    .line 87
    sget-object v0, Lmrd;->c:Lmrd;

    .line 88
    .line 89
    goto :goto_1

    .line 90
    :pswitch_8
    sget p0, Lsye;->a:I

    .line 91
    .line 92
    const-string p0, "dictation_jni"

    .line 93
    .line 94
    invoke-static {p0, v1}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 95
    .line 96
    .line 97
    move-result p0

    .line 98
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    goto :goto_1

    .line 103
    :pswitch_9
    new-instance v0, Lslq;

    .line 104
    .line 105
    invoke-direct {v0}, Landroid/text/style/CharacterStyle;-><init>()V

    .line 106
    .line 107
    .line 108
    goto :goto_1

    .line 109
    :pswitch_a
    sget-object v0, Lmrd;->c:Lmrd;

    .line 110
    .line 111
    goto :goto_1

    .line 112
    :pswitch_b
    sget-object v0, Lptk;->a:Landroid/graphics/Rect;

    .line 113
    .line 114
    goto :goto_1

    .line 115
    :pswitch_c
    sget-object v0, Lmrd;->c:Lmrd;

    .line 116
    .line 117
    goto :goto_1

    .line 118
    :pswitch_d
    move-object v0, v2

    .line 119
    goto :goto_1

    .line 120
    :pswitch_e
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 121
    .line 122
    goto :goto_1

    .line 123
    :pswitch_f
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 124
    .line 125
    :goto_1
    :pswitch_10
    return-object v0

    .line 126
    nop

    .line 127
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_f
        :pswitch_10
        :pswitch_e
        :pswitch_10
        :pswitch_d
        :pswitch_d
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
