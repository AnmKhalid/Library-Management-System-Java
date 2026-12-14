package Library;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ReturnBook implements IOOperation {

    @Override
    public void oper(Database database, User user) {

        JFrame frame = Main.frame(400, 210);
        frame.setLayout(new BorderLayout());

        JLabel title = Main.title("Return book");
        frame.getContentPane().add(title, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridLayout(2, 2, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        panel.setBackground(null);
        JLabel label = Main.label("Book Name:");
        JTextField name = Main.textfield();
        JButton returnbook = Main.button("Return Book");
        JButton cancel = Main.button("Cancel");
        panel.add(label);
        panel.add(name);
        panel.add(returnbook);
        panel.add(cancel);

        returnbook.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                if (name.getText().toString().matches("")) {
                    JOptionPane.showMessageDialog(new JFrame(), "Book name cannot be empty!");
                    return;
                }
                Borrowing matchingBorrowing = null;
                for (Borrowing b : database.getBrws()) {
                    if (b.getBook().getName().equalsIgnoreCase(name.getText().trim()) &&
                            b.getUser().getName().equalsIgnoreCase(user.getName())) {
                        matchingBorrowing = b;
                        break;
                    }
                }
                if (matchingBorrowing == null) {
                    JOptionPane.showMessageDialog(new JFrame(), "You didn't borrow this book!");
                    return;
                }
                Book book = matchingBorrowing.getBook();
                int i = database.getBook(book.getName());
                int overdueDays = matchingBorrowing.getDaysLeft();
                if (overdueDays > 0) {
                    JOptionPane.showMessageDialog(new JFrame(), "You are late by " + overdueDays +
                            " day(s). Fine: " + (overdueDays * 50));
                }
                book.setBrwcopies(book.getBrwcopies()+1);
                database.returnBook(matchingBorrowing, book, i);
                JOptionPane.showMessageDialog(new JFrame(), "Book returned. Thank you!");
                frame.dispose();
            }
        });

        cancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
            }
        });

        frame.getContentPane().add(panel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

}
