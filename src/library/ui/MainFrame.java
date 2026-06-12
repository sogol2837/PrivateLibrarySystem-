package library.ui;

import library.model.Book;
import library.service.LibraryService;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {

    private LibraryService service;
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
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createBooksPanel();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void createBooksPanel() {

        booksPanel = new JPanel(new GridLayout(0, 1));

        for (Book book : service.getAllBooks()) {

            JButton btn = new JButton(book.getTitle());

            btn.addActionListener(e -> {
                selectedBook = book;
                showBookMenu();
            });

            booksPanel.add(btn);
        }

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> createBooksPanel());
        booksPanel.add(refreshBtn);

        showPanel(booksPanel);
    }

    private void showBookMenu() {

        menuPanel = new JPanel(new BorderLayout());

        JPanel fieldsPanel = new JPanel(new GridLayout(0, 2));

        titleField = new JTextField(selectedBook.getTitle());
        authorField = new JTextField(selectedBook.getAuthor());
        publisherField = new JTextField(selectedBook.getPublisher());
        yearField = new JTextField(String.valueOf(selectedBook.getPublicationYear()));

        fieldsPanel.add(new JLabel("Title"));
        fieldsPanel.add(titleField);
        fieldsPanel.add(new JLabel("Author"));
        fieldsPanel.add(authorField);
        fieldsPanel.add(new JLabel("Publisher"));
        fieldsPanel.add(publisherField);
        fieldsPanel.add(new JLabel("Publication Year"));
        fieldsPanel.add(yearField);
        fieldsPanel.add(new JLabel("Lines"));
        fieldsPanel.add(new JLabel(String.valueOf(service.countLines(selectedBook))));

        JPanel buttonsPanel = new JPanel();

        JButton saveBtn = new JButton("Save Metadata");
        JButton readBtn = new JButton("Read Book");
        JButton editBtn = new JButton("Edit Book");
        JButton backBtn = new JButton("Back");

        saveBtn.addActionListener(e -> saveMetadata());
        readBtn.addActionListener(e -> openBook(false));
        editBtn.addActionListener(e -> openBook(true));
        backBtn.addActionListener(e -> createBooksPanel());

        buttonsPanel.add(saveBtn);
        buttonsPanel.add(readBtn);
        buttonsPanel.add(editBtn);
        buttonsPanel.add(backBtn);

        menuPanel.add(fieldsPanel, BorderLayout.CENTER);
        menuPanel.add(buttonsPanel, BorderLayout.SOUTH);

        showPanel(menuPanel);
    }

    private void saveMetadata() {

        try {

            Integer year = Integer.parseInt(yearField.getText());

            boolean saved = service.editBookMetadata(
                    selectedBook.getId(),
                    titleField.getText(),
                    authorField.getText(),
                    publisherField.getText(),
                    year
            );

            if (saved) {
                JOptionPane.showMessageDialog(this, "Metadata saved");
                showBookMenu();
            } else {
                JOptionPane.showMessageDialog(this, "Book not found");
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid publication year");
        }
    }

    private void openBook(boolean editable) {

        pages = service.getBookPages(selectedBook, 10);
        currentPage = 0;

        readerPanel = new JPanel(new BorderLayout());

        pageArea = new JTextArea(pages.get(currentPage));
        pageArea.setEditable(editable);
        pageArea.setLineWrap(true);
        pageArea.setWrapStyleWord(true);

        JPanel buttonsPanel = new JPanel();

        JButton previousBtn = new JButton("<");
        JButton nextBtn = new JButton(">");
        JButton backBtn = new JButton("Back");

        previousBtn.addActionListener(e -> {

            if (currentPage > 0) {
                saveCurrentPage(editable);
                currentPage--;
                showCurrentPage();
            }
        });

        nextBtn.addActionListener(e -> {

            if (currentPage < pages.size() - 1) {
                saveCurrentPage(editable);
                currentPage++;
                showCurrentPage();
            }
        });

        backBtn.addActionListener(e -> showBookMenu());

        buttonsPanel.add(previousBtn);
        buttonsPanel.add(nextBtn);

        if (editable) {

            JButton applyBtn = new JButton("Apply");

            applyBtn.addActionListener(e -> applyChanges());

            buttonsPanel.add(applyBtn);
        }

        buttonsPanel.add(backBtn);

        readerPanel.add(new JScrollPane(pageArea), BorderLayout.CENTER);
        readerPanel.add(buttonsPanel, BorderLayout.SOUTH);

        showPanel(readerPanel);
    }

    private void saveCurrentPage(boolean editable) {

        if (editable) {
            pages.set(currentPage, pageArea.getText());
        }
    }

    private void showCurrentPage() {
        pageArea.setText(pages.get(currentPage));
    }

    private void applyChanges() {

        pages.set(currentPage, pageArea.getText());

        StringBuilder content = new StringBuilder();

        for (String page : pages) {
            content.append(page);
        }

        try {

            boolean saved = service.editBookContent(selectedBook.getId(), content.toString());

            if (saved) {
                JOptionPane.showMessageDialog(this, "Text saved");
                openBook(true);
            } else {
                JOptionPane.showMessageDialog(this, "Book not found");
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving text");
        }
    }

    private void showPanel(JPanel panel) {

        getContentPane().removeAll();
        add(panel);
        revalidate();
        repaint();
    }
}
