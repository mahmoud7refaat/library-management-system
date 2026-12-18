import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;

/**
 * The main window: a JList of items on the left, the selected item's details on the right,
 * and one JButton per operation at the bottom. Every action that changes something
 * ends with a JOptionPane dialog so the result is visible during the demo.
 */
public class LibraryFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final Library library = new Library();
    private final DefaultListModel<LibraryItem> listModel = new DefaultListModel<>();
    private final JList<LibraryItem> itemList = new JList<>(listModel);
    private final JTextArea detailsArea = new JTextArea(9, 36);
    private final JLabel statusLabel = new JLabel(" ");

    public LibraryFrame() {
        super("Library Management System - OOP Project 2027");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        seedDemoData();
        buildUi();
        setSize(1080, 640);
        setMinimumSize(new Dimension(900, 540));
        setLocationRelativeTo(null);
        refreshList();
    }

    // ------------------------------------------------------------------
    // Building the interface
    // ------------------------------------------------------------------

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildMainArea(), BorderLayout.CENTER);
        root.add(buildButtonBar(), BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(4, 4));
        JLabel title = new JLabel("Library Management System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JLabel rules = new JLabel("<html>Loan rules: <b>Books</b> 14 days, then <b>2.00 EGP</b> per late day. "
                + "<b>Magazines</b> 7 days, then <b>1.00 EGP</b> per late day.</html>");
        header.add(title, BorderLayout.NORTH);
        header.add(rules, BorderLayout.SOUTH);
        return header;
    }

    private JSplitPane buildMainArea() {
        itemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemList.setCellRenderer(new ItemCellRenderer());   // polymorphic row drawing
        itemList.setVisibleRowCount(14);
        itemList.addListSelectionListener(this::onSelectionChanged);

        JScrollPane listScroll = new JScrollPane(itemList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Items in the library"));

        detailsArea.setEditable(false);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detailsArea.setBorder(new EmptyBorder(6, 6, 6, 6));
        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        detailsScroll.setBorder(BorderFactory.createTitledBorder("Selected item"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScroll, detailsScroll);
        split.setResizeWeight(0.6);
        split.setDividerLocation(640);
        return split;
    }

    private JPanel buildButtonBar() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        buttons.add(makeButton("Add Book", e -> addBook()));
        buttons.add(makeButton("Add Magazine", e -> addMagazine()));
        buttons.add(makeButton("Borrow", e -> borrowSelected()));
        buttons.add(makeButton("Return", e -> returnSelected()));
        buttons.add(makeButton("Calculate Late Fee", e -> showLateFee()));
        buttons.add(makeButton("Refresh", e -> refreshList()));

        JPanel bar = new JPanel(new BorderLayout());
        bar.add(buttons, BorderLayout.CENTER);
        statusLabel.setBorder(new EmptyBorder(2, 8, 2, 8));
        bar.add(statusLabel, BorderLayout.SOUTH);
        return bar;
    }

    private JButton makeButton(String text, ActionListener action) {
        JButton button = new JButton(text);
        button.addActionListener(action);
        return button;
    }

    // ------------------------------------------------------------------
    // Operations
    // ------------------------------------------------------------------

    private void addBook() {
        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField yearField = new JTextField(String.valueOf(LocalDate.now().getYear()));
        JTextField isbnField = new JTextField();
        JTextField pagesField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Author:"));
        form.add(authorField);
        form.add(new JLabel("Year:"));
        form.add(yearField);
        form.add(new JLabel("ISBN:"));
        form.add(isbnField);
        form.add(new JLabel("Pages:"));
        form.add(pagesField);

        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, "Add Book",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                int year = Integer.parseInt(yearField.getText().trim());
                int pages = Integer.parseInt(pagesField.getText().trim());
                Book book = library.addBook(titleField.getText(), authorField.getText(),
                        year, isbnField.getText(), pages);
                refreshList();
                itemList.setSelectedValue(book, true);
                setStatus("Added Book #" + book.getId() + ": " + book.getTitle());
                return;
            } catch (NumberFormatException ex) {
                showError("Year and pages must be whole numbers.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void addMagazine() {
        JTextField titleField = new JTextField();
        JTextField publisherField = new JTextField();
        JTextField yearField = new JTextField(String.valueOf(LocalDate.now().getYear()));
        JTextField issueField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Publisher:"));
        form.add(publisherField);
        form.add(new JLabel("Year:"));
        form.add(yearField);
        form.add(new JLabel("Issue number:"));
        form.add(issueField);

        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, "Add Magazine",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                int year = Integer.parseInt(yearField.getText().trim());
                int issue = Integer.parseInt(issueField.getText().trim());
                Magazine magazine = library.addMagazine(titleField.getText(),
                        publisherField.getText(), year, issue);
                refreshList();
                itemList.setSelectedValue(magazine, true);
                setStatus("Added Magazine #" + magazine.getId() + ": " + magazine.getTitle());
                return;
            } catch (NumberFormatException ex) {
                showError("Year and issue number must be whole numbers.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void borrowSelected() {
        LibraryItem item = itemList.getSelectedValue();
        if (item == null) {
            showError("Select an item from the list first.");
            return;
        }
        if (item.isBorrowed()) {
            showError("\"" + item.getTitle() + "\" is already borrowed by "
                    + item.getBorrowedBy() + ".");
            return;
        }
        String member = JOptionPane.showInputDialog(this, "Member name:",
                "Borrow " + item.getTitle(), JOptionPane.PLAIN_MESSAGE);
        if (member == null) {
            return;   // the user pressed Cancel
        }
        if (member.trim().isEmpty()) {
            showError("Member name cannot be empty.");
            return;
        }
        try {
            LocalDate today = LocalDate.now();
            library.borrowItem(item, member, today);
            refreshList();
            itemList.setSelectedValue(item, true);
            String due = item.getDueDate().format(DATE);
            setStatus("Borrowed to " + item.getBorrowedBy() + " - due " + due);
            JOptionPane.showMessageDialog(this,
                    "\"" + item.getTitle() + "\" is now borrowed by " + item.getBorrowedBy() + ".\n"
                            + "Borrow date: " + today.format(DATE) + "\n"
                            + "Due date: " + due + " (" + item.getLoanPeriodDays() + "-day loan)",
                    "Borrowed", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void returnSelected() {
        LibraryItem item = itemList.getSelectedValue();
        if (item == null) {
            showError("Select an item from the list first.");
            return;
        }
        if (!item.isBorrowed()) {
            showError("\"" + item.getTitle() + "\" is not borrowed, so there is nothing to return.");
            return;
        }
        try {
            ReturnResult result = library.returnItem(item, LocalDate.now());
            refreshList();
            itemList.setSelectedValue(item, true);
            setStatus(result.getDaysLate() == 0
                    ? "Returned \"" + item.getTitle() + "\" on time - no fee"
                    : "Returned \"" + item.getTitle() + "\" late - fee "
                            + String.format("%.2f EGP", result.getFee()));
            JOptionPane.showMessageDialog(this, result.describe(), "Returned",
                    result.getFee() > 0 ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void showLateFee() {
        LibraryItem item = itemList.getSelectedValue();
        if (item == null) {
            showError("Select an item from the list first.");
            return;
        }
        if (!item.isBorrowed()) {
            showError("\"" + item.getTitle() + "\" is not borrowed, so there is no late fee yet.");
            return;
        }
        LocalDate today = LocalDate.now();
        int daysLate = item.daysLate(today);                       // shared logic, base class
        double fee = item.calculateLateFee(daysLate);              // polymorphic call
        StringBuilder message = new StringBuilder();
        message.append("Item: ").append(item.getTitle())
                .append(" (").append(item.getType()).append(")\n");
        message.append("Borrowed by: ").append(item.getBorrowedBy()).append('\n');
        message.append("Borrow date: ").append(item.getBorrowDate().format(DATE)).append('\n');
        message.append("Due date: ").append(item.getDueDate().format(DATE)).append('\n');
        message.append("Today: ").append(today.format(DATE)).append("\n\n");
        if (daysLate == 0) {
            message.append("Not late yet - no fee.");
        } else {
            message.append("Days late: ").append(daysLate).append('\n');
            message.append(String.format("Late fee: %.2f EGP", fee));
        }
        JOptionPane.showMessageDialog(this, message.toString(), "Late fee",
                fee > 0 ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------------------------------
    // Keeping the list and the details panel in sync
    // ------------------------------------------------------------------

    private void refreshList() {
        LibraryItem selected = itemList.getSelectedValue();
        listModel.clear();
        for (LibraryItem item : library.getItems()) {   // List<LibraryItem> = polymorphism
            listModel.addElement(item);
        }
        if (selected != null) {
            itemList.setSelectedValue(selected, true);
        }
        updateDetails();
        setStatus(library.size() + " items in the library, " + library.countBorrowed() + " on loan.");
    }

    private void onSelectionChanged(ListSelectionEvent event) {
        if (!event.getValueIsAdjusting()) {
            updateDetails();
        }
    }

    private void updateDetails() {
        LibraryItem item = itemList.getSelectedValue();
        if (item == null) {
            detailsArea.setText("No item selected.\n\nPick an item from the list on the left.");
            return;
        }
        StringBuilder text = new StringBuilder();
        text.append(item.getType()).append(" #").append(item.getId()).append('\n');
        text.append(pad("Title")).append(": ").append(item.getTitle()).append('\n');
        text.append(pad(item.getAuthorLabel())).append(": ").append(item.getAuthor()).append('\n');
        text.append(pad("Year")).append(": ").append(item.getYear()).append('\n');
        if (item instanceof Book) {
            Book book = (Book) item;
            text.append(pad("ISBN")).append(": ").append(book.getIsbn()).append('\n');
            text.append(pad("Pages")).append(": ").append(book.getPages()).append('\n');
        } else if (item instanceof Magazine) {
            Magazine magazine = (Magazine) item;
            text.append(pad("Issue")).append(": ").append(magazine.getIssueNumber()).append('\n');
        }
        text.append(pad("Status")).append(": ").append(item.getStatusText()).append('\n');
        text.append(pad("Loan")).append(": ").append(item.getLoanPeriodDays()).append(" days, ")
                .append(String.format("%.2f", item.calculateLateFee(1)))
                .append(" EGP per late day\n");
        if (item.isBorrowed()) {
            int daysLate = item.daysLate(LocalDate.now());
            text.append(pad("Due date")).append(": ").append(item.getDueDate().format(DATE)).append('\n');
            text.append(pad("Late now")).append(": ").append(daysLate).append(" day(s), fee ")
                    .append(String.format("%.2f", item.calculateLateFee(daysLate))).append(" EGP");
        }
        detailsArea.setText(text.toString());
        detailsArea.setCaretPosition(0);
    }

    private static String pad(String label) {
        StringBuilder padded = new StringBuilder(label);
        while (padded.length() < 9) {
            padded.append(' ');
        }
        return padded.toString();
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    /** A few sample items so the window is not empty on the first run. */
    private void seedDemoData() {
        library.addBook("Effective Java", "Joshua Bloch", 2018, "978-0134685991", 412);
        library.addBook("Clean Code", "Robert C. Martin", 2008, "978-0132350884", 464);
        library.addBook("Head First Java", "Kathy Sierra", 2022, "978-1491910771", 752);
        library.addMagazine("National Geographic", "National Geographic Society", 2026, 312);
        library.addMagazine("Java Magazine", "Oracle", 2025, 47);

        // One demo loan that is already 6 days late, so the fee button shows something.
        LibraryItem first = library.getItems().get(0);
        library.borrowItem(first, "Sara Ahmed", LocalDate.now().minusDays(20));
    }
}
