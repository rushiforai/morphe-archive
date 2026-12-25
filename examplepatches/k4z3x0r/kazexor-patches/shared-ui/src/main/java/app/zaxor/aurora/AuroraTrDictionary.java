/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.aurora;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Compact zero-dependency Turkish ({@code tr}) translation catalog for shared KazeXor
 * Settings Hubs, dialogs, quick profiles, App Lock prompts, diagnostics, and patch feature
 * titles across all patched applications in the KazeXor portfolio (GitHub Issue #14).
 *
 * <p>Performs exact case-preserving lookup first, followed by clean structural prefix/phrase
 * adaptation for standardized English patch labels while leaving format placeholders, URLs,
 * version numbers, and technical package IDs intact.
 */
public final class AuroraTrDictionary {
    private static final Map<String, String> EXACT;
    private static final String[][] PREFIX_RULES;

    static {
        HashMap<String, String> m = new HashMap<>(256);

        m.put("Camera zoom stops", "Kamera yakınlaştırma kademeleri");
        m.put("Cycle through available zoom ratios when tapping the zoom button.",
                "Yakınlaştırma düğmesine dokunarak kullanılabilir oranlar arasında geçiş yapın.");
        m.put("Zoom to", "Şu orana yakınlaştır");
        m.put("Offline Caption Phrases", "Çevrimdışı altyazı ifadeleri");
        m.put("Translate common captions between English and Vietnamese.", "Yaygın altyazıları İngilizce ve Vietnamca arasında çevirin.");
        m.put("Camera Model for JPEG Copies", "JPEG kopyaları için kamera modeli");
        m.put("Add a camera model label to a new JPEG copy from Studio.", "Stüdyo’dan alınan yeni JPEG kopyasına kamera modeli etiketi ekle.");
        m.put("Photo Upload Size", "Yüklenecek fotoğraf boyutu");
        m.put("Show the local photo size in bytes before a new upload.", "Yeni bir yükleme öncesinde yerel fotoğrafın boyutunu bayt olarak göster.");
        m.put("Video Upload Size", "Yüklenecek video boyutu");
        m.put("Show the local video size in bytes before a new upload.", "Yeni bir yükleme öncesinde yerel videonun boyutunu bayt olarak göster.");
        m.put("Pocket Shutter Protection", "Cep deklanşör koruması");
        m.put("Block camera taps when the proximity sensor detects a cover.", "Yakınlık sensörü kapalıyken ekrandaki deklanşöre dokunmayı engelle.");
        m.put("Camera JPEG Size Limit", "Kamera JPEG boyut sınırı");
        m.put("Limit camera JPEGs to 1600 pixels on the longest side.", "Kamera JPEG görüntülerinin en uzun kenarını 1600 pikselle sınırlayın.");
        m.put("Profile Contact Mask", "Profil iletişim bilgilerini gizleme");
        m.put("Hide phone and email on the profile screen.", "Profil ekranında telefon ve e-posta adresini gizleyin.");
        m.put("Monthly Media ZIP", "Aylık medya ZIP arşivi");
        m.put("Archive local photos and videos by month.", "Cihazdaki fotoğraf ve videoları aya göre arşivleyin.");
        m.put("Film Strip Poster", "Film şeridi posteri");
        m.put("Arrange 2 to 4 selected photos in a vertical film strip.", "Seçilen 2 ila 4 fotoğrafı dikey bir film şeridine yerleştirin.");
        m.put("Studio Share Sheet", "Stüdyo paylaşım paneli");
        m.put("Save a JPEG copy and open the Android share sheet.", "Bir JPEG kopyası kaydedin ve Android paylaşım panelini açın.");
        m.put("Widget Image Styling", "Widget görseli biçimi");
        m.put("Round the widget photo corners and reduce brightness at night on the next update.",
                "Bir sonraki güncellemede widget fotoğrafının köşelerini yuvarlayın ve gece parlaklığını azaltın.");
        m.put("Applies on the next widget update", "Bir sonraki widget güncellemesinde uygulanır");
        m.put("Corner radius (0–25% of the short side)", "Köşe yarıçapı (kısa kenarın %0–25’i)");
        m.put("Dimming from 22:00 to 07:00 (0–75%)", "22.00–07.00 arasında karartma (%0–75)");
        m.put("Enter a value in range", "Aralık içinde bir değer girin");

        // --- Core Hub Controls, Actions & Navigation ---
        m.put("Close", "Kapat");
        m.put("Cancel", "İptal");
        m.put("Save", "Kaydet");
        m.put("Apply", "Uygula");
        m.put("Reset", "Sıfırla");
        m.put("Done", "Tamam");
        m.put("OK", "Tamam");
        m.put("Copy", "Kopyala");
        m.put("Copied", "Kopyalandı");
        m.put("Copied!", "Kopyalandı!");
        m.put("Delete", "Sil");
        m.put("Clear", "Temizle");
        m.put("Share", "Paylaş");
        m.put("Export", "Dışa aktar");
        m.put("Import", "İçe aktar");
        m.put("Restart", "Yeniden başlat");
        m.put("Restart app", "Uygulamayı yeniden başlat");
        m.put("Restart required", "Yeniden başlatma gerekli");
        m.put("Enable", "Etkinleştir");
        m.put("Disable", "Devre dışı bırak");
        m.put("On", "Açık");
        m.put("Off", "Kapalı");
        m.put("Active", "Etkin");
        m.put("Inactive", "Pasif");
        m.put("All", "Tümü");
        m.put("Default", "Varsayılan");
        m.put("Auto", "Otomatik");
        m.put("Auto (Follow system)", "Otomatik (Sistem dili)");
        m.put("Auto (System default)", "Otomatik (Sistem varsayılanı)");
        m.put("Immediate", "Anında");
        m.put("Undo", "Geri al");
        m.put("Undo last profile", "Son profili geri al");
        m.put("Search", "Ara");
        m.put("Search features...", "Özellik ara...");
        m.put("Search patches...", "Yama ara...");
        m.put("Search settings...", "Ayarlarda ara...");
        m.put("No matching features", "Eşleşen özellik bulunamadı");
        m.put("No matching patches", "Eşleşen yama bulunamadı");

        // --- Language & Appearance ---
        m.put("Language", "Dil");
        m.put("Interface Language", "Arayüz Dili");
        m.put("Display language", "Görüntüleme dili");
        m.put("Settings language", "Ayarlar dili");
        m.put("Choose language", "Dil seçin");
        m.put("Zaxor UI language", "Zaxor arayüz dili");
        m.put("Zalo X0R UI language", "Zalo X0R arayüz dili");
        m.put("Language updated. Reopen settings to apply.", "Dil güncellendi. Uygulamak için ayarları yeniden açın.");
        m.put("Appearance", "Görünüm");
        m.put("Theme", "Tema");
        m.put("Themes", "Temalar");
        m.put("Look & Themes", "Görünüm ve Temalar");
        m.put("Aurora Theme Studio", "Aurora Tema Stüdyosu");
        m.put("Open Aurora Theme Studio", "Aurora Tema Stüdyosunu Aç");
        m.put("About & Changelog", "Hakkında ve Değişiklik Günlüğü");

        // --- Master Pause & Safe Mode ---
        m.put("Master Pause", "Ana Duraklatma");
        m.put("Pause all tweaks", "Tüm yamaları duraklat");
        m.put("Master Pause (Bypass all tweaks)", "Ana Duraklatma (Tüm yamaları geçici kapat)");
        m.put("Temporarily restore stock behavior (App Lock stays active)", "Orijinal davranışı geçici olarak geri yükle (Uygulama Kilidi etkin kalır)");
        m.put("Safe Mode Active", "Güvenli Mod Etkin");
        m.put("Exit Safe Mode", "Güvenli Moddan Çık");

        // --- Quick Profiles & Studios ---
        m.put("Quick Profiles", "Hızlı Profiller");
        m.put("1-tap + Undo", "Tek dokunuş + Geri al");
        m.put("Clean Feed", "Temiz Akış");
        m.put("Ghost", "Hayalet Modu");
        m.put("Ghost Privacy", "Hayalet Gizlilik");
        m.put("Night OLED", "Gece OLED");
        m.put("Zen Focus", "Zen Odaklanma");
        m.put("STUDIOS & QUICK TOOLS", "STÜDYOLAR VE HIZLI ARAÇLAR");
        m.put("TOOLS, DIAGNOSTICS & BACKUP", "ARAÇLAR, TANILAMA VE YEDEKLEME");

        // --- Categories / Sections ---
        m.put("Settings", "Ayarlar");
        m.put("Privacy", "Gizlilik");
        m.put("Privacy & Security", "Gizlilik ve Güvenlik");
        m.put("Privacy & Stealth", "Gizlilik ve Görünmezlik");
        m.put("Privacy & Telemetry", "Gizlilik ve Telemetri");
        m.put("Privacy & Anti-Tracking", "Gizlilik ve İzleme Koruması");
        m.put("Privacy, Security & System", "Gizlilik, Güvenlik ve Sistem");
        m.put("Ads & Upsells", "Reklamlar ve Tanıtımlar");
        m.put("Ads & Commercial Blockers", "Reklam ve Sponsorlu İçerik Engelleyiciler");
        m.put("Clean UI & Anti-Upsell", "Temiz Arayüz ve Tanıtım Engelleyici");
        m.put("Clean, AI & Promos", "Temiz Arayüz, Yapay Zeka ve Tanıtımlar");
        m.put("Declutter & Ad-Free", "Sadeleştirme ve Reklamsız");
        m.put("Feed & Reels", "Akış ve Reels");
        m.put("Feed, Reels & AI Clean-Up", "Akış, Reels ve Yapay Zeka Temizliği");
        m.put("Chat & Messaging", "Sohbet ve Mesajlaşma");
        m.put("Chat & Productivity", "Sohbet ve Verimlilik");
        m.put("Stories & Media", "Hikayeler ve Medya");
        m.put("Media & Downloads", "Medya ve İndirmeler");
        m.put("Camera & Local Media", "Kamera ve Yerel Medya");
        m.put("Voice, Media & Performance", "Ses, Medya ve Performans");
        m.put("Playback & Audio", "Oynatma ve Ses");
        m.put("Playback, Queue & Audio Studio", "Oynatma, Sıra ve Ses Stüdyosu");
        m.put("Display & Performance", "Ekran ve Performans");
        m.put("Display, Media & Navigation", "Ekran, Medya ve Gezinme");
        m.put("Display, Security & System", "Ekran, Güvenlik ve Sistem");
        m.put("Viewer & Display", "Görüntüleyici ve Ekran");
        m.put("Interface & System", "Arayüz ve Sistem");
        m.put("System & Security", "Sistem ve Güvenlik");
        m.put("System & Coexistence", "Sistem ve Birlikte Çalışma");
        m.put("System, Security & Coexistence", "Sistem, Güvenlik ve Birlikte Çalışma");
        m.put("MicroG & System", "MicroG ve Sistem");
        m.put("Swipe & Discovery", "Kaydırma ve Keşfet");
        m.put("Board & Gameplay", "Tahta ve Oynanış");
        m.put("Analysis & Puzzles (Fair-Play)", "Analiz ve Bulmacalar (Adil Oyun)");
        m.put("Navigation & Maps", "Navigasyon ve Haritalar");

        // --- App Lock & Security ---
        m.put("Biometric & PIN app lock", "Biyometrik ve PIN uygulama kilidi");
        m.put("Biometric/PIN lock & Recents shield", "Biyometrik/PIN kilidi ve Son Uygulamalar kalkanı");
        m.put("Unlock", "Kilidi aç");
        m.put("Use PIN", "PIN kullan");
        m.put("Incorrect PIN", "Hatalı PIN");
        m.put("Tap anywhere to authenticate", "Kimlik doğrulamak için herhangi bir yere dokunun");
        m.put("Set a PIN or system biometric lock first", "Önce bir PIN veya sistem biyometrik kilidi ayarlayın");
        m.put("Authenticate to modify security settings", "Güvenlik ayarlarını değiştirmek için kimlik doğrulayın");
        m.put("Privacy recents shield", "Son uygulamalar gizlilik kalkanı");

        // --- Backup, Diagnostics & Cache ---
        m.put("Backup & Restore", "Yedekle ve Geri Yükle");
        m.put("Export settings", "Ayarları dışa aktar");
        m.put("Import settings", "Ayarları içe aktar");
        m.put("Export settings (Clipboard JSON)", "Ayarları dışa aktar (Pano JSON)");
        m.put("Import settings (Clipboard JSON)", "Ayarları içe aktar (Pano JSON)");
        m.put("Export settings to .json file", "Ayarları .json dosyasına aktar");
        m.put("Import settings from .json file", ".json dosyasından ayarları içe aktar");
        m.put("Settings exported to JSON file", "Ayarlar JSON dosyasına aktarıldı");
        m.put("Invalid or oversized JSON backup file", "Geçersiz veya çok büyük JSON yedek dosyası");
        m.put("Diagnostics & Logs", "Tanılama ve Günlükler");
        m.put("Clear cache", "Önbelleği temizle");
        m.put("Storage & cache cleaner", "Depolama ve önbellek temizleyici");
        m.put("CrashGuard & redacted logs", "CrashGuard ve gizli bilgi maskeli günlükler");
        m.put("CrashGuard & storage cache cleaner", "CrashGuard ve depolama önbellek temizleyici");
        m.put("Reset all settings", "Tüm ayarları sıfırla");
        m.put("Report on GitHub", "GitHub'da bildir");
        m.put("Open MicroG-RE", "MicroG-RE'yi aç");
        m.put("Unable to open MicroG-RE", "MicroG-RE açılamadı");

        // --- Common Portfolio Patch Titles (All Apps) ---
        m.put("Settings menu", "Ayarlar menüsü");
        m.put("AMOLED pure black dark theme", "AMOLED tam siyah karanlık tema");
        m.put("OLED night comfort dimmer", "OLED gece konfor karartıcı");
        m.put("OLED night dimmer & 120Hz refresh", "OLED gece karartıcı ve 120Hz yenileme");
        m.put("120Hz high refresh rate", "120Hz yüksek yenileme hızı");
        m.put("Double-back exit guard", "Çift geri tuşuyla çıkış koruması");
        m.put("Floating X0R quick-access pill", "Yüzen X0R hızlı erişim düğmesi");
        m.put("Floating X0R pill & double-back guard", "Yüzen X0R düğmesi ve çift geri koruması");
        m.put("Liquid glass floating tab bar", "Sıvı cam yüzen sekme çubuğu");
        m.put("Turn off blinding HDR brightness", "Göz kamaştıran HDR parlaklığını kapat");
        m.put("Sanitize shared links", "Paylaşılan bağlantıları temizle");
        m.put("Sanitize shared links (strip tracking)", "Paylaşılan bağlantıları temizle (izleyicileri kaldır)");
        m.put("Clean tracking links", "İzleme bağlantılarını temizle");
        m.put("Always open links externally", "Bağlantıları her zaman harici tarayıcıda aç");
        m.put("Open web links in external browser", "Web bağlantılarını harici tarayıcıda aç");
        m.put("Block screenshot & recording detection", "Ekran görüntüsü ve kayıt algılamayı engelle");
        m.put("Allow screenshots on restricted screens", "Kısıtlı ekranlarda ekran görüntüsüne izin ver");
        m.put("EXIF & GPS privacy scrubber", "EXIF ve GPS gizlilik temizleyici");
        m.put("Disable haptic feedback", "Dokunsal titreşimi devre dışı bırak");
        m.put("Disable Play Store auto-updates", "Play Store otomatik güncellemelerini devre dışı bırak");
        m.put("Custom app name", "Özel uygulama adı");
        m.put("Custom app name & notification accent", "Özel uygulama adı ve bildirim vurgusu");
        m.put("GmsCore / MicroG-RE support", "GmsCore / MicroG-RE desteği");
        m.put("Keep screen on in viewer", "Görüntüleyicide ekranı açık tut");
        m.put("Keep screen awake in calls & viewer", "Aramalarda ve görüntüleyicide ekranı açık tut");
        m.put("Viewer brightness boost", "Görüntüleyici parlaklık artırma");
        m.put("Remove telemetry & analytics", "Telemetri ve analitiği kaldır");
        m.put("Hide AI & Gemini tools", "Yapay zeka ve Gemini araçlarını gizle");
        m.put("Hide Meta AI & AI summaries", "Meta AI ve yapay zeka özetlerini gizle");
        m.put("Hide Google One & storage promos", "Google One ve depolama tanıtımlarını gizle");
        m.put("Hide sponsored posts (Feed)", "Sponsorlu gönderileri gizle (Akış)");
        m.put("Hide sponsored stories", "Sponsorlu hikayeleri gizle");
        m.put("Hide suggested & PYMK posts", "Önerilen gönderileri gizle");
        m.put("Hide Reels in news feed", "Akıştaki Reels'leri gizle");
        m.put("Hide Stories tray in feed", "Akıştaki Hikayeler çubuğunu gizle");
        m.put("Hide Memories & Throwback cards", "Anılar ve Geçmiş kartlarını gizle");
        m.put("Block background-return feed refresh", "Arka plandan dönünce akış yenilemesini engelle");
        m.put("Hide posts by custom keywords", "Özel anahtar kelimelerle gönderileri gizle");
        m.put("Block ad prefetch & Audience Network", "Reklam ön yükleme ve Audience Network engelle");
        m.put("Block ad telemetry & Advertising ID", "Reklam telemetrisi ve Reklam Kimliğini engelle");
        m.put("Coexist with Meta apps & restore trust", "Meta uygulamalarıyla birlikte çalış ve güveni geri yükle");
        m.put("Block Discord analytics & tracking", "Discord analitik ve izlemeyi engelle");
        m.put("Block crash reporting & Sentry", "Çökme raporlama ve Sentry'yi engelle");
        m.put("Block JankStats & TTI telemetry", "JankStats ve TTI telemetrisini engelle");
        m.put("Disable Advertising ID & AppsFlyer", "Reklam Kimliği ve AppsFlyer'ı devre dışı bırak");
        m.put("Reveal masked & suspicious links", "Gizlenmiş ve şüpheli bağlantıları göster");
        m.put("Anonymous upload file names", "Anonim yükleme dosya adları");
        m.put("Hide Nitro upsells & Shop clutter", "Nitro tanıtımlarını ve Mağaza karmaşasını gizle");
        m.put("Hide Gift Nitro button", "Nitro Hediye Et düğmesini gizle");
        m.put("Hide Quest promo banner", "Görev tanıtım afişini gizle");
        m.put("Hide decorative cosmetics & clan flair", "Kozmetik süslemeleri ve klan rozetlerini gizle");
        m.put("Hide blocked & ignored messages", "Engellenen ve yoksayılan mesajları gizle");
        m.put("Hide system join & boost notices", "Sistem katılım ve takviye bildirimlerini gizle");
        m.put("Clean channel names", "Kanal adlarını sadeleştir");
        m.put("Always expand profile bios", "Profil biyografilerini her zaman genişlet");
        m.put("Auto-collapse server folders on launch", "Açılışta sunucu klasörlerini otomatik daralt");
        m.put("Split long messages automatically", "Uzun mesajları otomatik böl");
        m.put("Send safety & secret guard", "Gönderim güvenliği ve gizli anahtar koruması");
        m.put("Confirm reactions & voice calls", "Tepkileri ve sesli aramaları onayla");
        m.put("Quick delete without confirmation", "Onay olmadan hızlı sil");
        m.put("Quiet replies (default ping OFF)", "Sessiz yanıtlar (varsayılan etiket KAPALI)");
        m.put("Account & server creation dates", "Hesap ve sunucu oluşturma tarihleri");
        m.put("Persistent unsent drafts", "Kalıcı gönderilmemiş taslaklar");
        m.put("Local message bookmarks & word filter", "Yerel mesaj yer imleri ve kelime filtresi");
        m.put("Discord timestamp & spoiler shortcuts", "Discord zaman damgası ve spoiler kısayolları");
        m.put("Pause GIFs in the GIF picker", "GIF seçicide GIF'leri duraklat");
        m.put("Keep media & voice playing in background", "Medya ve sesi arka planda çalmaya devam et");
        m.put("Full-resolution image loading", "Tam çözünürlüklü görsel yükleme");
        m.put("Auto-mute / deafen on voice join", "Sesli kanala katılınca otomatik sustur");
        m.put("Voice call timer & alone alert", "Sesli arama sayacı ve yalnız kalma uyarısı");
        m.put("Prevent AFK voice disconnect", "AFK sesli kanal bağlantısının kesilmesini önle");
        m.put("Native animation speed & smoothness", "Yerel animasyon hızı ve akıcılığı");
        m.put("Pin built-in Hermes bundle (disable OTA)", "Yerleşik Hermes paketini sabitle (OTA kapat)");
        m.put("Passkey re-sign compatibility hint", "Passkey yeniden imzalama uyumluluk ipucu");
        m.put("Unlimited rewind", "Sınırsız geri alma");
        m.put("Distance first on swipe cards", "Kaydırma kartlarında mesafeyi öne al");
        m.put("Block user button", "Kullanıcı engelleme düğmesi");
        m.put("Swipe statistics", "Kaydırma istatistikleri");
        m.put("Confirm before Super Like", "Süper Beğeni öncesi onayla");
        m.put("Daily swipe guard", "Günlük kaydırma sınırı koruması");
        m.put("Match notes vault", "Eşleşme notları kasası");
        m.put("Icebreaker templates", "Sohbet başlatıcı şablonlar");
        m.put("Ghost typing indicator", "Hayalet yazıyor göstergesi");
        m.put("Focus Pomodoro listening timer", "Odaklanma Pomodoro dinleme sayacı");
        m.put("Queue remaining time calculator", "Sıra kalan süre hesaplayıcı");
        m.put("Play Next queue insertion", "Sırada Sonraki olarak ekle");
        m.put("Skip song parts", "Şarkı bölümlerini atla");
        m.put("Audio channel balance (L/R)", "Ses kanalı dengesi (Sol/Sağ)");
        m.put("Watchlist notes", "İzleme listesi notları");
        m.put("Scene bookmarks", "Sahne yer imleri");
        m.put("Ear health guard", "Kulak sağlığı koruması");
        m.put("Per-device audio profiles", "Cihaz bazlı ses profilleri");
        m.put("Auto-pause on audio disconnect", "Kulaklık çıkınca otomatik duraklat");
        m.put("Volume key seek", "Ses tuşlarıyla sarma");
        m.put("HD cover art saver", "HD kapak görseli kaydedici");
        m.put("Track bookmarks", "Parça yer imleri");
        m.put("Quick reply templates", "Hızlı yanıt şablonları");
        m.put("Chat focus timer", "Sohbet odaklanma sayacı");
        m.put("Keep unsent messages", "Geri alınan mesajları koru");
        m.put("Keep deleted messages", "Silinen mesajları koru");
        m.put("Grayscale reading mode", "Gri tonlamalı okuma modu");
        m.put("Local notes vault", "Yerel not kasası");
        m.put("Open a board first", "Önce bir satranç tahtası açın");
        m.put("Review on Chess.com", "Chess.com'da incele");
        m.put("Castles kingside", "Kısa rok");
        m.put("Castles queenside", "Uzun rok");
        m.put(" takes ", " alır ");
        m.put(" equals ", " terfi ");
        m.put("Press Back again to exit Spotify", "Spotify'dan çıkmak için Geri tuşuna tekrar basın");
        m.put("Open Spotify X0R Settings", "Spotify X0R Ayarlarını Aç");
        m.put("Spotify X0R Settings", "Spotify X0R Ayarları");
        m.put("Feature name copied", "Özellik adı kopyalandı");
        m.put("Back", "Geri");
        m.put("Later", "Sonra");
        m.put("Restart now", "Şimdi yeniden başlat");
        m.put("No matching settings found.", "Eşleşen ayar bulunamadı.");
        m.put("No matching features found.", "Eşleşen özellik bulunamadı.");
        m.put("Clean Cache", "Önbelleği Temizle");
        m.put("Copy JSON", "JSON Kopyala");
        m.put("Import JSON", "JSON İçe Aktar");
        m.put("Muted Keywords", "Sessize Alınan Kelimeler");
        m.put("Set PIN", "PIN Ayarla");
        m.put("Change / Clear PIN", "PIN Değiştir / Sil");
        m.put("Save PIN", "PIN Kaydet");
        m.put("Clear PIN", "PIN Sil");
        m.put("PATCHED", "YAMALANDI");
        m.put("OFF", "KAPALI");
        m.put("ON", "AÇIK");
        m.put("Master Pause", "Ana Duraklatma");
        m.put("Search 130+ Zalo X0R settings…", "130+ Zalo X0R ayarında ara…");
        m.put("Search 23 Facebook X0R features...", "23 Facebook X0R özelliğinde ara...");

        EXACT = Collections.unmodifiableMap(m);

        // Structured English patch-title prefix rules for graceful Turkish phrasing
        // when a per-app string isn't in EXACT yet (never mutates format args or URLs).
        PREFIX_RULES = new String[][] {
            { "Hide ", "Gizle: " },
            { "Disable ", "Devre dışı bırak: " },
            { "Remove ", "Kaldır: " },
            { "Block ", "Engelle: " },
            { "Enable ", "Etkinleştir: " },
            { "Unlock ", "Kilidi aç: " },
            { "Custom ", "Özel: " },
            { "Confirm before ", "Öncesinde onayla: " },
            { "Install beside stock ", "Orijinal uygulamanın yanına kur (Klon): " },
            { "Always ", "Her zaman: " },
            { "Keep ", "Koru: " },
            { "Auto-", "Otomatik " },
        };
    }

    private AuroraTrDictionary() { }

    /**
     * Translates an English string to Turkish using exact dictionary match first,
     * then standardized patch-title prefix adaptation (skipping strings with URLs or raw codes).
     */
    public static String translate(String en) {
        if (en == null || en.isEmpty()) return en == null ? "" : en;
        String exact = EXACT.get(en);
        if (exact != null) return exact;

        String trimmed = en.trim();
        if (!trimmed.equals(en)) {
            String tExact = EXACT.get(trimmed);
            if (tExact != null) return tExact;
        }

        // Handle dynamic counts like "12 / 40 active"
        if (trimmed.endsWith(" active") && trimmed.indexOf('/') > 0) {
            return trimmed.substring(0, trimmed.length() - " active".length()) + " etkin";
        }
        if (trimmed.startsWith("Restored ") && trimmed.endsWith(" settings")
                && trimmed.length() > "Restored ".length() + " settings".length()) {
            String n = trimmed.substring("Restored ".length(), trimmed.length() - " settings".length());
            if (isAsciiDigits(n)) {
                return n + " ayar geri yüklendi";
            }
        }
        if (trimmed.startsWith("Locked out for ") && trimmed.endsWith("s")
                && trimmed.length() > "Locked out for ".length() + 1) {
            String n = trimmed.substring("Locked out for ".length(), trimmed.length() - 1);
            if (isAsciiDigits(n)) {
                return n + " sn boyunca kilitlendi";
            }
        }
        if (trimmed.startsWith("Wait ") && trimmed.endsWith("s")
                && trimmed.length() > "Wait ".length() + 1) {
            String n = trimmed.substring("Wait ".length(), trimmed.length() - 1);
            if (isAsciiDigits(n)) {
                return n + " sn bekleyin";
            }
        }

        // Preserve URLs and technical-only strings untouched
        if (trimmed.contains("://") || trimmed.startsWith("com.") || trimmed.startsWith("app.")) {
            return en;
        }

        // Apply prefix translation only to short title-like labels without format specifiers
        if (trimmed.length() <= 68 && !trimmed.contains("%")) {
            for (String[] rule : PREFIX_RULES) {
                if (trimmed.startsWith(rule[0]) && trimmed.length() > rule[0].length() + 2) {
                    return rule[1] + trimmed.substring(rule[0].length());
                }
            }
        }
        return en;
    }

    /** Returns the number of exact Turkish phrase entries in the shared dictionary. */
    public static int exactEntryCount() {
        return EXACT.size();
    }

    /** Returns true if an exact native Turkish translation exists for {@code en}. */
    public static boolean hasExact(String en) {
        return en != null && EXACT.containsKey(en.trim());
    }

    private static boolean isAsciiDigits(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }
}
