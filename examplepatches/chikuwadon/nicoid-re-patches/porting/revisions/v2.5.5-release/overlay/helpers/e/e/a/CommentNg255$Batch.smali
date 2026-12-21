.class final Le/e/a/CommentNg255$Batch;
.super Ljava/lang/Object;
.source "CommentNg255.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Le/e/a/CommentNg255;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x18
    name = "Batch"
.end annotation


# instance fields
.field final raw:Ljava/util/ArrayList;

.field final ticket:Ljava/lang/Object;

.field final visible:Ljava/util/ArrayList;


# direct methods
.method constructor <init>(Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/lang/Object;)V
    .registers 4

    .line 52
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Le/e/a/CommentNg255$Batch;->raw:Ljava/util/ArrayList;

    iput-object p2, p0, Le/e/a/CommentNg255$Batch;->visible:Ljava/util/ArrayList;

    iput-object p3, p0, Le/e/a/CommentNg255$Batch;->ticket:Ljava/lang/Object;

    return-void
.end method
