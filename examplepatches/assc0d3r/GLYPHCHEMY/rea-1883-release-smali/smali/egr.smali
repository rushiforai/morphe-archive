.class public final Legr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Legr;

.field public static final b:Ldtk;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Legr;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Legr;->a:Legr;

    .line 7
    .line 8
    new-instance v0, Ldtk;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-direct {v0, v1}, Ldtk;-><init>([B)V

    .line 12
    .line 13
    .line 14
    sput-object v0, Legr;->b:Ldtk;

    .line 15
    .line 16
    return-void
.end method
