.class public final Lmbt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile a:Lmbt;

.field public static final b:Lkvl;

.field private static final c:Lmbt;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkvl;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lmbt;->b:Lkvl;

    .line 7
    .line 8
    new-instance v0, Lmbt;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lmbt;->c:Lmbt;

    .line 14
    .line 15
    sput-object v0, Lmbt;->a:Lmbt;

    .line 16
    .line 17
    return-void
.end method
