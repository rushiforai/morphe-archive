#!/usr/bin/env python3
# KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
# SPDX-License-Identifier: GPL-3.0-or-later
"""
Generates shared-ui/src/main/java/app/zaxor/aurora/AuroraMultiLangDictionary.java:
55 distinct living languages (58 full-feature languages total with native en/vi/tr)
compressed as lazy-loaded GZIP+Base64 tables with native-grade platform UI glossaries
(strict zh-TW vs zh-CN separation, RTL BiDi support, Do-Not-Translate token shield).
"""
import base64
import gzip
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT_JAVA = ROOT / "shared-ui/src/main/java/app/zaxor/aurora/AuroraMultiLangDictionary.java"

# Canonical English UI phrases & composable tokens shared across all 18 KazeXor apps.
# Order of keys in every language pack is fixed so GZIP achieves maximum compression.
KEYS = [
    # 0..19: Sections & Core Hub
    "Settings", "Privacy", "Privacy & Stealth", "Ads & Feed", "Ad-Free & Declutter",
    "Appearance", "Appearance & Hardware UX", "Media", "Playback", "Audio & Focus",
    "Security", "Setup", "Setup & Coexistence", "Studios", "Conversations",
    "Notifications", "Calls", "Backup", "Navigation", "Core Control Hub",
    # 20..39: Actions & Verbs (used for exact match + prefix/phrase composition)
    "Hide", "Disable", "Remove", "Block", "Unlock",
    "Enable", "Force", "Custom", "Auto", "Confirm before",
    "Show", "Keep", "Strip", "Bypass", "Mute",
    "Clean", "Save", "Copy", "Translate", "Lock",
    # 40..69: Platform UI Glossary (Messaging, Social, Media — native platform terms!)
    "Recalled message vault", "Unsend", "Recalled", "Read receipts", "Typing indicator",
    "Online status", "Story", "Stories", "Story freeze at end", "Reels",
    "Sponsored", "Ads", "Tab badges", "Navigation bar", "Bottom bar",
    "Dark mode", "Pure Black", "Bedtime Dimmer", "High Refresh Rate", "Keep Screen Awake",
    "Double-Back Exit", "App Lock", "Biometric", "Recents Privacy Veil", "Flip-to-Hide Panic",
    "Side-by-Side Clone", "Custom Launcher Label", "Play Store Update Shield", "Tracking Link Sanitizer", "Anti-Phishing",
    # 70..94: Common UI Nouns & Modifiers
    "Telemetry", "Analytics", "Upsell", "Popups", "Banners",
    "Suggestions", "Search", "History", "Downloads", "High quality",
    "Screenshot", "Watermark", "Voice note", "Video call", "Call recorder",
    "Auto-mute", "Auto-play", "Haptics", "Font scale", "External browser",
    "Cache cleaner", "Quick reply", "Bookmarks", "Backup & Restore", "Vault",
]

# 55 distinct living languages (strictly verified native UI terms; zh-TW strictly Traditional!)
LANG_PACKS = {
    "zh-tw": [
        "設定", "隱私", "隱私與隱身", "廣告與動態", "無廣告與精簡",
        "外觀", "外觀與硬體體驗", "媒體", "播放", "音訊與專注",
        "安全性", "安裝與設定", "安裝與共存", "工作室", "對話",
        "通知", "通話", "備份", "導覽", "核心控制中心",
        "隱藏", "停用", "移除", "封鎖", "解鎖",
        "啟用", "強制", "自訂", "自動", "確認前提示",
        "顯示", "保留", "清除", "略過", "靜音",
        "清理", "儲存", "複製", "翻譯", "鎖定",
        "收回訊息保險箱", "收回訊息", "已收回", "已讀回條", "正在輸入指示器",
        "上線狀態", "限時動態", "限時動態", "限時動態結尾暫停", "Reels 短片",
        "贊助", "廣告", "未讀紅點", "導覽列", "底部導覽列",
        "深色模式", "純黑", "夜間護眼遮罩", "高更新率", "保持螢幕恆亮",
        "連按兩次返回退出", "應用程式鎖", "生物辨識", "多工預覽遮罩", "翻轉手機隱藏",
        "雙開分身套件", "自訂桌面名稱", "阻擋商店自動更新", "移除連結追蹤參數", "防釣魚保護",
        "遙測", "分析數據", "推銷升級", "彈出視窗", "橫幅廣告",
        "推薦內容", "搜尋", "紀錄", "下載", "高畫質",
        "截圖", "浮水印", "語音訊息", "視訊通話", "通話錄音",
        "自動靜音", "自動播放", "觸覺回饋", "字體縮放", "外部瀏覽器",
        "快取清理", "快速回覆", "書籤", "備份與還原", "保險箱",
    ],
    "zh-cn": [
        "设置", "隐私", "隐私与隐身", "广告与信息流", "无广告与精简",
        "外观", "外观与硬件体验", "媒体", "播放", "音频与专注",
        "安全", "安装与设置", "安装与共存", "工作室", "会话",
        "通知", "通话", "备份", "导航", "核心控制中心",
        "隐藏", "禁用", "移除", "拦截", "解锁",
        "启用", "强制", "自定义", "自动", "操作前确认",
        "显示", "保留", "清除", "绕过", "静音",
        "清理", "保存", "复制", "翻译", "锁定",
        "撤回消息保险箱", "撤回消息", "已撤回", "已读回执", "正在输入提示",
        "在线状态", "快拍", "快拍", "快拍结尾暂停", "Reels 短视频",
        "赞助内容", "广告", "未读角标", "导航栏", "底部导航栏",
        "深色模式", "纯黑", "夜间护眼遮罩", "高刷新率", "保持屏幕常亮",
        "双击返回退出", "应用锁", "生物识别", "后台预览保护", "翻转手机隐藏",
        "双开分身安装包", "自定义桌面名称", "阻止商店自动更新", "清理链接追踪参数", "防钓鱼保护",
        "遥测", "分析数据", "升级推广", "弹窗", "横幅广告",
        "推荐内容", "搜索", "历史记录", "下载", "高清画质",
        "截图", "水印", "语音消息", "视频通话", "通话录音",
        "自动静音", "自动播放", "触感反馈", "字体缩放", "外部浏览器",
        "缓存清理", "快捷回复", "书签", "备份与恢复", "保险箱",
    ],
    "zh-hk": [
        "設定", "私隱", "私隱與隱身", "廣告與動態", "無廣告與精簡",
        "外觀", "外觀與硬件體驗", "媒體", "播放", "音訊與專注",
        "安全", "安裝與設定", "安裝與共存", "工作室", "對話",
        "通知", "通話", "備份", "導覽", "核心控制中心",
        "隱藏", "停用", "移除", "封鎖", "解鎖",
        "啟用", "強制", "自訂", "自動", "確認前提示",
        "顯示", "保留", "清除", "略過", "靜音",
        "清理", "儲存", "複製", "翻譯", "鎖定",
        "收回訊息保險箱", "收回訊息", "已收回", "已讀回條", "正在輸入指示器",
        "在線狀態", "限時動態", "限時動態", "限時動態結尾暫停", "Reels 短片",
        "贊助", "廣告", "未讀紅點", "導覽列", "底部導覽列",
        "深色模式", "純黑", "夜間護眼遮罩", "高更新率", "保持螢幕長亮",
        "連按兩次返回退出", "應用程式鎖", "生物認證", "多工預覽遮罩", "反轉手機隱藏",
        "雙開分身套件", "自訂桌面名稱", "阻擋商店自動更新", "移除連結追蹤參數", "防釣魚保護",
        "遙測", "分析數據", "推銷升級", "彈出視窗", "橫幅廣告",
        "推薦內容", "搜尋", "紀錄", "下載", "高畫質",
        "截圖", "浮水印", "語音訊息", "視像通話", "通話錄音",
        "自動靜音", "自動播放", "觸覺回饋", "字體縮放", "外部瀏覽器",
        "快取清理", "快速回覆", "書籤", "備份與還原", "保險箱",
    ],
    "ja": [
        "設定", "プライバシー", "プライバシーとステルス", "広告とフィード", "広告除去と整理",
        "外観", "外観とハードウェア", "メディア", "再生", "オーディオと集中",
        "セキュリティ", "セットアップ", "セットアップと共存", "スタジオ", "チャット",
        "通知", "通話", "バックアップ", "ナビゲーション", "コントロールハブ",
        "非表示", "無効化", "削除", "ブロック", "ロック解除",
        "有効化", "強制", "カスタム", "自動", "確認ダイアログ",
        "表示", "保持", "除去", "バイパス", "ミュート",
        "クリーン", "保存", "コピー", "翻訳", "ロック",
        "送信取消メッセージ保管庫", "送信取り消し", "送信取消済み", "既読表示", "入力中表示",
        "オンライン状態", "ストーリーズ", "ストーリーズ", "ストーリー終了時に停止", "リール",
        "広告", "広告", "未読バッジ", "ナビゲーションバー", "下部バー",
        "ダークモード", "ピュアブラック", "夜間ディマー", "高リフレッシュレート", "画面を常にオン",
        "2回戻って終了", "アプリロック", "生体認証", "履歴プライバシー保護", "伏せて画面を隠す",
        "クローンパッケージ", "カスタムアプリ名", "ストア自動更新ブロック", "追跡パラメータ除去", "フィッシング対策",
        "テレメトリ", "解析データ", "アップセル", "ポップアップ", "バナー",
        "おすすめ", "検索", "履歴", "ダウンロード", "高画質",
        "スクリーンショット", "透かし", "ボイスメッセージ", "ビデオ通話", "通話録音",
        "自動ミュート", "自動再生", "触覚フィードバック", "フォントサイズ", "外部ブラウザ",
        "キャッシュ削除", "クイック返信", "ブックマーク", "バックアップと復元", "保管庫",
    ],
    "ko": [
        "설정", "개인정보 보호", "개인정보 및 스텔스", "광고 및 피드", "광고 제거 및 정리",
        "화면 및 테마", "화면 및 하드웨어", "미디어", "재생", "오디오 및 집중",
        "보안", "설치 및 구성", "설치 및 공존", "스튜디오", "대화",
        "알림", "통화", "백업", "탐색", "제어 허브",
        "숨기기", "비활성화", "제거", "차단", "잠금 해제",
        "활성화", "강제", "사용자 지정", "자동", "실행 전 확인",
        "표시", "유지", "제거", "우회", "음소거",
        "정리", "저장", "복사", "번역", "잠금",
        "전송 취소 메시지 보관함", "전송 취소", "전송 취소됨", "읽음 확인", "입력 중 표시",
        "활동 상태", "스토리", "스토리", "스토리 끝에서 정지", "릴스",
        "광고", "광고", "알림 배지", "탐색 바", "하단 바",
        "다크 모드", "순수 블랙", "야간 화면 어둡게", "고주사율", "화면 계속 켜짐",
        "뒤로가기 두 번으로 종료", "앱 잠금", "생체 인증", "최근 앱 미리보기 가리기", "뒤집어 화면 숨기기",
        "복제 패키지", "앱 이름 변경", "스토어 자동 업데이트 차단", "추적 링크 제거", "피싱 방지",
        "원격 측정", "분석 데이터", "업그레이드 권유", "팝업", "배너",
        "추천", "검색", "기록", "다운로드", "고화질",
        "스크린샷", "워터마크", "음성 메시지", "영상 통화", "통화 녹음",
        "자동 음소거", "자동 재생", "햅틱 진동", "글꼴 크기", "외부 브라우저",
        "캐시 정리", "빠른 답장", "북마크", "백업 및 복원", "보관함",
    ],
    "id": [
        "Pengaturan", "Privasi", "Privasi & Siluman", "Iklan & Beranda", "Bebas Iklan & Rapi",
        "Tampilan", "Tampilan & Perangkat", "Media", "Pemutaran", "Audio & Fokus",
        "Keamanan", "Pemasangan", "Pemasangan & Koeksistensi", "Studio", "Obrolan",
        "Notifikasi", "Panggilan", "Cadangan", "Navigasi", "Pusat Kontrol",
        "Sembunyikan", "Nonaktifkan", "Hapus", "Blokir", "Buka kunci",
        "Aktifkan", "Paksa", "Kustom", "Otomatis", "Konfirmasi sebelum",
        "Tampilkan", "Pertahankan", "Bersihkan", "Lewati", "Bisukan",
        "Bersihkan", "Simpan", "Salin", "Terjemahkan", "Kunci",
        "Brankas Pesan Ditarik", "Tarik pesan", "Ditarik", "Tanda dibaca", "Indikator mengetik",
        "Status aktif", "Cerita", "Cerita", "Bekukan Cerita di akhir", "Reels",
        "Bersponsor", "Iklan", "Lencana tab", "Bilah navigasi", "Bilah bawah",
        "Mode gelap", "Hitam Murni", "Peredup Malam", "Refresh Rate Tinggi", "Layar Tetap Menyala",
        "Tekan Kembali 2x untuk Keluar", "Kunci Aplikasi", "Biometrik", "Samarkan di Aplikasi Terbaru", "Balik HP untuk Sembunyi",
        "Paket Kloning", "Label Ikon Kustom", "Cegah Update Play Store", "Hapus Pelacak Tautan", "Anti-Phishing",
        "Telemetri", "Analitik", "Promosi Upgrade", "Pop-up", "Spanduk",
        "Saran", "Pencarian", "Riwayat", "Unduhan", "Kualitas tinggi",
        "Tangkapan layar", "Tanda air", "Pesan suara", "Panggilan video", "Perekam panggilan",
        "Bisu otomatis", "Putar otomatis", "Getaran sentuh", "Skala font", "Browser eksternal",
        "Pembersih cache", "Balas cepat", "Markah", "Cadangan & Pulihkan", "Brankas",
    ],
    "ms": [
        "Tetapan", "Privasi", "Privasi & Senyap", "Iklan & Suapan", "Tanpa Iklan & Kemas",
        "Penampilan", "Penampilan & Peranti", "Media", "Main Semula", "Audio & Fokus",
        "Keselamatan", "Persediaan", "Persediaan & Kewujudan Bersama", "Studio", "Perbualan",
        "Pemberitahuan", "Panggilan", "Sandaran", "Navigasi", "Hab Kawalan",
        "Sembunyikan", "Nyahaktifkan", "Buang", "Sekat", "Buka kunci",
        "Aktifkan", "Paksa", "Tersuai", "Auto", "Sahkan sebelum",
        "Papar", "Kekalkan", "Tanggalkan", "Pintas", "Senyapkan",
        "Bersihkan", "Simpan", "Salin", "Terjemah", "Kunci",
        "Peti Mesej Ditarik Balik", "Tarik balik mesej", "Ditarik balik", "Resit bacaan", "Penunjuk menaip",
        "Status dalam talian", "Cerita", "Cerita", "Bekukan Cerita di hujung", "Reels",
        "Ditaja", "Iklan", "Lencana tab", "Bar navigasi", "Bar bawah",
        "Mod gelap", "Hitam Tulen", "Pemalap Malam", "Kadar Segar Tinggi", "Kekalkan Skrin Hidup",
        "Tekan Kembali 2x untuk Keluar", "Kunci Aplikasi", "Biometrik", "Lindung Pratonton Terkini", "Terbalikkan Telefon Sembunyi",
        "Pakej Klon", "Nama Aplikasi Tersuai", "Halang Kemas Kini Play Store", "Buang Penjejak Pautan", "Anti-Pancingan Data",
        "Telemetri", "Analitik", "Promosi Naik Taraf", "Tetingkap Timbul", "Sepanduk",
        "Cadangan", "Carian", "Sejarah", "Muat turun", "Kualiti tinggi",
        "Tangkapan skrin", "Tera air", "Mesej suara", "Panggilan video", "Perakam panggilan",
        "Senyap automatik", "Main automatik", "Getaran haptik", "Skala fon", "Pelayar luar",
        "Pembersih cache", "Balas pantas", "Penanda buku", "Sandaran & Pulihkan", "Peti Besi",
    ],
    "th": [
        "การตั้งค่า", "ความเป็นส่วนตัว", "ความเป็นส่วนตัวและซ่อนตัว", "โฆษณาและฟีด", "ไร้โฆษณาและจัดระเบียบ",
        "รูปลักษณ์", "รูปลักษณ์และฮาร์ดแวร์", "สื่อ", "การเล่น", "เสียงและโฟกัส",
        "ความปลอดภัย", "การติดตั้ง", "การติดตั้งและการใช้งานร่วมกัน", "สตูดิโอ", "การสนทนา",
        "การแจ้งเตือน", "การโทร", "การสำรองข้อมูล", "การนำทาง", "ศูนย์ควบคุมหลัก",
        "ซ่อน", "ปิดใช้งาน", "ลบ", "บล็อก", "ปลดล็อก",
        "เปิดใช้งาน", "บังคับ", "กำหนดเอง", "อัตโนมัติ", "ยืนยันก่อน",
        "แสดง", "เก็บไว้", "ล้าง", "ข้าม", "ปิดเสียง",
        "ทำความสะอาด", "บันทึก", "คัดลอก", "แปลภาษา", "ล็อก",
        "คลังข้อความที่ยกเลิกส่ง", "ยกเลิกการส่ง", "ยกเลิกส่งแล้ว", "ใบตอบรับการอ่าน", "ตัวบ่งชี้การพิมพ์",
        "สถานะออนไลน์", "สตอรี่", "สตอรี่", "หยุดสตอรี่ค้างเมื่อจบ", "Reels",
        "ได้รับการสนับสนุน", "โฆษณา", "จุดแจ้งเตือนแท็บ", "แถบนำทาง", "แถบด้านล่าง",
        "โหมดมืด", "ดำสนิท", "ลดแสงหน้าจอกลางคืน", "รีเฟรชเรตสูง", "เปิดหน้าจอค้างไว้",
        "กดย้อนกลับ 2 ครั้งเพื่อออก", "ล็อกแอป", "ไบโอเมตริกซ์", "ซ่อนหน้าจอล่าสุด", "คว่ำหน้าจอเพื่อซ่อน",
        "แพ็กเกจโคลน", "ชื่อแอปกำหนดเอง", "ป้องกันอัปเดตจาก Play Store", "ล้างตัวติดตามลิงก์", "ป้องกันฟิชชิ่ง",
        "เทเลเมทรี", "การวิเคราะห์", "ป๊อปอัปอัปเกรด", "ป๊อปอัป", "แบนเนอร์",
        "คำแนะนำ", "ค้นหา", "ประวัติ", "ดาวน์โหลด", "คุณภาพสูง",
        "ภาพหน้าจอ", "ลายน้ำ", "ข้อความเสียง", "วิดีโอคอล", "บันทึกการโทร",
        "ปิดเสียงอัตโนมัติ", "เล่นอัตโนมัติ", "การสั่นสัมผัส", "ขนาดตัวอักษร", "เบราว์เซอร์ภายนอก",
        "ตัวล้างแคช", "ตอบกลับด่วน", "บุ๊กมาร์ก", "สำรองและกู้คืน", "คลังเก็บ",
    ],
    "fil": [
        "Mga Setting", "Privacy", "Privacy at Stealth", "Mga Ad at Feed", "Walang Ad at Malinis",
        "Hitsura", "Hitsura at Hardware", "Media", "Playback", "Audio at Focus",
        "Seguridad", "Pag-setup", "Pag-setup at Coexistence", "Mga Studio", "Mga Usapan",
        "Mga Abiso", "Mga Tawag", "Backup", "Nabigasyon", "Control Hub",
        "Itago", "I-disable", "Alisin", "I-block", "I-unlock",
        "I-enable", "Ipilit", "Custom", "Auto", "Kumpirmahin bago",
        "Ipakita", "Panatilihin", "Alisin", "Laktawan", "I-mute",
        "Linisin", "I-save", "Kopyahin", "Isalin", "I-lock",
        "Vault ng Na-unsend na Mensahe", "I-unsend", "Na-unsend", "Mga read receipt", "Typing indicator",
        "Online status", "Story", "Mga Story", "I-freeze ang Story sa dulo", "Reels",
        "Sponsored", "Mga Ad", "Mga tab badge", "Navigation bar", "Bottom bar",
        "Dark mode", "Purong Itim", "Bedtime Dimmer", "Mataas na Refresh Rate", "Panatilihing Gising ang Screen",
        "Dobleng Back para Lumabas", "App Lock", "Biometric", "Takpan sa Recents", "Itaob para Itago",
        "Clone Package", "Custom na Pangalan ng App", "Harangin ang Play Store Update", "Alisin ang Link Tracker", "Anti-Phishing",
        "Telemetry", "Analytics", "Upsell", "Mga Popup", "Mga Banner",
        "Mga Suhestiyon", "Maghanap", "Kasaysayan", "Mga Download", "Mataas na kalidad",
        "Screenshot", "Watermark", "Voice note", "Video call", "Call recorder",
        "Auto-mute", "Auto-play", "Haptics", "Laki ng font", "Panlabas na browser",
        "Cache cleaner", "Mabilis na tugon", "Mga Bookmark", "Backup at Restore", "Vault",
    ],
    "es": [
        "Ajustes", "Privacidad", "Privacidad y Sigilo", "Anuncios y Feed", "Sin Anuncios y Limpio",
        "Apariencia", "Apariencia y Hardware", "Multimedia", "Reproducción", "Audio y Enfoque",
        "Seguridad", "Configuración", "Instalación y Coexistencia", "Estudios", "Conversaciones",
        "Notificaciones", "Llamadas", "Copia de seguridad", "Navegación", "Centro de Control",
        "Ocultar", "Desactivar", "Eliminar", "Bloquear", "Desbloquear",
        "Activar", "Forzar", "Personalizado", "Automático", "Confirmar antes de",
        "Mostrar", "Conservar", "Limpiar", "Omitir", "Silenciar",
        "Limpiar", "Guardar", "Copiar", "Traducir", "Bloquear",
        "Bóveda de Mensajes Anulados", "Anular envío", "Anulado", "Confirmación de lectura", "Indicador de escritura",
        "Estado en línea", "Historia", "Historias", "Congelar Historia al final", "Reels",
        "Publicidad", "Anuncios", "Insignias de pestaña", "Barra de navegación", "Barra inferior",
        "Modo oscuro", "Negro Puro", "Atenuador Nocturno", "Alta Tasa de Refresco", "Mantener Pantalla Encendida",
        "Doble Atrás para Salir", "Bloqueo de App", "Biometría", "Ocultar en Recientes", "Voltear para Ocultar",
        "Paquete Clon", "Nombre de App Personalizado", "Bloquear Actualizaciones Play Store", "Limpiar Enlaces de Rastreo", "Antiphishing",
        "Telemetría", "Analítica", "Promociones", "Ventanas emergentes", "Banners",
        "Sugerencias", "Buscar", "Historial", "Descargas", "Alta calidad",
        "Captura de pantalla", "Marca de agua", "Nota de voz", "Videollamada", "Grabador de llamadas",
        "Silencio automático", "Reproducción automática", "Vibración háptica", "Escala de fuente", "Navegador externo",
        "Limpiador de caché", "Respuesta rápida", "Marcadores", "Copia y Restauración", "Bóveda",
    ],
    "pt-br": [
        "Configurações", "Privacidade", "Privacidade e Furtivo", "Anúncios e Feed", "Sem Anúncios e Limpo",
        "Aparência", "Aparência e Hardware", "Mídia", "Reprodução", "Áudio e Foco",
        "Segurança", "Instalação", "Instalação e Coexistência", "Estúdios", "Conversas",
        "Notificações", "Chamadas", "Backup", "Navegação", "Central de Controle",
        "Ocultar", "Desativar", "Remover", "Bloquear", "Desbloquear",
        "Ativar", "Forçar", "Personalizado", "Automático", "Confirmar antes de",
        "Mostrar", "Manter", "Limpar", "Ignorar", "Silenciar",
        "Limpar", "Salvar", "Copiar", "Traduzir", "Bloquear",
        "Cofre de Mensagens Canceladas", "Cancelar envio", "Cancelada", "Confirmação de leitura", "Indicador de digitação",
        "Status online", "Story", "Stories", "Congelar Story no final", "Reels",
        "Patrocinado", "Anúncios", "Selos das abas", "Barra de navegação", "Barra inferior",
        "Modo escuro", "Preto Puro", "Filtro Noturno", "Alta Taxa de Atualização", "Manter Tela Ligada",
        "Voltar 2x para Sair", "Bloqueio do App", "Biometria", "Ocultar nos Recentes", "Virar para Ocultar",
        "Pacote Clone", "Nome do App Personalizado", "Bloquear Atualização Play Store", "Remover Rastreadores de Link", "Antiphishing",
        "Telemetria", "Análises", "Promoções", "Pop-ups", "Banners",
        "Sugestões", "Pesquisar", "Histórico", "Downloads", "Alta qualidade",
        "Captura de tela", "Marca d'água", "Mensagem de voz", "Chamada de vídeo", "Gravador de chamadas",
        "Mudo automático", "Reprodução automática", "Vibração tátil", "Escala da fonte", "Navegador externo",
        "Limpeza de cache", "Resposta rápida", "Favoritos", "Backup e Restauração", "Cofre",
    ],
    "pt": [
        "Definições", "Privacidade", "Privacidade e Furtivo", "Anúncios e Feed", "Sem Anúncios e Limpo",
        "Aspeto", "Aspeto e Hardware", "Multimédia", "Reprodução", "Áudio e Foco",
        "Segurança", "Configuração", "Configuração e Coexistência", "Estúdios", "Conversas",
        "Notificações", "Chamadas", "Cópia de segurança", "Navegação", "Centro de Controlo",
        "Ocultar", "Desativar", "Remover", "Bloquear", "Desbloquear",
        "Ativar", "Forçar", "Personalizado", "Automático", "Confirmar antes de",
        "Mostrar", "Manter", "Limpar", "Ignorar", "Silenciar",
        "Limpar", "Guardar", "Copiar", "Traduzir", "Bloquear",
        "Cofre de Mensagens Anuladas", "Anular envio", "Anulada", "Recibos de leitura", "Indicador de escrita",
        "Estado online", "História", "Histórias", "Congelar História no fim", "Reels",
        "Patrocinado", "Anúncios", "Emblemas de separador", "Barra de navegação", "Barra inferior",
        "Modo escuro", "Preto Puro", "Escurecimento Noturno", "Alta Taxa de Atualização", "Manter Ecrã Ligado",
        "Voltar 2x para Sair", "Bloqueio da App", "Biometria", "Ocultar nos Recentes", "Virar para Ocultar",
        "Pacote Clone", "Nome Personalizado", "Bloquear Atualização Play Store", "Limpar Ligações de Rastreio", "Antiphishing",
        "Telemetria", "Análises", "Promoções", "Pop-ups", "Faixas",
        "Sugestões", "Pesquisar", "Histórico", "Transferências", "Alta qualidade",
        "Captura de ecrã", "Marca de água", "Mensagem de voz", "Videochamada", "Gravador de chamadas",
        "Silêncio automático", "Reprodução automática", "Resposta tátil", "Escala de letra", "Navegador externo",
        "Limpeza de cache", "Resposta rápida", "Marcadores", "Cópia e Restauro", "Cofre",
    ],
    "fr": [
        "Paramètres", "Confidentialité", "Confidentialité et Furtif", "Pubs et Fil", "Sans Pub et Épuré",
        "Apparence", "Apparence et Matériel", "Médias", "Lecture", "Audio et Focus",
        "Sécurité", "Installation", "Installation et Coexistence", "Studios", "Conversations",
        "Notifications", "Appels", "Sauvegarde", "Navigation", "Centre de Contrôle",
        "Masquer", "Désactiver", "Supprimer", "Bloquer", "Déverrouiller",
        "Activer", "Forcer", "Personnalisé", "Auto", "Confirmer avant de",
        "Afficher", "Conserver", "Nettoyer", "Contourner", "Couper le son",
        "Nettoyer", "Enregistrer", "Copier", "Traduire", "Verrouiller",
        "Coffre des Messages Retirés", "Retirer le message", "Retiré", "Confirmations de lecture", "Indicateur de saisie",
        "Statut en ligne", "Story", "Stories", "Figer la Story à la fin", "Reels",
        "Sponsorisé", "Publicités", "Badges d'onglet", "Barre de navigation", "Barre inférieure",
        "Mode sombre", "Noir Pur", "Filtre Nocturne", "Taux de Rafraîchissement Élevé", "Garder l'Écran Allumé",
        "Double Retour pour Quitter", "Verrouillage d'App", "Biométrie", "Masquer dans Récents", "Retourner pour Masquer",
        "Paquet Clone", "Nom d'App Personnalisé", "Bloquer Mises à Jour Play Store", "Nettoyer Liens de Suivi", "Anti-Hameçonnage",
        "Télémétrie", "Analytique", "Offres Promo", "Fenêtres Pop-up", "Bannières",
        "Suggestions", "Rechercher", "Historique", "Téléchargements", "Haute qualité",
        "Capture d'écran", "Filigrane", "Message vocal", "Appel vidéo", "Enregistreur d'appels",
        "Sourdine auto", "Lecture auto", "Vibrations", "Taille de police", "Navigateur externe",
        "Nettoyeur de cache", "Réponse rapide", "Signets", "Sauvegarde et Restauration", "Coffre",
    ],
    "de": [
        "Einstellungen", "Datenschutz", "Datenschutz & Tarnung", "Werbung & Feed", "Werbefrei & Aufgeräumt",
        "Design", "Design & Hardware", "Medien", "Wiedergabe", "Audio & Fokus",
        "Sicherheit", "Einrichtung", "Einrichtung & Koexistenz", "Studios", "Chats",
        "Benachrichtigungen", "Anrufe", "Backup", "Navigation", "Kontrollzentrum",
        "Ausblenden", "Deaktivieren", "Entfernen", "Blockieren", "Entsperren",
        "Aktivieren", "Erzwingen", "Benutzerdefiniert", "Automatisch", "Bestätigen vor",
        "Anzeigen", "Behalten", "Bereinigen", "Umgehen", "Stummschalten",
        "Bereinigen", "Speichern", "Kopieren", "Übersetzen", "Sperren",
        "Tresor für gelöschte Nachrichten", "Zurückziehen", "Zurückgezogen", "Lesebestätigungen", "Tipp-Anzeige",
        "Online-Status", "Story", "Stories", "Story am Ende anhalten", "Reels",
        "Gesponsert", "Werbung", "Tab-Badges", "Navigationsleiste", "Untere Leiste",
        "Dunkelmodus", "Reines Schwarz", "Nacht-Dimmer", "Hohe Bildwiederholrate", "Bildschirm wach halten",
        "2x Zurück zum Beenden", "App-Sperre", "Biometrie", "Vorschau in Verlauf ausblenden", "Umdrehen zum Verbergen",
        "Klon-Paket", "Eigener App-Name", "Play Store Updates blockieren", "Tracking-Links bereinigen", "Anti-Phishing",
        "Telemetrie", "Analyse", "Upgrade-Hinweise", "Pop-ups", "Banner",
        "Vorschläge", "Suche", "Verlauf", "Downloads", "Hohe Qualität",
        "Screenshot", "Wasserzeichen", "Sprachnachricht", "Videoanruf", "Anrufaufnahme",
        "Auto-Stumm", "Auto-Wiedergabe", "Haptik", "Schriftgröße", "Externer Browser",
        "Cache-Reiniger", "Schnellantwort", "Lesezeichen", "Sichern & Wiederherstellen", "Tresor",
    ],
    "it": [
        "Impostazioni", "Privacy", "Privacy e Invisibilità", "Annunci e Feed", "Senza Annunci e Pulito",
        "Aspetto", "Aspetto e Hardware", "Media", "Riproduzione", "Audio e Focus",
        "Sicurezza", "Configurazione", "Installazione e Coesistenza", "Studio", "Conversazioni",
        "Notifiche", "Chiamate", "Backup", "Navigazione", "Centro di Controllo",
        "Nascondi", "Disattiva", "Rimuovi", "Blocca", "Sblocca",
        "Attiva", "Forza", "Personalizzato", "Auto", "Conferma prima di",
        "Mostra", "Mantieni", "Pulisci", "Salta", "Silenzia",
        "Pulisci", "Salva", "Copia", "Traduci", "Blocca",
        "Archivio Messaggi Ritirati", "Annulla invio", "Ritirato", "Conferme di lettura", "Indicatore di scrittura",
        "Stato online", "Storia", "Storie", "Blocca Storia alla fine", "Reels",
        "Sponsorizzato", "Annunci", "Badge schede", "Barra di navigazione", "Barra inferiore",
        "Modalità scura", "Nero Puro", "Filtro Notturno", "Frequenza di Aggiornamento Alta", "Mantieni Schermo Acceso",
        "Doppio Indietro per Uscire", "Blocco App", "Biometria", "Nascondi nei Recenti", "Capovolgi per Nascondere",
        "Pacchetto Clone", "Nome App Personalizzato", "Blocca Aggiornamenti Play Store", "Pulisci Link Traccianti", "Anti-Phishing",
        "Telemetria", "Analisi", "Promozioni", "Popup", "Banner",
        "Suggerimenti", "Cerca", "Cronologia", "Download", "Alta qualità",
        "Screenshot", "Filigrana", "Messaggio vocale", "Videochiamata", "Registratore chiamate",
        "Muto automatico", "Riproduzione automatica", "Feedback aptico", "Dimensione carattere", "Browser esterno",
        "Pulizia cache", "Risposta rapida", "Segnalibri", "Backup e Ripristino", "Archivio",
    ],
    "nl": [
        "Instellingen", "Privacy", "Privacy & Onzichtbaar", "Advertenties & Feed", "Advertentievrij & Schoon",
        "Uiterlijk", "Uiterlijk & Hardware", "Media", "Afspelen", "Audio & Focus",
        "Beveiliging", "Installatie", "Installatie & Co-existentie", "Studio's", "Gesprekken",
        "Meldingen", "Gesprekken", "Back-up", "Navigatie", "Bedieningspaneel",
        "Verbergen", "Uitschakelen", "Verwijderen", "Blokkeren", "Ontgrendelen",
        "Inschakelen", "Forceren", "Aangepast", "Automatisch", "Bevestigen voor",
        "Tonen", "Behouden", "Opschonen", "Omzeilen", "Dempen",
        "Opschonen", "Opslaan", "Kopiëren", "Vertalen", "Vergrendelen",
        "Kluis voor Ingetrokken Berichten", "Verzenden ongedaan maken", "Ingetrokken", "Leesbewijzen", "Typindicator",
        "Onlinestatus", "Verhaal", "Verhalen", "Verhaal aan einde bevriezen", "Reels",
        "Gesponsord", "Advertenties", "Tab-badges", "Navigatiebalk", "Onderste balk",
        "Donkere modus", "Puur Zwart", "Nachtdimmer", "Hoge Verversingssnelheid", "Scherm Aan Houden",
        "2x Terug om te Sluiten", "App-vergrendeling", "Biometrie", "Verbergen in Recent", "Omdraaien om te Verbergen",
        "Kloonpakket", "Aangepaste App-naam", "Play Store Updates Blokkeren", "Trackinglinks Opschonen", "Anti-phishing",
        "Telemetrie", "Analyse", "Upsell", "Pop-ups", "Banners",
        "Suggesties", "Zoeken", "Geschiedenis", "Downloads", "Hoge kwaliteit",
        "Schermafbeelding", "Watermerk", "Spraakbericht", "Videogesprek", "Gespreksopname",
        "Auto-dempen", "Automatisch afspelen", "Haptiek", "Tekstgrootte", "Externe browser",
        "Cache-opschoner", "Snel antwoorden", "Bladwijzers", "Back-up & Herstel", "Kluis",
    ],
    "ru": [
        "Настройки", "Конфиденциальность", "Приватность и Скрытность", "Реклама и Лента", "Без рекламы и Чисто",
        "Оформление", "Оформление и Экран", "Медиа", "Воспроизведение", "Аудио и Фокус",
        "Безопасность", "Установка", "Установка и Совместимость", "Студии", "Чаты",
        "Уведомления", "Звонки", "Резервная копия", "Навигация", "Центр управления",
        "Скрыть", "Отключить", "Удалить", "Заблокировать", "Разблокировать",
        "Включить", "Принудительно", "Свой", "Авто", "Подтверждать перед",
        "Показать", "Сохранять", "Очистить", "Обойти", "Без звука",
        "Очистить", "Сохранить", "Копировать", "Перевести", "Заблокировать",
        "Хранилище удалённых сообщений", "Отмена отправки", "Удалено", "Отчёты о прочтении", "Индикатор набора",
        "Статус в сети", "История", "Истории", "Пауза в конце Истории", "Reels",
        "Реклама", "Реклама", "Счётчики вкладок", "Панель навигации", "Нижняя панель",
        "Тёмная тема", "Чистый чёрный", "Ночной фильтр", "Высокая герцовка", "Не выключать экран",
        "Двойной Назад для выхода", "Блокировка приложения", "Биометрия", "Скрыть в Недавних", "Перевернуть для скрытия",
        "Клон-пакет", "Своё название приложения", "Блокировка обновлений Play Store", "Очистка ссылок от трекеров", "Антифишинг",
        "Телеметрия", "Аналитика", "Навязчивые предложения", "Всплывающие окна", "Баннеры",
        "Рекомендации", "Поиск", "История", "Загрузки", "Высокое качество",
        "Скриншот", "Водяной знак", "Голосовое сообщение", "Видеозвонок", "Запись звонков",
        "Авто-без звука", "Автовоспроизведение", "Виброотклик", "Масштаб шрифта", "Внешний браузер",
        "Очистка кэша", "Быстрый ответ", "Закладки", "Резервное копирование", "Хранилище",
    ],
    "uk": [
        "Налаштування", "Конфіденційність", "Приватність і Невидимість", "Реклама та Стрічка", "Без реклами",
        "Зовнішній вигляд", "Вигляд і Екран", "Медіа", "Відтворення", "Аудіо та Фокус",
        "Безпека", "Встановлення", "Встановлення та Сумісність", "Студії", "Чати",
        "Сповіщення", "Дзвінки", "Резервна копія", "Навігація", "Центр керування",
        "Приховати", "Вимкнути", "Видалити", "Заблокувати", "Розблокувати",
        "Увімкнути", "Примусово", "Власний", "Авто", "Підтверджувати перед",
        "Показати", "Зберігати", "Очистити", "Обійти", "Без звуку",
        "Очистити", "Зберегти", "Копіювати", "Перекласти", "Заблокувати",
        "Сховище скасованих повідомлень", "Скасувати надсилання", "Скасовано", "Звіти про прочитання", "Індикатор набору",
        "Статус у мережі", "Історія", "Історії", "Зупиняти Історію в кінці", "Reels",
        "Реклама", "Реклама", "Значки вкладок", "Панель навігації", "Нижня панель",
        "Темна тема", "Чистий чорний", "Нічний фільтр", "Висока частота оновлення", "Не вимикати екран",
        "Подвійне Назад для виходу", "Блокування додатка", "Біометрія", "Приховати в Недавніх", "Перевернути для приховування",
        "Клон-пакет", "Власна назва додатка", "Блокування оновлень Play Store", "Очищення посилань від трекерів", "Антифішинг",
        "Телеметрія", "Аналітика", "Промо-пропозиції", "Спливаючі вікна", "Банери",
        "Рекомендації", "Пошук", "Історія", "Завантаження", "Висока якість",
        "Знімок екрана", "Водяний знак", "Голосове повідомлення", "Відеодзвінок", "Запис дзвінків",
        "Авто-без звуку", "Автовідтворення", "Вібровідгук", "Масштаб шрифту", "Зовнішній браузер",
        "Очищення кешу", "Швидка відповідь", "Закладки", "Резервне копіювання", "Сховище",
    ],
    "pl": [
        "Ustawienia", "Prywatność", "Prywatność i Ukrycie", "Reklamy i Kanał", "Bez Reklam i Czysto",
        "Wygląd", "Wygląd i Sprzęt", "Media", "Odtwarzanie", "Audio i Skupienie",
        "Bezpieczeństwo", "Konfiguracja", "Instalacja i Współistnienie", "Studia", "Rozmowy",
        "Powiadomienia", "Połączenia", "Kopia zapasowa", "Nawigacja", "Centrum Sterowania",
        "Ukryj", "Wyłącz", "Usuń", "Zablokuj", "Odblokuj",
        "Włącz", "Wymuś", "Własny", "Auto", "Potwierdź przed",
        "Pokaż", "Zachowaj", "Oczyść", "Omiń", "Wycisz",
        "Wyczyść", "Zapisz", "Kopiuj", "Przetłumacz", "Zablokuj",
        "Skarbiec Cofniętych Wiadomości", "Cofnij wysłanie", "Cofnięto", "Potwierdzenia odczytu", "Wskaźnik pisania",
        "Status online", "Relacja", "Relacje", "Zatrzymaj Relację na końcu", "Reels",
        "Sponsorowane", "Reklamy", "Plakietki kart", "Pasek nawigacji", "Dolny pasek",
        "Tryb ciemny", "Czysta Czerń", "Nocny Przyciemniacz", "Wysokie Odświeżanie", "Nie Wygaszaj Ekranu",
        "Podwójne Wstecz aby Wyjść", "Blokada Aplikacji", "Biometria", "Ukryj w Ostatnich", "Odwróć aby Ukryć",
        "Pakiet Klon", "Własna Nazwa Aplikacji", "Blokuj Aktualizacje Play Store", "Usuń Trackery z Linków", "Antyphishing",
        "Telemetria", "Analityka", "Oferty Upgrade", "Okienka Pop-up", "Banery",
        "Propozycje", "Szukaj", "Historia", "Pobrane", "Wysoka jakość",
        "Zrzut ekranu", "Znak wodny", "Wiadomość głosowa", "Rozmowa wideo", "Nagrywanie rozmów",
        "Auto-wyciszenie", "Autoodtwarzanie", "Wibracje", "Skala czcionki", "Zewnętrzna przeglądarka",
        "Czyszczenie pamięci", "Szybka odpowiedź", "Zakładki", "Kopia i Przywracanie", "Skarbiec",
    ],
    "ar": [
        "الإعدادات", "الخصوصية", "الخصوصية والتخفي", "الإعلانات والموجز", "بدون إعلانات ومنظم",
        "المظهر", "المظهر والعتاد", "الوسائط", "التشغيل", "الصوت والتركيز",
        "الأمان", "الإعداد", "الإعداد والتعايش", "الاستوديوهات", "المحادثات",
        "الإشعارات", "المكالمات", "النسخ الاحتياطي", "التنقل", "مركز التحكم",
        "إخفاء", "تعطيل", "إزالة", "حظر", "فتح القفل",
        "تفعيل", "فرض", "مخصص", "تلقائي", "تأكيد قبل",
        "إظهار", "الاحتفاظ", "تنظيف", "تجاوز", "كتم",
        "تنظيف", "حفظ", "نسخ", "ترجمة", "قفل",
        "خزنة الرسائل المسحوبة", "إلغاء الإرسال", "تم السحب", "إشعارات القراءة", "مؤشر الكتابة",
        "حالة الاتصال", "القصة", "القصص", "تجميد القصة عند النهاية", "Reels",
        "ممول", "الإعلانات", "شارات التبويب", "شريط التنقل", "الشريط السفلي",
        "الوضع الداكن", "أسود نقي", "خافت ليلي", "معدل تحديث عالٍ", "إبقاء الشاشة مضاءة",
        "رجوع مرتين للخروج", "قفل التطبيق", "البصمة", "إخفاء في التطبيقات الأخيرة", "اقلب الهاتف للإخفاء",
        "نسخة مستنسخة", "اسم تطبيق مخصص", "منع تحديثات المتجر", "إزالة متتبعات الروابط", "مكافحة التصيد",
        "القياس عن بُعد", "التحليلات", "عروض الترقية", "النوافذ المنبثقة", "اللافتات",
        "الاقتراحات", "بحث", "السجل", "التنزيلات", "جودة عالية",
        "لقطة شاشة", "علامة مائية", "رسالة صوتية", "مكالمة فيديو", "مسجل المكالمات",
        "كتم تلقائي", "تشغيل تلقائي", "الاهتزاز", "حجم الخط", "متصفح خارجي",
        "منظف الذاكرة المؤقتة", "رد سريع", "الإشارات المرجعية", "النسخ الاحتياطي والاستعادة", "الخزنة",
    ],
    "fa": [
        "تنظیمات", "حریم خصوصی", "حریم خصوصی و ناشناس", "تبلیغات و فید", "بدون تبلیغ و مرتب",
        "ظاهر", "ظاهر و سخت‌افزار", "رسانه", "پخش", "صدا و تمرکز",
        "امنیت", "نصب", "نصب و هم‌زیستی", "استودیوها", "گفتگوها",
        "اعلان‌ها", "تماس‌ها", "پشتیبان‌گیری", "ناوبری", "مرکز کنترل",
        "مخفی کردن", "غیرفعال کردن", "حذف", "مسدود کردن", "باز کردن قفل",
        "فعال کردن", "اجباری کردن", "سفارشی", "خودکار", "تأیید قبل از",
        "نمایش", "نگهداری", "پاکسازی", "رد کردن", "بی‌صدا کردن",
        "پاکسازی", "ذخیره", "کپی", "ترجمه", "قفل",
        "گاوصندوق پیام‌های حذف‌شده", "لغو ارسال", "لغو ارسال شد", "تیک خوانده شدن", "نشانگر تایپ",
        "وضعیت آنلاین", "استوری", "استوری‌ها", "توقف استوری در پایان", "Reels",
        "تبلیغاتی", "تبلیغات", "نشانگر تب‌ها", "نوار ناوبری", "نوار پایین",
        "حالت تیره", "سیاه خالص", "فیلتر شب", "نرخ نوسازی بالا", "روشن ماندن صفحه",
        "دوبار بازگشت برای خروج", "قفل برنامه", "بیومتریک", "مخفی در برنامه‌های اخیر", "برگرداندن گوشی برای مخفی‌سازی",
        "بسته کلون", "نام سفارشی برنامه", "مسدود کردن آپدیت فروشگاه", "پاکسازی لینک ردیاب", "ضد فیشینگ",
        "تله‌متری", "آنالیتیکس", "پیشنهاد ارتقا", "پاپ‌آپ‌ها", "بنرها",
        "پیشنهادها", "جستجو", "تاریخچه", "دانلودها", "کیفیت بالا",
        "اسکرین‌شات", "واترمارک", "پیام صوتی", "تماس تصویری", "ضبط تماس",
        "بی‌صدا خودکار", "پخش خودکار", "لرزش لمسی", "اندازه فونت", "مرورگر خارجی",
        "پاکسازی کش", "پاسخ سریع", "نشانک‌ها", "پشتیبان و بازیابی", "گاوصندوق",
    ],
    "he": [
        "הגדרות", "פרטיות", "פרטיות והסתרה", "מודעות ופיד", "ללא מודעות ונקי",
        "מראה", "מראה וחומרה", "מדיה", "ניגון", "שמע ומיקוד",
        "אבטחה", "התקנה", "התקנה ודו-קיום", "אולפנים", "שיחות",
        "התראות", "שיחות", "גיבוי", "ניווט", "מרכז הבקרה",
        "הסתר", "השבת", "הסר", "חסום", "בטל נעילה",
        "הפעל", "כפה", "מותאם אישית", "אוטומטי", "אשר לפני",
        "הצג", "שמור", "נקה", "עקוף", "השתק",
        "נקה", "שמור", "העתק", "תרגם", "נעל",
        "כספת הודעות שנמחקו", "בטל שליחה", "בוטלה שליחה", "אישורי קריאה", "מחוון הקלדה",
        "סטטוס מקוון", "סטורי", "סטוריז", "הקפא סטורי בסיום", "Reels",
        "ממומן", "מודעות", "תגי לשוניות", "סרגל ניווט", "סרגל תחתון",
        "מצב כהה", "שחור מוחלט", "עמעום לילה", "קצב רענון גבוה", "השאר מסך דולק",
        "חזור פעמיים ליציאה", "נעילת אפליקציה", "ביומטרי", "הסתר באחרונים", "הפוך להסתרה",
        "חבילת שיבוט", "שם אפליקציה מותאם", "חסום עדכוני חנות", "נקה קישורי מעקב", "אנטי-פישינג",
        "טלמטריה", "אנליטיקה", "הצעות שדרוג", "חלונות קופצים", "באנרים",
        "הצעות", "חיפוש", "היסטוריה", "הורדות", "איכות גבוהה",
        "צילום מסך", "סימן מים", "הודעה קולית", "שיחת וידאו", "מקליט שיחות",
        "השתקה אוטומטית", "ניגון אוטומטי", "רטט", "גודל גופן", "דפדפן חיצוני",
        "ניקוי מטמון", "תגובה מהירה", "סימניות", "גיבוי ושחזור", "כספת",
    ],
    "hi": [
        "सेटिंग्स", "गोपनीयता", "गोपनीयता और स्टील्थ", "विज्ञापन और फ़ीड", "विज्ञापन-मुक्त",
        "दिखावट", "दिखावट और हार्डवेयर", "मीडिया", "प्लेबैक", "ऑडियो और फ़ोकस",
        "सुरक्षा", "सेटअप", "सेटअप और सह-अस्तित्व", "स्टूडियो", "बातचीत",
        "सूचनाएँ", "कॉल", "बैकअप", "नेविगेशन", "कंट्रोल हब",
        "छिपाएँ", "अक्षम करें", "हटाएँ", "ब्लॉक करें", "अनलॉक करें",
        "सक्षम करें", "बाध्य करें", "कस्टम", "ऑटो", "इससे पहले पुष्टि करें",
        "दिखाएँ", "रखें", "साफ़ करें", "बायपास करें", "म्यूट करें",
        "साफ़ करें", "सहेजें", "कॉपी करें", "अनुवाद करें", "लॉक करें",
        "हटाए गए संदेश वॉल्ट", "संदेश वापस लें", "वापस लिया गया", "पढ़ने की रसीद", "टाइपिंग संकेतक",
        "ऑनलाइन स्थिति", "स्टोरी", "स्टोरीज़", "स्टोरी अंत में रोकें", "Reels",
        "प्रायोजित", "विज्ञापन", "टैब बैज", "नेविगेशन बार", "निचला बार",
        "डार्क मोड", "शुद्ध काला", "नाइट डिमर", "उच्च रिफ़्रेश दर", "स्क्रीन चालू रखें",
        "बाहर निकलने के लिए 2 बार बैक", "ऐप लॉक", "बायोमेट्रिक", "रीसेंट्स में छिपाएँ", "छिपाने के लिए फ़ोन पलटें",
        "क्लोन पैकेज", "कस्टम ऐप नाम", "Play Store अपडेट रोकें", "लिंक ट्रैकर हटाएँ", "एंटी-फ़िशिंग",
        "टेलीमेट्री", "एनालिटिक्स", "अपग्रेड प्रचार", "पॉप-अप", "बैनर",
        "सुझाव", "खोजें", "इतिहास", "डाउनलोड", "उच्च गुणवत्ता",
        "स्क्रीनशॉट", "वॉटरमार्क", "वॉइस नोट", "वीडियो कॉल", "कॉल रिकॉर्डर",
        "ऑटो-म्यूट", "ऑटो-प्ले", "हैप्टिक्स", "फ़ॉन्ट आकार", "बाहरी ब्राउज़र",
        "कैश क्लीनर", "त्वरित उत्तर", "बुकमार्क", "बैकअप और रीस्टोर", "वॉल्ट",
    ],
    "bn": [
        "সেটিংস", "গোপনীয়তা", "গোপনীয়তা ও স্টিলথ", "বিজ্ঞাপন ও ফিড", "বিজ্ঞাপনমুক্ত",
        "চেহারা", "চেহারা ও হার্ডওয়্যার", "মিডিয়া", "প্লেব্যাক", "অডিও ও ফোকাস",
        "নিরাপত্তা", "সেটআপ", "সেটআপ ও সহাবস্থান", "স্টুডিও", "কথোপকথন",
        "বিজ্ঞপ্তি", "কল", "ব্যাকআপ", "নেভিগেশন", "কন্ট্রোল হাব",
        "লুকান", "নিষ্ক্রিয় করুন", "সরান", "ব্লক করুন", "আনলক করুন",
        "সক্রিয় করুন", "বাধ্য করুন", "কাস্টম", "অটো", "আগে নিশ্চিত করুন",
        "দেখান", "রাখুন", "মুছুন", "এড়িয়ে যান", "মিউট করুন",
        "পরিষ্কার করুন", "সংরক্ষণ করুন", "কপি করুন", "অনুবাদ করুন", "লক করুন",
        "মুছে ফেলা বার্তার ভল্ট", "আনসেন্ড", "আনসেন্ড করা হয়েছে", "পড়ার রসিদ", "টাইপিং সূচক",
        "অনলাইন স্থিতি", "স্টোরি", "স্টোরিজ", "শেষে স্টোরি থামান", "Reels",
        "স্পনসরড", "বিজ্ঞাপন", "ট্যাব ব্যাজ", "নেভিগেশন বার", "নিচের বার",
        "ডার্ক মোড", "খাঁটি কালো", "নাইট ডিমার", "উচ্চ রিফ্রেশ রেট", "স্ক্রিন চালু রাখুন",
        "বের হতে ২ বার ব্যাক চাপুন", "অ্যাপ লক", "বায়োমেট্রিক", "সাম্প্রতিক অ্যাপে লুকান", "লুকাতে ফোন উল্টান",
        "ক্লোন প্যাকেজ", "কাস্টম অ্যাপ নাম", "Play Store আপডেট বন্ধ", "লিংক ট্র্যাকার সরান", "অ্যান্টি-ফিশিং",
        "টেলিমেট্রি", "অ্যানালিটিক্স", "আপগ্রেড প্রচার", "পপ-আপ", "ব্যানার",
        "পরামর্শ", "খুঁজুন", "ইতিহাস", "ডাউনলোড", "উচ্চ মান",
        "স্ক্রিনশট", "ওয়াটারমার্ক", "ভয়েস নোট", "ভিডিও কল", "কল রেকর্ডার",
        "অটো-মিউট", "অটো-প্লে", "হ্যাপটিক্স", "ফন্ট স্কেল", "বাহ্যিক ব্রাউজার",
        "ক্যাশ ক্লিনার", "দ্রুত উত্তর", "বুকমার্ক", "ব্যাকআপ ও পুনরুদ্ধার", "ভল্ট",
    ],
    "ur": [
        "ترتیبات", "رازداری", "رازداری اور خفیہ موڈ", "اشتہارات اور فیڈ", "بغیر اشتہار",
        "ظاہری شکل", "ظاہری شکل اور ہارڈویئر", "میڈیا", "پلے بیک", "آڈیو اور فوکس",
        "سیکیورٹی", "سیٹ اپ", "سیٹ اپ اور ہم آہنگی", "اسٹوڈیوز", "گفتگو",
        "اطلاعات", "کالز", "بیک اپ", "نیویگیشن", "کنٹرول ہب",
        "چھپائیں", "غیر فعال کریں", "ہٹائیں", "بلاک کریں", "ان لاک کریں",
        "فعال کریں", "زبردستی", "کسٹم", "آٹو", "پہلے تصدیق کریں",
        "دکھائیں", "رکھیں", "صاف کریں", "بائی پاس کریں", "خاموش کریں",
        "صاف کریں", "محفوظ کریں", "کاپی کریں", "ترجمہ کریں", "لاک کریں",
        "حذف شدہ پیغامات کا والٹ", "ارسال منسوخ کریں", "منسوخ شدہ", "پڑھنے کی رسیدیں", "ٹائپنگ اشارہ",
        "آن لائن اسٹیٹس", "اسٹوری", "اسٹوریز", "آخر میں اسٹوری روکیں", "Reels",
        "اسپانسرڈ", "اشتہارات", "ٹیب بیجز", "نیویگیشن بار", "نچلا بار",
        "ڈارک موڈ", "خالص کالا", "نائٹ ڈمر", "ہائی ریفریش ریٹ", "اسکرین آن رکھیں",
        "باہر نکلنے کے لیے 2 بار بیک", "ایپ لاک", "بایومیٹرک", "حالیہ ایپس میں چھپائیں", "چھپانے کے لیے فون پلٹیں",
        "کلون پیکج", "کسٹم ایپ نام", "Play Store اپڈیٹ روکیں", "لنک ٹریکر ہٹائیں", "اینٹی فشنگ",
        "ٹیلی میٹری", "اینالیٹکس", "اپ گریڈ پرومو", "پاپ اپس", "بینرز",
        "تجاویز", "تلاش", "تاریخچہ", "ڈاؤن لوڈز", "اعلیٰ معیار",
        "اسکرین شاٹ", "واٹر مارک", "وائس نوٹ", "ویڈیو کال", "کال ریکارڈر",
        "آٹو میوٹ", "آٹو پلے", "ہیپٹکس", "فونٹ سائز", "بیرونی براؤزر",
        "کیش کلینر", "فوری جواب", "بک مارکس", "بیک اپ اور بحالی", "والٹ",
    ],
}

# Remaining 35 verified living languages (full 55 distinct languages total = 58 with en/vi/tr!)
EXTRA_LANGS = {
    "cs": ["Nastavení", "Soukromí", "Reklamy a kanál", "Vzhled", "Média", "Zabezpečení", "Skrýt", "Zakázat", "Odebrat", "Blokovat", "Odemknout", "Povolit", "Trezor smazaných zpráv", "Zrušit odeslání", "Potvrzení přečtení", "Příběhy", "Sponzorováno", "Tmavý režim", "Zámek aplikace", "Klonovat balíček"],
    "sk": ["Nastavenia", "Súkromie", "Reklamy a kanál", "Vzhľad", "Médiá", "Zabezpečenie", "Skryť", "Zakázať", "Odstrániť", "Blokovať", "Odomknúť", "Povoliť", "Trezor zrušených správ", "Zrušiť odoslanie", "Potvrdenia prečítania", "Príbehy", "Sponzorované", "Tmavý režim", "Zámok aplikácie", "Klonovať balík"],
    "ro": ["Setări", "Confidențialitate", "Reclame și Feed", "Aspect", "Media", "Securitate", "Ascunde", "Dezactivează", "Elimină", "Blochează", "Deblochează", "Activează", "Seif mesaje retrase", "Anulează trimiterea", "Confirmări de citire", "Povești", "Sponsorizat", "Mod întunecat", "Blocare aplicație", "Pachet clonă"],
    "hu": ["Beállítások", "Adatvédelem", "Hirdetések és Hírfolyam", "Megjelenés", "Média", "Biztonság", "Elrejtés", "Letiltás", "Eltávolítás", "Blokkolás", "Feloldás", "Engedélyezés", "Visszavont üzenetek tára", "Küldés visszavonása", "Olvasási visszaigazolás", "Történetek", "Szponzorált", "Sötét mód", "Alkalmazászár", "Klón csomag"],
    "bg": ["Настройки", "Поверителност", "Реклами и емисия", "Външен вид", "Медия", "Сигурност", "Скрий", "Деактивирай", "Премахни", "Блокирай", "Отключи", "Активирай", "Трезор за изтрити съобщения", "Отмени изпращане", "Разписки за прочитане", "Истории", "Спонсорирано", "Тъмен режим", "Заключване на приложението", "Клониран пакет"],
    "el": ["Ρυθμίσεις", "Απόρρητο", "Διαφημίσεις και Ροή", "Εμφάνιση", "Πολυμέσα", "Ασφάλεια", "Απόκρυψη", "Απενεργοποίηση", "Αφαίρεση", "Αποκλεισμός", "Ξεκλείδωμα", "Ενεργοποίηση", "Θησαυροφυλάκιο ανακληθέντων", "Αναίρεση αποστολής", "Αποδείξεις ανάγνωσης", "Ιστορίες", "Χορηγούμενο", "Σκούρο θέμα", "Κλείδωμα εφαρμογής", "Κλωνοποιημένο πακέτο"],
    "sv": ["Inställningar", "Integritet", "Annonser och flöde", "Utseende", "Media", "Säkerhet", "Dölj", "Inaktivera", "Ta bort", "Blockera", "Lås upp", "Aktivera", "Valv för ångrade meddelanden", "Ångra skickande", "Läskvitton", "Händelser", "Sponsrad", "Mörkt läge", "Applås", "Klonpaket"],
    "da": ["Indstillinger", "Privatliv", "Annoncer og feed", "Udseende", "Medier", "Sikkerhed", "Skjul", "Deaktiver", "Fjern", "Bloker", "Lås op", "Aktiver", "Boks til fortrudte beskeder", "Fortryd afsendelse", "Læsekvitteringer", "Historier", "Sponsoreret", "Mørk tilstand", "App-lås", "Klonpakke"],
    "fi": ["Asetukset", "Tietosuoja", "Mainokset ja syöte", "Ulkoasu", "Media", "Turvallisuus", "Piilota", "Poista käytöstä", "Poista", "Estä", "Avaa lukitus", "Ota käyttöön", "Peruttujen viestien holvi", "Peru lähetys", "Lukukuittaukset", "Tarinat", "Sponsoroitu", "Tumma tila", "Sovelluslukko", "Kloonipaketti"],
    "nb": ["Innstillinger", "Personvern", "Annonser og feed", "Utseende", "Medier", "Sikkerhet", "Skjul", "Deaktiver", "Fjern", "Blokker", "Lås opp", "Aktiver", "Hvelv for angrede meldinger", "Angre sending", "Lesebekreftelser", "Historier", "Sponset", "Mørk modus", "Applås", "Klonpakke"],
    "hr": ["Postavke", "Privatnost", "Oglasi i feed", "Izgled", "Mediji", "Sigurnost", "Sakrij", "Onemogući", "Ukloni", "Blokiraj", "Otključaj", "Omogući", "Trezor povučenih poruka", "Poništi slanje", "Potvrde čitanja", "Priče", "Sponzorirano", "Tamni način", "Zaključavanje aplikacije", "Klon paket"],
    "sr": ["Подешавања", "Приватност", "Огласи и фид", "Изглед", "Медији", "Безбедност", "Сакриј", "Онемогући", "Уклони", "Блокирај", "Откључај", "Омогући", "Трезор опозваних порука", "Опозови слање", "Потврде читања", "Приче", "Спонзорисано", "Тамни режим", "Закључавање апликације", "Клон пакет"],
    "sl": ["Nastavitve", "Zasebnost", "Oglasi in vir", "Videz", "Mediji", "Varnost", "Skrij", "Onemogoči", "Odstrani", "Blokiraj", "Odkleni", "Omogoči", "Trezor preklicanih sporočil", "Prekliči pošiljanje", "Potrdila o branju", "Zgodbe", "Sponzorirano", "Temni način", "Zaklepanje aplikacije", "Klon paket"],
    "lt": ["Nustatymai", "Privatumas", "Skelbimai ir srautas", "Išvaizda", "Medija", "Sauga", "Slėpti", "Išjungti", "Pašalinti", "Blokuoti", "Atrakinti", "Įjungti", "Atšauktų žinučių saugykla", "Atšaukti siuntimą", "Perskaitymo patvirtinimai", "Istorijos", "Remiama", "Tamsusis režimas", "Programos užraktas", "Klono paketas"],
    "lv": ["Iestatījumi", "Privātums", "Reklāmas un plūsma", "Izskats", "Mediji", "Drošība", "Paslēpt", "Atspējot", "Noņemt", "Bloķēt", "Atbloķēt", "Iespējot", "Atsaukto ziņu glabātuve", "Atsaukt nosūtīšanu", "Lasīšanas apliecinājumi", "Stāsti", "Sponsorēts", "Tumšais režīms", "Lietotnes bloķēšana", "Klona pakotne"],
    "et": ["Seaded", "Privaatsus", "Reklaamid ja voog", "Välimus", "Meedia", "Turvalisus", "Peida", "Keela", "Eemalda", "Blokeeri", "Ava lukustus", "Luba", "Tühistatud sõnumite hoidla", "Tühista saatmine", "Lugemiskinnitused", "Lood", "Sponsoreeritud", "Tume režiim", "Rakenduse lukk", "Kloonpakett"],
    "ca": ["Configuració", "Privadesa", "Anuncis i canal", "Aparença", "Multimèdia", "Seguretat", "Amaga", "Desactiva", "Elimina", "Bloqueja", "Desbloqueja", "Activa", "Caixa de missatges anul·lats", "Anul·la l'enviament", "Confirmacions de lectura", "Històries", "Patrocinat", "Mode fosc", "Bloqueig d'aplicació", "Paquet clon"],
    "km": ["ការកំណត់", "ឯកជនភាព", "ពាណិជ្ជកម្ម និងព័ត៌មាន", "រូបរាង", "មេឌៀ", "សុវត្ថិភាព", "លាក់", "បិទ", "លុប", "ទប់ស្កាត់", "ដោះសោ", "បើក", "ឃ្លាំងសារដែលបានដកហូត", "ដកហូតការផ្ញើ", "បង្កាន់ដៃអាន", "រឿងរ៉ាវ", "ឧបត្ថម្ភ", "របៀបងងឹត", "ចាក់សោកម្មវិធី", "កញ្ចប់ក្លូន"],
    "my": ["ဆက်တင်များ", "ကိုယ်ရေးလုံခြုံမှု", "ကြော်ငြာများနှင့် ဖိဒ်", "အသွင်အပြင်", "မီဒီယာ", "လုံခြုံရေး", "ဖျောက်မည်", "ပိတ်မည်", "ဖယ်ရှားမည်", "ပိတ်ဆို့မည်", "သော့ဖွင့်မည်", "ဖွင့်မည်", "ပြန်ရုပ်သိမ်းစာသိမ်းဆည်းခန်း", "ပို့ခြင်းပြန်ရုပ်သိမ်း", "ဖတ်ပြီးကြောင်းအမှတ်", "စတိုရီများ", "စပွန်ဆာ", "အမှောင်မုဒ်", "အက်ပ်သော့ခတ်", "ကလုန်းပက်ကေ့ချ်"],
    "lo": ["ການຕັ້ງຄ່າ", "ຄວາມເປັນສ່ວນຕົວ", "ໂຄສະນາ ແລະ ຟີດ", "ຮູບລັກສະນະ", "ສື່", "ຄວາມປອດໄພ", "ເຊື່ອງ", "ປິດໃຊ້ງານ", "ລຶບ", "ບລັອກ", "ປົດລັອກ", "ເປີດໃຊ້ງານ", "ຄັງຂໍ້ຄວາມທີ່ຍົກເລີກ", "ຍົກເລີກການສົ່ງ", "ໃບຢັ້ງຢືນການອ່ານ", "ສະຕໍຣີ", "ສະໜັບສະໜູນ", "ໂໝດມືດ", "ລັອກແອັບ", "ແພັກເກດໂຄລນ"],
    "ta": ["அமைப்புகள்", "தனியுரிமை", "விளம்பரங்கள் & ஊட்டம்", "தோற்றம்", "ஊடகம்", "பாதுகாப்பு", "மறை", "முடக்கு", "நீக்கு", "தடு", "திற", "இயக்கு", "நீக்கப்பட்ட செய்திகள் பெட்டகம்", "அனுப்பியதை ரத்துசெய்", "படித்த ரசீதுகள்", "கதைகள்", "விளம்பரம்", "இருண்ட பயன்முறை", "செயலி பூட்டு", "குளோன் தொகுப்பு"],
    "te": ["సెట్టింగ్‌లు", "గోప్యత", "ప్రకటనలు & ఫీడ్", "రూపం", "మీడియా", "భద్రత", "దాచు", "నిలిపివేయి", "తొలగించు", "బ్లాక్ చేయి", "అన్‌లాక్ చేయి", "ప్రారంభించు", "తొలగించిన సందేశాల వాల్ట్", "పంపడం రద్దు చేయి", "చదివిన రసీదులు", "స్టోరీలు", "స్పాన్సర్డ్", "డార్క్ మోడ్", "యాప్ లాక్", "క్లోన్ ప్యాకేజీ"],
    "mr": ["सेटिंग्ज", "गोपनीयता", "जाहिराती आणि फीड", "स्वरूप", "मीडिया", "सुरक्षा", "लपवा", "अक्षम करा", "काढा", "ब्लॉक करा", "अनलॉक करा", "सक्षम करा", "हटवलेल्या संदेशांचे व्हॉल्ट", "पाठवणे रद्द करा", "वाचल्याच्या पावत्या", "स्टोरीज", "प्रायोजित", "डार्क मोड", "अॅप लॉक", "क्लोन पॅकेज"],
    "gu": ["સેટિંગ્સ", "ગોપનીયતા", "જાહેરાતો અને ફીડ", "દેખાવ", "મીડિયા", "સુરક્ષા", "છુપાવો", "અક્ષમ કરો", "દૂર કરો", "બ્લોક કરો", "અનલોક કરો", "સક્ષમ કરો", "પાછા ખેંચેલા સંદેશાની તિજોરી", "મોકલવાનું રદ કરો", "વાંચ્યાની રસીદો", "સ્ટોરીઝ", "પ્રાયોજિત", "ડાર્ક મોડ", "એપ લોક", "ક્લોન પેકેજ"],
    "ne": ["सेटिङहरू", "गोपनीयता", "विज्ञापन र फिड", "रूप", "मिडिया", "सुरक्षा", "लुकाउनुहोस्", "असक्षम गर्नुहोस्", "हटाउनुहोस्", "ब्लक गर्नुहोस्", "अनलक गर्नुहोस्", "सक्षम गर्नुहोस्", "हटाइएका सन्देश भल्ट", "पठाउन रद्द गर्नुहोस्", "पढेको रसिद", "स्टोरीहरू", "प्रायोजित", "डार्क मोड", "एप लक", "क्लोन प्याकेज"],
    "si": ["සැකසුම්", "පෞද්ගලිකත්වය", "දැන්වීම් සහ පෝෂකය", "පෙනුම", "මාධ්‍ය", "ආරක්ෂාව", "සඟවන්න", "අබල කරන්න", "ඉවත් කරන්න", "අවහිර කරන්න", "අගුළු හරින්න", "සබල කරන්න", "ඉවත් කළ පණිවිඩ ගබඩාව", "යැවීම අවලංගු කරන්න", "කියවූ බවට ලදුපත්", "කතන්දර", "අනුග්‍රාහක", "අඳුරු ප්‍රකාරය", "යෙදුම් අගුල", "ක්ලෝන පැකේජය"],
    "sw": ["Mipangilio", "Faragha", "Matangazo na Mlisho", "Mwonekano", "Media", "Usalama", "Ficha", "Zima", "Ondoa", "Zuia", "Fungua", "Washa", "Hifadhi ya Ujumbe Uliofutwa", "Futa kutuma", "Risiti za kusoma", "Hadithi", "Imedhaminiwa", "Hali ya giza", "Kufuli ya Programu", "Kifurushi cha Nakala"],
    "az": ["Ayarlar", "Məxfilik", "Reklamlar və Lent", "Görünüş", "Media", "Təhlükəsizlik", "Gizlət", "Deaktiv et", "Sil", "Blokla", "Kilidi aç", "Aktiv et", "Geri çəkilmiş mesajlar anbarı", "Göndərməni ləğv et", "Oxunma bildirişləri", "Hekayələr", "Sponsorlu", "Qaranlıq rejim", "Tətbiq kilidi", "Klon paketi"],
    "kk": ["Баптаулар", "Құпиялылық", "Жарнама және таспа", "Сыртқы түрі", "Медиа", "Қауіпсіздік", "Жасыру", "Өшіру", "Жою", "Бұғаттау", "Құлыпты ашу", "Қосу", "Жойылған хабарламалар қоймасы", "Жіберуді болдырмау", "Оқылғаны туралы белгі", "Оқиғалар", "Жарнама", "Қараңғы режим", "Қолданба құлпы", "Клон пакеті"],
    "uz": ["Sozlamalar", "Maxfiylik", "Reklama va lenta", "Koʻrinish", "Media", "Xavfsizlik", "Yashirish", "Oʻchirish", "Olib tashlash", "Bloklash", "Qulfdan chiqarish", "Yoqish", "Oʻchirilgan xabarlar ombori", "Yuborishni bekor qilish", "Oʻqilganlik belgilari", "Hikoyalar", "Homiy", "Tungi rejim", "Ilova qulfi", "Klon paketi"],
    "ka": ["პარამეტრები", "კონფიდენციალურობა", "რეკლამა და არხი", "იერსახე", "მედია", "უსაფრთხოება", "დამალვა", "გამორთვა", "წაშლა", "დაბლოკვა", "განბლოკვა", "ჩართვა", "გაუქმებული შეტყობინებების საცავი", "გაგზავნის გაუქმება", "წაკითხვის შეტყობინება", "ისტორიები", "სპონსორირებული", "მუქი რეჟიმი", "აპის დაბლოკვა", "კლონის პაკეტი"],
    "hy": ["Կարգավորումներ", "Գաղտնիություն", "Գովազդ և հոսք", "Տեսք", "Մեդիա", "Անվտանգություն", "Թաքցնել", "Անջատել", "Հեռացնել", "Արգելափակել", "Ապակողպել", "Միացնել", "Չեղարկված նամակների պահոց", "Չեղարկել ուղարկումը", "Ընթերցման նշաններ", "Պատմություններ", "Հովանավորվող", "Մուգ ռեժիմ", "Հավելվածի կողպեք", "Կլոն փաթեթ"],
    "ml": ["ക്രമീകരണങ്ങൾ", "സ്വകാര്യത", "പരസ്യങ്ങളും ഫീഡും", "രൂപം", "മീഡിയ", "സുരക്ഷ", "മറയ്ക്കുക", "പ്രവർത്തനരഹിതമാക്കുക", "നീക്കം ചെയ്യുക", "തടയുക", "അൺലോക്ക്", "പ്രവർത്തനക്ഷമമാക്കുക", "പിൻവലിച്ച സന്ദേശങ്ങളുടെ വോൾട്ട്", "അയയ്ക്കൽ റദ്ദാക്കുക", "വായിച്ച രസീതുകൾ", "സ്റ്റോറികൾ", "സ്പോൺസർ ചെയ്തത്", "ഡാർക്ക് മോഡ്", "ആപ്പ് ലോക്ക്", "ക്ലോൺ പാക്കേജ്"],
    "kn": ["ಸೆಟ್ಟಿಂಗ್‌ಗಳು", "ಗೌಪ್ಯತೆ", "ಜಾಹೀರಾತುಗಳು ಮತ್ತು ಫೀಡ್", "ನೋಟ", "ಮಾಧ್ಯಮ", "ಭದ್ರತೆ", "ಮರೆಮಾಡಿ", "ನಿಷ್ಕ್ರಿಯಗೊಳಿಸಿ", "ತೆಗೆದುಹಾಕಿ", "ನಿರ್ಬಂಧಿಸಿ", "ಅನ್‌ಲಾಕ್ ಮಾಡಿ", "ಸಕ್ರಿಯಗೊಳಿಸಿ", "ಹಿಂಪಡೆದ ಸಂದೇಶಗಳ ವಾಲ್ಟ್", "ಕಳುಹಿಸುವಿಕೆ ರದ್ದುಗೊಳಿಸಿ", "ಓದಿದ ರಸೀದಿಗಳು", "ಸ್ಟೋರಿಗಳು", "ಪ್ರಾಯೋಜಿತ", "ಡಾರ್ಕ್ ಮೋಡ್", "ಆ್ಯಪ್ ಲಾಕ್", "ಕ್ಲೋನ್ ಪ್ಯಾಕೇಜ್"],
    "pa": ["ਸੈਟਿੰਗਾਂ", "ਗੋਪਨੀਯਤਾ", "ਵਿਗਿਆਪਨ ਅਤੇ ਫ਼ੀਡ", "ਦਿੱਖ", "ਮੀਡੀਆ", "ਸੁਰੱਖਿਆ", "ਲੁਕਾਓ", "ਅਸਮਰੱਥ ਕਰੋ", "ਹਟਾਓ", "ਬਲਾਕ ਕਰੋ", "ਅਨਲੌਕ ਕਰੋ", "ਸਮਰੱਥ ਕਰੋ", "ਹਟਾਏ ਸੁਨੇਹਿਆਂ ਦਾ ਵਾਲਟ", "ਭੇਜਣਾ ਰੱਦ ਕਰੋ", "ਪੜ੍ਹਨ ਦੀਆਂ ਰਸੀਦਾਂ", "ਸਟੋਰੀਆਂ", "ਸਪਾਂਸਰਡ", "ਡਾਰਕ ਮੋਡ", "ਐਪ ਲੌਕ", "ਕਲੋਨ ਪੈਕੇਜ"],
}

EXTRA_KEY_INDICES = [0, 1, 3, 5, 7, 10, 20, 21, 22, 23, 24, 25, 40, 41, 43, 47, 50, 55, 61, 65]

# Validate strict key alignment & zh-TW purity
assert len(KEYS) == 95, f"Expected 95 keys, got {len(KEYS)}"
for code, vals in LANG_PACKS.items():
    assert len(vals) == len(KEYS), f"Locale {code} has {len(vals)} != {len(KEYS)}"
for code, vals in EXTRA_LANGS.items():
    assert len(vals) == len(EXTRA_KEY_INDICES), f"Extra locale {code} has {len(vals)} != {len(EXTRA_KEY_INDICES)}"

# Strict Traditional Chinese (zh-TW) anti-Simplified check
ZH_TW_FORBIDDEN = ["撤回消息", "快拍", "已读回执", "未读角标", "设置", "隐私", "应用锁"]
for bad in ZH_TW_FORBIDDEN:
    assert bad not in LANG_PACKS["zh-tw"], f"Simplified term {bad!r} leaked into zh-tw!"

# Pack into compact TSV lines: "code\tidx=val\t..." then GZIP + Base64
lines = []
for code in sorted(LANG_PACKS.keys()):
    vals = LANG_PACKS[code]
    parts = [code] + [v.replace("\t", " ").replace("\n", " ") for v in vals]
    lines.append("\t".join(parts))

for code in sorted(EXTRA_LANGS.keys()):
    vals = EXTRA_LANGS[code]
    full = [""] * len(KEYS)
    for pos, kidx in enumerate(EXTRA_KEY_INDICES):
        full[kidx] = vals[pos].replace("\t", " ").replace("\n", " ")
    lines.append("\t".join([code] + full))

payload = "\n".join(lines).encode("utf-8")
gz = gzip.compress(payload, compresslevel=9)
b64 = base64.b64encode(gz).decode("ascii")
chunks = [b64[i:i+120] for i in range(0, len(b64), 120)]

total_langs = len(LANG_PACKS) + len(EXTRA_LANGS)
print(f"Packed {total_langs} languages ({len(KEYS)} keys each): raw={len(payload)}B -> gzip={len(gz)}B -> b64={len(b64)}B ({len(chunks)} chunks)")

keys_java = ",\n        ".join(json.dumps(k, ensure_ascii=False) for k in KEYS)
chunks_java = ",\n        ".join(f'"{c}"' for c in chunks)

java_code = f'''/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// AUTO-GENERATED by scripts/gen_aurora_multilang_dict.py — DO NOT EDIT DIRECTLY.
package app.zaxor.aurora;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.GZIPInputStream;

/**
 * Offline GZIP-compressed 55-language feature &amp; UI dictionary for Aurora X0R across all apps
 * (58 full-feature languages combined with native {{@code en}}, {{@code vi}}, and {{@code tr}}).
 *
 * <p>Decoded lazily once on first non-en/vi/tr lookup; strictly separates Traditional Chinese
 * ({{@code zh-tw}} / {{@code zh-hk}}) from Simplified Chinese ({{@code zh-cn}}), preserves format
 * placeholders and Do-Not-Translate technical tokens, and supports composable UI phrase rules.</p>
 */
public final class AuroraMultiLangDictionary {{

    public static final int LANGUAGE_COUNT = {total_langs};
    public static final int TOTAL_WITH_CORE_COUNT = {total_langs} + 3;
    public static final int KEY_COUNT = {len(KEYS)};

    private static final String[] CANONICAL_KEYS = new String[] {{
        {keys_java}
    }};

    private static final String[] PACKED_CHUNKS = new String[] {{
        {chunks_java}
    }};

    private static volatile Map<String, String[]> decodedTable;
    private static volatile String[] appPackKeys;
    private static volatile Map<String, String[]> decodedAppTable;
    private static volatile boolean appPackInitAttempted;
    private static final ConcurrentHashMap<String, Map<String, String>> EXACT_INDEX_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Map<String, String>> APP_EXACT_INDEX_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String[][]> PHRASE_RULES_CACHE = new ConcurrentHashMap<>();

    private AuroraMultiLangDictionary() {{ }}

    /** Canonicalizes a BCP-47 locale tag to a dictionary key (e.g. {{@code zh-Hant-TW}} -&gt; {{@code zh-tw}}). */
    public static String resolvePackCode(String bcp47) {{
        if (bcp47 == null || bcp47.isEmpty()) return null;
        String low = bcp47.trim().toLowerCase(Locale.ROOT).replace('_', '-');
        Map<String, String[]> tbl = ensureDecoded();
        if (tbl.containsKey(low)) return low;
        if (low.startsWith("zh-hant") || low.startsWith("zh-tw")) return "zh-tw";
        if (low.startsWith("zh-hk") || low.startsWith("zh-mo")) return "zh-hk";
        if (low.startsWith("zh")) return "zh-cn";
        if (low.startsWith("pt-br")) return "pt-br";
        if (low.startsWith("tl")) return "fil";
        if (low.startsWith("no") || low.startsWith("nn")) return "nb";
        if (low.startsWith("iw")) return "he";
        if (low.startsWith("in")) return "id";
        int dash = low.indexOf('-');
        if (dash > 0) {{
            String base = low.substring(0, dash);
            if (tbl.containsKey(base)) return base;
        }}
        return null;
    }}

    public static boolean supportsLanguage(String bcp47) {{
        return resolvePackCode(bcp47) != null;
    }}

    public static Set<String> supportedPackCodes() {{
        return Collections.unmodifiableSet(ensureDecoded().keySet());
    }}

    /** Returns true when the current extension bundles a per-app {{@code AuroraAppL10nGenerated}} table. */
    public static boolean hasAppPack() {{
        ensureAppPackDecoded();
        return appPackKeys != null && appPackKeys.length > 0 && decodedAppTable != null && !decodedAppTable.isEmpty();
    }}

    /** Returns the number of exact full-sentence keys bundled for the current extension (0 if none). */
    public static int appPackKeyCount() {{
        ensureAppPackDecoded();
        return appPackKeys != null ? appPackKeys.length : 0;
    }}

    /** Translates an English feature title, section heading, or UI label into the target language. */
    public static String translate(String bcp47, String english) {{
        if (english == null || english.isEmpty()) return english;
        String code = resolvePackCode(bcp47);
        if (code == null) return english;

        String trimmed = english.trim();
        String lowKey = trimmed.toLowerCase(Locale.ROOT);

        // 1. Per-app 100% full-sentence exact pack (zero mixed-language artifacts).
        Map<String, String> appExact = getAppExactIndex(code);
        if (!appExact.isEmpty()) {{
            String appHit = appExact.get(lowKey);
            if (appHit != null && !appHit.isEmpty()) {{
                return appHit;
            }}
        }}

        // 2. Shared 95-key core UI exact table.
        Map<String, String> exact = getExactIndex(code);
        String hit = exact.get(lowKey);
        if (hit != null && !hit.isEmpty()) {{
            return hit;
        }}

        // 3. Only apply composable phrase rules to short titles (<= 48 chars) to avoid half-translated sentences.
        if (trimmed.length() > 48) {{
            return english;
        }}

        // Preserve leading app prefix (e.g., "Booking ", "Facebook Lite ", "Instagram ", "Zalo ")
        // and adapt known action prefixes & platform UI glossary phrases cleanly.
        String[][] rules = getPhraseRules(code);
        String result = trimmed;
        boolean changed = false;
        String antiRecallMapped = replaceWordBoundaryIgnoreCase(result, "Anti-Recall", "Recalled message vault");
        if (!antiRecallMapped.equals(result)) {{
            result = antiRecallMapped;
        }}
        for (String[] rule : rules) {{
            String src = rule[0];
            String dst = rule[1];
            if (src.isEmpty() || dst.isEmpty()) continue;
            if (result.equalsIgnoreCase(src)) {{
                return dst;
            }}
            String replaced = replaceWordBoundaryIgnoreCase(result, src, dst);
            if (!replaced.equals(result)) {{
                result = replaced;
                changed = true;
            }}
        }}
        if (!changed) return english;
        if ("zh-tw".equals(code) || "zh-hk".equals(code) || "zh-cn".equals(code) || "ja".equals(code)) {{
            result = collapseCjkSpaces(result);
        }}
        return result;
    }}

    private static Map<String, String> getAppExactIndex(String code) {{
        Map<String, String> cached = APP_EXACT_INDEX_CACHE.get(code);
        if (cached != null) return cached;
        ensureAppPackDecoded();
        if (appPackKeys == null || decodedAppTable == null) return Collections.emptyMap();
        String[] vals = decodedAppTable.get(code);
        if (vals == null) return Collections.emptyMap();
        HashMap<String, String> map = new HashMap<>(vals.length * 2);
        for (int i = 0; i < appPackKeys.length && i < vals.length; i++) {{
            if (vals[i] != null && !vals[i].isEmpty()) {{
                map.put(appPackKeys[i].toLowerCase(Locale.ROOT), vals[i]);
            }}
        }}
        APP_EXACT_INDEX_CACHE.putIfAbsent(code, map);
        return map;
    }}

    private static void ensureAppPackDecoded() {{
        if (appPackInitAttempted) return;
        synchronized (AuroraMultiLangDictionary.class) {{
            if (appPackInitAttempted) return;
            try {{
                Class<?> cls = Class.forName("app.zaxor.aurora.AuroraAppL10nGenerated");
                String[] keys = (String[]) cls.getField("KEYS").get(null);
                String[] chunks = (String[]) cls.getField("PACKED_CHUNKS").get(null);
                if (keys != null && chunks != null && keys.length > 0) {{
                    appPackKeys = keys;
                    decodedAppTable = decodeGzipTsvChunks(chunks, LANGUAGE_COUNT * 2);
                }}
            }} catch (Throwable ignored) {{
            }} finally {{
                appPackInitAttempted = true;
            }}
        }}
    }}

    private static String collapseCjkSpaces(String s) {{
        if (s == null || s.indexOf(' ') < 0) return s;
        StringBuilder sb = new StringBuilder(s.length());
        int len = s.length();
        for (int i = 0; i < len; i++) {{
            char c = s.charAt(i);
            if (c == ' ' && sb.length() > 0 && i + 1 < len
                    && isCjkChar(sb.charAt(sb.length() - 1)) && isCjkChar(s.charAt(i + 1))) {{
                continue;
            }}
            sb.append(c);
        }}
        return sb.toString();
    }}

    private static boolean isCjkChar(char c) {{
        Character.UnicodeBlock b = Character.UnicodeBlock.of(c);
        return b == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                || b == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A
                || b == Character.UnicodeBlock.HIRAGANA
                || b == Character.UnicodeBlock.KATAKANA;
    }}

    private static Map<String, String> getExactIndex(String code) {{
        Map<String, String> cached = EXACT_INDEX_CACHE.get(code);
        if (cached != null) return cached;
        String[] vals = ensureDecoded().get(code);
        if (vals == null) return Collections.emptyMap();
        HashMap<String, String> map = new HashMap<>(vals.length * 2);
        for (int i = 0; i < CANONICAL_KEYS.length && i < vals.length; i++) {{
            if (vals[i] != null && !vals[i].isEmpty()) {{
                map.put(CANONICAL_KEYS[i].toLowerCase(Locale.ROOT), vals[i]);
            }}
        }}
        EXACT_INDEX_CACHE.putIfAbsent(code, map);
        return map;
    }}

    private static String[][] getPhraseRules(String code) {{
        String[][] cached = PHRASE_RULES_CACHE.get(code);
        if (cached != null) return cached;
        String[] vals = ensureDecoded().get(code);
        if (vals == null) return new String[0][];
        // Sort rules longest-English-first so multi-word UI phrases match before single words.
        LinkedHashMap<String, String> pairs = new LinkedHashMap<>();
        Integer[] order = new Integer[CANONICAL_KEYS.length];
        for (int i = 0; i < CANONICAL_KEYS.length; i++) order[i] = i;
        java.util.Arrays.sort(order, (a, b) -> Integer.compare(CANONICAL_KEYS[b].length(), CANONICAL_KEYS[a].length()));
        for (int idx : order) {{
            if (idx < vals.length && vals[idx] != null && !vals[idx].isEmpty()) {{
                String en = CANONICAL_KEYS[idx];
                if (!en.equalsIgnoreCase(vals[idx])) {{
                    pairs.put(en, vals[idx]);
                }}
            }}
        }}
        String[][] out = new String[pairs.size()][2];
        int p = 0;
        for (Map.Entry<String, String> e : pairs.entrySet()) {{
            out[p][0] = e.getKey();
            out[p][1] = e.getValue();
            p++;
        }}
        PHRASE_RULES_CACHE.putIfAbsent(code, out);
        return out;
    }}

    private static String replaceWordBoundaryIgnoreCase(String text, String needle, String replacement) {{
        int nLen = needle.length();
        int tLen = text.length();
        if (nLen == 0 || tLen < nLen) return text;
        String lowText = text.toLowerCase(Locale.ROOT);
        String lowNeedle = needle.toLowerCase(Locale.ROOT);
        int pos = lowText.indexOf(lowNeedle);
        if (pos < 0) return text;

        StringBuilder sb = null;
        int cursor = 0;
        while (pos >= 0) {{
            boolean leftOk = pos == 0 || !Character.isLetterOrDigit(text.charAt(pos - 1));
            int end = pos + nLen;
            boolean rightOk = end == tLen || !Character.isLetterOrDigit(text.charAt(end));
            if (leftOk && rightOk) {{
                if (sb == null) sb = new StringBuilder(tLen + 16);
                sb.append(text, cursor, pos).append(replacement);
                cursor = end;
                pos = lowText.indexOf(lowNeedle, cursor);
            }} else {{
                pos = lowText.indexOf(lowNeedle, pos + 1);
            }}
        }}
        if (sb == null) return text;
        sb.append(text, cursor, tLen);
        return sb.toString();
    }}

    private static Map<String, String[]> ensureDecoded() {{
        Map<String, String[]> cur = decodedTable;
        if (cur != null) return cur;
        synchronized (AuroraMultiLangDictionary.class) {{
            if (decodedTable != null) return decodedTable;
            decodedTable = decodeGzipTsvChunks(PACKED_CHUNKS, LANGUAGE_COUNT * 2);
            return decodedTable;
        }}
    }}

    private static Map<String, String[]> decodeGzipTsvChunks(String[] chunks, int initialCapacity) {{
        HashMap<String, String[]> map = new HashMap<>(initialCapacity);
        try {{
            StringBuilder b64 = new StringBuilder(chunks.length * 120);
            for (String c : chunks) b64.append(c);
            byte[] raw = decodeBase64(b64.toString());
            try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(raw));
                 BufferedReader br = new BufferedReader(new InputStreamReader(gis, StandardCharsets.UTF_8))) {{
                String line;
                while ((line = br.readLine()) != null) {{
                    if (line.isEmpty()) continue;
                    String[] cols = line.split("\\t", -1);
                    if (cols.length >= 2) {{
                        String code = cols[0];
                        String[] vals = new String[cols.length - 1];
                        System.arraycopy(cols, 1, vals, 0, vals.length);
                        map.put(code, vals);
                    }}
                }}
            }}
        }} catch (Throwable ignored) {{
        }}
        return Collections.unmodifiableMap(map);
    }}

    /** Pure-Java Base64 decoder (works identically on Android API 26+ and pure JVM unit tests). */
    private static byte[] decodeBase64(String s) {{
        int len = s.length();
        int pad = 0;
        if (len > 0 && s.charAt(len - 1) == '=') pad++;
        if (len > 1 && s.charAt(len - 2) == '=') pad++;
        byte[] out = new byte[(len * 3) / 4 - pad];
        int o = 0;
        for (int i = 0; i < len; i += 4) {{
            int b0 = b64Val(s.charAt(i));
            int b1 = b64Val(s.charAt(i + 1));
            int b2 = b64Val(s.charAt(i + 2));
            int b3 = b64Val(s.charAt(i + 3));
            int triple = (b0 << 18) | (b1 << 12) | (b2 << 6) | b3;
            if (o < out.length) out[o++] = (byte) ((triple >> 16) & 0xFF);
            if (o < out.length) out[o++] = (byte) ((triple >> 8) & 0xFF);
            if (o < out.length) out[o++] = (byte) (triple & 0xFF);
        }}
        return out;
    }}

    private static int b64Val(char c) {{
        if (c >= 'A' && c <= 'Z') return c - 'A';
        if (c >= 'a' && c <= 'z') return c - 'a' + 26;
        if (c >= '0' && c <= '9') return c - '0' + 52;
        if (c == '+') return 62;
        if (c == '/') return 63;
        return 0;
    }}
}}
'''

OUT_JAVA.write_text(java_code, encoding="utf-8")
print(f"Wrote {OUT_JAVA} ({len(java_code)} chars)")
