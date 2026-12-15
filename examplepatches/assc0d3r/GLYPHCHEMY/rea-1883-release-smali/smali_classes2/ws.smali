.class public final Lws;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ladbe;

.field public static final b:Laqy;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Ladbh;->a:Ladbh;

    .line 2
    .line 3
    new-instance v1, Ladbe;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v1, v2, v0}, Ladbe;-><init>(ILacyz;)V

    .line 7
    .line 8
    .line 9
    sput-object v1, Lws;->a:Ladbe;

    .line 10
    .line 11
    sget-object v0, Laqy;->d:Laqy;

    .line 12
    .line 13
    sput-object v0, Lws;->b:Laqy;

    .line 14
    .line 15
    return-void
.end method
