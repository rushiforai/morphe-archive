.class public final Lsgh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lsgh;

.field public static final b:Llcs;


# instance fields
.field public final c:[Llcx;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lsgh;

    .line 2
    .line 3
    invoke-direct {v0}, Lsgh;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsgh;->a:Lsgh;

    .line 7
    .line 8
    new-instance v0, Lsgg;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lsgh;->b:Llcs;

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
    const/4 v2, 0x2

    .line 10
    invoke-direct {v1, p0, v2}, Lsfq;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    aput-object v1, v0, v2

    .line 15
    .line 16
    iput-object v0, p0, Lsgh;->c:[Llcx;

    .line 17
    .line 18
    return-void
.end method
