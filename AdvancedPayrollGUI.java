import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.DecimalFormat;
import java.util.*;

// Abstract Employee class
abstract class Employee {
    protected int id;
    protected String name;
    protected double baseSalary;
    protected double bonus;
    protected double deductions;
    protected double hra, da, ta, ma;
    protected double grossSalary;
    protected double netSalary;

    public Employee(int id, String name, double baseSalary, double bonus, double deductions) {
        this.id = id;
        this.name = name;
        this.baseSalary = baseSalary;
        this.bonus = bonus;
        this.deductions = deductions;
    }

    public abstract void calculateSalary(double hraPercent, double daPercent, double taPercent, double maPercent);

    public int getId() { return id; }
    public String getName() { return name; }
    public double getBaseSalary() { return baseSalary; }
    public double getBonus() { return bonus; }
    public double getDeductions() { return deductions; }
    public double getHra() { return hra; }
    public double getDa() { return da; }
    public double getTa() { return ta; }
    public double getMa() { return ma; }
    public double getGrossSalary() { return grossSalary; }
    public double getNetSalary() { return netSalary; }
    public void setName(String name) { this.name = name; }
    public void setBaseSalary(double baseSalary) { this.baseSalary = baseSalary; }
    public void setBonus(double bonus) { this.bonus = bonus; }
    public void setDeductions(double deductions) { this.deductions = deductions; }

    public abstract String getRole();

    public void exportPayslip(String currencySymbol) throws IOException {
        String filename = "Payslip_" + id + ".txt";
        DecimalFormat df = new DecimalFormat("#,##0.00");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            bw.write("=== PAYSLIP ===\n");
            bw.write("Employee ID: " + id + "\n");
            bw.write("Name: " + name + "\n");
            bw.write("Role: " + getRole() + "\n");
            bw.write("Base Salary: " + currencySymbol + df.format(baseSalary) + "\n");
            bw.write("HRA: " + currencySymbol + df.format(hra) + "\n");
            bw.write("DA: " + currencySymbol + df.format(da) + "\n");
            bw.write("TA: " + currencySymbol + df.format(ta) + "\n");
            bw.write("MA: " + currencySymbol + df.format(ma) + "\n");
            bw.write("Bonus: " + currencySymbol + df.format(bonus) + "\n");
            bw.write("Deductions: " + currencySymbol + df.format(deductions) + "\n");
            bw.write("Gross Salary: " + currencySymbol + df.format(grossSalary) + "\n");
            bw.write("Net Salary: " + currencySymbol + df.format(netSalary) + "\n");
            bw.write("=================\n");
        }
    }
}

class Manager extends Employee {
    public Manager(int id, String name, double baseSalary, double bonus, double deductions) {
        super(id, name, baseSalary, bonus, deductions);
    }

    @Override
    public void calculateSalary(double hraPercent, double daPercent, double taPercent, double maPercent) {
        hra = baseSalary * hraPercent / 100;
        da = baseSalary * daPercent / 100;
        ta = baseSalary * taPercent / 100;
        ma = baseSalary * maPercent / 100;
        grossSalary = baseSalary + hra + da + ta + ma + bonus;
        netSalary = grossSalary - deductions;
    }

    @Override
    public String getRole() {
        return "Manager";
    }
}

class NonManager extends Employee {
    public NonManager(int id, String name, double baseSalary, double bonus, double deductions) {
        super(id, name, baseSalary, bonus, deductions);
    }

    @Override
    public void calculateSalary(double hraPercent, double daPercent, double taPercent, double maPercent) {
        hra = baseSalary * hraPercent / 100;
        da = baseSalary * daPercent / 100;
        ta = baseSalary * taPercent / 100;
        ma = baseSalary * maPercent / 100;
        grossSalary = baseSalary + hra + da + ta + ma + bonus;
        netSalary = grossSalary - deductions;
    }

    @Override
    public String getRole() {
        return "Non-Manager";
    }
}

public class AdvancedPayrollGUI extends JFrame {
    private final java.util.List<Employee> employees = new ArrayList<>();

    private JTextField txtId, txtName, txtBaseSalary, txtBonus, txtDeductions, txtSearch;
    private JRadioButton rbManager, rbNonManager;
    private JButton btnAdd, btnExportPayslip, btnExportAll, btnSearch, btnShowAll;
    private JTable tblEmployees;
    private DefaultTableModel dtm;
    private JSlider sldHRA, sldDA, sldTA, sldMA;
    private JLabel lblTotalPayroll, lblHRAVal, lblDAVal, lblTAVal, lblMAVal;
    private JComboBox<String> currencySelector;
    private String currencySymbol = "$";

    private double hraPercent = 15;
    private double daPercent = 10;
    private double taPercent = 5;
    private double maPercent = 3;

    public AdvancedPayrollGUI() {
        setTitle("Advanced Payroll System");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        initComponents();
        wireEvents();
    }

    private void initComponents() {
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Employee Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Employee ID:"), gbc);
        gbc.gridx = 1;
        txtId = new JTextField(15);
        formPanel.add(txtId, gbc);

        gbc.gridx = 0;
        gbc.gridy = ++row;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        txtName = new JTextField(15);
        formPanel.add(txtName, gbc);

        gbc.gridx = 0;
        gbc.gridy = ++row;
        formPanel.add(new JLabel("Base Salary:"), gbc);
        gbc.gridx = 1;
        txtBaseSalary = new JTextField(15);
        formPanel.add(txtBaseSalary, gbc);

        gbc.gridx = 0;
        gbc.gridy = ++row;
        formPanel.add(new JLabel("Bonus:"), gbc);
        gbc.gridx = 1;
        txtBonus = new JTextField(15);
        formPanel.add(txtBonus, gbc);

        gbc.gridx = 0;
        gbc.gridy = ++row;
        formPanel.add(new JLabel("Deductions:"), gbc);
        gbc.gridx = 1;
        txtDeductions = new JTextField(15);
        formPanel.add(txtDeductions, gbc);

        gbc.gridx = 0;
        gbc.gridy = ++row;
        formPanel.add(new JLabel("Currency:"), gbc);
        gbc.gridx = 1;
        String[] currencies = {"$", "₹", "€", "£", "¥"};
        currencySelector = new JComboBox<>(currencies);
        formPanel.add(currencySelector, gbc);

        gbc.gridx = 0;
        gbc.gridy = ++row;
        formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ButtonGroup bg = new ButtonGroup();
        rbManager = new JRadioButton("Manager");
        rbNonManager = new JRadioButton("Non-Manager");
        rbNonManager.setSelected(true);
        bg.add(rbManager);
        bg.add(rbNonManager);
        rolePanel.add(rbManager);
        rolePanel.add(rbNonManager);
        formPanel.add(rolePanel, gbc);

        gbc.gridx = 0;
        gbc.gridy = ++row;
        btnAdd = new JButton("Add Employee");
        formPanel.add(btnAdd, gbc);

        leftPanel.add(formPanel, BorderLayout.NORTH);

        JPanel sliderPanel = new JPanel(new GridLayout(4, 3, 10, 10));
        sliderPanel.setBorder(BorderFactory.createTitledBorder("Dynamic Allowance Percentages (%)"));

        sliderPanel.add(new JLabel("HRA %"));
        sldHRA = new JSlider(0, 50, (int) hraPercent);
        sldHRA.setMajorTickSpacing(10);
        sldHRA.setPaintTicks(true);
        sldHRA.setPaintLabels(true);
        sliderPanel.add(sldHRA);
        lblHRAVal = new JLabel(String.format("%.0f%%", hraPercent));
        sliderPanel.add(lblHRAVal);

        sliderPanel.add(new JLabel("DA %"));
        sldDA = new JSlider(0, 50, (int) daPercent);
        sldDA.setMajorTickSpacing(10);
        sldDA.setPaintTicks(true);
        sldDA.setPaintLabels(true);
        sliderPanel.add(sldDA);
        lblDAVal = new JLabel(String.format("%.0f%%", daPercent));
        sliderPanel.add(lblDAVal);

        sliderPanel.add(new JLabel("TA %"));
        sldTA = new JSlider(0, 50, (int) taPercent);
        sldTA.setMajorTickSpacing(10);
        sldTA.setPaintTicks(true);
        sldTA.setPaintLabels(true);
        sliderPanel.add(sldTA);
        lblTAVal = new JLabel(String.format("%.0f%%", taPercent));
        sliderPanel.add(lblTAVal);

        sliderPanel.add(new JLabel("MA %"));
        sldMA = new JSlider(0, 50, (int) maPercent);
        sldMA.setMajorTickSpacing(10);
        sldMA.setPaintTicks(true);
        sldMA.setPaintLabels(true);
        sliderPanel.add(sldMA);
        lblMAVal = new JLabel(String.format("%.0f%%", maPercent));
        sliderPanel.add(lblMAVal);

        leftPanel.add(sliderPanel, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);

        String[] columns = {"ID", "Name", "Role", "Base Salary", "HRA", "DA", "TA", "MA", "Bonus", "Deductions", "Gross", "Net"};
        dtm = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblEmployees = new JTable(dtm);
        tblEmployees.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblEmployees.setAutoCreateRowSorter(true);
        JScrollPane scrollPane = new JScrollPane(tblEmployees);

        tblEmployees.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? new Color(240, 248, 255) : Color.WHITE);
                }

                if (column >= 3) {
                    c.setForeground(Color.BLACK);
                    if (column == 9) { // Deductions
                        try {
                            String valStr = value.toString().replace(currencySymbol, "").replaceAll(",", "").trim();
                            double val = Double.parseDouble(valStr);
                            if (val > 0) c.setForeground(Color.RED);
                        } catch (Exception e) {
                            // ignore
                        }
                    } else if (column == 11) { // Net Salary
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                        c.setForeground(new Color(0, 128, 0));
                    }
                } else {
                    c.setForeground(Color.BLACK);
                    c.setFont(c.getFont().deriveFont(Font.PLAIN));
                }

                return c;
            }
        });

        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JLabel lblSearch = new JLabel("Search by ID:");
        txtSearch = new JTextField(10);
        btnSearch = new JButton("Search");
        btnShowAll = new JButton("Show All");
        btnExportPayslip = new JButton("Export Selected Payslip");
        btnExportAll = new JButton("Export All Payslips");
        lblTotalPayroll = new JLabel("Total Payroll Expense: 0.00");
        lblTotalPayroll.setFont(new Font("Arial", Font.BOLD, 14));
        lblTotalPayroll.setForeground(new Color(0, 0, 128));

        bottomPanel.add(lblSearch);
        bottomPanel.add(txtSearch);
        bottomPanel.add(btnSearch);
        bottomPanel.add(btnShowAll);
        bottomPanel.add(btnExportPayslip);
        bottomPanel.add(btnExportAll);
        bottomPanel.add(Box.createHorizontalStrut(30));
        bottomPanel.add(lblTotalPayroll);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void wireEvents() {
        currencySelector.addActionListener(e -> {
            currencySymbol = (String) currencySelector.getSelectedItem();
            refreshTable();
        });

        btnAdd.addActionListener(e -> {
            if (validateInputs()) {
                int id = Integer.parseInt(txtId.getText().trim());
                if (findEmployeeById(id) != null) {
                    showMessage("Employee ID already exists.");
                    return;
                }
                addEmployee();
                clearForm();
                refreshTable();
            }
        });

        btnSearch.addActionListener(e -> {
            String text = txtSearch.getText().trim();
            if (text.isEmpty()) {
                refreshTable();
                return;
            }
            try {
                int id = Integer.parseInt(text);
                Employee emp = findEmployeeById(id);
                if (emp != null) {
                    showEmployeeInTable(emp);
                } else {
                    showMessage("Employee not found.");
                }
            } catch (NumberFormatException ex) {
                showMessage("Invalid ID input.");
            }
        });

        btnShowAll.addActionListener(e -> {
            refreshTable();
            txtSearch.setText("");
        });

        btnExportPayslip.addActionListener(e -> {
            int viewRow = tblEmployees.getSelectedRow();
            if (viewRow < 0) {
                showMessage("Select employee to export payslip.");
                return;
            }
            Employee emp = employees.get(tblEmployees.convertRowIndexToModel(viewRow));
            try {
                emp.exportPayslip(currencySymbol);
                showMessage("Payslip exported for " + emp.getName());
            } catch (IOException ex) {
                showMessage("Error exporting payslip.");
            }
        });

        btnExportAll.addActionListener(e -> {
            if (employees.isEmpty()) {
                showMessage("No employees to export.");
                return;
            }
            int count = 0;
            for (Employee emp : employees) {
                try {
                    emp.exportPayslip(currencySymbol);
                    count++;
                } catch (IOException ex) {
                    // ignore and continue
                }
            }
            showMessage(count + " payslips exported.");
        });

        ChangeListener sliderListener = e -> {
            hraPercent = sldHRA.getValue();
            daPercent = sldDA.getValue();
            taPercent = sldTA.getValue();
            maPercent = sldMA.getValue();
            lblHRAVal.setText(hraPercent + "%");
            lblDAVal.setText(daPercent + "%");
            lblTAVal.setText(taPercent + "%");
            lblMAVal.setText(maPercent + "%");
            recalcSalaries();
            refreshTable();
        };

        sldHRA.addChangeListener(sliderListener);
        sldDA.addChangeListener(sliderListener);
        sldTA.addChangeListener(sliderListener);
        sldMA.addChangeListener(sliderListener);
    }

    private void addEmployee() {
        int id = Integer.parseInt(txtId.getText().trim());
        String name = txtName.getText().trim();
        double baseSalary = Double.parseDouble(txtBaseSalary.getText().trim());
        double bonus = Double.parseDouble(txtBonus.getText().trim());
        double deductions = Double.parseDouble(txtDeductions.getText().trim());
        Employee emp;
        if (rbManager.isSelected()) {
            emp = new Manager(id, name, baseSalary, bonus, deductions);
        } else {
            emp = new NonManager(id, name, baseSalary, bonus, deductions);
        }
        emp.calculateSalary(hraPercent, daPercent, taPercent, maPercent);
        employees.add(emp);
    }

    private void refreshTable() {
        dtm.setRowCount(0);
        double totalPayroll = 0;
        DecimalFormat df = new DecimalFormat("#,##0.00");
        for (Employee emp : employees) {
            Object[] row = new Object[]{
                    emp.getId(), emp.getName(), emp.getRole(),
                    currencySymbol + df.format(emp.getBaseSalary()),
                    currencySymbol + df.format(emp.getHra()),
                    currencySymbol + df.format(emp.getDa()),
                    currencySymbol + df.format(emp.getTa()),
                    currencySymbol + df.format(emp.getMa()),
                    currencySymbol + df.format(emp.getBonus()),
                    currencySymbol + df.format(emp.getDeductions()),
                    currencySymbol + df.format(emp.getGrossSalary()),
                    currencySymbol + df.format(emp.getNetSalary())
            };
            dtm.addRow(row);
            totalPayroll += emp.getNetSalary();
        }
        lblTotalPayroll.setText(String.format("<html><b><span style='color:blue;'>Total Payroll Expense: %s%s</span></b></html>", currencySymbol, df.format(totalPayroll)));
    }

    private void showEmployeeInTable(Employee emp) {
        dtm.setRowCount(0);
        DecimalFormat df = new DecimalFormat("#,##0.00");
        Object[] row = new Object[]{
                emp.getId(), emp.getName(), emp.getRole(),
                currencySymbol + df.format(emp.getBaseSalary()),
                currencySymbol + df.format(emp.getHra()),
                currencySymbol + df.format(emp.getDa()),
                currencySymbol + df.format(emp.getTa()),
                currencySymbol + df.format(emp.getMa()),
                currencySymbol + df.format(emp.getBonus()),
                currencySymbol + df.format(emp.getDeductions()),
                currencySymbol + df.format(emp.getGrossSalary()),
                currencySymbol + df.format(emp.getNetSalary())
        };
        dtm.addRow(row);
        lblTotalPayroll.setText(String.format("Showing 1 employee. Cancel search to see all."));
    }

    private Employee findEmployeeById(int id) {
        for (Employee emp : employees) {
            if (emp.getId() == id) return emp;
        }
        return null;
    }

    private boolean validateInputs() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            if (id <= 0) {
                showMessage("ID must be positive integer.");
                return false;
            }
            if (txtName.getText().trim().isEmpty()) {
                showMessage("Name is required.");
                return false;
            }
            double base = Double.parseDouble(txtBaseSalary.getText().trim());
            if (base < 0) {
                showMessage("Base salary must be non-negative.");
                return false;
            }
            double bonus = Double.parseDouble(txtBonus.getText().trim());
            if (bonus < 0) {
                showMessage("Bonus must be non-negative.");
                return false;
            }
            double deductions = Double.parseDouble(txtDeductions.getText().trim());
            if (deductions < 0) {
                showMessage("Deductions must be non-negative.");
                return false;
            }
            if (!rbManager.isSelected() && !rbNonManager.isSelected()) {
                showMessage("Select role: Manager or Non-Manager.");
                return false;
            }
            if (currencySelector.getSelectedItem() == null) {
                showMessage("Select a currency.");
                return false;
            }
            return true;
        } catch (NumberFormatException ex) {
            showMessage("Enter valid numeric values.");
            return false;
        }
    }

    private void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    private void recalcSalaries() {
        for (Employee emp : employees) {
            emp.calculateSalary(hraPercent, daPercent, taPercent, maPercent);
        }
    }

    private void clearForm() {
    txtId.setText("");
    txtName.setText("");
    txtBaseSalary.setText("");
    txtBonus.setText("");
    txtDeductions.setText("");
    rbNonManager.setSelected(true);
    // Remove selectedRow assignment entirely since it's unused now
}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AdvancedPayrollGUI gui = new AdvancedPayrollGUI();
            gui.setVisible(true);
        });
    }
}
