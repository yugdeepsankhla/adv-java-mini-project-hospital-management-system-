import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Simple Hospital Management System
 * Swing (GUI) + JDBC (MySQL)
 * Modules: Patients (add / view / delete) and Appointments (book / view / cancel)
 */
public class HospitalManagement extends JFrame {

    // ====== CHANGE THESE TO MATCH YOUR MYSQL SETUP ======
    private static final String DB_URL = "jdbc:mysql://localhost:3306/hospital_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "yuvi2710";
    // ====================================================

    // Patient tab components
    private JTextField nameField, ageField, phoneField, diseaseField;
    private JComboBox<String> genderBox;
    private JTable patientTable;
    private DefaultTableModel patientModel;

    // Appointment tab components
    private JTextField apptPatientIdField, apptDoctorField, apptDateField, apptReasonField;
    private JTable apptTable;
    private DefaultTableModel apptModel;

    public HospitalManagement() {
        super("Hospital Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Patients", buildPatientPanel());
        tabs.addTab("Appointments", buildAppointmentPanel());
        add(tabs, BorderLayout.CENTER);

        loadPatients();
        loadAppointments();
    }

    // ------------------------------------------------------------------
    // Database helpers
    // ------------------------------------------------------------------

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Table model where cells cannot be edited directly by the user. */
    private DefaultTableModel newReadOnlyModel() {
        return new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Runs a SELECT and fills the given table model. Column 0 must be the id. */
    private void loadTable(DefaultTableModel model, String sql) {
        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            ResultSetMetaData md = rs.getMetaData();
            int cols = md.getColumnCount();

            Object[] headers = new Object[cols];
            for (int i = 0; i < cols; i++) {
                headers[i] = md.getColumnLabel(i + 1);
            }

            model.setRowCount(0);
            model.setColumnIdentifiers(headers);

            while (rs.next()) {
                Object[] row = new Object[cols];
                for (int i = 0; i < cols; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                model.addRow(row);
            }
        } catch (SQLException ex) {
            showError("Database error while loading data:\n" + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Patient tab
    // ------------------------------------------------------------------

    private JPanel buildPatientPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Form at the top
        JPanel form = new JPanel(new GridLayout(0, 4, 8, 8));
        nameField = new JTextField();
        ageField = new JTextField();
        genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        phoneField = new JTextField();
        diseaseField = new JTextField();

        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Age:"));
        form.add(ageField);
        form.add(new JLabel("Gender:"));
        form.add(genderBox);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Disease:"));
        form.add(diseaseField);

        JButton addBtn = new JButton("Add Patient");
        JButton deleteBtn = new JButton("Delete Selected");
        JButton refreshBtn = new JButton("Refresh");
        JPanel buttons = new JPanel();
        buttons.add(addBtn);
        buttons.add(deleteBtn);
        buttons.add(refreshBtn);

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        // Table in the middle
        patientModel = newReadOnlyModel();
        patientTable = new JTable(patientModel);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(patientTable), BorderLayout.CENTER);

        addBtn.addActionListener(e -> addPatient());
        deleteBtn.addActionListener(e -> deletePatient());
        refreshBtn.addActionListener(e -> loadPatients());

        return panel;
    }

    private void loadPatients() {
        loadTable(patientModel,
                "SELECT id, name, age, gender, phone, disease FROM patients ORDER BY id");
    }

    private void addPatient() {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String phone = phoneField.getText().trim();
        String disease = diseaseField.getText().trim();
        String gender = (String) genderBox.getSelectedItem();

        if (name.isEmpty()) {
            showError("Patient name is required.");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age <= 0 || age > 150) {
                showError("Please enter a valid age (1 to 150).");
                return;
            }
        } catch (NumberFormatException ex) {
            showError("Age must be a number.");
            return;
        }

        String sql = "INSERT INTO patients (name, age, gender, phone, disease) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, phone);
            ps.setString(5, disease);
            ps.executeUpdate();

            showInfo("Patient added successfully.");
            clearPatientForm();
            loadPatients();
            loadAppointments(); // so the appointments table stays in sync with patient names
        } catch (SQLException ex) {
            showError("Could not add patient:\n" + ex.getMessage());
        }
    }

    private void clearPatientForm() {
        nameField.setText("");
        ageField.setText("");
        phoneField.setText("");
        diseaseField.setText("");
        genderBox.setSelectedIndex(0);
    }

    private void deletePatient() {
        int row = patientTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a patient in the table first.");
            return;
        }

        int id = (Integer) patientModel.getValueAt(row, 0);
        String name = String.valueOf(patientModel.getValueAt(row, 1));

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete patient " + name + " and all their appointments?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM patients WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();

            showInfo("Patient deleted.");
            loadPatients();
            loadAppointments();
        } catch (SQLException ex) {
            showError("Could not delete patient:\n" + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Appointment tab
    // ------------------------------------------------------------------

    private JPanel buildAppointmentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 8));
        apptPatientIdField = new JTextField();
        apptDoctorField = new JTextField();
        apptDateField = new JTextField("yyyy-mm-dd");
        apptReasonField = new JTextField();

        form.add(new JLabel("Patient ID:"));
        form.add(apptPatientIdField);
        form.add(new JLabel("Doctor name:"));
        form.add(apptDoctorField);
        form.add(new JLabel("Date (yyyy-mm-dd):"));
        form.add(apptDateField);
        form.add(new JLabel("Reason:"));
        form.add(apptReasonField);

        JButton bookBtn = new JButton("Book Appointment");
        JButton cancelBtn = new JButton("Cancel Selected");
        JButton refreshBtn = new JButton("Refresh");
        JPanel buttons = new JPanel();
        buttons.add(bookBtn);
        buttons.add(cancelBtn);
        buttons.add(refreshBtn);

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        apptModel = newReadOnlyModel();
        apptTable = new JTable(apptModel);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(apptTable), BorderLayout.CENTER);

        bookBtn.addActionListener(e -> bookAppointment());
        cancelBtn.addActionListener(e -> cancelAppointment());
        refreshBtn.addActionListener(e -> loadAppointments());

        return panel;
    }

    private void loadAppointments() {
        loadTable(apptModel,
                "SELECT a.id, p.name AS patient, a.doctor, a.appt_date AS date, a.reason "
              + "FROM appointments a JOIN patients p ON a.patient_id = p.id "
              + "ORDER BY a.appt_date, a.id");
    }

    private void bookAppointment() {
        String patientIdText = apptPatientIdField.getText().trim();
        String doctor = apptDoctorField.getText().trim();
        String dateText = apptDateField.getText().trim();
        String reason = apptReasonField.getText().trim();

        if (patientIdText.isEmpty() || doctor.isEmpty() || dateText.isEmpty()) {
            showError("Patient ID, doctor name and date are required.");
            return;
        }

        int patientId;
        try {
            patientId = Integer.parseInt(patientIdText);
        } catch (NumberFormatException ex) {
            showError("Patient ID must be a number (see the Patients tab).");
            return;
        }

        java.sql.Date date;
        try {
            date = java.sql.Date.valueOf(dateText);
        } catch (IllegalArgumentException ex) {
            showError("Date must be in the format yyyy-mm-dd, for example 2026-12-15.");
            return;
        }

        String sql = "INSERT INTO appointments (patient_id, doctor, appt_date, reason) VALUES (?, ?, ?, ?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patientId);
            ps.setString(2, doctor);
            ps.setDate(3, date);
            ps.setString(4, reason);
            ps.executeUpdate();

            showInfo("Appointment booked.");
            apptPatientIdField.setText("");
            apptDoctorField.setText("");
            apptDateField.setText("yyyy-mm-dd");
            apptReasonField.setText("");
            loadAppointments();
        } catch (SQLException ex) {
            // Most common cause: the patient ID does not exist.
            showError("Could not book appointment. Check that the Patient ID exists.\n" + ex.getMessage());
        }
    }

    private void cancelAppointment() {
        int row = apptTable.getSelectedRow();
        if (row == -1) {
            showError("Please select an appointment in the table first.");
            return;
        }

        int id = (Integer) apptModel.getValueAt(row, 0);

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM appointments WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();

            showInfo("Appointment cancelled.");
            loadAppointments();
        } catch (SQLException ex) {
            showError("Could not cancel appointment:\n" + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Main
    // ------------------------------------------------------------------

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(null,
                    "MySQL driver not found.\nAdd mysql-connector-j jar to the classpath.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> new HospitalManagement().setVisible(true));
    }
}
