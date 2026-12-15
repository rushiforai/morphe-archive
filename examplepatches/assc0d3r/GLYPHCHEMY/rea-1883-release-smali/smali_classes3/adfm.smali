.class public final Ladfm;
.super Lacvs;
.source "PG"


# static fields
.field public static final a:Ladfl;


# instance fields
.field public b:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ladfl;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ladfm;->a:Ladfl;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    sget-object v0, Ladfm;->a:Ladfl;

    .line 2
    .line 3
    invoke-direct {p0, v0}, Lacvs;-><init>(Lacwb;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
