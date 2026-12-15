.class public final Leyh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lqgs;

.field public final c:Lqea;

.field public final d:Lqfe;

.field public e:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/keyboard/DynamicKeyMappingManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Leyh;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lqgs;

    .line 5
    .line 6
    invoke-direct {v0}, Lqgs;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Leyh;->b:Lqgs;

    .line 10
    .line 11
    new-instance v0, Lqea;

    .line 12
    .line 13
    invoke-direct {v0}, Lqea;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Leyh;->c:Lqea;

    .line 17
    .line 18
    new-instance v0, Lqfe;

    .line 19
    .line 20
    invoke-direct {v0}, Lqfe;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Leyh;->d:Lqfe;

    .line 24
    .line 25
    return-void
.end method
