# Подключение Firebase (Auth и Cloud Firestore)

Приложение собирается и запускается сразу из коробки (если `app/google-services.json` ещё не добавлен, используется локальный демо-режим с тестовыми сборами). Чтобы переключиться на реальную облачную базу Firebase:

1. Откройте [Firebase Console](https://console.firebase.google.com/) и создайте новый проект (например, `dobroe-delo`).
2. Добавьте Android-приложение с пакетом `com.dobroedelo.charity`.
3. Скачайте файл `google-services.json` и положите его в папку `app/google-services.json` (файл добавлен в `.gitignore`, чтобы ключи не попадали в Git).
4. В разделе **Authentication → Sign-in method** включите провайдер **Email/Password**.
5. В разделе **Firestore Database** создайте базу данных (в тестовом режиме или с правилами ниже).
6. Сделайте **Sync Project with Gradle Files** в Android Studio и запустите приложение — плагин `com.google.gms.google-services` подключится автоматически, а при первом запуске коллекции `funds` и `campaigns` заполнятся стартовыми данными.

## Структура коллекций Firestore

- `funds/{fundId}` — проверенные фонды (`name`, `description`, `inn`, `city`, `verified`, `reportSummary`, `totalRaised`).
- `campaigns/{campaignId}` — сборы (`fundId`, `fundName`, `title`, `shortDescription`, `fullDescription`, `category`, `targetAmount`, `collectedAmount`, `donorsCount`, `daysLeft`, `urgent`, `bannerKey`).
- `donations/{donationId}` — переводы (`campaignId`, `campaignTitle`, `fundName`, `userId`, `donorName`, `amount`, `recurring`, `anonymous`, `paymentMethod`, `comment`, `createdAt`).
- `users/{uid}` — профиль донора (`name`, `email`, `favoriteCampaignIds`).

## Пример правил безопасности Firestore

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /funds/{id} {
      allow read: if true;
      allow create: if request.auth != null;
    }
    match /campaigns/{id} {
      allow read: if true;
      allow create, update: if request.auth != null;
    }
    match /donations/{id} {
      allow read: if true;
      allow create: if request.auth != null && request.resource.data.amount > 0;
    }
    match /users/{uid} {
      allow read, write: if request.auth != null && request.auth.uid == uid;
    }
  }
}
```
