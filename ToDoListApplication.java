import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * To-Do List Application
 * A simple Java Swing GUI application with task creation, completion,
 * deletion, searching, filtering and local file storage.
 */
public class ToDoListApplication extends JFrame {
    private static final Color PURPLE = new Color(104, 76, 190);
    private static final Color LIGHT_PURPLE = new Color(242, 238, 252);
    private static final Color DARK = new Color(43, 39, 55);
    private static final Color MUTED = new Color(115, 109, 128);
    private static final String DATA_FILE = "tasks.dat";

    private final List<Task> tasks = new ArrayList<Task>();
    private final TaskTableModel tableModel = new TaskTableModel();
    private JTable taskTable;
    private JTextField searchField;
    private JComboBox<String> filterBox;
    private JLabel totalLabel;
    private JLabel pendingLabel;
    private JLabel completedLabel;

    public ToDoListApplication() {
        super("My To-Do List");
        loadTasks();
        buildWindow();
        refreshTable();
    }

    private void buildWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(940, 620);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(249, 248, 252));
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PURPLE);
        header.setBorder(new EmptyBorder(22, 28, 22, 28));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("My To-Do List");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        JLabel subtitle = new JLabel("Plan your day. One task at a time.");
        subtitle.setForeground(new Color(232, 225, 250));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JButton addButton = new JButton("+  Add New Task");
        styleButton(addButton, Color.WHITE, PURPLE);
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> showAddTaskDialog());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(addButton, BorderLayout.EAST);
        return header;
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(20, 28, 16, 28));

        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        totalLabel = new JLabel("0");
        pendingLabel = new JLabel("0");
        completedLabel = new JLabel("0");
        stats.add(createStatCard("TOTAL TASKS", totalLabel, PURPLE));
        stats.add(createStatCard("PENDING", pendingLabel, new Color(210, 135, 55)));
        stats.add(createStatCard("COMPLETED", completedLabel, new Color(50, 155, 112)));

        JPanel listPanel = new JPanel(new BorderLayout(0, 12));
        listPanel.setBackground(Color.WHITE);
        listPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(231, 227, 239)),
                new EmptyBorder(16, 16, 16, 16)));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        JLabel sectionTitle = new JLabel("Your Tasks");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        sectionTitle.setForeground(DARK);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        searchField = new JTextField(15);
        searchField.setToolTipText("Search tasks");
        searchField.setPreferredSize(new Dimension(170, 32));
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { refreshTable(); }
        });
        filterBox = new JComboBox<String>(new String[] {"All Tasks", "Pending", "Completed"});
        filterBox.addActionListener(e -> refreshTable());
        controls.add(new JLabel("Search:"));
        controls.add(searchField);
        controls.add(filterBox);
        toolbar.add(sectionTitle, BorderLayout.WEST);
        toolbar.add(controls, BorderLayout.EAST);

        taskTable = new JTable(tableModel);
        taskTable.setRowHeight(38);
        taskTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        taskTable.setForeground(DARK);
        taskTable.setGridColor(new Color(239, 236, 244));
        taskTable.setShowVerticalLines(false);
        taskTable.setSelectionBackground(LIGHT_PURPLE);
        taskTable.setSelectionForeground(DARK);
        taskTable.setFillsViewportHeight(true);
        taskTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        taskTable.getTableHeader().setForeground(MUTED);
        taskTable.getTableHeader().setBackground(new Color(250, 249, 252));
        taskTable.getTableHeader().setReorderingAllowed(false);
        taskTable.getColumnModel().getColumn(0).setPreferredWidth(290);
        taskTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        taskTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        taskTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        taskTable.getColumnModel().getColumn(4).setPreferredWidth(110);
        taskTable.getColumnModel().getColumn(2).setCellRenderer(new PriorityRenderer());
        taskTable.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());

        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(239, 236, 244)));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton completeButton = new JButton("Mark Complete");
        JButton deleteButton = new JButton("Delete Selected");
        styleButton(completeButton, LIGHT_PURPLE, PURPLE);
        styleButton(deleteButton, new Color(253, 239, 240), new Color(185, 65, 75));
        completeButton.addActionListener(e -> markSelectedComplete());
        deleteButton.addActionListener(e -> deleteSelectedTask());
        actions.add(completeButton);
        actions.add(deleteButton);

        listPanel.add(toolbar, BorderLayout.NORTH);
        listPanel.add(scrollPane, BorderLayout.CENTER);
        listPanel.add(actions, BorderLayout.SOUTH);

        main.add(stats, BorderLayout.NORTH);
        main.add(listPanel, BorderLayout.CENTER);
        return main;
    }

    private JPanel createStatCard(String heading, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 7));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(231, 227, 239)),
                new EmptyBorder(12, 16, 12, 16)));
        JLabel label = new JLabel(heading);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        label.setForeground(MUTED);
        value.setFont(new Font("SansSerif", Font.BOLD, 23));
        value.setForeground(accent);
        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(249, 248, 252));
        footer.setBorder(new EmptyBorder(0, 28, 12, 28));
        JLabel note = new JLabel("Your tasks are saved automatically on this computer.");
        note.setFont(new Font("SansSerif", Font.PLAIN, 11));
        note.setForeground(MUTED);
        footer.add(note, BorderLayout.WEST);
        return footer;
    }

    private void showAddTaskDialog() {
        JTextField titleField = new JTextField(22);
        JTextField dateField = new JTextField(22);
        dateField.setToolTipText("YYYY-MM-DD (optional)");
        JComboBox<String> priorityBox = new JComboBox<String>(new String[] {"Low", "Medium", "High"});

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Task name:"));
        form.add(titleField);
        form.add(new JLabel("Due date (optional, YYYY-MM-DD):"));
        form.add(dateField);
        form.add(new JLabel("Priority:"));
        form.add(priorityBox);

        int result = JOptionPane.showConfirmDialog(this, form, "Add New Task",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String title = titleField.getText().trim();
        String date = dateField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a task name.", "Missing Task", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!date.isEmpty()) {
            try { LocalDate.parse(date); }
            catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Enter the date in YYYY-MM-DD format.", "Invalid Date", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        tasks.add(new Task(title, date.isEmpty() ? "-" : date, (String) priorityBox.getSelectedItem(), false));
        saveTasks();
        refreshTable();
    }

    private void markSelectedComplete() {
        int row = taskTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a task first.", "No Task Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Task selected = tableModel.getTaskAt(taskTable.convertRowIndexToModel(row));
        selected.completed = !selected.completed;
        saveTasks();
        refreshTable();
    }

    private void deleteSelectedTask() {
        int row = taskTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a task to delete.", "No Task Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Task selected = tableModel.getTaskAt(taskTable.convertRowIndexToModel(row));
        int answer = JOptionPane.showConfirmDialog(this, "Delete '" + selected.title + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            tasks.remove(selected);
            saveTasks();
            refreshTable();
        }
    }

    private void refreshTable() {
        if (tableModel == null) return;
        tableModel.setRows(getVisibleTasks());
        int completed = 0;
        for (Task task : tasks) if (task.completed) completed++;
        totalLabel.setText(String.valueOf(tasks.size()));
        completedLabel.setText(String.valueOf(completed));
        pendingLabel.setText(String.valueOf(tasks.size() - completed));
    }

    private List<Task> getVisibleTasks() {
        List<Task> visible = new ArrayList<Task>();
        String query = searchField == null ? "" : searchField.getText().trim().toLowerCase();
        String filter = filterBox == null ? "All Tasks" : (String) filterBox.getSelectedItem();
        for (Task task : tasks) {
            boolean matchesSearch = task.title.toLowerCase().contains(query);
            boolean matchesFilter = "All Tasks".equals(filter)
                    || ("Pending".equals(filter) && !task.completed)
                    || ("Completed".equals(filter) && task.completed);
            if (matchesSearch && matchesFilter) visible.add(task);
        }
        return visible;
    }

    private void loadTasks() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            Object data = input.readObject();
            if (data instanceof ArrayList<?>) {
                for (Object item : (ArrayList<?>) data) if (item instanceof Task) tasks.add((Task) item);
            }
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Saved tasks could not be loaded. A new task list will be used.", "File Notice", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void saveTasks() {
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            output.writeObject(new ArrayList<Task>(tasks));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Tasks could not be saved: " + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 219, 235)),
                new EmptyBorder(8, 13, 8, 13)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private class TaskTableModel extends AbstractTableModel {
        private final String[] columns = {"TASK", "DUE DATE", "PRIORITY", "STATUS", "ACTION"};
        private List<Task> rows = new ArrayList<Task>();
        public int getRowCount() { return rows.size(); }
        public int getColumnCount() { return columns.length; }
        public String getColumnName(int column) { return columns[column]; }
        public Object getValueAt(int row, int column) {
            Task task = rows.get(row);
            switch (column) {
                case 0: return task.title;
                case 1: return task.dueDate;
                case 2: return task.priority;
                case 3: return task.completed ? "Completed" : "Pending";
                case 4: return task.completed ? "Done" : "Open";
                default: return "";
            }
        }
        public Task getTaskAt(int row) { return rows.get(row); }
        public void setRows(List<Task> newRows) { rows = newRows; fireTableDataChanged(); }
        public boolean isCellEditable(int row, int column) { return false; }
    }

    private static class PriorityRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("SansSerif", Font.BOLD, 12));
            if (!selected) {
                String priority = String.valueOf(value);
                if ("High".equals(priority)) { label.setForeground(new Color(185, 65, 75)); label.setBackground(new Color(253, 239, 240)); }
                else if ("Medium".equals(priority)) { label.setForeground(new Color(175, 112, 35)); label.setBackground(new Color(255, 247, 229)); }
                else { label.setForeground(new Color(50, 130, 100)); label.setBackground(new Color(235, 248, 242)); }
            }
            return label;
        }
    }

    private static class StatusRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("SansSerif", Font.BOLD, 12));
            if (!selected) {
                if ("Completed".equals(String.valueOf(value))) { label.setForeground(new Color(39, 135, 94)); label.setBackground(new Color(235, 248, 242)); }
                else { label.setForeground(new Color(104, 76, 190)); label.setBackground(new Color(242, 238, 252)); }
            }
            return label;
        }
    }

    private static class Task implements Serializable {
        private static final long serialVersionUID = 1L;
        String title;
        String dueDate;
        String priority;
        boolean completed;
        Task(String title, String dueDate, String priority, boolean completed) {
            this.title = title; this.dueDate = dueDate; this.priority = priority; this.completed = completed;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            new ToDoListApplication().setVisible(true);
        });
    }
}
