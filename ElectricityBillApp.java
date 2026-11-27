import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ElectricityBillApp extends JFrame implements ActionListener {

    private JTextField txtName, txtAccount, txtPrevious, txtCurrent;
    private JComboBox<String> cmbType;
    private JTextArea txtResult;
    private JButton btnCompute, btnClear, btnExit;

    // Rates per kWh (Residential slabs)
    private static final double RATE_1 = 5.00;   // first 100 units
    private static final double RATE_2 = 7.00;   // next 100 units
    private static final double RATE_3 = 9.00;   // next 100 units
    private static final double RATE_4 = 11.00;  // above 300 units
    private static final double COMMERCIAL_MULTIPLIER = 1.5;
    private static final double FIXED_CHARGE = 50.00;
    private static final double TAX_RATE = 0.12;

    public ElectricityBillApp() {
        setTitle("Electricity Bill Application");
        setSize(450, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Title
        JLabel title = new JLabel("ELECTRICITY BILL CALCULATOR", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        add(title, BorderLayout.NORTH);

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 8, 8));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        txtName = new JTextField();
        txtAccount = new JTextField();
        txtPrevious = new JTextField();
        txtCurrent = new JTextField();
        cmbType = new JComboBox<>(new String[]{"Residential", "Commercial"});

        inputPanel.add(new JLabel("Customer Name:"));
        inputPanel.add(txtName);
        inputPanel.add(new JLabel("Account Number:"));
        inputPanel.add(txtAccount);
        inputPanel.add(new JLabel("Previous Reading (kWh):"));
        inputPanel.add(txtPrevious);
        inputPanel.add(new JLabel("Current Reading (kWh):"));
        inputPanel.add(txtCurrent);
        inputPanel.add(new JLabel("Customer Type:"));
        inputPanel.add(cmbType);

        btnCompute = new JButton("Compute");
        btnClear = new JButton("Clear");
        inputPanel.add(btnCompute);
        inputPanel.add(btnClear);

        // Result area
        txtResult = new JTextArea(12, 30);
        txtResult.setEditable(false);
        txtResult.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(txtResult);
        scroll.setBorder(BorderFactory.createTitledBorder("Bill Details"));

        JPanel center = new JPanel(new BorderLayout());
        center.add(inputPanel, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        center.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        add(center, BorderLayout.CENTER);

        // Bottom panel
        btnExit = new JButton("Exit");
        JPanel bottom = new JPanel();
        bottom.add(btnExit);
        add(bottom, BorderLayout.SOUTH);

        btnCompute.addActionListener(this);
        btnClear.addActionListener(this);
        btnExit.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCompute) {
            computeBill();
        } else if (e.getSource() == btnClear) {
            clearFields();
        } else if (e.getSource() == btnExit) {
            System.exit(0);
        }
    }

    private void computeBill() {
        String name = txtName.getText().trim();
        String account = txtAccount.getText().trim();

        if (name.isEmpty() || account.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter customer name and account number.",
                    "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double previous, current;
        try {
            previous = Double.parseDouble(txtPrevious.getText().trim());
            current = Double.parseDouble(txtCurrent.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Readings must be valid numbers.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (previous < 0 || current < 0) {
            JOptionPane.showMessageDialog(this, "Readings cannot be negative.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (current < previous) {
            JOptionPane.showMessageDialog(this, "Current reading must not be less than previous reading.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double units = current - previous;
        String type = (String) cmbType.getSelectedItem();

        double energyCharge = calculateEnergyCharge(units);
        if (type.equals("Commercial")) {
            energyCharge *= COMMERCIAL_MULTIPLIER;
        }

        double subtotal = energyCharge + FIXED_CHARGE;
        double tax = subtotal * TAX_RATE;
        double total = subtotal + tax;

        StringBuilder sb = new StringBuilder();
        sb.append("==============================\n");
        sb.append("     ELECTRICITY BILL\n");
        sb.append("==============================\n");
        sb.append(String.format("Customer Name : %s%n", name));
        sb.append(String.format("Account No.   : %s%n", account));
        sb.append(String.format("Customer Type : %s%n", type));
        sb.append("------------------------------\n");
        sb.append(String.format("Previous Read : %.2f kWh%n", previous));
        sb.append(String.format("Current Read  : %.2f kWh%n", current));
        sb.append(String.format("Units Used    : %.2f kWh%n", units));
        sb.append("------------------------------\n");
        sb.append(String.format("Energy Charge : %10.2f%n", energyCharge));
        sb.append(String.format("Fixed Charge  : %10.2f%n", FIXED_CHARGE));
        sb.append(String.format("Tax (12%%)     : %10.2f%n", tax));
        sb.append("------------------------------\n");
        sb.append(String.format("TOTAL BILL    : %10.2f%n", total));
        sb.append("==============================\n");

        txtResult.setText(sb.toString());
    }

    private double calculateEnergyCharge(double units) {
        double charge = 0;
        if (units <= 100) {
            charge = units * RATE_1;
        } else if (units <= 200) {
            charge = (100 * RATE_1) + (units - 100) * RATE_2;
        } else if (units <= 300) {
            charge = (100 * RATE_1) + (100 * RATE_2) + (units - 200) * RATE_3;
        } else {
            charge = (100 * RATE_1) + (100 * RATE_2) + (100 * RATE_3) + (units - 300) * RATE_4;
        }
        return charge;
    }

    private void clearFields() {
        txtName.setText("");
        txtAccount.setText("");
        txtPrevious.setText("");
        txtCurrent.setText("");
        cmbType.setSelectedIndex(0);
        txtResult.setText("");
        txtName.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ElectricityBillApp().setVisible(true));
    }
}
