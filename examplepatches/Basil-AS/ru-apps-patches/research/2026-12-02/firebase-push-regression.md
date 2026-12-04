# Firebase: сохранение исходных настроек push

## Найденная проблема

До исправления общий `Disable analytics libraries` и отдельный `Disable Firebase
telemetry` записывали в manifest `firebase_data_collection_default_enabled=false`.
Это глобальная настройка Firebase, а не только флаг аналитики.

В официальной реализации Firebase Messaging метод `AutoInit.isEnabled()` при
отсутствии явно заданной настройки FCM использует
`FirebaseApp.isDataCollectionDefaultEnabled()`. Автоматическое получение/обновление
токена и синхронизация topics зависят от результата. Поэтому прежняя запись могла
остановить автоматическую регистрацию push в приложениях, использующих этот
fallback. Это установленный риск общего патча; он **не объявлен причиной**
наблюдаемого нативного вылета AliExpress.

Первичный источник: [FirebaseMessaging.java, официальный Firebase Android SDK](https://github.com/firebase/firebase-android-sdk/blob/main/firebase-messaging/src/main/java/com/google/firebase/messaging/FirebaseMessaging.java),
проверен 2 декабря 2026 года. [Документация автоматической инициализации FCM](https://firebase.google.com/docs/cloud-messaging/android/get-started#prevent-auto-init)
описывает отдельную настройку `firebase_messaging_auto_init_enabled`.

## Исправление

Оба патча используют один узкий helper. Изменяются только флаги Firebase Analytics,
Crashlytics, Performance и Google Analytics Ad ID/deep link collection.
`firebase_data_collection_default_enabled` и
`firebase_messaging_auto_init_enabled` сохраняются в исходном виде: отсутствующий
ключ не добавляется, значения `true`/`false` и ссылка на ресурс не подменяются.
Патч не включает FCM принудительно и не отменяет пользовательское согласие.

Регрессионные JVM-проверки охватывают все девять сочетаний исходных global/FCM
состояний (отсутствует, true, false), resource-based consent и сохранность push
service. Проверка манифеста после реального патчинга дополнительно должна
подтверждать сохранение исходных этих двух ключей.

Это исправляет вмешательство патча в настройки FCM. Доставку уведомлений,
работоспособность Google Play Services и регистрацию устройства в backend
конкретного приложения этот тест не подтверждает.
