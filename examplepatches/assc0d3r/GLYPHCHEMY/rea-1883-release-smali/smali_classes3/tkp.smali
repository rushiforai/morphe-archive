.class public final Ltkp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Ljava/util/concurrent/Executor;

.field public final c:Lspq;

.field public final d:Lylb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesLoader"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ltkp;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lspq;Lylb;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltkp;->c:Lspq;

    .line 5
    .line 6
    iput-object p2, p0, Ltkp;->d:Lylb;

    .line 7
    .line 8
    iput-object p3, p0, Ltkp;->b:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    return-void
.end method
