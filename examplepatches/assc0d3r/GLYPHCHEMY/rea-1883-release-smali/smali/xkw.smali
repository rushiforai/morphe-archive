.class public final Lxkw;
.super Lxku;
.source "PG"


# static fields
.field public static final a:Lxku;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lxkw;

    .line 2
    .line 3
    invoke-direct {v0}, Lxkw;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lxkw;->a:Lxku;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lxku;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance p0, Lxkv;

    .line 5
    .line 6
    invoke-direct {p0}, Lxkv;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "No-op Provider"

    .line 2
    .line 3
    return-object p0
.end method
