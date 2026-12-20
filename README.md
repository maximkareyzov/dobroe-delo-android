# Доброе Дело

Мобильное приложение для благотворительности под Android.
Стек: **Java 17, XML Layouts (Material 3), Firebase Authentication и Cloud Firestore**.

План разработки: [docs/plan.md](docs/plan.md).
Подключение Firebase Console: [docs/firebase-setup.md](docs/firebase-setup.md).

## Реализованные этапы

- **Этап 1:** каркас проекта под Android Studio, цветовая схема Material 3 (светлая и тёмная темы), нижняя навигация на 4 вкладки («Главная», «Фонды», «Избранное», «Профиль»).
- **Этап 2:** модели данных (`Fund`, `Campaign`, `Donation`, `UserProfile`), слой работы с Firebase Auth и Cloud Firestore (с автозаполнением стартовых сборов и локальным режимом без `google-services.json`).
- **Этап 3:** главный экран — лента сборов с прогресс-барами, бейджем «Срочно», поиском и фильтрацией по категориям.
- **Этап 4:** карточка сбора с подробным описанием, документами/отчётностью фонда и последними переводами; каталог проверенных фондов и экран фонда.
- **Этап 5:** шторка пожертвования (`BottomSheetDialogFragment`) с выбором разовой/ежемесячной помощи, пресетами 100/300/500/1 000 ₽ и произвольной суммой, анонимностью, способом оплаты (СБП/карта), транзакционным обновлением сбора и диалогом благодарности с чеком.
- **Этап 6:** экран входа и регистрации (Firebase Auth), вкладка «Избранное», профиль донора со статистикой («Всего пожертвовано», «Добрых дел»), историей переводов и переключателем тёмной темы.
- **Этап 7:** unit-тесты логики расчётов, форматирования и фильтрации (`CampaignAndFormatTest`, `CharityLogicTest`), документация.
- **Этап 8:** векторные иллюстрации для всех карточек сборов и детального экрана (работают полностью офлайн без сети).
- **Этап 9:** доработка прогресс-баров Material 3 (`trackStopIndicatorSize="0dp"`) и цветов тёмной темы (`values-night/colors.xml`).
- **Этап 10:** сохранение локальных пожертвований в `SharedPreferences` (JSON), чтобы донаты и обновлённые суммы не сбрасывались при перезапуске приложения.
- **Этап 11:** кнопка «Поделиться чеком» (`Intent.ACTION_SEND`) в диалоге благодарности.

## Запуск в Android Studio

1. Склонируйте репозиторий и откройте папку проекта в **Android Studio**.
2. Дождитесь синхронизации Gradle (`Sync Project with Gradle Files`).
3. Приложение запустится сразу на эмуляторе или устройстве (в локальном демо-режиме).
4. Чтобы подключить свою базу **Firebase Auth + Cloud Firestore**, выполните шаги из [docs/firebase-setup.md](docs/firebase-setup.md) и положите `google-services.json` в папку `app/`.

## Структура проекта

- `app/src/main/java/com/dobroedelo/charity/model/` — модели сущностей (`Campaign`, `Fund`, `Donation`, `UserProfile`).
- `app/src/main/java/com/dobroedelo/charity/data/` — `FirebaseHelper`, `AuthRepository`, `CharityRepository`, `SeedData`, `ThemePrefs`.
- `app/src/main/java/com/dobroedelo/charity/ui/home/` — главный экран со списком сборов, поиском и категориями.
- `app/src/main/java/com/dobroedelo/charity/ui/detail/` — карточка сбора и список последних пожертвований.
- `app/src/main/java/com/dobroedelo/charity/ui/funds/` — каталог проверенных фондов и экран фонда.
- `app/src/main/java/com/dobroedelo/charity/ui/donation/` — шторка пожертвования и диалог с чеком.
- `app/src/main/java/com/dobroedelo/charity/ui/favorites/` — вкладка «Избранное».
- `app/src/main/java/com/dobroedelo/charity/ui/profile/` и `ui/auth/` — профиль донора, история переводов и авторизация.
- `app/src/main/java/com/dobroedelo/charity/util/` — `FormatUtils` (форматирование сумм, дат и склонений).
- `app/src/test/java/com/dobroedelo/charity/` — модульные тесты JUnit.
