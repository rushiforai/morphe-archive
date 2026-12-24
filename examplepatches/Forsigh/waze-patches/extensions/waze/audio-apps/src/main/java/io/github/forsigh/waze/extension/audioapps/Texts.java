package io.github.forsigh.waze.extension.audioapps;

import android.content.Context;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import io.github.forsigh.waze.extension.audioapps.settings.ForsighSettings;

/**
 * The few visible strings, in the languages Waze ships. Literals rather than resources: an extension
 * ships no resource table. The language is Waze's own (a per-app language included), English otherwise.
 */
final class Texts {

    /** key -> language -> text; English is the fallback under "en". */
    private static final Map<String, Map<String, String>> TEXTS = new HashMap<>();

    static {
        put("add", "Add app",
                "fr", "Ajouter", "de", "Hinzufügen", "es", "Añadir", "it", "Aggiungi", "pt", "Adicionar",
                "nl", "Toevoegen", "pl", "Dodaj", "ru", "Добавить", "uk", "Додати", "tr", "Ekle",
                "ar", "إضافة", "hi", "जोड़ें", "id", "Tambah", "ms", "Tambah", "th", "เพิ่ม",
                "vi", "Thêm", "ja", "追加", "ko", "추가", "zh", "添加", "zh_TW", "新增",
                "sv", "Lägg till", "fi", "Lisää", "et", "Lisa", "hu", "Hozzáadás",
                "bg", "Добави", "cs", "Přidat", "da", "Tilføj", "el", "Προσθήκη", "hr", "Dodaj", "lt", "Pridėti",
                "nb", "Legg til", "ro", "Adaugă", "sk", "Pridať", "sl", "Dodaj");
        put("back", "Back",
                "fr", "Retour", "de", "Zurück", "es", "Atrás", "it", "Indietro", "pt", "Voltar",
                "nl", "Terug", "pl", "Wstecz", "ru", "Назад", "uk", "Назад", "tr", "Geri",
                "ar", "رجوع", "hi", "वापस", "id", "Kembali", "ms", "Kembali", "th", "ย้อนกลับ",
                "vi", "Quay lại", "ja", "戻る", "ko", "뒤로", "zh", "返回", "zh_TW", "返回",
                "sv", "Tillbaka", "fi", "Takaisin", "et", "Tagasi", "hu", "Vissza",
                "bg", "Назад", "cs", "Zpět", "da", "Tilbage", "el", "Πίσω", "hr", "Natrag", "lt", "Atgal",
                "nb", "Tilbake", "ro", "Înapoi", "sk", "Späť", "sl", "Nazaj");
        put("title", "Audio apps",
                "fr", "Applications audio", "de", "Audio-Apps", "es", "Apps de audio", "it", "App audio",
                "pt", "Apps de áudio", "nl", "Audio-apps", "pl", "Aplikacje audio", "ru", "Аудиоприложения",
                "uk", "Аудіозастосунки", "tr", "Ses uygulamaları", "ar", "تطبيقات الصوت",
                "hi", "ऑडियो ऐप्स", "id", "Aplikasi audio", "ms", "Apl audio", "th", "แอปเสียง",
                "vi", "Ứng dụng âm thanh", "ja", "オーディオアプリ", "ko", "오디오 앱", "zh", "音频应用",
                "zh_TW", "音訊應用程式", "sv", "Ljudappar", "fi", "Äänisovellukset", "et", "Heliäpid",
                "hu", "Hangalkalmazások",
                "bg", "Аудио приложения", "cs", "Zvukové aplikace", "da", "Lydapps", "el", "Εφαρμογές ήχου",
                "hr", "Audio aplikacije", "lt", "Garso programėlės", "nb", "Lydapper", "ro", "Aplicații audio",
                "sk", "Zvukové aplikácie", "sl", "Zvočne aplikacije");
        put("subtitle", "Choose the apps Waze offers in its audio player.",
                "fr", "Choisissez les applications que Waze propose dans son lecteur audio.",
                "de", "Wähle die Apps, die Waze in seinem Audioplayer anbietet.",
                "es", "Elige las apps que Waze ofrece en su reproductor de audio.",
                "it", "Scegli le app che Waze propone nel suo lettore audio.",
                "pt", "Escolha os apps que o Waze oferece no player de áudio.",
                "nl", "Kies de apps die Waze in de audiospeler aanbiedt.",
                "pl", "Wybierz aplikacje, które Waze pokazuje w odtwarzaczu audio.",
                "ru", "Выберите приложения, которые Waze покажет в аудиоплеере.",
                "uk", "Виберіть застосунки, які Waze покаже в аудіоплеєрі.",
                "tr", "Waze'in ses oynatıcısında sunacağı uygulamaları seçin.",
                "ar", "اختر التطبيقات التي يعرضها Waze في مشغّل الصوت.",
                "hi", "चुनें कि Waze अपने ऑडियो प्लेयर में कौन-से ऐप दिखाए।",
                "id", "Pilih aplikasi yang ditawarkan Waze di pemutar audionya.",
                "ms", "Pilih apl yang ditawarkan Waze dalam pemain audionya.",
                "th", "เลือกแอปที่ Waze จะแสดงในเครื่องเล่นเสียง",
                "vi", "Chọn các ứng dụng Waze hiển thị trong trình phát âm thanh.",
                "ja", "Waze のオーディオプレーヤーに表示するアプリを選んでください。",
                "ko", "Waze 오디오 플레이어에 표시할 앱을 선택하세요.",
                "zh", "选择 Waze 音频播放器中提供的应用。",
                "zh_TW", "選擇 Waze 音訊播放器中提供的應用程式。",
                "sv", "Välj vilka appar Waze erbjuder i sin ljudspelare.",
                "fi", "Valitse sovellukset, joita Waze tarjoaa äänisoittimessaan.",
                "et", "Vali rakendused, mida Waze oma helipleieris pakub.",
                "hu", "Válaszd ki, mely alkalmazásokat kínálja a Waze a lejátszójában.",
                "bg", "Избери приложенията, които Waze предлага в аудио плейъра си.",
                "cs", "Vyberte aplikace, které Waze nabízí ve svém přehrávači.",
                "da", "Vælg de apps, Waze tilbyder i sin lydafspiller.",
                "el", "Διάλεξε τις εφαρμογές που προσφέρει το Waze στο πρόγραμμα αναπαραγωγής του.",
                "hr", "Odaberi aplikacije koje Waze nudi u svom audio playeru.",
                "lt", "Pasirink programėles, kurias Waze siūlo savo garso grotuve.",
                "nb", "Velg appene Waze tilbyr i lydspilleren sin.",
                "ro", "Alege aplicațiile pe care Waze le oferă în playerul audio.",
                "sk", "Vyberte aplikácie, ktoré Waze ponúka vo svojom prehrávači.",
                "sl", "Izberi aplikacije, ki jih Waze ponuja v svojem predvajalniku.");
        put("empty", "No media app found on this phone.",
                "fr", "Aucune application multimédia trouvée sur ce téléphone.",
                "de", "Keine Medien-App auf diesem Telefon gefunden.",
                "es", "No se encontró ninguna app multimedia en este teléfono.",
                "it", "Nessuna app multimediale trovata su questo telefono.",
                "pt", "Nenhum app de mídia encontrado neste telefone.",
                "nl", "Geen media-app gevonden op deze telefoon.",
                "pl", "Nie znaleziono aplikacji multimedialnej na tym telefonie.",
                "ru", "На этом телефоне не найдено медиаприложений.",
                "uk", "На цьому телефоні не знайдено медіазастосунків.",
                "tr", "Bu telefonda medya uygulaması bulunamadı.",
                "ar", "لم يُعثر على أي تطبيق وسائط على هذا الهاتف.",
                "hi", "इस फ़ोन पर कोई मीडिया ऐप नहीं मिला।",
                "id", "Tidak ada aplikasi media di ponsel ini.",
                "ms", "Tiada apl media ditemui pada telefon ini.",
                "th", "ไม่พบแอปสื่อในโทรศัพท์เครื่องนี้",
                "vi", "Không tìm thấy ứng dụng đa phương tiện nào trên điện thoại này.",
                "ja", "このスマートフォンにメディアアプリが見つかりません。",
                "ko", "이 휴대전화에서 미디어 앱을 찾을 수 없습니다.",
                "zh", "此手机上未找到媒体应用。",
                "zh_TW", "這支手機上找不到媒體應用程式。",
                "sv", "Ingen medieapp hittades på telefonen.",
                "fi", "Puhelimesta ei löytynyt mediasovelluksia.",
                "et", "Selles telefonis ei leitud ühtegi meediarakendust.",
                "hu", "Nem található médiaalkalmazás ezen a telefonon.",
                "bg", "На този телефон не е намерено медийно приложение.",
                "cs", "V tomto telefonu nebyla nalezena žádná mediální aplikace.",
                "da", "Der blev ikke fundet nogen medieapp på denne telefon.",
                "el", "Δεν βρέθηκε εφαρμογή πολυμέσων σε αυτό το τηλέφωνο.",
                "hr", "Na ovom telefonu nema nijedne medijske aplikacije.",
                "lt", "Šiame telefone nerasta medijos programėlių.",
                "nb", "Fant ingen medieapper på denne telefonen.",
                "ro", "Nu s-a găsit nicio aplicație media pe acest telefon.",
                "sk", "V tomto telefóne sa nenašla žiadna mediálna aplikácia.",
                "sl", "V tem telefonu ni najdene nobene predstavnostne aplikacije.");
        put("done", "Done",
                "fr", "Terminé", "de", "Fertig", "es", "Listo", "it", "Fine", "pt", "Concluído",
                "nl", "Klaar", "pl", "Gotowe", "ru", "Готово", "uk", "Готово", "tr", "Bitti",
                "ar", "تم", "hi", "हो गया", "id", "Selesai", "ms", "Selesai", "th", "เสร็จสิ้น",
                "vi", "Xong", "ja", "完了", "ko", "완료", "zh", "完成", "zh_TW", "完成",
                "sv", "Klar", "fi", "Valmis", "et", "Valmis", "hu", "Kész",
                "bg", "Готово", "cs", "Hotovo", "da", "Færdig", "el", "Τέλος", "hr", "Gotovo", "lt", "Atlikta",
                "nb", "Ferdig", "ro", "Gata", "sk", "Hotovo", "sl", "Končano");
        put("restart", "Waze restarts to apply changes.",
                "fr", "Waze redémarre pour appliquer les changements.",
                "de", "Waze startet neu, um die Änderungen zu übernehmen.",
                "es", "Waze se reinicia para aplicar los cambios.",
                "it", "Waze si riavvia per applicare le modifiche.",
                "pt", "O Waze reinicia para aplicar as alterações.",
                "nl", "Waze start opnieuw om de wijzigingen toe te passen.",
                "pl", "Waze uruchomi się ponownie, aby zastosować zmiany.",
                "ru", "Waze перезапустится, чтобы применить изменения.",
                "uk", "Waze перезапуститься, щоб застосувати зміни.",
                "tr", "Değişiklikleri uygulamak için Waze yeniden başlar.",
                "ar", "يُعاد تشغيل Waze لتطبيق التغييرات.",
                "hi", "बदलाव लागू करने के लिए Waze फिर से शुरू होगा।",
                "id", "Waze dimulai ulang untuk menerapkan perubahan.",
                "ms", "Waze dimulakan semula untuk menggunakan perubahan.",
                "th", "Waze จะเริ่มใหม่เพื่อใช้การเปลี่ยนแปลง",
                "vi", "Waze sẽ khởi động lại để áp dụng thay đổi.",
                "ja", "変更を適用するため Waze が再起動します。",
                "ko", "변경 사항을 적용하기 위해 Waze가 다시 시작됩니다.",
                "zh", "Waze 将重新启动以应用更改。",
                "zh_TW", "Waze 將重新啟動以套用變更。",
                "sv", "Waze startar om för att tillämpa ändringarna.",
                "fi", "Waze käynnistyy uudelleen muutosten käyttöönottoa varten.",
                "et", "Waze taaskäivitub muudatuste rakendamiseks.",
                "hu", "A Waze újraindul a módosítások alkalmazásához.",
                "bg", "Waze се рестартира, за да приложи промените.",
                "cs", "Waze se restartuje, aby se změny projevily.",
                "da", "Waze genstarter for at anvende ændringerne.",
                "el", "Το Waze επανεκκινείται για να εφαρμόσει τις αλλαγές.",
                "hr", "Waze se ponovno pokreće radi primjene promjena.",
                "lt", "Waze paleidžiama iš naujo, kad pakeitimai įsigaliotų.",
                "nb", "Waze starter på nytt for å bruke endringene.",
                "ro", "Waze repornește ca să aplice modificările.",
                "sk", "Waze sa reštartuje, aby sa zmeny prejavili.",
                "sl", "Waze se znova zažene, da uveljavi spremembe.");
    }

    private Texts() {
    }

    private static void put(String key, String english, String... pairs) {
        Map<String, String> byLanguage = new HashMap<>();
        byLanguage.put("en", english);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            byLanguage.put(pairs[i], pairs[i + 1]);
        }
        TEXTS.put(key, byLanguage);
    }

    /** Waze's language: its own configuration (per-app language included), else the system's. */
    private static String language() {
        Locale locale = null;
        try {
            Context context = AudioApps.appContext();
            if (context != null) {
                // the language picked in Forsigh Patches comes first
                String chosen = ForsighSettings.text(context, ForsighSettings.KEY_PANEL_LANG, "");
                if (!chosen.isEmpty()) {
                    return chosen;
                }
                locale = context.getResources().getConfiguration().getLocales().get(0);
            }
        } catch (Throwable ignored) {
            // fall back to the default locale
        }
        if (locale == null) {
            locale = Locale.getDefault();
        }
        String language = locale.getLanguage();
        if ("in".equals(language)) {
            return "id"; // legacy code for Indonesian
        }
        if ("no".equals(language)) {
            return "nb"; // Waze's Norwegian locale carries the older code
        }
        if ("zh".equals(language)) {
            String script = locale.getScript();
            String country = locale.getCountry();
            boolean traditional = "Hant".equals(script)
                    || (script.isEmpty() && ("TW".equals(country) || "HK".equals(country) || "MO".equals(country)));
            return traditional ? "zh_TW" : "zh";
        }
        return language;
    }

    private static String text(String key) {
        Map<String, String> byLanguage = TEXTS.get(key);
        String text = byLanguage.get(language());
        return text != null ? text : byLanguage.get("en");
    }

    /** Label under the tile in Waze's audio panel. */
    static String addTile() {
        return text("add");
    }

    /** The row that goes back up in the folders of Waze's audio list. */
    static String back() {
        return text("back");
    }

    static String title() {
        return text("title");
    }

    static String subtitle() {
        return text("subtitle");
    }

    static String empty() {
        return text("empty");
    }

    static String done() {
        return text("done");
    }

    static String restartNote() {
        return text("restart");
    }
}
