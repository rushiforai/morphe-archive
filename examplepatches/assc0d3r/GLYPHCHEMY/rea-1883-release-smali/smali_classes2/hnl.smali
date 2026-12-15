.class public final Lhnl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;

.field public static final g:Lomh;

.field public static final h:Lomh;

.field public static final i:Lomh;

.field public static final j:Lomh;

.field public static final k:Lomh;

.field public static final l:Lomh;

.field public static final m:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "ja_candidate_ux_v2_drag_suppression_ms"

    .line 2
    .line 3
    const-wide/16 v1, 0x12c

    .line 4
    .line 5
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lhnl;->a:Lomh;

    .line 10
    .line 11
    const-string v0, "ja_candidate_ux_v2_header_min_candidate_width_mm"

    .line 12
    .line 13
    const-wide/16 v1, 0xa

    .line 14
    .line 15
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Lhnl;->b:Lomh;

    .line 20
    .line 21
    const-string v0, "ja_candidate_ux_v2_header_first_min_candidate_width_mm"

    .line 22
    .line 23
    const-wide/16 v1, 0xf

    .line 24
    .line 25
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Lhnl;->c:Lomh;

    .line 30
    .line 31
    const-string v0, "ja_candidate_ux_v2_header_up_drag_slop_multiplier"

    .line 32
    .line 33
    const-wide/high16 v1, 0x3ff8000000000000L    # 1.5

    .line 34
    .line 35
    invoke-static {v0, v1, v2}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Lhnl;->d:Lomh;

    .line 40
    .line 41
    const-string v0, "ja_candidate_ux_v2_header_down_drag_slop_multiplier"

    .line 42
    .line 43
    invoke-static {v0, v1, v2}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Lhnl;->e:Lomh;

    .line 48
    .line 49
    const-string v0, "ja_candidate_ux_v2_header_candidate_extra_width_mm"

    .line 50
    .line 51
    const-wide/high16 v1, 0x4000000000000000L    # 2.0

    .line 52
    .line 53
    invoke-static {v0, v1, v2}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    sput-object v0, Lhnl;->f:Lomh;

    .line 58
    .line 59
    const-string v0, "enable_onboarding_shift_lock_tooltip"

    .line 60
    .line 61
    const/4 v1, 0x0

    .line 62
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    sput-object v0, Lhnl;->g:Lomh;

    .line 67
    .line 68
    const-string v0, "horizontal_compression_textview_offload"

    .line 69
    .line 70
    const/4 v2, 0x1

    .line 71
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    sput-object v0, Lhnl;->h:Lomh;

    .line 76
    .line 77
    const-string v0, "ja_handwriting_score_temperature"

    .line 78
    .line 79
    const-wide/high16 v2, 0x3ff0000000000000L    # 1.0

    .line 80
    .line 81
    invoke-static {v0, v2, v3}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    sput-object v0, Lhnl;->i:Lomh;

    .line 86
    .line 87
    const-string v0, "ja_surrounding_text_chars_length"

    .line 88
    .line 89
    const-wide/16 v2, 0x0

    .line 90
    .line 91
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    sput-object v0, Lhnl;->j:Lomh;

    .line 96
    .line 97
    const-string v0, "ja_show_composition_mode_switch_indicator"

    .line 98
    .line 99
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    sput-object v0, Lhnl;->k:Lomh;

    .line 104
    .line 105
    const-string v0, "ja_physical_keyboard_stop_bypassing_decoder"

    .line 106
    .line 107
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    sput-object v0, Lhnl;->l:Lomh;

    .line 112
    .line 113
    const-string v0, "ja_enable_smart_emoji_nwp"

    .line 114
    .line 115
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    sput-object v0, Lhnl;->m:Lomh;

    .line 120
    .line 121
    return-void
.end method
