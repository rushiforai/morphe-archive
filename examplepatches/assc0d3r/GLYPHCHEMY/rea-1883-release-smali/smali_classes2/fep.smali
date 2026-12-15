.class public final synthetic Lfep;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 10
    iput p1, p0, Lfep;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lhzu;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfep;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 3

    .line 1
    iget p0, p0, Lfep;->$cid:I

    .line 2
    .line 3
    const-string v0, "HandwritingPromoToast"

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x1

    .line 7
    packed-switch p0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    sget-object p0, Lkqw;->a:Lj$/time/Duration;

    .line 11
    .line 12
    const-string p0, "voice_donation_confirm_banner"

    .line 13
    .line 14
    invoke-static {p0, v1, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_0
    const-string p0, "super_insert_first_time_toast"

    .line 19
    .line 20
    invoke-static {p0, v2, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :pswitch_1
    const-string p0, "jarvis_prompt_notice_banner_tooltip_id"

    .line 25
    .line 26
    invoke-static {p0, v1, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_2
    sget-object p0, Lhvc;->a:Lj$/time/Duration;

    .line 31
    .line 32
    const-string p0, "JARVIS_ACCESS_POINT_TOOLTIP"

    .line 33
    .line 34
    invoke-static {p0, v2, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :pswitch_3
    sget-object p0, Lhup;->a:Lj$/time/Duration;

    .line 39
    .line 40
    const-string p0, "JARVIS_ACCESS_POINT_COOPERATIVE_MODE_TOOLTIP"

    .line 41
    .line 42
    invoke-static {p0, v2, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :pswitch_4
    const-string p0, "SHIFT_LOCK_TOOLTIP_ID"

    .line 47
    .line 48
    invoke-static {p0, v1, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :pswitch_5
    sget-object p0, Lhjr;->a:Lxhg;

    .line 53
    .line 54
    invoke-static {v0, v2, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :pswitch_6
    sget-object p0, Lhjr;->a:Lxhg;

    .line 59
    .line 60
    invoke-static {v0, v2, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :pswitch_7
    sget-object p0, Lhgh;->a:Lxhg;

    .line 65
    .line 66
    const-string p0, "SmartEditPromoBanner"

    .line 67
    .line 68
    invoke-static {p0, v1, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :pswitch_8
    const-string p0, "unsupported_rewrite_type_tooltip"

    .line 73
    .line 74
    invoke-static {p0, v1, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :pswitch_9
    sget p0, Lhfb;->a:I

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :pswitch_a
    sget-object p0, Lgha;->a:Lomh;

    .line 82
    .line 83
    const-string p0, "SUGGESTION_VIEW_EDU_MINI_DIALOG"

    .line 84
    .line 85
    invoke-static {p0, v1, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 86
    .line 87
    .line 88
    goto :goto_0

    .line 89
    :pswitch_b
    const-string p0, "image_paste_failed_toast"

    .line 90
    .line 91
    invoke-static {p0, v1, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 92
    .line 93
    .line 94
    invoke-static {p1}, Lftd;->g(Landroid/view/View;)V

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :pswitch_c
    invoke-static {p1}, Lfni;->al(Landroid/view/View;)V

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :pswitch_d
    sget-object p0, Lfiu;->a:Lxhg;

    .line 103
    .line 104
    const-string p0, "agentic_dictation_session_limit_reminder"

    .line 105
    .line 106
    invoke-static {p0, v1, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 107
    .line 108
    .line 109
    :goto_0
    :pswitch_e
    return-void

    .line 110
    nop

    .line 111
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_e
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_e
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_e
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_e
        :pswitch_e
        :pswitch_0
    .end packed-switch
.end method
