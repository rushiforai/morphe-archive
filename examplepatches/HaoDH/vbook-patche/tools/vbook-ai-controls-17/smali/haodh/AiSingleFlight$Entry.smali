.class final Lhaodh/AiSingleFlight$Entry;
.super Ljava/lang/Object;
.source "AiSingleFlight.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lhaodh/AiSingleFlight;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x1a
    name = "Entry"
.end annotation


# instance fields
.field final gate:Ljava/util/concurrent/Semaphore;

.field refs:I


# direct methods
.method private constructor <init>()V
    .locals 2

    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/concurrent/Semaphore;

    const/4 v1, 0x1

    invoke-direct {v0, v1, v1}, Ljava/util/concurrent/Semaphore;-><init>(IZ)V

    iput-object v0, p0, Lhaodh/AiSingleFlight$Entry;->gate:Ljava/util/concurrent/Semaphore;

    return-void
.end method

.method synthetic constructor <init>(Lhaodh/AiSingleFlight$1;)V
    .locals 0

    .line 16
    invoke-direct {p0}, Lhaodh/AiSingleFlight$Entry;-><init>()V

    return-void
.end method
