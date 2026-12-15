.class public final Ldpq;
.super Ldpk;
.source "PG"


# static fields
.field public static final a:Ldpm;


# instance fields
.field private final b:Ldpi;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ldpm;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, v1}, Ldpm;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Ldpq;->a:Ldpm;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ldpk;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Ldpi;->d:Ldpi;

    .line 5
    .line 6
    iput-object v0, p0, Ldpq;->b:Ldpi;

    .line 7
    .line 8
    return-void
.end method
