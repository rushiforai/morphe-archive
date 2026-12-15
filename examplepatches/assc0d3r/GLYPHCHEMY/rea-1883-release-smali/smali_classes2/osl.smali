.class public final Losl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lomh;

.field static final b:Lomh;

.field static final c:Lomh;

.field static final d:Lomh;

.field public static final e:Lomh;

.field static final f:Lomh;

.field static final g:Lomh;

.field static final h:Lomh;

.field public static final i:Lomh;

.field public static final j:Lomh;

.field public static final k:Lona;

.field public static final l:Lomh;

.field public static final m:Lomh;

.field public static final n:Lomh;

.field static final o:Lomh;

.field static final p:Lomh;

.field public static final q:Lomh;

.field public static final r:Lomh;

.field public static final s:Lomh;

.field public static final t:Lomh;

.field public static final u:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    const-string v0, "writing_helper_server_target"

    .line 2
    .line 3
    const-string v1, "staging-gboard-imagen-pa.sandbox.googleapis.com"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Losl;->a:Lomh;

    .line 10
    .line 11
    const-string v0, "writing_helper_model_version"

    .line 12
    .line 13
    const-string v1, "202406101250_prod_sd_config"

    .line 14
    .line 15
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Losl;->b:Lomh;

    .line 20
    .line 21
    const-string v0, "writing_helper_voice_input_model_version"

    .line 22
    .line 23
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Losl;->c:Lomh;

    .line 28
    .line 29
    const-string v0, "writing_helper_text_stylization_model_version"

    .line 30
    .line 31
    const-string v1, "composer_stylization_base"

    .line 32
    .line 33
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    sput-object v0, Losl;->d:Lomh;

    .line 38
    .line 39
    const-string v0, "writing_helper_use_restricted_api_grpc"

    .line 40
    .line 41
    const/4 v1, 0x0

    .line 42
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    sput-object v0, Losl;->e:Lomh;

    .line 47
    .line 48
    const-string v0, "writing_tools_request_timeout_seconds"

    .line 49
    .line 50
    const-wide/16 v2, 0xa

    .line 51
    .line 52
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    sput-object v0, Losl;->f:Lomh;

    .line 57
    .line 58
    const-string v0, "writing_tools_prompt_request_timeout_seconds"

    .line 59
    .line 60
    const-wide/16 v2, 0x14

    .line 61
    .line 62
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    sput-object v0, Losl;->g:Lomh;

    .line 67
    .line 68
    const-string v0, "writing_tools_enable_prompt_role"

    .line 69
    .line 70
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    sput-object v0, Losl;->h:Lomh;

    .line 75
    .line 76
    const-string v0, "writing_tools_v1p5_prompt_template_version"

    .line 77
    .line 78
    const-string v2, ""

    .line 79
    .line 80
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    sput-object v0, Losl;->i:Lomh;

    .line 85
    .line 86
    const-string v0, "writing_tools_enable_hybrid_streaming"

    .line 87
    .line 88
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    sput-object v0, Losl;->j:Lomh;

    .line 93
    .line 94
    const-string v0, "writing_tools_pi_override_enabled_features"

    .line 95
    .line 96
    sget-object v2, Labao;->a:Labao;

    .line 97
    .line 98
    invoke-static {v0, v2}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    sput-object v0, Losl;->k:Lona;

    .line 103
    .line 104
    const-string v0, "writing_tools_pi_model_id_override"

    .line 105
    .line 106
    const-string v2, "config/wtv2"

    .line 107
    .line 108
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    sput-object v0, Losl;->l:Lomh;

    .line 113
    .line 114
    const-string v0, "writing_tools_pi_aicore_feature_id_override"

    .line 115
    .line 116
    const-wide/16 v2, 0x2bf

    .line 117
    .line 118
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    sput-object v0, Losl;->m:Lomh;

    .line 123
    .line 124
    const-string v0, "writing_tools_pi_stylization_candidate_count"

    .line 125
    .line 126
    const-wide/16 v2, 0x3

    .line 127
    .line 128
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    sput-object v0, Losl;->n:Lomh;

    .line 133
    .line 134
    const-string v0, "writing_tools_pi_rewrite_thinking_budget"

    .line 135
    .line 136
    const-wide/16 v2, 0x0

    .line 137
    .line 138
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    sput-object v0, Losl;->o:Lomh;

    .line 143
    .line 144
    const-string v0, "writing_tools_pi_proofread_thinking_budget"

    .line 145
    .line 146
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    sput-object v0, Losl;->p:Lomh;

    .line 151
    .line 152
    const-string v0, "writing_tools_aicore_pi_ttl"

    .line 153
    .line 154
    const-wide/16 v4, -0x1

    .line 155
    .line 156
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    sput-object v0, Losl;->q:Lomh;

    .line 161
    .line 162
    const-string v0, "ai_core_auto_unbind_timeout_seconds"

    .line 163
    .line 164
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    sput-object v0, Losl;->r:Lomh;

    .line 169
    .line 170
    const-string v0, "enable_conv_data_on_predefined_styles"

    .line 171
    .line 172
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    sput-object v0, Losl;->s:Lomh;

    .line 177
    .line 178
    const-string v0, "writing_tools_pi_enable_safety_toast"

    .line 179
    .line 180
    invoke-static {v0, v1}, Lomk;->m(Ljava/lang/String;Z)Lomh;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    sput-object v0, Losl;->t:Lomh;

    .line 185
    .line 186
    const-string v0, "writing_tools_v2_enable_response_toast"

    .line 187
    .line 188
    invoke-static {v0, v1}, Lomk;->m(Ljava/lang/String;Z)Lomh;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    sput-object v0, Losl;->u:Lomh;

    .line 193
    .line 194
    return-void
.end method

.method public static a(Lovu;)I
    .locals 4

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Lovu;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const-wide/16 v0, 0x0

    .line 8
    .line 9
    packed-switch p0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    move-wide v2, v0

    .line 13
    goto :goto_0

    .line 14
    :pswitch_0
    sget-object p0, Losl;->o:Lomh;

    .line 15
    .line 16
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Ljava/lang/Long;

    .line 21
    .line 22
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 23
    .line 24
    .line 25
    move-result-wide v2

    .line 26
    goto :goto_0

    .line 27
    :pswitch_1
    sget-object p0, Losl;->p:Lomh;

    .line 28
    .line 29
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Ljava/lang/Long;

    .line 34
    .line 35
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 36
    .line 37
    .line 38
    move-result-wide v2

    .line 39
    :goto_0
    cmp-long p0, v2, v0

    .line 40
    .line 41
    if-lez p0, :cond_0

    .line 42
    .line 43
    const-wide/32 v0, 0xffff

    .line 44
    .line 45
    .line 46
    invoke-static {v2, v3, v0, v1}, Ljava/lang/Math;->min(JJ)J

    .line 47
    .line 48
    .line 49
    move-result-wide v0

    .line 50
    long-to-int p0, v0

    .line 51
    goto :goto_1

    .line 52
    :cond_0
    const/4 p0, 0x0

    .line 53
    :goto_1
    return p0

    .line 54
    nop

    .line 55
    :pswitch_data_0
    .packed-switch 0x4
        :pswitch_1
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method public static b(Landroid/content/Context;I)Z
    .locals 3

    .line 1
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const v1, 0x7f140ab7

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    invoke-virtual {v0, v1, v2}, Lcgm;->x(IZ)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_5

    .line 14
    .line 15
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    const v0, 0x7f140abb

    .line 20
    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-virtual {p0, v0, v1}, Lcgm;->p(ILjava/util/Set;)Ljava/util/Set;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    if-eqz p0, :cond_6

    .line 28
    .line 29
    const/4 v0, 0x3

    .line 30
    if-eq p1, v0, :cond_3

    .line 31
    .line 32
    const/4 v0, 0x4

    .line 33
    if-eq p1, v0, :cond_2

    .line 34
    .line 35
    const/4 v0, 0x5

    .line 36
    if-eq p1, v0, :cond_1

    .line 37
    .line 38
    const/4 v0, 0x6

    .line 39
    if-eq p1, v0, :cond_0

    .line 40
    .line 41
    const-string v0, "PREDEFINED_STYLES"

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    const-string v0, "SMART_REPLY_P13N"

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_1
    const-string v0, "SMART_REPLY"

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_2
    const-string v0, "OPEN_PROMPT_P13N"

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_3
    const-string v0, "OPEN_PROMPT"

    .line 54
    .line 55
    :goto_0
    invoke-interface {p0, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-nez v0, :cond_4

    .line 60
    .line 61
    invoke-static {p1}, La;->an(I)I

    .line 62
    .line 63
    .line 64
    move-result p1

    .line 65
    invoke-static {p1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    invoke-interface {p0, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    move-result p0

    .line 73
    if-eqz p0, :cond_6

    .line 74
    .line 75
    :cond_4
    const/4 v2, 0x1

    .line 76
    goto :goto_1

    .line 77
    :cond_5
    sget-object p0, Losl;->k:Lona;

    .line 78
    .line 79
    invoke-virtual {p0}, Lona;->l()Laayi;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    check-cast p0, Labao;

    .line 84
    .line 85
    iget-object p0, p0, Labao;->b:Laaxl;

    .line 86
    .line 87
    invoke-static {p1}, La;->an(I)I

    .line 88
    .line 89
    .line 90
    move-result p1

    .line 91
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    invoke-interface {p0, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v2

    .line 99
    :cond_6
    :goto_1
    return v2
.end method
