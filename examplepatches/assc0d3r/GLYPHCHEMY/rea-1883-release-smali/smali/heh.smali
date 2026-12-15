.class public final Lheh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

.field public final d:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

.field public final e:Lheg;

.field public final f:Lbar;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/extension/KeyboardGroupManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lheh;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lheg;Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lbar;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Lbar;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lheh;->f:Lbar;

    .line 11
    .line 12
    iput-object p1, p0, Lheh;->b:Landroid/content/Context;

    .line 13
    .line 14
    iput-object p3, p0, Lheh;->c:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 15
    .line 16
    iput-object p4, p0, Lheh;->d:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 17
    .line 18
    iput-object p2, p0, Lheh;->e:Lheg;

    .line 19
    .line 20
    return-void
.end method
