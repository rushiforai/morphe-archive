.class public final Lqfz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqeo;
.implements Lqem;
.implements Ltuw;


# instance fields
.field public a:Ljava/lang/String;

.field public b:I

.field public c:Ljava/lang/String;

.field public d:Ljava/lang/String;

.field public e:Ljava/lang/String;

.field public final f:Ljava/util/Map;

.field public final g:Ljava/util/List;

.field public h:I

.field public i:I

.field public j:Z

.field public k:Z

.field public l:Z

.field public final m:Lqgn;

.field private final n:Lqfr;

.field private o:Lysr;


# direct methods
.method public constructor <init>()V
    .locals 6

    .line 120
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/LinkedHashMap;

    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    iput-object v0, p0, Lqfz;->f:Ljava/util/Map;

    new-instance v0, Ljava/util/ArrayList;

    .line 121
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lqfz;->g:Ljava/util/List;

    const/4 v0, 0x1

    iput-boolean v0, p0, Lqfz;->k:Z

    new-instance v0, Lqgn;

    .line 122
    invoke-direct {v0}, Lqgn;-><init>()V

    iput-object v0, p0, Lqfz;->m:Lqgn;

    new-instance v0, Lqfr;

    const/4 v4, 0x0

    sget-object v5, Lqel;->b:Lqel;

    const/4 v1, 0x0

    const-wide/16 v2, 0x0

    .line 123
    invoke-direct/range {v0 .. v5}, Lqfr;-><init>(Lqge;JLjava/util/List;Lqel;)V

    iput-object v0, p0, Lqfz;->n:Lqfr;

    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;)V
    .locals 9

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "def"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lqfz;->f:Ljava/util/Map;

    .line 17
    .line 18
    new-instance v1, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v1, p0, Lqfz;->g:Ljava/util/List;

    .line 24
    .line 25
    const/4 v2, 0x1

    .line 26
    iput-boolean v2, p0, Lqfz;->k:Z

    .line 27
    .line 28
    new-instance v2, Lqgn;

    .line 29
    .line 30
    invoke-direct {v2}, Lqgn;-><init>()V

    .line 31
    .line 32
    .line 33
    iput-object v2, p0, Lqfz;->m:Lqgn;

    .line 34
    .line 35
    new-instance v3, Lqfr;

    .line 36
    .line 37
    const/4 v7, 0x0

    .line 38
    sget-object v8, Lqel;->b:Lqel;

    .line 39
    .line 40
    const/4 v4, 0x0

    .line 41
    const-wide/16 v5, 0x0

    .line 42
    .line 43
    invoke-direct/range {v3 .. v8}, Lqfr;-><init>(Lqge;JLjava/util/List;Lqel;)V

    .line 44
    .line 45
    .line 46
    iput-object v3, p0, Lqfz;->n:Lqfr;

    .line 47
    .line 48
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c:Ljava/lang/String;

    .line 49
    .line 50
    iput-object v3, p0, Lqfz;->a:Ljava/lang/String;

    .line 51
    .line 52
    iget v3, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->d:I

    .line 53
    .line 54
    iput v3, p0, Lqfz;->b:I

    .line 55
    .line 56
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->e:Ljava/lang/String;

    .line 57
    .line 58
    iput-object v3, p0, Lqfz;->c:Ljava/lang/String;

    .line 59
    .line 60
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->f:Ljava/lang/String;

    .line 61
    .line 62
    iput-object v3, p0, Lqfz;->d:Ljava/lang/String;

    .line 63
    .line 64
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->g:Ljava/lang/String;

    .line 65
    .line 66
    iput-object v3, p0, Lqfz;->e:Ljava/lang/String;

    .line 67
    .line 68
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->h:[I

    .line 69
    .line 70
    array-length v4, v3

    .line 71
    invoke-static {v3, v4}, Ljava/util/Arrays;->copyOf([II)[I

    .line 72
    .line 73
    .line 74
    move-result-object v3

    .line 75
    invoke-static {v3}, Lxku;->aF([I)Ljava/util/List;

    .line 76
    .line 77
    .line 78
    move-result-object v3

    .line 79
    const-string v4, "asList(...)"

    .line 80
    .line 81
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    invoke-interface {v1, v3}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 85
    .line 86
    .line 87
    iget-object v1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->n:Lwze;

    .line 88
    .line 89
    invoke-interface {v0, v1}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 90
    .line 91
    .line 92
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->i:I

    .line 93
    .line 94
    iput v0, p0, Lqfz;->h:I

    .line 95
    .line 96
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->j:I

    .line 97
    .line 98
    iput v0, p0, Lqfz;->i:I

    .line 99
    .line 100
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->k:Z

    .line 101
    .line 102
    iput-boolean v0, p0, Lqfz;->j:Z

    .line 103
    .line 104
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->l:Z

    .line 105
    .line 106
    iput-boolean v0, p0, Lqfz;->k:Z

    .line 107
    .line 108
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->m:Z

    .line 109
    .line 110
    iput-boolean v0, p0, Lqfz;->l:Z

    .line 111
    .line 112
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->o:Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;

    .line 113
    .line 114
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;->a:Lwyx;

    .line 115
    .line 116
    invoke-virtual {v2, p0}, Lqgn;->b(Ljava/util/List;)V

    .line 117
    .line 118
    .line 119
    return-void
.end method


# virtual methods
.method public final a(Ltux;)V
    .locals 6

    .line 1
    invoke-static {p1, p0}, Lqen;->a(Ltux;Lqem;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_4

    .line 6
    .line 7
    invoke-virtual {p1}, Ltux;->c()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const-string v1, "handleNode"

    .line 12
    .line 13
    const-string v2, "com/google/android/libraries/inputmethod/metadata/KeyboardGroupDef$Builder"

    .line 14
    .line 15
    const-string v3, "KeyboardGroupDef.kt"

    .line 16
    .line 17
    if-eqz v0, :cond_3

    .line 18
    .line 19
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    const v5, -0xd331c3b

    .line 24
    .line 25
    .line 26
    if-eq v4, v5, :cond_2

    .line 27
    .line 28
    const v5, -0x49f9545

    .line 29
    .line 30
    .line 31
    if-eq v4, v5, :cond_0

    .line 32
    .line 33
    const v5, 0x1e0673e7

    .line 34
    .line 35
    .line 36
    if-ne v4, v5, :cond_3

    .line 37
    .line 38
    const-string v4, "keyboard"

    .line 39
    .line 40
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result v4

    .line 44
    if-eqz v4, :cond_3

    .line 45
    .line 46
    iget-object v0, p0, Lqfz;->n:Lqfr;

    .line 47
    .line 48
    invoke-virtual {v0}, Lqfr;->e()V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v0, p1}, Lqfr;->h(Ltux;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p1, v0}, Ltux;->h(Ltuw;)V

    .line 55
    .line 56
    .line 57
    new-instance p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;

    .line 58
    .line 59
    invoke-direct {p1, v0}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;-><init>(Lqfr;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p0, p1}, Lqfz;->b(Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_0
    const-string v4, "layout_specific_settings"

    .line 67
    .line 68
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result v4

    .line 72
    if-eqz v4, :cond_3

    .line 73
    .line 74
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    const-string v0, "getAttributeSet(...)"

    .line 79
    .line 80
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    const/4 v0, 0x0

    .line 84
    const/4 v4, 0x0

    .line 85
    const-string v5, "resource_id"

    .line 86
    .line 87
    invoke-interface {p1, v4, v5, v0}, Landroid/util/AttributeSet;->getAttributeResourceValue(Ljava/lang/String;Ljava/lang/String;I)I

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    if-nez v0, :cond_1

    .line 92
    .line 93
    sget-object p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->a:Lxhg;

    .line 94
    .line 95
    sget-object v0, Lood;->a:Lood;

    .line 96
    .line 97
    invoke-virtual {p0, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    const/16 v0, 0x19b

    .line 102
    .line 103
    invoke-interface {p0, v2, v1, v0, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    check-cast p0, Lxhd;

    .line 108
    .line 109
    invoke-interface {p1, v4, v5}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    const-string v0, "Invalid resource %s"

    .line 114
    .line 115
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    goto :goto_0

    .line 119
    :cond_1
    iget-object p0, p0, Lqfz;->g:Ljava/util/List;

    .line 120
    .line 121
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 122
    .line 123
    .line 124
    move-result-object p1

    .line 125
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 126
    .line 127
    .line 128
    goto :goto_0

    .line 129
    :cond_2
    const-string v4, "override_keyboard_xml_conditions"

    .line 130
    .line 131
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    move-result v4

    .line 135
    if-eqz v4, :cond_3

    .line 136
    .line 137
    iget-object p0, p0, Lqfz;->m:Lqgn;

    .line 138
    .line 139
    invoke-virtual {p1, p0}, Ltux;->h(Ltuw;)V

    .line 140
    .line 141
    .line 142
    goto :goto_0

    .line 143
    :cond_3
    sget-object p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->a:Lxhg;

    .line 144
    .line 145
    sget-object p1, Lood;->a:Lood;

    .line 146
    .line 147
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    const/16 p1, 0x1a2

    .line 152
    .line 153
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    check-cast p0, Lxhd;

    .line 158
    .line 159
    const-string p1, "Unexpected %s element was found"

    .line 160
    .line 161
    invoke-interface {p0, p1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    :cond_4
    :goto_0
    return-void
.end method

.method public final b(Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lqfz;->f:Ljava/util/Map;

    .line 2
    .line 3
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;->a:Lqge;

    .line 4
    .line 5
    invoke-interface {p0, v0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final c(Lqge;Ljava/util/List;)V
    .locals 7

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "keyboardType"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lqfz;->f:Ljava/util/Map;

    .line 9
    .line 10
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;

    .line 15
    .line 16
    if-nez v0, :cond_1

    .line 17
    .line 18
    new-instance v0, Lqfr;

    .line 19
    .line 20
    const/4 v4, 0x0

    .line 21
    sget-object v5, Lqel;->b:Lqel;

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    const-wide/16 v2, 0x0

    .line 25
    .line 26
    invoke-direct/range {v0 .. v5}, Lqfr;-><init>(Lqge;JLjava/util/List;Lqel;)V

    .line 27
    .line 28
    .line 29
    iput-object p1, v0, Lqfr;->a:Lqge;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    new-instance v1, Lqfr;

    .line 33
    .line 34
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;->a:Lqge;

    .line 35
    .line 36
    iget-wide v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;->b:J

    .line 37
    .line 38
    iget-object v5, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;->c:Ljava/util/List;

    .line 39
    .line 40
    iget-object v6, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;->d:Lqel;

    .line 41
    .line 42
    invoke-direct/range {v1 .. v6}, Lqfr;-><init>(Lqge;JLjava/util/List;Lqel;)V

    .line 43
    .line 44
    .line 45
    move-object v0, v1

    .line 46
    :goto_0
    const/4 p1, 0x0

    .line 47
    new-array p1, p1, [Lqga;

    .line 48
    .line 49
    invoke-interface {p2, p1}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    check-cast p1, [Lqga;

    .line 54
    .line 55
    array-length p2, p1

    .line 56
    invoke-static {p1, p2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    check-cast p1, [Lqga;

    .line 61
    .line 62
    invoke-virtual {v0, p1}, Lqfr;->c([Lqga;)V

    .line 63
    .line 64
    .line 65
    new-instance p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;

    .line 66
    .line 67
    invoke-direct {p1, v0}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;-><init>(Lqfr;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {p0, p1}, Lqfz;->b(Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;)V

    .line 71
    .line 72
    .line 73
    return-void
.end method

.method public final synthetic d()Ljava/lang/Object;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final e(Ltux;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lqfz;->h(Ltux;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p0}, Ltux;->h(Ltuw;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final f()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lqfz;->a:Ljava/lang/String;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    iput v1, p0, Lqfz;->b:I

    .line 6
    .line 7
    iput-object v0, p0, Lqfz;->c:Ljava/lang/String;

    .line 8
    .line 9
    iput-object v0, p0, Lqfz;->d:Ljava/lang/String;

    .line 10
    .line 11
    iput-object v0, p0, Lqfz;->e:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v0, p0, Lqfz;->f:Ljava/util/Map;

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lqfz;->g:Ljava/util/List;

    .line 19
    .line 20
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 21
    .line 22
    .line 23
    iput v1, p0, Lqfz;->h:I

    .line 24
    .line 25
    iput v1, p0, Lqfz;->i:I

    .line 26
    .line 27
    iput-boolean v1, p0, Lqfz;->j:Z

    .line 28
    .line 29
    const/4 v0, 0x1

    .line 30
    iput-boolean v0, p0, Lqfz;->k:Z

    .line 31
    .line 32
    iput-boolean v1, p0, Lqfz;->l:Z

    .line 33
    .line 34
    new-instance v0, Lwys;

    .line 35
    .line 36
    const/4 v1, 0x4

    .line 37
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 38
    .line 39
    .line 40
    iget-object v1, p0, Lqfz;->m:Lqgn;

    .line 41
    .line 42
    iput-object v0, v1, Lqgn;->a:Lwys;

    .line 43
    .line 44
    iget-object p0, p0, Lqfz;->n:Lqfr;

    .line 45
    .line 46
    invoke-virtual {p0}, Lqfr;->e()V

    .line 47
    .line 48
    .line 49
    return-void
.end method

.method public final h(Ltux;)V
    .locals 3

    .line 1
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const-string v0, "getAttributeSet(...)"

    .line 6
    .line 7
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const-string v0, "variant"

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-interface {p1, v1, v0}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iput-object v0, p0, Lqfz;->a:Ljava/lang/String;

    .line 20
    .line 21
    :cond_0
    const-string v0, "pk_language_tag"

    .line 22
    .line 23
    invoke-interface {p1, v1, v0}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    iput-object v0, p0, Lqfz;->c:Ljava/lang/String;

    .line 30
    .line 31
    :cond_1
    const-string v0, "pk_layout_type"

    .line 32
    .line 33
    invoke-interface {p1, v1, v0}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    if-eqz v0, :cond_2

    .line 38
    .line 39
    iput-object v0, p0, Lqfz;->d:Ljava/lang/String;

    .line 40
    .line 41
    :cond_2
    const-string v0, "dynamic_layout"

    .line 42
    .line 43
    invoke-interface {p1, v1, v0}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    if-eqz v0, :cond_3

    .line 48
    .line 49
    iput-object v0, p0, Lqfz;->e:Ljava/lang/String;

    .line 50
    .line 51
    :cond_3
    iget-boolean v0, p0, Lqfz;->j:Z

    .line 52
    .line 53
    const-string v2, "supports_split_mode"

    .line 54
    .line 55
    invoke-interface {p1, v1, v2, v0}, Landroid/util/AttributeSet;->getAttributeBooleanValue(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    iput-boolean v0, p0, Lqfz;->j:Z

    .line 60
    .line 61
    iget-boolean v0, p0, Lqfz;->k:Z

    .line 62
    .line 63
    const-string v2, "supports_one_handed_mode"

    .line 64
    .line 65
    invoke-interface {p1, v1, v2, v0}, Landroid/util/AttributeSet;->getAttributeBooleanValue(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 66
    .line 67
    .line 68
    move-result v0

    .line 69
    iput-boolean v0, p0, Lqfz;->k:Z

    .line 70
    .line 71
    iget-boolean v0, p0, Lqfz;->l:Z

    .line 72
    .line 73
    const-string v2, "variant_name_mandatory"

    .line 74
    .line 75
    invoke-interface {p1, v1, v2, v0}, Landroid/util/AttributeSet;->getAttributeBooleanValue(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    iput-boolean v0, p0, Lqfz;->l:Z

    .line 80
    .line 81
    iget v0, p0, Lqfz;->b:I

    .line 82
    .line 83
    const-string v2, "variant_label"

    .line 84
    .line 85
    invoke-interface {p1, v1, v2, v0}, Landroid/util/AttributeSet;->getAttributeResourceValue(Ljava/lang/String;Ljava/lang/String;I)I

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    iput v0, p0, Lqfz;->b:I

    .line 90
    .line 91
    iget v0, p0, Lqfz;->h:I

    .line 92
    .line 93
    const-string v2, "layout_theme"

    .line 94
    .line 95
    invoke-interface {p1, v1, v2, v0}, Landroid/util/AttributeSet;->getAttributeResourceValue(Ljava/lang/String;Ljava/lang/String;I)I

    .line 96
    .line 97
    .line 98
    move-result p1

    .line 99
    iput p1, p0, Lqfz;->h:I

    .line 100
    .line 101
    return-void
.end method

.method public final bridge synthetic t(Ltux;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
