.class final Lhaodh/AiSingleFlight$Lease;
.super Ljava/lang/Object;
.source "AiSingleFlight.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lhaodh/AiSingleFlight;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x1a
    name = "Lease"
.end annotation


# instance fields
.field final engine:Ljava/lang/String;

.field final entry:Lhaodh/AiSingleFlight$Entry;

.field final key:Ljava/lang/String;


# direct methods
.method constructor <init>(Ljava/lang/String;Ljava/lang/String;Lhaodh/AiSingleFlight$Entry;)V
    .locals 0

    .line 19
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhaodh/AiSingleFlight$Lease;->engine:Ljava/lang/String;

    iput-object p2, p0, Lhaodh/AiSingleFlight$Lease;->key:Ljava/lang/String;

    iput-object p3, p0, Lhaodh/AiSingleFlight$Lease;->entry:Lhaodh/AiSingleFlight$Entry;

    return-void
.end method
