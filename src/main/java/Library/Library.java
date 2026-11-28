package Library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Library {

private List<Book> books = new ArrayList<>();
private List<Copy> copies = new ArrayList<>();
private List<Member> members = new ArrayList<>();
private List<Loan> loans = new ArrayList<>();

// Add a book
public void addBook(Book book) {
    books.add(book);
}

// Add a copy
public void addCopy(String isbn, String inventoryNumber) {

    Book book = null;

    for (Book b : books) {
        if (b.getIsbn().equals(isbn)) {
            book = b;
            break;
        }
    }

    if (book == null) {
        throw new IllegalArgumentException("Unknown ISBN");
    }

    copies.add(new Copy(inventoryNumber, book));
}

// Register a member
public void registerMember(Member member) {
    members.add(member);
}

// Find a copy
public Copy findCopy(String inventoryNumber) {

    for (Copy c : copies) {
        if (c.getInventoryNumber().equals(inventoryNumber)) {
            return c;
        }
    }

    return null;
}

// Find a member
private Member findMember(String number) {

    for (Member m : members) {
        if (m.getNumber().equals(number)) {
            return m;
        }
    }

    return null;
}

// Lend a copy
public Loan lend(String memberNumber,
                 String inventoryNumber,
                 LocalDate today) {

    Member member = findMember(memberNumber);
    Copy copy = findCopy(inventoryNumber);

    if (member == null || copy == null) {
        throw new IllegalArgumentException("Unknown member or copy");
    }

    if (!copy.isAvailable()) {
        throw new IllegalStateException("Copy is not available");
    }

    int count = 0;

    for (Loan loan : loans) {
        if (loan.isOpen()
                && loan.getMember().getNumber().equals(memberNumber)) {
            count++;
        }
    }

    if (count >= 5) {
        throw new IllegalStateException("Maximum 5 loans allowed");
    }

    Loan loan = new Loan(member, copy, today);

    loans.add(loan);

    copy.setAvailable(false);

    return loan;
}

// Return a copy
public void returnCopy(String inventoryNumber, LocalDate today) {

    Copy copy = findCopy(inventoryNumber);

    if (copy == null) {
        throw new IllegalArgumentException("Unknown copy");
    }

    for (Loan loan : loans) {

        if (loan.getCopy() == copy && loan.isOpen()) {

            loan.close(today);

            copy.setAvailable(true);

            return;
        }
    }

    throw new IllegalStateException("Copy has no open loan");
}
}