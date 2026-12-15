.class public interface abstract Lcom/google/mlkit/vision/text/TextRecognizer;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Closeable;
.implements Lcdg;
.implements Lljr;


# virtual methods
.method public abstract b(Laatp;)Lmgt;
.end method

.method public abstract close()V
    .annotation runtime Landroidx/lifecycle/OnLifecycleEvent;
        a = .enum Lcda;->ON_DESTROY:Lcda;
    .end annotation
.end method
