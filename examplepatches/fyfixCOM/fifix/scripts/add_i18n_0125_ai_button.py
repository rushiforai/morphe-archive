#!/usr/bin/env python3
"""Replace the note on the AI text helper page: the message bar button now rewrites on a tap. All 29 i18n files. Idempotent."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
I18N = ROOT / "patches/src/main/resources/fifix/i18n"

OLD = "Nothing is sent until you press Rewrite, and only to the endpoint above."
NEW = ("In a chat, tap the sparkles button next to the emoji button to use this instruction on the message you're writing. "
       "Hold it for other choices or to undo. Text is sent only when you ask for it, and only to the endpoint above.")
TEXTS = {
    "bg": "В чат докоснете бутона с искри до бутона за емоджи, за да приложите тази инструкция към съобщението, което пишете. Задръжте го за други възможности или за отмяна. Текст се изпраща само когато поискате, и само до крайната точка по-горе.",
    "cs": "V chatu klepněte na tlačítko s jiskrami vedle tlačítka emoji a použijte tuto instrukci na zprávu, kterou píšete. Podržením zobrazíte další možnosti nebo vrátíte změnu zpět. Text se odešle, jen když o to požádáte, a jen do koncového bodu výše.",
    "da": "Tryk i en chat på knappen med gnister ved siden af emoji-knappen for at bruge denne instruktion på den besked, du skriver. Hold den nede for andre valg eller for at fortryde. Tekst sendes kun, når du beder om det, og kun til endepunktet ovenfor.",
    "de": "Tippe in einem Chat auf die Funkeln-Schaltfläche neben der Emoji-Schaltfläche, um diese Anleitung auf deine Nachricht anzuwenden. Halte sie gedrückt für weitere Optionen oder zum Rückgängigmachen. Text wird nur gesendet, wenn du es willst, und nur an den Endpunkt oben.",
    "el": "Σε μια συνομιλία, πάτησε το κουμπί με τις λάμψεις δίπλα στο κουμπί emoji για να εφαρμόσεις αυτήν την οδηγία στο μήνυμα που γράφεις. Κράτησέ το πατημένο για άλλες επιλογές ή για αναίρεση. Το κείμενο στέλνεται μόνο όταν το ζητήσεις και μόνο στο τελικό σημείο παραπάνω.",
    "es": "En un chat, toca el botón de destellos junto al de emojis para aplicar esta instrucción al mensaje que estás escribiendo. Mantenlo pulsado para ver otras opciones o deshacer. El texto solo se envía cuando lo pides, y solo al punto final de arriba.",
    "fi": "Napauta keskustelussa emojipainikkeen vieressä olevaa kipinäpainiketta, niin tätä ohjetta käytetään kirjoittamaasi viestiin. Pidä sitä painettuna, niin näet muut vaihtoehdot tai voit kumota. Teksti lähetetään vain, kun pyydät sitä, ja vain yllä olevaan päätepisteeseen.",
    "fr": "Dans une discussion, touche le bouton étincelles à côté du bouton émoji pour appliquer cette instruction au message que tu écris. Maintiens-le appuyé pour d'autres choix ou pour annuler. Le texte n'est envoyé que si tu le demandes, et uniquement au point final ci-dessus.",
    "hi": "किसी चैट में, लिखे जा रहे मैसेज पर यह निर्देश लागू करने के लिए इमोजी बटन के बगल में चमक वाले बटन पर टैप करें। दूसरे विकल्पों या पहले जैसा करने के लिए उसे दबाकर रखें। टेक्स्ट तभी भेजा जाता है जब आप कहें, और केवल ऊपर दिए गए एंडपॉइंट पर।",
    "hr": "U razgovoru dodirnite gumb s iskricama pokraj gumba za emojije kako biste ovu uputu primijenili na poruku koju pišete. Držite ga pritisnutim za druge mogućnosti ili za poništavanje. Tekst se šalje samo kad to zatražite i samo na gornju krajnju točku.",
    "hu": "Egy csevegésben koppints az emoji gomb melletti csillogás gombra, hogy ezt az utasítást az éppen írt üzenetre alkalmazd. Tartsd lenyomva a többi lehetőséghez vagy a visszavonáshoz. A szöveg csak akkor kerül elküldésre, ha kéred, és csak a fenti végpontra.",
    "id": "Di obrolan, ketuk tombol kilau di sebelah tombol emoji untuk memakai instruksi ini pada pesan yang sedang kamu tulis. Tahan tombolnya untuk pilihan lain atau untuk mengurungkan. Teks hanya dikirim saat kamu memintanya, dan hanya ke titik akhir di atas.",
    "it": "In una chat, tocca il pulsante con le scintille accanto a quello delle emoji per applicare queste istruzioni al messaggio che stai scrivendo. Tienilo premuto per altre scelte o per annullare. Il testo viene inviato solo quando lo chiedi, e solo all'endpoint sopra.",
    "ja": "チャットで絵文字ボタンの横にあるキラキラのボタンをタップすると、入力中のメッセージにこの指示を使います。長押しすると、ほかの選択肢と「元に戻す」が出ます。テキストは操作したときだけ、上のエンドポイントにのみ送信されます。",
    "ko": "채팅에서 이모지 버튼 옆의 반짝이 버튼을 탭하면 작성 중인 메시지에 이 지시사항을 적용합니다. 길게 누르면 다른 선택지와 실행 취소가 나옵니다. 텍스트는 요청할 때만, 위의 엔드포인트로만 전송됩니다.",
    "lt": "Pokalbyje palieskite žvaigždučių mygtuką šalia jaustukų mygtuko, kad ši instrukcija būtų pritaikyta rašomai žinutei. Palaikykite jį, jei norite kitų parinkčių arba anuliuoti. Tekstas siunčiamas tik tada, kai to paprašote, ir tik į aukščiau esantį galinį tašką.",
    "nl": "Tik in een chat op de knop met sterretjes naast de emoji-knop om deze instructie te gebruiken voor het bericht dat je schrijft. Houd hem ingedrukt voor andere keuzes of om ongedaan te maken. Tekst wordt alleen verstuurd als je erom vraagt, en alleen naar het eindpunt hierboven.",
    "no": "Trykk på gnistknappen ved siden av emojiknappen i en chat for å bruke denne instruksjonen på meldingen du skriver. Hold den inne for andre valg eller for å angre. Tekst sendes bare når du ber om det, og bare til endepunktet ovenfor.",
    "pl": "Na czacie stuknij przycisk z iskrami obok przycisku emoji, aby zastosować tę instrukcję do pisanej wiadomości. Przytrzymaj go, aby zobaczyć inne opcje lub cofnąć zmianę. Tekst jest wysyłany tylko wtedy, gdy o to poprosisz, i tylko do punktu końcowego powyżej.",
    "pt-BR": "Em um chat, toque no botão de brilhos ao lado do botão de emojis para usar esta instrução na mensagem que você está escrevendo. Segure-o para ver outras opções ou desfazer. O texto só é enviado quando você pede, e apenas para o endpoint acima.",
    "ro": "Într-un chat, atinge butonul cu scântei de lângă butonul de emoji ca să aplici această instrucțiune mesajului pe care îl scrii. Ține-l apăsat pentru alte opțiuni sau ca să anulezi. Textul este trimis doar când ceri asta și doar la punctul final de mai sus.",
    "ru": "В чате нажмите кнопку с искрами рядом с кнопкой эмодзи, чтобы применить эту инструкцию к сообщению, которое вы пишете. Удерживайте её, чтобы увидеть другие варианты или отменить изменение. Текст отправляется, только когда вы попросите, и только в конечную точку выше.",
    "sv": "Tryck på gnistknappen bredvid emojiknappen i en chatt för att använda den här instruktionen på meddelandet du skriver. Håll in den för andra val eller för att ångra. Text skickas bara när du ber om det, och bara till slutpunkten ovan.",
    "th": "ในแชท แตะปุ่มประกายข้างปุ่มอีโมจิเพื่อใช้คำแนะนำนี้กับข้อความที่คุณกำลังพิมพ์ กดค้างไว้เพื่อดูตัวเลือกอื่นหรือเลิกทำ ข้อความจะถูกส่งเมื่อคุณสั่งเท่านั้น และส่งไปยังปลายทางด้านบนเท่านั้น",
    "tr": "Bir sohbette, yazdığın mesaja bu talimatı uygulamak için emoji düğmesinin yanındaki parıltı düğmesine dokun. Diğer seçenekler veya geri almak için basılı tut. Metin yalnızca sen istediğinde ve yalnızca yukarıdaki uç noktaya gönderilir.",
    "uk": "У чаті торкніться кнопки з іскрами поруч із кнопкою емодзі, щоб застосувати цю інструкцію до повідомлення, яке ви пишете. Утримуйте її, щоб побачити інші варіанти або скасувати зміну. Текст надсилається, лише коли ви попросите, і лише до кінцевої точки вище.",
    "vi": "Trong cuộc trò chuyện, nhấn nút lấp lánh cạnh nút emoji để dùng hướng dẫn này cho tin nhắn bạn đang viết. Nhấn giữ nút để xem lựa chọn khác hoặc hoàn tác. Văn bản chỉ được gửi khi bạn yêu cầu và chỉ gửi đến điểm cuối ở trên.",
    "zh-CN": "在聊天中，点按表情按钮旁边的闪光按钮，即可对正在输入的消息使用此说明。长按可查看其他选项或撤销。只有在你要求时才会发送文本，并且只会发送到上面的端点。",
    "zh-TW": "在聊天中，點按表情符號按鈕旁邊的閃光按鈕，即可對正在輸入的訊息使用此說明。長按可查看其他選項或復原。只有在你要求時才會傳送文字，並且只會傳送到上面的端點。",
}


def main():
    codes = [l.strip() for l in (I18N / "index.txt").read_text().splitlines() if l.strip()]
    for code in codes:
        path = I18N / f"{code}.json"
        pack = json.loads(path.read_text(encoding="utf-8"))
        pack["strings"].pop(OLD, None)
        pack["strings"].setdefault(NEW, TEXTS[code])
        path.write_text(json.dumps(pack, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"replaced 1 string in {len(codes)} files")


if __name__ == "__main__":
    main()
