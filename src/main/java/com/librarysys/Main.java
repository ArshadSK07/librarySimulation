package com.librarysys;

import com.librarysys.dao.BookDAO;
import com.librarysys.dao.BookDAOImpl;
import com.librarysys.dao.FineDAO;
import com.librarysys.dao.FineDAOImpl;
import com.librarysys.dao.LoanDAO;
import com.librarysys.dao.LoanDAOImpl;
import com.librarysys.dao.MemberDAO;
import com.librarysys.dao.MemberDAOImpl;
import com.librarysys.exception.BookNotAvailableException;
import com.librarysys.exception.MemberNotFoundException;
import com.librarysys.model.Book;
import com.librarysys.model.Fine;
import com.librarysys.model.Loan;
import com.librarysys.model.Member;
import com.librarysys.service.LibraryService;
import com.librarysys.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Console UI entry point for the Library Management System.
 * Keeps all SQL out of the UI layer by delegating to DAOs and {@link LibraryService}.
 */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final LibraryService libraryService = new LibraryService();
    private static final BookDAO bookDAO = new BookDAOImpl();
    private static final MemberDAO memberDAO = new MemberDAOImpl();
    private static final LoanDAO loanDAO = new LoanDAOImpl();
    private static final FineDAO fineDAO = new FineDAOImpl();

    public static void main(String[] args) {
        if (!checkDatabaseConnection()) {
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1 -> addMember();
                    case 2 -> viewAllMembers();
                    case 3 -> addBook();
                    case 4 -> viewAllBooks();
                    case 5 -> searchBooks();
                    case 6 -> issueBook();
                    case 7 -> returnBook();
                    case 8 -> viewMemberLoans();
                    case 9 -> viewOverdueBooks();
                    case 10 -> viewAndPayFines();
                    case 0 -> {
                        running = false;
                        System.out.println("Exiting... Goodbye!");
                    }
                    default -> System.out.println("Invalid choice, try again.");
                }
            } catch (BookNotAvailableException | MemberNotFoundException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
        sc.close();
    }

    private static boolean checkDatabaseConnection() {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("Database connected: " + !conn.isClosed());
            return true;
        } catch (SQLException e) {
            System.out.println("Could not connect to MySQL database: " + e.getMessage());
            System.out.println("Check that MySQL is running, sql/schema.sql was executed, and src/main/resources/db.properties is configured.");
            return false;
        }
    }

    private static void printMenu() {
        System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
        System.out.println("1.  Add Member");
        System.out.println("2.  View All Members");
        System.out.println("3.  Add Book");
        System.out.println("4.  View All Books");
        System.out.println("5.  Search Books");
        System.out.println("6.  Issue Book");
        System.out.println("7.  Return Book");
        System.out.println("8.  View Member's Loan History");
        System.out.println("9.  View Overdue Books");
        System.out.println("10. View / Pay Unpaid Fines");
        System.out.println("0.  Exit");
    }

    private static void addMember() throws SQLException {
        String name = readNonEmpty("Name: ");
        String email = readNonEmpty("Email: ");
        System.out.print("Phone (optional): ");
        String phone = sc.nextLine().trim();

        Member m = new Member();
        m.setName(name);
        m.setEmail(email);
        m.setPhone(phone);
        memberDAO.add(m);
        System.out.println("Member added successfully. Member ID: " + m.getMemberId());
    }

    private static void viewAllMembers() throws SQLException {
        List<Member> members = memberDAO.getAll();
        if (members.isEmpty()) {
            System.out.println("No members found.");
            return;
        }
        for (Member m : members) {
            System.out.printf("[%d] %s | Email: %s | Phone: %s%n",
                    m.getMemberId(), m.getName(), m.getEmail(),
                    m.getPhone() == null || m.getPhone().isEmpty() ? "-" : m.getPhone());
        }
    }

    private static void addBook() throws SQLException {
        String title = readNonEmpty("Title: ");
        System.out.print("Author: ");
        String author = sc.nextLine().trim();
        String isbn = readNonEmpty("ISBN: ");
        int copies = readPositiveInt("Number of copies: ");

        Book b = new Book();
        b.setTitle(title);
        b.setAuthor(author);
        b.setIsbn(isbn);
        b.setTotalCopies(copies);
        b.setAvailableCopies(copies);
        bookDAO.add(b);
        System.out.println("Book added successfully. Book ID: " + b.getBookId());
    }

    private static void viewAllBooks() throws SQLException {
        printBooks(bookDAO.getAll(), "No books in library yet.");
    }

    private static void searchBooks() throws SQLException {
        System.out.print("Enter title/author keyword: ");
        String keyword = sc.nextLine().trim();
        printBooks(bookDAO.search(keyword), "No books found.");
    }

    private static void printBooks(List<Book> books, String emptyMessage) {
        if (books.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (Book b : books) {
            System.out.printf("[%d] %s by %s (ISBN: %s) | Available: %d/%d%n",
                    b.getBookId(), b.getTitle(), b.getAuthor(), b.getIsbn(),
                    b.getAvailableCopies(), b.getTotalCopies());
        }
    }

    private static void issueBook() throws SQLException {
        int bookId = readPositiveInt("Book ID: ");
        int memberId = readPositiveInt("Member ID: ");
        libraryService.issueBook(bookId, memberId);
        System.out.println("Book issued successfully. Due in 14 days.");
    }

    private static void returnBook() throws SQLException {
        int loanId = readPositiveInt("Loan ID: ");
        libraryService.returnBook(loanId);
        System.out.println("Book returned. Any applicable overdue fine has been recorded.");
    }

    private static void viewMemberLoans() throws SQLException {
        int memberId = readPositiveInt("Member ID: ");
        List<Loan> loans = loanDAO.getByMemberId(memberId);
        if (loans.isEmpty()) {
            System.out.println("No loan history found.");
            return;
        }
        for (Loan l : loans) {
            System.out.printf("Loan#%d | Book:%d | Issued:%s | Due:%s | Returned:%s | Status:%s%n",
                    l.getLoanId(), l.getBookId(), l.getIssueDate(),
                    l.getDueDate(), l.getReturnDate(), l.getStatus());
        }
    }

    private static void viewOverdueBooks() throws SQLException {
        List<Loan> overdue = loanDAO.getOverdueLoans();
        if (overdue.isEmpty()) {
            System.out.println("No overdue books.");
            return;
        }
        for (Loan l : overdue) {
            System.out.printf("Loan#%d | Book:%d | Member:%d | Due:%s%n",
                    l.getLoanId(), l.getBookId(), l.getMemberId(), l.getDueDate());
        }
    }

    private static void viewAndPayFines() throws SQLException {
        List<Fine> unpaid = fineDAO.getUnpaidFines();
        if (unpaid.isEmpty()) {
            System.out.println("No unpaid fines.");
            return;
        }
        for (Fine f : unpaid) {
            System.out.printf("Fine#%d | Loan:%d | Amount: %.2f | Paid: %s%n",
                    f.getFineId(), f.getLoanId(), f.getAmount(), f.isPaid());
        }
        int fineId = readInt("Enter Fine ID to mark as paid (or 0 to go back): ");
        if (fineId <= 0) {
            return;
        }
        if (fineDAO.markPaid(fineId)) {
            System.out.println("Fine#" + fineId + " marked as paid.");
        } else {
            System.out.println("Fine#" + fineId + " not found or already paid.");
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int val = readInt(prompt);
            if (val > 0) {
                return val;
            }
            System.out.println("Please enter a number greater than 0.");
        }
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextInt()) {
            System.out.print("Enter a valid number: ");
            sc.next();
        }
        int val = sc.nextInt();
        sc.nextLine();
        return val;
    }
}
