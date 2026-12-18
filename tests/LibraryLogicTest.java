import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Optional self-check for the library logic. It does not open any window,
 * so it is a quick way to prove the fee and borrow/return rules work.
 * It is not part of the assignment - you can delete the tests folder.
 */
public class LibraryLogicTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 12, 9);

        // 1. A book borrowed 20 days ago is 6 days late (14-day loan) at 2.00 EGP a day.
        Library library = new Library();
        Book book = library.addBook("Effective Java", "Joshua Bloch", 2018, "978-0134685991", 412);
        library.borrowItem(book, "Sara Ahmed", today.minusDays(20));
        check("book is borrowed", book.isBorrowed());
        check("book is 6 days late", book.daysLate(today) == 6);
        ReturnResult bookReturn = library.returnItem(book, today);
        check("book fee is 12.00", bookReturn.getFee() == 12.00);
        check("book is available again", !book.isBorrowed());
        check("book can be borrowed again", book.getBorrowedBy() == null);

        // 2. A magazine borrowed 10 days ago is 3 days late (7-day loan) at 1.00 EGP a day.
        Magazine magazine = library.addMagazine("Java Magazine", "Oracle", 2025, 47);
        library.borrowItem(magazine, "Omar", today.minusDays(10));
        check("magazine is 3 days late", magazine.daysLate(today) == 3);
        ReturnResult magazineReturn = library.returnItem(magazine, today);
        check("magazine fee is 3.00", magazineReturn.getFee() == 3.00);

        // 3. Returning inside the loan period costs nothing.
        Book onTime = library.addBook("Clean Code", "Robert C. Martin", 2008, "978-0132350884", 464);
        library.borrowItem(onTime, "Mona", today.minusDays(10));
        check("on-time book has 0 late days", onTime.daysLate(today) == 0);
        check("on-time return costs nothing", library.returnItem(onTime, today).getFee() == 0.0);

        // 4. Polymorphism: same call, different result, through LibraryItem references.
        List<LibraryItem> items = new ArrayList<>();
        items.add(new Book(1, "A Book", "An Author", 2020, "111", 100));
        items.add(new Magazine(2, "A Magazine", "A Publisher", 2020, 5));
        double bookFee = 0;
        double magazineFee = 0;
        for (LibraryItem item : items) {
            if (item instanceof Book) {
                bookFee = item.calculateLateFee(5);
            } else {
                magazineFee = item.calculateLateFee(5);
            }
            check("details mention the type: " + item.getType(),
                    item.getDetails().contains(item.getType()));
        }
        check("5 late days on a book costs 10.00", bookFee == 10.00);
        check("5 late days on a magazine costs 5.00", magazineFee == 5.00);

        // 5. Rules the classes enforce themselves (encapsulation with validation).
        check("double borrow is refused", throwsIllegalState(library, book, today));
        check("empty member name is refused", throwsIllegalArgumentOnBorrow());
        check("bad page count is refused", throwsIllegalArgumentOnPages());

        // 6. The item list cannot be changed from outside the Library.
        check("item list is read-only", throwsUnsupported(library));

        System.out.println();
        System.out.println(passed + " checks passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static boolean throwsIllegalState(Library library, LibraryItem item, LocalDate today) {
        library.borrowItem(item, "Ali", today);
        try {
            library.borrowItem(item, "Hassan", today);
            return false;
        } catch (IllegalStateException expected) {
            return true;
        }
    }

    private static boolean throwsIllegalArgumentOnBorrow() {
        Book fresh = new Book(99, "Fresh Book", "Someone", 2021, "123", 10);
        try {
            fresh.borrow("   ", LocalDate.now());
            return false;
        } catch (IllegalArgumentException expected) {
            return true;
        }
    }

    private static boolean throwsIllegalArgumentOnPages() {
        try {
            new Book(9, "Bad Book", "Someone", 2020, "999", -5);
            return false;
        } catch (IllegalArgumentException expected) {
            return true;
        }
    }

    private static boolean throwsUnsupported(Library library) {
        try {
            library.getItems().clear();
            return false;
        } catch (UnsupportedOperationException expected) {
            return true;
        }
    }

    private static void check(String what, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + what);
        } else {
            failed++;
            System.out.println("FAIL  " + what);
        }
    }
}
