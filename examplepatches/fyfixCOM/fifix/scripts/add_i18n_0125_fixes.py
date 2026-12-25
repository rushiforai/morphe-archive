#!/usr/bin/env python3
"""Add the AI text helper safety strings (http:// endpoint, draft changed meanwhile) to all 29 i18n files. Idempotent."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
I18N = ROOT / "patches/src/main/resources/fifix/i18n"

NEW_STRINGS = {
    "Use an https:// address. Over http:// anyone on the network could read your API key.": {
        "bg": "Използвайте адрес с https://. През http:// всеки в мрежата може да прочете вашия API ключ.",
        "cs": "Použijte adresu https://. Přes http:// by si váš API klíč mohl přečíst kdokoli v síti.",
        "da": "Brug en https://-adresse. Over http:// kan alle på netværket læse din API-nøgle.",
        "de": "Verwende eine https://-Adresse. Über http:// könnte jeder im Netzwerk deinen API-Schlüssel lesen.",
        "el": "Χρησιμοποιήστε διεύθυνση https://. Μέσω http:// οποιοσδήποτε στο δίκτυο μπορεί να διαβάσει το κλειδί API σας.",
        "es": "Usa una dirección https://. Con http://, cualquiera en la red podría leer tu clave API.",
        "fi": "Käytä https://-osoitetta. Yhteydellä http:// kuka tahansa verkossa voisi lukea API-avaimesi.",
        "fr": "Utilisez une adresse https://. Avec http://, n'importe qui sur le réseau pourrait lire votre clé API.",
        "hi": "https:// वाला पता इस्तेमाल करें। http:// पर नेटवर्क का कोई भी व्यक्ति आपकी API कुंजी पढ़ सकता है।",
        "hr": "Koristite https:// adresu. Preko http:// bilo tko na mreži može pročitati vaš API ključ.",
        "hu": "Használjon https:// címet. A http:// kapcsolaton a hálózaton bárki elolvashatja az API-kulcsát.",
        "id": "Pakai alamat https://. Lewat http://, siapa pun di jaringan bisa membaca kunci API kamu.",
        "it": "Usa un indirizzo https://. Con http:// chiunque sulla rete potrebbe leggere la tua chiave API.",
        "ja": "https:// のアドレスを使ってください。http:// では、ネットワーク上の誰でも API キーを読めてしまいます。",
        "ko": "https:// 주소를 사용하세요. http://에서는 네트워크의 누구나 API 키를 읽을 수 있습니다.",
        "lt": "Naudokite https:// adresą. Per http:// bet kas tinkle galėtų perskaityti jūsų API raktą.",
        "nl": "Gebruik een https://-adres. Via http:// kan iedereen op het netwerk je API-sleutel lezen.",
        "no": "Bruk en https://-adresse. Over http:// kan alle på nettverket lese API-nøkkelen din.",
        "pl": "Użyj adresu https://. Przez http:// każdy w sieci mógłby odczytać twój klucz API.",
        "pt-BR": "Use um endereço https://. Por http://, qualquer pessoa na rede poderia ler sua chave de API.",
        "ro": "Folosește o adresă https://. Prin http://, oricine din rețea ți-ar putea citi cheia API.",
        "ru": "Используйте адрес https://. Через http:// ваш API-ключ может прочитать любой в сети.",
        "sv": "Använd en https://-adress. Över http:// kan vem som helst på nätverket läsa din API-nyckel.",
        "th": "ใช้ที่อยู่ https:// หากใช้ http:// ใครก็ตามในเครือข่ายอาจอ่านคีย์ API ของคุณได้",
        "tr": "Bir https:// adresi kullanın. http:// üzerinden ağdaki herkes API anahtarınızı okuyabilir.",
        "uk": "Використовуйте адресу https://. Через http:// ваш API-ключ може прочитати будь-хто в мережі.",
        "vi": "Hãy dùng địa chỉ https://. Qua http://, bất kỳ ai trong mạng cũng có thể đọc khóa API của bạn.",
        "zh-CN": "请使用 https:// 地址。通过 http://，网络上的任何人都可能读到你的 API 密钥。",
        "zh-TW": "請使用 https:// 位址。透過 http://，網路上的任何人都可能讀到你的 API 金鑰。",
    },
    "You kept typing, so your text was left alone. The rewritten text was copied.": {
        "bg": "Продължихте да пишете, затова текстът ви не е променен. Пренаписаният текст е копиран.",
        "cs": "Psali jste dál, takže váš text zůstal beze změny. Přepsaný text byl zkopírován.",
        "da": "Du skrev videre, så din tekst blev ikke ændret. Den omskrevne tekst er kopieret.",
        "de": "Du hast weitergeschrieben, deshalb blieb dein Text unverändert. Der umgeschriebene Text wurde kopiert.",
        "el": "Συνεχίσατε να γράφετε, οπότε το κείμενό σας δεν άλλαξε. Το ξαναγραμμένο κείμενο αντιγράφηκε.",
        "es": "Seguiste escribiendo, así que tu texto no se cambió. El texto reescrito se copió.",
        "fi": "Jatkoit kirjoittamista, joten tekstisi jätettiin ennalleen. Uudelleen kirjoitettu teksti kopioitiin.",
        "fr": "Vous avez continué à écrire, votre texte n'a donc pas été modifié. Le texte réécrit a été copié.",
        "hi": "आप लिखते रहे, इसलिए आपका टेक्स्ट नहीं बदला गया। दोबारा लिखा गया टेक्स्ट कॉपी कर दिया गया है।",
        "hr": "Nastavili ste pisati pa vaš tekst nije promijenjen. Prerađeni tekst je kopiran.",
        "hu": "Tovább gépelt, ezért a szövege változatlan maradt. Az átírt szöveg a vágólapra került.",
        "id": "Kamu lanjut mengetik, jadi teksmu tidak diubah. Hasil tulis ulang sudah disalin.",
        "it": "Hai continuato a scrivere, quindi il tuo testo non è stato modificato. Il testo riscritto è stato copiato.",
        "ja": "入力が続いていたため、テキストはそのままにしました。書き換えたテキストはコピーしました。",
        "ko": "계속 입력 중이어서 텍스트를 그대로 두었습니다. 다시 쓴 텍스트는 복사했습니다.",
        "lt": "Toliau rašėte, todėl jūsų tekstas nepakeistas. Perrašytas tekstas nukopijuotas.",
        "nl": "Je typte door, dus je tekst is niet aangepast. De herschreven tekst is gekopieerd.",
        "no": "Du skrev videre, så teksten din ble ikke endret. Den omskrevne teksten er kopiert.",
        "pl": "Pisanie trwało dalej, więc twój tekst pozostał bez zmian. Przepisany tekst został skopiowany.",
        "pt-BR": "Você continuou digitando, então seu texto não foi alterado. O texto reescrito foi copiado.",
        "ro": "Ai continuat să scrii, așa că textul tău a rămas neschimbat. Textul rescris a fost copiat.",
        "ru": "Вы продолжили печатать, поэтому ваш текст не изменён. Переписанный текст скопирован.",
        "sv": "Du fortsatte skriva, så din text lämnades orörd. Den omskrivna texten har kopierats.",
        "th": "คุณพิมพ์ต่อ ข้อความของคุณจึงไม่ถูกเปลี่ยน คัดลอกข้อความที่เขียนใหม่แล้ว",
        "tr": "Yazmaya devam ettiniz, bu yüzden metniniz değiştirilmedi. Yeniden yazılan metin kopyalandı.",
        "uk": "Ви продовжили друкувати, тому ваш текст не змінено. Переписаний текст скопійовано.",
        "vi": "Bạn vẫn đang gõ nên văn bản của bạn được giữ nguyên. Văn bản viết lại đã được sao chép.",
        "zh-CN": "你仍在输入，因此你的文字没有改动。改写后的文字已复制。",
        "zh-TW": "你仍在輸入，因此你的文字沒有更動。改寫後的文字已複製。",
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
