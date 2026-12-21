# 📅 TaskCalendar

Учебный Android-проект: приложение-планировщик задач с календарём, локальной базой данных и напоминаниями.

**Пакет:** `ru.tksu.taskcalendar`  
**Минимальный SDK:** API 24  
**Архитектура:** MVVM (UI → ViewModel → Repository → Room)  
**Язык:** Kotlin + XML-разметка

---

## 📱 О проекте

TaskCalendar позволяет:
- выбирать день в календарной сетке месяца и видеть задачи именно на этот день;
- создавать, редактировать и удалять задачи;
- отмечать задачи выполненными чекбоксом;
- получать локальные напоминания в заданное время;
- хранить все данные локально в SQLite через Room.

---

## 🛠 Используемые технологии

- Android Studio, Gradle (Kotlin DSL)
- Kotlin, Coroutines (`viewModelScope`, `lifecycleScope`)
- XML-разметка, Material Components
- RecyclerView, CardView, GridLayoutManager
- Room 2.8.4 + KSP
- Lifecycle ViewModel, LiveData, `switchMap`
- AlarmManager, NotificationChannel, BroadcastReceiver
- Git / GitHub

---

## 🧭 Кратко по этапам

| Этап | Что реализовано |
|---|---|
| **1. Инициализация** | Проект, пакет `ru.tksu.taskcalendar`, структура, жизненный цикл Activity, логирование |
| **2. Список задач** | RecyclerView, CardView, ViewHolder, FAB, Intent-переходы |
| **3. Room** | `@Entity Task`, `TaskDao`, `AppDatabase`, `suspend`-запросы, сид и проверка в Logcat |
| **4. MVVM** | `TaskRepository`, `TaskViewModel`, `LiveData`, автообновление, переживание поворота |
| **5. Форма CRUD** | `AddEditTaskActivity`, `TextInputLayout`, `DatePickerDialog`, `TimePickerDialog`, валидация, свайп-удаление |
| **6. Календарь** | Свой календарь на `GridLayoutManager(7)`, точки дней с задачами, список выбранного дня, FAB с датой |
| **7. Напоминания** | `AlarmManager`, `NotificationChannel`, `TaskReminderReceiver`, `POST_NOTIFICATIONS` |
| **8. Финал** | Чекбокс «выполнено», заглушка пустого дня, `BootReceiver`, граничные случаи, README |

---

## 📂 Структура проекта (основное)
```text
app/src/main/
├── java/ru/tksu/taskcalendar/
│   ├── MainActivity.kt
│   ├── AddEditTaskActivity.kt
│   ├── Task.kt
│   ├── TaskDao.kt
│   ├── AppDatabase.kt
│   ├── TaskRepository.kt
│   ├── TaskViewModel.kt
│   ├── TaskAdapter.kt
│   ├── CalendarAdapter.kt
│   ├── CalendarDay.kt
│   ├── DateUtils.kt
│   ├── NotificationHelper.kt
│   ├── TaskReminderReceiver.kt
│   ├── ReminderScheduler.kt
│   ├── TaskCalendarApp.kt
│   └── BootReceiver.kt
├── res/
│   ├── layout/
│   ├── drawable/
│   ├── values/
│   └── mipmap/
└── AndroidManifest.xml
```
---

## 🏗 Архитектура

<img width="751" height="967" alt="Архитектура мобилки drawio" src="https://github.com/user-attachments/assets/e45f81ee-fbbd-4dad-af4b-53ce2da33ad8" />


```text
UI (MainActivity, AddEditTaskActivity, Adapter)
        ↓ observe LiveData / by viewModels()
TaskViewModel (tasks, selectedDate, viewModelScope)
        ↓
TaskRepository (единая точка доступа)
        ↓
TaskDao (@Dao) → AppDatabase (Room) → SQLite (task_calendar.db)
```
---

## ✅ Что реализовано

☑ Календарная сетка месяца с переключением месяцев и точками на днях с задачами.

☑ Список задач выбранного дня через RecyclerView.

☑ Создание задачи с выбором даты и времени.

☑ Редактирование существующей задачи через ту же форму.

☑ Валидация: задача без названия не сохраняется.

☑ Чекбокс «выполнено» в карточке и в форме.

☑ Удаление свайпом с подтверждением.

☑ Локальное хранение в Room.

☑ Напоминания через AlarmManager + BroadcastReceiver.

☑ Запрос разрешения POST_NOTIFICATIONS на Android 13+.

☑ Восстановление напоминаний после перезагрузки устройства.

☑ Заглушка «На этот день задач нет».

---

