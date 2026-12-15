.class public final Lssr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lycf;

.field public final c:Lspq;

.field public final d:Lysr;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/NativeFormatterLoader"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lssr;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lysr;Lycf;Lspq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lssr;->d:Lysr;

    .line 5
    .line 6
    iput-object p2, p0, Lssr;->b:Lycf;

    .line 7
    .line 8
    iput-object p3, p0, Lssr;->c:Lspq;

    .line 9
    .line 10
    return-void
.end method

.method public static a(Lycb;Ljava/lang/String;Ljava/util/Locale;)Lorm;
    .locals 4

    .line 1
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lspc;

    .line 6
    .line 7
    const/4 v1, 0x3

    .line 8
    invoke-direct {v0, v1}, Lspc;-><init>(I)V

    .line 9
    .line 10
    .line 11
    sget-object v1, Lyav;->a:Lyav;

    .line 12
    .line 13
    invoke-virtual {p0, v0, v1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    new-instance v0, Lnvh;

    .line 18
    .line 19
    const/16 v2, 0xe

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    invoke-direct {v0, p1, p2, v2, v3}, Lnvh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 23
    .line 24
    .line 25
    const-class p1, Ljava/lang/Exception;

    .line 26
    .line 27
    invoke-virtual {p0, p1, v0, v1}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method
