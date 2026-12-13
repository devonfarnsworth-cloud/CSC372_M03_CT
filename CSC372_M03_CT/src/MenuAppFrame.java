import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;

public class MenuAppFrame extends JFrame {
    private static final String LOG_FILE_NAME = "log.txt";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JTextArea textArea;
    private final JMenuItem greenHueItem;
    private final float initialGreenHue;
    private final Color initialGreenColor;
    private final String initialHueLabel;

    public MenuAppFrame() {
        super("CSC372 M03 - Menu UI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        Random random = new Random();
        // Green hue range in HSB: ~0.25 (90 deg) to ~0.42 (151 deg), ~0.333 is pure green (120 deg)
        this.initialGreenHue = 0.25f + random.nextFloat() * 0.17f;
        this.initialGreenColor = Color.getHSBColor(initialGreenHue, 0.55f, 0.85f);
        int hueDegrees = Math.round(initialGreenHue * 360f);
        String hexCode = String.format(Locale.ROOT, "#%02X%02X%02X",
                initialGreenColor.getRed(),
                initialGreenColor.getGreen(),
                initialGreenColor.getBlue());
        this.initialHueLabel = "Hue: " + hueDegrees + " deg (" + hexCode + ")";

        JPanel contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);

        textArea = new JTextArea();
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(textArea);
        contentPane.add(scrollPane, BorderLayout.CENTER);

        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Actions");

        JMenuItem dateTimeItem = new JMenuItem("Print Date and Time");
        JMenuItem writeLogItem = new JMenuItem("Write Text to log.txt");
        greenHueItem = new JMenuItem("Green Background (" + initialHueLabel + ")");
        JMenuItem exitItem = new JMenuItem("Exit");

        dateTimeItem.addActionListener(e -> printDateTime());
        writeLogItem.addActionListener(e -> writeTextToLog());
        greenHueItem.addActionListener(e -> applyInitialGreenHue());
        exitItem.addActionListener(e -> System.exit(0));

        menu.add(dateTimeItem);
        menu.add(writeLogItem);
        menu.add(greenHueItem);
        menu.addSeparator();
        menu.add(exitItem);

        menuBar.add(menu);
        setJMenuBar(menuBar);
    }

    private void printDateTime() {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String line = "Date & Time: " + timestamp;
        textArea.append(line + System.lineSeparator());
        System.out.println(line);
    }

    private void writeTextToLog() {
        String content = textArea.getText();
        if (content == null || content.isEmpty()) {
            String msg = "Warning: Text box is empty. Nothing written to " + LOG_FILE_NAME + ".";
            System.out.println(msg);
            JOptionPane.showMessageDialog(this, msg, "Empty Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE_NAME))) {
            writer.write(content);
            String msg = "Wrote text box contents to " + LOG_FILE_NAME + ".";
            System.out.println(msg);
            JOptionPane.showMessageDialog(this, msg, "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            String err = "Error writing to " + LOG_FILE_NAME + ": " + ex.getMessage();
            System.err.println(err);
            JOptionPane.showMessageDialog(this, err, "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void applyInitialGreenHue() {
        getContentPane().setBackground(initialGreenColor);
        greenHueItem.setText("Green Background (" + initialHueLabel + ")");
        getContentPane().revalidate();
        getContentPane().repaint();
        String msg = "Applied initial random green hue -> " + initialHueLabel;
        System.out.println(msg);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuAppFrame frame = new MenuAppFrame();
            frame.setVisible(true);
        });
    }
}