.class final Labqc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Labqi;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Labqi;->a:Labqi;

    .line 2
    .line 3
    new-instance v0, Labqi;

    .line 4
    .line 5
    const-string v1, "ANDROID_IME_ANDROID_PRIMES"

    .line 6
    .line 7
    const/16 v2, 0x16a

    .line 8
    .line 9
    invoke-direct {v0, v1, v2}, Labqi;-><init>(Ljava/lang/String;I)V

    .line 10
    .line 11
    .line 12
    sput-object v0, Labqc;->a:Labqi;

    .line 13
    .line 14
    return-void
.end method
