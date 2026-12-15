.class public final Ldxf;
.super Ljava/lang/ref/WeakReference;
.source "PG"


# instance fields
.field final a:Ldyd;

.field final b:Z

.field c:Ldyk;


# direct methods
.method public constructor <init>(Ldyd;Ldye;Ljava/lang/ref/ReferenceQueue;)V
    .locals 0

    .line 1
    invoke-direct {p0, p2, p3}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;Ljava/lang/ref/ReferenceQueue;)V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Ldtk;->q(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    iput-object p1, p0, Ldxf;->a:Ldyd;

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    iput-object p1, p0, Ldxf;->c:Ldyk;

    .line 11
    .line 12
    iget-boolean p1, p2, Ldye;->a:Z

    .line 13
    .line 14
    iput-boolean p1, p0, Ldxf;->b:Z

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method final a()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Ldxf;->c:Ldyk;

    .line 3
    .line 4
    invoke-virtual {p0}, Ldxf;->clear()V

    .line 5
    .line 6
    .line 7
    return-void
.end method
