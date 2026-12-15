.class public final Laoc;
.super Lanu;
.source "PG"


# instance fields
.field public final a:I


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lanu;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput v0, p0, Laoc;->a:I

    .line 6
    .line 7
    sget p0, Laoa;->a:I

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "ImageFormatFeature(imageCaptureOutputFormat=JPEG_R)"

    .line 2
    .line 3
    return-object p0
.end method
