.class public final Lael;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Laka;

.field public static final b:Laka;

.field public static final c:Laka;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Laka;->a:Ljava/util/Map;

    .line 2
    .line 3
    const-string v0, "androidx.camera.camera2.pipe.extensionMode"

    .line 4
    .line 5
    const-class v1, Ljava/lang/Integer;

    .line 6
    .line 7
    invoke-static {v0, v1}, Laki;->b(Ljava/lang/String;Ljava/lang/Class;)Laka;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Lael;->a:Laka;

    .line 12
    .line 13
    const-string v0, "androidx.camera.camera2.pipe.captureRequestTag"

    .line 14
    .line 15
    const-class v1, Ljava/lang/Object;

    .line 16
    .line 17
    invoke-static {v0, v1}, Laki;->b(Ljava/lang/String;Ljava/lang/Class;)Laka;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sput-object v0, Lael;->b:Laka;

    .line 22
    .line 23
    const-string v0, "androidx.camera.camera2.pipe.ignore3ARequiredParameters"

    .line 24
    .line 25
    const-class v1, Ljava/lang/Boolean;

    .line 26
    .line 27
    invoke-static {v0, v1}, Laki;->b(Ljava/lang/String;Ljava/lang/Class;)Laka;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lael;->c:Laka;

    .line 32
    .line 33
    return-void
.end method
