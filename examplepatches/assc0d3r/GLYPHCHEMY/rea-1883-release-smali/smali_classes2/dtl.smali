.class public final Ldtl;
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
    const-string v1, "com.android.window.flags"

    .line 10
    .line 11
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline4;->m(Ljava/lang/String;)Landroid/os/flagging/AconfigPackage;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    const-string v2, "can_control_touch_mode_api"

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 19
    .line 20
    .line 21
    const-string v2, "app_compat_properties_api"

    .line 22
    .line 23
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 24
    .line 25
    .line 26
    const-string v2, "density_390_api"

    .line 27
    .line 28
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 29
    .line 30
    .line 31
    const-string v2, "vdm_force_app_universal_resizable_api"

    .line 32
    .line 33
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 34
    .line 35
    .line 36
    const-string v2, "enable_desktop_windowing_app_to_web_education"

    .line 37
    .line 38
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 39
    .line 40
    .line 41
    const-string v2, "enable_fullscreen_in_new_task_preference"

    .line 42
    .line 43
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 44
    .line 45
    .line 46
    const-string v2, "enable_require_movable_task_api"

    .line 47
    .line 48
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 49
    .line 50
    .line 51
    const-string v2, "enable_window_repositioning_api"

    .line 52
    .line 53
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 54
    .line 55
    .line 56
    const-string v2, "exclude_caption_insets_opt_out_api"

    .line 57
    .line 58
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 59
    .line 60
    .line 61
    const-string v2, "runtime_density_resolution_for_window_layout"

    .line 62
    .line 63
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 64
    .line 65
    .line 66
    const-string v2, "bal_additional_start_modes"

    .line 67
    .line 68
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    sput-boolean v2, Ldtl;->b:Z

    .line 73
    .line 74
    const-string v2, "bal_send_intent_with_options"

    .line 75
    .line 76
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 77
    .line 78
    .line 79
    const-string v2, "bal_strict_mode_ro"

    .line 80
    .line 81
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 82
    .line 83
    .line 84
    const-string v2, "multi_crop"

    .line 85
    .line 86
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 87
    .line 88
    .line 89
    const-string v2, "predictive_back_priority_system_navigation_observer"

    .line 90
    .line 91
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 92
    .line 93
    .line 94
    const-string v2, "predictive_back_swipe_edge_none_api"

    .line 95
    .line 96
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 97
    .line 98
    .line 99
    const-string v2, "predictive_back_timestamp_api"

    .line 100
    .line 101
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 102
    .line 103
    .line 104
    const-string v2, "support_custom_dim_color"

    .line 105
    .line 106
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 107
    .line 108
    .line 109
    const-string v2, "always_update_wallpaper_permission"

    .line 110
    .line 111
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 112
    .line 113
    .line 114
    const-string v2, "enable_interactive_picture_in_picture"

    .line 115
    .line 116
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 117
    .line 118
    .line 119
    const-string v2, "add_window_infos_reported_listener_api"

    .line 120
    .line 121
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 122
    .line 123
    .line 124
    const-string v2, "extended_jank_api"

    .line 125
    .line 126
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 127
    .line 128
    .line 129
    const-string v2, "jank_api"

    .line 130
    .line 131
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 132
    .line 133
    .line 134
    const-string v2, "mirror_surface_api"

    .line 135
    .line 136
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 137
    .line 138
    .line 139
    const-string v2, "screen_recording_callbacks"

    .line 140
    .line 141
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 142
    .line 143
    .line 144
    const-string v2, "scvh_private_display_support"

    .line 145
    .line 146
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 147
    .line 148
    .line 149
    const-string v2, "scvh_set_focusable_api"

    .line 150
    .line 151
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 152
    .line 153
    .line 154
    const-string v2, "sdk_desired_present_time"

    .line 155
    .line 156
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 157
    .line 158
    .line 159
    const-string v2, "trusted_presentation_strict_occlusion"

    .line 160
    .line 161
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 162
    .line 163
    .line 164
    const-string v2, "verified_transparent_region_for_tpl"

    .line 165
    .line 166
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 167
    .line 168
    .line 169
    const-string v2, "deprecate_make_task_launch_behind"

    .line 170
    .line 171
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 172
    .line 173
    .line 174
    const-string v2, "deprecate_window_opt_out_edge_to_edge_enforcement"

    .line 175
    .line 176
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 177
    .line 178
    .line 179
    const-string v2, "enforce_edge_to_edge"

    .line 180
    .line 181
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 182
    .line 183
    .line 184
    const-string v2, "enforce_strict_uri_verification_for_drag"

    .line 185
    .line 186
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 187
    .line 188
    .line 189
    const-string v2, "insets_animation_lifecycle_listener"

    .line 190
    .line 191
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 192
    .line 193
    .line 194
    const-string v2, "predictive_back_system_override_callback"

    .line 195
    .line 196
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 197
    .line 198
    .line 199
    const-string v2, "remote_transit_player"

    .line 200
    .line 201
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 202
    .line 203
    .line 204
    const-string v2, "activity_start_interceptor_speedbumps"

    .line 205
    .line 206
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 207
    .line 208
    .line 209
    const-string v2, "activity_token_for_remote_transition"

    .line 210
    .line 211
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 212
    .line 213
    .line 214
    const-string v2, "cover_display_opt_in"

    .line 215
    .line 216
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 217
    .line 218
    .line 219
    const-string v2, "deprecate_activity_embedding_permission"

    .line 220
    .line 221
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 222
    .line 223
    .line 224
    const-string v2, "engagement_control_api"

    .line 225
    .line 226
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 227
    .line 228
    .line 229
    const-string v2, "get_running_tasks_for_display"

    .line 230
    .line 231
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 232
    .line 233
    .line 234
    const-string v2, "manage_displays_role_permission"

    .line 235
    .line 236
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 237
    .line 238
    .line 239
    const-string v2, "start_next_matching_activity_as_caller"

    .line 240
    .line 241
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 242
    .line 243
    .line 244
    const-string v2, "strict_mode_task_trampoline"

    .line 245
    .line 246
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 247
    .line 248
    .line 249
    const-string v2, "task_min_dimensions_api"

    .line 250
    .line 251
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 252
    .line 253
    .line 254
    const-string v2, "touch_pass_through_opt_in"

    .line 255
    .line 256
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 257
    .line 258
    .line 259
    const-string v2, "untrusted_embedding_any_app_permission"

    .line 260
    .line 261
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 262
    .line 263
    .line 264
    const-string v2, "virtual_gamepad_developer_opt_out"

    .line 265
    .line 266
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z

    .line 267
    .line 268
    .line 269
    const-string v2, "wellbeing_confirm_with_speedbump_intent"

    .line 270
    .line 271
    invoke-static {v1, v2, v3}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/os/flagging/AconfigPackage;Ljava/lang/String;Z)Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    .line 272
    .line 273
    .line 274
    goto :goto_0

    .line 275
    :catch_0
    move-exception v1

    .line 276
    invoke-virtual {v1}, Ljava/lang/LinkageError;->toString()Ljava/lang/String;

    .line 277
    .line 278
    .line 279
    move-result-object v1

    .line 280
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 281
    .line 282
    .line 283
    goto :goto_0

    .line 284
    :catch_1
    move-exception v1

    .line 285
    invoke-virtual {v1}, Ljava/lang/Exception;->toString()Ljava/lang/String;

    .line 286
    .line 287
    .line 288
    move-result-object v1

    .line 289
    invoke-static {v0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 290
    .line 291
    .line 292
    :goto_0
    const/4 v0, 0x1

    .line 293
    sput-boolean v0, Ldtl;->a:Z

    .line 294
    .line 295
    :cond_0
    return-void
.end method
