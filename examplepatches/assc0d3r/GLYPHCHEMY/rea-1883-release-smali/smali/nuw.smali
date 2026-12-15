.class final Lnuw;
.super Lcjs;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    const/4 v0, 0x2

    .line 2
    const/4 v1, 0x3

    .line 3
    invoke-direct {p0, v0, v1}, Lcjs;-><init>(II)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lckz;)V
    .locals 19

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    sget-object v1, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->m:Locc;

    .line 4
    .line 5
    const-string v2, "Starting migration 2 -> 3."

    .line 6
    .line 7
    invoke-virtual {v1, v2}, Locc;->a(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 11
    .line 12
    .line 13
    move-result-wide v2

    .line 14
    const-string v4, "CREATE TABLE IF NOT EXISTS `emoji_kitchen_images_new` (`emoji_1` TEXT NOT NULL, `emoji_2` TEXT NOT NULL, `url` TEXT NOT NULL, `width` INTEGER NOT NULL, `height` INTEGER NOT NULL, `size` INTEGER NOT NULL, `is_home_feed` INTEGER NOT NULL, `is_primary_for_emoji_1` INTEGER NOT NULL, `is_primary_for_emoji_2` INTEGER NOT NULL, `is_curated` INTEGER NOT NULL, `popularity` REAL NOT NULL, `emotion_count` INTEGER NOT NULL DEFAULT 0, `animal_count` INTEGER NOT NULL DEFAULT 0, `object_count` INTEGER NOT NULL DEFAULT 0, `visual_appeal` REAL NOT NULL DEFAULT 0.0, `inappropriate_score` REAL NOT NULL DEFAULT 0.0, PRIMARY KEY(`emoji_1`, `emoji_2`))"

    .line 15
    .line 16
    invoke-interface {v0, v4}, Lckz;->g(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    const-string v4, "INSERT INTO `emoji_kitchen_images_new` (`rowid`, `emoji_1`, `emoji_2`, `url`, `width`, `height`, `size`, `is_home_feed`, `is_primary_for_emoji_1`, `is_primary_for_emoji_2`, `is_curated`, `popularity`, `emotion_count`, `animal_count`, `object_count`, `visual_appeal`, `inappropriate_score`) SELECT `rowid`, substr(`id`, 1, instr(`id`, \'#\') - 1), substr(`id`, instr(`id`, \'#\') + 1), `url`, `width`, `height`, `size`, `is_home_feed`, `is_primary_for_emoji_1`, `is_primary_for_emoji_2`, `is_curated`, `popularity`, `emotion_count`, `animal_count`, `object_count`, `visual_appeal`, `inappropriate_score` FROM `emoji_kitchen_images`"

    .line 20
    .line 21
    invoke-interface {v0, v4}, Lckz;->g(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 25
    .line 26
    .line 27
    move-result-wide v4

    .line 28
    const-string v6, "CREATE TABLE IF NOT EXISTS `emoji_kitchen_concept_map` (`concept` TEXT NOT NULL, `popularity` REAL NOT NULL, `emoji_1` TEXT NOT NULL, `emoji_2` TEXT NOT NULL, PRIMARY KEY(`concept`, `popularity`, `emoji_1`, `emoji_2`)) WITHOUT ROWID"

    .line 29
    .line 30
    invoke-interface {v0, v6}, Lckz;->g(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    const-string v6, "WITH RECURSIVE split(emoji_1, emoji_2, popularity, token, rest) AS (SELECT substr(`id`, 1, instr(`id`, \'#\') - 1), substr(`id`, instr(`id`, \'#\') + 1), `popularity`, \'\', replace(trim(`concepts`, \'#\'), \'##\', \'#\') || \'#\' FROM `emoji_kitchen_images` WHERE `concepts` IS NOT NULL AND `concepts` != \'\' UNION ALL SELECT emoji_1, emoji_2, popularity, substr(rest, 1, instr(rest, \'#\') - 1), substr(rest, instr(rest, \'#\') + 1) FROM split WHERE rest != \'\') INSERT OR IGNORE INTO `emoji_kitchen_concept_map` (`concept`, `popularity`, `emoji_1`, `emoji_2`) SELECT token, popularity, emoji_1, emoji_2 FROM split WHERE token != \'\'"

    .line 34
    .line 35
    invoke-interface {v0, v6}, Lckz;->g(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 39
    .line 40
    .line 41
    move-result-wide v6

    .line 42
    const-string v8, "DROP TABLE `emoji_kitchen_images`"

    .line 43
    .line 44
    invoke-interface {v0, v8}, Lckz;->g(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    const-string v8, "ALTER TABLE `emoji_kitchen_images_new` RENAME TO `emoji_kitchen_images`"

    .line 48
    .line 49
    invoke-interface {v0, v8}, Lckz;->g(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 53
    .line 54
    .line 55
    move-result-wide v8

    .line 56
    const-string v10, "CREATE INDEX IF NOT EXISTS `idx_e1_primary` ON `emoji_kitchen_images` (`emoji_1` ASC, `popularity` DESC) WHERE `is_primary_for_emoji_1` = 1"

    .line 57
    .line 58
    invoke-interface {v0, v10}, Lckz;->g(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    const-string v10, "CREATE INDEX IF NOT EXISTS `idx_e2_primary` ON `emoji_kitchen_images` (`emoji_2` ASC, `popularity` DESC) WHERE `is_primary_for_emoji_2` = 1"

    .line 62
    .line 63
    invoke-interface {v0, v10}, Lckz;->g(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    const-string v10, "CREATE INDEX IF NOT EXISTS `idx_curated` ON `emoji_kitchen_images` (`popularity` DESC) WHERE `is_curated` = 1"

    .line 67
    .line 68
    invoke-interface {v0, v10}, Lckz;->g(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    sub-long v10, v4, v2

    .line 72
    .line 73
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 74
    .line 75
    .line 76
    move-result-wide v12

    .line 77
    invoke-static {v10, v11}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 82
    .line 83
    .line 84
    move-result-wide v10

    .line 85
    sub-long v4, v6, v4

    .line 86
    .line 87
    invoke-static {v4, v5}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 92
    .line 93
    .line 94
    move-result-wide v4

    .line 95
    sub-long v6, v8, v6

    .line 96
    .line 97
    invoke-static {v6, v7}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 102
    .line 103
    .line 104
    move-result-wide v6

    .line 105
    sub-long v8, v12, v8

    .line 106
    .line 107
    invoke-static {v8, v9}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 112
    .line 113
    .line 114
    move-result-wide v8

    .line 115
    sub-long/2addr v12, v2

    .line 116
    invoke-static {v12, v13}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 121
    .line 122
    .line 123
    move-result-wide v2

    .line 124
    sget-object v0, Lnux;->a:Lxhg;

    .line 125
    .line 126
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    check-cast v0, Lxhd;

    .line 131
    .line 132
    const/16 v12, 0x99

    .line 133
    .line 134
    const-string v13, "EmojiKitchenSchemas.java"

    .line 135
    .line 136
    const-string v14, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenSchemas$1"

    .line 137
    .line 138
    const-string v15, "migrate"

    .line 139
    .line 140
    invoke-interface {v0, v14, v15, v12, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    move-object v12, v0

    .line 145
    check-cast v12, Lxhd;

    .line 146
    .line 147
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 148
    .line 149
    .line 150
    move-result-object v14

    .line 151
    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 152
    .line 153
    .line 154
    move-result-object v15

    .line 155
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 156
    .line 157
    .line 158
    move-result-object v16

    .line 159
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 160
    .line 161
    .line 162
    move-result-object v17

    .line 163
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 164
    .line 165
    .line 166
    move-result-object v18

    .line 167
    const-string v13, "Migrated EmojiKitchenDatabase 2 -> 3 in %d ms (copy_images=%d ms, populate_concepts=%d ms, swap_tables=%d ms, create_indexes=%d ms)."

    .line 168
    .line 169
    invoke-interface/range {v12 .. v18}, Lxhd;->Q(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 170
    .line 171
    .line 172
    const/4 v0, 0x3

    .line 173
    new-array v0, v0, [Ljava/lang/Object;

    .line 174
    .line 175
    const/4 v2, 0x0

    .line 176
    aput-object v16, v0, v2

    .line 177
    .line 178
    const/4 v2, 0x1

    .line 179
    aput-object v17, v0, v2

    .line 180
    .line 181
    const/4 v2, 0x2

    .line 182
    aput-object v18, v0, v2

    .line 183
    .line 184
    const-string v2, "Migrated 2 -> 3 in %d ms (copy_images=%d ms, populate_concepts=%d ms, swap_tables=%d ms, create_indexes=%d ms)."

    .line 185
    .line 186
    invoke-virtual {v1, v2, v14, v15, v0}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    return-void
.end method
