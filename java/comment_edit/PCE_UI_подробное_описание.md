# PCE_UI.java — подробное описание редактора комментариев

## 1. Назначение класса

`PCE_UI` отвечает практически за всю работу приложения:

- создаёт графический интерфейс JavaFX;
- формирует меню и его пункты;
- открывает фотографии;
- ищет связанные с фотографией файлы комментария и настроек;
- отображает и редактирует комментарий;
- изменяет шрифт и цвета;
- сохраняет комментарий и настройки;
- показывает содержимое файла `.options`;
- разрешает или запрещает ручное редактирование настроек.

`PhotoCommentsEditor` только запускает JavaFX-приложение и передаёт управление классу `PCE_UI`.

---

## 2. Общая схема интерфейса

Основной контейнер — `BorderPane` (`bp`). Он разделяет окно на пять областей:

```text
+------------------------------------------------------+
|                       MenuBar                        |
| Файл                 Настройки              Выход    |
+------------------------------------------------------+
|                                                      |
|                    ImageView                         |
|                  (фотография)                        |
|                                                      |
+------------------------------------------------------+
|                    TextArea                          |
|               (текст комментария)                    |
+------------------------------------------------------+
|              TextArea — настройки                    |
|              (появляется по запросу)                 |
+------------------------------------------------------+
```

В коде нижняя область устроена немного иначе: `VBox` (`vbBottom`) содержит одно или два текстовых поля. Первое — комментарий, второе — настройки. Второе поле изначально скрыто, потому что не добавлено в `VBox`.

### Основные визуальные элементы

| Переменная | Тип | Назначение |
|---|---|---|
| `bp` | `BorderPane` | Главный контейнер окна |
| `sc` | `Scene` | Сцена JavaFX, устанавливаемая в окно |
| `mainMenu` | `MenuBar` | Верхняя строка меню |
| `ivPhoto` | `ImageView` | Отображение фотографии |
| `taComment` | `TextArea` | Редактирование комментария |
| `taOptions` | `TextArea` | Отображение файла настроек |
| `vbBottom` | `VBox` | Вертикальный контейнер нижних текстовых полей |
| `stg` | `Stage` | Главное окно приложения |

---

## 3. Конструктор `PCE_UI(Stage st)`

```java
PCE_UI(Stage st) {
    stg = st;
    bp = new BorderPane();
    sc = new Scene(bp, 1000, 800);
    stg.setScene(sc);
}
```

Конструктор подготавливает основу окна.

1. Получает объект `Stage` — главное окно JavaFX.
2. Сохраняет его в `stg`, чтобы в дальнейшем использовать, например, при открытии диалогов.
3. Создаёт `BorderPane` — контейнер, в который будут помещаться элементы.
4. Создаёт `Scene` размером 1000 × 800.
5. Устанавливает сцену в главное окно.

Здесь ещё не создаются меню, фотография и текстовые поля. Они будут созданы позднее.

---

## 4. Создание интерфейса: `makeUI()`

```java
void makeUI() {
    makeUITop();
    makeUICenter();
    makeUIBottom();
}
```

Это главный метод построения интерфейса. Он последовательно вызывает три метода:

| Метод | Что создаёт |
|---|---|
| `makeUITop()` | Верхнее меню, пункты меню, диалоги и обработчики |
| `makeUICenter()` | Область отображения фотографии |
| `makeUIBottom()` | Поле комментария и поле настроек |

Именно после вызова `makeUI()` интерфейс полностью подготовлен к работе.

---

# Часть I. Верхнее меню — `makeUITop()`

## 5. Создание MenuBar и Menu

```java
mainMenu = new MenuBar();

Menu mnFile = new Menu("Файл");
Menu mnOptions = new Menu("Настройки");
Menu mnQuit = new Menu("Выход");

mainMenu.getMenus().addAll(mnFile, mnOptions, mnQuit);
```

- `MenuBar` — вся горизонтальная строка меню.
- `Menu` — отдельный раскрывающийся раздел.
- `getMenus()` возвращает список разделов меню.
- `addAll()` добавляет сразу несколько элементов.

В результате сверху появляются три раздела:

- Файл;
- Настройки;
- Выход.

## 6. Пункты меню «Файл»

```java
MenuItem miFileOpenPhoto = new MenuItem("Открыть фотографию");
MenuItem miFileSaveOptions = new MenuItem("Сохранить комментарий");

cmiFileShowOptions = new CheckMenuItem("Отображать настройки");
cmiFileShowOptions.setSelected(false);

mnFile.getItems().addAll(
    miFileOpenPhoto,
    miFileSaveOptions,
    cmiFileShowOptions
);
```

### `MenuItem`

Обычный пункт меню. При нажатии запускает действие, заданное через обработчик события.

### `CheckMenuItem`

Пункт меню с галочкой. Он хранит состояние включено/выключено.

### `cmiFileShowOptions.setSelected(false)`

Устанавливает начальное состояние флажка — выключено. Поэтому поле с настройками не отображается сразу после запуска.

### `mnFile.getItems().addAll(...)`

Добавляет три пункта в меню «Файл».

## 7. Пункты меню «Настройки»

```java
MenuItem miOptionsFont = new MenuItem("Шрифт");
MenuItem miOptionsFontSize = new MenuItem("Размер шрифта");
MenuItem miOptionsFontColor = new MenuItem("Цвет шрифта");
MenuItem miOptionsHighlightColor = new MenuItem("Цвет подсветки");
MenuItem miOptionsFontInHighlightColor =
    new MenuItem("Цвет шрифта в подсветке");
```

Эти пункты не содержат сами настройки. Они являются командами, которые открывают соответствующие диалоги.

Для каждого пункта ниже назначается свой обработчик:

| Пункт меню | Обработчик |
|---|---|
| Шрифт | `chooseFamilyFont()` |
| Размер шрифта | `chooseSizeFont()` |
| Цвет шрифта | `chooseFontColor()` |
| Цвет подсветки | `chooseHighlightColor()` |
| Цвет шрифта в подсветке | `chooseHighlightTextColor()` |

## 8. FileChooser — выбор фотографии

```java
fcPhoto = new FileChooser();
fcPhoto.setTitle("Открыть фотографию");

fcPhoto.getExtensionFilters().add(
    new FileChooser.ExtensionFilter(
        "Фотографии", "*.png", "*.jpg"
    )
);

File startDir = new File(START_DIR);

if (startDir.isDirectory()) {
    fcPhoto.setInitialDirectory(startDir);
}
```

`FileChooser` — стандартное окно выбора файла.

- `setTitle()` задаёт заголовок диалога.
- `getExtensionFilters()` получает список фильтров расширений.
- `ExtensionFilter` ограничивает отображаемые файлы указанными форматами.
- `setInitialDirectory()` задаёт каталог, который будет открыт первоначально.
- `isDirectory()` проверяет, существует ли каталог и является ли он папкой.

Важно: `START_DIR` — только стартовый каталог диалога. Это не место хранения комментариев. Если указанного каталога нет, условие не выполняется и JavaFX использует свой каталог по умолчанию.

## 9. Назначение обработчиков событий

```java
miFileOpenPhoto.setOnAction(eh -> openPhotoFile());
miFileSaveOptions.setOnAction(eh -> saveCommentFile());

cmiFileShowOptions.setOnAction(
    eh -> showOptionsArea(cmiFileShowOptions.isSelected())
);
```

`setOnAction()` назначает действие, которое выполнится при нажатии на элемент.

Запись:

```java
eh -> openPhotoFile()
```

— лямбда-выражение. Оно означает: когда произойдёт событие, вызвать `openPhotoFile()`.

### `cmiFileShowOptions.isSelected()`

Возвращает текущее состояние галочки:

- `true` — настройки нужно показывать;
- `false` — настройки нужно скрыть.

Полученное значение передаётся в `showOptionsArea()`.

Аналогично назначаются обработчики пунктов меню «Настройки» и «Выход».

## 10. Установка настроек по умолчанию

```java
setDefaultOptions();
```

Вызывается при первоначальном создании интерфейса.

Устанавливаются:

- семейство шрифта;
- размер;
- цвет текста;
- цвет подсветки;
- цвет текста при выделении.

Это начальные значения, которые будут использоваться до загрузки настроек конкретной фотографии.

## 11. Список шрифтов и диалог выбора

```java
lstFamilyFont = Font.getFamilies();

cdFamilyFont = new ChoiceDialog<>(
    lstFamilyFont.get(0),
    lstFamilyFont
);
```

### `Font.getFamilies()`

Получает список доступных в системе семейств шрифтов.

### `ChoiceDialog`

Стандартное диалоговое окно, в котором пользователь выбирает одно значение из списка.

Параметры конструктора:

1. Первоначально выбранный элемент.
2. Список доступных элементов.

`setTitle()` задаёт заголовок окна, `setHeaderText()` — поясняющий заголовок, `setContentText()` — подпись рядом с выбором.

## 12. Список размеров шрифта

```java
lstSizeFont = makeSizeList();

cdSizeFont = new ChoiceDialog<>(
    DEFAULT_SIZE,
    lstSizeFont
);
```

`makeSizeList()` самостоятельно формирует список размеров.

В отличие от `List.of()`, `ArrayList` можно заполнять в циклах и добавлять любое количество элементов.

---

# Часть II. Выбор цвета

## 13. Создание ColorPicker

```java
cpFont = new ColorPicker(DEFAULT_TEXT_COLOR);
cpHighlight = new ColorPicker(DEFAULT_HIGHLIGHT_COLOR);
cpHighlightText = new ColorPicker(DEFAULT_HIGHLIGHT_TEXT_COLOR);
```

`ColorPicker` — компонент JavaFX, позволяющий выбрать цвет.

Создаются три независимых объекта:

- `cpFont` — обычный текст;
- `cpHighlight` — фон выделения;
- `cpHighlightText` — текст внутри выделения.

Каждый ColorPicker помещается в собственный диалог.

## 14. `makeColorDialog()`

```java
Dialog<ButtonType> makeColorDialog(String title, ColorPicker cp)
```

Создаёт универсальное диалоговое окно для выбора цвета.

Разбор команд:

| Команда | Назначение |
|---|---|
| `new Dialog<>()` | Создаёт диалог |
| `initOwner(stg)` | Связывает диалог с главным окном |
| `setTitle(title)` | Устанавливает заголовок |
| `setHeaderText(title)` | Устанавливает текст заголовка внутри окна |
| `new HBox(10, ...)` | Размещает подпись и ColorPicker горизонтально |
| `setPadding(new Insets(10))` | Добавляет внутренние отступы |
| `getDialogPane().setContent(box)` | Устанавливает содержимое диалога |
| `getDialogPane().getButtonTypes().addAll(...)` | Добавляет кнопки OK и CANCEL |

Почему используется отдельный Dialog?

Согласно замечанию задания, размещение ColorPicker непосредственно внутри MenuItem может приводить к ошибке при открытии Custom Color. Отдельный диалог позволяет обойти эту проблему.

## 15. `pickColor()`

```java
Color pickColor(Dialog<ButtonType> dlg,
                ColorPicker cp,
                Color current)
```

Универсальный метод получения выбранного цвета.

Последовательность:

1. `cp.setValue(current)` устанавливает текущий цвет в ColorPicker.
2. `dlg.showAndWait()` открывает диалог и ожидает завершения.
3. `isPresent()` проверяет, был ли получен результат.
4. Если нажата OK, возвращается `cp.getValue()`.
5. Если нажата Cancel или окно закрыто, возвращается старый цвет `current`.

### `cp.setValue(current)`

Особенно важная команда. Она нужна, чтобы при повторном открытии диалога ColorPicker показывал цвет, который уже используется для текущей фотографии.

### `cp.getValue()`

Возвращает выбранный пользователем объект `Color`.

---

# Часть III. Центральная область — `makeUICenter()`

```java
void makeUICenter() {
    ivPhoto = new ImageView();
    ivPhoto.setFitWidth(1000);
    ivPhoto.setPreserveRatio(true);

    bp.setCenter(ivPhoto);
}
```

Здесь создаётся компонент для отображения фотографии.

### `new ImageView()`

Создаёт пустую область отображения изображения. Самой фотографии пока нет.

### `setFitWidth(1000)`

Устанавливает максимальную ширину отображения изображения в 1000 пикселей.

### `setPreserveRatio(true)`

Сохраняет исходное соотношение ширины и высоты изображения, чтобы фотография не растягивалась непропорционально.

### `bp.setCenter(ivPhoto)`

Помещает ImageView в центральную область главного BorderPane.

**На этом этапе фотография ещё не загружается.** Она будет получена из выбранного пользователем файла в `openPhotoFile()`.

---

# Часть IV. Нижняя область — `makeUIBottom()`

## 16. Поле комментария

```java
taComment = new TextArea();
taComment.setPrefRowCount(6);

ctasComment = new CustomTextAreaSkin(taComment);
taComment.setSkin(ctasComment);
```

`TextArea` — многострочное текстовое поле, в котором пользователь редактирует комментарий.

`setPrefRowCount(6)` задаёт предпочтительное количество отображаемых строк.

### Что такое Skin?

В JavaFX Skin отвечает за визуальную реализацию компонента и его поведение на уровне отображения.

В данном проекте создаётся собственный наследник `TextAreaSkin`, чтобы управлять цветами текста и выделения.

### `new CustomTextAreaSkin(taComment)`

Создаёт пользовательский Skin для поля комментария.

### `taComment.setSkin(ctasComment)`

Устанавливает этот Skin в TextArea.

Важно: текст комментария хранится в самом `TextArea`, а `Skin` отвечает за его визуальное оформление.

## 17. Поле настроек

```java
taOptions = new TextArea();
taOptions.setPrefRowCount(6);
taOptions.setEditable(false);
```

Создаётся второе текстовое поле — для отображения содержимого `.options`.

### `setEditable(false)`

Запрещает редактирование текста.

Это соответствует заданию: изначально пользователь может только просматривать настройки.

### Отслеживание изменений

```java
taOptions.textProperty().addListener((obs, oldText, newText) -> {
    if (!updatingOptionsArea) optionsEdited = true;
});
```

`textProperty()` возвращает свойство текста поля.

`addListener()` добавляет наблюдателя, который вызывается при изменении текста.

Параметры:

- `obs` — наблюдаемое свойство;
- `oldText` — прежнее содержимое;
- `newText` — новое содержимое.

Если текст изменён не программным обновлением, устанавливается `optionsEdited = true`.

Флаг нужен, чтобы программа понимала, редактировал ли пользователь файл настроек вручную.

## 18. Контекстное меню

```java
CheckMenuItem cmiEditOptions =
    new CheckMenuItem("Разрешить редактирование");

cmiEditOptions.setSelected(false);

cmiEditOptions.setOnAction(
    eh -> taOptions.setEditable(cmiEditOptions.isSelected())
);

taOptions.setContextMenu(new ContextMenu(cmiEditOptions));
```

### `ContextMenu`

Всплывающее меню, которое появляется при вызове контекстного меню текстового поля (обычно правой кнопкой мыши).

### `setContextMenu()`

Привязывает всплывающее меню к `taOptions`.

### `taOptions.setEditable(...)`

Меняет возможность редактирования:

- `true` — пользователь может изменять содержимое;
- `false` — поле доступно только для чтения.

Таким образом, ручное редактирование настроек включается через контекстное меню.

## 19. Контейнер VBox

```java
vbBottom = new VBox(taComment);
bp.setBottom(vbBottom);
```

`VBox` располагает элементы вертикально.

Изначально в нём только `taComment`.

`taOptions` будет добавляться позднее, если пользователь включит отображение настроек.

---

# Часть V. Открытие фотографии — `openPhotoFile()`

Это один из важнейших методов программы.

Он связывает выбранную фотографию с двумя текстовыми файлами.

## 20. Выбор файла

```java
File imgFile = fcPhoto.showOpenDialog(stg);

if (imgFile == null) return;
```

### `showOpenDialog(stg)`

Открывает стандартный диалог выбора фотографии.

Возвращает объект `File`, содержащий информацию о выбранном файле.

Если пользователь нажал «Отмена», возвращается `null`, и метод завершает работу.

## 21. Загрузка фотографии

```java
String imgPathFile = imgFile.getPath();

ivPhoto.setImage(
    new Image(imgFile.toURI().toString())
);
```

Здесь происходит реальная загрузка изображения.

- `imgFile.getPath()` получает путь к файлу.
- `toURI()` преобразует файловый путь в URI.
- `toString()` превращает URI в строку.
- `new Image(...)` создаёт объект изображения JavaFX.
- `ivPhoto.setImage(...)` помещает изображение в ImageView.

**Откуда берётся фотография?**

Из файла, который пользователь самостоятельно выбирает через FileChooser. Программа не генерирует фотографии и не скачивает их из интернета.

`ImageView` — только область отображения, а `Image` — загруженное изображение.

## 22. Формирование имён файлов

```java
int dot = imgPathFile.lastIndexOf('.');

String base = dot >= 0
    ? imgPathFile.substring(0, dot)
    : imgPathFile;

photoCommentFileName = base + ".txt";
photoOptionsCommentFileName = base + ".options";
```

Это ключевой механизм связи фотографии с комментарием.

Допустим, открыли:

```text
D:/Photos/vacation.jpg
```

Тогда программа автоматически формирует:

```text
D:/Photos/vacation.txt
D:/Photos/vacation.options
```

### `lastIndexOf('.')`

Находит позицию последней точки в пути.

### `substring(0, dot)`

Берёт часть строки до расширения.

### Тернарный оператор

```java
условие ? значение_если_да : значение_если_нет
```

Используется на случай, если в пути не нашлось точки.

Важно: файлы создаются не при открытии фотографии, а при сохранении комментария.

## 23. Загрузка комментария

```java
taComment.clear();

List<String> commentLines = readLines(photoCommentFileName);
```

`clear()` очищает старый комментарий, чтобы содержимое предыдущей фотографии не осталось в поле.

`readLines()` пытается прочитать соответствующий `.txt`.

Если файла нет:

```java
if (commentLines == null) {
    taComment.setText(NO_COMMENT);
    taComment.requestFocus();
    taComment.selectAll();
}
```

В поле выводится сообщение об отсутствии комментария, устанавливается фокус и выделяется весь текст.

Если файл существует:

```java
taComment.setText(String.join("\n", commentLines));
```

Все прочитанные строки объединяются символом переноса строки.

## 24. Загрузка настроек

```java
List<String> optionLines =
    readLines(photoOptionsCommentFileName);

if (optionLines == null) {
    setDefaultOptions();
} else {
    parseOptions(optionLines);
}

applyOptions();
refreshOptionsArea();
```

Последовательность:

1. Прочитать `.options`.
2. Если файла нет — использовать значения по умолчанию.
3. Если файл существует — разобрать его содержимое.
4. Применить настройки к комментарию.
5. Обновить отображаемое поле настроек, если оно открыто.

---

# Часть VI. Сохранение — `saveCommentFile()`

## 25. Проверка выбранной фотографии

```java
if (photoCommentFileName == null) return;
```

Пока фотография не открыта, сохранять комментарий некуда.

Поэтому метод сразу завершается.

## 26. Обработка ручного редактирования настроек

```java
if (optionsEdited
        && taOptions.isEditable()
        && vbBottom.getChildren().contains(taOptions)) {

    parseOptions(Arrays.asList(
        taOptions.getText().split("\\R")
    ));

    applyOptions();
}
```

Здесь проверяются три условия:

- пользователь изменил содержимое;
- разрешено редактирование;
- поле настроек отображается.

Если все условия выполнены, содержимое разбирается и применяется к комментарию.

### `split("\\R")`

Разбивает строку по символам переноса строки.

### `Arrays.asList(...)`

Преобразует массив строк в список, который можно передать в `parseOptions()`.

## 27. Сохранение комментария

```java
PrintWriter pw = new PrintWriter(photoCommentFileName);

pw.print(taComment.getText());

pw.flush();
pw.close();
```

`PrintWriter` — класс для записи текстовой информации в файл.

- Конструктор получает путь к файлу.
- `taComment.getText()` возвращает весь текст комментария.
- `print()` записывает его без дополнительного перевода строки.
- `flush()` принудительно отправляет буферизированные данные в файл.
- `close()` закрывает поток.

Если файла не было, он будет создан.

## 28. Сохранение настроек

```java
PrintWriter pwo =
    new PrintWriter(photoOptionsCommentFileName);

pwo.println(optionsText(
    familyFont,
    sizeFont,
    colorFont,
    highlightColor,
    highlightTextColor
));

pwo.flush();
pwo.close();
```

В `.options` записываются все пять параметров.

Метод `optionsText()` формирует строку из значений настроек с разделителями-переносами строк.

После записи вызывается `refreshOptionsArea()` — это реализация дополнительного задания 7*.

---

# Часть VII. Выбор шрифта и размера

## 29. `chooseFamilyFont()`

```java
cdFamilyFont.setSelectedItem(familyFont);

Optional<String> ff = cdFamilyFont.showAndWait();

if (ff.isPresent()) {
    familyFont = ff.get();
    applyFont();
}
```

1. `setSelectedItem()` выбирает в диалоге текущее семейство шрифта.
2. `showAndWait()` показывает диалог и ждёт выбора.
3. `Optional<String>` хранит результат, который может отсутствовать.
4. `isPresent()` проверяет наличие выбора.
5. `get()` получает выбранное значение.
6. `applyFont()` применяет новый шрифт.

Если пользователь нажал «Отмена», старое значение сохраняется.

## 30. `chooseSizeFont()`

Работает аналогично выбору семейства шрифта, но использует список `lstSizeFont`.

```java
cdSizeFont.setSelectedItem(sizeFont);
Optional<Integer> sf = cdSizeFont.showAndWait();
```

В результате изменяется `sizeFont`.

## 31. `applyFont()`

```java
void applyFont() {
    taComment.setFont(new Font(familyFont, sizeFont));
}
```

Создаёт новый объект `Font` из выбранного семейства и размера и устанавливает его в поле комментария.

Настройки не сохраняются автоматически — они записываются при нажатии «Сохранить комментарий».

---

# Часть VIII. Обработчики цветов

## 32. `chooseFontColor()`

```java
colorFont = pickColor(dlgFontColor, cpFont, colorFont);
ctasComment.setCustomTextFill(colorFont);
```

Открывает диалог выбора обычного цвета текста.

После подтверждения применяет цвет к Skin.

## 33. `chooseHighlightColor()`

```java
highlightColor = pickColor(
    dlgHighlightColor,
    cpHighlight,
    highlightColor
);

ctasComment.setCustomHighlightFill(highlightColor);
```

Изменяет фон выделенного текста.

## 34. `chooseHighlightTextColor()`

```java
highlightTextColor = pickColor(
    dlgHighlightTextColor,
    cpHighlightText,
    highlightTextColor
);

ctasComment.setCustomHighlightTextFill(highlightTextColor);
```

Изменяет цвет символов внутри выделенного участка.

---

# Часть IX. Формирование списка размеров

## 35. `makeSizeList()`

```java
List<Integer> makeSizeList() {
    List<Integer> sizes = new ArrayList<>();

    for (int s = 6; s <= 12; s++) sizes.add(s);
    for (int s = 14; s <= 28; s += 2) sizes.add(s);
    for (int s = 32; s <= 48; s += 4) sizes.add(s);
    for (int s = 54; s <= 72; s += 6) sizes.add(s);

    return sizes;
}
```

Создаёт список доступных размеров шрифта.

`ArrayList` — динамический список, в отличие от массива его размер может изменяться.

`for` последовательно перебирает значения и добавляет их через `add()`.

---

# Часть X. Работа с настройками

## 36. `setDefaultOptions()`

```java
void setDefaultOptions() {
    familyFont = DEFAULT_FAMILY;
    sizeFont = DEFAULT_SIZE;
    colorFont = DEFAULT_TEXT_COLOR;
    highlightColor = DEFAULT_HIGHLIGHT_COLOR;
    highlightTextColor = DEFAULT_HIGHLIGHT_TEXT_COLOR;
}
```

Устанавливает пять параметров по умолчанию.

Метод вызывается при запуске интерфейса и при открытии фотографии, у которой отсутствует файл настроек.

Это важно: настройки предыдущей фотографии не должны случайно применяться к следующей.

## 37. `parseOptions(List<String> lines)`

Метод разбирает содержимое файла `.options`.

Сначала создаётся список `v`, в который попадают только значимые строки.

```java
String t = s.trim();

if (t.isEmpty() || t.startsWith("//")) continue;
```

- `trim()` удаляет пробелы по краям.
- `isEmpty()` проверяет пустую строку.
- `startsWith("//")` проверяет строку-комментарий.
- `continue` переходит к следующей итерации цикла.

Затем устанавливаются настройки по умолчанию, после чего найденные значения заменяют их.

### `Integer.parseInt()`

Преобразует текст в целое число.

Если преобразование невозможно, возникает `NumberFormatException`, который перехватывается.

### `parseColor()`

Пытается преобразовать строку в объект `Color`.

Если цвет записан некорректно, возвращается цвет по умолчанию.

Это позволяет программе не завершаться с ошибкой при повреждённом файле настроек.

## 38. `toRgb(Color c)`

```java
static String toRgb(Color c) {
    return String.format(
        "#%02X%02X%02X",
        (int) Math.round(c.getRed() * 255),
        (int) Math.round(c.getGreen() * 255),
        (int) Math.round(c.getBlue() * 255)
    );
}
```

Преобразует цвет JavaFX в строку вида `#RRGGBB`.

`getRed()`, `getGreen()`, `getBlue()` возвращают компоненты цвета в диапазоне от 0 до 1.

Умножение на 255 переводит их в диапазон 0–255.

`Math.round()` округляет значения.

`%02X` означает:
- `X` — шестнадцатеричное представление;
- `2` — минимум две позиции;
- `0` — заполнение нулями.

## 39. `optionsText()`

```java
static String optionsText(
    String family,
    int size,
    Color text,
    Color highlight,
    Color highlightText
)
```

Формирует содержимое `.options` из пяти строк.

Используется при сохранении и при отображении настроек по умолчанию.

## 40. `applyOptions()`

```java
void applyOptions() {
    applyFont();

    ctasComment.setCustomTextFill(colorFont);
    ctasComment.setCustomHighlightFill(highlightColor);
    ctasComment.setCustomHighlightTextFill(highlightTextColor);
}
```

Применяет все настройки к полю комментария:

1. Семейство и размер шрифта.
2. Цвет обычного текста.
3. Цвет фона выделения.
4. Цвет текста выделения.

Это центральная точка применения загруженных настроек.

---

# Часть XI. Отображение настроек

## 41. `showOptionsArea(boolean show)`

```java
void showOptionsArea(boolean show) {
    if (show) {
        if (!vbBottom.getChildren().contains(taOptions)) {
            vbBottom.getChildren().add(taOptions);
        }

        refreshOptionsArea();
    } else {
        vbBottom.getChildren().remove(taOptions);
    }
}
```

Управляет видимостью дополнительного поля.

### `getChildren()`

Возвращает список дочерних элементов контейнера.

### `contains(taOptions)`

Проверяет, есть ли поле настроек в контейнере.

### `add(taOptions)`

Добавляет поле в контейнер.

### `remove(taOptions)`

Удаляет поле из контейнера.

Важный момент: поле не уничтожается при скрытии. Оно просто исключается из отображаемого контейнера.

## 42. `refreshOptionsArea()`

Обновляет текст в поле настроек.

Возможны три ситуации:

1. Фотография ещё не открыта — показывается сообщение об этом.
2. Фотография открыта, но `.options` отсутствует — показывается пояснение и настройки по умолчанию.
3. Файл существует — отображается его содержимое.

### Флаг `updatingOptionsArea`

```java
updatingOptionsArea = true;
taOptions.setText(text);
updatingOptionsArea = false;
```

Нужен, чтобы программное изменение текста не считалось ручным редактированием.

Без этого `optionsEdited` становился бы `true` при каждом обновлении поля программой.

В конце:

```java
optionsEdited = false;
```

Сбрасывает флаг ручных изменений.

---

# Часть XII. Работа с файлами

## 43. `readLines(String fileName)`

```java
List<String> readLines(String fileName) {
    try {
        return Files.readAllLines(
            Path.of(fileName),
            Charset.defaultCharset()
        );
    } catch (IOException | RuntimeException ex) {
        return null;
    }
}
```

Универсальный метод чтения текстовых файлов.

### Используемые классы

- `Path` — представляет путь к файлу.
- `Path.of()` — создаёт объект пути из строки.
- `Files.readAllLines()` — читает все строки файла в список.
- `Charset.defaultCharset()` — использует кодировку по умолчанию системы.

Если файл отсутствует или возникла ошибка чтения, возвращается `null`.

Таким образом, `null` в этой программе означает, что прочитать файл не удалось.

---

# Часть XIII. CustomTextAreaSkin

## 44. Наследование от TextAreaSkin

```java
class CustomTextAreaSkin extends TextAreaSkin {
    public CustomTextAreaSkin(TextArea ta) {
        super(ta);
    }
}
```

`CustomTextAreaSkin` расширяет стандартный Skin JavaFX.

Конструктор `super(ta)` передаёт исходный TextArea родительскому классу.

Это позволяет использовать существующую реализацию TextArea, добавив возможность управлять цветами.

## 45. `setCustomTextFill(Paint p)`

```java
public void setCustomTextFill(Paint p) {
    setTextFill(p);
}
```

Устанавливает цвет обычного текста.

`Paint` — базовый тип для объектов, которые могут использоваться для заливки. `Color` является его наследником.

## 46. `setCustomHighlightFill(Paint p)`

```java
public void setCustomHighlightFill(Paint p) {
    setHighlightFill(p);
}
```

Изменяет цвет фона выделенного текста.

## 47. `setCustomHighlightTextFill(Paint p)`

```java
public void setCustomHighlightTextFill(Paint p) {
    setHighlightTextFill(p);
}
```

Изменяет цвет текста внутри выделенной области.

Все три метода вызывают методы родительского Skin.

---

# Часть XIV. Поля класса

## 48. Настройки

| Поле | Тип | Смысл |
|---|---|---|
| `familyFont` | `String` | Текущее семейство шрифта |
| `sizeFont` | `int` | Текущий размер |
| `colorFont` | `Color` | Цвет обычного текста |
| `highlightColor` | `Color` | Цвет фона выделения |
| `highlightTextColor` | `Color` | Цвет текста выделения |

## 49. Диалоги и списки

| Поле | Тип | Смысл |
|---|---|---|
| `lstFamilyFont` | `List<String>` | Доступные шрифты |
| `lstSizeFont` | `List<Integer>` | Доступные размеры |
| `cdFamilyFont` | `ChoiceDialog<String>` | Диалог выбора семейства |
| `cdSizeFont` | `ChoiceDialog<Integer>` | Диалог выбора размера |
| `cpFont` | `ColorPicker` | Выбор цвета текста |
| `cpHighlight` | `ColorPicker` | Выбор фона выделения |
| `cpHighlightText` | `ColorPicker` | Выбор цвета текста выделения |
| `dlgFontColor` | `Dialog<ButtonType>` | Диалог цвета текста |
| `dlgHighlightColor` | `Dialog<ButtonType>` | Диалог цвета подсветки |
| `dlgHighlightTextColor` | `Dialog<ButtonType>` | Диалог цвета текста выделения |

## 50. Работа с файлами

| Поле | Тип | Смысл |
|---|---|---|
| `photoCommentFileName` | `String` | Путь к `.txt` |
| `photoOptionsCommentFileName` | `String` | Путь к `.options` |
| `fcPhoto` | `FileChooser` | Окно выбора фотографии |

## 51. Служебные поля

| Поле | Назначение |
|---|---|
| `cmiFileShowOptions` | Флажок отображения настроек |
| `updatingOptionsArea` | Показывает, что поле обновляется программой |
| `optionsEdited` | Показывает, что пользователь изменил настройки вручную |

---

# Часть XV. Полный сценарий работы программы

## 52. Запуск

1. `PhotoCommentsEditor.main()` вызывает `launch(args)`.
2. JavaFX запускает приложение.
3. Вызывается `PhotoCommentsEditor.start()`.
4. Создаётся `PCE_UI`.
5. Вызывается `makeUI()`.
6. Создаются меню, ImageView и TextArea.
7. Показывается окно.

На этом этапе фотография ещё не загружена, а комментарий пустой.

## 53. Открытие фотографии

1. Пользователь выбирает «Файл → Открыть фотографию».
2. Вызывается `openPhotoFile()`.
3. FileChooser возвращает выбранный файл.
4. Изображение загружается в ImageView.
5. Формируются имена `.txt` и `.options`.
6. Читается комментарий.
7. Читаются настройки.
8. Настройки применяются к TextArea.
9. Если поле настроек открыто, обновляется его содержимое.

## 54. Редактирование

Пользователь:
- вводит или изменяет комментарий;
- меняет шрифт;
- меняет размер;
- выбирает цвета;
- при необходимости открывает отображение настроек;
- может разрешить ручное редактирование `.options`.

Изменения комментария и настроек находятся в памяти приложения до сохранения.

## 55. Сохранение

1. Нажимается «Файл → Сохранить комментарий».
2. При необходимости разбираются вручную изменённые настройки.
3. Текст комментария записывается в `.txt`.
4. Пять параметров записываются в `.options`.
5. Поле настроек обновляется.

---

# Часть XVI. Важные замечания по реализации

1. Фотография не редактируется. Программа только загружает и отображает исходный файл.
2. Комментарий хранится отдельно от фотографии в `.txt`.
3. Настройки оформления хранятся отдельно в `.options`.
4. Выбор цвета, шрифта и размера сам по себе не сохраняет изменения на диск. Нужно нажать «Сохранить комментарий».
5. Если открыть другую фотографию, настройки загружаются заново для неё.
6. Если `.options` отсутствует, используются значения по умолчанию.
7. Если `.txt` отсутствует, появляется выделенное сообщение об отсутствии комментария.
8. `taOptions` — не самостоятельный файл и не отдельное хранилище. Это визуальное поле, которое показывает содержимое `.options`.
9. Ручные изменения `taOptions` записываются только при нажатии «Сохранить комментарий».
10. `ImageView` не изменяет файл фотографии и не сохраняет его.

## Итоговая схема файлов

Например, для `photo.jpg`:

```text
Photos/
├── photo.jpg
├── photo.txt
└── photo.options
```

`photo.jpg` — исходная фотография.

`photo.txt` — текст комментария.

`photo.options` — параметры оформления комментария.
