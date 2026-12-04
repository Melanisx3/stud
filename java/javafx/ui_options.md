# Подробный разбор PrGuesserUI и PrGuesserOptions

[← К оглавлению](README.md) · исходники: [PrGuesserUI](PrGuesserUI.md), [PrGuesserOptions](PrGuesserOptions.md)

Содержание:

1. [Как устроено окно: Stage, Scene, контейнеры](#1-как-устроено-окно)
2. [Виды боксов и других контейнеров](#2-виды-контейнеров)
3. [Справочник методов set…](#3-справочник-методов-set)
4. [PrGuesserUI построчно](#4-prguesserui-построчно)
5. [PrGuesserOptions построчно](#5-prguesseroptions-построчно)
6. [Карта вызовов](#6-карта-вызовов)
7. [Исключения](#7-исключения)
8. [Окна уведомлений (Alert)](#8-окна-уведомлений-alert)
9. [Что стоит добавить](#9-что-стоит-добавить)

---

## 1. Как устроено окно

В JavaFX интерфейс — это дерево объектов:

```text
Stage (окно)
 └── Scene (содержимое окна)
      └── корневой контейнер (VBox / GridPane ...)
           ├── Label
           ├── TextField
           ├── HBox
           │    ├── Button
           │    └── Button
           └── ...
```

- **Stage** — окно операционной системы: заголовок, рамка, кнопки «свернуть» и «закрыть». У нас окно **одно**, его создаёт JavaFX и передаёт в `start()`.
- **Scene** — то, что показано внутри окна. Сцену можно подменить: `stage.setScene(...)`. Так мы переключаемся между игрой и настройками, не создавая второе окно.
- **Node** — любой элемент дерева: кнопка, метка, контейнер.
- **Контейнер** (layout) — узел, который сам расставляет вложенные узлы. Размеры и координаты вручную задавать не нужно.

---

## 2. Виды контейнеров

### VBox — вертикальный бокс

Располагает детей **столбцом** сверху вниз в порядке добавления.

```java
VBox root = new VBox(18, lblGame, lblRange, ...);
```

Первое число в конструкторе — `spacing`, расстояние между соседними детьми (в пикселях). Остальные аргументы — дети.

### HBox — горизонтальный бокс

Располагает детей **в строку** слева направо.

```java
HBox gameButtons = new HBox(15, btnNewGame, btnOptions);
```

Здесь две кнопки стоят рядом с промежутком 15.

### GridPane — сетка

Таблица со строками и столбцами. Используется в окне настроек: слева метки, справа поля, поэтому всё выравнивается по столбцам.

```java
grid.addRow(0, new Label("Левая граница"), tfLeft);
```

`addRow(номерСтроки, узлы…)` кладёт узлы в строку по порядку: первый в столбец 0, второй в столбец 1 и так далее.

### Как они сочетаются

Контейнеры вкладываются друг в друга. В главном окне корень — `VBox`, а две его «ячейки» — на самом деле `HBox` с кнопками и `HBox` с флажком и кнопкой очистки. Мы получаем столбец, где отдельные строки содержат несколько элементов.

### Другие контейнеры (в проекте не нужны)

| Контейнер | Как раскладывает |
|---|---|
| `BorderPane` | пять зон: верх, низ, лево, право, центр |
| `StackPane` | накладывает элементы друг на друга |
| `FlowPane` | как текст: в строку, при нехватке места переносит |
| `TilePane` | сетка одинаковых плиток |
| `AnchorPane` | привязка к краям окна по отступам |

Все они — наследники `Pane`. Поэтому большинство методов (`setPadding`, `setAlignment`, `getChildren`) работают похоже.

### Важные параметры контейнеров

- **`setSpacing(x)`** (или первое число в конструкторе `VBox`/`HBox`) — расстояние между детьми.
- **`setAlignment(Pos.CENTER)`** — как дети выравниваются внутри **свободного места** контейнера. `Pos` — перечисление: `CENTER`, `TOP_LEFT`, `BOTTOM_RIGHT` и т. д.
- **`setPadding(new Insets(top, right, bottom, left))`** — внутренний отступ от краёв контейнера до детей. Порядок аргументов: сверху, справа, снизу, слева — по часовой стрелке. У нас `Insets(20, 30, 20, 30)`: по 20 сверху и снизу, по 30 справа и слева.
- **`setHgap`, `setVgap`** — у `GridPane` расстояния между столбцами (horizontal) и строками (vertical).
- **`getChildren().add(...)`** или конструктор с детьми — способ добавить узлы. Порядок добавления определяет порядок на экране.

---

## 3. Справочник методов set…

Важное правило: метод вида `setX(значение)` **меняет свойство X** объекта, а `getX()` читает его. В JavaFX многие свойства «наблюдаемые» (`xProperty()`): на них можно повесить слушатель.

### Размеры и положение

| Вызов | Что делает |
|---|---|
| `tfNumber.setMaxWidth(180)` | поле не растянется шире 180. В `VBox` без этого оно могло бы занять всю ширину (пункт 5) |
| `field.setPrefWidth(220)` | желаемая ширина |
| `field.setMaxWidth(220)` | максимальная ширина |
| `lblResult.setMinHeight(40)` | метка не станет ниже 40, поэтому при смене текста окно не «прыгает» |
| `alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE)` | диалог не обрезает длинный текст: берётся высота, нужная содержимому |
| `new Scene(root, 400, 600)` | размер области внутри окна (ширина, высота) |
| `stage.setResizable(false)` | запрещает менять размер окна (пункт 4) |
| `stage.sizeToScene()` | подгоняет окно под размер текущей сцены. Нужен после `setScene`, потому что сцены разных размеров |

### Тексты и оформление

| Вызов | Что делает |
|---|---|
| `lblX.setText("...")`, `tf.setText("...")` | меняет текст |
| `lblGame.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;")` | задаёт стиль на CSS JavaFX |
| `lblResult.setStyle("-fx-text-fill: red;")` | красный цвет текста |
| `lblResult.setStyle("")` | снимает стиль (возвращает обычный) |
| `label.setWrapText(true)` | переносит длинный текст на следующую строку |
| `label.setTextAlignment(TextAlignment.CENTER)` | выравнивает строки **внутри** многострочного текста (не саму метку) |
| `tfNumber.setAlignment(Pos.CENTER)` | выравнивает текст внутри поля по центру |
| `cbLog.setTooltip(new Tooltip(...))` | подсказка при наведении мыши |

Частые CSS-свойства JavaFX: `-fx-text-fill` (цвет текста), `-fx-font-size`, `-fx-font-weight`, `-fx-highlight-fill` (цвет фона выделения), `-fx-highlight-text-fill` (цвет выделенного текста). Имена начинаются с `-fx-`.

### Поведение

| Вызов | Что делает |
|---|---|
| `btnTry.setDisable(true/false)` | отключает или включает кнопку (пункт 9) |
| `btnTry.setDefaultButton(true)` | кнопка срабатывает по **Enter**, пока окно в фокусе |
| `btnCancel.setCancelButton(true)` | кнопка срабатывает по **Esc** |
| `cbLog.setSelected(false)` | снимает флажок программно |
| `node.requestFocus()` | просит передать узлу фокус ввода |
| `tfNumber.selectAll()` | выделяет весь текст |

### События

| Вызов | Что делает |
|---|---|
| `btn.setOnAction(handler)` | задаёт действие при нажатии кнопки или переключении флажка |
| `stage.setOnCloseRequest(handler)` | действие при попытке закрыть окно крестиком |
| `field.textProperty().addListener(...)` | действие при **любом изменении** текста |

`handler` — это метод или лямбда с одним параметром события. Без значения лямбды можно писать `eh -> ...`, а можно передать ссылку на метод `this::handleTry`.

### Окно и диалоги

| Вызов | Что делает |
|---|---|
| `stage.setScene(scene)` | показывает сцену в окне |
| `stage.setTitle("...")` | заголовок окна (пункт −1) |
| `alert.setTitle(...)` | заголовок диалога |
| `alert.setHeaderText(null)` | убирает верхнюю шапку диалога, остаётся только текст |
| `alert.setContentText(...)` | основной текст диалога |
| `alert.initOwner(stage)` | диалог принадлежит главному окну: оно блокируется, а диалог появляется над ним |

---

## 4. PrGuesserUI построчно

### Константы и поля

```java
private static final String MAIN_TITLE = "Угадай число";
private static final String NUMBER_PROMPT = "Введите целое число";
```

- `static` — одна копия на весь класс. `final` — значение не меняется. Заглавные имена — принятый стиль для констант.
- Константы нужны, чтобы один и тот же текст не повторялся в разных местах.

```java
private final Stage stage;
private final Random random = new Random();
private final GameLogger logger = new GameLogger();
private final GameStats stats = new GameStats();
private final PrGuesserOptions options;
```

- `stage` — ссылка на окно. Нового окна здесь не создаётся.
- `random` — генератор случайных чисел. Он один на всё приложение.
- `logger`, `stats` — помощники для лога и статистики. Существуют всё время работы.
- `options` — окно настроек. Присваивается в конструкторе.

```java
private final Label lblGame = new Label();
...
private final Button btnTry = new Button("Попробовать!");
private final CheckBox cbLog = new CheckBox("Записывать лог");
```

Элементы интерфейса созданы как **поля**, потому что с ними работают сразу несколько методов (`startNewGame()`, `handleTry()` и другие). Если бы они были локальными переменными `makeUI()`, остальные методы не получили бы к ним доступ.

`final` здесь запрещает подменить ссылку на другой объект, а менять текст или состояние самого объекта можно.

```java
private GameSettings settings = new GameSettings(1, 100, 7);
private Game game;
private int gameCounter;
private Scene scene;
```

- `settings` — действующие настройки. Не `final`, потому что при сохранении настроек заменяется целиком.
- `game` — текущая игра. Присваивается в `startNewGame()`.
- `gameCounter` — сколько игр начато в этом запуске.
- `scene` — главная сцена, нужна, чтобы возвращаться из настроек.

### Конструктор

```java
public PrGuesserUI(Stage stage) {
    this.stage = stage;
    options = new PrGuesserOptions(this);
}
```

- `this.stage = stage` — сохраняем окно из параметра. `this.` нужно, чтобы отличить поле от параметра с тем же именем.
- `new PrGuesserOptions(this)` — окно настроек получает ссылку на главное. Через неё оно потом вызовет `applySettings()` и `cancelSettings()`.
- Компилятор может предупредить «this-escape»: мы передаём `this` до конца работы конструктора. Здесь это безопасно: `PrGuesserOptions` пока лишь запоминает ссылку.

### `makeUI()`

```java
options.makeUI();
```

Сначала строится сцена настроек. Она нужна заранее, потому что к ней переключаются по кнопке.

```java
tfNumber.setMaxWidth(180);
tfNumber.setAlignment(Pos.CENTER);
btnTry.setDefaultButton(true);
cbLog.setTooltip(new Tooltip("Файл: " + logger.file()));
```

Ширина и выравнивание поля, Enter для основной кнопки, подсказка с абсолютным путём к файлу лога.

```java
lblGame.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
for (Label label : new Label[]{lblResult, lblStats, lblHint}) {
    label.setWrapText(true);
    label.setTextAlignment(TextAlignment.CENTER);
}
lblResult.setMinHeight(40);
```

Заголовок игры крупнее и жирнее. Цикл применяет одинаковые настройки к трём меткам, где текст может быть длинным: перенос строк и центрирование.

```java
btnTry.setOnAction(this::handleTry);
btnNewGame.setOnAction(this::handleNewGame);
btnOptions.setOnAction(this::handleOpenOptions);
cbLog.setOnAction(this::handleLogToggle);
btnClearLog.setOnAction(this::handleClearLog);
stage.setOnCloseRequest(this::handleClose);
```

Каждому событию назначен метод (пункт 10). Запись `this::handleTry` — **ссылка на метод**: он сейчас не вызывается, а вызовется JavaFX, когда произойдёт событие, и получит `ActionEvent`. Для флажка `CheckBox` событие `setOnAction` срабатывает при каждом переключении.

```java
HBox gameButtons = new HBox(15, btnNewGame, btnOptions);
gameButtons.setAlignment(Pos.CENTER);
HBox logBox = new HBox(15, cbLog, btnClearLog);
logBox.setAlignment(Pos.CENTER);
```

Две горизонтальные строки с промежутком 15 пикселей и выравниванием по центру.

```java
VBox root = new VBox(18, lblGame, lblRange, lblHint, lblAttempts,
        tfNumber, btnTry, lblResult, gameButtons, logBox, lblStats);
root.setAlignment(Pos.CENTER);
root.setPadding(new Insets(20, 30, 20, 30));
```

Корень сцены. Порядок аргументов — порядок элементов сверху вниз. Обратите внимание: `gameButtons` и `logBox` — тоже узлы, поэтому лежат в списке наравне с метками.

```java
scene = new Scene(root, 400, 600);
stage.setScene(scene);
stage.setTitle(MAIN_TITLE);
startNewGame();
```

Сцена создаётся из корня и размера, затем показывается в окне и получает заголовок. В конце начинается первая игра.

### `startNewGame()`

```java
game = new Game(settings, ++gameCounter, random);
```

`++gameCounter` увеличивает счётчик **до** использования значения: первая игра получит номер 1. Это единственное место, где создаётся `Game`.

```java
logger.newGame(game);
writeLogHeader();
```

Логгер запоминает заголовок новой игры. Если запись включена, он сразу попадёт в файл.

```java
lblGame.setText("Игра №" + game.number());
lblRange.setText("Загадано число от " + settings.leftBound() + " до " + settings.rightBound());
lblHint.setText("При удачной стратегии хватит попыток: " + settings.optimalAttempts());
lblResult.setText("Сделайте первую попытку");
lblResult.setStyle("");
lblStats.setText(stats.summary());
updateAttemptsLabel();
btnTry.setDisable(false);
tfNumber.setText(NUMBER_PROMPT);
focusNumberField();
```

Обновление всех надписей под новую игру. `setStyle("")` убирает красный цвет от прошлой ошибки. Кнопка включается снова (она могла быть отключена после конца игры). В поле возвращается подсказка, которая тут же выделяется и получает фокус: первый введённый символ её заменит (пункт 6).

### `restartGame(String reason)`

```java
String report = "";
if (game.isActive()) {
    game.interrupt();
    stats.register(game);
    log(game.resultText());
    report = game.resultText() + "\n\n";
}
startNewGame();
showInfo("Новая игра", report + reason + "\nНачалась игра №" + game.number()
        + ": " + settings.description() + ".");
focusNumberField();
```

Метод вызывается и при «Новая игра», и при сохранении настроек, поэтому код общий (пункт 10).

1. Если игра ещё идёт, она прерывается, учитывается в статистике, её итог пишется в лог и добавляется в сообщение (пункт 11).
2. Начинается новая игра.
3. Показывается **одно** окно: итог прерванной (если был), причина (`reason`) и описание новой.
4. После закрытия окна фокус возвращается в поле.

`reason` — параметр, который различает «Вы выбрали новую игру.» и «Настройки сохранены.».

### `handleTry(ActionEvent event)`

```java
if (!game.isActive()) { return; }
```

Защита: если игра закончена, ничего не делаем. Кнопка и так отключена, но Enter и программные вызовы нужно подстраховать.

```java
String input = tfNumber.getText();
int value;
try {
    value = Integer.parseInt(input.trim());
} catch (NumberFormatException e) {
    rejectInput(input, "Ошибка: введите целое число");
    return;
}
```

- `getText()` берёт то, что ввёл пользователь.
- `trim()` убирает пробелы по краям.
- `Integer.parseInt` превращает строку в число. Если это невозможно (буквы, дробь, пустая строка, слишком большое число), выбрасывается `NumberFormatException`, и мы переходим в `catch`.
- `return` выходит из метода. Счётчик попыток **не менялся** (пункт 12).

```java
if (!game.isInRange(value)) {
    rejectInput(input, "Ошибка: число должно быть от " + ... + " до " + ...);
    return;
}
```

Число корректное, но вне диапазона: тоже отклоняется без траты попытки.

```java
Game.Verdict verdict = game.makeAttempt(value);
lblResult.setStyle("");
lblResult.setText(verdict.text());
updateAttemptsLabel();
log("Ввод: \"" + input + "\"; вердикт: " + verdict.text()
        + "; осталось попыток: " + game.remainingText());
```

Корректная попытка: `Game` её засчитывает и возвращает подсказку. Интерфейс показывает её обычным цветом, обновляет остаток и пишет в лог строку формата из пункта 13. Каждое `\"` — это кавычка внутри строки.

```java
if (!game.isActive()) {
    finishGame();
}
focusNumberField();
```

Если после попытки игра закончилась (победа или лимит исчерпан), вызывается `finishGame()`. В любом случае фокус возвращается в поле (пункт 6).

### `rejectInput(String input, String error)`

```java
lblResult.setStyle("-fx-text-fill: red;");
lblResult.setText(error);
log("Ввод: ...; вердикт: " + error + "; осталось попыток: " + game.remainingText());
focusNumberField();
```

Красное сообщение в метке, запись в лог и возврат фокуса. Остаток попыток в логе остаётся прежним.

### `finishGame()`

```java
btnTry.setDisable(true);
stats.register(game);
lblStats.setText(stats.summary());
lblResult.setText(game.resultText());
log(game.resultText());
showInfo("Результат игры", game.resultText());
```

Кнопка отключается (пункт 9). Игра попадает в статистику. Итог показывается в метке, записывается в лог и выводится в окне (пункт 11).

### Обработчики кнопок

```java
private void handleNewGame(ActionEvent event) {
    log("Пользователь нажал кнопку \"Новая игра\"");
    restartGame("Вы выбрали новую игру.");
}
```

Сначала запись о действии пользователя, потом общая логика.

```java
private void handleOpenOptions(ActionEvent event) {
    log("Пользователь открыл настройки");
    btnTry.setDefaultButton(false);
    options.show(stage, settings);
}
```

Запись в лог и переход в настройки. `show()` получает текущие настройки, чтобы заполнить поля. `setDefaultButton(false)` — страховка, чтобы Enter не вызывал «Попробовать!» в момент перехода. Сцены разные, и на практике кнопка и так неактивна.

```java
void applySettings(GameSettings newSettings) {
    log("Пользователь сохранил настройки: " + newSettings.description());
    settings = newSettings;
    showMainScene();
    restartGame("Настройки сохранены.");
}
```

Метод **вызывается окном настроек** после успешной проверки (пункт 8). Он не `private`: нужен доступ из соседнего класса пакета. Порядок: запись, замена настроек, возврат главной сцены, перезапуск игры.

```java
void cancelSettings() {
    log("Пользователь закрыл настройки без изменений");
    showMainScene();
    focusNumberField();
}
```

Вызывается кнопкой «Отмена». Игра продолжается, настройки не менялись (пункт 0).

```java
private void showMainScene() {
    stage.setScene(scene);
    stage.setTitle(MAIN_TITLE);
    stage.sizeToScene();
    btnTry.setDefaultButton(true);
}
```

Возвращает главную сцену, заголовок и размер окна, а также Enter для «Попробовать!».

### Обработчики лога

```java
private void handleLogToggle(ActionEvent event) {
    if (cbLog.isSelected()) {
        logger.setEnabled(true);
        log("Пользователь включил запись лога; осталось попыток: " + game.remainingText());
    } else {
        log("Пользователь отключил запись лога");
        logger.setEnabled(false);
    }
    focusNumberField();
}
```

**Порядок строк важен.** При включении сначала включаем логгер, иначе сообщение о включении не записалось бы. При выключении сначала пишем сообщение, потом отключаем (пункт 14).

```java
private void handleClearLog(ActionEvent event) {
    try {
        logger.clear();
        showInfo("Лог-файл", "Лог-файл очищен.");
    } catch (IOException e) {
        showError("Не удалось очистить лог-файл:\n" + e.getMessage());
    }
    focusNumberField();
}
```

`clear()` может бросить `IOException` (например, нет прав на запись), поэтому вызов в `try`. Само нажатие в лог не пишется, иначе после очистки файл не был бы пустым.

```java
private void handleClose(WindowEvent event) {
    log("Пользователь закрыл приложение");
}
```

Запись при закрытии окна крестиком. Окно после этого закрывается, потому что мы не вызываем `event.consume()`.

### Работа с логом

```java
private void writeLogHeader() {
    try { logger.writeHeader(); }
    catch (IOException e) { disableLogAfterError(e); }
}

private void log(String message) {
    try { logger.write(message); }
    catch (IOException e) { disableLogAfterError(e); }
}
```

Две «обёртки»: любая ошибка записи перехватывается в одном месте, а остальной код просто вызывает `log(...)`.

```java
private void disableLogAfterError(IOException e) {
    logger.setEnabled(false);
    cbLog.setSelected(false);
    showError("Ошибка записи в лог-файл, запись отключена:\n" + e.getMessage());
}
```

Логирование выключается, флажок снимается, пользователь видит причину. Иначе окно ошибки выскакивало бы после каждого действия.

### Вспомогательные методы

```java
private void updateAttemptsLabel() {
    lblAttempts.setText(settings.isUnlimited()
            ? "Количество попыток не ограничено"
            : "Осталось попыток: " + game.remainingText());
}
```

Тернарный оператор `условие ? значение1 : значение2` выбирает один из двух текстов (пункт 3).

```java
void focusNumberField() {
    tfNumber.requestFocus();
    tfNumber.selectAll();
}
```

Фокус и выделение. Если вызвать `requestFocus()` до показа окна, он может не сработать, поэтому `PrGuesser.start()` вызывает метод ещё раз после `show()`.

```java
private void showAlert(Alert.AlertType type, String title, String message) {
    Alert alert = new Alert(type);
    if (stage.isShowing()) { alert.initOwner(stage); }
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
    alert.showAndWait();
}
```

Универсальный диалог. `stage.isShowing()` защищает от попытки привязать диалог к ещё не показанному окну. `showAndWait()` показывает диалог и **ждёт**, пока пользователь его закроет; выполнение метода дальше не идёт, зато окно диалога остаётся живым.

`showInfo` и `showError` — короткие обёртки с заранее выбранным типом.

---

## 5. PrGuesserOptions построчно

### Поля и конструктор

```java
private static final String NOT_INTEGER = "Введите целое число";

private final PrGuesserUI ui;
private final TextField tfLeft = new TextField();
private final TextField tfRight = new TextField();
private final TextField tfAttempts = new TextField();
private final Button btnSave = new Button("Сохранить настройки");
private final Button btnCancel = new Button("Отмена");
private Scene scene;
```

Ссылка `ui` — путь назад в главное окно. Три поля ввода и две кнопки созданы полями, потому что к ним обращаются разные методы. `scene` собирается в `makeUI()`.

```java
public PrGuesserOptions(PrGuesserUI ui) { this.ui = ui; }
```

Запоминает, кому передавать результат.

### `makeUI()`

```java
GridPane grid = new GridPane();
grid.setHgap(15);
grid.setVgap(20);
grid.setAlignment(Pos.CENTER);
grid.addRow(0, new Label("Левая граница"), tfLeft);
grid.addRow(1, new Label("Правая граница"), tfRight);
grid.addRow(2, new Label("Количество попыток"), tfAttempts);
```

Сетка 3 строки × 2 столбца: слева метка, справа поле. 15 — промежуток между столбцами, 20 — между строками. `Pos.CENTER` — сетка расположена по центру доступной области. Метки создаются на месте, потому что позже мы к ним не обращаемся.

```java
for (TextField field : new TextField[]{tfLeft, tfRight, tfAttempts}) {
    field.setPrefWidth(220);
    field.setMaxWidth(220);
    field.textProperty().addListener((obs, oldText, newText) -> field.setStyle(""));
}
```

Цикл применяет одну настройку к трём полям (пункт 5).

Слушатель — лямбда с тремя параметрами: наблюдаемое свойство, старый и новый текст. Она вызывается **каждый раз, когда текст в поле меняется**, и снимает красный стиль. Поэтому красный цвет исчезает, как только пользователь начинает исправлять.

```java
btnSave.setDefaultButton(true);
btnCancel.setCancelButton(true);
btnSave.setOnAction(this::handleSave);
btnCancel.setOnAction(eh -> ui.cancelSettings());
```

Enter — сохранить, Esc — отмена. «Отмена» состоит из одного оператора, поэтому достаточно лямбды (по условию пункта 10 выносить нужно только обработчики из нескольких операторов). `eh` — просто имя параметра события, которое мы не используем.

```java
HBox buttons = new HBox(15, btnSave, btnCancel);
buttons.setAlignment(Pos.CENTER);

VBox root = new VBox(25, grid,
        new Label("0 или отрицательное число попыток: без ограничения"), buttons);
root.setAlignment(Pos.CENTER);

scene = new Scene(root, 500, 400);
```

Кнопки стоят в ряд. Корень — столбец из сетки, пояснения и ряда кнопок. Размер сцены 500×400 (пункт 4).

### `show(Stage stage, GameSettings current)`

```java
tfLeft.setText(String.valueOf(current.leftBound()));
tfRight.setText(String.valueOf(current.rightBound()));
tfAttempts.setText(String.valueOf(current.maxAttempts()));
stage.setScene(scene);
stage.setTitle("Настройки игры");
stage.sizeToScene();
focus(tfLeft);
```

- Поля заполняются **действующими** значениями. Поэтому после «Отмены» ни введённый мусор, ни красные сообщения не сохраняются.
- `String.valueOf(int)` превращает число в строку.
- Сцена и заголовок меняются, размер подгоняется, фокус и выделение — на левой границе (пункт 7).

### `handleSave(ActionEvent event)`

```java
Integer left = parse(tfLeft);
Integer right = parse(tfRight);
Integer attempts = parse(tfAttempts);
```

Разбираются **все три** поля сразу, чтобы одновременно подсветить все ошибки. `Integer` (объект), а не `int` (число): так можно использовать `null` как признак ошибки.

```java
if (left != null && right != null && right <= left) {
    showFieldError(tfRight, "Число, не меньшее " + (left + 1L));
    right = null;
}
```

Проверка порядка границ делается только если обе — числа. `left + 1L` — сложение в типе `long`, поэтому нет переполнения при `Integer.MAX_VALUE`. `right = null` помечает правую границу как ошибочную для выбора фокуса.

```java
if (left == null) {
    focus(tfLeft);
} else if (right == null) {
    focus(tfRight);
} else if (attempts == null) {
    focus(tfAttempts);
} else {
    ui.applySettings(new GameSettings(left, right, attempts));
}
```

Цепочка выбирает **первое** ошибочное поле в порядке из задания: левая граница, правая, попытки. Если ошибок нет, создаётся объект настроек и передаётся главному окну. Автоматическое преобразование `Integer` → `int` (распаковка) безопасно, потому что на этой ветке значения не `null`.

### `parse(TextField field)`

```java
try {
    return Integer.valueOf(field.getText().trim());
} catch (NumberFormatException e) {
    showFieldError(field, NOT_INTEGER);
    return null;
}
```

Читает число. Если не получилось, пишет красное «Введите целое число» **прямо в поле** (как требует задание) и возвращает `null`. Ноль и отрицательные значения считаются допустимыми.

### `showFieldError(TextField field, String message)`

```java
field.setText(message);
field.setStyle("-fx-text-fill: red; -fx-highlight-fill: #ffe0e0; -fx-highlight-text-fill: red;");
```

Заменяет введённое сообщением и красит его. Порядок важен: сначала `setText`, потом `setStyle`, ведь смена текста запускает слушатель и сбросила бы стиль. Свойства `highlight` нужны, чтобы красный цвет сохранялся, когда сообщение выделено (при фокусе).

### `focus(TextField field)`

```java
field.requestFocus();
field.selectAll();
```

Ставит фокус и выделяет содержимое: пользователь сразу печатает новое значение поверх сообщения.

---

## 6. Карта вызовов

### Кто кого вызывает при запуске

```text
main → launch → PrGuesser.start(stage)
    ├─ new PrGuesserUI(stage)          // внутри: new PrGuesserOptions(this)
    ├─ ui.makeUI()
    │    ├─ options.makeUI()           // сцена настроек
    │    └─ startNewGame()             // первая игра
    ├─ stage.setResizable(false), show()
    └─ ui.focusNumberField()
```

### Кто что вызывает по событию

| Событие | Обработчик | Вызывает дальше |
|---|---|---|
| «Попробовать!» / Enter | `handleTry` | `rejectInput` **или** `game.makeAttempt` → `updateAttemptsLabel`, `log`, `finishGame` |
| конец игры | `finishGame` | `stats.register`, `log`, `showInfo` |
| «Новая игра» | `handleNewGame` | `log`, `restartGame` → `startNewGame`, `showInfo` |
| «Настройки» | `handleOpenOptions` | `log`, `options.show` |
| «Сохранить настройки» | `Options.handleSave` | `parse`, `showFieldError`, `focus` **или** `ui.applySettings` → `restartGame` |
| «Отмена» | лямбда | `ui.cancelSettings` → `showMainScene` |
| флажок «Записывать лог» | `handleLogToggle` | `logger.setEnabled`, `log` |
| «Очистить лог» | `handleClearLog` | `logger.clear`, `showInfo` / `showError` |
| закрытие окна | `handleClose` | `log` |

### Где вызывается `startNewGame()`

Только в двух местах: из `makeUI()` (первая игра) и из `restartGame()` (все последующие). Больше нигде новую игру не создаём, так что дублирования нет.

---

## 7. Исключения

**Исключение** — объект-сообщение об ошибке. Когда метод не может продолжить, он «бросает» его (`throw`), а выполнение прыгает к ближайшему `catch`, который умеет такие ловить.

```java
try {
    // код, который может бросить исключение
} catch (ТипИсключения e) {
    // что делать, если бросили; e.getMessage() — текст причины
}
```

Если подходящего `catch` нет, исключение «всплывает» вверх, пока не дойдёт до JavaFX. Там оно печатается в консоль, но приложение не всегда закрывается: нажатие просто не сработает. Для пользователя это выглядит как «зависшая кнопка», поэтому важное нужно ловить.

### Проверяемые и непроверяемые

- **Проверяемые** (`IOException`): компилятор **требует** их обработать либо объявить `throws`. В `GameLogger` методы объявлены `throws IOException`, поэтому `PrGuesserUI` обязан их ловить.
- **Непроверяемые** (`NumberFormatException`, `IllegalArgumentException`, `IllegalStateException`): наследуются от `RuntimeException`, компилятор их обработки не требует.

### Что ловим

| Где | Исключение | Когда бросается | Реакция |
|---|---|---|---|
| `PrGuesserUI.handleTry` | `NumberFormatException` | в поле не целое число (буквы, дробь, пусто, больше `int`) | красное сообщение, попытка не расходуется |
| `PrGuesserOptions.parse` | `NumberFormatException` | то же в настройках | «Введите целое число» в поле, фокус |
| `PrGuesserUI.log`, `writeLogHeader` | `IOException` | нет прав, диск полон, на месте файла папка, файл занят | лог отключается, флажок снимается, окно ошибки |
| `PrGuesserUI.handleClearLog` | `IOException` | то же при очистке | окно ошибки |

### Что намеренно не ловим

| Исключение | Где бросается | Почему не ловим |
|---|---|---|
| `IllegalArgumentException` | `GameSettings` (правая граница не больше левой); `Game.makeAttempt` (число вне диапазона) | это **ошибка программиста**: интерфейс проверяет значения раньше. Если оно всё же появилось, значит, в коде баг, который лучше увидеть |
| `IllegalStateException` | `Game.makeAttempt` на завершённой игре | `handleTry` сначала проверяет `game.isActive()` |

Преимущество такого разделения: ошибки **пользователя** обрабатываются мягко (сообщение, продолжение работы), а ошибки **кода** не прячутся.

### Что `parseInt` принимает и отклоняет

- Принимает: `42`, `-7`, `+5`, `007` (даёт 7).
- Отклоняет: пустую строку, `4.5`, `1 000`, `abc`, `2147483648` (больше `int`).
- Пробелы по краям убирает `trim()`, поэтому `" 42 "` проходит.

---

## 8. Окна уведомлений (Alert)

`Alert` — стандартное модальное окно. **Модальное** — пока оно открыто, работать с главным окном нельзя. Типы:

| Тип | Значок | Типичное использование |
|---|---|---|
| `INFORMATION` | i | сообщить результат |
| `WARNING` | ! | предупредить |
| `ERROR` | крест | сообщить об ошибке |
| `CONFIRMATION` | ? | спросить «Вы уверены?», кнопки OK и Cancel |
| `NONE` | нет | без значка, кнопки добавляются вручную |

`showAndWait()` возвращает `Optional<ButtonType>` — какую кнопку нажал пользователь. Сейчас мы этот результат не используем, потому что у информационных окон кнопка только одна.

### Какие окна уже есть

| № | Тип | Заголовок | Когда показывается |
|---|---|---|---|
| 1 | INFORMATION | «Новая игра» | «Новая игра» или сохранение настроек: итог прерванной игры (если была), причина и описание новой |
| 2 | INFORMATION | «Результат игры» | победа или исчерпание попыток |
| 3 | INFORMATION | «Лог-файл» | лог очищен |
| 4 | ERROR | «Ошибка» | не удалось очистить лог |
| 5 | ERROR | «Ошибка» | не удалось записать лог (запись отключена) |

### Что показываем не окном, а надписью

| Ситуация | Где |
|---|---|
| не число или число вне диапазона в игре | красная метка `lblResult` |
| ошибки в настройках | красный текст в самих полях |
| подсказка «больше / меньше» | метка `lblResult` |
| остаток попыток | метка `lblAttempts` |
| статистика | метка `lblStats` |

Это сознательное решение: частые мелкие ошибки не должны каждый раз блокировать окно диалогом.

### Все ли требования задания закрыты

Да:

| Пункт | Требует сообщение | Чем выполнено |
|---|---|---|
| 2 | об ошибках в настройках | надпись в поле |
| 8 | информировать о новой игре | окно №1 |
| 11 | результат игры, в том числе прерванной | окна №1 и №2 |
| 12 | ошибка ввода числа | красная метка |

---

## 9. Что стоит добавить

Это необязательные улучшения. В проект они **не добавлены**.

### 1. Подтверждение, если игра прервётся (рекомендую)

Сейчас «Новая игра» прерывает идущую игру сразу. Одно случайное нажатие стоит пользователю прогресса.

```java
private boolean confirm(String title, String message) {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message,
            ButtonType.YES, ButtonType.NO);
    alert.initOwner(stage);
    alert.setTitle(title);
    alert.setHeaderText(null);
    return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
}
```

(нужен импорт `javafx.scene.control.ButtonType`). Использование:

```java
private void handleNewGame(ActionEvent event) {
    if (game.attemptsMade() > 0 && game.isActive()
            && !confirm("Новая игра", "Прервать текущую игру?")) {
        focusNumberField();
        return;
    }
    log("Пользователь нажал кнопку \"Новая игра\"");
    restartGame("Вы выбрали новую игру.");
}
```

Условие `attemptsMade() > 0` не тревожит пользователя, если он ещё ничего не пробовал. Для сохранения настроек такую проверку лучше поставить в начало `PrGuesserOptions.handleSave()` (после успешной проверки полей), чтобы при отказе пользователь остался в окне настроек.

### 2. Подтверждение очистки лога

Очистка необратима. Тот же метод `confirm("Лог-файл", "Удалить все записи?")` перед `logger.clear()`.

### 3. Предупреждение о малом числе попыток

Если лимит меньше `settings.optimalAttempts()`, выиграть гарантированно нельзя. Можно показать `WARNING`: «При таком лимите игру можно проиграть даже при идеальной стратегии. Продолжить?» Для этого `GameSettings` уже умеет считать нужное число.

### 4. Подтверждение закрытия окна во время игры

В `handleClose` вызвать `confirm(...)`, а при отказе — `event.consume()`: это отменит закрытие.

### 5. Мелкие дополнения

- Показывать путь к лог-файлу в сообщении при включении записи (сейчас он только в подсказке).
- Сообщение, если пользователь пытается сохранить те же настройки: «Настройки не изменились». Сейчас всё равно начнётся новая игра, как мы и договаривались.
- Сохранять статистику и настройки в файл, чтобы они пережили перезапуск.

Какие из пунктов нужны, зависит от требований преподавателя: пункты задания выполнены и без этих улучшений.
