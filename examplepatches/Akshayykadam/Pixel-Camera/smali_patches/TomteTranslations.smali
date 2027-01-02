.class public final Lcom/google/android/patch/cameralooks/TomteTranslations;
.super Ljava/lang/Object;

.method public static forLanguage(Ljava/lang/String;)Ljava/util/HashMap;
    .locals 2

    if-nez p0, :has_lang
    const/4 v0, 0x0
    return-object v0

    :has_lang
    const-string v0, "it"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_it

    :lang_it
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_it(Ljava/util/HashMap;)V
    return-object v0

    :check_after_it
    const-string v0, "es"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_es

    :lang_es
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_es(Ljava/util/HashMap;)V
    return-object v0

    :check_after_es
    const-string v0, "fr"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_fr

    :lang_fr
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_fr(Ljava/util/HashMap;)V
    return-object v0

    :check_after_fr
    const-string v0, "de"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_de

    :lang_de
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_de(Ljava/util/HashMap;)V
    return-object v0

    :check_after_de
    const-string v0, "pt"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_pt

    :lang_pt
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_pt(Ljava/util/HashMap;)V
    return-object v0

    :check_after_pt
    const-string v0, "zh"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_zh

    :lang_zh
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_zh(Ljava/util/HashMap;)V
    return-object v0

    :check_after_zh
    const-string v0, "ja"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_ja

    :lang_ja
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_ja(Ljava/util/HashMap;)V
    return-object v0

    :check_after_ja
    const-string v0, "ko"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_ko

    :lang_ko
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_ko(Ljava/util/HashMap;)V
    return-object v0

    :check_after_ko
    const-string v0, "ru"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_ru

    :lang_ru
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_ru(Ljava/util/HashMap;)V
    return-object v0

    :check_after_ru
    const-string v0, "ar"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_ar

    :lang_ar
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_ar(Ljava/util/HashMap;)V
    return-object v0

    :check_after_ar
    const-string v0, "tr"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_tr

    :lang_tr
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_tr(Ljava/util/HashMap;)V
    return-object v0

    :check_after_tr
    const-string v0, "nl"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_nl

    :lang_nl
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_nl(Ljava/util/HashMap;)V
    return-object v0

    :check_after_nl
    const-string v0, "pl"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_pl

    :lang_pl
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_pl(Ljava/util/HashMap;)V
    return-object v0

    :check_after_pl
    const-string v0, "hi"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_hi

    :lang_hi
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_hi(Ljava/util/HashMap;)V
    return-object v0

    :check_after_hi
    const-string v0, "id"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :check_after_id

    :lang_id
    new-instance v0, Ljava/util/HashMap;
    const/16 v1, 0x60
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V
    invoke-static {v0}, Lcom/google/android/patch/cameralooks/TomteTranslations;->initLang_id(Ljava/util/HashMap;)V
    return-object v0

    :check_after_id
    const-string v0, "in"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :lang_unsupported
    goto :lang_id

    :lang_unsupported
    const/4 v0, 0x0
    return-object v0
.end method

.method private static initLang_it(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "Visualizzatore foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "Scegli l\u2019app che apre foto e video dalla miniatura della fotocamera"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "Luminosit\u00e0 massima display"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "Imposta la retroilluminazione al 100% nel mirino per un\u2019anteprima precisa in poca luce"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "Impostazioni foto avanzate"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "Qualit\u00e0 JPEG"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "Massima (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "Alta (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "Predefinita fotocamera (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "Mantiene il massimo dei dettagli e usa pi\u00f9 spazio."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "Mantiene pi\u00f9 dettagli con un file pi\u00f9 piccolo rispetto a Massima."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "Usa le impostazioni JPEG abituali della fotocamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "Riduzione rumore foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "Predefinita fotocamera"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "Leggera"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "Disattivata"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "Usa l\u2019attenuazione abituale della fotocamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "Attenua leggermente il rumore preservando i bordi. Disattiva i modelli ML, riducendo potenzialmente la qualit\u00e0."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "Mantiene pi\u00f9 grana, ma disattiva i modelli ML. Il rumore pu\u00f2 essere pi\u00f9 visibile e la qualit\u00e0 ridotta, specie al buio."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "Nitidezza foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "Naturale"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "Morbida"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "Usa la nitidezza abituale della fotocamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "Ammorbidisce leggermente i contorni netti."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "Ammorbidisce i contorni per un aspetto pi\u00f9 delicato."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "Pi\u00f9 opzioni zoom a 1\u00d7"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "Tocca di nuovo 1\u00d7 per cambiare tra tre inquadrature (24, 28 e 35 mm)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "RAW non compresso"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "Salva file DNG non compressi pi\u00f9 grandi quando attivo e compressi quando disattivo (con RAW attivo)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "Cartella separata per foto RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "Salva le foto RAW in Pictures/Raw per gestirle separatamente."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "Impostazioni video avanzate"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "Nitidezza video"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "Veloce"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "Usa la modalit\u00e0 di nitidezza pi\u00f9 rapida della fotocamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "Disattiva la nitidezza aggiuntiva dove supportato."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "Riduzione rumore video"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "Usa la modalit\u00e0 di riduzione rumore pi\u00f9 rapida."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "Disattiva l\u2019attenuazione aggiuntiva dove supportato. La grana potrebbe essere pi\u00f9 visibile."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "Qualit\u00e0 video"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "Alta"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "Ultra"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "Usa la qualit\u00e0 di registrazione e dimensione file abituali."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "Mantiene pi\u00f9 dettagli in movimento e usa pi\u00f9 spazio."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "Usa la massima qualit\u00e0 disponibile e pi\u00f9 spazio di archiviazione."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "Stabilizzazione video"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "Solo ottica"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "Usa la modalit\u00e0 di stabilizzazione selezionata nella fotocamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "Usa solo la lente per ridurre il mosso dove supportato."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "Disattiva la riduzione delle vibrazioni dove supportato."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "Data e ora su foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "Aggiungi alle foto salvate i dettagli scelti"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "Modello telefono"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "Data"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "Ora"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Nome Look"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "Formato data"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "Predefinito di sistema"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (GG/MM/AA)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (MM/GG/AA)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (AAAA-MM-GG)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 dic 2026 (GG Mmm AAAA)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "Usa il formato data completo predefinito del dispositivo."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "Formato breve giorno/mese/anno (es. 10/12/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "Formato breve mese/giorno/anno (es. 12/10/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "Formato ISO anno-mese-giorno (es. 2026-12-10)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "Formato compatto giorno, mese e anno (es. 10 dic 2026)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "Firma personalizzata"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "Nome o firma opzionale alla fine"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "Informazioni"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_es(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "Visor de fotos"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "Elige la aplicaci\u00f3n que abre fotos y v\u00eddeos desde la miniatura de la c\u00e1mara"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "Brillo m\u00e1ximo de pantalla"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "Ajusta la retroiluminaci\u00f3n al 100% en el visor para una vista previa precisa con poca luz"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "Ajustes avanzados de foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "Calidad JPEG"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "M\u00e1xima (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "Alta (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "Predeterminada de c\u00e1mara (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "Conserva el m\u00e1ximo detalle y usa m\u00e1s almacenamiento."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "Conserva m\u00e1s detalle con un archivo menor que M\u00e1xima."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "Usa los ajustes JPEG habituales de la c\u00e1mara."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "Reducci\u00f3n de ruido en foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "Predeterminado de c\u00e1mara"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "Suave"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "Desactivado"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "Usa el suavizado habitual de la c\u00e1mara."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "Suaviza levemente el ruido manteniendo bordes. Desactiva modelos ML, lo que puede reducir la calidad."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "Conserva m\u00e1s textura, pero desactiva modelos ML. El ruido ser\u00e1 m\u00e1s visible y puede bajar la calidad, sobre todo de noche."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "Nitidez de foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "Natural"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "Blanda"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "Usa el enfoque habitual de la c\u00e1mara."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "Suaviza ligeramente los contornos marcados."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "Suaviza los contornos para un aspecto m\u00e1s delicado."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "M\u00e1s opciones de zoom en 1\u00d7"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "Toca 1\u00d7 de nuevo para alternar entre tres encuadres (24, 28 y 35 mm)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "RAW sin compresi\u00f3n"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "Guarda archivos DNG sin comprimir m\u00e1s grandes si est\u00e1 activo (requiere captura RAW)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "Carpeta separada para fotos RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "Guarda las fotos RAW en Pictures/Raw para gestionarlas por separado."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "Ajustes avanzados de v\u00eddeo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "Nitidez de v\u00eddeo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "R\u00e1pida"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "Usa el modo de nitidez r\u00e1pido de la c\u00e1mara."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "Desactiva el enfoque adicional donde sea compatible."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "Reducci\u00f3n de ruido en v\u00eddeo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "Usa el modo de suavizado r\u00e1pido de la c\u00e1mara."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "Desactiva el suavizado adicional donde sea compatible. El grano puede ser m\u00e1s visible."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "Calidad de v\u00eddeo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "Alta"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "Ultra"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "Usa la calidad de grabaci\u00f3n y tama\u00f1o de archivo habituales."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "Conserva m\u00e1s detalle en movimiento y usa m\u00e1s espacio."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "Usa la m\u00e1xima calidad disponible y el mayor almacenamiento."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "Estabilizaci\u00f3n de v\u00eddeo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "Solo lente"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "Usa el modo de estabilizaci\u00f3n seleccionado en la c\u00e1mara."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "Usa la lente para reducir vibraciones donde sea compatible."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "Desactiva la reducci\u00f3n de vibraciones donde sea compatible."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "Marca de tiempo en foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "Imprime en las fotos los detalles que elijas"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "Modelo de tel\u00e9fono"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "Fecha"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "Hora"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Nombre del Look"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "Formato de fecha"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "Predeterminado del sistema"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (DD/MM/AA)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (MM/DD/AA)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (AAAA-MM-DD)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 dic 2026 (DD Mes AAAA)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "Usa el formato completo de fecha predeterminado de tu dispositivo."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "Formato corto d\u00eda/mes/a\u00f1o (ej. 10/12/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "Formato corto mes/d\u00eda/a\u00f1o (ej. 12/10/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "Formato ISO a\u00f1o-mes-d\u00eda (ej. 2026-12-10)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "Formato compacto d\u00eda, mes y a\u00f1o (ej. 10 dic 2026)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "Firma personalizada"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "Nombre o firma opcional al final"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "Acerca de"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_fr(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "Visionneuse de photos"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "Choisir l\u2019application qui ouvre photos et vid\u00e9os depuis la miniature"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "Luminosit\u00e9 maximale de l\u2019\u00e9cran"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "R\u00e8gle le r\u00e9tro\u00e9clairage \u00e0 100% dans le viseur pour un aper\u00e7u fid\u00e8le en basse lumi\u00e8re"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "Param\u00e8tres photo avanc\u00e9s"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "Qualit\u00e9 JPEG"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "Maximale (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "\u00c9lev\u00e9e (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "Par d\u00e9faut (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "Conserve le maximum de d\u00e9tails et utilise le plus d\u2019espace."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "Conserve plus de d\u00e9tails avec un fichier plus l\u00e9ger que Maximale."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "Utilise les r\u00e9glages JPEG habituels de l\u2019appareil."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "R\u00e9duction du bruit photo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "Par d\u00e9faut"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "L\u00e9g\u00e8re"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "D\u00e9sactiv\u00e9e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "Utilise le lissage habituel de l\u2019appareil photo."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "Lisse l\u00e9g\u00e8rement le bruit tout en pr\u00e9servant les contours. D\u00e9sactive les mod\u00e8les ML, pouvant r\u00e9duire la qualit\u00e9."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "Conserve plus de texture mais d\u00e9sactive les mod\u00e8les ML. Le bruit peut \u00eatre plus visible, surtout en basse lumi\u00e8re."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "Nettet\u00e9 photo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "Naturelle"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "Douce"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "Utilise la nettet\u00e9 habituelle de l\u2019appareil photo."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "Adoucit l\u00e9g\u00e8rement les contours marqu\u00e9s."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "Adoucit les contours pour un rendu plus doux."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "Plus d\u2019options de zoom \u00e0 1\u00d7"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "Appuyez \u00e0 nouveau sur 1\u00d7 pour basculer entre trois cadrages (24, 28 et 35 mm)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "RAW non compress\u00e9"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "Enregistre des fichiers DNG non compress\u00e9s plus lourds si activ\u00e9, compress\u00e9s sinon (avec capture RAW)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "Dossier s\u00e9par\u00e9 pour les photos RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "Enregistre les photos RAW dans Pictures/Raw pour les g\u00e9rer s\u00e9par\u00e9ment."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "Param\u00e8tres vid\u00e9o avanc\u00e9s"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "Nettet\u00e9 vid\u00e9o"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "Rapide"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "Utilise le mode de nettet\u00e9 rapide de l\u2019appareil."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "D\u00e9sactive l\u2019accentuation ajout\u00e9e si pris en charge."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "R\u00e9duction du bruit vid\u00e9o"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "Utilise le mode de lissage rapide de l\u2019appareil."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "D\u00e9sactive le lissage ajout\u00e9 si pris en charge. Le grain peut \u00eatre plus visible."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "Qualit\u00e9 vid\u00e9o"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "\u00c9lev\u00e9e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "Ultra"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "Utilise la qualit\u00e9 d\u2019enregistrement et la taille habituelles."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "Conserve plus de d\u00e9tails en mouvement et utilise plus d\u2019espace."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "Utilise la meilleure qualit\u00e9 disponible et le plus d\u2019espace."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "Stabilisation vid\u00e9o"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "Optique seule"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "Utilise le mode de stabilisation s\u00e9lectionn\u00e9 dans l\u2019appareil."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "Utilise l\u2019objectif pour r\u00e9duire les secousses si pris en charge."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "D\u00e9sactive la stabilisation si pris en charge."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "Horodatage photo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "Ajoute sur les photos enregistr\u00e9es les d\u00e9tails choisis"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "Mod\u00e8le de t\u00e9l\u00e9phone"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "Date"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "Heure"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Nom du Look"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "Format de date"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "Par d\u00e9faut du syst\u00e8me"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (JJ/MM/AA)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (MM/JJ/AA)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (AAAA-MM-JJ)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 d\u00e9c. 2026 (JJ Mmm AAAA)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "Utilise le format de date complet par d\u00e9faut de l\u2019appareil."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "Format court jour/mois/ann\u00e9e (ex. 10/12/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "Format court mois/jour/ann\u00e9e (ex. 12/10/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "Format ISO ann\u00e9e-mois-jour (ex. 2026-12-10)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "Format compact jour, mois et ann\u00e9e (ex. 10 d\u00e9c. 2026)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "Signature personnalis\u00e9e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "Nom ou signature facultative \u00e0 la fin"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "\u00c0 propos"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_de(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "Fotobetrachter"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "App ausw\u00e4hlen, die Fotos und Videos aus der Kamera-Vorschau \u00f6ffnet"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "Maximale Displayhelligkeit"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "Stellt die Bildschirmhelligkeit im Sucher auf 100% f\u00fcr pr\u00e4zise Vorschau bei wenig Licht"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "Erweiterte Fotoeinstellungen"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "JPEG-Qualit\u00e4t"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "Maximal (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "Hoch (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "Kamerastandard (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "Erh\u00e4lt die meisten Details und ben\u00f6tigt am meisten Speicher."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "Erh\u00e4lt mehr Details bei kleinerer Datei als Maximal."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "Verwendet die \u00fcblichen JPEG-Einstellungen der Kamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "Foto-Rauschunterdr\u00fcckung"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "Kamerastandard"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "Leicht"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "Aus"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "Verwendet die \u00fcbliche Gl\u00e4ttung der Kamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "Gl\u00e4ttet Rauschen leicht bei Erhalt der Kanten. Deaktiviert ML-Rauschmodelle, was die Qualit\u00e4t mindern kann."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "Erh\u00e4lt mehr Textur, deaktiviert aber ML-Modelle. Rauschen kann deutlich st\u00e4rker sichtbar sein."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "Foto-Sch\u00e4rfe"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "Nat\u00fcrlich"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "Weich"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "Verwendet die \u00fcbliche Sch\u00e4rfung der Kamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "Weicht harte Konturen leicht auf."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "Weicht harte Konturen f\u00fcr einen sanfteren Look auf."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "Mehr Zoom-Optionen bei 1\u00d7"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "Tippe erneut auf 1\u00d7, um zwischen drei Brennweiten (24, 28 und 35 mm) zu wechseln."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "Unkomprimiertes RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "Speichert gr\u00f6\u00dfere, unkomprimierte DNG-Dateien statt komprimierter Dateien (bei aktiver RAW-Aufnahme)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "Separater Ordner f\u00fcr RAW-Fotos"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "Speichert RAW-Fotos in Pictures/Raw zur getrennten Verwaltung."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "Erweiterte Videoeinstellungen"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "Video-Sch\u00e4rfe"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "Schnell"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "Verwendet den schnelleren Sch\u00e4rfemodus der Kamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "Deaktiviert zus\u00e4tzliche Sch\u00e4rfung, sofern unterst\u00fctzt."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "Video-Rauschunterdr\u00fcckung"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "Verwendet den schnelleren Gl\u00e4ttungsmodus der Kamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "Deaktiviert zus\u00e4tzliche Gl\u00e4ttung, sofern unterst\u00fctzt. Korn kann sichtbarer sein."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "Videoqualit\u00e4t"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "Hoch"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "Ultra"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "Verwendet die \u00fcbliche Aufnahmequalit\u00e4t und Dateigr\u00f6\u00dfe."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "Erh\u00e4lt mehr Bewegungsdetails und ben\u00f6tigt mehr Speicher."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "Verwendet die h\u00f6chste verf\u00fcgbare Qualit\u00e4t und den meisten Speicher."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "Videostabilisierung"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "Nur Objektiv"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "Verwendet den in der Kamera gew\u00e4hlten Stabilisierungsmodus."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "Nutzt nur die Linse zur Verwacklungsreduzierung, sofern unterst\u00fctzt."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "Deaktiviert die Verwacklungsreduzierung, sofern unterst\u00fctzt."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "Foto-Zeitstempel"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "Stempelt gew\u00e4hlte Details auf gespeicherte Fotos"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "Telefonmodell"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "Datum"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "Uhrzeit"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Look-Name"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "Datumsformat"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "Systemstandard"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (TT/MM/JJ)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (MM/TT/JJ)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (JJJJ-MM-TT)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 Dez 2026 (TT Mon JJJJ)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "Verwendet das vollst\u00e4ndige Standard-Datumsformat des Ger\u00e4ts."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "Kurzes Format Tag/Monat/Jahr (z. B. 10/12/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "Kurzes Format Monat/Tag/Jahr (z. B. 12/10/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "ISO-Format Jahr-Monat-Tag (z. B. 2026-12-10)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "Kompaktes Format Tag, Monat und Jahr (z. B. 10 Dez 2026)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "Benutzerdefinierte Signatur"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "Optionaler Name oder Signatur am Ende"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "\u00dcber"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_pt(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "Visualizador de fotos"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "Escolha o app que abre fotos e v\u00eddeos pela miniatura da c\u00e2mera"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "Brilho m\u00e1ximo da tela"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "Define o brilho da tela em 100% no visor para pr\u00e9-visualiza\u00e7\u00e3o precisa em baixa luz"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "Configura\u00e7\u00f5es avan\u00e7adas de foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "Qualidade JPEG"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "M\u00e1xima (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "Alta (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "Padr\u00e3o da c\u00e2mera (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "Mant\u00e9m o m\u00e1ximo de detalhes e usa mais armazenamento."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "Mant\u00e9m mais detalhes com arquivo menor que o M\u00e1ximo."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "Usa as configura\u00e7\u00f5es JPEG habituais da c\u00e2mera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "Redu\u00e7\u00e3o de ru\u00eddo na foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "Padr\u00e3o da c\u00e2mera"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "Leve"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "Desativada"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "Usa a suaviza\u00e7\u00e3o habitual da c\u00e2mera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "Suaviza levemente o ru\u00eddo preservando bordas. Desativa modelos ML, podendo reduzir a qualidade."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "Mant\u00e9m mais textura, mas desativa modelos ML. O ru\u00eddo fica mais vis\u00edvel, especialmente no escuro."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "Nitidez da foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "Natural"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "Suave"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "Usa a nitidez habitual da c\u00e2mera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "Suaviza levemente contornos fortes."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "Suaviza contornos para um visual mais gentil."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "Mais op\u00e7\u00f5es de zoom em 1\u00d7"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "Toque em 1\u00d7 novamente para alternar entre tr\u00eas enquadramentos (24, 28 e 35 mm)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "RAW sem compress\u00e3o"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "Salva arquivos DNG sem compress\u00e3o maiores quando ativado (com captura RAW ativa)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "Pasta separada para fotos RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "Salva fotos RAW em Pictures/Raw para gerenci\u00e1-las separadamente."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "Configura\u00e7\u00f5es avan\u00e7adas de v\u00eddeo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "Nitidez do v\u00eddeo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "R\u00e1pida"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "Usa o modo de nitidez mais r\u00e1pido da c\u00e2mera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "Desativa nitidez adicional quando suportado."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "Redu\u00e7\u00e3o de ru\u00eddo do v\u00eddeo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "Usa o modo de suaviza\u00e7\u00e3o mais r\u00e1pido da c\u00e2mera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "Desativa suaviza\u00e7\u00e3o adicional quando suportado. A granula\u00e7\u00e3o pode ficar mais vis\u00edvel."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "Qualidade do v\u00eddeo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "Alta"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "Ultra"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "Usa a qualidade de grava\u00e7\u00e3o e tamanho de arquivo habituais."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "Mant\u00e9m mais detalhes em movimento e usa mais armazenamento."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "Usa a maior qualidade dispon\u00edvel e o m\u00e1ximo de armazenamento."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "Estabiliza\u00e7\u00e3o de v\u00eddeo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "Somente lente"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "Usa o modo de estabiliza\u00e7\u00e3o selecionado na c\u00e2mera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "Usa a lente para reduzir trepida\u00e7\u00e3o quando suportado."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "Desativa a redu\u00e7\u00e3o de trepida\u00e7\u00e3o quando suportado."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "Carimbo de data/hora na foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "Estampa nas fotos salvas os detalhes escolhidos"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "Modelo do telefone"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "Data"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "Hora"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Nome do Look"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "Formato da data"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "Padr\u00e3o do sistema"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (DD/MM/AA)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (MM/DD/AA)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (AAAA-MM-DD)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 dez 2026 (DD M\u00eas AAAA)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "Usa o formato de data completo padr\u00e3o do dispositivo."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "Formato curto dia/m\u00eas/ano (ex. 10/12/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "Formato curto m\u00eas/dia/ano (ex. 12/10/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "Formato ISO ano-m\u00eas-dia (ex. 2026-12-10)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "Formato compacto dia, m\u00eas e ano (ex. 10 dez 2026)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "Assinatura personalizada"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "Nome ou assinatura opcional no final"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "Sobre"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_zh(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "\u7167\u7247\u67e5\u770b\u5668"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "\u9009\u62e9\u4ece\u76f8\u673a\u7f29\u7565\u56fe\u6253\u5f00\u7167\u7247\u548c\u89c6\u9891\u7684\u5e94\u7528"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "\u6700\u5927\u5c4f\u5e55\u4eae\u5ea6"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "\u5728\u53d6\u666f\u5668\u4e2d\u5c06\u5c4f\u5e55\u80cc\u5149\u8bbe\u4e3a 100%\uff0c\u4ee5\u5728\u5f31\u5149\u4e0b\u51c6\u786e\u9884\u89c8\u66dd\u5149"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "\u9ad8\u7ea7\u7167\u7247\u8bbe\u7f6e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "JPEG \u753b\u8d28"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "\u6700\u9ad8 (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "\u9ad8 (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "\u76f8\u673a\u9ed8\u8ba4 (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "\u4fdd\u7559\u6700\u591a\u7ec6\u8282\uff0c\u5360\u7528\u6700\u591a\u5b58\u50a8\u7a7a\u95f4\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "\u4fdd\u7559\u8f83\u591a\u7ec6\u8282\uff0c\u6587\u4ef6\u6bd4\u6700\u9ad8\u753b\u8d28\u66f4\u5c0f\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "\u4f7f\u7528\u76f8\u673a\u9ed8\u8ba4\u7684 JPEG \u8bbe\u7f6e\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "\u7167\u7247\u964d\u566a"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "\u76f8\u673a\u9ed8\u8ba4"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "\u8f7b\u5ea6"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "\u5173\u95ed"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "\u4f7f\u7528\u76f8\u673a\u5e38\u89c4\u7684\u5e73\u6ed1\u5904\u7406\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "\u8f7b\u5ea6\u5e73\u6ed1\u566a\u70b9\u5e76\u4fdd\u7559\u8fb9\u7f18\u3002\u4f1a\u7981\u7528 ML \u964d\u566a\u6a21\u578b\uff0c\u53ef\u80fd\u964d\u4f4e\u6210\u7247\u753b\u8d28\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "\u4fdd\u7559\u66f4\u591a\u7eb9\u7406\uff0c\u4f46\u4f1a\u7981\u7528 ML \u964d\u566a\u6a21\u578b\u3002\u566a\u70b9\u53ef\u80fd\u66f4\u660e\u663e\u4e14\u753b\u8d28\u4e0b\u964d\uff0c\u5c24\u5176\u5728\u5f31\u5149\u4e0b\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "\u7167\u7247\u9510\u5ea6"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "\u81ea\u7136"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "\u67d4\u548c"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "\u4f7f\u7528\u76f8\u673a\u5e38\u89c4\u7684\u9510\u5316\u5904\u7406\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "\u7a0d\u5fae\u67d4\u5316\u751f\u786c\u8f6e\u5ed3\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "\u67d4\u5316\u8f6e\u5ed3\uff0c\u5448\u73b0\u66f4\u6e29\u548c\u7684\u89c2\u611f\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "1\u00d7 \u66f4\u591a\u53d8\u7126\u9009\u9879"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "\u518d\u6b21\u70b9\u6309 1\u00d7 \u53ef\u5728\u4e09\u79cd\u7126\u6bb5\uff0824\u300128 \u548c 35 mm\uff09\u95f4\u5207\u6362\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "\u672a\u538b\u7f29 RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "\u5f00\u542f\u65f6\u4fdd\u5b58\u8f83\u5927\u7684\u672a\u538b\u7f29 DNG \u6587\u4ef6\uff0c\u5173\u95ed\u65f6\u4fdd\u5b58\u538b\u7f29\u6587\u4ef6\uff08\u9700\u5f00\u542f RAW \u62cd\u6444\uff09\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "RAW \u7167\u7247\u5355\u72ec\u6587\u4ef6\u5939"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "\u5c06 RAW \u7167\u7247\u4fdd\u5b58\u5728 Pictures/Raw \u4ee5\u4fbf\u5355\u72ec\u7ba1\u7406\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "\u9ad8\u7ea7\u89c6\u9891\u8bbe\u7f6e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "\u89c6\u9891\u9510\u5ea6"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "\u5feb\u901f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "\u4f7f\u7528\u76f8\u673a\u66f4\u5feb\u7684\u9510\u5316\u6a21\u5f0f\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "\u5728\u652f\u6301\u7684\u60c5\u51b5\u4e0b\u5173\u95ed\u989d\u5916\u9510\u5316\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "\u89c6\u9891\u964d\u566a"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "\u4f7f\u7528\u76f8\u673a\u66f4\u5feb\u7684\u5e73\u6ed1\u6a21\u5f0f\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "\u5728\u652f\u6301\u7684\u60c5\u51b5\u4e0b\u5173\u95ed\u989d\u5916\u5e73\u6ed1\uff0c\u9897\u7c92\u611f\u53ef\u80fd\u66f4\u660e\u663e\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "\u89c6\u9891\u753b\u8d28"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "\u9ad8"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "\u6781\u9ad8"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "\u4f7f\u7528\u76f8\u673a\u5e38\u89c4\u7684\u5f55\u5236\u753b\u8d28\u548c\u6587\u4ef6\u5927\u5c0f\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "\u5728\u8fd0\u52a8\u753b\u9762\u4e2d\u4fdd\u7559\u66f4\u591a\u7ec6\u8282\uff0c\u5360\u7528\u66f4\u591a\u7a7a\u95f4\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "\u4f7f\u7528\u53ef\u7528\u7684\u6700\u9ad8\u753b\u8d28\u8bbe\u7f6e\uff0c\u5360\u7528\u6700\u591a\u5b58\u50a8\u7a7a\u95f4\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "\u89c6\u9891\u9632\u6296"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "\u4ec5\u955c\u5934\u9632\u6296"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "\u4f7f\u7528\u76f8\u673a\u4e2d\u9009\u62e9\u7684\u9632\u6296\u6a21\u5f0f\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "\u5728\u652f\u6301\u7684\u60c5\u51b5\u4e0b\u4ec5\u4f7f\u7528\u5149\u5b66\u955c\u5934\u51cf\u8f7b\u6296\u52a8\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "\u5728\u652f\u6301\u7684\u60c5\u51b5\u4e0b\u5173\u95ed\u9632\u6296\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "\u7167\u7247\u65f6\u95f4\u6233"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "\u5728\u4fdd\u5b58\u7684\u7167\u7247\u4e0a\u6dfb\u52a0\u60a8\u9009\u62e9\u7684\u4fe1\u606f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "\u624b\u673a\u578b\u53f7"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "\u65e5\u671f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "\u65f6\u95f4"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Look \u540d\u79f0"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "\u65e5\u671f\u683c\u5f0f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "\u7cfb\u7edf\u9ed8\u8ba4"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (\u65e5/\u6708/\u5e74)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (\u6708/\u65e5/\u5e74)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (\u5e74-\u6708-\u65e5)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 Dec 2026 (\u65e5 \u6708 \u5e74)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "\u4f7f\u7528\u8bbe\u5907\u9ed8\u8ba4\u7684\u5b8c\u6574\u65e5\u671f\u683c\u5f0f\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "\u77ed\u65e5/\u6708/\u5e74\u683c\u5f0f\uff08\u4f8b\u5982 10/12/26\uff09\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "\u77ed\u6708/\u65e5/\u5e74\u683c\u5f0f\uff08\u4f8b\u5982 12/10/26\uff09\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "ISO \u5e74-\u6708-\u65e5\u683c\u5f0f\uff08\u4f8b\u5982 2026-12-10\uff09\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "\u7d27\u51d1\u65e5\u3001\u6708\u3001\u5e74\u683c\u5f0f\uff08\u4f8b\u5982 10 Dec 2026\uff09\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "\u81ea\u5b9a\u4e49\u7b7e\u540d"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "\u672b\u5c3e\u53ef\u9009\u540d\u79f0\u6216\u7b7e\u540d"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "\u5173\u4e8e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_ja(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "\u30d5\u30a9\u30c8\u30d3\u30e5\u30fc\u30a2\u30fc"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "\u30ab\u30e1\u30e9\u306e\u30b5\u30e0\u30cd\u30a4\u30eb\u304b\u3089\u5199\u771f\u3084\u52d5\u753b\u3092\u958b\u304f\u30a2\u30d7\u30ea\u3092\u9078\u629e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "\u753b\u9762\u8f1d\u5ea6\u3092\u6700\u5927\u306b\u3059\u308b"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "\u6697\u6240\u3067\u6b63\u78ba\u306b\u9732\u51fa\u3092\u78ba\u8a8d\u3067\u304d\u308b\u3088\u3046\u30d5\u30a1\u30a4\u30f3\u30c0\u30fc\u306e\u8f1d\u5ea6\u3092100%\u306b\u3057\u307e\u3059"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "\u9ad8\u5ea6\u306a\u5199\u771f\u8a2d\u5b9a"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "JPEG \u753b\u8cea"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "\u6700\u9ad8 (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "\u9ad8 (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "\u30ab\u30e1\u30e9\u6a19\u6e96 (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "\u6700\u5927\u9650\u306e\u30c7\u30a3\u30c6\u30fc\u30eb\u3092\u4fdd\u3061\u3001\u30b9\u30c8\u30ec\u30fc\u30b8\u3092\u6700\u5927\u9650\u4f7f\u7528\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "\u6700\u9ad8\u3088\u308a\u5c0f\u3055\u3044\u30d5\u30a1\u30a4\u30eb\u3067\u591a\u304f\u306e\u30c7\u30a3\u30c6\u30fc\u30eb\u3092\u4fdd\u3061\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "\u30ab\u30e1\u30e9\u901a\u5e38\u306e JPEG \u8a2d\u5b9a\u3092\u4f7f\u7528\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "\u5199\u771f\u30ce\u30a4\u30ba\u4f4e\u6e1b"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "\u30ab\u30e1\u30e9\u6a19\u6e96"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "\u5f31"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "\u30aa\u30d5"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "\u30ab\u30e1\u30e9\u901a\u5e38\u306e\u5e73\u6ed1\u5316\u3092\u4f7f\u7528\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "\u8f2a\u90ed\u3092\u4fdd\u3061\u3064\u3064\u8efd\u304f\u30ce\u30a4\u30ba\u3092\u6291\u3048\u307e\u3059\u3002ML \u30ce\u30a4\u30ba\u9664\u53bb\u304c\u7121\u52b9\u306b\u306a\u308a\u753b\u8cea\u304c\u4f4e\u4e0b\u3059\u308b\u5834\u5408\u304c\u3042\u308a\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "\u8cea\u611f\u3092\u6b8b\u3057\u307e\u3059\u304c ML \u30e2\u30c7\u30eb\u304c\u7121\u52b9\u306b\u306a\u308a\u307e\u3059\u3002\u7279\u306b\u6697\u6240\u3067\u30ce\u30a4\u30ba\u304c\u76ee\u7acb\u3061\u753b\u8cea\u304c\u4f4e\u4e0b\u3059\u308b\u5834\u5408\u304c\u3042\u308a\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "\u5199\u771f\u30b7\u30e3\u30fc\u30d7\u30cd\u30b9"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "\u30ca\u30c1\u30e5\u30e9\u30eb"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "\u30bd\u30d5\u30c8"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "\u30ab\u30e1\u30e9\u901a\u5e38\u306e\u30b7\u30e3\u30fc\u30d7\u51e6\u7406\u3092\u4f7f\u7528\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "\u786c\u3044\u8f2a\u90ed\u3092\u308f\u305a\u304b\u306b\u548c\u3089\u3052\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "\u8f2a\u90ed\u3092\u548c\u3089\u3052\u3066\u67d4\u3089\u304b\u3044\u5370\u8c61\u306b\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "1\u00d7 \u3067\u30ba\u30fc\u30e0\u9078\u629e\u80a2\u3092\u5897\u3084\u3059"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "1\u00d7 \u3092\u518d\u5ea6\u30bf\u30c3\u30d7\u3057\u3066 3 \u3064\u306e\u753b\u89d2 (24\u300128\u300135 mm) \u3092\u5207\u308a\u66ff\u3048\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "\u975e\u5727\u7e2e RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "\u30aa\u30f3\u3067\u5927\u5bb9\u91cf\u306e\u975e\u5727\u7e2e DNG\u3001\u30aa\u30d5\u3067\u5727\u7e2e DNG \u3092\u4fdd\u5b58\u3057\u307e\u3059 (RAW \u64ae\u5f71\u6709\u52b9\u6642)\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "RAW \u5199\u771f\u7528\u306e\u5225\u30d5\u30a9\u30eb\u30c0"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "RAW \u5199\u771f\u3092 Pictures/Raw \u306b\u4fdd\u5b58\u3057\u3066\u500b\u5225\u306b\u7ba1\u7406\u3067\u304d\u308b\u3088\u3046\u306b\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "\u9ad8\u5ea6\u306a\u52d5\u753b\u8a2d\u5b9a"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "\u52d5\u753b\u30b7\u30e3\u30fc\u30d7\u30cd\u30b9"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "\u9ad8\u901f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "\u30ab\u30e1\u30e9\u306e\u9ad8\u901f\u30b7\u30e3\u30fc\u30d7\u30e2\u30fc\u30c9\u3092\u4f7f\u7528\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "\u5bfe\u5fdc\u6642\u306b\u8ffd\u52a0\u306e\u30b7\u30e3\u30fc\u30d7\u51e6\u7406\u3092\u30aa\u30d5\u306b\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "\u52d5\u753b\u30ce\u30a4\u30ba\u4f4e\u6e1b"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "\u30ab\u30e1\u30e9\u306e\u9ad8\u901f\u5e73\u6ed1\u5316\u30e2\u30fc\u30c9\u3092\u4f7f\u7528\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "\u5bfe\u5fdc\u6642\u306b\u8ffd\u52a0\u306e\u5e73\u6ed1\u5316\u3092\u30aa\u30d5\u306b\u3057\u307e\u3059\u3002\u7c92\u72b6\u611f\u304c\u76ee\u7acb\u3064\u5834\u5408\u304c\u3042\u308a\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "\u52d5\u753b\u753b\u8cea"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "\u9ad8"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "\u30a6\u30eb\u30c8\u30e9"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "\u30ab\u30e1\u30e9\u901a\u5e38\u306e\u9332\u753b\u753b\u8d28\u3068\u30d5\u30a1\u30a4\u30eb\u30b5\u30a4\u30ba\u3092\u4f7f\u7528\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "\u52d5\u304d\u306e\u3042\u308b\u30b7\u30fc\u30f3\u3067\u30c7\u30a3\u30c6\u30fc\u30eb\u3092\u4fdd\u3061\u3001\u30b9\u30c8\u30ec\u30fc\u30b8\u3092\u591a\u304f\u4f7f\u7528\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "\u5229\u7528\u53ef\u80fd\u306a\u6700\u9ad8\u753b\u8cea\u8a2d\u5b9a\u3092\u4f7f\u7528\u3057\u3001\u30b9\u30c8\u30ec\u30fc\u30b8\u3092\u6700\u5927\u9650\u4f7f\u7528\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "\u52d5\u753b\u624b\u3076\u308c\u88dc\u6b63"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "\u30ec\u30f3\u30ba\u306e\u307f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "\u30ab\u30e1\u30e9\u3067\u9078\u629e\u3055\u308c\u305f\u624b\u3076\u308c\u88dc\u6b63\u30e2\u30fc\u30c9\u3092\u4f7f\u7528\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "\u5bfe\u5fdc\u6642\u306b\u30ec\u30f3\u30ba\u306e\u307f\u3067\u624b\u3076\u308c\u3092\u8efd\u6e1b\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "\u5bfe\u5fdc\u6642\u306b\u624b\u3076\u308c\u88dc\u6b63\u3092\u30aa\u30d5\u306b\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "\u5199\u771f\u30bf\u30a4\u30e0\u30b9\u30bf\u30f3\u30d7"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "\u4fdd\u5b58\u3055\u308c\u308b\u5199\u771f\u306b\u9078\u629e\u3057\u305f\u60c5\u5831\u3092\u5370\u5b57\u3057\u307e\u3059"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "\u7aef\u672b\u30e2\u30c7\u30eb"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "\u65e5\u4ed8"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "\u6642\u523b"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Look \u540d"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "\u65e5\u4ed8\u5f62\u5f0f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "\u30b7\u30b9\u30c6\u30e0\u6a19\u6e96"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (\u65e5/\u6708/\u5e74)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (\u6708/\u65e5/\u5e74)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (\u5e74-\u6708-\u65e5)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 Dec 2026 (\u65e5 \u6708 \u5e74)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "\u7aef\u672b\u6a19\u6e96\u306e\u5b8c\u5168\u306a\u65e5\u4ed8\u5f62\u5f0f\u3092\u4f7f\u7528\u3057\u307e\u3059\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "\u77ed\u7e2e \u65e5/\u6708/\u5e74 \u5f62\u5f0f (\u4f8b: 10/12/26)\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "\u77ed\u7e2e \u6708/\u65e5/\u5e74 \u5f62\u5f0f (\u4f8b: 12/10/26)\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "ISO \u5e74-\u6708-\u65e5 \u5f62\u5f0f (\u4f8b: 2026-12-10)\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "\u30b3\u30f3\u30d1\u30af\u30c8\u306a\u65e5\u30fb\u6708\u30fb\u5e74\u5f62\u5f0f (\u4f8b: 10 Dec 2026)\u3002"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "\u30ab\u30b9\u30bf\u30e0\u7f72\u540d"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "\u672b\u5c3e\u306b\u4efb\u610f\u306e\u540d\u524d\u307e\u305f\u306f\u7f72\u540d"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "\u3053\u306e\u30a2\u30d7\u30ea\u306b\u3064\u3044\u3066"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_ko(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "\uc0ac\uc9c4 \ubdf0\uc5b4"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "\uce74\uba54\ub77c \uc378\ub124\uc77c\uc5d0\uc11c \uc0ac\uc9c4\uacfc \ub3d9\uc601\uc0c1\uc744 \uc5f4 \uc571 \uc120\ud0dd"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "\ucd5c\ub300 \ud654\uba74 \ubc1d\uae30"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "\uc800\uc870\ub3c4\uc5d0\uc11c \uc815\ud655\ud55c \ub178\ucd9c \ubbf8\ub9ac\ubcf4\uae30\ub97c \uc704\ud574 \ubdf0\ud30c\uc778\ub354 \ubc1d\uae30\ub97c 100%\ub85c \uc124\uc815"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "\uace0\uae09 \uc0ac\uc9c4 \uc124\uc815"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "JPEG \ud488\uc9c8"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "\ucd5c\ub300 (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "\ub192\uc74c (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "\uce74\uba54\ub77c \uae30\ubcf8 (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "\uac00\uc7a5 \ub9ce\uc740 \ub514\ud14c\uc77c\uc744 \uc720\uc9c0\ud558\uba70 \uc800\uc7a5 \uacf5\uac04\uc744 \uac00\uc7a5 \ub9ce\uc774 \uc0ac\uc6a9\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "\ucd5c\ub300\ubcf4\ub2e4 \uc791\uc740 \ud30c\uc77c \ud06c\uae30\ub85c \ub354 \ub9ce\uc740 \ub514\ud14c\uc77c\uc744 \uc720\uc9c0\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "\uce74\uba54\ub77c\uc758 \uae30\ubcf8 JPEG \uc124\uc815\uc744 \uc0ac\uc6a9\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "\uc0ac\uc9c4 \ub178\uc774\uc988 \uac10\uc18c"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "\uce74\uba54\ub77c \uae30\ubcf8"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "\uc57d\ud558\uac8c"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "\ub044\uae30"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "\uce74\uba54\ub77c\uc758 \uae30\ubcf8 \ubd80\ub4dc\ub7ec\uc6b4 \ubcf4\uc815\uc744 \uc0ac\uc6a9\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "\uacbd\uacc4\ub97c \uc720\uc9c0\ud558\uba70 \ub178\uc774\uc988\ub97c \uc57d\ud558\uac8c \uc644\ud654\ud569\ub2c8\ub2e4. ML \ub178\uc774\uc988 \uc81c\uac70\uac00 \ube44\ud65c\uc131\ud654\ub418\uc5b4 \ud654\uc9c8\uc774 \uc800\ud558\ub420 \uc218 \uc788\uc2b5\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "\uc9c8\uac10\uc744 \ub354 \uc720\uc9c0\ud558\uc9c0\ub9cc ML \ubaa8\ub378\uc774 \ube44\ud65c\uc131\ud654\ub429\ub2c8\ub2e4. \uc800\uc870\ub3c4\uc5d0\uc11c \ub178\uc774\uc988\uac00 \ub354 \ub450\ub4dc\ub7ec\uc9c0\uace0 \ud654\uc9c8\uc774 \uc800\ud558\ub420 \uc218 \uc788\uc2b5\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "\uc0ac\uc9c4 \uc120\uba85\ub3c4"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "\uc790\uc5f0\uc2a4\ub7fd\uac8c"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "\ubd80\ub4dc\ub7fd\uac8c"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "\uce74\uba54\ub77c\uc758 \uae30\ubcf8 \uc120\uba85\ub3c4\ub97c \uc0ac\uc6a9\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "\uac15\ud55c \uc724\uacfd\uc120\uc744 \uc0b4\uc9dd \ubd80\ub4dc\ub7fd\uac8c \ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "\ubd80\ub4dc\ub7ec\uc6b4 \ub290\ub08c\uc744 \uc704\ud574 \uc724\uacfd\uc120\uc744 \uc644\ud654\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "1\u00d7\uc5d0\uc11c \ucd94\uac00 \uc90c \uc120\ud0dd"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "1\u00d7\ub97c \ub2e4\uc2dc \ud0ed\ud558\uc5ec \uc138 \uac00\uc9c0 \ud654\uac01(24, 28, 35 mm) \uac04\uc5d0 \uc804\ud658\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "\ubb34\uc555\ucd95 RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "\ucf1c\uba74 \ub354 \ud070 \ubb34\uc555\ucd95 DNG \ud30c\uc77c\uc744, \ub044\uba74 \uc555\ucd95 \ud30c\uc77c\uc744 \uc800\uc7a5\ud569\ub2c8\ub2e4(RAW \ucd2c\uc601 \uc2dc \uc801\uc6a9)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "RAW \uc0ac\uc9c4 \ubcc4\ub3c4 \ud3f4\ub354"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "RAW \uc0ac\uc9c4\uc744 Pictures/Raw\uc5d0 \uc800\uc7a5\ud558\uc5ec \ub530\ub85c \uad00\ub9ac\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "\uace0\uae09 \ub3d9\uc601\uc0c1 \uc124\uc815"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "\ub3d9\uc601\uc0c1 \uc120\uba85\ub3c4"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "\ube60\ub984"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "\uce74\uba54\ub77c\uc758 \ube60\ub978 \uc120\uba85\ub3c4 \ubaa8\ub4dc\ub97c \uc0ac\uc6a9\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "\uc9c0\uc6d0\ub418\ub294 \uacbd\uc6b0 \ucd94\uac00 \uc120\uba85\ub3c4 \ucc98\ub9ac\ub97c \ub055\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "\ub3d9\uc601\uc0c1 \ub178\uc774\uc988 \uac10\uc18c"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "\uce74\uba54\ub77c\uc758 \ube60\ub978 \ubd80\ub4dc\ub7ec\uc6b4 \ubcf4\uc815 \ubaa8\ub4dc\ub97c \uc0ac\uc6a9\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "\uc9c0\uc6d0\ub418\ub294 \uacbd\uac00 \ucd94\uac00 \uc644\ud654\ub97c \ub055\ub2c8\ub2e4. \uc785\uc790\uac10\uc774 \ub354 \ubcf4\uc77c \uc218 \uc788\uc2b5\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "\ub3d9\uc601\uc0c1 \ud488\uc9c8"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "\ub192\uc74c"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "\uc6b8\ud2b8\ub77c"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "\uce74\uba54\ub77c\uc758 \uae30\ubcf8 \ub179\ud654 \ud488\uc9c8\uacfc \ud30c\uc77c \ud06c\uae30\ub97c \uc0ac\uc6a9\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "\uc6c0\uc9c1\uc784 \uc18d \ub514\ud14c\uc77c\uc744 \ub354 \uc720\uc9c0\ud558\uba70 \uc800\uc7a5 \uacf5\uac04\uc744 \ub354 \uc0ac\uc6a9\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "\uc0ac\uc6a9 \uac00\ub2a5\ud55c \ucd5c\uace0 \ud488\uc9c8 \uc124\uc815\uacfc \uac00\uc7a5 \ud070 \uc800\uc7a5 \uacf5\uac04\uc744 \uc0ac\uc6a9\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "\ub3d9\uc601\uc0c1 \ud754\ub4e4\ub9bc \ubcf4\uc815"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "\ub80c\uc988\ub9cc"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "\uce74\uba54\ub77c\uc5d0\uc11c \uc120\ud0dd\ud55c \ud754\ub4e4\ub9bc \ubcf4\uc815 \ubaa8\ub4dc\ub97c \uc0ac\uc6a9\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "\uc9c0\uc6d0\ub418\ub294 \uacbd\uc6b0 \ub80c\uc988\ub9cc \uc0ac\uc6a9\ud558\uc5ec \ud754\ub4e4\ub9bc\uc744 \uc904\uc785\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "\uc9c0\uc6d0\ub418\ub294 \uacbd\uc6b0 \ud754\ub4e4\ub9bc \ubcf4\uc815\uc744 \ub055\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "\uc0ac\uc9c4 \ud0c0\uc784\uc2a4\ud0ec\ud504"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "\uc800\uc7a5\ub41c \uc0ac\uc9c4\uc5d0 \uc120\ud0dd\ud55c \uc815\ubcf4\ub97c \uc2a4\ud0ec\ud504\ub85c \ud45c\uc2dc\ud569\ub2c8\ub2e4"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "\ud734\ub300\ud3f0 \ubaa8\ub378"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "\ub0a0\uc9dc"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "\uc2dc\uac04"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Look \uc774\ub984"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "\ub0a0\uc9dc \ud615\uc2dd"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "\uc2dc\uc2a4\ud15c \uae30\ubcf8\uac12"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (DD/MM/YY)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (MM/DD/YY)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (YYYY-MM-DD)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 Dec 2026 (DD Mon YYYY)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "\uae30\uae30\uc758 \uae30\ubcf8 \uc804\uccb4 \ub0a0\uc9dc \ud615\uc2dd\uc744 \uc0ac\uc6a9\ud569\ub2c8\ub2e4."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "\uc9e7\uc740 \uc77c/\uc6d4/\ub144 \ud615\uc2dd (\uc608: 10/12/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "\uc9e7\uc740 \uc6d4/\uc77c/\ub144 \ud615\uc2dd (\uc608: 12/10/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "ISO \ub144-\uc6d4-\uc77c \ud615\uc2dd (\uc608: 2026-12-10)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "\uac04\uacb0\ud55c \uc77c, \uc6d4, \ub144 \ud615\uc2dd (\uc608: 10 Dec 2026)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "\uc0ac\uc6a9\uc790 \uc9c0\uc815 \uc11c\uba85"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "\ub05d\uc5d0 \ucd94\uac00\ud560 \uc120\ud0dd\uc801 \uc774\ub984 \ub610\ub294 \uc11c\uba85"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "\uc815\ubcf4"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_ru(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "\u041f\u0440\u043e\u0441\u043c\u043e\u0442\u0440 \u0444\u043e\u0442\u043e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "\u0412\u044b\u0431\u0435\u0440\u0438\u0442\u0435 \u043f\u0440\u0438\u043b\u043e\u0436\u0435\u043d\u0438\u0435 \u0434\u043b\u044f \u043e\u0442\u043a\u0440\u044b\u0442\u0438\u044f \u0444\u043e\u0442\u043e \u0438 \u0432\u0438\u0434\u0435\u043e \u0438\u0437 \u043c\u0438\u043d\u0438\u0430\u0442\u044e\u0440\u044b \u043a\u0430\u043c\u0435\u0440\u044b"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "\u041c\u0430\u043a\u0441. \u044f\u0440\u043a\u043e\u0441\u0442\u044c \u044d\u043a\u0440\u0430\u043d\u0430"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "\u0423\u0441\u0442\u0430\u043d\u0430\u0432\u043b\u0438\u0432\u0430\u0435\u0442 \u043f\u043e\u0434\u0441\u0432\u0435\u0442\u043a\u0443 \u043d\u0430 100% \u0432 \u0432\u0438\u0434\u043e\u0438\u0441\u043a\u0430\u0442\u0435\u043b\u0435 \u0434\u043b\u044f \u0442\u043e\u0447\u043d\u043e\u0439 \u043e\u0446\u0435\u043d\u043a\u0438 \u044d\u043a\u0441\u043f\u043e\u0437\u0438\u0446\u0438\u0438 \u0432 \u0442\u0435\u043c\u043d\u043e\u0442\u0435"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "\u0420\u0430\u0441\u0448\u0438\u0440\u0435\u043d\u043d\u044b\u0435 \u043d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 \u0444\u043e\u0442\u043e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "\u041a\u0430\u0447\u0435\u0441\u0442\u0432\u043e JPEG"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "\u041c\u0430\u043a\u0441\u0438\u043c\u0430\u043b\u044c\u043d\u043e\u0435 (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "\u0412\u044b\u0441\u043e\u043a\u043e\u0435 (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "\u041f\u043e \u0443\u043c\u043e\u043b\u0447\u0430\u043d\u0438\u044e (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "\u0421\u043e\u0445\u0440\u0430\u043d\u044f\u0435\u0442 \u043c\u0430\u043a\u0441\u0438\u043c\u0443\u043c \u0434\u0435\u0442\u0430\u043b\u0435\u0439 \u0438 \u0437\u0430\u043d\u0438\u043c\u0430\u0435\u0442 \u0431\u043e\u043b\u044c\u0448\u0435 \u0432\u0441\u0435\u0433\u043e \u043c\u0435\u0441\u0442\u0430."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "\u0421\u043e\u0445\u0440\u0430\u043d\u044f\u0435\u0442 \u0431\u043e\u043b\u044c\u0448\u0435 \u0434\u0435\u0442\u0430\u043b\u0435\u0439 \u043f\u0440\u0438 \u043c\u0435\u043d\u044c\u0448\u0435\u043c \u0440\u0430\u0437\u043c\u0435\u0440\u0435, \u0447\u0435\u043c \u041c\u0430\u043a\u0441\u0438\u043c\u0430\u043b\u044c\u043d\u043e\u0435."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "\u0418\u0441\u043f\u043e\u043b\u044c\u0437\u0443\u0435\u0442 \u043e\u0431\u044b\u0447\u043d\u044b\u0435 \u043d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 JPEG \u043a\u0430\u043c\u0435\u0440\u044b."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "\u0428\u0443\u043c\u043e\u043f\u043e\u0434\u0430\u0432\u043b\u0435\u043d\u0438\u0435 \u0444\u043e\u0442\u043e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "\u041f\u043e \u0443\u043c\u043e\u043b\u0447\u0430\u043d\u0438\u044e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "\u041b\u0451\u0433\u043a\u043e\u0435"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "\u0412\u044b\u043a\u043b."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "\u0418\u0441\u043f\u043e\u043b\u044c\u0437\u0443\u0435\u0442 \u043e\u0431\u044b\u0447\u043d\u043e\u0435 \u0441\u0433\u043b\u0430\u0436\u0438\u0432\u0430\u043d\u0438\u0435 \u043a\u0430\u043c\u0435\u0440\u044b."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "\u041c\u044f\u0433\u043a\u043e \u0441\u0433\u043b\u0430\u0436\u0438\u0432\u0430\u0435\u0442 \u0448\u0443\u043c, \u0441\u043e\u0445\u0440\u0430\u043d\u044f\u044f \u043a\u0440\u0430\u044f. \u041e\u0442\u043a\u043b\u044e\u0447\u0430\u0435\u0442 ML-\u043c\u043e\u0434\u0435\u043b\u0438, \u0447\u0442\u043e \u043c\u043e\u0436\u0435\u0442 \u0441\u043d\u0438\u0437\u0438\u0442\u044c \u043a\u0430\u0447\u0435\u0441\u0442\u0432\u043e."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "\u0421\u043e\u0445\u0440\u0430\u043d\u044f\u0435\u0442 \u0442\u0435\u043a\u0441\u0442\u0443\u0440\u0443, \u043d\u043e \u043e\u0442\u043a\u043b\u044e\u0447\u0430\u0435\u0442 ML-\u043c\u043e\u0434\u0435\u043b\u0438. \u0428\u0443\u043c \u043c\u043e\u0436\u0435\u0442 \u0431\u044b\u0442\u044c \u0437\u0430\u043c\u0435\u0442\u043d\u0435\u0435, \u043e\u0441\u043e\u0431\u0435\u043d\u043d\u043e \u0432 \u0442\u0435\u043c\u043d\u043e\u0442\u0435."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "\u0420\u0435\u0437\u043a\u043e\u0441\u0442\u044c \u0444\u043e\u0442\u043e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "\u0415\u0441\u0442\u0435\u0441\u0442\u0432\u0435\u043d\u043d\u0430\u044f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "\u041c\u044f\u0433\u043a\u0430\u044f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "\u0418\u0441\u043f\u043e\u043b\u044c\u0437\u0443\u0435\u0442 \u043e\u0431\u044b\u0447\u043d\u0443\u044e \u0440\u0435\u0437\u043a\u043e\u0441\u0442\u044c \u043a\u0430\u043c\u0435\u0440\u044b."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "\u0421\u043b\u0435\u0433\u043a\u0430 \u0441\u043c\u044f\u0433\u0447\u0430\u0435\u0442 \u0440\u0435\u0437\u043a\u0438\u0435 \u043a\u043e\u043d\u0442\u0443\u0440\u044b."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "\u0421\u043c\u044f\u0433\u0447\u0430\u0435\u0442 \u043a\u043e\u043d\u0442\u0443\u0440\u044b \u0434\u043b\u044f \u0431\u043e\u043b\u0435\u0435 \u043c\u044f\u0433\u043a\u043e\u0433\u043e \u0432\u0438\u0434\u0430."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "\u0411\u043e\u043b\u044c\u0448\u0435 \u0432\u0430\u0440\u0438\u0430\u043d\u0442\u043e\u0432 \u0437\u0443\u043c\u0430 \u043d\u0430 1\u00d7"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "\u041d\u0430\u0436\u043c\u0438\u0442\u0435 1\u00d7 \u0435\u0449\u0451 \u0440\u0430\u0437 \u0434\u043b\u044f \u043f\u0435\u0440\u0435\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u044f \u043c\u0435\u0436\u0434\u0443 24, 28 \u0438 35 \u043c\u043c."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "RAW \u0431\u0435\u0437 \u0441\u0436\u0430\u0442\u0438\u044f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "\u0421\u043e\u0445\u0440\u0430\u043d\u044f\u0435\u0442 \u0431\u043e\u043b\u044c\u0448\u0438\u0435 \u043d\u0435\u0441\u0436\u0430\u0442\u044b\u0435 DNG \u0432\u043c\u0435\u0441\u0442\u043e \u0441\u0436\u0430\u0442\u044b\u0445 (\u043f\u0440\u0438 \u0432\u043a\u043b\u044e\u0447\u0451\u043d\u043d\u043e\u043c RAW)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "\u041e\u0442\u0434\u0435\u043b\u044c\u043d\u0430\u044f \u043f\u0430\u043f\u043a\u0430 \u0434\u043b\u044f RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "\u0421\u043e\u0445\u0440\u0430\u043d\u044f\u0435\u0442 RAW-\u0444\u043e\u0442\u043e \u0432 Pictures/Raw \u0434\u043b\u044f \u0440\u0430\u0437\u0434\u0435\u043b\u044c\u043d\u043e\u0433\u043e \u0443\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u0438\u044f."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "\u0420\u0430\u0441\u0448\u0438\u0440\u0435\u043d\u043d\u044b\u0435 \u043d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 \u0432\u0438\u0434\u0435\u043e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "\u0420\u0435\u0437\u043a\u043e\u0441\u0442\u044c \u0432\u0438\u0434\u0435\u043e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "\u0411\u044b\u0441\u0442\u0440\u043e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "\u0418\u0441\u043f\u043e\u043b\u044c\u0437\u0443\u0435\u0442 \u0431\u044b\u0441\u0442\u0440\u044b\u0439 \u0440\u0435\u0436\u0438\u043c \u0440\u0435\u0437\u043a\u043e\u0441\u0442\u0438 \u043a\u0430\u043c\u0435\u0440\u044b."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "\u041e\u0442\u043a\u043b\u044e\u0447\u0430\u0435\u0442 \u0434\u043e\u043f\u043e\u043b\u043d\u0438\u0442\u0435\u043b\u044c\u043d\u0443\u044e \u0440\u0435\u0437\u043a\u043e\u0441\u0442\u044c, \u0435\u0441\u043b\u0438 \u043f\u043e\u0434\u0434\u0435\u0440\u0436\u0438\u0432\u0430\u0435\u0442\u0441\u044f."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "\u0428\u0443\u043c\u043e\u043f\u043e\u0434\u0430\u0432\u043b\u0435\u043d\u0438\u0435 \u0432\u0438\u0434\u0435\u043e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "\u0418\u0441\u043f\u043e\u043b\u044c\u0437\u0443\u0435\u0442 \u0431\u044b\u0441\u0442\u0440\u044b\u0439 \u0440\u0435\u0436\u0438\u043c \u0441\u0433\u043b\u0430\u0436\u0438\u0432\u0430\u043d\u0438\u044f \u043a\u0430\u043c\u0435\u0440\u044b."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "\u041e\u0442\u043a\u043b\u044e\u0447\u0430\u0435\u0442 \u0434\u043e\u043f\u043e\u043b\u043d\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0435 \u0441\u0433\u043b\u0430\u0436\u0438\u0432\u0430\u043d\u0438\u0435. \u0417\u0435\u0440\u043d\u043e \u043c\u043e\u0436\u0435\u0442 \u0431\u044b\u0442\u044c \u0437\u0430\u043c\u0435\u0442\u043d\u0435\u0435."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "\u041a\u0430\u0447\u0435\u0441\u0442\u0432\u043e \u0432\u0438\u0434\u0435\u043e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "\u0412\u044b\u0441\u043e\u043a\u043e\u0435"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "\u0423\u043b\u044c\u0442\u0440\u0430"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "\u0418\u0441\u043f\u043e\u043b\u044c\u0437\u0443\u0435\u0442 \u043e\u0431\u044b\u0447\u043d\u043e\u0435 \u043a\u0430\u0447\u0435\u0441\u0442\u0432\u043e \u0437\u0430\u043f\u0438\u0441\u0438 \u0438 \u0440\u0430\u0437\u043c\u0435\u0440 \u0444\u0430\u0439\u043b\u043e\u0432."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "\u0421\u043e\u0445\u0440\u0430\u043d\u044f\u0435\u0442 \u0431\u043e\u043b\u044c\u0448\u0435 \u0434\u0435\u0442\u0430\u043b\u0435\u0439 \u0432 \u0434\u0432\u0438\u0436\u0435\u043d\u0438\u0438 \u0438 \u0437\u0430\u043d\u0438\u043c\u0430\u0435\u0442 \u0431\u043e\u043b\u044c\u0448\u0435 \u043c\u0435\u0441\u0442\u0430."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "\u0418\u0441\u043f\u043e\u043b\u044c\u0437\u0443\u0435\u0442 \u043c\u0430\u043a\u0441\u0438\u043c\u0430\u043b\u044c\u043d\u043e\u0435 \u0434\u043e\u0441\u0442\u0443\u043f\u043d\u043e\u0435 \u043a\u0430\u0447\u0435\u0441\u0442\u0432\u043e \u0438 \u0431\u043e\u043b\u044c\u0448\u0435 \u0432\u0441\u0435\u0433\u043e \u043f\u0430\u043c\u044f\u0442\u0438."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "\u0421\u0442\u0430\u0431\u0438\u043b\u0438\u0437\u0430\u0446\u0438\u044f \u0432\u0438\u0434\u0435\u043e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "\u0422\u043e\u043b\u044c\u043a\u043e \u043e\u043f\u0442\u0438\u043a\u0430"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "\u0418\u0441\u043f\u043e\u043b\u044c\u0437\u0443\u0435\u0442 \u0440\u0435\u0436\u0438\u043c \u0441\u0442\u0430\u0431\u0438\u043b\u0438\u0437\u0430\u0446\u0438\u0438, \u0432\u044b\u0431\u0440\u0430\u043d\u043d\u044b\u0439 \u0432 \u043a\u0430\u043c\u0435\u0440\u0435."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "\u0418\u0441\u043f\u043e\u043b\u044c\u0437\u0443\u0435\u0442 \u0442\u043e\u043b\u044c\u043a\u043e \u043e\u043f\u0442\u0438\u043a\u0443 \u0434\u043b\u044f \u0441\u043d\u0438\u0436\u0435\u043d\u0438\u044f \u0442\u0440\u044f\u0441\u043a\u0438, \u0435\u0441\u043b\u0438 \u043f\u043e\u0434\u0434\u0435\u0440\u0436\u0438\u0432\u0430\u0435\u0442\u0441\u044f."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "\u041e\u0442\u043a\u043b\u044e\u0447\u0430\u0435\u0442 \u0441\u0442\u0430\u0431\u0438\u043b\u0438\u0437\u0430\u0446\u0438\u044e, \u0435\u0441\u043b\u0438 \u043f\u043e\u0434\u0434\u0435\u0440\u0436\u0438\u0432\u0430\u0435\u0442\u0441\u044f."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "\u0412\u0440\u0435\u043c\u0435\u043d\u043d\u0430\u044f \u043c\u0435\u0442\u043a\u0430 \u0444\u043e\u0442\u043e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "\u0414\u043e\u0431\u0430\u0432\u043b\u044f\u0442\u044c \u043d\u0430 \u0441\u043e\u0445\u0440\u0430\u043d\u0451\u043d\u043d\u044b\u0435 \u0444\u043e\u0442\u043e \u0432\u044b\u0431\u0440\u0430\u043d\u043d\u044b\u0435 \u0434\u0430\u043d\u043d\u044b\u0435"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "\u041c\u043e\u0434\u0435\u043b\u044c \u0442\u0435\u043b\u0435\u0444\u043e\u043d\u0430"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "\u0414\u0430\u0442\u0430"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "\u0412\u0440\u0435\u043c\u044f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "\u041d\u0430\u0437\u0432\u0430\u043d\u0438\u0435 Look"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "\u0424\u043e\u0440\u043c\u0430\u0442 \u0434\u0430\u0442\u044b"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "\u041f\u043e \u0443\u043c\u043e\u043b\u0447\u0430\u043d\u0438\u044e \u0441\u0438\u0441\u0442\u0435\u043c\u044b"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (\u0414\u0414/\u041c\u041c/\u0413\u0413)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (\u041c\u041c/\u0414\u0414/\u0413\u0413)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (\u0413\u0413\u0413\u0413-\u041c\u041c-\u0414\u0414)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 \u0434\u0435\u043a 2026 (\u0414\u0414 \u041c\u0435\u0441 \u0413\u0413\u0413\u0413)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "\u0418\u0441\u043f\u043e\u043b\u044c\u0437\u0443\u0435\u0442 \u043f\u043e\u043b\u043d\u044b\u0439 \u0444\u043e\u0440\u043c\u0430\u0442 \u0434\u0430\u0442\u044b \u0443\u0441\u0442\u0440\u043e\u0439\u0441\u0442\u0432\u0430."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "\u041a\u043e\u0440\u043e\u0442\u043a\u0438\u0439 \u0444\u043e\u0440\u043c\u0430\u0442 \u0434\u0435\u043d\u044c/\u043c\u0435\u0441\u044f\u0446/\u0433\u043e\u0434 (\u043d\u0430\u043f\u0440. 10/12/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "\u041a\u043e\u0440\u043e\u0442\u043a\u0438\u0439 \u0444\u043e\u0440\u043c\u0430\u0442 \u043c\u0435\u0441\u044f\u0446/\u0434\u0435\u043d\u044c/\u0433\u043e\u0434 (\u043d\u0430\u043f\u0440. 12/10/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "\u0424\u043e\u0440\u043c\u0430\u0442 ISO \u0433\u043e\u0434-\u043c\u0435\u0441\u044f\u0446-\u0434\u0435\u043d\u044c (\u043d\u0430\u043f\u0440. 2026-12-10)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "\u041a\u043e\u043c\u043f\u0430\u043a\u0442\u043d\u044b\u0439 \u0444\u043e\u0440\u043c\u0430\u0442 \u0434\u0435\u043d\u044c, \u043c\u0435\u0441\u044f\u0446, \u0433\u043e\u0434 (\u043d\u0430\u043f\u0440. 10 \u0434\u0435\u043a 2026)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "\u0421\u0432\u043e\u044f \u043f\u043e\u0434\u043f\u0438\u0441\u044c"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "\u041d\u0435\u043e\u0431\u044f\u0437\u0430\u0442\u0435\u043b\u044c\u043d\u043e\u0435 \u0438\u043c\u044f \u0438\u043b\u0438 \u043f\u043e\u0434\u043f\u0438\u0441\u044c \u0432 \u043a\u043e\u043d\u0446\u0435"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "\u041e \u043f\u0440\u0438\u043b\u043e\u0436\u0435\u043d\u0438\u0438"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_ar(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "\u0639\u0627\u0631\u0636 \u0627\u0644\u0635\u0648\u0631"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "\u0627\u062e\u062a\u0631 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0627\u0644\u0630\u064a \u064a\u0641\u062a\u062d \u0627\u0644\u0635\u0648\u0631 \u0648\u0627\u0644\u0641\u064a\u062f\u064a\u0648 \u0645\u0646 \u0627\u0644\u0635\u0648\u0631\u0629 \u0627\u0644\u0645\u0635\u063a\u0631\u0629"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "\u0623\u0642\u0635\u0649 \u0633\u0637\u0648\u0639 \u0644\u0644\u0634\u0627\u0634\u0629"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "\u064a\u0636\u0628\u0637 \u0625\u0636\u0627\u0621\u0629 \u0627\u0644\u0634\u0627\u0634\u0629 \u0639\u0644\u0649 100% \u0641\u064a \u0645\u062d\u062f\u062f \u0627\u0644\u0645\u0646\u0638\u0631 \u0644\u0645\u0639\u0627\u064a\u0646\u0629 \u062f\u0642\u064a\u0642\u0629 \u0641\u064a \u0627\u0644\u0625\u0636\u0627\u0621\u0629 \u0627\u0644\u0645\u0646\u062e\u0641\u0636\u0629"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "\u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0627\u0644\u0635\u0648\u0631 \u0627\u0644\u0645\u062a\u0642\u062f\u0645\u0629"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "\u062c\u0648\u062f\u0629 JPEG"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "\u0627\u0644\u0642\u0635\u0648\u0649 (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "\u0639\u0627\u0644\u064a\u0629 (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "\u0627\u0641\u062a\u0631\u0627\u0636\u064a \u0627\u0644\u0643\u0627\u0645\u064a\u0631\u0627 (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "\u064a\u062d\u062a\u0641\u0638 \u0628\u0623\u0643\u0628\u0631 \u0642\u062f\u0631 \u0645\u0646 \u0627\u0644\u062a\u0641\u0627\u0635\u064a\u0644 \u0648\u064a\u0633\u062a\u0647\u0644\u0643 \u0623\u0643\u0628\u0631 \u0645\u0633\u0627\u062d\u0629."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "\u064a\u062d\u062a\u0641\u0638 \u0628\u062a\u0641\u0627\u0635\u064a\u0644 \u0623\u0643\u062b\u0631 \u0628\u062d\u062c\u0645 \u0623\u0635\u063a\u0631 \u0645\u0646 \u0627\u0644\u0642\u0635\u0648\u0649."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "\u064a\u0633\u062a\u062e\u062f\u0645 \u0625\u0639\u062f\u0627\u062f\u0627\u062a JPEG \u0627\u0644\u0645\u0639\u062a\u0627\u062f\u0629 \u0644\u0644\u0643\u0627\u0645\u064a\u0631\u0627."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "\u062a\u0642\u0644\u064a\u0644 \u0636\u0648\u0636\u0627\u0621 \u0627\u0644\u0635\u0648\u0631"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "\u0627\u0641\u062a\u0631\u0627\u0636\u064a \u0627\u0644\u0643\u0627\u0645\u064a\u0631\u0627"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "\u062e\u0641\u064a\u0641"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "\u0625\u064a\u0642\u0627\u0641"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "\u064a\u0633\u062a\u062e\u062f\u0645 \u0627\u0644\u062a\u0646\u0639\u064a\u0645 \u0627\u0644\u0645\u0639\u062a\u0627\u062f \u0644\u0644\u0643\u0627\u0645\u064a\u0631\u0627."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "\u064a\u0646\u0639\u0645 \u0627\u0644\u0636\u0648\u0636\u0627\u0621 \u0628\u0644\u0637\u0641 \u0645\u0639 \u062d\u0641\u0638 \u0627\u0644\u062d\u0648\u0627\u0641. \u064a\u0639\u0637\u0644 \u0646\u0645\u0627\u0630\u062c ML \u0645\u0645\u0627 \u0642\u062f \u064a\u0642\u0644\u0644 \u0627\u0644\u062c\u0648\u062f\u0629."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "\u064a\u062d\u062a\u0641\u0638 \u0628\u0627\u0644\u0645\u0644\u0645\u0633 \u0644\u0643\u0646\u0647 \u064a\u0639\u0637\u0644 \u0646\u0645\u0627\u0630\u062c ML. \u0642\u062f \u062a\u0638\u0647\u0631 \u0627\u0644\u0636\u0648\u0636\u0627\u0621 \u0628\u0648\u0636\u0648\u062d \u062e\u0627\u0635\u0629 \u0641\u064a \u0627\u0644\u0638\u0644\u0627\u0645."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "\u062d\u062f\u0629 \u0627\u0644\u0635\u0648\u0631"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "\u0637\u0628\u064a\u0639\u064a"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "\u0646\u0627\u0639\u0645"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "\u064a\u0633\u062a\u062e\u062f\u0645 \u0627\u0644\u062d\u062f\u0629 \u0627\u0644\u0645\u0639\u062a\u0627\u062f\u0629 \u0644\u0644\u0643\u0627\u0645\u064a\u0631\u0627."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "\u064a\u0646\u0639\u0645 \u0627\u0644\u062d\u0648\u0627\u0641 \u0627\u0644\u062d\u0627\u062f\u0629 \u0642\u0644\u064a\u0644\u0627\u064b."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "\u064a\u0646\u0639\u0645 \u0627\u0644\u062d\u0648\u0627\u0641 \u0644\u0645\u0638\u0647\u0631 \u0623\u0643\u062b\u0631 \u0644\u0637\u0641\u0627\u064b."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "\u062e\u064a\u0627\u0631\u0627\u062a \u062a\u0642\u0631\u064a\u0628 \u0623\u0643\u062b\u0631 \u0639\u0646\u062f 1\u00d7"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "\u0627\u0636\u063a\u0637 1\u00d7 \u0645\u0631\u0629 \u0623\u062e\u0631\u0649 \u0644\u0644\u062a\u0628\u062f\u064a\u0644 \u0628\u064a\u0646 \u062b\u0644\u0627\u062b\u0629 \u0625\u0637\u0627\u0631\u0627\u062a (24 \u064828 \u064835 \u0645\u0645)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "RAW \u063a\u064a\u0631 \u0645\u0636\u063a\u0648\u0637"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "\u064a\u062d\u0641\u0638 \u0645\u0644\u0641\u0627\u062a DNG \u063a\u064a\u0631 \u0645\u0636\u063a\u0648\u0637\u0629 \u0623\u0643\u0628\u0631 \u0639\u0646\u062f \u0627\u0644\u062a\u0634\u063a\u064a\u0644 (\u0639\u0646\u062f \u062a\u0641\u0639\u064a\u0644 \u0627\u0644\u062a\u0642\u0627\u0637 RAW)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "\u0645\u062c\u0644\u062f \u0645\u0646\u0641\u0635\u0644 \u0644\u0635\u0648\u0631 RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "\u064a\u062d\u0641\u0638 \u0635\u0648\u0631 RAW \u0641\u064a Pictures/Raw \u0644\u0625\u062f\u0627\u0631\u062a\u0647\u0627 \u0628\u0634\u0643\u0644 \u0645\u0646\u0641\u0635\u0644."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "\u0625\u0639\u062f\u0627\u062f\u0627\u062a \u0627\u0644\u0641\u064a\u062f\u064a\u0648 \u0627\u0644\u0645\u062a\u0642\u062f\u0645\u0629"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "\u062d\u062f\u0629 \u0627\u0644\u0641\u064a\u062f\u064a\u0648"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "\u0633\u0631\u064a\u0639"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "\u064a\u0633\u062a\u062e\u062f\u0645 \u0648\u0636\u0639 \u0627\u0644\u062d\u062f\u0629 \u0627\u0644\u0623\u0633\u0631\u0639 \u0644\u0644\u0643\u0627\u0645\u064a\u0631\u0627."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "\u064a\u0639\u0637\u0644 \u0627\u0644\u062d\u062f\u0629 \u0627\u0644\u0625\u0636\u0627\u0641\u064a\u0629 \u0639\u0646\u062f \u0627\u0644\u062f\u0639\u0645."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "\u062a\u0642\u0644\u064a\u0644 \u0636\u0648\u0636\u0627\u0621 \u0627\u0644\u0641\u064a\u062f\u064a\u0648"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "\u064a\u0633\u062a\u062e\u062f\u0645 \u0648\u0636\u0639 \u0627\u0644\u062a\u0646\u0639\u064a\u0645 \u0627\u0644\u0623\u0633\u0631\u0639 \u0644\u0644\u0643\u0627\u0645\u064a\u0631\u0627."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "\u064a\u0639\u0637\u0644 \u0627\u0644\u062a\u0646\u0639\u064a\u0645 \u0627\u0644\u0625\u0636\u0627\u0641\u064a \u0639\u0646\u062f \u0627\u0644\u062f\u0639\u0645. \u0642\u062f \u064a\u0638\u0647\u0631 \u0627\u0644\u062a\u062d\u0628\u0628 \u0628\u0634\u0643\u0644 \u0623\u0643\u0628\u0631."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "\u062c\u0648\u062f\u0629 \u0627\u0644\u0641\u064a\u062f\u064a\u0648"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "\u0639\u0627\u0644\u064a\u0629"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "\u0641\u0627\u0626\u0642\u0629"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "\u064a\u0633\u062a\u062e\u062f\u0645 \u062c\u0648\u062f\u0629 \u0627\u0644\u062a\u0633\u062c\u064a\u0644 \u0648\u062d\u062c\u0645 \u0627\u0644\u0645\u0644\u0641 \u0627\u0644\u0645\u0639\u062a\u0627\u062f\u064a\u0646."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "\u064a\u062d\u062a\u0641\u0638 \u0628\u062a\u0641\u0627\u0635\u064a\u0644 \u0623\u0643\u062b\u0631 \u0641\u064a \u0627\u0644\u062d\u0631\u0643\u0629 \u0648\u064a\u0633\u062a\u0647\u0644\u0643 \u0645\u0633\u0627\u062d\u0629 \u0623\u0643\u0628\u0631."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "\u064a\u0633\u062a\u062e\u062f\u0645 \u0623\u0639\u0644\u0649 \u062c\u0648\u062f\u0629 \u0645\u062a\u0627\u062d\u0629 \u0648\u0623\u0643\u0628\u0631 \u0645\u0633\u0627\u062d\u0629 \u062a\u062e\u0632\u064a\u0646."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "\u062a\u062b\u0628\u064a\u062a \u0627\u0644\u0641\u064a\u062f\u064a\u0648"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "\u0627\u0644\u0639\u062f\u0633\u0629 \u0641\u0642\u0637"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "\u064a\u0633\u062a\u062e\u062f\u0645 \u0648\u0636\u0639 \u0627\u0644\u062a\u062b\u0628\u064a\u062a \u0627\u0644\u0645\u062d\u062f\u062f \u0641\u064a \u0627\u0644\u0643\u0627\u0645\u064a\u0631\u0627."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "\u064a\u0633\u062a\u062e\u062f\u0645 \u0627\u0644\u0639\u062f\u0633\u0629 \u0644\u062a\u0642\u0644\u064a\u0644 \u0627\u0644\u0627\u0647\u062a\u0632\u0627\u0632 \u0639\u0646\u062f \u0627\u0644\u062f\u0639\u0645."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "\u064a\u0639\u0637\u0644 \u062a\u0642\u0644\u064a\u0644 \u0627\u0644\u0627\u0647\u062a\u0632\u0627\u0632 \u0639\u0646\u062f \u0627\u0644\u062f\u0639\u0645."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "\u0627\u0644\u0637\u0627\u0628\u0639 \u0627\u0644\u0632\u0645\u0646\u064a \u0644\u0644\u0635\u0648\u0631"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "\u0625\u0636\u0627\u0641\u0629 \u0627\u0644\u062a\u0641\u0627\u0635\u064a\u0644 \u0627\u0644\u062a\u064a \u062a\u062e\u062a\u0627\u0631\u0647\u0627 \u0639\u0644\u0649 \u0627\u0644\u0635\u0648\u0631 \u0627\u0644\u0645\u062d\u0641\u0648\u0638\u0629"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "\u0637\u0631\u0627\u0632 \u0627\u0644\u0647\u0627\u062a\u0641"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "\u0627\u0644\u062a\u0627\u0631\u064a\u062e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "\u0627\u0644\u0648\u0642\u062a"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "\u0627\u0633\u0645 Look"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "\u062a\u0646\u0633\u064a\u0642 \u0627\u0644\u062a\u0627\u0631\u064a\u062e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "\u0627\u0641\u062a\u0631\u0627\u0636\u064a \u0627\u0644\u0646\u0638\u0627\u0645"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (DD/MM/YY)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (MM/DD/YY)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (YYYY-MM-DD)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 Dec 2026 (DD Mon YYYY)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "\u064a\u0633\u062a\u062e\u062f\u0645 \u062a\u0646\u0633\u064a\u0642 \u0627\u0644\u062a\u0627\u0631\u064a\u062e \u0627\u0644\u0643\u0627\u0645\u0644 \u0627\u0644\u0627\u0641\u062a\u0631\u0627\u0636\u064a \u0644\u062c\u0647\u0627\u0632\u0643."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "\u062a\u0646\u0633\u064a\u0642 \u0645\u062e\u062a\u0635\u0631 \u064a\u0648\u0645/\u0634\u0647\u0631/\u0633\u0646\u0629 (\u0645\u062b\u0644 10/12/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "\u062a\u0646\u0633\u064a\u0642 \u0645\u062e\u062a\u0635\u0631 \u0634\u0647\u0631/\u064a\u0648\u0645/\u0633\u0646\u0629 (\u0645\u062b\u0644 12/10/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "\u062a\u0646\u0633\u064a\u0642 ISO \u0633\u0646\u0629-\u0634\u0647\u0631-\u064a\u0648\u0645 (\u0645\u062b\u0644 2026-12-10)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "\u062a\u0646\u0633\u064a\u0642 \u0645\u062f\u0645\u062c \u0644\u0644\u064a\u0648\u0645 \u0648\u0627\u0644\u0634\u0647\u0631 \u0648\u0627\u0644\u0633\u0646\u0629 (\u0645\u062b\u0644 10 Dec 2026)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "\u062a\u0648\u0642\u064a\u0639 \u0645\u062e\u0635\u0635"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "\u0627\u0633\u0645 \u0623\u0648 \u062a\u0648\u0642\u064a\u0639 \u0627\u062e\u062a\u064a\u0627\u0631\u064a \u0641\u064a \u0627\u0644\u0646\u0647\u0627\u064a\u0629"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "\u062d\u0648\u0644"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_tr(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "Foto\u011fraf g\u00f6r\u00fcnt\u00fcleyici"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "Kamera k\u00fc\u00e7\u00fck resminden foto\u011fraf ve videolar\u0131 a\u00e7acak uygulamay\u0131 se\u00e7in"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "Maksimum ekran parlakl\u0131\u011f\u0131"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "D\u00fc\u015f\u00fck \u0131\u015f\u0131kta do\u011fru pozlama \u00f6nizlemesi i\u00e7in viz\u00f6rde ekran \u0131\u015f\u0131\u011f\u0131n\u0131 %100 yapar"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "Geli\u015fmi\u015f foto\u011fraf ayarlar\u0131"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "JPEG Kalitesi"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "Maksimum (%100)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "Y\u00fcksek (%98)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "Kamera varsay\u0131lan\u0131 (%95)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "En fazla ayr\u0131nt\u0131y\u0131 korur ve en fazla depolama alan\u0131 kullan\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "Maksimumdan daha k\u00fc\u00e7\u00fck dosya boyutuyla daha fazla ayr\u0131nt\u0131 korur."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "Kameran\u0131n al\u0131\u015f\u0131lm\u0131\u015f JPEG ayarlar\u0131n\u0131 kullan\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "Foto\u011fraf g\u00fcr\u00fclt\u00fc azaltma"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "Kamera varsay\u0131lan\u0131"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "Hafif"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "Kapal\u0131"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "Kameran\u0131n al\u0131\u015f\u0131lm\u0131\u015f yumu\u015fatmas\u0131n\u0131 kullan\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "Kenarlar\u0131 koruyarak g\u00fcr\u00fclt\u00fcy\u00fc hafif\u00e7e yumu\u015fat\u0131r. ML modellerini devre d\u0131\u015f\u0131 b\u0131rak\u0131r ve kaliteyi d\u00fc\u015f\u00fcrebilir."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "Daha fazla doku korur ancak ML modellerini kapat\u0131r. \u00d6zellikle d\u00fc\u015f\u00fck \u0131\u015f\u0131kta g\u00fcr\u00fclt\u00fc artabilir."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "Foto\u011fraf keskinli\u011fi"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "Do\u011fal"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "Yumu\u015fak"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "Kameran\u0131n al\u0131\u015f\u0131lm\u0131\u015f keskinle\u015ftirmesini kullan\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "Sert hatlar\u0131 hafif\u00e7e yumu\u015fat\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "Daha yumu\u015fak bir g\u00f6r\u00fcn\u00fcm i\u00e7in hatlar\u0131 yumu\u015fat\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "1\u00d7 konumunda daha fazla yak\u0131nla\u015ft\u0131rma se\u00e7ene\u011fi"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "\u00dc\u00e7 kadraj (24, 28 ve 35 mm) aras\u0131nda ge\u00e7i\u015f yapmak i\u00e7in 1\u00d7 d\u00fc\u011fmesine tekrar dokunun."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "S\u0131k\u0131\u015ft\u0131r\u0131lmam\u0131\u015f RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "A\u00e7\u0131kken b\u00fcy\u00fck s\u0131k\u0131\u015ft\u0131r\u0131lmam\u0131\u015f DNG, kapal\u0131yken s\u0131k\u0131\u015ft\u0131r\u0131lm\u0131\u015f dosya kaydeder (RAW a\u00e7\u0131kken)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "RAW foto\u011fraflar i\u00e7in ayr\u0131 klas\u00f6r"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "RAW foto\u011fraflar\u0131 ayr\u0131 y\u00f6netebilmeniz i\u00e7in Pictures/Raw klas\u00f6r\u00fcne kaydeder."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "Geli\u015fmi\u015f video ayarlar\u0131"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "Video keskinli\u011fi"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "H\u0131zl\u0131"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "Kameran\u0131n daha h\u0131zl\u0131 keskinle\u015ftirme modunu kullan\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "Desteklendi\u011fi yerlerde ek keskinle\u015ftirmeyi kapat\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "Video g\u00fcr\u00fclt\u00fc azaltma"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "Kameran\u0131n daha h\u0131zl\u0131 yumu\u015fatma modunu kullan\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "Desteklendi\u011fi yerlerde ek yumu\u015fatmay\u0131 kapat\u0131r. Gren daha belirgin olabilir."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "Video kalitesi"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "Y\u00fcksek"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "Ultra"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "Kameran\u0131n al\u0131\u015f\u0131lm\u0131\u015f kay\u0131t kalitesini ve dosya boyutunu kullan\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "Hareketli sahnelerde daha fazla ayr\u0131nt\u0131 korur ve daha fazla alan kullan\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "Kullan\u0131labilir en y\u00fcksek kaliteyi ve en fazla depolamay\u0131 kullan\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "Video sabitleme"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "Yaln\u0131zca lens"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "Kamerada se\u00e7ili sabitleme modunu kullan\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "Desteklendi\u011fi yerlerde sars\u0131nt\u0131y\u0131 azaltmak i\u00e7in yaln\u0131zca lensi kullan\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "Desteklendi\u011fi yerlerde sars\u0131nt\u0131 azaltmay\u0131 kapat\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "Foto\u011fraf zaman damgas\u0131"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "Kaydedilen foto\u011fraflara se\u00e7ti\u011finiz bilgileri damgalar"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "Telefon modeli"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "Tarih"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "Saat"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Look ad\u0131"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "Tarih bi\u00e7imi"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "Sistem varsay\u0131lan\u0131"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (GG/AA/YY)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (AA/GG/YY)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (YYYY-AA-GG)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 Ara 2026 (GG Aaa YYYY)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "Cihaz\u0131n\u0131z\u0131n varsay\u0131lan tam tarih bi\u00e7imini kullan\u0131r."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "K\u0131sa g\u00fcn/ay/y\u0131l bi\u00e7imi (\u00f6rn. 10/12/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "K\u0131sa ay/g\u00fcn/y\u0131l bi\u00e7imi (\u00f6rn. 12/10/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "ISO y\u0131l-ay-g\u00fcn bi\u00e7imi (\u00f6rn. 2026-12-10)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "Kompakt g\u00fcn, ay ve y\u0131l bi\u00e7imi (\u00f6rn. 10 Ara 2026)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "\u00d6zel imza"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "Sonda iste\u011fe ba\u011fl\u0131 isim veya imza"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "Hakk\u0131nda"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_nl(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "Fotoviewer"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "Kies de app die foto\u2019s en video\u2019s opent vanaf de cameraminiatuur"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "Maximale schermhelderheid"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "Zet schermverlichting op 100% in zoeker voor nauwkeurige weergave bij weinig licht"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "Geavanceerde foto-instellingen"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "JPEG-kwaliteit"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "Maximaal (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "Hoog (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "Camerastandaard (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "Behoudt de meeste details en gebruikt de meeste opslag."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "Behoudt meer details met een kleiner bestand dan Maximaal."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "Gebruikt de gebruikelijke JPEG-instellingen van de camera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "Fotoruisonderdrukking"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "Camerastandaard"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "Licht"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "Uit"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "Gebruikt de gebruikelijke ruisonderdrukking van de camera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "Maakt ruis licht gladder met behoud van randen. Schakelt ML-modellen uit, wat kwaliteit kan verlagen."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "Behoudt meer textuur maar schakelt ML-modellen uit. Ruis kan veel zichtbaarder zijn bij weinig licht."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "Fotoscherpte"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "Natuurlijk"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "Zacht"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "Gebruikt de gebruikelijke verscherping van de camera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "Verzacht harde randen lichtjes."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "Verzacht harde randen voor een zachtere uitstraling."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "Meer zoomkeuzes op 1\u00d7"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "Tik nogmaals op 1\u00d7 om te wisselen tussen drie uitsneden (24, 28 en 35 mm)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "Ongecomprimeerde RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "Slaat grotere ongecomprimeerde DNG-bestanden op indien aan (wanneer RAW actief is)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "Aparte map voor RAW-foto\u2019s"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "Slaat RAW-foto\u2019s op in Pictures/Raw zodat je ze apart kunt beheren."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "Geavanceerde video-instellingen"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "Videoscherpte"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "Snel"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "Gebruikt de snellere verscherpingsmodus van de camera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "Schakelt extra verscherping uit waar ondersteund."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "Videoruisonderdrukking"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "Gebruikt de snellere gladmakingsmodus van de camera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "Schakelt extra ruisonderdrukking uit waar ondersteund. Korrel kan zichtbaarder zijn."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "Videokwaliteit"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "Hoog"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "Ultra"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "Gebruikt de gebruikelijke opnamekwaliteit en bestandsgrootte."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "Behoudt meer details bij beweging en gebruikt meer opslag."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "Gebruikt de hoogst beschikbare kwaliteit en de meeste opslag."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "Videostabilisatie"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "Alleen lens"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "Gebruikt de stabilisatiemodus die in de camera is geselecteerd."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "Gebruikt de lens om trillingen te verminderen waar ondersteund."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "Schakelt trillingsreductie uit waar ondersteund."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "Fototijdstempel"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "Voorzie opgeslagen foto\u2019s van de gekozen gegevens"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "Telefoonmodel"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "Datum"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "Tijd"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Look-naam"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "Datumnotatie"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "Systeemstandaard"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (DD/MM/JJ)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (MM/DD/JJ)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (JJJJ-MM-DD)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 dec 2026 (DD Mmm JJJJ)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "Gebruikt de standaard volledige datumnotatie van je apparaat."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "Korte notatie dag/maand/jaar (bijv. 10/12/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "Korte notatie maand/dag/jaar (bijv. 12/10/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "ISO-notatie jaar-maand-dag (bijv. 2026-12-10)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "Compacte notatie dag, maand en jaar (bijv. 10 dec 2026)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "Aangepaste handtekening"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "Optionele naam of handtekening aan het einde"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "Over"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_pl(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "Przegl\u0105darka zdj\u0119\u0107"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "Wybierz aplikacj\u0119 otwieraj\u0105c\u0105 zdj\u0119cia i filmy z miniatury aparatu"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "Maksymalna jasno\u015b\u0107 ekranu"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "Ustawia pod\u015bwietlenie na 100% w wizjerze dla dok\u0142adnego podgl\u0105du w s\u0142abym \u015bwietle"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "Zaawansowane ustawienia zdj\u0119\u0107"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "Jako\u015b\u0107 JPEG"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "Maksymalna (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "Wysoka (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "Domy\u015blna aparatu (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "Zachowuje najwi\u0119cej szczeg\u00f3\u0142\u00f3w i zajmuje najwi\u0119cej miejsca."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "Zachowuje wi\u0119cej szczeg\u00f3\u0142\u00f3w przy mniejszym pliku ni\u017c Maksymalna."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "U\u017cywa zwyk\u0142ych ustawie\u0144 JPEG aparatu."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "Redukcja szum\u00f3w zdj\u0119\u0107"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "Domy\u015blna aparatu"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "Lekka"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "Wy\u0142\u0105czona"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "U\u017cywa zwyk\u0142ego wyg\u0142adzania aparatu."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "Delikatnie wyg\u0142adza szum, chroni\u0105c kraw\u0119dzie. Wy\u0142\u0105cza modele ML, co mo\u017ce obni\u017cy\u0107 jako\u015b\u0107."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "Zachowuje wi\u0119cej faktury, ale wy\u0142\u0105cza modele ML. Szum mo\u017ce by\u0107 bardziej widoczny w s\u0142abym \u015bwietle."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "Ostro\u015b\u0107 zdj\u0119\u0107"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "Naturalna"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "Mi\u0119kka"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "U\u017cywa zwyk\u0142ego wyostrzania aparatu."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "Lekko zmi\u0119kcza twarde kontury."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "Zmi\u0119kcza kontury dla delikatniejszego efektu."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "Wi\u0119cej opcji zoomu przy 1\u00d7"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "Dotknij ponownie 1\u00d7, aby prze\u0142\u0105cza\u0107 mi\u0119dzy trzema kadrami (24, 28 i 35 mm)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "Nieskompresowany RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "Zapisuje wi\u0119ksze nieskompresowane pliki DNG, gdy w\u0142\u0105czone (przy w\u0142\u0105czonym RAW)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "Osobny folder dla zdj\u0119\u0107 RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "Zapisuje zdj\u0119cia RAW w Pictures/Raw, aby zarz\u0105dza\u0107 nimi osobno."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "Zaawansowane ustawienia wideo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "Ostro\u015b\u0107 wideo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "Szybka"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "U\u017cywa szybszego trybu wyostrzania aparatu."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "Wy\u0142\u0105cza dodatkowe wyostrzanie, gdzie obs\u0142ugiwane."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "Redukcja szum\u00f3w wideo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "U\u017cywa szybszego trybu wyg\u0142adzania aparatu."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "Wy\u0142\u0105cza dodatkowe wyg\u0142adzanie, gdzie obs\u0142ugiwane. Ziarno mo\u017ce by\u0107 bardziej widoczne."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "Jako\u015b\u0107 wideo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "Wysoka"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "Ultra"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "U\u017cywa zwyk\u0142ej jako\u015bci nagrywania i rozmiaru pliku."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "Zachowuje wi\u0119cej szczeg\u00f3\u0142\u00f3w w ruchu i zajmuje wi\u0119cej miejsca."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "U\u017cywa najwy\u017cszej dost\u0119pnej jako\u015bci i najwi\u0119cej pami\u0119ci."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "Stabilizacja wideo"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "Tylko obiektyw"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "U\u017cywa trybu stabilizacji wybranego w aparacie."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "U\u017cywa tylko obiektywu do redukcji drga\u0144, gdzie obs\u0142ugiwane."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "Wy\u0142\u0105cza redukcj\u0119 drga\u0144, gdzie obs\u0142ugiwane."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "Znacznik czasu zdj\u0119cia"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "Oznacza zapisane zdj\u0119cia wybranymi informacjami"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "Model telefonu"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "Data"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "Czas"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Nazwa Look"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "Format daty"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "Domy\u015blny systemu"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (DD/MM/RR)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (MM/DD/RR)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (RRRR-MM-DD)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 gru 2026 (DD Mmm RRRR)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "U\u017cywa domy\u015blnego pe\u0142nego formatu daty urz\u0105dzenia."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "Kr\u00f3tki format dzie\u0144/miesi\u0105c/rok (np. 10/12/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "Kr\u00f3tki format miesi\u0105c/dzie\u0144/rok (np. 12/10/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "Format ISO rok-miesi\u0105c-dzie\u0144 (np. 2026-12-10)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "Kompaktowy format dzie\u0144, miesi\u0105c i rok (np. 10 gru 2026)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "W\u0142asny podpis"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "Opcjonalne imi\u0119 lub podpis na ko\u0144cu"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "O aplikacji"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_hi(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "\u092b\u093c\u094b\u091f\u094b \u0935\u094d\u092f\u0942\u0905\u0930"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "\u0915\u0948\u092e\u0930\u093e \u0925\u0902\u092c\u0928\u0947\u0932 \u0938\u0947 \u092b\u093c\u094b\u091f\u094b \u0914\u0930 \u0935\u0940\u0921\u093f\u092f\u094b \u0916\u094b\u0932\u0928\u0947 \u0935\u093e\u0932\u093e \u0910\u092a \u091a\u0941\u0928\u0947\u0902"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "\u0905\u0927\u093f\u0915\u0924\u092e \u0921\u093f\u0938\u094d\u092a\u094d\u0932\u0947 \u092c\u094d\u0930\u093e\u0907\u091f\u0928\u0947\u0938"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "\u0915\u092e \u0930\u094b\u0936\u0928\u0940 \u092e\u0947\u0902 \u0938\u091f\u0940\u0915 \u090f\u0915\u094d\u0938\u092a\u094b\u091c\u093c\u0930 \u092a\u094d\u0930\u0940\u0935\u094d\u092f\u0942 \u0915\u0947 \u0932\u093f\u090f \u0935\u094d\u092f\u0942\u092b\u093e\u0907\u0902\u0921\u0930 \u092c\u0948\u0915\u0932\u093e\u0907\u091f 100% \u0915\u0930\u0947\u0902"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "\u0909\u0928\u094d\u0928\u0924 \u092b\u093c\u094b\u091f\u094b \u0938\u0947\u091f\u093f\u0902\u0917\u094d\u0938"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "JPEG \u0917\u0941\u0923\u0935\u0924\u094d\u0924\u093e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "\u0905\u0927\u093f\u0915\u0924\u092e (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "\u0909\u091a\u094d\u091a (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "\u0915\u0948\u092e\u0930\u093e \u0921\u093f\u092b\u093c\u0949\u0932\u094d\u091f (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "\u0938\u092c\u0938\u0947 \u0905\u0927\u093f\u0915 \u0935\u093f\u0935\u0930\u0923 \u0930\u0916\u0924\u093e \u0939\u0948 \u0914\u0930 \u0938\u092c\u0938\u0947 \u0905\u0927\u093f\u0915 \u0938\u094d\u091f\u094b\u0930\u0947\u091c \u0932\u0947\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "\u0905\u0927\u093f\u0915\u0924\u092e \u0938\u0947 \u091b\u094b\u091f\u0940 \u092b\u093c\u093e\u0907\u0932 \u092e\u0947\u0902 \u0905\u0927\u093f\u0915 \u0935\u093f\u0935\u0930\u0923 \u0930\u0916\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "\u0915\u0948\u092e\u0930\u0947 \u0915\u0940 \u0938\u093e\u092e\u093e\u0928\u094d\u092f JPEG \u0938\u0947\u091f\u093f\u0902\u0917\u094d\u0938 \u0915\u093e \u0909\u092a\u092f\u094b\u0917 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "\u092b\u093c\u094b\u091f\u094b \u0928\u0949\u0907\u091c\u093c \u0930\u093f\u0921\u0915\u094d\u0936\u0928"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "\u0915\u0948\u092e\u0930\u093e \u0921\u093f\u092b\u093c\u0949\u0932\u094d\u091f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "\u0939\u0932\u094d\u0915\u093e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "\u092c\u0902\u0926"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "\u0915\u0948\u092e\u0930\u0947 \u0915\u0940 \u0938\u093e\u092e\u093e\u0928\u094d\u092f \u0938\u094d\u092e\u0942\u0926\u093f\u0902\u0917 \u0915\u093e \u0909\u092a\u092f\u094b\u0917 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "\u0915\u093f\u0928\u093e\u0930\u094b\u0902 \u0915\u094b \u092c\u091a\u093e\u0924\u0947 \u0939\u0941\u090f \u0939\u0932\u094d\u0915\u0947 \u0938\u0947 \u0928\u0949\u0907\u091c\u093c \u0915\u092e \u0915\u0930\u0924\u093e \u0939\u0948\u0964 ML \u092e\u0949\u0921\u0932 \u092c\u0902\u0926 \u0915\u0930\u0924\u093e \u0939\u0948, \u091c\u093f\u0938\u0938\u0947 \u0917\u0941\u0923\u0935\u0924\u094d\u0924\u093e \u0915\u092e \u0939\u094b \u0938\u0915\u0924\u0940 \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "\u0905\u0927\u093f\u0915 \u091f\u0947\u0915\u094d\u0938\u091a\u0930 \u0930\u0916\u0924\u093e \u0939\u0948, \u0932\u0947\u0915\u093f\u0928 ML \u092e\u0949\u0921\u0932 \u092c\u0902\u0926 \u0915\u0930\u0924\u093e \u0939\u0948\u0964 \u0915\u092e \u0930\u094b\u0936\u0928\u0940 \u092e\u0947\u0902 \u0928\u0949\u0907\u091c\u093c \u091c\u093c\u094d\u092f\u093e\u0926\u093e \u0926\u093f\u0916 \u0938\u0915\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "\u092b\u093c\u094b\u091f\u094b \u0936\u093e\u0930\u094d\u092a\u0928\u0947\u0938"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "\u092a\u094d\u0930\u093e\u0915\u0943\u0924\u093f\u0915"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "\u0938\u0949\u092b\u094d\u091f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "\u0915\u0948\u092e\u0930\u0947 \u0915\u0940 \u0938\u093e\u092e\u093e\u0928\u094d\u092f \u0936\u093e\u0930\u094d\u092a\u0928\u093f\u0902\u0917 \u0915\u093e \u0909\u092a\u092f\u094b\u0917 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "\u0915\u0920\u094b\u0930 \u0915\u093f\u0928\u093e\u0930\u094b\u0902 \u0915\u094b \u0925\u094b\u0921\u093c\u093e \u0928\u0930\u092e \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "\u0938\u094c\u092e\u094d\u092f \u0932\u0941\u0915 \u0915\u0947 \u0932\u093f\u090f \u0915\u093f\u0928\u093e\u0930\u094b\u0902 \u0915\u094b \u0928\u0930\u092e \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "1\u00d7 \u092a\u0930 \u0905\u0927\u093f\u0915 \u091c\u093c\u0942\u092e \u0935\u093f\u0915\u0932\u094d\u092a"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "\u0924\u0940\u0928 \u092b\u093c\u094d\u0930\u0947\u092e\u093f\u0902\u0917 (24, 28, 35 mm) \u092c\u0926\u0932\u0928\u0947 \u0915\u0947 \u0932\u093f\u090f 1\u00d7 \u092a\u0930 \u0926\u094b\u092c\u093e\u0930\u093e \u091f\u0948\u092a \u0915\u0930\u0947\u0902\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "\u0905\u0938\u0902\u092a\u0940\u0921\u093f\u0924 RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "\u091a\u093e\u0932\u0942 \u0939\u094b\u0928\u0947 \u092a\u0930 \u092c\u0921\u093c\u0940 \u0905\u0938\u0902\u092a\u0940\u0921\u093f\u0924 DNG \u092b\u093c\u093e\u0907\u0932\u0947\u0902 \u0938\u0947\u0935 \u0915\u0930\u0924\u093e \u0939\u0948 (RAW \u0938\u0915\u094d\u0930\u093f\u092f \u0939\u094b\u0928\u0947 \u092a\u0930)\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "RAW \u092b\u093c\u094b\u091f\u094b \u0915\u0947 \u0932\u093f\u090f \u0905\u0932\u0917 \u092b\u093c\u094b\u0932\u094d\u0921\u0930"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "\u0905\u0932\u0917 \u092a\u094d\u0930\u092c\u0902\u0927\u0928 \u0915\u0947 \u0932\u093f\u090f RAW \u092b\u093c\u094b\u091f\u094b Pictures/Raw \u092e\u0947\u0902 \u0938\u0947\u0935 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "\u0909\u0928\u094d\u0928\u0924 \u0935\u0940\u0921\u093f\u092f\u094b \u0938\u0947\u091f\u093f\u0902\u0917\u094d\u0938"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "\u0935\u0940\u0921\u093f\u092f\u094b \u0936\u093e\u0930\u094d\u092a\u0928\u0947\u0938"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "\u0924\u0947\u091c\u093c"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "\u0915\u0948\u092e\u0930\u0947 \u0915\u0947 \u0924\u0947\u091c\u093c \u0936\u093e\u0930\u094d\u092a\u0928\u093f\u0902\u0917 \u092e\u094b\u0921 \u0915\u093e \u0909\u092a\u092f\u094b\u0917 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "\u0938\u092e\u0930\u094d\u0925\u093f\u0924 \u0939\u094b\u0928\u0947 \u092a\u0930 \u0905\u0924\u093f\u0930\u093f\u0915\u094d\u0924 \u0936\u093e\u0930\u094d\u092a\u0928\u093f\u0902\u0917 \u092c\u0902\u0926 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "\u0935\u0940\u0921\u093f\u092f\u094b \u0928\u0949\u0907\u091c\u093c \u0930\u093f\u0921\u0915\u094d\u0936\u0928"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "\u0915\u0948\u092e\u0930\u0947 \u0915\u0947 \u0924\u0947\u091c\u093c \u0938\u094d\u092e\u0942\u0926\u093f\u0902\u0917 \u092e\u094b\u0921 \u0915\u093e \u0909\u092a\u092f\u094b\u0917 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "\u0938\u092e\u0930\u094d\u0925\u093f\u0924 \u0939\u094b\u0928\u0947 \u092a\u0930 \u0905\u0924\u093f\u0930\u093f\u0915\u094d\u0924 \u0938\u094d\u092e\u0942\u0926\u093f\u0902\u0917 \u092c\u0902\u0926 \u0915\u0930\u0924\u093e \u0939\u0948\u0964 \u0917\u094d\u0930\u0947\u0928 \u0905\u0927\u093f\u0915 \u0926\u093f\u0916 \u0938\u0915\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "\u0935\u0940\u0921\u093f\u092f\u094b \u0917\u0941\u0923\u0935\u0924\u094d\u0924\u093e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "\u0909\u091a\u094d\u091a"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "\u0905\u0932\u094d\u091f\u094d\u0930\u093e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "\u0915\u0948\u092e\u0930\u0947 \u0915\u0940 \u0938\u093e\u092e\u093e\u0928\u094d\u092f \u0930\u093f\u0915\u0949\u0930\u094d\u0921\u093f\u0902\u0917 \u0917\u0941\u0923\u0935\u0924\u094d\u0924\u093e \u0914\u0930 \u092b\u093c\u093e\u0907\u0932 \u0906\u0915\u093e\u0930 \u0915\u093e \u0909\u092a\u092f\u094b\u0917 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "\u0917\u0924\u093f \u092e\u0947\u0902 \u0905\u0927\u093f\u0915 \u0935\u093f\u0935\u0930\u0923 \u0930\u0916\u0924\u093e \u0939\u0948 \u0914\u0930 \u0905\u0927\u093f\u0915 \u0938\u094d\u091f\u094b\u0930\u0947\u091c \u0932\u0947\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "\u0909\u092a\u0932\u092c\u094d\u0927 \u0909\u091a\u094d\u091a\u0924\u092e \u0917\u0941\u0923\u0935\u0924\u094d\u0924\u093e \u0914\u0930 \u0938\u092c\u0938\u0947 \u0905\u0927\u093f\u0915 \u0938\u094d\u091f\u094b\u0930\u0947\u091c \u0915\u093e \u0909\u092a\u092f\u094b\u0917 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "\u0935\u0940\u0921\u093f\u092f\u094b \u0938\u094d\u0925\u093f\u0930\u0940\u0915\u0930\u0923"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "\u0915\u0947\u0935\u0932 \u0932\u0947\u0902\u0938"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "\u0915\u0948\u092e\u0930\u0947 \u092e\u0947\u0902 \u091a\u0941\u0928\u0947 \u0917\u090f \u0938\u094d\u0925\u093f\u0930\u0940\u0915\u0930\u0923 \u092e\u094b\u0921 \u0915\u093e \u0909\u092a\u092f\u094b\u0917 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "\u0938\u092e\u0930\u094d\u0925\u093f\u0924 \u0939\u094b\u0928\u0947 \u092a\u0930 \u0915\u0902\u092a\u0928 \u0915\u092e \u0915\u0930\u0928\u0947 \u0915\u0947 \u0932\u093f\u090f \u0932\u0947\u0902\u0938 \u0915\u093e \u0909\u092a\u092f\u094b\u0917 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "\u0938\u092e\u0930\u094d\u0925\u093f\u0924 \u0939\u094b\u0928\u0947 \u092a\u0930 \u0915\u0902\u092a\u0928 \u0930\u094b\u0927\u0915 \u092c\u0902\u0926 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "\u092b\u093c\u094b\u091f\u094b \u091f\u093e\u0907\u092e\u0938\u094d\u091f\u0948\u092e\u094d\u092a"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "\u0938\u0947\u0935 \u0915\u0940 \u0917\u0908 \u092b\u093c\u094b\u091f\u094b \u092a\u0930 \u0905\u092a\u0928\u0947 \u091a\u0941\u0928\u0947 \u0939\u0941\u090f \u0935\u093f\u0935\u0930\u0923 \u0905\u0902\u0915\u093f\u0924 \u0915\u0930\u0947\u0902"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "\u092b\u093c\u094b\u0928 \u092e\u0949\u0921\u0932"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "\u0924\u093f\u0925\u093f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "\u0938\u092e\u092f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Look \u0928\u093e\u092e"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "\u0924\u093f\u0925\u093f \u092a\u094d\u0930\u093e\u0930\u0942\u092a"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "\u0938\u093f\u0938\u094d\u091f\u092e \u0921\u093f\u092b\u093c\u0949\u0932\u094d\u091f"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (DD/MM/YY)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (MM/DD/YY)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (YYYY-MM-DD)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 Dec 2026 (DD Mon YYYY)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "\u0906\u092a\u0915\u0947 \u0921\u093f\u0935\u093e\u0907\u0938 \u0915\u0947 \u0921\u093f\u092b\u093c\u0949\u0932\u094d\u091f \u092a\u0942\u0930\u094d\u0923 \u0924\u093f\u0925\u093f \u092a\u094d\u0930\u093e\u0930\u0942\u092a \u0915\u093e \u0909\u092a\u092f\u094b\u0917 \u0915\u0930\u0924\u093e \u0939\u0948\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "\u0938\u0902\u0915\u094d\u0937\u093f\u092a\u094d\u0924 \u0926\u093f\u0928/\u092e\u093e\u0939/\u0935\u0930\u094d\u0937 \u092a\u094d\u0930\u093e\u0930\u0942\u092a (\u091c\u0948\u0938\u0947 10/12/26)\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "\u0938\u0902\u0915\u094d\u0937\u093f\u092a\u094d\u0924 \u092e\u093e\u0939/\u0926\u093f\u0928/\u0935\u0930\u094d\u0937 \u092a\u094d\u0930\u093e\u0930\u0942\u092a (\u091c\u0948\u0938\u0947 12/10/26)\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "ISO \u0935\u0930\u094d\u0937-\u092e\u093e\u0939-\u0926\u093f\u0928 \u092a\u094d\u0930\u093e\u0930\u0942\u092a (\u091c\u0948\u0938\u0947 2026-12-10)\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "\u0938\u0902\u0915\u094d\u0937\u093f\u092a\u094d\u0924 \u0926\u093f\u0928, \u092e\u093e\u0939 \u0914\u0930 \u0935\u0930\u094d\u0937 \u092a\u094d\u0930\u093e\u0930\u0942\u092a (\u091c\u0948\u0938\u0947 10 Dec 2026)\u0964"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "\u0915\u0938\u094d\u091f\u092e \u0939\u0938\u094d\u0924\u093e\u0915\u094d\u0937\u0930"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "\u0905\u0902\u0924 \u092e\u0947\u0902 \u0935\u0948\u0915\u0932\u094d\u092a\u093f\u0915 \u0928\u093e\u092e \u092f\u093e \u0939\u0938\u094d\u0924\u093e\u0915\u094d\u0937\u0930"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "\u0915\u0947 \u092c\u093e\u0930\u0947 \u092e\u0947\u0902"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static initLang_id(Ljava/util/HashMap;)V
    .locals 2

    const-string v0, "Photo viewer"
    const-string v1, "Penampil foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Choose the app that opens photos and videos from the camera thumbnail"
    const-string v1, "Pilih aplikasi yang membuka foto dan video dari gambar mini kamera"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Max display brightness"
    const-string v1, "Kecerahan layar maksimal"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Set display backlight to 100% in viewfinder for accurate low-light exposure preview"
    const-string v1, "Atur lampu latar layar ke 100% di jendela bidik untuk pratinjau cahaya redup yang akurat"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced photo settings"
    const-string v1, "Setelan foto lanjutan"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "JPEG Quality"
    const-string v1, "Kualitas JPEG"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Maximum (100%)"
    const-string v1, "Maksimal (100%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High (98%)"
    const-string v1, "Tinggi (98%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default (95%)"
    const-string v1, "Default kamera (95%)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps the most detail and uses the most storage."
    const-string v1, "Menjaga detail terbanyak dan memakai penyimpanan terbanyak."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail with a smaller file than Maximum."
    const-string v1, "Menjaga lebih banyak detail dengan ukuran file lebih kecil dari Maksimal."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual JPEG settings."
    const-string v1, "Menggunakan setelan JPEG biasa dari kamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo noise reduction"
    const-string v1, "Pengurangan derau foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Camera default"
    const-string v1, "Default kamera"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Light"
    const-string v1, "Ringan"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Off"
    const-string v1, "Mati"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual smoothing."
    const-string v1, "Menggunakan penghalusan biasa dari kamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Gently smooths noise in flat areas while preserving edges. Disables ML denoise models, which may reduce photo quality."
    const-string v1, "Menghaluskan derau secara ringan sambil menjaga tepian. Menonaktifkan model ML, kualitas bisa berkurang."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more texture, but disables ML denoise models. Noise may be much more visible and photo quality may be reduced, especially in low light."
    const-string v1, "Menjaga lebih banyak tekstur, tetapi menonaktifkan model ML. Derau bisa lebih terlihat saat cahaya redup."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo sharpness"
    const-string v1, "Ketajaman foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Natural"
    const-string v1, "Natural"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Soft"
    const-string v1, "Lembut"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual sharpening."
    const-string v1, "Menggunakan penajaman biasa dari kamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines slightly."
    const-string v1, "Sedikit melembutkan garis tepi yang keras."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Softens hard outlines for a gentler look."
    const-string v1, "Melembutkan garis tepi untuk tampilan lebih halus."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "More zoom choices at 1\u00d7"
    const-string v1, "Lebih banyak pilihan zoom di 1\u00d7"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Tap 1\u00d7 again to switch between three framings (24, 28, and 35 mm)."
    const-string v1, "Ketuk 1\u00d7 lagi untuk beralih di antara tiga bingkai (24, 28, dan 35 mm)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uncompressed RAW"
    const-string v1, "RAW tidak terkompresi"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves larger, uncompressed DNG files when on and smaller, compressed files when off. Applies when RAW capture is enabled."
    const-string v1, "Menyimpan file DNG tidak terkompresi lebih besar saat aktif (saat pengambilan RAW aktif)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Separate folder for RAW photos"
    const-string v1, "Folder terpisah untuk foto RAW"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Saves RAW photos in Pictures/Raw so you can manage them separately."
    const-string v1, "Menyimpan foto RAW di Pictures/Raw agar dapat dikelola terpisah."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Advanced video settings"
    const-string v1, "Setelan video lanjutan"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video sharpness"
    const-string v1, "Ketajaman video"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Fast"
    const-string v1, "Cepat"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster sharpening mode."
    const-string v1, "Menggunakan mode penajaman kamera yang lebih cepat."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added sharpening where supported."
    const-string v1, "Mematikan penajaman tambahan jika didukung."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video noise reduction"
    const-string v1, "Pengurangan derau video"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s faster smoothing mode."
    const-string v1, "Menggunakan mode penghalusan kamera yang lebih cepat."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off added smoothing where supported. Grain may be more visible."
    const-string v1, "Mematikan penghalusan tambahan jika didukung. Bintik mungkin lebih terlihat."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video quality"
    const-string v1, "Kualitas video"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "High"
    const-string v1, "Tinggi"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Ultra"
    const-string v1, "Ultra"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the camera\u2019s usual recording quality and file size."
    const-string v1, "Menggunakan kualitas rekaman dan ukuran file biasa kamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Keeps more detail in motion and uses more storage."
    const-string v1, "Menjaga lebih banyak detail saat bergerak dan memakai lebih banyak penyimpanan."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the highest available quality setting and the most storage."
    const-string v1, "Menggunakan setelan kualitas tertinggi yang tersedia dan penyimpanan terbanyak."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Video stabilization"
    const-string v1, "Stabilisasi video"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Lens only"
    const-string v1, "Hanya lensa"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the stabilization mode selected in the camera."
    const-string v1, "Menggunakan mode stabilisasi yang dipilih di kamera."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses the lens to reduce shake where supported."
    const-string v1, "Hanya menggunakan lensa untuk mengurangi guncangan jika didukung."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Turns off shake reduction where supported."
    const-string v1, "Mematikan peredam guncangan jika didukung."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Photo timestamp"
    const-string v1, "Stempel waktu foto"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Stamp saved photos with the details you choose"
    const-string v1, "Tambahkan detail pilihan Anda ke foto yang disimpan"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Phone model"
    const-string v1, "Model ponsel"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date"
    const-string v1, "Tanggal"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Time"
    const-string v1, "Waktu"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Look name"
    const-string v1, "Nama Look"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Date format"
    const-string v1, "Format tanggal"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "System default"
    const-string v1, "Default sistem"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10/12/26 (DD/MM/YY)"
    const-string v1, "10/12/26 (HH/BB/TT)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "12/10/26 (MM/DD/YY)"
    const-string v1, "12/10/26 (BB/HH/TT)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "2026-12-10 (YYYY-MM-DD)"
    const-string v1, "2026-12-10 (TTTT-BB-HH)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "10 Dec 2026 (DD Mon YYYY)"
    const-string v1, "10 Des 2026 (HH Bln TTTT)"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Uses your device\u2019s default full date format."
    const-string v1, "Menggunakan format tanggal lengkap default perangkat Anda."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short day/month/year format (e.g. 10/12/26)."
    const-string v1, "Format singkat hari/bulan/tahun (mis. 10/12/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Short month/day/year format (e.g. 12/10/26)."
    const-string v1, "Format singkat bulan/hari/tahun (mis. 12/10/26)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "ISO year-month-day format (e.g. 2026-12-10)."
    const-string v1, "Format ISO tahun-bulan-hari (mis. 2026-12-10)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Compact day, month, and year format (e.g. 10 Dec 2026)."
    const-string v1, "Format ringkas hari, bulan, dan tahun (mis. 10 Des 2026)."
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Custom signature"
    const-string v1, "Tanda tangan kustom"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "Optional name or signature at the end"
    const-string v1, "Nama atau tanda tangan opsional di bagian akhir"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const-string v0, "About"
    const-string v1, "Tentang"
    invoke-virtual {p0, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method
