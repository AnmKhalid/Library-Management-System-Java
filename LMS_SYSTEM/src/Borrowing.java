package Library;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;

public class Borrowing {

    LocalDate start;
    LocalDate finish;
    int daysleft;
    Book book;
    User user;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Borrowing(Book book, User user) {
        start = LocalDate.now();
        finish = start.plusDays(14);
        daysleft = (int) ChronoUnit.DAYS.between(start, finish);
        this.book = book;
        this.user = user;
    }

    public Borrowing(LocalDate start, LocalDate finish, Book book, User user) {
        this.start = start;
        this.finish = finish;
        this.daysleft = (int) ChronoUnit.DAYS.between(finish, LocalDate.now());
        this.book = book;
        this.user = user;
    }

    public String getStart() {
        return formatter.format(start);
    }

    public String getFinish() {
        return formatter.format(finish);
    }

    public int getDaysLeft() {
        return (int) ChronoUnit.DAYS.between(finish, LocalDate.now());
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String toString() {
        return "Borrowing time: "+start+"\nExpiry date: "+finish+"\nDays left: "+daysleft;
    }

    public String toString2() {
        return getStart()+"<N/>"+getFinish()+"<N/>"+getDaysLeft()+"<N/>"+book.getName()+"<N/>"+
                user.getName()+"<N/>";
    }

}
