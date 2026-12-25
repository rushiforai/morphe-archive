#!/usr/bin/env python3
"""Add the padded emoji link strings (#23, emojiPadding) to all 29 i18n files. Idempotent."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
I18N = ROOT / "patches/src/main/resources/fifix/i18n"

NEW_STRINGS = {
    "Whole emoji corners for everyone": {
        "de": "Ganze Emoji-Ecken für alle", "fr": "Coins d'émojis entiers pour tous", "es": "Esquinas de emojis completas para todos",
        "it": "Angoli delle emoji interi per tutti", "pt-BR": "Cantos dos emojis inteiros para todos",
        "nl": "Hele emoji-hoeken voor iedereen", "sv": "Hela emojihörn för alla", "da": "Hele emoji-hjørner for alle",
        "no": "Hele emojihjørner for alle", "fi": "Kokonaiset emojien kulmat kaikille",
        "pl": "Całe rogi emoji dla wszystkich", "cs": "Celé rohy emoji pro všechny", "hu": "Teljes emojisarkok mindenkinek",
        "ro": "Colțuri de emoji întregi pentru toți", "bg": "Цели ъгли на емоджитата за всички",
        "el": "Ολόκληρες γωνίες emoji για όλους", "tr": "Herkes için tam emoji köşeleri",
        "ru": "Целые углы эмодзи для всех", "uk": "Цілі кути емодзі для всіх", "hi": "सभी के लिए इमोजी के पूरे कोने",
        "th": "มุมอีโมจิครบถ้วนสำหรับทุกคน", "vi": "Góc emoji nguyên vẹn cho mọi người",
        "id": "Sudut emoji utuh untuk semua orang", "ja": "全員に絵文字の角を欠けずに表示",
        "ko": "모두에게 이모지 모서리 온전히 표시", "zh-CN": "让所有人看到完整的表情边角", "zh-TW": "讓所有人看到完整的表情符號邊角",
        "hr": "Cijeli kutovi emojija za sve", "lt": "Visiems matomi visi jaustukų kampai",
    },
    "Adds a clear edge around emojis, so nobody sees their corners cut off. These links go through wsrv.nl, a free image service that isn't run by Discord.": {
        "de": "Fügt um Emojis einen durchsichtigen Rand hinzu, damit bei niemandem die Ecken abgeschnitten werden. Diese Links laufen über wsrv.nl, einen kostenlosen Bilderdienst, der nicht von Discord betrieben wird.",
        "fr": "Ajoute un bord transparent autour des émojis, pour que personne ne voie leurs coins coupés. Ces liens passent par wsrv.nl, un service d'images gratuit qui n'est pas géré par Discord.",
        "es": "Añade un borde transparente alrededor de los emojis para que nadie vea sus esquinas cortadas. Estos enlaces pasan por wsrv.nl, un servicio de imágenes gratuito que no gestiona Discord.",
        "it": "Aggiunge un bordo trasparente attorno alle emoji, così nessuno vede gli angoli tagliati. Questi link passano per wsrv.nl, un servizio di immagini gratuito non gestito da Discord.",
        "pt-BR": "Adiciona uma borda transparente ao redor dos emojis, para que ninguém veja os cantos cortados. Esses links passam pelo wsrv.nl, um serviço de imagens gratuito que não é do Discord.",
        "nl": "Voegt een doorzichtige rand rond emoji's toe, zodat niemand afgesneden hoeken ziet. Deze links gaan via wsrv.nl, een gratis afbeeldingsdienst die niet van Discord is.",
        "sv": "Lägger till en genomskinlig kant runt emojis så att ingen ser avklippta hörn. Länkarna går via wsrv.nl, en gratis bildtjänst som inte drivs av Discord.",
        "da": "Tilføjer en gennemsigtig kant omkring emojis, så ingen ser afskårne hjørner. Disse links går gennem wsrv.nl, en gratis billedtjeneste, der ikke drives af Discord.",
        "no": "Legger til en gjennomsiktig kant rundt emojier, så ingen ser avkuttede hjørner. Disse lenkene går via wsrv.nl, en gratis bildetjeneste som ikke drives av Discord.",
        "fi": "Lisää emojien ympärille läpinäkyvän reunan, jotta kukaan ei näe leikattuja kulmia. Nämä linkit kulkevat wsrv.nl:n kautta. Se on ilmainen kuvapalvelu, jota Discord ei ylläpidä.",
        "pl": "Dodaje przezroczysty margines wokół emoji, żeby nikt nie widział uciętych rogów. Te linki przechodzą przez wsrv.nl, darmową usługę obrazów, której nie prowadzi Discord.",
        "cs": "Přidá kolem emoji průhledný okraj, aby nikdo neviděl oříznuté rohy. Tyto odkazy vedou přes wsrv.nl, bezplatnou obrázkovou službu, kterou neprovozuje Discord.",
        "hu": "Átlátszó szegélyt tesz az emojik köré, így senki sem látja levágva a sarkaikat. Ezek a linkek a wsrv.nl ingyenes képszolgáltatáson mennek át, amelyet nem a Discord üzemeltet.",
        "ro": "Adaugă o margine transparentă în jurul emoji-urilor, ca nimeni să nu le vadă colțurile tăiate. Aceste linkuri trec prin wsrv.nl, un serviciu gratuit de imagini care nu este administrat de Discord.",
        "bg": "Добавя прозрачен ръб около емоджитата, за да не вижда никой отрязани ъгли. Тези връзки минават през wsrv.nl, безплатна услуга за изображения, която не се управлява от Discord.",
        "el": "Προσθέτει διάφανο περιθώριο γύρω από τα emoji, ώστε κανείς να μη βλέπει κομμένες γωνίες. Αυτοί οι σύνδεσμοι περνούν από το wsrv.nl, μια δωρεάν υπηρεσία εικόνων που δεν ανήκει στο Discord.",
        "tr": "Emojilerin çevresine saydam bir kenar ekler, böylece kimse köşelerini kesik görmez. Bu bağlantılar, Discord'a ait olmayan ücretsiz görsel hizmeti wsrv.nl üzerinden geçer.",
        "ru": "Добавляет вокруг эмодзи прозрачный край, чтобы ни у кого не обрезались углы. Эти ссылки идут через wsrv.nl, бесплатный сервис изображений, который не принадлежит Discord.",
        "uk": "Додає навколо емодзі прозорий край, щоб ніхто не бачив обрізаних кутів. Ці посилання йдуть через wsrv.nl, безкоштовний сервіс зображень, який не належить Discord.",
        "hi": "इमोजी के चारों ओर पारदर्शी किनारा जोड़ता है, ताकि किसी को उनके कोने कटे हुए न दिखें। ये लिंक wsrv.nl से होकर जाते हैं, जो एक मुफ़्त इमेज सेवा है और Discord की नहीं है।",
        "th": "เพิ่มขอบโปร่งใสรอบอีโมจิ เพื่อไม่ให้ใครเห็นมุมถูกตัด ลิงก์เหล่านี้ผ่าน wsrv.nl ซึ่งเป็นบริการรูปภาพฟรีที่ไม่ได้ดำเนินการโดย Discord",
        "vi": "Thêm viền trong suốt quanh emoji để không ai thấy góc bị cắt. Các liên kết này đi qua wsrv.nl, một dịch vụ hình ảnh miễn phí không do Discord vận hành.",
        "id": "Menambahkan pinggiran transparan di sekeliling emoji, supaya tidak ada yang melihat sudutnya terpotong. Tautan ini lewat wsrv.nl, layanan gambar gratis yang bukan milik Discord.",
        "ja": "絵文字の周りに透明な余白を付け、誰が見ても角が切れないようにします。リンクは、Discord が運営していない無料の画像サービス wsrv.nl を経由します。",
        "ko": "이모지 둘레에 투명한 여백을 넣어 누구에게도 모서리가 잘려 보이지 않게 합니다. 이 링크는 Discord가 운영하지 않는 무료 이미지 서비스 wsrv.nl을 거칩니다.",
        "zh-CN": "在表情周围加上透明边缘，这样任何人都不会看到边角被切掉。这些链接会经过 wsrv.nl，这是一项并非由 Discord 运营的免费图片服务。",
        "zh-TW": "在表情符號周圍加上透明邊緣，這樣任何人都不會看到邊角被切掉。這些連結會經過 wsrv.nl，這是一項並非由 Discord 營運的免費圖片服務。",
        "hr": "Dodaje proziran rub oko emojija, tako da nitko ne vidi odrezane kutove. Ove poveznice idu preko wsrv.nl, besplatne usluge za slike koju ne vodi Discord.",
        "lt": "Prideda skaidrų kraštą aplink jaustukus, kad niekas nematytų nukirptų kampų. Šios nuorodos eina per wsrv.nl – nemokamą paveikslėlių paslaugą, kurios nevaldo „Discord“.",
    },
}


def main():
    codes = [l.strip() for l in (I18N / "index.txt").read_text().splitlines() if l.strip()]
    for code in codes:
        path = I18N / f"{code}.json"
        pack = json.loads(path.read_text(encoding="utf-8"))
        for english, table in NEW_STRINGS.items():
            pack["strings"].setdefault(english, table[code])
        path.write_text(json.dumps(pack, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"added {len(NEW_STRINGS)} strings to {len(codes)} files")


if __name__ == "__main__":
    main()
