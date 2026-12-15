.class final Lotp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final e:Lotv;


# instance fields
.field public final a:Ljava/lang/ref/WeakReference;

.field public final b:I

.field public final c:I

.field public final d:Laawg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lotv;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lotp;->e:Lotv;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Ljava/lang/ref/WeakReference;IILaawg;)V
    .locals 1

    .line 1
    const-string v0, "bytes"

    .line 2
    .line 3
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lotp;->a:Ljava/lang/ref/WeakReference;

    .line 10
    .line 11
    iput p2, p0, Lotp;->b:I

    .line 12
    .line 13
    iput p3, p0, Lotp;->c:I

    .line 14
    .line 15
    iput-object p4, p0, Lotp;->d:Laawg;

    .line 16
    .line 17
    return-void
.end method
