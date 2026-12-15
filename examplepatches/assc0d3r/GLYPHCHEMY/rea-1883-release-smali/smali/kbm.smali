.class public final Lkbm;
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

.field public static final n:Lomh;

.field public static final o:Lomh;

.field public static final p:Lomh;

.field public static final q:Lomh;

.field public static final r:Lomh;

.field public static final s:Lomh;

.field public static final t:Lona;


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    const-string v0, "super_insert_vk"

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
    sput-object v0, Lkbm;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "super_insert_query_timeout_ms"

    .line 11
    .line 12
    const-wide/16 v2, 0xc8

    .line 13
    .line 14
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Lkbm;->b:Lomh;

    .line 19
    .line 20
    const-string v0, "super_insert_clipboard_query_results"

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lkbm;->c:Lomh;

    .line 28
    .line 29
    const-string v0, "super_insert_max_item_per_provider"

    .line 30
    .line 31
    const-wide/16 v3, 0x3

    .line 32
    .line 33
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    sput-object v0, Lkbm;->d:Lomh;

    .line 38
    .line 39
    const-string v0, "super_insert_contacts"

    .line 40
    .line 41
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    sput-object v0, Lkbm;->e:Lomh;

    .line 46
    .line 47
    const-string v0, "super_insert_expression_query_results"

    .line 48
    .line 49
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    sput-object v0, Lkbm;->f:Lomh;

    .line 54
    .line 55
    const-string v0, "super_insert_local_image_results"

    .line 56
    .line 57
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    sput-object v0, Lkbm;->g:Lomh;

    .line 62
    .line 63
    const-string v0, "super_insert_browsing_history_results"

    .line 64
    .line 65
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    sput-object v0, Lkbm;->h:Lomh;

    .line 70
    .line 71
    const-string v0, "super_insert_nesta_results"

    .line 72
    .line 73
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    sput-object v0, Lkbm;->i:Lomh;

    .line 78
    .line 79
    const-string v0, "super_insert_caps_lock"

    .line 80
    .line 81
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    sput-object v0, Lkbm;->j:Lomh;

    .line 86
    .line 87
    const-string v0, "super_insert_enable_dynamic_multi_view"

    .line 88
    .line 89
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    sput-object v0, Lkbm;->k:Lomh;

    .line 94
    .line 95
    const-string v0, "super_insert_zero_state_max_count_browsing_history"

    .line 96
    .line 97
    const-wide/16 v5, 0x1

    .line 98
    .line 99
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    sput-object v0, Lkbm;->l:Lomh;

    .line 104
    .line 105
    const-string v0, "super_insert_search_max_count_browsing_history"

    .line 106
    .line 107
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    sput-object v0, Lkbm;->m:Lomh;

    .line 112
    .line 113
    const-string v0, "super_insert_zero_state_max_count_nesta"

    .line 114
    .line 115
    invoke-static {v0, v5, v6}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    sput-object v0, Lkbm;->n:Lomh;

    .line 120
    .line 121
    const-string v0, "super_insert_search_max_count_nesta"

    .line 122
    .line 123
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    sput-object v0, Lkbm;->o:Lomh;

    .line 128
    .line 129
    const-string v0, "super_insert_enable_nesta_submenu"

    .line 130
    .line 131
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    sput-object v0, Lkbm;->p:Lomh;

    .line 136
    .line 137
    const-string v0, "super_insert_nesta_submenu_max_count"

    .line 138
    .line 139
    const-wide/16 v1, 0x6

    .line 140
    .line 141
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    sput-object v0, Lkbm;->q:Lomh;

    .line 146
    .line 147
    const-string v0, "super_insert_nesta_submenu_min_psi_version"

    .line 148
    .line 149
    const-wide/16 v1, 0x0

    .line 150
    .line 151
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    sput-object v0, Lkbm;->r:Lomh;

    .line 156
    .line 157
    const-string v0, "super_insert_nesta_submenu_min_astrea_version"

    .line 158
    .line 159
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    sput-object v0, Lkbm;->s:Lomh;

    .line 164
    .line 165
    sget-object v0, Labaq;->a:Labaq;

    .line 166
    .line 167
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    const-string v1, "\ud83d\ude00"

    .line 172
    .line 173
    invoke-virtual {v0, v1}, Laawz;->cE(Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    const-string v1, "\ud83d\ude02"

    .line 177
    .line 178
    invoke-virtual {v0, v1}, Laawz;->cE(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    const-string v1, "\ud83e\udd23"

    .line 182
    .line 183
    invoke-virtual {v0, v1}, Laawz;->cE(Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    const-string v1, "\ud83d\ude4f"

    .line 187
    .line 188
    invoke-virtual {v0, v1}, Laawz;->cE(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    const-string v1, "\ud83d\udc4d"

    .line 192
    .line 193
    invoke-virtual {v0, v1}, Laawz;->cE(Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    const-string v1, "\ud83d\udd25"

    .line 197
    .line 198
    invoke-virtual {v0, v1}, Laawz;->cE(Ljava/lang/String;)V

    .line 199
    .line 200
    .line 201
    const-string v1, "\ud83d\ude01"

    .line 202
    .line 203
    invoke-virtual {v0, v1}, Laawz;->cE(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    const-string v1, "\ud83d\udc4f"

    .line 207
    .line 208
    invoke-virtual {v0, v1}, Laawz;->cE(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    const-string v1, "\u2795"

    .line 212
    .line 213
    invoke-virtual {v0, v1}, Laawz;->cE(Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 217
    .line 218
    .line 219
    move-result-object v0

    .line 220
    check-cast v0, Labaq;

    .line 221
    .line 222
    const-string v1, "super_insert_expression_emoji_suggestion_default_list"

    .line 223
    .line 224
    invoke-static {v1, v0}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    sput-object v0, Lkbm;->t:Lona;

    .line 229
    .line 230
    return-void
.end method
