.class public final Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;
.super Ljava/lang/Object;
.source "PG"


# annotations
.annotation runtime Labra;
    a = true
.end annotation


# static fields
.field public static final a:Lxhg;

.field public static final b:[Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

.field public static final c:Lacth;

.field public static final y:Lqev;


# instance fields
.field public final d:I
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
        resolveId = true
    .end annotation
.end field

.field public final e:I
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
        resolveId = true
    .end annotation
.end field

.field public final f:Lwyx;

.field public final g:Lwyx;

.field public final h:[I

.field public final i:Lwyx;

.field public final j:[I

.field public final k:Ljava/lang/String;
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final l:Ljava/lang/String;

.field public final m:Lqgv;
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final n:Lqgu;
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final o:I
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final p:I
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final q:I
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final r:Z
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final s:Z
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final t:Z
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final u:F
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final v:I
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public final w:I
    .annotation runtime Landroid/view/ViewDebug$ExportedProperty;
    .end annotation
.end field

.field public transient x:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lqev;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lqev;-><init>([B)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->y:Lqev;

    .line 8
    .line 9
    const-string v0, "com/google/android/libraries/inputmethod/metadata/SoftKeyDef"

    .line 10
    .line 11
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a:Lxhg;

    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    new-array v0, v0, [Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 19
    .line 20
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->b:[Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 21
    .line 22
    new-instance v0, Lchp;

    .line 23
    .line 24
    const/4 v1, 0x7

    .line 25
    invoke-direct {v0, v1}, Lchp;-><init>(I)V

    .line 26
    .line 27
    .line 28
    new-instance v1, Lacto;

    .line 29
    .line 30
    invoke-direct {v1, v0}, Lacto;-><init>(Lacxh;)V

    .line 31
    .line 32
    .line 33
    sput-object v1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->c:Lacth;

    .line 34
    .line 35
    return-void
.end method

.method public constructor <init>(IILwyx;Lwyx;[ILwyx;[ILjava/lang/String;Ljava/lang/String;Lqgv;Lqgu;IIIZZZFII)V
    .locals 1
    .param p1    # I
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/ResourceName;
        .end annotation
    .end param
    .param p2    # I
        .annotation runtime Lcom/google/android/libraries/inputmethod/metadata/ResourceName;
        .end annotation
    .end param
    .param p15    # Z
        .annotation runtime Labqx;
            a = "disableLiftToTap"
        .end annotation
    .end param
    .param p16    # Z
        .annotation runtime Labqx;
            a = "enableSlideActionsInA11yMode"
        .end annotation
    .end param
    .param p17    # Z
        .annotation runtime Labqx;
            a = "multiTouchEnabled"
        .end annotation
    .end param

    if-nez p3, :cond_0

    .line 1
    const-string v0, "actionDefs"

    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    :cond_0
    if-nez p4, :cond_1

    const-string v0, "labels"

    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    :cond_1
    if-nez p5, :cond_2

    const-string v0, "labelLocations"

    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    :cond_2
    if-nez p6, :cond_3

    const-string v0, "icons"

    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    :cond_3
    if-nez p7, :cond_4

    const-string v0, "iconLocations"

    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    :cond_4
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput p1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    iput p2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->e:I

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    iput-object p4, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g:Lwyx;

    iput-object p5, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->h:[I

    iput-object p6, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->i:Lwyx;

    iput-object p7, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->j:[I

    iput-object p8, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->k:Ljava/lang/String;

    iput-object p9, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->l:Ljava/lang/String;

    iput-object p10, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->m:Lqgv;

    iput-object p11, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->n:Lqgu;

    iput p12, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->o:I

    iput p13, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->p:I

    iput p14, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->q:I

    move/from16 p1, p15

    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->r:Z

    move/from16 p1, p16

    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->s:Z

    move/from16 p1, p17

    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->t:Z

    move/from16 p1, p18

    iput p1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->u:F

    move/from16 p1, p19

    iput p1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->v:I

    move/from16 p1, p20

    iput p1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->w:I

    const p1, 0x7fffffff

    iput p1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->x:I

    return-void
.end method


# virtual methods
.method public final a(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_2

    .line 3
    .line 4
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 5
    .line 6
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_1

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    move-object v2, v1

    .line 21
    check-cast v2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 22
    .line 23
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 24
    .line 25
    if-ne v2, p1, :cond_0

    .line 26
    .line 27
    move-object v0, v1

    .line 28
    goto :goto_1

    .line 29
    :cond_0
    goto :goto_0

    .line 30
    :cond_1
    :goto_1
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 31
    .line 32
    :cond_2
    return-object v0
.end method

.method public final b(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_5

    .line 3
    .line 4
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 5
    .line 6
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    move-object v3, v2

    .line 21
    check-cast v3, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 22
    .line 23
    iget-object v3, v3, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 24
    .line 25
    if-eq v3, p1, :cond_1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    move-object v2, v0

    .line 29
    :cond_1
    check-cast v2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 30
    .line 31
    if-nez v2, :cond_4

    .line 32
    .line 33
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    if-eqz p1, :cond_3

    .line 42
    .line 43
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    move-object v1, p1

    .line 48
    check-cast v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 49
    .line 50
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 51
    .line 52
    sget-object v2, Lqdz;->a:Lqdz;

    .line 53
    .line 54
    if-ne v1, v2, :cond_2

    .line 55
    .line 56
    move-object v0, p1

    .line 57
    goto :goto_2

    .line 58
    :cond_2
    goto :goto_1

    .line 59
    :cond_3
    :goto_2
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 60
    .line 61
    goto :goto_3

    .line 62
    :cond_4
    move-object v0, v2

    .line 63
    :cond_5
    :goto_3
    return-object v0
.end method

.method public final c(Lslf;Lslf;)V
    .locals 5

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Lwyx;->E(I)Lxfp;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    const-string v1, "iterator(...)"

    .line 9
    .line 10
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    :goto_0
    invoke-virtual {p0}, Lxfo;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-eqz v2, :cond_1

    .line 18
    .line 19
    invoke-virtual {p0}, Lxfo;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    const-string v3, "next(...)"

    .line 24
    .line 25
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    check-cast v2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 29
    .line 30
    invoke-virtual {p2, v2}, Lslf;->f(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    if-eqz v4, :cond_0

    .line 35
    .line 36
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 37
    .line 38
    invoke-virtual {v2, v0}, Lwyx;->E(I)Lxfp;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    invoke-static {v2, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    :goto_1
    invoke-virtual {v2}, Lxfo;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    if-eqz v4, :cond_0

    .line 50
    .line 51
    invoke-virtual {v2}, Lxfo;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    invoke-static {v4, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    check-cast v4, Lqey;

    .line 59
    .line 60
    invoke-virtual {p1, v4}, Lslf;->f(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_0
    goto :goto_0

    .line 65
    :cond_1
    return-void
.end method

.method public final d(Lqdz;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final e()Ljava/lang/String;
    .locals 4

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 6
    .line 7
    invoke-virtual {v1}, Lwyx;->toString()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    const-string v2, "actionDefs"

    .line 12
    .line 13
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    const-string v1, "slideSensitivity"

    .line 17
    .line 18
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->m:Lqgv;

    .line 19
    .line 20
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    const-string v1, "popupTiming"

    .line 24
    .line 25
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->n:Lqgu;

    .line 26
    .line 27
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    const-string v1, "touchActionRepeatStartDelay"

    .line 31
    .line 32
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->o:I

    .line 33
    .line 34
    invoke-virtual {v0, v1, v2}, Lwrj;->f(Ljava/lang/String;I)V

    .line 35
    .line 36
    .line 37
    const-string v1, "touchActionRepeatInterval"

    .line 38
    .line 39
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->p:I

    .line 40
    .line 41
    invoke-virtual {v0, v1, v2}, Lwrj;->f(Ljava/lang/String;I)V

    .line 42
    .line 43
    .line 44
    const-string v1, "longPressDelay"

    .line 45
    .line 46
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->q:I

    .line 47
    .line 48
    invoke-virtual {v0, v1, v2}, Lwrj;->f(Ljava/lang/String;I)V

    .line 49
    .line 50
    .line 51
    const-string v1, "isDisableLiftToTap"

    .line 52
    .line 53
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->r:Z

    .line 54
    .line 55
    invoke-virtual {v0, v1, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 56
    .line 57
    .line 58
    const-string v1, "isEnableSlideActionsInA11yMode"

    .line 59
    .line 60
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->s:Z

    .line 61
    .line 62
    invoke-virtual {v0, v1, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 63
    .line 64
    .line 65
    const-string v1, "isMultiTouchEnabled"

    .line 66
    .line 67
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->t:Z

    .line 68
    .line 69
    invoke-virtual {v0, v1, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 70
    .line 71
    .line 72
    const-string v1, "span"

    .line 73
    .line 74
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->u:F

    .line 75
    .line 76
    invoke-virtual {v0, v1, v2}, Lwrj;->e(Ljava/lang/String;F)V

    .line 77
    .line 78
    .line 79
    const-string v1, "a11yClickActionLabel"

    .line 80
    .line 81
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->v:I

    .line 82
    .line 83
    invoke-virtual {v0, v1, v2}, Lwrj;->f(Ljava/lang/String;I)V

    .line 84
    .line 85
    .line 86
    const-string v1, "alpha"

    .line 87
    .line 88
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->w:I

    .line 89
    .line 90
    invoke-virtual {v0, v1, v2}, Lwrj;->f(Ljava/lang/String;I)V

    .line 91
    .line 92
    .line 93
    const-string v1, "contentDescription"

    .line 94
    .line 95
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->k:Ljava/lang/String;

    .line 96
    .line 97
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->j:[I

    .line 101
    .line 102
    invoke-static {v1}, Ljava/util/Arrays;->toString([I)Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v1

    .line 106
    const-string v2, "toString(...)"

    .line 107
    .line 108
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    const-string v3, "iconLocations"

    .line 112
    .line 113
    invoke-virtual {v0, v3, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->i:Lwyx;

    .line 117
    .line 118
    invoke-virtual {v1}, Lwyx;->toString()Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    const-string v3, "icons"

    .line 123
    .line 124
    invoke-virtual {v0, v3, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 128
    .line 129
    invoke-static {v1}, Lslj;->i(I)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v1

    .line 133
    const-string v3, "id"

    .line 134
    .line 135
    invoke-virtual {v0, v3, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 136
    .line 137
    .line 138
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->h:[I

    .line 139
    .line 140
    invoke-static {v1}, Ljava/util/Arrays;->toString([I)Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    const-string v2, "labelLocations"

    .line 148
    .line 149
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 150
    .line 151
    .line 152
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g:Lwyx;

    .line 153
    .line 154
    invoke-virtual {v1}, Lwyx;->toString()Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v1

    .line 158
    const-string v2, "labels"

    .line 159
    .line 160
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 161
    .line 162
    .line 163
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->e:I

    .line 164
    .line 165
    invoke-static {v1}, Lslj;->i(I)Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v1

    .line 169
    const-string v2, "layoutId"

    .line 170
    .line 171
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    const-string v1, "tooltipText"

    .line 175
    .line 176
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->l:Ljava/lang/String;

    .line 177
    .line 178
    invoke-virtual {v0, v1, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->hashCode()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 14
    .line 15
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->hashCode()I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    if-ne v1, v3, :cond_0

    .line 20
    .line 21
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 22
    .line 23
    iget v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 24
    .line 25
    if-ne v1, v3, :cond_0

    .line 26
    .line 27
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->e:I

    .line 28
    .line 29
    iget v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->e:I

    .line 30
    .line 31
    if-ne v1, v3, :cond_0

    .line 32
    .line 33
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->o:I

    .line 34
    .line 35
    iget v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->o:I

    .line 36
    .line 37
    if-ne v1, v3, :cond_0

    .line 38
    .line 39
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->p:I

    .line 40
    .line 41
    iget v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->p:I

    .line 42
    .line 43
    if-ne v1, v3, :cond_0

    .line 44
    .line 45
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->q:I

    .line 46
    .line 47
    iget v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->q:I

    .line 48
    .line 49
    if-ne v1, v3, :cond_0

    .line 50
    .line 51
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->r:Z

    .line 52
    .line 53
    iget-boolean v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->r:Z

    .line 54
    .line 55
    if-ne v1, v3, :cond_0

    .line 56
    .line 57
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->s:Z

    .line 58
    .line 59
    iget-boolean v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->s:Z

    .line 60
    .line 61
    if-ne v1, v3, :cond_0

    .line 62
    .line 63
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->t:Z

    .line 64
    .line 65
    iget-boolean v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->t:Z

    .line 66
    .line 67
    if-ne v1, v3, :cond_0

    .line 68
    .line 69
    iget v1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->u:F

    .line 70
    .line 71
    iget v3, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->u:F

    .line 72
    .line 73
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    if-nez v1, :cond_0

    .line 78
    .line 79
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->v:I

    .line 80
    .line 81
    iget v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->v:I

    .line 82
    .line 83
    if-ne v1, v3, :cond_0

    .line 84
    .line 85
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->w:I

    .line 86
    .line 87
    iget v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->w:I

    .line 88
    .line 89
    if-ne v1, v3, :cond_0

    .line 90
    .line 91
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->m:Lqgv;

    .line 92
    .line 93
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->m:Lqgv;

    .line 94
    .line 95
    if-ne v1, v3, :cond_0

    .line 96
    .line 97
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->n:Lqgu;

    .line 98
    .line 99
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->n:Lqgu;

    .line 100
    .line 101
    if-ne v1, v3, :cond_0

    .line 102
    .line 103
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->k:Ljava/lang/String;

    .line 104
    .line 105
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->k:Ljava/lang/String;

    .line 106
    .line 107
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    move-result v1

    .line 111
    if-eqz v1, :cond_0

    .line 112
    .line 113
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->l:Ljava/lang/String;

    .line 114
    .line 115
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->l:Ljava/lang/String;

    .line 116
    .line 117
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    move-result v1

    .line 121
    if-eqz v1, :cond_0

    .line 122
    .line 123
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->j:[I

    .line 124
    .line 125
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->j:[I

    .line 126
    .line 127
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([I[I)Z

    .line 128
    .line 129
    .line 130
    move-result v1

    .line 131
    if-eqz v1, :cond_0

    .line 132
    .line 133
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->h:[I

    .line 134
    .line 135
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->h:[I

    .line 136
    .line 137
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([I[I)Z

    .line 138
    .line 139
    .line 140
    move-result v1

    .line 141
    if-eqz v1, :cond_0

    .line 142
    .line 143
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 144
    .line 145
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 146
    .line 147
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 148
    .line 149
    .line 150
    move-result v1

    .line 151
    if-eqz v1, :cond_0

    .line 152
    .line 153
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->i:Lwyx;

    .line 154
    .line 155
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->i:Lwyx;

    .line 156
    .line 157
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 158
    .line 159
    .line 160
    move-result v1

    .line 161
    if-eqz v1, :cond_0

    .line 162
    .line 163
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g:Lwyx;

    .line 164
    .line 165
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g:Lwyx;

    .line 166
    .line 167
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 168
    .line 169
    .line 170
    move-result p0

    .line 171
    if-nez p0, :cond_1

    .line 172
    .line 173
    :cond_0
    move v0, v2

    .line 174
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 6

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->x:I

    .line 2
    .line 3
    const v1, 0x7fffffff

    .line 4
    .line 5
    .line 6
    if-ne v0, v1, :cond_8

    .line 7
    .line 8
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 9
    .line 10
    invoke-virtual {v0}, Lwyx;->hashCode()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    mul-int/lit8 v0, v0, 0x1f

    .line 15
    .line 16
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->m:Lqgv;

    .line 17
    .line 18
    const/4 v3, -0x1

    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    invoke-virtual {v2}, Lqgv;->ordinal()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    move v2, v3

    .line 27
    :goto_0
    add-int/2addr v0, v2

    .line 28
    mul-int/lit8 v0, v0, 0x1f

    .line 29
    .line 30
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->n:Lqgu;

    .line 31
    .line 32
    if-eqz v2, :cond_1

    .line 33
    .line 34
    invoke-virtual {v2}, Lqgu;->ordinal()I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    :cond_1
    add-int/2addr v0, v3

    .line 39
    mul-int/lit8 v0, v0, 0x1f

    .line 40
    .line 41
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->o:I

    .line 42
    .line 43
    add-int/2addr v0, v2

    .line 44
    mul-int/lit8 v0, v0, 0x1f

    .line 45
    .line 46
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->p:I

    .line 47
    .line 48
    add-int/2addr v0, v2

    .line 49
    mul-int/lit8 v0, v0, 0x1f

    .line 50
    .line 51
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->q:I

    .line 52
    .line 53
    add-int/2addr v0, v2

    .line 54
    mul-int/lit8 v0, v0, 0x1f

    .line 55
    .line 56
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->r:Z

    .line 57
    .line 58
    const/16 v3, 0x4d5

    .line 59
    .line 60
    const/16 v4, 0x4cf

    .line 61
    .line 62
    const/4 v5, 0x1

    .line 63
    if-eq v5, v2, :cond_2

    .line 64
    .line 65
    move v2, v3

    .line 66
    goto :goto_1

    .line 67
    :cond_2
    move v2, v4

    .line 68
    :goto_1
    add-int/2addr v0, v2

    .line 69
    mul-int/lit8 v0, v0, 0x1f

    .line 70
    .line 71
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->s:Z

    .line 72
    .line 73
    if-eq v5, v2, :cond_3

    .line 74
    .line 75
    move v2, v3

    .line 76
    goto :goto_2

    .line 77
    :cond_3
    move v2, v4

    .line 78
    :goto_2
    add-int/2addr v0, v2

    .line 79
    mul-int/lit8 v0, v0, 0x1f

    .line 80
    .line 81
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->t:Z

    .line 82
    .line 83
    if-ne v5, v2, :cond_4

    .line 84
    .line 85
    move v3, v4

    .line 86
    :cond_4
    add-int/2addr v0, v3

    .line 87
    mul-int/lit8 v0, v0, 0x1f

    .line 88
    .line 89
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->u:F

    .line 90
    .line 91
    invoke-static {v2}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 92
    .line 93
    .line 94
    move-result v2

    .line 95
    add-int/2addr v0, v2

    .line 96
    mul-int/lit8 v0, v0, 0x1f

    .line 97
    .line 98
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->v:I

    .line 99
    .line 100
    add-int/2addr v0, v2

    .line 101
    mul-int/lit8 v0, v0, 0x1f

    .line 102
    .line 103
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->w:I

    .line 104
    .line 105
    add-int/2addr v0, v2

    .line 106
    mul-int/lit8 v0, v0, 0x1f

    .line 107
    .line 108
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->k:Ljava/lang/String;

    .line 109
    .line 110
    const/4 v3, 0x0

    .line 111
    if-eqz v2, :cond_5

    .line 112
    .line 113
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    goto :goto_3

    .line 118
    :cond_5
    move v2, v3

    .line 119
    :goto_3
    add-int/2addr v0, v2

    .line 120
    mul-int/lit8 v0, v0, 0x1f

    .line 121
    .line 122
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->j:[I

    .line 123
    .line 124
    invoke-static {v2}, Ljava/util/Arrays;->hashCode([I)I

    .line 125
    .line 126
    .line 127
    move-result v2

    .line 128
    add-int/2addr v0, v2

    .line 129
    mul-int/lit8 v0, v0, 0x1f

    .line 130
    .line 131
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->i:Lwyx;

    .line 132
    .line 133
    invoke-virtual {v2}, Lwyx;->hashCode()I

    .line 134
    .line 135
    .line 136
    move-result v2

    .line 137
    add-int/2addr v0, v2

    .line 138
    mul-int/lit8 v0, v0, 0x1f

    .line 139
    .line 140
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 141
    .line 142
    add-int/2addr v0, v2

    .line 143
    mul-int/lit8 v0, v0, 0x1f

    .line 144
    .line 145
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->h:[I

    .line 146
    .line 147
    invoke-static {v2}, Ljava/util/Arrays;->hashCode([I)I

    .line 148
    .line 149
    .line 150
    move-result v2

    .line 151
    add-int/2addr v0, v2

    .line 152
    mul-int/lit8 v0, v0, 0x1f

    .line 153
    .line 154
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g:Lwyx;

    .line 155
    .line 156
    invoke-virtual {v2}, Lwyx;->hashCode()I

    .line 157
    .line 158
    .line 159
    move-result v2

    .line 160
    add-int/2addr v0, v2

    .line 161
    mul-int/lit8 v0, v0, 0x1f

    .line 162
    .line 163
    iget v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->e:I

    .line 164
    .line 165
    add-int/2addr v0, v2

    .line 166
    mul-int/lit8 v0, v0, 0x1f

    .line 167
    .line 168
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->l:Ljava/lang/String;

    .line 169
    .line 170
    if-eqz v2, :cond_6

    .line 171
    .line 172
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 173
    .line 174
    .line 175
    move-result v3

    .line 176
    :cond_6
    add-int/2addr v0, v3

    .line 177
    if-ne v0, v1, :cond_7

    .line 178
    .line 179
    const v0, 0x7ffffffe

    .line 180
    .line 181
    .line 182
    :cond_7
    iput v0, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->x:I

    .line 183
    .line 184
    :cond_8
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->e()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
