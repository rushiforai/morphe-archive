.class public final Lywg;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lywg;


# instance fields
.field public final b:Labyz;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lywg;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lywg;-><init>(Labyz;)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lywg;->a:Lywg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Labyz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lywg;->b:Labyz;

    .line 5
    .line 6
    return-void
.end method
