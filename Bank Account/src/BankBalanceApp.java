import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

class BankAccount {
    private double balance;

    public BankAccount(double initialBalance) {
        this.balance = Math.max(0.0, initialBalance);
    }

    public double getBalance() {
        return balance;
    }

    public boolean deposit(double amount) {
        if (amount <= 0) {
            return false;
        }
        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) {
        if (amount <= 0 || amount > balance) {
            return false;
        }
        balance -= amount;
        return true;
    }
}

public class BankBalanceApp extends JFrame implements ActionListener {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final BankAccount account;
    private final JTextField amountField;
    private final JLabel balanceDisplayLabel;
    private final JLabel statusLabel;
    private final JButton showBalanceButton;
    private final JButton depositButton;
    private final JButton withdrawButton;
    private final JButton exitButton;

    public BankBalanceApp(double initialBalance) {
        super("Bank Balance Application");
        this.account = new BankAccount(initialBalance);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(440, 250);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Panel 1: Balance display panel
        JPanel balancePanel = new JPanel(new GridLayout(2, 1, 4, 4));
        balancePanel.setBorder(BorderFactory.createTitledBorder("Account Balance"));

        balanceDisplayLabel = new JLabel("Click \"Show Balance\" to view balance", SwingConstants.CENTER);
        balanceDisplayLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        statusLabel = new JLabel("Starting balance set. Enter an amount below to transact.", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        balancePanel.add(balanceDisplayLabel);
        balancePanel.add(statusLabel);

        // Panel 2: Amount input panel
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Transaction Amount ($)"));
        amountField = new JTextField(14);
        inputPanel.add(new JLabel("Amount:"));
        inputPanel.add(amountField);

        // Panel 3: Action buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        showBalanceButton = new JButton("Show Balance");
        depositButton = new JButton("Deposit");
        withdrawButton = new JButton("Withdraw");
        exitButton = new JButton("Exit");

        showBalanceButton.addActionListener(this);
        depositButton.addActionListener(this);
        withdrawButton.addActionListener(this);
        exitButton.addActionListener(this);

        buttonPanel.add(showBalanceButton);
        buttonPanel.add(depositButton);
        buttonPanel.add(withdrawButton);
        buttonPanel.add(exitButton);

        add(balancePanel, BorderLayout.NORTH);
        add(inputPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == showBalanceButton) {
            refreshBalancePanel("Current balance displayed.");
        } else if (source == depositButton) {
            Double amount = parseAmount();
            if (amount == null) {
                return;
            }
            if (account.deposit(amount)) {
                amountField.setText("");
                refreshBalancePanel(String.format("Deposited $%.2f.", amount));
            } else {
                statusLabel.setText("Enter a deposit amount greater than $0.00.");
            }
        } else if (source == withdrawButton) {
            Double amount = parseAmount();
            if (amount == null) {
                return;
            }
            if (account.withdraw(amount)) {
                amountField.setText("");
                refreshBalancePanel(String.format("Withdrew $%.2f.", amount));
            } else {
                statusLabel.setText("Invalid withdrawal: check amount or available balance.");
            }
        } else if (source == exitButton) {
            JOptionPane.showMessageDialog(
                this,
                String.format("Final Remaining Balance: $%.2f", account.getBalance()),
                "Session Summary",
                JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
            System.exit(0);
        }
    }

    private Double parseAmount() {
        String rawText = amountField.getText().trim();
        try {
            return Double.parseDouble(rawText);
        } catch (NumberFormatException ex) {
            statusLabel.setText("Please enter a valid numeric dollar amount.");
            return null;
        }
    }

    private void refreshBalancePanel(String message) {
        balanceDisplayLabel.setText(String.format("Balance: $%.2f", account.getBalance()));
        statusLabel.setText(message);
    }

    private static double promptInitialBalance() {
        while (true) {
            String input = JOptionPane.showInputDialog(
                null,
                "Enter starting bank balance ($):",
                "Initial Balance",
                JOptionPane.QUESTION_MESSAGE
            );
            if (input == null) {
                System.exit(0);
            }
            try {
                double value = Double.parseDouble(input.trim());
                if (value >= 0) {
                    return value;
                }
                JOptionPane.showMessageDialog(null, "Starting balance cannot be negative.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Please enter a valid number.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            double startingBalance = promptInitialBalance();
            BankBalanceApp app = new BankBalanceApp(startingBalance);
            app.setVisible(true);
        });
    }
}