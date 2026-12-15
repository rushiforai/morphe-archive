.class public final Ljbj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljcx;


# static fields
.field public static final a:Lkvl;


# instance fields
.field private final b:Landroid/content/Context;

.field private final d:Lpoa;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkvl;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ljbj;->a:Lkvl;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljbj;->b:Landroid/content/Context;

    .line 5
    .line 6
    new-instance v0, Lpoa;

    .line 7
    .line 8
    sget-object v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->a:Lxhg;

    .line 9
    .line 10
    new-instance v1, Lqfz;

    .line 11
    .line 12
    invoke-direct {v1}, Lqfz;-><init>()V

    .line 13
    .line 14
    .line 15
    new-instance v2, Lqfr;

    .line 16
    .line 17
    const/4 v6, 0x0

    .line 18
    sget-object v7, Lqel;->b:Lqel;

    .line 19
    .line 20
    const/4 v3, 0x0

    .line 21
    const-wide/16 v4, 0x0

    .line 22
    .line 23
    invoke-direct/range {v2 .. v7}, Lqfr;-><init>(Lqge;JLjava/util/List;Lqel;)V

    .line 24
    .line 25
    .line 26
    sget-object v3, Ljbr;->a:Ljbr;

    .line 27
    .line 28
    sget-object v3, Ljbr;->b:Lqge;

    .line 29
    .line 30
    iput-object v3, v2, Lqfr;->a:Lqge;

    .line 31
    .line 32
    const v3, 0x7f170036

    .line 33
    .line 34
    .line 35
    filled-new-array {v3}, [I

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    invoke-virtual {v2, v3}, Lqfr;->b([I)V

    .line 40
    .line 41
    .line 42
    new-instance v3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;

    .line 43
    .line 44
    invoke-direct {v3, v2}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;-><init>(Lqfr;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v1, v3}, Lqfz;->b(Lcom/google/android/libraries/inputmethod/metadata/KeyboardDefInfo;)V

    .line 48
    .line 49
    .line 50
    new-instance v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 51
    .line 52
    invoke-direct {v2, v1}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;-><init>(Lqfz;)V

    .line 53
    .line 54
    .line 55
    invoke-direct {v0, p0, p1, v2}, Lpoa;-><init>(Ljava/lang/Object;Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;)V

    .line 56
    .line 57
    .line 58
    iput-object v0, p0, Ljbj;->d:Lpoa;

    .line 59
    .line 60
    return-void
.end method


# virtual methods
.method public final synthetic G()Lxaf;
    .locals 0

    .line 1
    invoke-static {}, Lgqi;->s()Lxaf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic H(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final J(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 1

    .line 1
    const-string v0, "keyboardContext"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "delegate"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "imeDef"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "type"

    .line 17
    .line 18
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Ljbj;->d:Lpoa;

    .line 22
    .line 23
    invoke-virtual/range {p0 .. p7}, Lpoa;->a(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public final synthetic K(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p0, "CustomStickerKeyboardProviderModule.onCreate"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "applicationContext"

    .line 7
    .line 8
    :try_start_0
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string p0, "def"

    .line 12
    .line 13
    invoke-static {p2, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 22
    .line 23
    .line 24
    throw p0
.end method

.method public final gc()V
    .locals 0

    .line 1
    const-string p0, "CustomStickerKeyboardProviderModule.onDestroy"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic hi(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
