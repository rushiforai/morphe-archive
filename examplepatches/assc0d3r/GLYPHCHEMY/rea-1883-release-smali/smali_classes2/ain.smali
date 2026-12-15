.class public final Lain;
.super Lagq;
.source "PG"


# static fields
.field public static final a:Lain;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lain;

    .line 2
    .line 3
    invoke-direct {v0}, Lain;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lain;->a:Lain;

    .line 7
    .line 8
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lagq;-><init>([B)V

    .line 3
    .line 4
    .line 5
    return-void
.end method


# virtual methods
.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "CameraPrioritiesChanged"

    .line 2
    .line 3
    return-object p0
.end method
