.class public final Lsfr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lsfr;

.field public static final b:Llcs;


# instance fields
.field public final c:[Llcx;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lsfr;

    .line 2
    .line 3
    invoke-direct {v0}, Lsfr;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsfr;->a:Lsfr;

    .line 7
    .line 8
    new-instance v0, Lsfp;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lsfr;->b:Llcs;

    .line 14
    .line 15
    return-void
.end method

.method private constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    new-array v0, v0, [Llcx;

    .line 6
    .line 7
    new-instance v1, Lsfq;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-direct {v1, p0, v2}, Lsfq;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    aput-object v1, v0, v2

    .line 14
    .line 15
    iput-object v0, p0, Lsfr;->c:[Llcx;

    .line 16
    .line 17
    return-void
.end method
