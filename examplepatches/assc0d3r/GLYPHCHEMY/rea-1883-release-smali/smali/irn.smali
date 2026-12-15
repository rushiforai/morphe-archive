.class public final Lirn;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/input/VoiceInputCallbackImeAdapter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lirn;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static final a()Lpfx;
    .locals 5

    .line 1
    invoke-static {}, Lpgm;->c()Lpfx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v1, Lpfx;->a:Lpfx;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lpfx;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_2

    .line 14
    .line 15
    :cond_0
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    sget-object v1, Lpfx;->a:Lpfx;

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lpfx;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_2

    .line 28
    .line 29
    :cond_1
    sget-object v0, Lirn;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lxhd;

    .line 36
    .line 37
    const/16 v1, 0x22

    .line 38
    .line 39
    const-string v2, "VoiceInputCallbackImeAdapter.java"

    .line 40
    .line 41
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/input/VoiceInputCallbackImeAdapter"

    .line 42
    .line 43
    const-string v4, "getInputContext"

    .line 44
    .line 45
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Lxhd;

    .line 50
    .line 51
    const-string v1, "No input context available [SDG]"

    .line 52
    .line 53
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sget-object v0, Lpfx;->a:Lpfx;

    .line 57
    .line 58
    :cond_2
    return-object v0
.end method
