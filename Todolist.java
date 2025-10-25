import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class Todolist {
    private ArrayList<Task> tasks;
    private DefaultListModel<Task> taskListModel;
    private JList<Task> taskList;
    private JFrame frame;
    private boolean sortdate = true;
    private boolean sortpriority = true;

    public Todolist() {
        tasks = new ArrayList<>();
        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        createAndShowGUI();
    }

    private void createAndShowGUI() {
        frame = new JFrame("To-Do List Manager");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);

        JPanel searchPanel = createSearchPanel();
        mainPanel.add(searchPanel, BorderLayout.NORTH);

        setupTaskList();
        JScrollPane scrollPane = new JScrollPane(taskList);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);
        frame.setVisible(true);
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);
        JComboBox<String> searchComboBox = new JComboBox<>(new String[]{"По названию", "По описанию", "По дате", "По приоритету"});
        JTextField searchField = new JTextField(20);

        searchPanel.add(new JLabel("Искать:"));
        searchPanel.add(searchComboBox);
        searchPanel.add(searchField);

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { performSearch(searchField.getText(), (String) searchComboBox.getSelectedItem()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { performSearch(searchField.getText(), (String) searchComboBox.getSelectedItem()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { performSearch(searchField.getText(), (String) searchComboBox.getSelectedItem()); }
        });

        return searchPanel;
    }

    private void setupTaskList() {
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 1) {
                    showTaskDescription();
                }
            }
        });
    }

    private void showTaskDescription() {
        Task selectedTask = taskList.getSelectedValue();
        if (selectedTask != null) {
            JTextArea textArea = new JTextArea(
                "Название: " + selectedTask.getTitle() + "\n" +
                "Описание: " + selectedTask.getDescription() + "\n" +
                "Дата создания: " + selectedTask.getCreationDate() + "\n" +
                "Срок сдачи: " + selectedTask.getDueDate() + "\n" +
                "Приоритет: " + selectedTask.getPriority()
            );
            textArea.setEditable(false);
            JOptionPane.showMessageDialog(frame, new JScrollPane(textArea), "Описание задачи", JOptionPane.PLAIN_MESSAGE);
        }
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 5, 5));
        buttonPanel.setBackground(Color.WHITE);

        JButton addButton = createButton("Добавить задачу");
        JButton editButton = createButton("Редактировать задачу");
        JButton deleteButton = createButton("Удалить задачу");
        JButton sortDateButton = createButton("Сортировать по дате ▲");
        JButton sortPriorityButton = createButton("Сортировать по приоритету ▲");
        JButton clearSearchButton = createButton("Сбросить поиск");

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(sortDateButton);
        buttonPanel.add(sortPriorityButton);
        buttonPanel.add(clearSearchButton);

        addButton.addActionListener(e -> addTask());
        editButton.addActionListener(e -> editTask());
        deleteButton.addActionListener(e -> deleteTask());
        sortDateButton.addActionListener(e -> {
            sortTasksByDate();
            sortdate = !sortdate;
            sortDateButton.setText(sortdate ? "Сортировать по дате ▲" : "Сортировать по дате ▼");
        });
        sortPriorityButton.addActionListener(e -> {
            sortTasksByPriority();
            sortpriority = !sortpriority;
            sortPriorityButton.setText(sortpriority ? "Сортировать по приоритету ▲" : "Сортировать по приоритету ▼");
        });
        clearSearchButton.addActionListener(e -> refreshTaskList());

        return buttonPanel;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.WHITE);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        return button;
    }

    private void addTask() {
        JTextField titleField = new JTextField(20);
        JTextField descriptionField = new JTextField(20);
        JTextField priorityField = new JTextField(20);

        JSpinner dueDateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dueDateSpinner, "dd-MM-yyyy");
        dueDateSpinner.setEditor(dateEditor);

        JPanel panel = new JPanel(new GridLayout(4, 2));
        panel.add(new JLabel("Название:"));
        panel.add(titleField);
        panel.add(new JLabel("Описание:"));
        panel.add(descriptionField);
        panel.add(new JLabel("Срок сдачи:"));
        panel.add(dueDateSpinner);
        panel.add(new JLabel("Приоритет:"));
        panel.add(priorityField);

        int result = JOptionPane.showConfirmDialog(frame, panel, "Добавить задачу", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String title = titleField.getText();
                String description = descriptionField.getText();
                java.util.Date dueDate = ((SpinnerDateModel) dueDateSpinner.getModel()).getDate();
                LocalDate dueLocalDate = dueDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                int priority = Integer.parseInt(priorityField.getText());

                if (title.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Название не может быть пустым");
                    return;
                }

                for (Task task : tasks) {
                    if (task.getPriority() == priority) {
                        JOptionPane.showMessageDialog(frame, "Задача с таким приоритетом уже существует");
                        return;
                    }
                }

                Task newTask = new Task(title, description, dueLocalDate, priority);
                tasks.add(newTask);
                taskListModel.addElement(newTask);

            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, "Ошибка в данных");
            }
        }
    }

    private void editTask() {
        Task selectedTask = taskList.getSelectedValue();
        if (selectedTask == null) {
            JOptionPane.showMessageDialog(frame, "Выберите задачу");
            return;
        }

        JTextField titleField = new JTextField(selectedTask.getTitle());
        JTextField descriptionField = new JTextField(selectedTask.getDescription());
        JTextField priorityField = new JTextField(String.valueOf(selectedTask.getPriority()));

        JSpinner dueDateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dueDateSpinner, "dd-MM-yyyy");
        dueDateSpinner.setEditor(dateEditor);
        dueDateSpinner.setValue(java.sql.Date.valueOf(selectedTask.getDueDate()));

        JPanel panel = new JPanel(new GridLayout(4, 2));
        panel.add(new JLabel("Название:"));
        panel.add(titleField);
        panel.add(new JLabel("Описание:"));
        panel.add(descriptionField);
        panel.add(new JLabel("Срок сдачи:"));
        panel.add(dueDateSpinner);
        panel.add(new JLabel("Приоритет:"));
        panel.add(priorityField);

        int result = JOptionPane.showConfirmDialog(frame, panel, "Редактировать", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String title = titleField.getText();
                String description = descriptionField.getText();
                java.util.Date dueDate = ((SpinnerDateModel) dueDateSpinner.getModel()).getDate();
                LocalDate dueLocalDate = dueDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                int priority = Integer.parseInt(priorityField.getText());

                if (title.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Название не может быть пустым");
                    return;
                }

                for (Task task : tasks) {
                    if (task != selectedTask && task.getPriority() == priority) {
                        JOptionPane.showMessageDialog(frame, "Задача с таким приоритетом уже существует");
                        return;
                    }
                }

                selectedTask.setTitle(title);
                selectedTask.setDescription(description);
                selectedTask.setDueDate(dueLocalDate);
                selectedTask.setPriority(priority);
                
                taskList.repaint();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, "Ошибка в данных");
            }
        }
    }

    private void deleteTask() {
        Task selectedTask = taskList.getSelectedValue();
        if (selectedTask != null) {
            tasks.remove(selectedTask);
            taskListModel.removeElement(selectedTask);
        } else {
            JOptionPane.showMessageDialog(frame, "Выберите задачу");
        }
    }

    private void sortTasksByDate() {
        if (sortdate) {
            tasks.sort((t1, t2) -> t1.getDueDate().compareTo(t2.getDueDate()));
        } else {
            tasks.sort((t1, t2) -> t2.getDueDate().compareTo(t1.getDueDate()));
        }
        refreshTaskList();
    }

    private void sortTasksByPriority() {
        if (sortpriority) {
            tasks.sort((t1, t2) -> Integer.compare(t1.getPriority(), t2.getPriority()));
        } else {
            tasks.sort((t1, t2) -> Integer.compare(t2.getPriority(), t1.getPriority()));
        }
        refreshTaskList();
    }

    private void performSearch(String searchText, String searchType) {
        if (searchText.isEmpty()) {
            refreshTaskList();
            return;
        }

        ArrayList<Task> filteredTasks = new ArrayList<>();
        for (Task task : tasks) {
            boolean match = false;
            switch (searchType) {
                case "По названию":
                    match = task.getTitle().toLowerCase().contains(searchText.toLowerCase());
                    break;
                case "По описанию":
                    match = task.getDescription().toLowerCase().contains(searchText.toLowerCase());
                    break;
                case "По дате":
                    match = task.getDueDate().toString().contains(searchText);
                    break;
                case "По приоритету":
                    match = String.valueOf(task.getPriority()).contains(searchText);
                    break;
            }
            if (match) {
                filteredTasks.add(task);
            }
        }

        taskListModel.clear();
        for (Task task : filteredTasks) {
            taskListModel.addElement(task);
        }
    }

    private void refreshTaskList() {
        taskListModel.clear();
        for (Task task : tasks) {
            taskListModel.addElement(task);
        }
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> new Todolist());
    }
}