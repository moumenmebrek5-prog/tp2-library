package Library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LibraryTest {

private static final String ISBN = "978-0-00-000001-1";
private static final LocalDate DAY =
        LocalDate.of(2026, 10, 1);

private Library library;

@BeforeEach
void setUp() {

    library = new Library();

    library.addBook(
        new Book(ISBN, "Software Engineering", 2016)
    );

    library.addCopy(ISBN, "C-001");

    library.registerMember(
        new Member("M-01", "First member")
    );
}

@Test
void lendingMakesTheCopyUnavailable() {

    Loan loan = library.lend("M-01", "C-001", DAY);

    assertFalse(library.findCopy("C-001").isAvailable());

    assertEquals(DAY.plusDays(14), loan.getDueDate());
}

@Test
void returningMakesTheCopyAvailable() {

    library.lend("M-01", "C-001", DAY);

    library.returnCopy("C-001", DAY.plusDays(5));

    assertTrue(library.findCopy("C-001").isAvailable());
}

@Test
void unknownMemberCausesException() {

    assertThrows(IllegalArgumentException.class, () ->
        library.lend("M-99", "C-001", DAY)
    );
}

@Test
void unavailableCopyCannotBeLentAgain() {

    library.lend("M-01", "C-001", DAY);

    assertThrows(IllegalStateException.class, () ->
        library.lend("M-01", "C-001", DAY)
    );
}

@Test
void loanIsLateAfterDueDate() {

    Loan loan = library.lend("M-01", "C-001", DAY);

    assertTrue(loan.isLate(DAY.plusDays(15)));
}

@Test
void loanIsNotLateOnDueDate() {

    Loan loan = library.lend("M-01", "C-001", DAY);

    assertFalse(loan.isLate(DAY.plusDays(14)));
}
}
