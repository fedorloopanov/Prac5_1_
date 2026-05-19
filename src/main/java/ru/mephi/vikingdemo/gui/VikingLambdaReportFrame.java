package ru.mephi.vikingdemo.gui;

import ru.mephi.vikingdemo.model.BeardStyle;
import ru.mephi.vikingdemo.model.EquipmentItem;
import ru.mephi.vikingdemo.model.HairColor;
import ru.mephi.vikingdemo.model.Viking;
import ru.mephi.vikingdemo.service.VikingLambdaService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class VikingLambdaReportFrame extends JFrame {

    private final VikingLambdaService lambdaService;
    private final JTextArea reportArea = new JTextArea();

    private final JSpinner olderThanSpinner = new JSpinner(new SpinnerNumberModel(30, 0, 150, 1));
    private final JSpinner youngerThanSpinner = new JSpinner(new SpinnerNumberModel(30, 0, 150, 1));
    private final JSpinner minAgeSpinner = new JSpinner(new SpinnerNumberModel(25, 0, 150, 1));
    private final JSpinner maxAgeSpinner = new JSpinner(new SpinnerNumberModel(40, 0, 150, 1));
    private final JSpinner minHeightSpinner = new JSpinner(new SpinnerNumberModel(180, 0, 250, 1));
    private final JComboBox<BeardStyle> beardStyleCombo = new JComboBox<>(BeardStyle.values());
    private final JComboBox<HairColor> hairColorCombo = new JComboBox<>(HairColor.values());

    public VikingLambdaReportFrame(VikingLambdaService lambdaService) {
        this.lambdaService = lambdaService;

        setTitle("Lambda operations report");
        setSize(new Dimension(900, 720));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        reportArea.setEditable(false);
        reportArea.setLineWrap(true);
        reportArea.setWrapStyleWord(true);

        JButton refreshButton = new JButton("Analyze by entered conditions");
        refreshButton.addActionListener(event -> refreshReport());

        add(createConditionPanel(refreshButton), BorderLayout.NORTH);
        add(new JScrollPane(reportArea), BorderLayout.CENTER);

        refreshReport();
    }

    private JPanel createConditionPanel(JButton refreshButton) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(4, 6, 4, 6);
        constraints.anchor = GridBagConstraints.WEST;

        addRow(panel, constraints, 0, "Возраст больше:", olderThanSpinner, "Возраст меньше:", youngerThanSpinner);
        addRow(panel, constraints, 1, "Диапазон возраста от:", minAgeSpinner, "до:", maxAgeSpinner);
        addRow(panel, constraints, 2, "Форма бороды:", beardStyleCombo, "Цвет волос:", hairColorCombo);
        addSingleRow(panel, constraints, 3, "Рост больше:", minHeightSpinner);

        constraints.gridx = 0;
        constraints.gridy = 4;
        constraints.gridwidth = 4;
        constraints.fill = GridBagConstraints.NONE;
        panel.add(refreshButton, constraints);

        return panel;
    }

    private void addRow(JPanel panel, GridBagConstraints constraints, int row,
                        String firstLabel, java.awt.Component firstField,
                        String secondLabel, java.awt.Component secondField) {
        constraints.gridy = row;
        constraints.gridwidth = 1;
        constraints.fill = GridBagConstraints.NONE;

        constraints.gridx = 0;
        panel.add(new JLabel(firstLabel), constraints);

        constraints.gridx = 1;
        panel.add(firstField, constraints);

        constraints.gridx = 2;
        panel.add(new JLabel(secondLabel), constraints);

        constraints.gridx = 3;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        panel.add(secondField, constraints);
    }

    private void addSingleRow(JPanel panel, GridBagConstraints constraints, int row,
                              String label, java.awt.Component field) {
        constraints.gridy = row;
        constraints.gridwidth = 1;
        constraints.fill = GridBagConstraints.NONE;

        constraints.gridx = 0;
        panel.add(new JLabel(label), constraints);

        constraints.gridx = 1;
        panel.add(field, constraints);

        constraints.gridx = 2;
        constraints.gridwidth = 2;
        panel.add(new JLabel(""), constraints);
    }

    private void refreshReport() {
        try {
            reportArea.setText(formatReport());
            reportArea.setCaretPosition(0);
        } catch (IllegalArgumentException exception) {
            reportArea.setText("Ошибка ввода: " + exception.getMessage());
        }
    }

    private String formatReport() {
        int olderThan = spinnerValue(olderThanSpinner);
        int youngerThan = spinnerValue(youngerThanSpinner);
        int minAge = spinnerValue(minAgeSpinner);
        int maxAge = spinnerValue(maxAgeSpinner);
        int minHeight = spinnerValue(minHeightSpinner);
        BeardStyle beardStyle = (BeardStyle) beardStyleCombo.getSelectedItem();
        HairColor hairColor = (HairColor) hairColorCombo.getSelectedItem();
        Integer[] ids = lambdaService.getVikingIdsArray();

        if (minAge > maxAge) {
            throw new IllegalArgumentException("нижняя граница возраста не может быть больше верхней");
        }

        StringBuilder builder = new StringBuilder();

        builder.append("1. Оценка объёма выборки по условиям\n");
        builder.append("Возраст > ").append(olderThan).append(": ")
                .append(lambdaService.countAgeGreaterThan(olderThan)).append('\n');
        builder.append("Возраст < ").append(youngerThan).append(": ")
                .append(lambdaService.countAgeLessThan(youngerThan)).append('\n');
        builder.append("Возраст в диапазоне ").append(minAge).append("..").append(maxAge).append(": ")
                .append(lambdaService.countAgeInRange(minAge, maxAge)).append('\n');
        builder.append("Возраст вне диапазона ").append(minAge).append("..").append(maxAge).append(": ")
                .append(lambdaService.countAgeOutsideRange(minAge, maxAge)).append('\n');
        builder.append("Форма бороды ").append(beardStyle).append(" + цвет волос ").append(hairColor).append(": ")
                .append(lambdaService.countByAppearance(beardStyle, hairColor)).append('\n');
        builder.append("Один или два топора: ").append(lambdaService.countWithOneOrTwoAxes()).append("\n\n");

        builder.append("2. Информация для вывода на экран\n");
        builder.append("Случайный викинг ростом выше ").append(minHeight).append(":\n");
        builder.append(lambdaService.findRandomTallerThan(minHeight)
                        .map(this::formatViking)
                        .orElse("не найден"))
                .append("\n\n");

        builder.append("Все викинги с легендарным снаряжением:\n");
        builder.append(formatVikingList(lambdaService.findWithLegendaryEquipment())).append("\n\n");

        builder.append("Рыжебородые викинги, отсортированные по возрасту:\n");
        builder.append(formatVikingList(lambdaService.findRedBeardedSortedByAge())).append("\n\n");

        builder.append("3. Операции с массивом Integer ID созданных викингов\n");
        builder.append("Массив ID: ").append(Arrays.toString(ids)).append('\n');
        builder.append("Max ID: ")
                .append(lambdaService.findMaxVikingId().map(value -> String.valueOf(value)).orElse("нет данных"))
                .append('\n');
        builder.append("Чётные ID: ").append(lambdaService.findEvenVikingIds()).append('\n');

        return builder.toString();
    }

    private int spinnerValue(JSpinner spinner) {
        return (Integer) spinner.getValue();
    }

    private String formatVikingList(List<Viking> vikings) {
        if (vikings.isEmpty()) {
            return "нет данных";
        }
        return vikings.stream()
                .map(this::formatViking)
                .collect(Collectors.joining("\n"));
    }

    private String formatViking(Viking viking) {
        return "#" + viking.id()
                + " " + viking.name()
                + ", age=" + viking.age()
                + ", height=" + viking.heightCm()
                + ", hair=" + viking.hairColor()
                + ", beard=" + viking.beardStyle()
                + ", equipment=" + formatEquipment(viking.equipment());
    }

    private String formatEquipment(List<EquipmentItem> equipment) {
        return equipment.stream()
                .map(item -> item.name() + " [" + item.quality() + "]")
                .collect(Collectors.joining(", "));
    }
}
