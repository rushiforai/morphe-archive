.class public final Lthp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltho;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lvgi;

.field public static final e:Lsxc;


# instance fields
.field public final c:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final d:Ladgf;

.field public final f:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lsxc;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lthp;->e:Lsxc;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/s3/audio/S3AudioProviderImpl"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lthp;->a:Lxhg;

    .line 15
    .line 16
    sget-object v0, Lvgi;->a:Lvgi;

    .line 17
    .line 18
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    const-string v1, "build(...)"

    .line 27
    .line 28
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    check-cast v0, Lvgi;

    .line 32
    .line 33
    sput-object v0, Lthp;->b:Lvgi;

    .line 34
    .line 35
    return-void
.end method

.method public constructor <init>(Lacjv;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lthp;->f:Lacjv;

    .line 5
    .line 6
    new-instance p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-direct {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lthp;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    const/4 v0, 0x4

    .line 16
    const/16 v1, 0xfa

    .line 17
    .line 18
    const/4 v2, 0x2

    .line 19
    invoke-static {v1, v2, p1, v0}, Lacyz;->x(IILacxs;I)Ladgf;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    iput-object p1, p0, Lthp;->d:Ladgf;

    .line 24
    .line 25
    return-void
.end method
