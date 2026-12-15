.class public interface abstract Lgdc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final d:Lgdc;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Lzeg;->a:Lzeg;

    .line 2
    .line 3
    sget v1, Lgda;->a:I

    .line 4
    .line 5
    new-instance v1, Lgdb;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    invoke-direct {v1, v0, v2, v3}, Lgdb;-><init>(Lzeg;II)V

    .line 10
    .line 11
    .line 12
    sput-object v1, Lgdc;->d:Lgdc;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public abstract a()I
.end method

.method public abstract b()I
.end method

.method public abstract c()Lzeg;
.end method

.method public abstract d()I
.end method
