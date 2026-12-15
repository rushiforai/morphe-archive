.class public final Ldkt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile a:Z = false

.field public static b:Z = false


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public static final a()V
    .locals 4

    .line 1
    const-string v0, "ExportedFlags"

    .line 2
    .line 3
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 4
    .line 5
    const/16 v2, 0x23

    .line 6
    .line 7
    if-le v1, v2, :cond_0

    .line 8
    .line 9
    :try_start_0
    const-string v1, "com.android.hardware.input"

    .line 10
    .line 11
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline4;->m(Ljava/lang/String;)Landroid/os/flagging/AconfigPackage;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    const-string v2, "console_mode"

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 19
    .line 20
    .line 21
    const-string v2, "create_virtual_keyboard_api"

    .line 22
    .line 23
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 24
    .line 25
    .line 26
    const-string v2, "cursor_position_api"

    .line 27
    .line 28
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 29
    .line 30
    .line 31
    const-string v2, "enable_contextual_search_desktop_entrypoints"

    .line 32
    .line 33
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 34
    .line 35
    .line 36
    const-string v2, "enable_hid_api_input_reports"

    .line 37
    .line 38
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 39
    .line 40
    .line 41
    const-string v2, "enable_new_25q2_keycodes"

    .line 42
    .line 43
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    sput-boolean v2, Ldkt;->b:Z

    .line 48
    .line 49
    const-string v2, "enable_new_26q2_keycodes"

    .line 50
    .line 51
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 52
    .line 53
    .line 54
    const-string v2, "enable_new_26q3_keycodes"

    .line 55
    .line 56
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 57
    .line 58
    .line 59
    const-string v2, "enable_new_27q2_keycodes"

    .line 60
    .line 61
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 62
    .line 63
    .line 64
    const-string v2, "enable_poem_input_customization"

    .line 65
    .line 66
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 67
    .line 68
    .line 69
    const-string v2, "enable_poem_input_customization_api_v2"

    .line 70
    .line 71
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 72
    .line 73
    .line 74
    const-string v2, "hid_api"

    .line 75
    .line 76
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 77
    .line 78
    .line 79
    const-string v2, "pointer_capture_modes"

    .line 80
    .line 81
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 82
    .line 83
    .line 84
    const-string v2, "request_key_capture_api"

    .line 85
    .line 86
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 87
    .line 88
    .line 89
    const-string v2, "virtual_touchpad_system_api"

    .line 90
    .line 91
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    .line 92
    .line 93
    .line 94
    goto :goto_0

    .line 95
    :catch_0
    move-exception v1

    .line 96
    invoke-virtual {v1}, Ljava/lang/LinkageError;->toString()Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 101
    .line 102
    .line 103
    goto :goto_0

    .line 104
    :catch_1
    move-exception v1

    .line 105
    invoke-virtual {v1}, Ljava/lang/Exception;->toString()Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    invoke-static {v0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 110
    .line 111
    .line 112
    :goto_0
    const/4 v0, 0x1

    .line 113
    sput-boolean v0, Ldkt;->a:Z

    .line 114
    .line 115
    :cond_0
    return-void
.end method
