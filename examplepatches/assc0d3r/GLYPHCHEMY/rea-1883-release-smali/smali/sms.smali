.class public final Lsms;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final A:Lomh;

.field public static final B:Lomh;

.field public static final C:Lomh;

.field public static final a:Lomd;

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

.field public static final y:Lomd;

.field public static final z:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const v0, 0x7f140381

    .line 2
    .line 3
    .line 4
    invoke-static {v0}, Lomd;->c(I)Lomd;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lsms;->a:Lomd;

    .line 9
    .line 10
    const-string v0, "gradient_animation_on_collapse_button"

    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lsms;->b:Lomh;

    .line 18
    .line 19
    const-string v0, "enable_action_key_on_voice_toolbar"

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lsms;->c:Lomh;

    .line 27
    .line 28
    const-string v0, "auto_collapse_keyboard_on_first_mic_tap"

    .line 29
    .line 30
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    sput-object v0, Lsms;->d:Lomh;

    .line 35
    .line 36
    const-string v0, "log_voice_input_zero_state"

    .line 37
    .line 38
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sput-object v0, Lsms;->e:Lomh;

    .line 43
    .line 44
    const-string v0, "bind_wifi_connection_during_recognition"

    .line 45
    .line 46
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    sput-object v0, Lsms;->f:Lomh;

    .line 51
    .line 52
    const-string v0, "enable_voice_recognizer_leak_fix"

    .line 53
    .line 54
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    sput-object v0, Lsms;->g:Lomh;

    .line 59
    .line 60
    const-string v0, "dictation_key_code"

    .line 61
    .line 62
    const-string v2, ""

    .line 63
    .line 64
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    sput-object v0, Lsms;->h:Lomh;

    .line 69
    .line 70
    const-string v0, "allow_contact_request_in_regular_dictation"

    .line 71
    .line 72
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    sput-object v0, Lsms;->i:Lomh;

    .line 77
    .line 78
    const-string v0, "enable_use_bluetooth_setting"

    .line 79
    .line 80
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    sput-object v0, Lsms;->j:Lomh;

    .line 85
    .line 86
    const-string v0, "auto_start_voice_app_whitelist"

    .line 87
    .line 88
    const-string v3, "com.google.android.apps.inputmethod.inputboxes"

    .line 89
    .line 90
    invoke-static {v0, v3}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    sput-object v0, Lsms;->k:Lomh;

    .line 95
    .line 96
    const-string v0, "ondevice_input_method_entries"

    .line 97
    .line 98
    const-string v3, "en-US"

    .line 99
    .line 100
    invoke-static {v0, v3}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    sput-object v0, Lsms;->l:Lomh;

    .line 105
    .line 106
    const-string v0, "fallback_ondevice_input_method_entries"

    .line 107
    .line 108
    const-string v3, "de-DE,en-AU,en-CA,en-GB,en-IN,en-US,es-ES,es-US,fr-FR,hi-IN,id-ID,it-IT,nl-NL,pt-BR,ru-RU"

    .line 109
    .line 110
    invoke-static {v0, v3}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    sput-object v0, Lsms;->m:Lomh;

    .line 115
    .line 116
    const-string v0, "s3_asr_language_tags_list"

    .line 117
    .line 118
    const-string v3, "af,af-za,ak-gh,am,am-et,ar-ae,ar-bh,ar-dz,ar-eg,ar-iq,ar-ly,ar-ma,ar-mr,ar-om,ar-sa,ar-sd,ar-td,ar-tn,ar-x-levant,ar-ye,az-az,bg,bg-bg,bn-bd,bn-in,bn-latn,bs,bs-ba,ca,ca-xq,cs,cs-cz,da,da-dk,de-at,de-be,de-ch,de-de,de-lu,el-cy,el-gr,en-au,en-ca,en-gb,en-in,en-ke,en-ng,en-ph,en-us,en-za,es-419,es-ar,es-es,es-mx,es-us,et-ee,eu-es,fa,fa-ir,fi,fi-fi,fr-002,fr-be,fr-ca,fr-ch,fr-fr,gl-es,gu-in,gu-latn,gu-latn-in,ha-gh,ha-ng,hi,hi-in,hi-latn,hi-latn-in,hr,hr-hr,hu,hu-hu,hy-am,ig,ig-ng,in,in-id,is,is-is,it-ch,it-it,iw-il,ja-jp,jv-latn,jv-latn-id,ka-ge,ki-ke,kk,kk-kz,km-kh,kn-in,kn-latn,kn-latn-in,ko,ko-kr,lo-la,lt,lt-lt,lv,lv-lv,mk,mk-mk,ml-in,ml-latn,ml-latn-in,mn-mn,mr-in,mr-latn,mr-latn-in,ms-bn,ms-my,ms-sg,my,my-mm,nb,nb-no,ne-in,ne-latn,ne-np,nl-be,nl-nl,nr-za,nso,nso-za,ny,om,pa-guru,pa-latn,pcm-ng,pl,pl-pl,pt-002,pt-ao,pt-br,pt-mo,pt-pt,rn-bi,ro-md,ro-ro,ru-by,ru-kg,ru-ru,rw,rw-rw,si-lk,sk,sk-sk,sl,sl-si,sn,so,sq-x-standard,sr-cyrl-rs,sr-latn-rs,srp-latn-me,ss-sz,ss-za,st,st-ls,su-latn,su-latn-id,sv-fi,sv-se,sw,ta-in,ta-latn,ta-lk,ta-sg,te-in,te-latn,te-latn-in,th-th,tl,ti-er,ti-et,tl-ph,tn-bw,tn-za,tr-cy,tr-tr,ts,uk,uk-ua,ur-in,ur-latn,ur-pk,uz-latn,uz-latn-uz,ve-za,vi,vi-vn,xh,yo,zh-cn,zh-hk,zh-tw,zu,zu-za,"

    .line 119
    .line 120
    invoke-static {v0, v3}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    sput-object v0, Lsms;->n:Lomh;

    .line 125
    .line 126
    const-string v0, "unified_ime_timeout"

    .line 127
    .line 128
    const-wide/16 v3, 0x1388

    .line 129
    .line 130
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    sput-object v0, Lsms;->o:Lomh;

    .line 135
    .line 136
    const-string v0, "unified_ime_timeout_proxied_network"

    .line 137
    .line 138
    const-wide/16 v3, 0x3a98

    .line 139
    .line 140
    invoke-static {v0, v3, v4}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    sput-object v0, Lsms;->p:Lomh;

    .line 145
    .line 146
    const-string v0, "s3_langid_languages_list"

    .line 147
    .line 148
    const-string v3, "af,ar,bg,ca,cs,da,de,el,en,es,eu,fa,fi,fr,gl,hi,hr,hu,in,is,it,iw,ja,ko,lt,ms,nb,nl,pl,pt,ro,ru,sk,sl,sr,sv,th,tl,tr,uk,vi,zh,zu,"

    .line 149
    .line 150
    invoke-static {v0, v3}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    sput-object v0, Lsms;->q:Lomh;

    .line 155
    .line 156
    const-string v0, "s3_experiment_recognizer_routing_key"

    .line 157
    .line 158
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 159
    .line 160
    .line 161
    move-result-object v0

    .line 162
    sput-object v0, Lsms;->r:Lomh;

    .line 163
    .line 164
    const-string v0, "s3_experiment_recognizer_routing_key_language_tags"

    .line 165
    .line 166
    const-string v2, "*"

    .line 167
    .line 168
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    sput-object v0, Lsms;->s:Lomh;

    .line 173
    .line 174
    const-string v0, "enable_s3_auto_punctuation"

    .line 175
    .line 176
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    sput-object v0, Lsms;->t:Lomh;

    .line 181
    .line 182
    const-string v0, "voice_typing_for_accessibility_start_delay_time_millis"

    .line 183
    .line 184
    const-wide/16 v2, 0xbb8

    .line 185
    .line 186
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    sput-object v0, Lsms;->u:Lomh;

    .line 191
    .line 192
    const-string v0, "hide_offline_speech_recognition"

    .line 193
    .line 194
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    sput-object v0, Lsms;->v:Lomh;

    .line 199
    .line 200
    const-string v0, "enable_non_exclusive_audio_focus_for_talkback"

    .line 201
    .line 202
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    sput-object v0, Lsms;->w:Lomh;

    .line 207
    .line 208
    const-string v0, "enable_talkback_state_listener_debounce"

    .line 209
    .line 210
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    sput-object v0, Lsms;->x:Lomh;

    .line 215
    .line 216
    const v0, 0x7f140366

    .line 217
    .line 218
    .line 219
    invoke-static {v0}, Lomd;->c(I)Lomd;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    sput-object v0, Lsms;->y:Lomd;

    .line 224
    .line 225
    const-string v0, "enable_global_direct_to_voice_toolbar"

    .line 226
    .line 227
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    sput-object v0, Lsms;->z:Lomh;

    .line 232
    .line 233
    const-string v0, "show_direct_to_dictation_access_point"

    .line 234
    .line 235
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 236
    .line 237
    .line 238
    move-result-object v0

    .line 239
    sput-object v0, Lsms;->A:Lomh;

    .line 240
    .line 241
    const-string v0, "enable_audio_silence_callback"

    .line 242
    .line 243
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 244
    .line 245
    .line 246
    move-result-object v0

    .line 247
    sput-object v0, Lsms;->B:Lomh;

    .line 248
    .line 249
    const-string v0, "enable_voice_sound_media_volume_scaling"

    .line 250
    .line 251
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 252
    .line 253
    .line 254
    move-result-object v0

    .line 255
    sput-object v0, Lsms;->C:Lomh;

    .line 256
    .line 257
    return-void
.end method
