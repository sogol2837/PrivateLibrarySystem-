package library.util;

import library.model.Book;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    public static final String BOOKS_TEXT_DIR = "data/books_text/";
    public static final String BOOK_LIST_CSV = "data/Book_List.txt";

    public static List<Book> loadBooksFromCSV() {

        List<Book> books = new ArrayList<>();

        try (BufferedReader br =
                     new BufferedReader(new FileReader(BOOK_LIST_CSV))) {

            String line;

            br.readLine();

            int id = 1;

            while ((line = br.readLine()) != null) {

                String[] parts = line.split(",");

                books.add(new Book(
                        id++,
                        parts[0].trim(),
                        parts[4].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        Integer.parseInt(parts[3].trim())
                ));
            }

        } catch (Exception e) {
            System.out.println("Error loading books");
        }

        return books;
    }


    public static void saveBooksToCSV(List<Book> books) {

        try (BufferedWriter bw =
                     new BufferedWriter(new FileWriter(BOOK_LIST_CSV))) {

            bw.write("title,author,publisher,year,file");
            bw.newLine();

            for (Book b : books) {

                bw.write(
                        b.getTitle() + "," +
                                b.getAuthor() + "," +
                                b.getPublisher() + "," +
                                b.getPublicationYear() + "," +
                                b.getTextFilePath()
                );

                bw.newLine();
            }

        } catch (Exception e) {
            System.out.println("Error saving books");
        }
    }


    public static List<String> readBookPages(
            String filePath,
            int linesPerPage) {

        List<String> pages = new ArrayList<>();

        File file = new File(filePath);

        if (!file.exists()) {
            pages.add("File not found");
            return pages;
        }

        try (BufferedReader br =
                     new BufferedReader(new FileReader(file))) {

            String line;
            StringBuilder page = new StringBuilder();

            int count = 0;

            while ((line = br.readLine()) != null) {

                page.append(line).append("\n");
                count++;

                if (count == linesPerPage) {
                    pages.add(page.toString());
                    page = new StringBuilder();
                    count = 0;
                }
            }

            if (!page.isEmpty()) {
                pages.add(page.toString());
            }

        } catch (Exception e) {
            pages.clear();
            pages.add(e.getMessage());
        }

        return pages;
    }



    public static int countLines(String filePath) {

        int count = 0;

        try (BufferedReader br =
                     new BufferedReader(new FileReader(filePath))) {

            while (br.readLine() != null) {
                count++;
            }

        } catch (Exception e) {
            System.out.println("Error");
        }

        return count;
    }



    public static void writeBookText(
            String filePath,
            String content) throws IOException {

        BufferedWriter bw =
                new BufferedWriter(new FileWriter(filePath));

        bw.write(content);
        bw.close();
    }



    public static String readFullText(String filePath) {

        StringBuilder sb = new StringBuilder();

        try (BufferedReader br =
                     new BufferedReader(new FileReader(filePath))) {

            String line;

            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }

        } catch (Exception e) {
            return "";
        }

        return sb.toString();
    }
}