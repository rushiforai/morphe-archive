.class public final Labvr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lvfc;

.field public static final b:Ljava/util/concurrent/atomic/AtomicReferenceArray;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Labvn;->b:Luci;

    .line 2
    .line 3
    new-instance v1, Lvfc;

    .line 4
    .line 5
    const/4 v2, 0x6

    .line 6
    invoke-direct {v1, v0, v2}, Lvfc;-><init>(Luci;I)V

    .line 7
    .line 8
    .line 9
    sput-object v1, Labvr;->a:Lvfc;

    .line 10
    .line 11
    iget-object v0, v1, Lvfc;->a:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 12
    .line 13
    sput-object v0, Labvr;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 14
    .line 15
    return-void
.end method
