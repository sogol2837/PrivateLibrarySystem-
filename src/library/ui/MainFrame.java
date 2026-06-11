package library.ui;

import library.model.Book;
import library.service.LibraryService;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {

    private static final int LINES_PER_PAGE = 40;
    private static final Color BG = new Color(0xD0F0C0);
    private static final Color ACCENT = new Color(0x795548);
    private static final Color BTN_TEXT = Color.WHITE;
    private static final Font  TITLE_FONT = new Font("SansSerif", Font.BOLD, 15);
    private static final Font  BODY_FONT = new Font("Monospaced", Font.PLAIN, 15);


    private final LibraryService service;
    private JPanel booksPanel;
    private JPanel menuPanel;
    private JPanel readerPanel;
    private Book selectedBook;
    private JTextField titleField;
    private JTextField authorField;
    private JTextField publisherField;
    private JTextField yearField;
    private JTextArea pageArea;
    private List<String> pages;
    private int currentPage;


    public MainFrame() {

        service = new LibraryService();

        setTitle("Library");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(BG);

        createBooksPanel();

        setVisible(true);
    }

    // button
    private JButton accentButton(String label) {
        JButton btn = new JButton(label);
        btn.setBackground(ACCENT);
        btn.setForeground(BTN_TEXT);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // labelled input
    private JPanel labeledField(String label, JTextField field) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(new JLabel(label), BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void switchTo(JPanel panel) {
        getContentPane().removeAll();
        getContentPane().add(panel);
        revalidate();
        repaint();
    }

    // book list

    private void createBooksPanel() {
        booksPanel = new JPanel(new BorderLayout(10, 10));
        booksPanel.setBackground(BG);
        booksPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // title bar
        JLabel header = new JLabel("Library", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 22));
        booksPanel.add(header, BorderLayout.NORTH);

        // book buttons
        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        grid.setBackground(BG);
        for (Book book : service.getAllBooks()) {
            JButton btn = accentButton(book.getTitle());
            btn.addActionListener(e -> {
                selectedBook = book;
                showBookMenu();
            });
            grid.add(btn);
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        booksPanel.add(scroll, BorderLayout.CENTER);

        // refresh button
        JButton refresh = accentButton("Refresh");
        refresh.addActionListener(e -> { createBooksPanel(); switchTo(booksPanel); });
        booksPanel.add(refresh, BorderLayout.SOUTH);

        switchTo(booksPanel);
    }


    // book metadata menu
    private void showBookMenu() {
        menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(BG);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // header
        JLabel header = new JLabel(selectedBook.getTitle(), SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuPanel.add(header);
        menuPanel.add(Box.createVerticalStrut(16));

        // editable fields
        titleField = new JTextField(selectedBook.getTitle());
        authorField = new JTextField(selectedBook.getAuthor());
        publisherField = new JTextField(selectedBook.getPublisher());
        yearField = new JTextField(String.valueOf(selectedBook.getPublicationYear()));

        for (JPanel row : new JPanel[]{
                labeledField("Title : ", titleField),
                labeledField("Author : ", authorField),
                labeledField("Publisher : ", publisherField),
                labeledField("Year : ", yearField)}) {
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            menuPanel.add(row);
            menuPanel.add(Box.createVerticalStrut(8));
        }

        // line count
        int lines = service.countLines(selectedBook);
        JLabel lineLabel = new JLabel("Total lines: " + lines);
        lineLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(lineLabel);
        menuPanel.add(Box.createVerticalStrut(16));

        // action buttons
        JButton saveBtn = accentButton("Save Metadata");
        JButton readBtn = accentButton("Read Book");
        JButton editBtn = accentButton("Edit Book");
        JButton backBtn = accentButton("<- Back");

        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        readBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        editBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        saveBtn.addActionListener(e -> saveMetadata());
        readBtn.addActionListener(e -> openBook(false));
        editBtn.addActionListener(e -> openBook(true));
        backBtn.addActionListener(e -> { createBooksPanel(); switchTo(booksPanel); });

        for (JButton b : new JButton[]{saveBtn, readBtn, editBtn, backBtn}) {
            menuPanel.add(b);
            menuPanel.add(Box.createVerticalStrut(8));
        }

        switchTo(menuPanel);
    }

    private void saveMetadata() {
        try {
            Integer year = yearField.getText().isBlank() ? null : Integer.parseInt(yearField.getText().trim());

            boolean ok = service.editBookMetadata(selectedBook.getId(), titleField.getText(), authorField.getText(), publisherField.getText(), year);

            if (ok) {
                JOptionPane.showMessageDialog(this, "Metadata saved");
            }

            else{
                JOptionPane.showMessageDialog(this, "Book not found!", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Year must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // reader and editor

    private void openBook(boolean editable) {
        pages = service.getBookPages(selectedBook, LINES_PER_PAGE);
        currentPage = 0;

        readerPanel = new JPanel(new BorderLayout(10, 10));
        readerPanel.setBackground(BG);
        readerPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // text area
        pageArea = new JTextArea();
        pageArea.setFont(BODY_FONT);
        pageArea.setLineWrap(true);
        pageArea.setWrapStyleWord(true);
        pageArea.setEditable(editable);
        pageArea.setText(pages.isEmpty() ? "" : pages.get(0));

        JScrollPane scroll = new JScrollPane(pageArea);
        readerPanel.add(scroll, BorderLayout.CENTER);

        // navigation bar
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        nav.setBackground(BG);

        JButton prevBtn = accentButton("< Prev");
        JButton nextBtn = accentButton("Next >");
        JButton backBtn = accentButton("<- Back");
        JLabel  pageLabel = new JLabel(pageInfo());

        prevBtn.addActionListener(e -> {
            if (currentPage > 0) {
                maybeSavePage();
                currentPage--;
                pageArea.setText(pages.get(currentPage));
                pageLabel.setText(pageInfo());
            }
        });

        nextBtn.addActionListener(e -> {
            if (currentPage < pages.size() - 1) {
                maybeSavePage();
                currentPage++;
                pageArea.setText(pages.get(currentPage));
                pageLabel.setText(pageInfo());
            }
        });

        backBtn.addActionListener(e -> showBookMenu());

        nav.add(backBtn);
        nav.add(prevBtn);
        nav.add(pageLabel);
        nav.add(nextBtn);

        // apply button
        if (editable) {
            JButton applyBtn = accentButton("Apply");
            applyBtn.addActionListener(e -> applyEdits());
            nav.add(applyBtn);
        }

        readerPanel.add(nav, BorderLayout.SOUTH);
        switchTo(readerPanel);
    }


    private void maybeSavePage() {
        if (pageArea.isEditable()) {
            pages.set(currentPage, pageArea.getText());
        }
    }

    private String pageInfo() {
        return "Page " + (currentPage + 1) + " / " + pages.size();
    }

    private void applyEdits() {

        // save the currently visible page first
        pages.set(currentPage, pageArea.getText());

        // join all pages and write to disk
        String fullContent = String.join("", pages);
        try {
            boolean ok = service.editBookContent(selectedBook.getId(), fullContent);
            if (ok) JOptionPane.showMessageDialog(this, "Book saved");
            else    JOptionPane.showMessageDialog(this, "Book not found!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Save error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
