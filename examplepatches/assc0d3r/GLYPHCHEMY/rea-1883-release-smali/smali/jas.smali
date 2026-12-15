.class public final Ljas;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final A:Lomh;

.field public static final B:Lomh;

.field public static final C:Lomh;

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

.field public static final n:Lomh;

.field public static final o:Lomh;

.field public static final p:Lomh;

.field public static final q:Lomh;

.field public static final r:Lomh;

.field public static final s:Lomh;

.field public static final t:Lomh;

.field public static final u:Lomh;

.field public static final v:Lomh;

.field public static final w:Lomh;

.field public static final x:Lomh;

.field public static final y:Lomh;

.field public static final z:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 9

    .line 1
    const-string v0, "enable_animated_emoji_content_suggestions"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Ljas;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "content_suggestion_app_whitelist"

    .line 11
    .line 12
    const-string v2, "-com.facebook.katana,-com.facebook.pages.app"

    .line 13
    .line 14
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Ljas;->b:Lomh;

    .line 19
    .line 20
    const-string v0, "mandatory_emoji_kitchen_mix_loading_duration_ms"

    .line 21
    .line 22
    const-wide/16 v2, 0x1f4

    .line 23
    .line 24
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sput-object v0, Ljas;->c:Lomh;

    .line 29
    .line 30
    const-string v0, "display_loading_status_for_emoji_kitchen_search_result_delay"

    .line 31
    .line 32
    const-wide/16 v2, 0x0

    .line 33
    .line 34
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    sput-object v0, Ljas;->d:Lomh;

    .line 39
    .line 40
    const-string v0, "display_loading_status_for_emoji_kitchen_picker_delay"

    .line 41
    .line 42
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    sput-object v0, Ljas;->e:Lomh;

    .line 47
    .line 48
    const-string v0, "max_num_rendered_content_suggestions"

    .line 49
    .line 50
    const-wide/16 v4, 0x8

    .line 51
    .line 52
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    sput-object v0, Ljas;->f:Lomh;

    .line 57
    .line 58
    const-string v0, "max_num_fetched_primary_content_suggestions"

    .line 59
    .line 60
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    sput-object v0, Ljas;->g:Lomh;

    .line 65
    .line 66
    const-string v0, "emoji_kitchen_search_enabled_data_sources_in_order"

    .line 67
    .line 68
    const-string v4, "1,3,2"

    .line 69
    .line 70
    invoke-static {v0, v4}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    sput-object v0, Ljas;->h:Lomh;

    .line 75
    .line 76
    const-string v0, "max_keyword_count_from_concept_prediction_for_emoji_kitchen_search"

    .line 77
    .line 78
    const-wide/16 v4, 0x2

    .line 79
    .line 80
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    sput-object v0, Ljas;->i:Lomh;

    .line 85
    .line 86
    const-string v0, "max_keyword_count_from_emoji_search_for_emoji_kitchen_search"

    .line 87
    .line 88
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    sput-object v0, Ljas;->j:Lomh;

    .line 93
    .line 94
    const-string v0, "max_total_keyword_count_for_emoji_kitchen_search"

    .line 95
    .line 96
    const-wide/16 v4, 0xf

    .line 97
    .line 98
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    sput-object v0, Ljas;->k:Lomh;

    .line 103
    .line 104
    const-string v0, "emoji_kitchen_search_result_ordering_strategy"

    .line 105
    .line 106
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    sput-object v0, Ljas;->l:Lomh;

    .line 111
    .line 112
    const-string v0, "max_keyword_count_from_mixed_emojis_for_emoji_kitchen_search"

    .line 113
    .line 114
    const-wide/16 v4, 0x5

    .line 115
    .line 116
    invoke-static {v0, v4, v5}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    sput-object v0, Ljas;->m:Lomh;

    .line 121
    .line 122
    const-string v0, "emoji_kitchen_sticker_share_confirmation_app_restriction"

    .line 123
    .line 124
    const-string v4, "-"

    .line 125
    .line 126
    invoke-static {v0, v4}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    sput-object v0, Ljas;->n:Lomh;

    .line 131
    .line 132
    const-string v0, "enable_play_emoji_kitchen_mix_animation"

    .line 133
    .line 134
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    sput-object v0, Ljas;->o:Lomh;

    .line 139
    .line 140
    const-string v0, "enable_transition_between_emoji_and_emoji_kitchen_browse"

    .line 141
    .line 142
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    sput-object v0, Ljas;->p:Lomh;

    .line 147
    .line 148
    const-string v0, "enable_transition_between_emoji_and_emoji_kitchen_browse_in_tablet"

    .line 149
    .line 150
    const/4 v5, 0x1

    .line 151
    invoke-static {v0, v5}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    sput-object v0, Ljas;->q:Lomh;

    .line 156
    .line 157
    const-string v0, "supported_languages_for_emoji_kitchen_server_search_engine"

    .line 158
    .line 159
    invoke-static {v0, v4}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    sput-object v0, Ljas;->r:Lomh;

    .line 164
    .line 165
    const-string v0, "enable_fallback_for_emoji_kitchen_search_server_error"

    .line 166
    .line 167
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    sput-object v0, Ljas;->s:Lomh;

    .line 172
    .line 173
    const-string v0, "enable_fallback_for_emoji_kitchen_gemma_search_engine_error"

    .line 174
    .line 175
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    sput-object v0, Ljas;->t:Lomh;

    .line 180
    .line 181
    const-string v0, "is_emoji_kitchen_search_result_ranking_required"

    .line 182
    .line 183
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 184
    .line 185
    .line 186
    move-result-object v0

    .line 187
    sput-object v0, Ljas;->u:Lomh;

    .line 188
    .line 189
    const-string v0, "emoji_kitchen_gemma_search_embedding_timeout_millis"

    .line 190
    .line 191
    const-wide/16 v5, 0x3e8

    .line 192
    .line 193
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    sput-object v0, Ljas;->v:Lomh;

    .line 198
    .line 199
    const-string v0, "emoji_kitchen_gemma_search_max_num_results_from_index"

    .line 200
    .line 201
    const-wide/16 v7, 0x3c

    .line 202
    .line 203
    invoke-static {v0, v7, v8}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    sput-object v0, Ljas;->w:Lomh;

    .line 208
    .line 209
    const-string v0, "emoji_kitchen_gemma_score_threshold_for_search"

    .line 210
    .line 211
    const-wide v7, -0x402cccccc0000000L    # -0.30000001192092896

    .line 212
    .line 213
    .line 214
    .line 215
    .line 216
    invoke-static {v0, v7, v8}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 217
    .line 218
    .line 219
    move-result-object v0

    .line 220
    sput-object v0, Ljas;->x:Lomh;

    .line 221
    .line 222
    const-string v0, "emoji_kitchen_gemma_score_threshold_for_proactive"

    .line 223
    .line 224
    const-wide v7, -0x40247ae140000000L    # -0.4300000071525574

    .line 225
    .line 226
    .line 227
    .line 228
    .line 229
    invoke-static {v0, v7, v8}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    sput-object v0, Ljas;->y:Lomh;

    .line 234
    .line 235
    const-string v0, "supported_languages_for_emoji_kitchen_gemma_search_engine_for_search"

    .line 236
    .line 237
    invoke-static {v0, v4}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 238
    .line 239
    .line 240
    move-result-object v0

    .line 241
    sput-object v0, Ljas;->z:Lomh;

    .line 242
    .line 243
    const-string v0, "supported_languages_for_emoji_kitchen_gemma_search_engine_for_contextual"

    .line 244
    .line 245
    invoke-static {v0, v4}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    sput-object v0, Ljas;->A:Lomh;

    .line 250
    .line 251
    const-string v0, "emoji_kitchen_gemma_search_max_num_results_per_crowding_attribute"

    .line 252
    .line 253
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    sput-object v0, Ljas;->B:Lomh;

    .line 258
    .line 259
    const-string v0, "emoji_kitchen_gemma_search_for_contextual_ek_timeout_millis"

    .line 260
    .line 261
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 262
    .line 263
    .line 264
    move-result-object v0

    .line 265
    sput-object v0, Ljas;->C:Lomh;

    .line 266
    .line 267
    return-void
.end method

.method public static a()Lj$/time/Duration;
    .locals 2

    .line 1
    sget-object v0, Ljas;->e:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    return-object v0
.end method

.method public static b()Lj$/time/Duration;
    .locals 2

    .line 1
    sget-object v0, Ljas;->d:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    return-object v0
.end method
