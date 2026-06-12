package library.ui;

import library.model.Book;
import library.service.LibraryService;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private LibraryService service;
    private JPanel booksPanel;
    private JPanel menuPanel;
    private Book selectedBook;
    private JTextField titleField;
    private JTextField authorField;
    private JTextField publisherField;
    private JTextField yearField;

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
        JButton backBtn = new JButton("Back");

        saveBtn.addActionListener(e -> saveMetadata());
        backBtn.addActionListener(e -> createBooksPanel());

        buttonsPanel.add(saveBtn);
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

    private void showPanel(JPanel panel) {

        getContentPane().removeAll();
        add(panel);
        revalidate();
        repaint();
    }
}
