import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class BusTicketBooking {

    private JPanel mainPanel;
    private JTextField nameField, phoneField, dateField, seatField;
    private JComboBox<String> sourceBox, destBox, busBox;
    private JLabel fareLabel;
    private DefaultTableModel model;
    private int ticketCounter = 1;

    private static final String[] CITIES = {
            "Select City", "Pune", "Mumbai", "Nashik", "Satara", "Kolhapur"};
    private static final String[] BUS_TYPES = {
            "Select Bus Type", "AC Sleeper", "AC Seater", "Non-AC Seater"};

    public BusTicketBooking() {
        JPanel form = new JPanel(new GridLayout(9, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        nameField = new JTextField();
        phoneField = new JTextField();
        dateField = new JTextField();
        seatField = new JTextField();
        sourceBox = new JComboBox<>(CITIES);
        destBox = new JComboBox<>(CITIES);
        busBox = new JComboBox<>(BUS_TYPES);
        fareLabel = new JLabel("Rs. 0");
        fareLabel.setFont(fareLabel.getFont().deriveFont(Font.BOLD));

        busBox.addActionListener(e -> updateFare());

        form.add(new JLabel("Passenger Name:"));
        form.add(nameField);
        form.add(new JLabel("Phone Number:"));
        form.add(phoneField);
        form.add(new JLabel("Source:"));
        form.add(sourceBox);
        form.add(new JLabel("Destination:"));
        form.add(destBox);
        form.add(new JLabel("Travel Date (dd-mm-yyyy):"));
        form.add(dateField);
        form.add(new JLabel("Bus Type:"));
        form.add(busBox);
        form.add(new JLabel("Seat Number (1-40):"));
        form.add(seatField);
        form.add(new JLabel("Fare:"));
        form.add(fareLabel);

        JButton bookButton = new JButton("Book Ticket");
        JButton resetButton = new JButton("Reset");
        form.add(bookButton);
        form.add(resetButton);

        model = new DefaultTableModel(
                new String[]{"Ticket No", "Passenger", "Phone", "Source", "Destination",
                        "Date", "Bus Type", "Seat", "Fare (Rs.)"}, 0);
        JTable table = new JTable(model);
        JScrollPane tableScroll = new JScrollPane(table);

        bookButton.addActionListener(e -> bookTicket());
        resetButton.addActionListener(e -> resetForm());

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(form, BorderLayout.NORTH);
        mainPanel.add(tableScroll, BorderLayout.CENTER);
    }

    public JPanel getPanel() {
        return mainPanel;
    }

    private int getFare(String bus) {
        switch (bus) {
            case "AC Sleeper":    return 1200;
            case "AC Seater":     return 800;
            case "Non-AC Seater": return 500;
            default:              return 0;
        }
    }

    private void updateFare() {
        fareLabel.setText("Rs. " + getFare((String) busBox.getSelectedItem()));
    }

    private void bookTicket() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String date = dateField.getText().trim();
        String seatText = seatField.getText().trim();
        String source = (String) sourceBox.getSelectedItem();
        String dest = (String) destBox.getSelectedItem();
        String bus = (String) busBox.getSelectedItem();

        if (name.isEmpty() || phone.isEmpty() || date.isEmpty() || seatText.isEmpty()
                || "Select City".equals(source) || "Select City".equals(dest)
                || "Select Bus Type".equals(bus)) {
            JOptionPane.showMessageDialog(mainPanel, "Please fill all fields.");
            return;
        }

        if (!phone.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(mainPanel, "Phone number must be 10 digits.");
            return;
        }

        if (!date.matches("\\d{2}-\\d{2}-\\d{4}")) {
            JOptionPane.showMessageDialog(mainPanel, "Date must be in dd-mm-yyyy format.");
            return;
        }

        if (source.equals(dest)) {
            JOptionPane.showMessageDialog(mainPanel, "Source and destination cannot be same.");
            return;
        }

        int seat;
        try {
            seat = Integer.parseInt(seatText);
        } catch (NumberFormatException ex) {
            seat = -1;
        }
        if (seat < 1 || seat > 40) {
            JOptionPane.showMessageDialog(mainPanel, "Seat number must be between 1 and 40.");
            return;
        }

        for (int i = 0; i < model.getRowCount(); i++) {
            if (date.equals(model.getValueAt(i, 5).toString())
                    && String.valueOf(seat).equals(model.getValueAt(i, 7).toString())) {
                JOptionPane.showMessageDialog(mainPanel, "This seat is already booked for that date.");
                return;
            }
        }

        int fare = getFare(bus);
        String ticketNo = String.format("BT%03d", ticketCounter++);
        model.addRow(new Object[]{ticketNo, name, phone, source, dest, date, bus, seat, fare});

        JOptionPane.showMessageDialog(mainPanel,
                "Ticket booked successfully!\nTicket No: " + ticketNo);
        resetForm();
    }

    private void resetForm() {
        nameField.setText("");
        phoneField.setText("");
        dateField.setText("");
        seatField.setText("");
        sourceBox.setSelectedIndex(0);
        destBox.setSelectedIndex(0);
        busBox.setSelectedIndex(0);
        updateFare();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Bus Ticket Booking System");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new BusTicketBooking().getPanel());
            frame.setSize(900, 520);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
