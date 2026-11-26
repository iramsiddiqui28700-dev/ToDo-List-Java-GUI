# To-Do List Application (Java Swing)

## Project overview
The To-Do List Application is a desktop GUI program made using Java Swing. It helps a user organise daily work by adding tasks, setting priorities and due dates, marking tasks as completed, searching tasks and filtering the task list.

## Features
- Add a task with a title, priority and optional due date.
- Choose Low, Medium or High priority.
- Mark a selected task as completed or pending.
- Delete a selected task after confirmation.
- Search tasks by title.
- Filter the list to show all, pending or completed tasks.
- Automatically save tasks locally in `tasks.dat`.
- Display total, pending and completed task counts.

## Software requirements
- Java Development Kit (JDK) 8 or later
- Any Java editor/IDE, such as VS Code, IntelliJ IDEA, Eclipse or EditPlus

## How to run
1. Install a JDK and make sure `java` and `javac` work in the terminal.
2. Open the folder containing `ToDoListApplication.java` in your editor or terminal.
3. Compile the program:
   ```bash
   javac ToDoListApplication.java
   ```
4. Run the application:
   ```bash
   java ToDoListApplication
   ```
5. The application creates `tasks.dat` in the current working folder when tasks are saved. Keep this file if you want to retain your task data.

## How to use
1. Click **Add New Task**.
2. Enter a task name, choose a priority and optionally enter a due date in `YYYY-MM-DD` format.
3. Select a task from the table and click **Mark Complete** to change its status.
4. Select a task and click **Delete Selected** to remove it.
5. Use the search box or filter list to find tasks.

## Main GUI components
- `JFrame`: main application window.
- `JPanel`: groups the header, summary cards, task list and buttons.
- `JLabel`: displays headings, task counts and messages.
- `JButton`: performs add, complete and delete actions.
- `JTextField`: accepts task names, dates and search text.
- `JComboBox`: selects priority and task status filter.
- `JTable`: displays task details.
- `JScrollPane`: allows the task table to scroll.
- `JOptionPane`: displays the add-task form and confirmation messages.

## Files to submit
- `ToDoListApplication.java` — source code
- `README.md` — project instructions
- `Output_Screenshots.pdf` — add screenshots of the running application (create this after running it on your computer)

## Student details
Fill in your own name, roll number, division and other required details in the project submission/report if requested by your teacher.
