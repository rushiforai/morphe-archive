.class public final Lyhe;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lwin;

.field public static final b:Lwin;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lwin;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lwin;-><init>([C)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lyhe;->a:Lwin;

    .line 8
    .line 9
    new-instance v0, Lwin;

    .line 10
    .line 11
    invoke-direct {v0, v1}, Lwin;-><init>([C)V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lyhe;->b:Lwin;

    .line 15
    .line 16
    return-void
.end method
