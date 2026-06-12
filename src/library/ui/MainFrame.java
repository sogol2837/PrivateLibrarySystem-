package library.ui;

import library.model.Book;
import library.service.LibraryService;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {

    private LibraryService service;

    public MainFrame() {

        service = new LibraryService();

        setTitle("Library");
        setSize(600, 400);

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLayout(new GridLayout(0,1));

        for (Book book : service.getAllBooks()) {
            JButton btn = new JButton(book.getTitle());

            btn.addActionListener(e -> showBookMenu(book));

            add(btn);
        }

        setVisible(true);
    }

    private void showBookMenu(Book book) {

        String info = book.toString() + "\nLines : " + service.countLines(book);

        String[] options = {"Read", "Edit Metadata", "Edit Text"};

        int choice = JOptionPane.showOptionDialog(this, info, "Book", 0, 0, null, options, options[0]);

        if (choice == 0) {
            showBookReader(book, false);
        }

        else if (choice == 1) {
            editMetadata(book);
        }

        else if (choice == 2) {
            showBookReader(book, true);
        }
    }

    private void editMetadata(Book book) {

        String title = JOptionPane.showInputDialog(this, "New title", book.getTitle());

        if (title == null) {
            return;
        }

        String author = JOptionPane.showInputDialog(this, "New author", book.getAuthor());

        if (author == null) {
            return;
        }

        String publisher = JOptionPane.showInputDialog(this, "New publisher", book.getPublisher());

        if (publisher == null) {
            return;
        }

        String yearText = JOptionPane.showInputDialog(this, "New publication year", String.valueOf(book.getPublicationYear()));

        if (yearText == null) {
            return;
        }

        try {

            Integer year = Integer.parseInt(yearText);

            service.editBookMetadata(book.getId(), title, author, publisher, year);

            JOptionPane.showMessageDialog(this, "Metadata saved");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid publication year");
        }
    }

    private void showBookReader(Book book, boolean editable) {

        List<String> pages = service.getBookPages(book, 10);
        int[] currentPage = {0};

        JTextArea area = new JTextArea(pages.get(currentPage[0]), 18, 50);
        area.setEditable(editable);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        JLabel pageLabel = new JLabel();
        updatePageLabel(pageLabel, currentPage[0], pages.size());

        JButton previousBtn = new JButton("<");
        JButton nextBtn = new JButton(">");
        JButton closeBtn = new JButton("Close");

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.add(previousBtn);
        buttonsPanel.add(nextBtn);
        buttonsPanel.add(pageLabel);

        JDialog dialog = new JDialog(this, editable ? "Edit Text" : "Read", true);

        if (editable) {

            JButton applyBtn = new JButton("Apply");

            applyBtn.addActionListener(e -> {

                pages.set(currentPage[0], area.getText());

                StringBuilder content = new StringBuilder();

                for (int i = 0; i < pages.size(); i++) {

                    content.append(pages.get(i));

                    if (i < pages.size() - 1 && content.length() > 0 && content.charAt(content.length() - 1) != '\n') {
                        content.append("\n");
                    }
                }

                try {

                    boolean saved = service.editBookContent(book.getId(), content.toString());

                    if (saved) {
                        JOptionPane.showMessageDialog(dialog, "Text saved");
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Book not found");
                    }

                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(dialog, "Error saving text");
                }
            });

            buttonsPanel.add(applyBtn);
        }

        buttonsPanel.add(closeBtn);

        previousBtn.addActionListener(e -> {

            if (currentPage[0] > 0) {

                if (editable) {
                    pages.set(currentPage[0], area.getText());
                }

                currentPage[0]--;
                area.setText(pages.get(currentPage[0]));
                updatePageLabel(pageLabel, currentPage[0], pages.size());
            }
        });

        nextBtn.addActionListener(e -> {

            if (currentPage[0] < pages.size() - 1) {

                if (editable) {
                    pages.set(currentPage[0], area.getText());
                }

                currentPage[0]++;
                area.setText(pages.get(currentPage[0]));
                updatePageLabel(pageLabel, currentPage[0], pages.size());
            }
        });

        closeBtn.addActionListener(e -> dialog.dispose());

        dialog.setLayout(new BorderLayout());
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);
        dialog.add(buttonsPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void updatePageLabel(JLabel pageLabel, int currentPage, int pageCount) {
        pageLabel.setText("Page " + (currentPage + 1) + " of " + pageCount);
    }
}
