#!/usr/bin/env python3
"""Add the Emoji corners group of Send Nitro stickers and emojis as links (#23) to all 29 i18n files. Idempotent."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
I18N = ROOT / "patches/src/main/resources/fifix/i18n"

GROUP = "Emoji corners"
SHARP = "Sharp corners on my screen"
SHARP_HINT = "Only on this phone, for emojis sent as links by you or anyone else. Works even while sending as links is off."
WHOLE_HINT = ("For emojis you send from now on: adds a clear edge, so nobody sees their corners cut off. "
              "These links go through wsrv.nl, a free image service that isn't run by Discord.")
WHOLE_HINT_OLD = ("Adds a clear edge around emojis, so nobody sees their corners cut off. "
                  "These links go through wsrv.nl, a free image service that isn't run by Discord.")
# The old page of Sharp emoji corners is gone, and so is its note.
UNUSED = [WHOLE_HINT_OLD, "Changes only how this phone draws emojis. Server emoji images are never modified."]

# code: (group title, sharp title, sharp hint, whole hint)
TEXTS = {
    "bg": ("Ъгли на емоджитата", "Прави ъгли на моя екран",
           "Само на този телефон, за емоджита, изпратени като връзки от теб или от други. Работи дори когато изпращането като връзки е изключено.",
           "За емоджитата, които изпращаш оттук нататък: добавя прозрачен ръб, за да не вижда никой отрязани ъгли. Тези връзки минават през wsrv.nl, безплатна услуга за изображения, която не се управлява от Discord."),
    "cs": ("Rohy emoji", "Ostré rohy na mé obrazovce",
           "Jen v tomto telefonu, pro emoji poslaná jako odkazy tebou i ostatními. Funguje, i když je posílání jako odkazy vypnuté.",
           "Pro emoji, která od teď pošleš: přidá průhledný okraj, aby nikdo neviděl oříznuté rohy. Tyto odkazy vedou přes wsrv.nl, bezplatnou obrázkovou službu, kterou neprovozuje Discord."),
    "da": ("Emoji-hjørner", "Skarpe hjørner på min skærm",
           "Kun på denne telefon, for emojis sendt som links af dig eller andre. Virker også, når afsendelse som links er slået fra.",
           "For emojis, du sender fra nu af: tilføjer en gennemsigtig kant, så ingen ser afskårne hjørner. Disse links går gennem wsrv.nl, en gratis billedtjeneste, der ikke drives af Discord."),
    "de": ("Emoji-Ecken", "Eckige Emojis auf meinem Bildschirm",
           "Nur auf diesem Handy, für Emojis, die du oder andere als Links gesendet haben. Funktioniert auch, wenn das Senden als Links aus ist.",
           "Für Emojis, die du ab jetzt sendest: fügt einen durchsichtigen Rand hinzu, damit bei niemandem die Ecken abgeschnitten werden. Diese Links laufen über wsrv.nl, einen kostenlosen Bilderdienst, der nicht von Discord betrieben wird."),
    "el": ("Γωνίες emoji", "Ορθές γωνίες στην οθόνη μου",
           "Μόνο σε αυτό το τηλέφωνο, για emoji που στάλθηκαν ως σύνδεσμοι από εσένα ή άλλους. Λειτουργεί ακόμα κι όταν η αποστολή ως σύνδεσμοι είναι κλειστή.",
           "Για τα emoji που στέλνεις από εδώ και πέρα: προσθέτει διάφανο περιθώριο, ώστε κανείς να μη βλέπει κομμένες γωνίες. Αυτοί οι σύνδεσμοι περνούν από το wsrv.nl, μια δωρεάν υπηρεσία εικόνων που δεν ανήκει στο Discord."),
    "es": ("Esquinas de los emojis", "Esquinas rectas en mi pantalla",
           "Solo en este teléfono, para los emojis enviados como enlaces por ti o por otras personas. Funciona aunque el envío como enlaces esté desactivado.",
           "Para los emojis que envíes a partir de ahora: añade un borde transparente para que nadie vea sus esquinas cortadas. Estos enlaces pasan por wsrv.nl, un servicio de imágenes gratuito que no gestiona Discord."),
    "fi": ("Emojien kulmat", "Terävät kulmat omalla näytölläni",
           "Vain tässä puhelimessa, sinun tai muiden linkkeinä lähettämille emojeille. Toimii, vaikka linkkeinä lähettäminen olisi pois päältä.",
           "Emojeille, jotka lähetät tästä lähtien: lisää läpinäkyvän reunan, jotta kukaan ei näe leikattuja kulmia. Nämä linkit kulkevat wsrv.nl:n kautta. Se on ilmainen kuvapalvelu, jota Discord ei ylläpidä."),
    "fr": ("Coins des émojis", "Coins carrés sur mon écran",
           "Uniquement sur ce téléphone, pour les émojis envoyés sous forme de liens par toi ou par d'autres. Fonctionne même si l'envoi sous forme de liens est désactivé.",
           "Pour les émojis que tu enverras désormais : ajoute un bord transparent, pour que personne ne voie leurs coins coupés. Ces liens passent par wsrv.nl, un service d'images gratuit qui n'est pas géré par Discord."),
    "hi": ("इमोजी के कोने", "मेरी स्क्रीन पर नुकीले कोने",
           "केवल इस फ़ोन पर, आपके या किसी और के लिंक के रूप में भेजे गए इमोजी के लिए। लिंक के रूप में भेजना बंद होने पर भी काम करता है।",
           "अब से आप जो इमोजी भेजेंगे उनके लिए: पारदर्शी किनारा जोड़ता है, ताकि किसी को उनके कोने कटे हुए न दिखें। ये लिंक wsrv.nl से होकर जाते हैं, जो एक मुफ़्त इमेज सेवा है और Discord की नहीं है।"),
    "hr": ("Kutovi emojija", "Oštri kutovi na mom zaslonu",
           "Samo na ovom telefonu, za emojije koje ste vi ili drugi poslali kao poveznice. Radi i kad je slanje kao poveznica isključeno.",
           "Za emojije koje šaljete od sada: dodaje proziran rub, tako da nitko ne vidi odrezane kutove. Ove poveznice idu preko wsrv.nl, besplatne usluge za slike koju ne vodi Discord."),
    "hu": ("Emojisarkok", "Szögletes sarkok a képernyőmön",
           "Csak ezen a telefonon, az általad vagy mások által linkként küldött emojiknál. Akkor is működik, ha a linkként küldés ki van kapcsolva.",
           "A mostantól küldött emojijaidhoz: átlátszó szegélyt tesz köréjük, így senki sem látja levágva a sarkaikat. Ezek a linkek a wsrv.nl ingyenes képszolgáltatáson mennek át, amelyet nem a Discord üzemeltet."),
    "id": ("Sudut emoji", "Sudut siku di layar saya",
           "Hanya di ponsel ini, untuk emoji yang dikirim sebagai tautan olehmu atau orang lain. Tetap berfungsi walau kirim sebagai tautan dimatikan.",
           "Untuk emoji yang kamu kirim mulai sekarang: menambahkan pinggiran transparan, supaya tidak ada yang melihat sudutnya terpotong. Tautan ini lewat wsrv.nl, layanan gambar gratis yang bukan milik Discord."),
    "it": ("Angoli delle emoji", "Angoli netti sul mio schermo",
           "Solo su questo telefono, per le emoji inviate come link da te o da altri. Funziona anche se l'invio come link è disattivato.",
           "Per le emoji che invii da ora in poi: aggiunge un bordo trasparente, così nessuno vede gli angoli tagliati. Questi link passano per wsrv.nl, un servizio di immagini gratuito non gestito da Discord."),
    "ja": ("絵文字の角", "自分の画面では角を丸めない",
           "このスマホだけの表示です。自分や他の人がリンクとして送った絵文字が対象です。リンクとして送信がオフでも機能します。",
           "これから送る絵文字が対象です。透明な余白を付け、誰が見ても角が切れないようにします。リンクは、Discord が運営していない無料の画像サービス wsrv.nl を経由します。"),
    "ko": ("이모지 모서리", "내 화면에서 직각 모서리",
           "이 휴대폰에서만, 나나 다른 사람이 링크로 보낸 이모지에 적용됩니다. 링크로 보내기가 꺼져 있어도 작동합니다.",
           "지금부터 보내는 이모지에 적용됩니다. 투명한 여백을 넣어 누구에게도 모서리가 잘려 보이지 않게 합니다. 이 링크는 Discord가 운영하지 않는 무료 이미지 서비스 wsrv.nl을 거칩니다."),
    "lt": ("Jaustukų kampai", "Aštrūs kampai mano ekrane",
           "Tik šiame telefone, jaustukams, kuriuos kaip nuorodas išsiuntėte jūs ar kiti. Veikia net kai siuntimas nuorodomis išjungtas.",
           "Jaustukams, kuriuos siųsite nuo šiol: prideda skaidrų kraštą, kad niekas nematytų nukirptų kampų. Šios nuorodos eina per wsrv.nl – nemokamą paveikslėlių paslaugą, kurios nevaldo „Discord“."),
    "nl": ("Emoji-hoeken", "Scherpe hoeken op mijn scherm",
           "Alleen op deze telefoon, voor emoji's die jij of anderen als links hebben verstuurd. Werkt ook als versturen als links uit staat.",
           "Voor emoji's die je vanaf nu verstuurt: voegt een doorzichtige rand toe, zodat niemand afgesneden hoeken ziet. Deze links gaan via wsrv.nl, een gratis afbeeldingsdienst die niet van Discord is."),
    "no": ("Emojihjørner", "Skarpe hjørner på skjermen min",
           "Bare på denne telefonen, for emojier sendt som lenker av deg eller andre. Virker selv om sending som lenker er av.",
           "For emojier du sender fra nå av: legger til en gjennomsiktig kant, så ingen ser avkuttede hjørner. Disse lenkene går via wsrv.nl, en gratis bildetjeneste som ikke drives av Discord."),
    "pl": ("Rogi emoji", "Ostre rogi na moim ekranie",
           "Tylko na tym telefonie, dla emoji wysłanych jako linki przez ciebie lub innych. Działa nawet wtedy, gdy wysyłanie jako linki jest wyłączone.",
           "Dla emoji, które wyślesz od teraz: dodaje przezroczysty margines, żeby nikt nie widział uciętych rogów. Te linki przechodzą przez wsrv.nl, darmową usługę obrazów, której nie prowadzi Discord."),
    "pt-BR": ("Cantos dos emojis", "Cantos retos na minha tela",
              "Só neste celular, para emojis enviados como links por você ou por outras pessoas. Funciona mesmo com o envio como links desativado.",
              "Para os emojis que você enviar a partir de agora: adiciona uma borda transparente, para que ninguém veja os cantos cortados. Esses links passam pelo wsrv.nl, um serviço de imagens gratuito que não é do Discord."),
    "ro": ("Colțurile emoji-urilor", "Colțuri drepte pe ecranul meu",
           "Doar pe acest telefon, pentru emoji-uri trimise ca linkuri de tine sau de alții. Funcționează chiar dacă trimiterea ca linkuri este oprită.",
           "Pentru emoji-urile pe care le trimiți de acum înainte: adaugă o margine transparentă, ca nimeni să nu le vadă colțurile tăiate. Aceste linkuri trec prin wsrv.nl, un serviciu gratuit de imagini care nu este administrat de Discord."),
    "ru": ("Углы эмодзи", "Прямые углы на моём экране",
           "Только на этом телефоне, для эмодзи, отправленных ссылками вами или другими. Работает, даже если отправка ссылками выключена.",
           "Для эмодзи, которые вы отправите с этого момента: добавляет прозрачный край, чтобы ни у кого не обрезались углы. Эти ссылки идут через wsrv.nl, бесплатный сервис изображений, который не принадлежит Discord."),
    "sv": ("Emojihörn", "Skarpa hörn på min skärm",
           "Bara på den här telefonen, för emojis som du eller andra har skickat som länkar. Fungerar även när sändning som länkar är av.",
           "För emojis du skickar från och med nu: lägger till en genomskinlig kant så att ingen ser avklippta hörn. Länkarna går via wsrv.nl, en gratis bildtjänst som inte drivs av Discord."),
    "th": ("มุมอีโมจิ", "มุมเหลี่ยมบนหน้าจอของฉัน",
           "เฉพาะบนโทรศัพท์เครื่องนี้ สำหรับอีโมจิที่คุณหรือคนอื่นส่งเป็นลิงก์ ใช้ได้แม้ปิดการส่งเป็นลิงก์อยู่",
           "สำหรับอีโมจิที่คุณส่งตั้งแต่นี้ไป: เพิ่มขอบโปร่งใส เพื่อไม่ให้ใครเห็นมุมถูกตัด ลิงก์เหล่านี้ผ่าน wsrv.nl ซึ่งเป็นบริการรูปภาพฟรีที่ไม่ได้ดำเนินการโดย Discord"),
    "tr": ("Emoji köşeleri", "Ekranımda keskin köşeler",
           "Yalnızca bu telefonda, senin veya başkalarının bağlantı olarak gönderdiği emojiler için. Bağlantı olarak gönderme kapalıyken de çalışır.",
           "Bundan sonra göndereceğin emojiler için: saydam bir kenar ekler, böylece kimse köşelerini kesik görmez. Bu bağlantılar, Discord'a ait olmayan ücretsiz görsel hizmeti wsrv.nl üzerinden geçer."),
    "uk": ("Кути емодзі", "Прямі кути на моєму екрані",
           "Лише на цьому телефоні, для емодзі, надісланих посиланнями вами або іншими. Працює, навіть якщо надсилання посиланнями вимкнено.",
           "Для емодзі, які ви надішлете відтепер: додає прозорий край, щоб ніхто не бачив обрізаних кутів. Ці посилання йдуть через wsrv.nl, безкоштовний сервіс зображень, який не належить Discord."),
    "vi": ("Góc emoji", "Góc vuông trên màn hình của tôi",
           "Chỉ trên điện thoại này, cho emoji do bạn hoặc người khác gửi dưới dạng liên kết. Vẫn hoạt động khi tắt gửi dưới dạng liên kết.",
           "Cho emoji bạn gửi từ bây giờ: thêm viền trong suốt để không ai thấy góc bị cắt. Các liên kết này đi qua wsrv.nl, một dịch vụ hình ảnh miễn phí không do Discord vận hành."),
    "zh-CN": ("表情边角", "在我的屏幕上显示直角",
              "仅在这部手机上生效，适用于你或其他人以链接形式发送的表情。即使关闭了以链接发送也有效。",
              "适用于你从现在起发送的表情：加上透明边缘，这样任何人都不会看到边角被切掉。这些链接会经过 wsrv.nl，这是一项并非由 Discord 运营的免费图片服务。"),
    "zh-TW": ("表情符號邊角", "在我的螢幕上顯示直角",
              "僅在這支手機上生效，適用於你或其他人以連結形式傳送的表情符號。即使關閉以連結傳送也有效。",
              "適用於你從現在起傳送的表情符號：加上透明邊緣，這樣任何人都不會看到邊角被切掉。這些連結會經過 wsrv.nl，這是一項並非由 Discord 營運的免費圖片服務。"),
}


def main():
    codes = [l.strip() for l in (I18N / "index.txt").read_text().splitlines() if l.strip()]
    for code in codes:
        path = I18N / f"{code}.json"
        pack = json.loads(path.read_text(encoding="utf-8"))
        for english in UNUSED:
            pack["strings"].pop(english, None)
        for english, text in zip((GROUP, SHARP, SHARP_HINT, WHOLE_HINT), TEXTS[code]):
            pack["strings"].setdefault(english, text)
        path.write_text(json.dumps(pack, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"added 4 strings to {len(codes)} files")


if __name__ == "__main__":
    main()
