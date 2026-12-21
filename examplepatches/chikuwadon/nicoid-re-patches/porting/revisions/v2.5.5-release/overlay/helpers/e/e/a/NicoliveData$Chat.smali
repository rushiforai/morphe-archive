.class public final Le/e/a/NicoliveData$Chat;
.super Ljava/lang/Object;
.source "NicoliveData.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Le/e/a/NicoliveData;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x19
    name = "Chat"
.end annotation


# instance fields
.field public atMs:J

.field public color:I

.field public id:Ljava/lang/String;

.field ngColor255:Ljava/lang/String;

.field ngFlags255:I

.field ngFont255:I

.field ngMail255:Ljava/lang/String;

.field public operator:Z

.field public position:I

.field public size:I

.field public text:Ljava/lang/String;

.field public translucent:Z

.field public user:Ljava/lang/String;

.field public vpos:J


# direct methods
.method public constructor <init>()V
    .registers 2

    .line 185
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 186
    const-string v0, ""

    iput-object v0, p0, Le/e/a/NicoliveData$Chat;->id:Ljava/lang/String;

    iput-object v0, p0, Le/e/a/NicoliveData$Chat;->text:Ljava/lang/String;

    iput-object v0, p0, Le/e/a/NicoliveData$Chat;->user:Ljava/lang/String;

    const/4 v0, -0x1

    iput v0, p0, Le/e/a/NicoliveData$Chat;->color:I

    return-void
.end method
