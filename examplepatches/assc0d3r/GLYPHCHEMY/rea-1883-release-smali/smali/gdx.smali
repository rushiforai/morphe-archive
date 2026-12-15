.class public interface abstract Lgdx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# virtual methods
.method public abstract close()V
.end method

.method public abstract getCurrentModelVersion()I
.end method

.method public abstract identifyLanguagesAndGetMap(Ljava/lang/String;)Ljava/util/Map;
.end method

.method public abstract isLanguageIdentifierLoaded()Z
.end method

.method public abstract loadLanguageIdentifier(Z)Z
.end method

.method public abstract loadLanguageIdentifierAsync(Z)Lycb;
.end method

.method public abstract maybeUnloadLangIdModel()V
.end method
