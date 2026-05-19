package ru.mephi.vikingdemo.gui;

import ru.mephi.vikingdemo.model.Viking;
import ru.mephi.vikingdemo.service.VikingLambdaService;
import ru.mephi.vikingdemo.service.VikingService;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

public class VikingDesktopFrame extends JFrame {

    private final VikingService vikingService;
    private final VikingLambdaService lambdaService;
    private final VikingTableModel tableModel = new VikingTableModel();

    public VikingDesktopFrame(VikingService vikingService, VikingLambdaService lambdaService) {
        this.vikingService = vikingService;
        this.lambdaService = lambdaService;

        setTitle("Viking Demo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(1150, 470));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel header = new JLabel("Viking Demo", SwingConstants.CENTER);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 18f));
        add(header, BorderLayout.NORTH);

        JTable vikingTable = new JTable(tableModel);
        vikingTable.setRowHeight(28);
        add(new JScrollPane(vikingTable), BorderLayout.CENTER);

        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel createBottomPanel() {
        JButton createButton = new JButton("Create random viking");
        createButton.addActionListener(event -> onCreateViking());

        JSpinner countSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 100, 1));
        JButton generateButton = new JButton("Generate vikings");
        generateButton.addActionListener(event -> onGenerateVikings((Integer) countSpinner.getValue()));

        JButton reportButton = new JButton("Lambda report");
        reportButton.addActionListener(event -> new VikingLambdaReportFrame(lambdaService).setVisible(true));

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(createButton);
        bottomPanel.add(new JLabel("Count:"));
        bottomPanel.add(countSpinner);
        bottomPanel.add(generateButton);
        bottomPanel.add(reportButton);
        return bottomPanel;
    }

    private void onCreateViking() {
        Viking viking = vikingService.createRandomViking();
        tableModel.addViking(viking);
    }

    private void onGenerateVikings(int count) {
        List<Viking> vikings = vikingService.generateRandomVikings(count);
        tableModel.addVikings(vikings);
    }

    public void addNewViking(Viking viking) {
        tableModel.addViking(viking);
    }

    public void addNewVikings(List<Viking> vikings) {
        tableModel.addVikings(vikings);
    }

    public void removeViking(Integer id) {
        tableModel.removeViking(id);
    }

    public void updateViking(Viking viking) {
        tableModel.updateViking(viking);
    }
}
