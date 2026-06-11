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

        Optional<Book> opt = findBookById(bookId);
        if (opt.isEmpty()) {
            return false;
        }

        Book book = opt.get();

        if (newTitle != null && !newTitle.isBlank()) {
            book.setTitle(newTitle);
        }

        if (newAuthor != null && !newAuthor.isBlank()) {
            book.setAuthor(newAuthor);
        }

        if (newPublisher != null && !newPublisher.isBlank()) {
            book.setPublisher(newPublisher);
        }

        if (newYear != null) {
            book.setPublicationYear(newYear);
        }

        saveBooks();
        return true;
    }

    public List<String> getBookPages(Book book, int linesPerPage) {
        return FileManager.readBookPages(book.getTextFilePath(), linesPerPage);
    }


    public String readFullText(int bookId) {
        return findBookById(bookId).map(b -> FileManager.readFullText(b.getTextFilePath())).orElse("");
    }


    public boolean editBookContent(int bookId, String newContent) throws IOException {

        Optional<Book> opt = findBookById(bookId);
        if (opt.isEmpty()) return false;

        FileManager.writeBookText(opt.get().getTextFilePath(), newContent);

        return true;
    }

    public int countLines(Book book) {
        return FileManager.countLines(book.getTextFilePath());
    }
}
