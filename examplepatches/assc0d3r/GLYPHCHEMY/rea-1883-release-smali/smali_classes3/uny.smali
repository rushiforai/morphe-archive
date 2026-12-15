.class public final Luny;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lunr;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lunx;

    .line 2
    .line 3
    const-string v1, "sha256"

    .line 4
    .line 5
    const-string v2, "SHA-256"

    .line 6
    .line 7
    invoke-direct {v0, v1, v2}, Lunx;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Luny;->a:Lunr;

    .line 11
    .line 12
    return-void
.end method
