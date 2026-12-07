package com.timemanager.gui;

import com.timemanager.service.PriorityService;
import com.timemanager.dao.CategoryDAO;
import com.timemanager.dao.TaskDAO;
import com.timemanager.dao.TimeLogDAO;
import com.timemanager.model.Category;
import com.timemanager.model.Task;
import com.timemanager.service.TaskService;
import com.timemanager.util.Session;
import com.timemanager.util.TimeFormatter;
import com.timemanager.service.SynchronizedTimeTracker;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;
import java.util.List;

/**
 * Swing user dashboard: task management and time tracking. Database calls run in SwingWorker threads.
 */
public class UserFrame extends JFrame {

    private final TaskDAO taskDAO = new TaskDAO();
    private final JTable table = new JTable();

    private final JLabel totalTime = new JLabel("Total time: 0");

    private volatile int activeLogId = -1;

    private javax.swing.Timer swingTimer;
    private volatile boolean timerRunning = false;
    private final AtomicLong sessionSeconds = new AtomicLong(0);
        private final SynchronizedTimeTracker runTotal = new SynchronizedTimeTracker();

    public UserFrame() {

        setTitle("User Dashboard - " + Session.getUser().getName());
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton add = new JButton("Add Task");
        JButton refresh = new JButton("Refresh");
        JButton update = new JButton("Update Status");
        JButton delete = new JButton("Delete Task");
        JButton start = new JButton("Start Timer");
        JButton stop = new JButton("Stop Timer");
        JButton logout = new JButton("Logout");

        top.add(add);
        top.add(refresh);
        top.add(update);
        top.add(delete);
        top.add(start);
        top.add(stop);
        top.add(totalTime);
        top.add(logout);

        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        addAction(add);

        refresh.addActionListener(e -> loadTasks());

        update.addActionListener(e -> updateStatus());
        delete.addActionListener(e -> deleteTask());

        start.addActionListener(e -> startTimer());

        stop.addActionListener(e -> stopTimer());

        logout.addActionListener(e -> {
            stopTimerSilently();
            Session.logout();
            dispose();
            new LoginFrame().setVisible(true);
        });

        setContentPane(root);

        loadTasks();
        updateTime();
    }

    // =========================
    // ADD TASK
    // =========================
private void addAction(JButton b) {

    b.addActionListener(e -> {

        JTextField name = new JTextField();
        JTextField desc = new JTextField();
        JTextField date = new JTextField("2026-10-15");

        JComboBox<String> imp =
                new JComboBox<>(
                        new String[]{"HIGH", "MEDIUM", "LOW"}
                );

        JComboBox<Category> cat = new JComboBox<>();

        JPanel p = new JPanel(
                new GridLayout(5, 2, 10, 10)
        );

        p.add(new JLabel("Task Name"));
        p.add(name);

        p.add(new JLabel("Description"));
        p.add(desc);

        p.add(new JLabel("Deadline yyyy-mm-dd"));
        p.add(date);

        p.add(new JLabel("Importance"));
        p.add(imp);

        p.add(new JLabel("Category"));
        p.add(cat);

        new SwingWorker<List<Category>, Void>() {

            @Override
            protected List<Category> doInBackground()
                    throws Exception {

                return new CategoryDAO().findAll();
            }

            @Override
            protected void done() {

                try {

                    get().forEach(cat::addItem);

                    if (JOptionPane.showConfirmDialog(
                            UserFrame.this,
                            p,
                            "Add Task",
                            JOptionPane.OK_CANCEL_OPTION
                    ) != JOptionPane.OK_OPTION) {

                        return;
                    }

                    Category c =
                            (Category) cat.getSelectedItem();

                    Task t = new Task();

                    t.setUserId(
                            Session.getUser().getUserId()
                    );

                    t.setTaskName(
                            name.getText()
                    );

                    t.setDescription(
                            desc.getText()
                    );

                    t.setDeadline(
                            LocalDate.parse(date.getText())
                    );

                    t.setImportance(
                            (String) imp.getSelectedItem()
                    );

                    t.setCategoryId(
                            c == null
                                    ? null
                                    : c.getCategoryId()
                    );

                    t.setStatus("PENDING");

                    new SwingWorker<Void, Void>() {

                        @Override
                        protected Void doInBackground()
                                throws Exception {

                            new TaskService().create(t);

                            return null;
                        }

                        @Override
                        protected void done() {

                            try {

                                get();

                                JOptionPane.showMessageDialog(
                                        UserFrame.this,
                                        "Task added successfully."
                                );

                                loadTasks();

                            } catch (Exception ex) {

                                show(ex);
                            }
                        }

                    }.execute();

                } catch (Exception ex) {

                    show(ex);
                }
            }

        }.execute();
    });
}



    // =========================
    // LOAD TASKS
    // =========================

    private void loadTasks() {

        int userId = Session.getUser().getUserId();

        new SwingWorker<DefaultTableModel, Void>() {

            @Override
            protected DefaultTableModel doInBackground() throws Exception {

                List<Task> tasks =
                        taskDAO.findByUser(userId);

                PriorityService priorityService =
                        new PriorityService();

                priorityService.calculateAndSort(tasks);

                for (Task t : tasks) {

                    taskDAO.updatePriorityScore(
                            t.getTaskId(),
                            userId,
                            t.getPriorityScore()
                    );
                }

                String[] cols = {
                        "ID",
                        "Task",
                        "Deadline",
                        "Importance",
                        "Priority",
                        "Status",
                        "Time Spent"
                };

                DefaultTableModel m =
                        new DefaultTableModel(cols, 0);

                TimeLogDAO timeLogDAO =
                        new TimeLogDAO();

                for (Task t : tasks) {

                    long taskSeconds =
                            timeLogDAO.totalSecondsForTask(
                                    t.getTaskId()
                            );

                    m.addRow(new Object[]{
                            t.getTaskId(),
                            t.getTaskName(),
                            t.getDeadline(),
                            t.getImportance(),
                            String.format(
                                    "%.1f",
                                    t.getPriorityScore()
                            ),
                            t.getStatus(),
                            TimeFormatter.format(taskSeconds)
                    });
                }

                return m;
            }

            @Override
            protected void done() {

                try {

                    table.setModel(get());

                } catch (Exception ex) {

                    show(ex);
                }
            }

        }.execute();
    }

    // =========================
    // START TIMER
    // =========================

    private void startTimer() {

        int row = table.getSelectedRow();

        if (row < 0) {
            showMsg("Select a task.");
            return;
        }

        synchronized (this) {
            if (timerRunning) {
                showMsg("Timer is already running.");
                return;
            }
        }

        int taskId =
                (int) table.getValueAt(row, 0);

        new SwingWorker<Integer, Void>() {

            @Override
            protected Integer doInBackground() throws Exception {

                return new TimeLogDAO().start(taskId);
            }

            @Override
            protected void done() {

                try {

                    activeLogId = get();

                    sessionSeconds.set(0);
                    timerRunning = true;

                    swingTimer = new javax.swing.Timer(1000, ev -> {
                        long secs = sessionSeconds.incrementAndGet();
                        totalTime.setText(
                                "Current session: "
                                        + TimeFormatter.format(secs)
                        );
                    });
                    swingTimer.start();

                    JOptionPane.showMessageDialog(
                            UserFrame.this,
                            "Timer started."
                    );

                } catch (Exception ex) {
                    show(ex);
                }
            }

        }.execute();
    }

    // =========================
    // STOP TIMER
    // =========================

    private void stopTimer() {

        int logId;

        synchronized (this) {

            if (activeLogId < 0) {
                showMsg("No active timer.");
                return;
            }

            timerRunning = false;
            logId = activeLogId;
        }

        if (swingTimer != null) {

            swingTimer.stop();
            swingTimer = null;
        }

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {

                new TimeLogDAO().stop(logId);

                return null;
            }

            @Override
            protected void done() {

                try {

                    get();

                    activeLogId = -1;
                 runTotal.addSeconds(sessionSeconds.get());

                    updateTime();

                    JOptionPane.showMessageDialog(
                            UserFrame.this,
                            "Timer stopped."
                    );

                } catch (Exception ex) {
                    show(ex);
                }
            }

        }.execute();
    }

    // =========================
    // STOP TIMER WITHOUT MESSAGE
    // =========================

    private void stopTimerSilently() {

        int logId;

        synchronized (this) {

            if (activeLogId < 0) {
                return;
            }

            timerRunning = false;
            logId = activeLogId;
            activeLogId = -1;
        }

        if (swingTimer != null) {

            swingTimer.stop();
            swingTimer = null;
        }

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {

                new TimeLogDAO().stop(logId);

                return null;
            }

            @Override
            protected void done() {

                try {
                    get();
                } catch (Exception ignored) {
                }
            }

        }.execute();
    }

    // =========================
    // UPDATE STATUS
    // =========================

    private void updateStatus() {

        int row = table.getSelectedRow();

        if (row < 0) {
            showMsg("Select a task.");
            return;
        }

        int taskId =
                (int) table.getValueAt(row, 0);

        String[] options = {
                "PENDING",
                "COMPLETED"
        };

        String status =
                (String) JOptionPane.showInputDialog(
                        this,
                        "Select Task Status:",
                        "Update Status",
                        JOptionPane.PLAIN_MESSAGE,
                        null,
                        options,
                        options[0]
                );

        if (status == null) {
            return;
        }

        int userId =
                Session.getUser().getUserId();

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() throws Exception {

                return taskDAO.updateStatus(
                        taskId,
                        userId,
                        status
                );
            }

            @Override
            protected void done() {

                try {

                    boolean updated = get();

                    if (updated) {

                        JOptionPane.showMessageDialog(
                                UserFrame.this,
                                "Task status updated successfully."
                        );

                        loadTasks();

                    } else {

                        showMsg(
                                "Task could not be updated."
                        );
                    }

                } catch (Exception ex) {
                    show(ex);
                }
            }

        }.execute();
    }

    // =========================
    // DELETE TASK
    // =========================

    private void deleteTask() {

        int row = table.getSelectedRow();

        if (row < 0) {
            showMsg("Please select a task to delete.");
            return;
        }

        int taskId =
                (int) table.getValueAt(row, 0);

        int confirm =
                JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to delete this task?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        synchronized (this) {

            if (timerRunning) {

                showMsg(
                        "Please stop the active timer before deleting a task."
                );

                return;
            }
        }

        int userId =
                Session.getUser().getUserId();

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() throws Exception {

                return taskDAO.delete(
                        taskId,
                        userId
                );
            }

            @Override
            protected void done() {

                try {

                    boolean deleted = get();

                    if (deleted) {

                        JOptionPane.showMessageDialog(
                                UserFrame.this,
                                "Task deleted successfully."
                        );

                        loadTasks();
                        updateTime();

                    } else {

                        showMsg(
                                "Task could not be deleted."
                        );
                    }

                } catch (Exception ex) {
                    show(ex);
                }
            }

        }.execute();
    }

    // =========================
    // UPDATE TOTAL TIME
    // =========================

    private void updateTime() {

        int userId =
                Session.getUser().getUserId();

        new SwingWorker<Long, Void>() {

            @Override
            protected Long doInBackground() throws Exception {

                return new TimeLogDAO()
                        .totalSecondsForUser(userId);
            }

            @Override
            protected void done() {

                try {

                    long sec = get();

                    totalTime.setText(
                            "Total time: "
                                    + TimeFormatter.format(sec)
                    );

                } catch (Exception ignored) {
                }
            }

        }.execute();
    }

    // =========================
    // ERROR MESSAGE
    // =========================

    private void show(Exception e) {

        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void showMsg(String s) {

        JOptionPane.showMessageDialog(
                this,
                s
        );
    }
}
