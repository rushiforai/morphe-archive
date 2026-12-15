.class public final Lssp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field private static final d:Laawq;


# instance fields
.field public final b:Ltje;

.field public volatile c:Z

.field private final e:Lycf;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/NativeFormatterCache"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lssp;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x3

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-static {v0, v1, v2}, Labai;->c(JI)Laawq;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lssp;->d:Laawq;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Lylb;Lssr;Lycf;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lssp;->c:Z

    .line 6
    .line 7
    new-instance v0, Llbd;

    .line 8
    .line 9
    const/16 v1, 0xb

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-direct {v0, p0, p2, v1, v2}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p1, v0}, Lylb;->k(Lyah;)Ltje;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    iput-object p1, p0, Lssp;->b:Ltje;

    .line 20
    .line 21
    iput-object p3, p0, Lssp;->e:Lycf;

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/Locale;)Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Lssp;->b:Ltje;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Ltje;->a(Ljava/lang/Object;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Ltjs;->l(Ljava/util/concurrent/Future;)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    invoke-static {v0}, Lxku;->aj(Lycb;)Lycb;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iget-object p0, p0, Lssp;->e:Lycf;

    .line 18
    .line 19
    sget-object v1, Lssp;->d:Laawq;

    .line 20
    .line 21
    invoke-static {v0, v1, p0}, Ltjs;->g(Lycb;Laawq;Lycf;)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    new-instance v1, Lreg;

    .line 30
    .line 31
    const/16 v2, 0x11

    .line 32
    .line 33
    invoke-direct {v1, p1, v2}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    const-class v2, Ljava/util/concurrent/TimeoutException;

    .line 37
    .line 38
    invoke-virtual {v0, v2, v1, p0}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v1, Lreg;

    .line 43
    .line 44
    const/16 v2, 0x12

    .line 45
    .line 46
    invoke-direct {v1, p1, v2}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    const-class p1, Ljava/lang/Exception;

    .line 50
    .line 51
    invoke-virtual {v0, p1, v1, p0}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    :cond_0
    return-object v0
.end method
