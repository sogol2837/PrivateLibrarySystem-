package library.service;

import library.model.Book;
import library.util.FileManager;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class LibraryService {

    private List<Book> books;

    public LibraryService() {
        books = FileManager.loadBooksFromCSV();
        FileManager.saveBooksToCSV(books);
    }

    public List<Book> getAllBooks() {
        return books;
    }

    public Optional<Book> findBookById(int id) {
        return books.stream().filter(b -> b.getId() == id).findFirst();
    }

    public void saveBooks() {
        FileManager.saveBooksToCSV(books);
    }

    public boolean editBookMetadata(int bookId, String newTitle, String newAuthor, String newPublisher, Integer newYear) {

        Optional<Book> op = findBookById(bookId);

        if (op.isEmpty()) {
            return false;
        }

        Book b = op.get();

        if (newTitle != null && !newTitle.isBlank()) {
            b.setTitle(newTitle);
        }

        if (newAuthor != null && !newAuthor.isBlank()) {
            b.setAuthor(newAuthor);
        }

        if (newPublisher != null && !newPublisher.isBlank()) {
            b.setPublisher(newPublisher);
        }

        if (newYear != null) {
            b.setPublicationYear(newYear);
        }

        saveBooks();
        return true;
    }

    public List<String> getBookPages(Book book, int linesPerPage) {
        return FileManager.readBookPages(book.getTextFilePath(), linesPerPage);
    }

    public String readFullText(int bookId) {

        Optional<Book> op = findBookById(bookId);

        if (op.isEmpty()) {
            return "";
        }

        return FileManager.readFullText(op.get().getTextFilePath());
    }

    public boolean editBookContent(int bookId, String newContent) throws IOException {

        Optional<Book> op = findBookById(bookId);

        if (op.isEmpty()) {
            return false;
        }

        FileManager.writeBookText(op.get().getTextFilePath(), newContent);
        return true;
    }

    public int countLines(Book book) {
        return FileManager.countLines(book.getTextFilePath());
    }
}
