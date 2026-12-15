.class public abstract Labee;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field private static final a:Lwqy;

.field public static final b:Ljava/util/Set;

.field public static final c:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lwqy;

    .line 2
    .line 3
    invoke-direct {v0}, Lwqy;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Labee;->a:Lwqy;

    .line 7
    .line 8
    invoke-static {}, Lxku;->p()Ljava/util/Set;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    sput-object v0, Labee;->b:Ljava/util/Set;

    .line 13
    .line 14
    const-string v0, "com/google/research/scam/android/JniAutoClose"

    .line 15
    .line 16
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sput-object v0, Labee;->c:Lxhg;

    .line 21
    .line 22
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Labed;

    .line 5
    .line 6
    sget-object v1, Labee;->a:Lwqy;

    .line 7
    .line 8
    invoke-direct {v0, p0, p0, v1}, Labed;-><init>(Labee;Labee;Lwqy;)V

    .line 9
    .line 10
    .line 11
    sget-object p0, Labee;->b:Ljava/util/Set;

    .line 12
    .line 13
    invoke-interface {p0, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    return-void
.end method
