.class final Le/e/a/SettingsValueStyle246$TextStyle;
.super Landroid/text/style/MetricAffectingSpan;
.source "SettingsValueStyle246.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Le/e/a/SettingsValueStyle246;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x1a
    name = "TextStyle"
.end annotation


# static fields
.field private static final MEDIUM:Landroid/graphics/Typeface;

.field private static final REGULAR:Landroid/graphics/Typeface;


# instance fields
.field private final color:I

.field private final font:Landroid/graphics/Typeface;


# direct methods
.method static constructor <clinit>()V
    .registers 2

    .line 296
    const-string v0, "sans-serif"

    const/4 v1, 0x0

    invoke-static {v0, v1}, Landroid/graphics/Typeface;->create(Ljava/lang/String;I)Landroid/graphics/Typeface;

    move-result-object v0

    sput-object v0, Le/e/a/SettingsValueStyle246$TextStyle;->REGULAR:Landroid/graphics/Typeface;

    .line 297
    const-string v0, "sans-serif-medium"

    invoke-static {v0, v1}, Landroid/graphics/Typeface;->create(Ljava/lang/String;I)Landroid/graphics/Typeface;

    move-result-object v0

    sput-object v0, Le/e/a/SettingsValueStyle246$TextStyle;->MEDIUM:Landroid/graphics/Typeface;

    return-void
.end method

.method constructor <init>(II)V
    .registers 4

    .line 300
    invoke-direct {p0}, Landroid/text/style/MetricAffectingSpan;-><init>()V

    .line 301
    iput p1, p0, Le/e/a/SettingsValueStyle246$TextStyle;->color:I

    .line 302
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v0, 0x1c

    if-lt p1, v0, :cond_12

    sget-object p1, Le/e/a/SettingsValueStyle246$TextStyle;->REGULAR:Landroid/graphics/Typeface;

    invoke-static {p1, p2}, Le/e/a/SettingsValueStyle246$Api28;->weight(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;

    move-result-object p1

    goto :goto_1b

    .line 303
    :cond_12
    const/16 p1, 0x1f4

    if-ne p2, p1, :cond_19

    sget-object p1, Le/e/a/SettingsValueStyle246$TextStyle;->MEDIUM:Landroid/graphics/Typeface;

    goto :goto_1b

    :cond_19
    sget-object p1, Le/e/a/SettingsValueStyle246$TextStyle;->REGULAR:Landroid/graphics/Typeface;

    .line 302
    :goto_1b
    iput-object p1, p0, Le/e/a/SettingsValueStyle246$TextStyle;->font:Landroid/graphics/Typeface;

    .line 304
    return-void
.end method


# virtual methods
.method public updateDrawState(Landroid/text/TextPaint;)V
    .registers 3

    .line 307
    invoke-virtual {p0, p1}, Le/e/a/SettingsValueStyle246$TextStyle;->updateMeasureState(Landroid/text/TextPaint;)V

    .line 308
    iget v0, p0, Le/e/a/SettingsValueStyle246$TextStyle;->color:I

    invoke-virtual {p1, v0}, Landroid/text/TextPaint;->setColor(I)V

    .line 309
    return-void
.end method

.method public updateMeasureState(Landroid/text/TextPaint;)V
    .registers 3

    .line 305
    iget-object v0, p0, Le/e/a/SettingsValueStyle246$TextStyle;->font:Landroid/graphics/Typeface;

    invoke-virtual {p1, v0}, Landroid/text/TextPaint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    return-void
.end method
