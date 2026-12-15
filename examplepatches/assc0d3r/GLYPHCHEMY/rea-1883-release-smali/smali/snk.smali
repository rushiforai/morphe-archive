.class public final Lsnk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final A:Lomh;

.field public static final B:Lomh;

.field public static final C:Lomh;

.field public static final D:Lomh;

.field public static final E:Lomh;

.field public static final F:Lomh;

.field public static final G:Lomh;

.field public static final H:Lomh;

.field public static final I:Lomh;

.field public static final J:Lomh;

.field public static final K:Lomh;

.field public static final L:Lomh;

.field public static final M:Lomh;

.field public static final N:Lomh;

.field public static final O:Lomh;

.field public static final P:Lomh;

.field public static final Q:Lomh;

.field public static final R:Lomh;

.field public static final S:Lomh;

.field public static final T:Lomh;

.field public static final U:Lomh;

.field public static final V:Lomh;

.field public static final W:Lomh;

.field public static final X:Lomh;

.field public static final Y:Lomh;

.field public static final Z:Lomh;

.field public static final a:Lomh;

.field public static final aa:Lomh;

.field public static final ab:Lomh;

.field public static final ac:Lomh;

.field public static final ad:Lomh;

.field public static final ae:Lomh;

.field public static final af:Lomh;

.field public static final ag:Lomh;

.field public static final ah:Lomh;

.field public static final ai:Lomh;

.field public static final aj:Lomh;

.field public static final ak:Lomh;

.field public static final al:Lomh;

.field public static final am:Lomh;

.field public static final b:Lomh;

.field public static final c:Lona;

.field public static final d:Lona;

.field public static final e:Lomh;

.field public static final f:Lona;

.field public static final g:Lomh;

.field public static final h:Lomh;

.field public static final i:Lomh;

.field public static final j:Lomh;

.field public static final k:Lomh;

.field public static final l:Lomh;

.field public static final m:Lomh;

.field public static final n:Lona;

.field public static final o:Lomh;

.field public static final p:Lona;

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
    .locals 5

    .line 1
    const-string v0, "asr_provider"

    .line 2
    .line 3
    const-wide/16 v1, 0x6

    .line 4
    .line 5
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lsnk;->a:Lomh;

    .line 10
    .line 11
    const-string v0, "sbg_min_version_code"

    .line 12
    .line 13
    const-wide/32 v1, 0xc8bd640

    .line 14
    .line 15
    .line 16
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sput-object v0, Lsnk;->b:Lomh;

    .line 21
    .line 22
    const-string v0, "language_pack_download_debounce_interval"

    .line 23
    .line 24
    sget-object v1, Labai;->a:Laawq;

    .line 25
    .line 26
    invoke-static {v0, v1}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    sput-object v0, Lsnk;->c:Lona;

    .line 31
    .line 32
    const-string v0, "language_pack_update_debounce_interval"

    .line 33
    .line 34
    sget-object v1, Labai;->a:Laawq;

    .line 35
    .line 36
    invoke-static {v0, v1}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    sput-object v0, Lsnk;->d:Lona;

    .line 41
    .line 42
    const-string v0, "allow_language_pack_downloads_on_metered_connections"

    .line 43
    .line 44
    const/4 v1, 0x0

    .line 45
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    sput-object v0, Lsnk;->e:Lomh;

    .line 50
    .line 51
    const-string v0, "on_device_biasing_config"

    .line 52
    .line 53
    sget-object v2, Labid;->a:Labid;

    .line 54
    .line 55
    invoke-static {v0, v2}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    sput-object v0, Lsnk;->f:Lona;

    .line 60
    .line 61
    const-string v0, "log_dictated_text_to_logcat_for_debugging"

    .line 62
    .line 63
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    sput-object v0, Lsnk;->g:Lomh;

    .line 68
    .line 69
    const-string v0, "enable_punctuation_spacing_normalization"

    .line 70
    .line 71
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    sput-object v0, Lsnk;->h:Lomh;

    .line 76
    .line 77
    sget-object v0, Lvjw;->a:Lvjw;

    .line 78
    .line 79
    iget v0, v0, Lvjw;->e:I

    .line 80
    .line 81
    const-string v2, "asr_enhancement_policy"

    .line 82
    .line 83
    int-to-long v3, v0

    .line 84
    invoke-static {v2, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    sput-object v0, Lsnk;->i:Lomh;

    .line 89
    .line 90
    const-string v0, "enable_smart_edit_apply_for_smart_dictation"

    .line 91
    .line 92
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    sput-object v0, Lsnk;->j:Lomh;

    .line 97
    .line 98
    const-string v0, "enable_dictation_feature_split_install"

    .line 99
    .line 100
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    sput-object v0, Lsnk;->k:Lomh;

    .line 105
    .line 106
    const-string v0, "reuse_existing_asr_session"

    .line 107
    .line 108
    const/4 v2, 0x1

    .line 109
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    sput-object v0, Lsnk;->l:Lomh;

    .line 114
    .line 115
    const-string v0, "reuse_existing_empty_asr_session"

    .line 116
    .line 117
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    sput-object v0, Lsnk;->m:Lomh;

    .line 122
    .line 123
    const-string v0, "command_biasing_emergency_fix_config"

    .line 124
    .line 125
    sget-object v3, Llab;->a:Llab;

    .line 126
    .line 127
    invoke-static {v0, v3}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    sput-object v0, Lsnk;->n:Lona;

    .line 132
    .line 133
    const-string v0, "show_default_explanation_for_auto_switch_language"

    .line 134
    .line 135
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    sput-object v0, Lsnk;->o:Lomh;

    .line 140
    .line 141
    sget-object v0, Labaq;->a:Labaq;

    .line 142
    .line 143
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    const-string v3, "ja"

    .line 148
    .line 149
    invoke-virtual {v0, v3}, Laawz;->cE(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    check-cast v0, Labaq;

    .line 157
    .line 158
    const-string v3, "disable_speech_enhancement_languages"

    .line 159
    .line 160
    invoke-static {v3, v0}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    sput-object v0, Lsnk;->p:Lona;

    .line 165
    .line 166
    const-string v0, "enable_speech_enhancement_for_multilang_users"

    .line 167
    .line 168
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    sput-object v0, Lsnk;->q:Lomh;

    .line 173
    .line 174
    const-string v0, "enable_smart_dictation_speech_enhancement_setting"

    .line 175
    .line 176
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    sput-object v0, Lsnk;->r:Lomh;

    .line 181
    .line 182
    const-string v0, "smart_dictation_speech_enhancement_setting_default_value"

    .line 183
    .line 184
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    sput-object v0, Lsnk;->s:Lomh;

    .line 189
    .line 190
    const-string v0, "enable_speech_enhancement_nam_cache_file"

    .line 191
    .line 192
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    sput-object v0, Lsnk;->t:Lomh;

    .line 197
    .line 198
    const-string v0, "speech_enhancement_min_srsg_version_code"

    .line 199
    .line 200
    const-wide/32 v3, 0xc8d2409

    .line 201
    .line 202
    .line 203
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    sput-object v0, Lsnk;->u:Lomh;

    .line 208
    .line 209
    const-string v0, "speech_enhancement_min_aicore_version_code"

    .line 210
    .line 211
    const-wide/32 v3, 0x485c6

    .line 212
    .line 213
    .line 214
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    sput-object v0, Lsnk;->v:Lomh;

    .line 219
    .line 220
    const-string v0, "enable_writing_tools_commands_biasing_en"

    .line 221
    .line 222
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    sput-object v0, Lsnk;->w:Lomh;

    .line 227
    .line 228
    const-string v0, "enable_writing_tools_commands_biasing_de"

    .line 229
    .line 230
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 231
    .line 232
    .line 233
    move-result-object v0

    .line 234
    sput-object v0, Lsnk;->x:Lomh;

    .line 235
    .line 236
    const-string v0, "enable_writing_tools_commands_biasing_es"

    .line 237
    .line 238
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 239
    .line 240
    .line 241
    move-result-object v0

    .line 242
    sput-object v0, Lsnk;->y:Lomh;

    .line 243
    .line 244
    const-string v0, "enable_writing_tools_commands_biasing_fr"

    .line 245
    .line 246
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    sput-object v0, Lsnk;->z:Lomh;

    .line 251
    .line 252
    const-string v0, "enable_writing_tools_commands_biasing_it"

    .line 253
    .line 254
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 255
    .line 256
    .line 257
    move-result-object v0

    .line 258
    sput-object v0, Lsnk;->A:Lomh;

    .line 259
    .line 260
    const-string v0, "enable_internal_speech_enhancement_indicator"

    .line 261
    .line 262
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 263
    .line 264
    .line 265
    move-result-object v0

    .line 266
    sput-object v0, Lsnk;->B:Lomh;

    .line 267
    .line 268
    const-string v0, "internal_speech_enhancement_indicator_text"

    .line 269
    .line 270
    const-string v3, "TF"

    .line 271
    .line 272
    invoke-static {v0, v3}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 273
    .line 274
    .line 275
    move-result-object v0

    .line 276
    sput-object v0, Lsnk;->C:Lomh;

    .line 277
    .line 278
    const-string v0, "smart_dictation_max_biasing_context_size"

    .line 279
    .line 280
    const-wide/16 v3, 0xc8

    .line 281
    .line 282
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 283
    .line 284
    .line 285
    move-result-object v0

    .line 286
    sput-object v0, Lsnk;->D:Lomh;

    .line 287
    .line 288
    const-string v0, "speech_enhancement_max_contact_biasing_size"

    .line 289
    .line 290
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    sput-object v0, Lsnk;->E:Lomh;

    .line 295
    .line 296
    const-string v0, "speech_enhancement_max_generic_phrases_size"

    .line 297
    .line 298
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 299
    .line 300
    .line 301
    move-result-object v0

    .line 302
    sput-object v0, Lsnk;->F:Lomh;

    .line 303
    .line 304
    const-string v0, "hide_auto_punctuation_setting_for_speech_enhancement"

    .line 305
    .line 306
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 307
    .line 308
    .line 309
    move-result-object v0

    .line 310
    sput-object v0, Lsnk;->G:Lomh;

    .line 311
    .line 312
    const-string v0, "sd_recognizer_hallucination_detection_phrases"

    .line 313
    .line 314
    const-string v3, "ok google;pictures"

    .line 315
    .line 316
    invoke-static {v0, v3}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 317
    .line 318
    .line 319
    move-result-object v0

    .line 320
    sput-object v0, Lsnk;->H:Lomh;

    .line 321
    .line 322
    const-string v0, "enable_internal_speech_enhancement_pii_logging"

    .line 323
    .line 324
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 325
    .line 326
    .line 327
    move-result-object v0

    .line 328
    sput-object v0, Lsnk;->I:Lomh;

    .line 329
    .line 330
    const-string v0, "enable_biasing_metrics_logging"

    .line 331
    .line 332
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 333
    .line 334
    .line 335
    move-result-object v0

    .line 336
    sput-object v0, Lsnk;->J:Lomh;

    .line 337
    .line 338
    const-string v0, "enable_nam_retriever_threshold_score"

    .line 339
    .line 340
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    sput-object v0, Lsnk;->K:Lomh;

    .line 345
    .line 346
    const-string v0, "nam_retriever_threshold_score"

    .line 347
    .line 348
    const-wide/high16 v3, 0x4000000000000000L    # 2.0

    .line 349
    .line 350
    invoke-static {v0, v3, v4}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    sput-object v0, Lsnk;->L:Lomh;

    .line 355
    .line 356
    const-string v0, "enable_s3_as_fallback_in_smart_dictation"

    .line 357
    .line 358
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    sput-object v0, Lsnk;->M:Lomh;

    .line 363
    .line 364
    const-string v0, "enable_speech_alternatives"

    .line 365
    .line 366
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 367
    .line 368
    .line 369
    move-result-object v0

    .line 370
    sput-object v0, Lsnk;->N:Lomh;

    .line 371
    .line 372
    const-string v0, "use_trie_for_speech_alternatives"

    .line 373
    .line 374
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 375
    .line 376
    .line 377
    move-result-object v0

    .line 378
    sput-object v0, Lsnk;->O:Lomh;

    .line 379
    .line 380
    const-string v0, "disable_advanced_features_in_smart_dictation"

    .line 381
    .line 382
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 383
    .line 384
    .line 385
    move-result-object v0

    .line 386
    sput-object v0, Lsnk;->P:Lomh;

    .line 387
    .line 388
    const-string v0, "handle_fallback_inside_sd_stack"

    .line 389
    .line 390
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 391
    .line 392
    .line 393
    move-result-object v0

    .line 394
    sput-object v0, Lsnk;->Q:Lomh;

    .line 395
    .line 396
    const-string v0, "asr_start_timeout_ms"

    .line 397
    .line 398
    const-wide/16 v3, 0x0

    .line 399
    .line 400
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 401
    .line 402
    .line 403
    move-result-object v0

    .line 404
    sput-object v0, Lsnk;->R:Lomh;

    .line 405
    .line 406
    const-string v0, "use_sbg_recognizer_ready_status"

    .line 407
    .line 408
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 409
    .line 410
    .line 411
    move-result-object v0

    .line 412
    sput-object v0, Lsnk;->S:Lomh;

    .line 413
    .line 414
    const-string v0, "sbg_recognizer_ready_min_srsg_version_code"

    .line 415
    .line 416
    const-wide/32 v3, 0xc8f0012

    .line 417
    .line 418
    .line 419
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 420
    .line 421
    .line 422
    move-result-object v0

    .line 423
    sput-object v0, Lsnk;->T:Lomh;

    .line 424
    .line 425
    const-string v0, "enable_advanced_features_in_consolidated_sd_stack"

    .line 426
    .line 427
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 428
    .line 429
    .line 430
    move-result-object v0

    .line 431
    sput-object v0, Lsnk;->U:Lomh;

    .line 432
    .line 433
    const-string v0, "defer_sbg_check_to_asr_start_in_limited_features_mode"

    .line 434
    .line 435
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 436
    .line 437
    .line 438
    move-result-object v0

    .line 439
    sput-object v0, Lsnk;->V:Lomh;

    .line 440
    .line 441
    const-string v0, "disable_smart_dictation_with_network_connection"

    .line 442
    .line 443
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 444
    .line 445
    .line 446
    move-result-object v0

    .line 447
    sput-object v0, Lsnk;->W:Lomh;

    .line 448
    .line 449
    const-string v0, "immediately_end_dictation_on_keyboard_hidden"

    .line 450
    .line 451
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 452
    .line 453
    .line 454
    move-result-object v0

    .line 455
    sput-object v0, Lsnk;->X:Lomh;

    .line 456
    .line 457
    const-string v0, "support_sd_on_all_imes"

    .line 458
    .line 459
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 460
    .line 461
    .line 462
    move-result-object v0

    .line 463
    sput-object v0, Lsnk;->Y:Lomh;

    .line 464
    .line 465
    const-string v0, "fix_transcription_stuck_on_empty_final"

    .line 466
    .line 467
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 468
    .line 469
    .line 470
    move-result-object v0

    .line 471
    sput-object v0, Lsnk;->Z:Lomh;

    .line 472
    .line 473
    const-string v0, "fix_asr_session_stop_race_condition"

    .line 474
    .line 475
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 476
    .line 477
    .line 478
    move-result-object v0

    .line 479
    sput-object v0, Lsnk;->aa:Lomh;

    .line 480
    .line 481
    const-string v0, "enable_soda_longform_experiment"

    .line 482
    .line 483
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 484
    .line 485
    .line 486
    move-result-object v0

    .line 487
    sput-object v0, Lsnk;->ab:Lomh;

    .line 488
    .line 489
    const-string v0, "pause_and_resume_asr_on_dictation_pause"

    .line 490
    .line 491
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 492
    .line 493
    .line 494
    move-result-object v0

    .line 495
    sput-object v0, Lsnk;->ac:Lomh;

    .line 496
    .line 497
    const-string v0, "enable_required_features_in_recognition_request"

    .line 498
    .line 499
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 500
    .line 501
    .line 502
    move-result-object v0

    .line 503
    sput-object v0, Lsnk;->ad:Lomh;

    .line 504
    .line 505
    const-string v0, "notify_ui_on_audio_source_open_failure"

    .line 506
    .line 507
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 508
    .line 509
    .line 510
    move-result-object v0

    .line 511
    sput-object v0, Lsnk;->ae:Lomh;

    .line 512
    .line 513
    const-string v0, "preserve_status_text_on_layout_switch"

    .line 514
    .line 515
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 516
    .line 517
    .line 518
    move-result-object v0

    .line 519
    sput-object v0, Lsnk;->af:Lomh;

    .line 520
    .line 521
    const-string v0, "strip_left_context_trailing_whitespace_for_last_punctuation"

    .line 522
    .line 523
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 524
    .line 525
    .line 526
    move-result-object v0

    .line 527
    sput-object v0, Lsnk;->ag:Lomh;

    .line 528
    .line 529
    const-string v0, "cache_and_coalesce_sbg_availability_checks"

    .line 530
    .line 531
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 532
    .line 533
    .line 534
    move-result-object v0

    .line 535
    sput-object v0, Lsnk;->ah:Lomh;

    .line 536
    .line 537
    const-string v0, "fix_async_loading_cache_eviction_cleanup"

    .line 538
    .line 539
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 540
    .line 541
    .line 542
    move-result-object v0

    .line 543
    sput-object v0, Lsnk;->ai:Lomh;

    .line 544
    .line 545
    const-string v0, "dispose_native_caches_on_keyboard_hidden"

    .line 546
    .line 547
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 548
    .line 549
    .line 550
    move-result-object v0

    .line 551
    sput-object v0, Lsnk;->aj:Lomh;

    .line 552
    .line 553
    const-string v0, "decouple_auto_punctuation_from_capitalization"

    .line 554
    .line 555
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 556
    .line 557
    .line 558
    move-result-object v0

    .line 559
    sput-object v0, Lsnk;->ak:Lomh;

    .line 560
    .line 561
    const-string v0, "stream_s3_ogg_opus_without_output_batching"

    .line 562
    .line 563
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 564
    .line 565
    .line 566
    move-result-object v0

    .line 567
    sput-object v0, Lsnk;->al:Lomh;

    .line 568
    .line 569
    const-string v0, "share_spoken_emoji_matcher"

    .line 570
    .line 571
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 572
    .line 573
    .line 574
    move-result-object v0

    .line 575
    sput-object v0, Lsnk;->am:Lomh;

    .line 576
    .line 577
    return-void
.end method
