package photocommentseditor;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.skin.TextAreaSkin;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class PCE_UI {

    // ---------- Настройки по умолчанию ----------
    static final String DEFAULT_FAMILY = "Palatino Linotype";
    static final int DEFAULT_SIZE = 12;
    static final Color DEFAULT_TEXT_COLOR = Color.BLACK;
    static final Color DEFAULT_HIGHLIGHT_COLOR = Color.DODGERBLUE;      // как в TextInputControlSkin
    static final Color DEFAULT_HIGHLIGHT_TEXT_COLOR = Color.WHITE;      // как в TextInputControlSkin

    static final String NO_COMMENT = "Комментарий к фотографии отсутствует";
    static final String START_DIR = "C:\\prog\\kot\\java3\\comm_edit";

    PCE_UI(Stage st){
        stg = st;
        bp = new BorderPane();
        sc = new Scene(bp, 1000, 800);
        stg.setScene(sc);
    }

    void makeUI(){
       makeUITop();
       makeUICenter();
       makeUIBottom();
    }

    void makeUITop(){
       mainMenu = new MenuBar();

       Menu mnFile = new Menu("Файл");
       Menu mnOptions = new Menu("Настройки");
       Menu mnQuit = new Menu("Выход");

       mainMenu.getMenus().addAll(mnFile, mnOptions, mnQuit);

       MenuItem miFileOpenPhoto = new MenuItem("Открыть фотографию");
       MenuItem miFileSaveOptions = new MenuItem("Сохранить комментарий");
       cmiFileShowOptions = new CheckMenuItem("Отображать настройки");
       cmiFileShowOptions.setSelected(false);

       mnFile.getItems().addAll(miFileOpenPhoto, miFileSaveOptions, cmiFileShowOptions);

       MenuItem miOptionsFont = new MenuItem("Шрифт");
       MenuItem miOptionsFontSize = new MenuItem("Размер шрифта");
       MenuItem miOptionsFontColor = new MenuItem("Цвет шрифта");
       MenuItem miOptionsHighlightColor = new MenuItem("Цвет подсветки");
       MenuItem miOptionsFontInHighlightColor = new MenuItem("Цвет шрифта в подсветке");

       mnOptions.getItems().addAll(miOptionsFont, miOptionsFontSize, miOptionsFontColor,
               miOptionsHighlightColor, miOptionsFontInHighlightColor);

       MenuItem miQuitExit = new MenuItem("Выход");

       mnQuit.getItems().add(miQuitExit);
       bp.setTop(mainMenu);

       fcPhoto = new FileChooser();
       fcPhoto.setTitle("Открыть фотографию");
       fcPhoto.getExtensionFilters().add(
               new FileChooser.ExtensionFilter("Фотографии", "*.png", "*.jpg"));
       File startDir = new File(START_DIR);
       if (startDir.isDirectory()) {
           fcPhoto.setInitialDirectory(startDir);
       }

       miFileOpenPhoto.setOnAction(eh -> openPhotoFile());
       miFileSaveOptions.setOnAction(eh -> saveCommentFile());
       cmiFileShowOptions.setOnAction(eh -> showOptionsArea(cmiFileShowOptions.isSelected()));

       setDefaultOptions();

       // Шрифт
       lstFamilyFont = Font.getFamilies();
       cdFamilyFont = new ChoiceDialog<>(lstFamilyFont.get(0), lstFamilyFont);
       cdFamilyFont.setTitle("Семейство шрифтов");
       cdFamilyFont.setHeaderText("Выберите шрифт");
       cdFamilyFont.setContentText("Шрифт");
       miOptionsFont.setOnAction(eh -> chooseFamilyFont());

       // Размер шрифта: 6..72
       lstSizeFont = makeSizeList();
       cdSizeFont = new ChoiceDialog<>(DEFAULT_SIZE, lstSizeFont);
       cdSizeFont.setTitle("Размеры шрифта");
       cdSizeFont.setHeaderText("Выберите размер шрифта");
       cdSizeFont.setContentText("Размер шрифта");
       miOptionsFontSize.setOnAction(eh -> chooseSizeFont());

       // Цвета: ColorPicker размещается в обычном диалоге (не в MenuItem),
       // поэтому окно Custom Color работает без ошибок
       cpFont = new ColorPicker(DEFAULT_TEXT_COLOR);
       cpHighlight = new ColorPicker(DEFAULT_HIGHLIGHT_COLOR);
       cpHighlightText = new ColorPicker(DEFAULT_HIGHLIGHT_TEXT_COLOR);
       dlgFontColor = makeColorDialog("Цвет шрифта", cpFont);
       dlgHighlightColor = makeColorDialog("Цвет подсветки", cpHighlight);
       dlgHighlightTextColor = makeColorDialog("Цвет шрифта в подсветке", cpHighlightText);
       miOptionsFontColor.setOnAction(eh -> chooseFontColor());
       miOptionsHighlightColor.setOnAction(eh -> chooseHighlightColor());
       miOptionsFontInHighlightColor.setOnAction(eh -> chooseHighlightTextColor());

       miQuitExit.setOnAction(eh -> Platform.exit());
    }

    void makeUICenter(){
        ivPhoto = new ImageView();
        ivPhoto.setFitWidth(1000);
        ivPhoto.setPreserveRatio(true);

        bp.setCenter(ivPhoto);
    }

    void makeUIBottom(){
        taComment = new TextArea();
        taComment.setPrefRowCount(6);
        ctasComment = new CustomTextAreaSkin(taComment);
        taComment.setSkin(ctasComment);

        // Поле для отображения файла настроек (по умолчанию скрыто и не редактируется)
        taOptions = new TextArea();
        taOptions.setPrefRowCount(6);
        taOptions.setEditable(false);
        taOptions.textProperty().addListener((obs, oldText, newText) -> {
            if (!updatingOptionsArea) optionsEdited = true;
        });

        CheckMenuItem cmiEditOptions = new CheckMenuItem("Разрешить редактирование");
        cmiEditOptions.setSelected(false);
        cmiEditOptions.setOnAction(eh -> taOptions.setEditable(cmiEditOptions.isSelected()));
        taOptions.setContextMenu(new ContextMenu(cmiEditOptions));

        vbBottom = new VBox(taComment);
        bp.setBottom(vbBottom);
    }

    // ---------- Открытие фотографии ----------

    void openPhotoFile() {
        File imgFile = fcPhoto.showOpenDialog(stg);
        if (imgFile == null) return;

        String imgPathFile = imgFile.getPath();
        ivPhoto.setImage(new Image(imgFile.toURI().toString()));

        int dot = imgPathFile.lastIndexOf('.');
        String base = dot >= 0 ? imgPathFile.substring(0, dot) : imgPathFile;
        photoCommentFileName = base + ".txt";
        photoOptionsCommentFileName = base + ".options";

        taComment.clear();
        List<String> commentLines = readLines(photoCommentFileName);
        if (commentLines == null) {
            taComment.setText(NO_COMMENT);
            taComment.requestFocus();
            taComment.selectAll();     // первое же нажатие клавиши заменит сообщение
        } else {
            taComment.setText(String.join("\n", commentLines));
        }

        List<String> optionLines = readLines(photoOptionsCommentFileName);
        if (optionLines == null) {
            setDefaultOptions();       // файла нет — тихо используем настройки по умолчанию
        } else {
            parseOptions(optionLines);
        }
        applyOptions();
        refreshOptionsArea();
    }

    // ---------- Сохранение ----------

    void saveCommentFile(){
        if (photoCommentFileName == null) return;

        // Если файл настроек правился вручную в видимом поле — берем настройки из него
        if (optionsEdited && taOptions.isEditable() && vbBottom.getChildren().contains(taOptions)) {
            parseOptions(Arrays.asList(taOptions.getText().split("\\R")));
            applyOptions();
        }

        try{
            PrintWriter pw = new PrintWriter(photoCommentFileName);
            pw.print(taComment.getText());
            pw.flush();
            pw.close();
        }
        catch(IOException ex){
            System.out.println("Файл не может быть сохранен");
        }

        try {
            PrintWriter pwo = new PrintWriter(photoOptionsCommentFileName);
            pwo.println(optionsText(familyFont, sizeFont, colorFont, highlightColor, highlightTextColor));
            pwo.flush();
            pwo.close();
        }
        catch(IOException ex){
            System.out.println("Файл с настройками не может быть сохранен");
        }

        refreshOptionsArea();          // задание 7*: обновляем поле с настройками после сохранения
    }

    // ---------- Выбор настроек ----------

    void chooseFamilyFont(){
        cdFamilyFont.setSelectedItem(familyFont);
        Optional<String> ff = cdFamilyFont.showAndWait();
        if (ff.isPresent()) {
            familyFont = ff.get();
            applyFont();
        }
    }

    void chooseSizeFont(){
        cdSizeFont.setSelectedItem(sizeFont);
        Optional<Integer> sf = cdSizeFont.showAndWait();
        if (sf.isPresent()) {
            sizeFont = sf.get();
            applyFont();
        }
    }

    void chooseFontColor() {
        colorFont = pickColor(dlgFontColor, cpFont, colorFont);
        ctasComment.setCustomTextFill(colorFont);
    }

    void chooseHighlightColor() {
        highlightColor = pickColor(dlgHighlightColor, cpHighlight, highlightColor);
        ctasComment.setCustomHighlightFill(highlightColor);
    }

    void chooseHighlightTextColor() {
        highlightTextColor = pickColor(dlgHighlightTextColor, cpHighlightText, highlightTextColor);
        ctasComment.setCustomHighlightTextFill(highlightTextColor);
    }

    Dialog<ButtonType> makeColorDialog(String title, ColorPicker cp) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.initOwner(stg);
        dlg.setTitle(title);
        dlg.setHeaderText(title);
        HBox box = new HBox(10, new Label("Цвет:"), cp);
        box.setPadding(new Insets(10));
        dlg.getDialogPane().setContent(box);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        return dlg;
    }

    Color pickColor(Dialog<ButtonType> dlg, ColorPicker cp, Color current) {
        cp.setValue(current);          // ColorPicker показывает актуальный цвет
        Optional<ButtonType> res = dlg.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            return cp.getValue();
        }
        return current;
    }

    List<Integer> makeSizeList() {
        List<Integer> sizes = new ArrayList<>();
        for (int s = 6; s <= 12; s++) sizes.add(s);        // 6..12 с шагом 1
        for (int s = 14; s <= 28; s += 2) sizes.add(s);    // 14..28 с шагом 2
        for (int s = 32; s <= 48; s += 4) sizes.add(s);    // 32..48 с шагом 4
        for (int s = 54; s <= 72; s += 6) sizes.add(s);    // 54..72 с шагом 6
        return sizes;
    }

    // ---------- Работа с настройками ----------

    void setDefaultOptions() {
        familyFont = DEFAULT_FAMILY;
        sizeFont = DEFAULT_SIZE;
        colorFont = DEFAULT_TEXT_COLOR;
        highlightColor = DEFAULT_HIGHLIGHT_COLOR;
        highlightTextColor = DEFAULT_HIGHLIGHT_TEXT_COLOR;
    }

    /** Разбор строк файла настроек; все некорректные или отсутствующие значения заменяются значениями по умолчанию. */
    void parseOptions(List<String> lines) {
        List<String> v = new ArrayList<>();
        for (String s : lines) {
            String t = s.trim();
            if (t.isEmpty() || t.startsWith("//")) continue;   // пустые строки и комментарии пропускаем
            v.add(t);
        }
        setDefaultOptions();
        if (v.size() > 0) familyFont = v.get(0);
        if (v.size() > 1) {
            try {
                int size = Integer.parseInt(v.get(1));
                if (size > 0) sizeFont = size;
            } catch (NumberFormatException ex) {
                // оставляем размер по умолчанию
            }
        }
        if (v.size() > 2) colorFont = parseColor(v.get(2), DEFAULT_TEXT_COLOR);
        if (v.size() > 3) highlightColor = parseColor(v.get(3), DEFAULT_HIGHLIGHT_COLOR);
        if (v.size() > 4) highlightTextColor = parseColor(v.get(4), DEFAULT_HIGHLIGHT_TEXT_COLOR);
    }

    Color parseColor(String s, Color fallback) {
        try {
            return Color.valueOf(s);
        } catch (IllegalArgumentException | NullPointerException ex) {
            return fallback;
        }
    }

    static String toRgb(Color c) {
        return String.format("#%02X%02X%02X",
                (int) Math.round(c.getRed() * 255),
                (int) Math.round(c.getGreen() * 255),
                (int) Math.round(c.getBlue() * 255));
    }

    static String optionsText(String family, int size, Color text, Color highlight, Color highlightText) {
        return family + "\n" + size + "\n" + toRgb(text) + "\n" + toRgb(highlight) + "\n" + toRgb(highlightText);
    }

    void applyFont() {
        taComment.setFont(new Font(familyFont, sizeFont));
    }

    void applyOptions() {
        applyFont();
        ctasComment.setCustomTextFill(colorFont);
        ctasComment.setCustomHighlightFill(highlightColor);
        ctasComment.setCustomHighlightTextFill(highlightTextColor);
    }

    // ---------- Поле с содержимым файла настроек ----------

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

    void refreshOptionsArea() {
        String text;
        if (photoOptionsCommentFileName == null) {
            text = "// Фотография не открыта";
        } else {
            List<String> lines = readLines(photoOptionsCommentFileName);
            if (lines == null) {
                text = "// Файл настроек отсутствует. Ниже — настройки по умолчанию:\n"
                        + optionsText(DEFAULT_FAMILY, DEFAULT_SIZE, DEFAULT_TEXT_COLOR,
                                      DEFAULT_HIGHLIGHT_COLOR, DEFAULT_HIGHLIGHT_TEXT_COLOR);
            } else {
                text = String.join("\n", lines);
            }
        }
        updatingOptionsArea = true;
        taOptions.setText(text);
        updatingOptionsArea = false;
        optionsEdited = false;
    }

    // ---------- Вспомогательные методы ----------

    /** Возвращает строки файла или null, если файл отсутствует / не читается. */
    List<String> readLines(String fileName) {
        try {
            return Files.readAllLines(Path.of(fileName), Charset.defaultCharset());
        } catch (IOException | RuntimeException ex) {
            return null;
        }
    }

    class CustomTextAreaSkin extends TextAreaSkin {

        public CustomTextAreaSkin(TextArea ta) {
            super(ta);
        }

        public void setCustomTextFill(Paint p){
            setTextFill(p);
        }

        public void setCustomHighlightFill(Paint p){
            setHighlightFill(p);
        }

        public void setCustomHighlightTextFill(Paint p){
            setHighlightTextFill(p);
        }
    }

    String familyFont;
    int sizeFont;
    Color colorFont;
    Color highlightColor;
    Color highlightTextColor;

    List<String> lstFamilyFont;
    List<Integer> lstSizeFont;

    ChoiceDialog<String> cdFamilyFont;
    ChoiceDialog<Integer> cdSizeFont;

    ColorPicker cpFont;
    ColorPicker cpHighlight;
    ColorPicker cpHighlightText;
    Dialog<ButtonType> dlgFontColor;
    Dialog<ButtonType> dlgHighlightColor;
    Dialog<ButtonType> dlgHighlightTextColor;

    CustomTextAreaSkin ctasComment;
    TextArea taComment;
    TextArea taOptions;
    VBox vbBottom;
    CheckMenuItem cmiFileShowOptions;
    boolean updatingOptionsArea = false;
    boolean optionsEdited = false;

    String photoCommentFileName;
    String photoOptionsCommentFileName;

    ImageView ivPhoto;
    FileChooser fcPhoto;

    MenuBar mainMenu;

    Scene sc;
    BorderPane bp;
    Stage stg;
}
