#!/usr/bin/env python3
"""Add the 0.1.25 feature strings (#22/#23 + viewer upgrade) to all 29 i18n files at once.

Each entry is a real translation per locale; the English key set comes from scripts/i18n_strings.cjs.
Run once, then delete or keep for the next release (it is idempotent: existing keys are left alone).
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
I18N = ROOT / "patches/src/main/resources/fifix/i18n"

# english -> {code: translation}
NEW_STRINGS = {
    "Sharp emoji corners": {
        "de": "Eckige Emojis", "fr": "Angles vifs des émojis", "es": "Esquinas angulosas de emojis",
        "it": "Angoli netti delle emoji", "pt-BR": "Cantinhos retos de emojis", "nl": "Scherpe emoji-hoeken",
        "sv": "Fyrkantiga emojis", "da": "Kantede emojis", "no": "Kantede emojis", "fi": "Kantikuvat",
        "pl": "Ostre rogi emotkonów", "cs": "Ostré rohy emotikonů", "hu": "Szögletes emojik",
        "ro": "Colțuri drepte pentru emoji", "bg": "Прави ъгли на емоджитата", "el": "Μιτιά ζώνες emoji",
        "tr": "Keskin emoji köşeleri", "ru": "Прямые углы эмодзи", "uk": "Прямі кути емодзі",
        "hi": "इमोजी के नुकीले कोने", "th": "มุมโปร่งแสดงอิโมจิ", "vi": "Góc vuông cho biểu tượng cảm xúc",
        "id": "Sudut siku untuk emoji", "ja": "絵文字の直角コーナー", "ko": "이모지 직각 모서리",
        "zh-CN": "表情直角边角", "zh-TW": "表情符號直角", "hr": "Oštri kutovi emojija",
        "lt": "Aštrieji jaustukų kampai", "en": "Sharp emoji corners",
    },
    "Draws custom and animated (Nitro) emojis in chat with sharp corners instead of rounded ones. Thanks to @itserenx for the report (#23).": {
        "de": "Zeichnet eigene und animierte (Nitro-)Emojis im Chat mit eckigen statt runden Ecken. Danke an @itserenx für den Bericht (#23).",
        "fr": "Affiche les émojis personnalisés et animés (Nitro) avec des angles vifs au lieu d'arrondis dans la discussion. Merci à @itserenx pour le signalement (#23).",
        "es": "Dibuja los emojis personalizados y animados (Nitro) en el chat con esquinas rectas en lugar de redondeadas. Gracias a @itserenx por el informe (#23).",
        "it": "Disegna le emoji personalizzate e animate (Nitro) in chat con angoli netti invece che arrotondati. Grazie a @itserenx per la segnalazione (#23).",
        "pt-BR": "Desenha emojis personalizados e animados (Nitro) no chat com cantos retos em vez de arredondados. Obrigado a @itserenx pelo relato (#23).",
        "nl": "Tekent eigen en geanimeerde (Nitro-)emoji's in de chat met scherpe hoeken in plaats van ronde. Dank aan @itserenx voor de melding (#23).",
        "sv": "Ritar egna och animerade (Nitro-)emojis i chatten med raka hörn istället för rundade. Tack till @itserenx för rapporten (#23).",
        "da": "Tegner egne og animerede (Nitro-)emojis i chatten med skarpe hjørner i stedet for runde. Tak til @itserenx for rapporten (#23).",
        "no": "Tegner egne og animerte (Nitro-)emojis i chatten med rette hjørner i stedet for rundede. Takk til @itserenx for rapporten (#23).",
        "fi": "Piirtää omat ja animoidut (Nitro-)jaustukuvat chatissa suorilla kulmilla pyörien sijaan. Kiitos @itserenx raportista (#23).",
        "pl": "Rysuje niestandardowe i animowane (Nitro) emotikony na czacie z ostrymi rogami zamiast zaokrąglonych. Dziękujemy @itserenx za zgłoszenie (#23).",
        "cs": "Kreslí vlastní a animované (Nitro) emotikony v chatu s ostrými rohy místo zaoblených. Díky @itserenx za hlášení (#23).",
        "hu": "A saját és animált (Nitro) emojikat a csevegésben szöges, nem kerekített sarkokkal rajzolja. Köszönjük @itserenx a bejelentést (#23).",
        "ro": "Desenează emoji-urile personalizate și animate (Nitro) în chat cu colțuri drepte în loc de rotunjite. Mulțumim @itserenx pentru raport (#23).",
        "bg": "Рисува персонализираните и анимирани (Nitro) емоджита в чата с прави ъгли вместо заоблени. Благодарение на @itserenx за доклада (#23).",
        "el": "Σχεδιάζει τα προσαρμοσμένα και κινούμενα (Nitro) emoji στη συνομιλία με ίσιες γωνίες αντί για στρογγυλεμένες. Ευχαριστούμε τον @itserenx για την αναφορά (#23).",
        "tr": "Sohbet özel ve animasyonlu (Nitro) emojileri yuvarlak değil keskin köşelerle çizer. Bildirim için @itserenx'e teşekkürler (#23).",
        "ru": "Рисует пользовательские и анимированные (Nitro) эмодзи в чате с прямыми углами вместо скруглённых. Спасибо @itserenx за сообщение (#23).",
        "uk": "Малює власні та анімовані (Nitro) емодзі в чаті з прямими кутами замість заокруглених. Дякуємо @itserenx за звіт (#23).",
        "hi": "चैट में कस्टम और एनिमेटेड (नाइट्रो) इमोजी को गोल कोनों के बजाय नुकीले कोनों के साथ दिखाता है। रिपोर्ट के लिए @itserenx का धन्यवाद (#23)।",
        "th": "วาดอิโมจิที่กำหนดเองและเคลื่อนไหวได้ (Nitro) ในแชทด้วยมุมตรงแทนมุมโค้ง ขอบคุณ @itserenx ที่รายงาน (#23)",
        "vi": "Vẽ biểu tượng cảm xúc tùy chỉnh và động (Nitro) trong chat với góc vuông thay vì bo tròn. Cảm ơn @itserenx đã báo cáo (#23).",
        "id": "Menggambar emoji kustom dan animasi (Nitro) di chat dengan sudut siku alih-alih membulat. Terima kasih @itserenx atas laporannya (#23).",
        "ja": "チャット内のカスタム絵文字とアニメーション絵文字（Nitro）を丸みのある角ではなく直角で描画します。ご報告の @itserenx さんに感謝します（#23）。",
        "ko": "채팅에서 커스텀 및 애니메이션(닉트로) 이모지를 둥근 모서리 대신 직각으로 그립니다. 제보해 주신 @itserenx님께 감사드립니다 (#23).",
        "zh-CN": "在聊天中以直角而非圆角绘制自定义和动画（Nitro）表情。感谢 @itserenx 的反馈（#23）。",
        "zh-TW": "在聊天中以直角而非圓角繪製自訂與動態（Nitro）表情符號。感謝 @itserenx 的回報（#23）。",
        "hr": "Crta prilagođene i animirane (Nitro) emojije u chatu s oštrim kutovima umjesto zaobljenih. Hvala @itserenx na prijavi (#23).",
        "lt": "Pokalbyje piešia tinkintus ir animuotus (Nitro) jaustukus aštriais, o ne suapvalintais kampais. Dėkojame @itserenx už pranešimą (#23).",
        "en": "Draws custom and animated (Nitro) emojis in chat with sharp corners instead of rounded ones. Thanks to @itserenx for the report (#23).",
    },
    "Animated emojis only": {
        "de": "Nur animierte Emojis", "fr": "Émojis animés uniquement", "es": "Solo emojis animados",
        "it": "Solo emoji animate", "pt-BR": "Somente emojis animados", "nl": "Alleen geanimeerde emoji's",
        "sv": "Endast animerade emojis", "da": "Kun animerede emojis", "no": "Kun animerte emojis",
        "fi": "Vain animoidut jaustukuvat", "pl": "Tylko animowane emotikony", "cs": "Pouze animované emotikony",
        "hu": "Csak animált emojik", "ro": "Doar emoji animate", "bg": "Само анимирани емоджита",
        "el": "Μόνο κινούμενα emoji", "tr": "Sadece animasyonlu emojiler", "ru": "Только анимированные эмодзи",
        "uk": "Лише анімовані емодзі", "hi": "केवल एनिमेटेड इमोजी", "th": "เฉพาะอิโมจิที่เคลื่อนไหว",
        "vi": "Chỉ biểu tượng động", "id": "Hanya emoji animasi", "ja": "アニメーション絵文字のみ",
        "ko": "애니메이션 이모지만", "zh-CN": "仅限动画表情", "zh-TW": "僅限動態表情符號",
        "hr": "Samo animirani emojiji", "lt": "Tik animuoti jaustukai", "en": "Animated emojis only",
    },
    "Leaves non-animated custom emojis rounded, the way Discord draws them.": {
        "de": "Nicht animierte eigene Emojis bleiben eckig-rund, wie Discord sie zeichnet.",
        "fr": "Laisse les émojis personnalisés non animés arrondis, comme Discord les dessine.",
        "es": "Deja los emojis personalizados no animados redondeados, como los dibuja Discord.",
        "it": "Lascia le emoji personalizzate non animate arrotondate, come le disegna Discord.",
        "pt-BR": "Mantém emojis personalizados não animados arredondados, como o Discord os desenha.",
        "nl": "Laat niet-geanimeerde eigen emoji's rond, zoals Discord ze tekent.",
        "sv": "Låter icke-animerade egna emojis förbli rundade, som Discord ritar dem.",
        "da": "Lader ikke-animerede egne emojis forblive rundede, som Discord tegner dem.",
        "no": "La ikke-animerte egne emojis forbli rundede, som Discord tegner dem.",
        "fi": "Jättää ei-animatoidut omat jaustukuvat pyöreiksi, kuten Discord ne piirtää.",
        "pl": "Pozostawia nieanimowane emotikony niestandardowe zaokrąglone, tak jak rysuje je Discord.",
        "cs": "Neanimované vlastní emotikony zůstávají zaoblené, jak je kreslí Discord.",
        "hu": "A nem animált saját emojik kerekek maradnak, ahogy a Discord rajzolja őket.",
        "ro": "Emoji-urile personalizate animate rămân rotunjite, așa cum le desenează Discord.",
        "bg": "Неанимираните персонализирани емоджита остават заоблени, както ги рисува Discord.",
        "el": "Τα μη κινούμενα προσαρμοσμένα emoji παραμένουν στρογγυλεμένα, όπως τα σχεδιάζει το Discord.",
        "tr": "Animasyonlu olmayan özel emojileri, Discord'un çizdiği gibi yuvarlak bırakır.",
        "ru": "Неанимированные пользовательские эмодзи остаются скруглёнными, как их рисует Discord.",
        "uk": "Неанімовані власні емодзі лишаються заокругленими, як їх малює Discord.",
        "hi": "गैर-एनिमेटेड कस्टम इमोजी को वैसे ही गोल रखता है जैसे Discord उन्हें दिखाता है।",
        "th": "ปล่อยให้อิโมจิที่กำหนดเองและไม่เคลื่อนไหวคงมุมโค้งตามที่ Discord วาดไว้",
        "vi": "Giữ các biểu tượng cảm xúc tùy chỉnh không động được bo tròn, như Discord vẽ chúng.",
        "id": "Membiarkan emoji kustom non-animasi tetap membulat, seperti Discord menggambarnya.",
        "ja": "アニメーションではないカスタム絵文字は、Discord が描くとおり丸みのあるままにします。",
        "ko": "애니메이션이 아닌 커스텀 이모지는 Discord가 그리는 대로 둥글게 둡니다.",
        "zh-CN": "非动画的自定义表情保持 Discord 原本的圆角绘制。",
        "zh-TW": "非動態的自訂表情符號保持 Discord 原本的圓角繪製。",
        "hr": "Neanimirane prilagođene emojije ostavlja zaobljenima, kako ih Discord crta.",
        "lt": "Neanimuotus tinkintus jaustukus palieka suapvalintus, kaip juos piešia Discord.",
        "en": "Leaves non-animated custom emojis rounded, the way Discord draws them.",
    },
    "Applies to": {
        "de": "Gilt für", "fr": "S'applique à", "es": "Se aplica a", "it": "Si applica a",
        "pt-BR": "Aplica-se a", "nl": "Geldt voor", "sv": "Gäller", "da": "Gælder for",
        "no": "Gjelder for", "fi": "Koskee", "pl": "Dotyczy", "cs": "Platí pro", "hu": "A következőkre vonatkozik",
        "ro": "Se aplică la", "bg": "Прилага се за", "el": "Ισχύει για", "tr": "Şunlara uygulanır",
        "ru": "Применяется к", "uk": "Застосовується до", "hi": "इ पर लागू होता है", "th": "ใช้กับ",
        "vi": "Áp dụng cho", "id": "Berlaku untuk", "ja": "対象", "ko": "다음에 적용",
        "zh-CN": "适用于", "zh-TW": "適用於", "hr": "Primjenjuje se na", "lt": "Taikoma", "en": "Applies to",
    },
    "Changes only how this phone draws emojis in chat. Server emoji images are never modified.": {
        "de": "Ändert nur, wie dieses Telefon Emojis im Chat zeichnet. Die Emoji-Bilder selbst werden nie verändert.",
        "fr": "Change uniquement la façon dont ce téléphone affiche les émojis dans la discussion. Les images des émojis ne sont jamais modifiées.",
        "es": "Solo cambia cómo este teléfono dibuja los emojis en el chat. Las imágenes de los emojis nunca se modifican.",
        "it": "Cambia solo come questo telefono disegna le emoji in chat. Le immagini delle emoji non vengono mai modificate.",
        "pt-BR": "Muda apenas como este telefone desenha emojis no chat. As imagens dos emojis nunca são modificadas.",
        "nl": "Verandert alleen hoe deze telefoon emoji's in de chat tekent. Emoji-afbeeldingen worden nooit gewijzigd.",
        "sv": "Ändrar bara hur denna telefon ritar emojis i chatten. Emoji-bilder ändras aldrig.",
        "da": "Ændrer kun, hvordan denne telefon tegner emojis i chatten. Emoji-billeder ændres aldrig.",
        "no": "Endrer bare hvordan denne telefonen tegner emojis i chatten. Emoji-bilder endres aldri.",
        "fi": "Muuttaa vain, miten tämä puhelin piirtää jaustukuvat chatissa. Jaustukuvien kuvia ei koskaan muuteta.",
        "pl": "Zmienia tylko sposób, w jaki ten telefon rysuje emotikony na czacie. Obrazy emotikonów nie są nigdy modyfikowane.",
        "cs": "Mění jen to, jak tento telefon kreslí emotikony v chatu. Obrázky emotikonů se nikdy nemění.",
        "hu": "Csak azt változtatja meg, hogyan rajzolja ez a telefon az emojikat a csevegésben. Emoji-képeket sosem módosít.",
        "ro": "Schimbă doar cum desenează acest telefon emoji-urile în chat. Imaginile emoji nu sunt niciodată modificate.",
        "bg": "Променя само как този телефон рисува емоджита в чата. Изображенията на емоджитата никога не се променят.",
        "el": "Αλλάζει μόνο πώς σχεδιάζει αυτό το τηλέφωνο τα emoji στη συνομιλία. Οι εικόνες emoji δεν τροποποιούνται ποτέ.",
        "tr": "Yalnızca bu telefonun emojileri sohbette nasıl çizdiğini değiştirir. Emoji görselleri asla değiştirilmez.",
        "ru": "Меняет лишь то, как этот телефон рисует эмодзи в чате. Сами изображения эмодзи никогда не изменяются.",
        "uk": "Змінює лише те, як цей телефон малює емодзі в чаті. Зображення емодзі ніколи не змінюються.",
        "hi": "केवल यह बदलता है कि यह फ़ोन चैट में इमोजी कैसे दिखाता है। इमोजी छवियाँ कभी संशोधित नहीं होतीं।",
        "th": "เปลี่ยนเพียงวิธีที่โทรศัพท์นี้วาดอิโมจิในแชทเท่านั้น ภาพอิโมจิไม่ถูกแก้ไข",
        "vi": "Chỉ thay đổi cách điện thoại này vẽ biểu tượng cảm xúc trong chat. Các hình ảnh biểu tượng không bao giờ bị sửa đổi.",
        "id": "Hanya mengubah cara ponsel ini menggambar emoji di chat. Gambar emoji tidak pernah diubah.",
        "ja": "この電話がチャットで絵文字を描画する方法だけを変更します。絵文字の画像そのものは決して変更されません。",
        "ko": "이 전화기가 채팅에서 이모지를 그리는 방식만 바꿉니다. 이모지 이미지 자체는 절대 수정되지 않습니다.",
        "zh-CN": "仅更改本手机在聊天中绘制表情的方式。服务器上的表情图片永远不会被修改。",
        "zh-TW": "僅變更本手機在聊天中繪製表情符號的方式。表情符號圖片本身絕不會被修改。",
        "hr": "Mijenja samo kako ovaj telefon crta emojije u chatu. Slike emojija se nikada ne mijenjaju.",
        "lt": "Keičia tik tai, kaip šis telefonas piešia jaustukus pokalbyje. Jaustukų vaizdai niekada nekeičiami.",
        "en": "Changes only how this phone draws emojis in chat. Server emoji images are never modified.",
    },
}


def main():
    codes = [l.strip() for l in (I18N / "index.txt").read_text().splitlines() if l.strip()]
    for english, table in NEW_STRINGS.items():
        for code in codes:
            path = I18N / f"{code}.json"
            pack = json.loads(path.read_text(encoding="utf-8"))
            pack["strings"].setdefault(english, table[code])
            path.write_text(json.dumps(pack, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"added {len(NEW_STRINGS)} strings to {len(codes)} files")


if __name__ == "__main__":
    main()
