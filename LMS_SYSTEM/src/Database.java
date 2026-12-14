package Library;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** File-backed repository. Data is stored in ./data so the project is portable. */
public class Database {
    private final ArrayList<User> users = new ArrayList<>();
    private final ArrayList<Book> books = new ArrayList<>();
    private final ArrayList<Order> orders = new ArrayList<>();
    private final ArrayList<Borrowing> borrowings = new ArrayList<>();

    private final Path folder = Paths.get("data");
    private final Path usersfile = folder.resolve("Users.txt");
    private final Path booksfile = folder.resolve("Books.txt");
    private final Path ordersfile = folder.resolve("Orders.txt");
    private final Path borrowingsfile = folder.resolve("Borrowings.txt");

    public Database() {
        try {
            Files.createDirectories(folder);
            for (Path file : List.of(usersfile, booksfile, ordersfile, borrowingsfile)) {
                if (Files.notExists(file)) Files.createFile(file);
            }
            getUsers(); getBooks(); getOrders(); getBorrowings();
        } catch (IOException e) {
            throw new IllegalStateException("Unable to initialize library data folder: " + folder.toAbsolutePath(), e);
        }
    }

    public void AddUser(User user) {
        if (user == null || user.getName() == null || user.getName().isBlank()) throw new IllegalArgumentException("User name is required.");
        if (userExists(user.getName())) throw new IllegalArgumentException("A user with this name already exists.");
        users.add(user); saveUsers();
    }

    public int login(String phone, String email) {
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (same(u.getPhoneNumber(), phone) && same(u.getEmail(), email)) return i;
        }
        return -1;
    }

    public User getUser(int index) { return users.get(index); }

    public void AddBook(Book book) {
        if (book == null) throw new IllegalArgumentException("Book is required.");
        if (getBook(book.getName()) >= 0) throw new IllegalArgumentException("A book with this title already exists.");
        if (book.getQty() < 0 || book.getBrwcopies() < 0 || book.getPrice() < 0) throw new IllegalArgumentException("Quantity, borrowing copies and price cannot be negative.");
        books.add(book); saveBooks();
    }

    private void getUsers() {
        for (String raw : readLines(usersfile)) {
            try {
                String line = raw.replace("<NewUser/>", "").trim();
                if (line.isEmpty()) continue;
                String[] a = line.split("<N/>", -1);
                if (a.length < 4) continue;
                users.add("Admin".equalsIgnoreCase(a[3]) ? new Admin(a[0], a[1], a[2]) : new NormalUser(a[0], a[1], a[2]));
            } catch (RuntimeException ex) { System.err.println("Skipping invalid user record: " + ex.getMessage()); }
        }
    }

    private void saveUsers() { writeLines(usersfile, users.stream().map(User::toString).toList()); }
    private void saveBooks() { writeLines(booksfile, books.stream().map(Book::toString2).toList()); }
    private void saveOrders() { writeLines(ordersfile, orders.stream().map(Order::toString2).toList()); }
    private void saveBorrowings() { writeLines(borrowingsfile, borrowings.stream().map(Borrowing::toString2).toList()); }

    private void getBooks() {
        for (String raw : readLines(booksfile)) {
            try { String line = raw.replace("<NewBook/>", "").trim(); if (line.isEmpty()) continue; Book b = parseBook(line); if (b != null) books.add(b); }
            catch (RuntimeException ex) { System.err.println("Skipping invalid book record: " + ex.getMessage()); }
        }
    }

    public Book parseBook(String line) {
        String[] a = line.split("<N/>", -1);
        if (a.length < 7) return null;
        Book b = new Book(a[0], a[1], a[2], a[3], Integer.parseInt(a[4]), Double.parseDouble(a[5]), Integer.parseInt(a[6]));
        return b;
    }

    public ArrayList<Book> getAllBooks() { return books; }
    public int getBook(String name) {
        for (int i = 0; i < books.size(); i++) if (same(books.get(i).getName(), name)) return i;
        return -1;
    }
    public Book getBook(int index) { return books.get(index); }

    public void deleteBook(int index) {
        if (index < 0 || index >= books.size()) return;
        Book target = books.get(index);
        for (Borrowing b : borrowings) if (same(b.getBook().getName(), target.getName())) throw new IllegalStateException("Cannot delete a book that is currently borrowed.");
        books.remove(index); saveBooks();
    }

    public void deleteAllData() {
        users.clear(); books.clear(); orders.clear(); borrowings.clear();
        saveUsers(); saveBooks(); saveOrders(); saveBorrowings();
    }

    public void addOrder(Order order, Book book, int index) {
        if (order == null || book == null || index < 0 || index >= books.size()) throw new IllegalArgumentException("Invalid order details.");
        if (order.getQty() <= 0) throw new IllegalArgumentException("Order quantity must be greater than zero.");
        if (order.getQty() > book.getQty()) throw new IllegalArgumentException("Not enough sale copies are available.");
        orders.add(order); books.set(index, book); saveOrders(); saveBooks();
    }

    private void getOrders() {
        for (String raw : readLines(ordersfile)) {
            try {
                String line = raw.replace("<NewOrder/>", "").trim(); if (line.isEmpty()) continue;
                String[] a = line.split("<N/>", -1); if (a.length < 4) continue;
                int bi = getBook(a[0]); User u = getUserByName(a[1]);
                if (bi >= 0 && u != null) orders.add(new Order(books.get(bi), u, Double.parseDouble(a[2]), Integer.parseInt(a[3])));
            } catch (RuntimeException ex) { System.err.println("Skipping invalid order record: " + ex.getMessage()); }
        }
    }

    public boolean userExists(String name) { return getUserByName(name) != null; }
    private User getUserByName(String name) {
        for (User u : users) if (same(u.getName(), name)) return u;
        return null;
    }
    public ArrayList<Order> getAllOrders() { return orders; }

    private void getBorrowings() {
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        for (String raw : readLines(borrowingsfile)) {
            try {
                String line = raw.replace("<NewBorrowing/>", "").trim(); if (line.isEmpty()) continue;
                String[] a = line.split("<N/>", -1); if (a.length < 5) continue;
                int bi = getBook(a[3]); User u = getUserByName(a[4]);
                if (bi >= 0 && u != null) borrowings.add(new Borrowing(LocalDate.parse(a[0], fmt), LocalDate.parse(a[1], fmt), books.get(bi), u));
            } catch (RuntimeException ex) { System.err.println("Skipping invalid borrowing record: " + ex.getMessage()); }
        }
    }

    public void borrowBook(Borrowing borrowing, Book book, int index) {
        if (index < 0 || index >= books.size() || book.getBrwcopies() < 0) throw new IllegalArgumentException("Invalid borrowing details.");
        borrowings.add(borrowing); books.set(index, book); saveBorrowings(); saveBooks();
    }
    public ArrayList<Borrowing> getBrws() { return borrowings; }
    public void returnBook(Borrowing borrowing, Book book, int index) {
        if (index < 0 || index >= books.size()) throw new IllegalArgumentException("Book record was not found.");
        borrowings.remove(borrowing); books.set(index, book); saveBorrowings(); saveBooks();
    }

    private static boolean same(String a, String b) { return a != null && b != null && a.trim().equalsIgnoreCase(b.trim()); }
    private List<String> readLines(Path path) {
        try { return Files.readAllLines(path, StandardCharsets.UTF_8); }
        catch (IOException e) { System.err.println("Unable to read " + path + ": " + e.getMessage()); return List.of(); }
    }
    private void writeLines(Path path, List<String> lines) {
        try { Files.write(path, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING); }
        catch (IOException e) { throw new IllegalStateException("Unable to save " + path + ": " + e.getMessage(), e); }
    }
}
