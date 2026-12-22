#!/usr/bin/env python3
"""Add the server settings viewer upgrade strings (#21 tools) to all 29 i18n files. Idempotent."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
I18N = ROOT / "patches/src/main/resources/fifix/i18n"

NEW_STRINGS = {
    "Tools": {
        "de": "Werkzeuge", "fr": "Outils", "es": "Herramientas", "it": "Strumenti", "pt-BR": "Ferramentas",
        "nl": "Hulpmiddelen", "sv": "Verktyg", "da": "Værktøjer", "no": "Verktøy", "fi": "Työkalut",
        "pl": "Narzędzia", "cs": "Nástroje", "hu": "Eszközök", "ro": "Instrumente", "bg": "Инструменти",
        "el": "Εργαλεία", "tr": "Araçlar", "ru": "Инструменты", "uk": "Інструменти", "hi": "टूल्स",
        "th": "เครื่องมือ", "vi": "Công cụ", "id": "Alat", "ja": "ツール", "ko": "도구",
        "zh-CN": "工具", "zh-TW": "工具", "hr": "Alati", "lt": "Įrankiai", "en": "Tools",
    },
    "Copy settings snapshot (JSON)": {
        "de": "Einstellungen als JSON kopieren", "fr": "Copier l'instantané des paramètres (JSON)",
        "es": "Copiar instantánea de ajustes (JSON)", "it": "Copia istantanea delle impostazioni (JSON)",
        "pt-BR": "Copiar instantâneo das configurações (JSON)", "nl": "Instellingensnapshots kopiëren (JSON)",
        "sv": "Kopiera inställningsögonblick (JSON)", "da": "Kopiér indstillingsøjebliksbillede (JSON)",
        "no": "Kopier innstillingsøyeblikk (JSON)", "fi": "Kopioi asetusten tilannekuva (JSON)",
        "pl": "Skopiuj migawkę ustawień (JSON)", "cs": "Zkopírovat snímek nastavení (JSON)",
        "hu": "Beállítás-pillanatkép másolása (JSON)", "ro": "Copiază instantaneul setărilor (JSON)",
        "bg": "Копирай снимка на настройките (JSON)", "el": "Αντιγραφή στιγμιότυπου ρυθμίσεων (JSON)",
        "tr": "Ayarlar anlık görüntüsünü kopyala (JSON)", "ru": "Скопировать снимок настроек (JSON)",
        "uk": "Копіювати знімок налаштувань (JSON)", "hi": "सेटिंग्स स्नैपशॉट कॉपी करें (JSON)",
        "th": "คัดลอกสแนปช็อตการตั้งค่า (JSON)", "vi": "Sao chụp nhanh cài đặt (JSON)",
        "id": "Salin cuplikan pengaturan (JSON)", "ja": "設定のスナップショットをコピー（JSON）",
        "ko": "설정 스냅샷 복사(JSON)", "zh-CN": "复制设置快照（JSON）", "zh-TW": "複製設定快照（JSON）",
        "hr": "Kopiraj snimku postavki (JSON)", "lt": "Kopijuoti nustatymų momentinę kopiją (JSON)", "en": "Copy settings snapshot (JSON)",
    },
    "Copies exactly what this viewer shows: roles, permissions, cached members and the overview. No tokens, no account data.": {
        "de": "Kopiert genau das, was dieser Betrachter zeigt: Rollen, Berechtigungen, zwischengespeicherte Mitglieder und die Übersicht. Keine Token, keine Kontodaten.",
        "fr": "Copie exactement ce que cette visionneuse affiche : rôles, permissions, membres en cache et la vue d'ensemble. Aucun jeton, aucune donnée de compte.",
        "es": "Copia exactamente lo que muestra este visor: roles, permisos, miembros en caché y la descripción general. Sin tokens ni datos de la cuenta.",
        "it": "Copia esattamente ciò che mostra questo visualizzatore: ruoli, permessi, membri in cache e la panoramica. Nessun token, nessun dato dell'account.",
        "pt-BR": "Copia exatamente o que este visualizador mostra: cargos, permissões, membros em cache e a visão geral. Sem tokens, sem dados da conta.",
        "nl": "Kopieert precies wat deze viewer toont: rollen, machtigingen, gecachte leden en het overzicht. Geen tokens, geen accountgegevens.",
        "sv": "Kopierar exakt vad den här visaren visar: roller, behörigheter, cachade medlemmar och översikten. Inga token, inga kontouppgifter.",
        "da": "Kopierer præcis, hvad denne fremviser viser: roller, rettigheder, cachede medlemmer og oversigten. Ingen tokens, ingen kontodata.",
        "no": "Kopierer nøyaktig det denne viseren viser: roller, tillatelser, hurtigbufrede medlemmer og oversikten. Ingen tokener, ingen kontodata.",
        "fi": "Kopioi täsmälleen sen, mitä tämä katselin näyttää: roolit, käyttöoikeudet, välimuistissa olevat jäsenet ja yleiskatsaus. Ei tunnuksia, ei tilitietoja.",
        "pl": "Kopiuje dokładnie to, co pokazuje ta przeglądarka: role, uprawnienia, członków z pamięci podręcznej i przegląd. Bez tokenów, bez danych konta.",
        "cs": "Zkopíruje přesně to, co tento prohlížeč zobrazuje: role, oprávnění, členy v mezipaměti a přehled. Žádné tokeny, žádné údaje účtu.",
        "hu": "Pontosan azt másolja, amit ez a néző mutat: szerepkörök, engedélyek, gyorsítótárazott tagok és az áttekintés. Nincs token, nincs fiókadat.",
        "ro": "Copiază exact ce arată acest vizualizator: roluri, permisiuni, membri din cache și prezentarea generală. Fără tokenuri, fără date de cont.",
        "bg": "Копира точно това, което показва този визуализатор: роли, права, членове от кеша и прегледа. Без токени, без данни за сметка.",
        "el": "Αντιγράφει ακριβώς όσα εμφανίζει αυτός ο προβολέας: ρόλους, δικαιώματα, μέλη από την προσωρινή μνήμη και τη σύνοψη. Χωρίς token, χωρίς δεδομένα λογαριασμού.",
        "tr": "Bu görüntüleyicinin gösterdiği her şeyi kopyalar: roller, izinler, önbelleğe alınmış üyeler ve genel bakış. Token yok, hesap verisi yok.",
        "ru": "Копирует ровно то, что показывает этот просмотрщик: роли, права, участников из кэша и обзор. Никаких токенов и данных аккаунта.",
        "uk": "Копіює саме те, що показує цей переглядач: ролі, дозволи, учасників із кешу та огляд. Без токенів і даних облікового запису.",
        "hi": "यह व्यूअर जो दिखाता है वही कॉपी करता है: रोल, अनुमतियाँ, कैश किए सदस्य और अवलोकन। कोई टोकन नहीं, कोई खाता डेटा नहीं।",
        "th": "คัดลอกสิ่งที่ตัวแสดงผลนี้แสดง: บทบาท สิทธิ์ สมาชิกที่แคชไว้ และภาพรวม ไม่มีโทเคน ไม่มีข้อมูลบัญชี",
        "vi": "Sao chép đúng những gì trình xem này hiển thị: vai trò, quyền hạn, thành viên trong bộ nhớ đệm và tổng quan. Không có token, không có dữ liệu tài khoản.",
        "id": "Menyalin persis apa yang ditampilkan penampil ini: peran, izin, anggota yang di-cache, dan ikhtisar. Tanpa token, tanpa data akun.",
        "ja": "このビューアーが表示する内容をそのままコピーします：ロール、権限、キャッシュ済みメンバー、概要。トークンもアカウントデータも含まれません。",
        "ko": "이 뷰어가 표시하는 내용 그대로 복사합니다: 역할, 권한, 캐시된 멤버, 개요. 토큰이나 계정 데이터는 없습니다.",
        "zh-CN": "复制此查看器显示的确切内容：角色、权限、缓存的成员和概览。不含令牌或账户数据。",
        "zh-TW": "複製此檢視器顯示的確切內容：角色、權限、快取成員和概覽。不含權杖或帳號資料。",
        "hr": "Kopira točno ono što ovaj preglednik pokazuje: uloge, dozvole, članove iz predmemorije i pregled. Bez tokena, bez podataka računa.",
        "lt": "Kopijuoja tiksliai tai, ką rodo ši peržiūra: roles, teises, podėlyje esančius narius ir apžvalgą. Jokių atpažinimo ženklų, jokių paskyros duomenų.",
        "en": "Copies exactly what this viewer shows: roles, permissions, cached members and the overview. No tokens, no account data.",
    },
    "Copying is unavailable here": {
        "de": "Kopieren ist hier nicht verfügbar", "fr": "La copie n'est pas disponible ici",
        "es": "Copiar no está disponible aquí", "it": "La copia non è disponibile qui",
        "pt-BR": "Copiar não está disponível aqui", "nl": "Kopiëren is hier niet beschikbaar",
        "sv": "Kopiering är inte tillgänglig här", "da": "Kopiering er ikke tilgængelig her",
        "no": "Kopiering er ikke tilgjengelig her", "fi": "Kopiointi ei ole käytettävissä tässä",
        "pl": "Kopiowanie jest tu niedostępne", "cs": "Kopírování zde není k dispozici",
        "hu": "A másolás itt nem érhető el", "ro": "Copierea nu este disponibilă aici",
        "bg": "Копирането не е налично тук", "el": "Η αντιγραφή δεν είναι διαθέσιμη εδώ",
        "tr": "Kopyalama burada kullanılamıyor", "ru": "Копирование здесь недоступно",
        "uk": "Копіювання тут недоступне", "hi": "यहाँ कॉपी करना उपलब्ध नहीं है",
        "th": "การคัดลอกไม่พร้อมใช้งานที่นี่", "vi": "Sao chép không khả dụng ở đây",
        "id": "Menyalin tidak tersedia di sini", "ja": "ここではコピーできません",
        "ko": "여기서는 복사할 수 없습니다", "zh-CN": "此处无法复制", "zh-TW": "此處無法複製",
        "hr": "Kopiranje ovdje nije dostupno", "lt": "Kopijavimo čia nėra", "en": "Copying is unavailable here",
    },
    "Snapshot copied: {n} roles": {
        "de": "Snapshot kopiert: {n} Rollen", "fr": "Instantané copié : {n} rôles",
        "es": "Instantánea copiada: {n} roles", "it": "Istantanea copiata: {n} ruoli",
        "pt-BR": "Instantâneo copiado: {n} cargos", "nl": "Momentopname gekopieerd: {n} rollen",
        "sv": "Ögonblick kopierat: {n} roller", "da": "Øjebliksbillede kopieret: {n} roller",
        "no": "Øyeblikk kopiert: {n} roller", "fi": "Tilannekuva kopioitu: {n} roolia",
        "pl": "Skopiowano migawkę: {n} ról", "cs": "Snímek zkopírován: {n} rolí",
        "hu": "Pillanatkép másolva: {n} szerepkör", "ro": "Instantaneu copiat: {n} roluri",
        "bg": "Снимката е копирана: {n} роли", "el": "Το στιγμιότυπο αντιγράφηκε: {n} ρόλοι",
        "tr": "Anlık görüntü kopyalandı: {n} rol", "ru": "Снимок скопирован: {n} ролей",
        "uk": "Знімок скопійовано: {n} ролей", "hi": "स्नैपशॉट कॉपी हुआ: {n} रोल",
        "th": "คัดลอกสแนปช็อตแล้ว: {n} บทบาท", "vi": "Đã sao chép ảnh nhanh: {n} vai trò",
        "id": "Cuplikan disalin: {n} peran", "ja": "スナップショットをコピーしました：{n}件のロール",
        "ko": "스냅샷 복사됨: 역할 {n}개", "zh-CN": "快照已复制：{n} 个角色",
        "zh-TW": "快照已複製：{n} 個角色", "hr": "Snimka kopirana: {n} uloga",
        "lt": "Momentinė kopija nukopijuota: {n} rolių", "en": "Snapshot copied: {n} roles",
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
