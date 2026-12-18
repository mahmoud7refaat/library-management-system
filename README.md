# Library Management System (Java Swing)

**OOP Project 1st 2027 - Faculty of Computers & Information**

A desktop library application. It adds books and magazines, borrows them, returns them and
calculates late fees, while showing the four OOP concepts the project asks for: abstraction,
inheritance, encapsulation and polymorphism.

![The main window](screenshot.png)

---

## 1. Run it in VS Code (recommended)

1. Install **VS Code**, then install the **Extension Pack for Java** (by Microsoft)
   from the Extensions panel on the left.
2. In VS Code: **File > Open Folder...** and choose this `LibraryManagementSystem` folder
   (the folder that contains `Main.java`). Open the folder itself, not a single file.
3. Wait a few seconds. The Java extension compiles the files in the background and shows a small
   `Run | Debug` line above `public class Main`.
4. Open `Main.java` and click **Run**, or press `F5`, or right-click `Main.java` in the Explorer
   and choose **Run Java**.
5. The window opens. That is the whole program.

There is no `package` declaration, no build tool and no external library, so VS Code needs no
extra setup: every class is in the default package in this one flat folder.

If the **Run** button does not appear, open the Command Palette (`Ctrl+Shift+P`), run
**Java: Configure Java Runtime**, and make sure a JDK is selected (JDK 17 or newer is best).

## 2. Run it from a terminal instead

From inside this folder:

```bash
javac -d out *.java
java -cp out Main
```

On Windows PowerShell or CMD the two commands are the same:

```bat
javac -d out *.java
java -cp out Main
```

Requirements: JDK 8 or newer (`javac` and `java` on your PATH). Nothing else to install.

---

## 3. How to demo it (2 minutes)

The app starts with five sample items, and **Book #1 is already borrowed 20 days ago**, so the
late-fee feature has something to show immediately.

1. Click **Book #1** in the list. The panel on the right shows its details and
   `Late now: 6 day(s), fee 12.00 EGP` (14-day loan, 20 days kept).
2. Click **Calculate Late Fee** to see the fee in a dialog: borrow date, due date, days late, fee.
3. Click **Return**. The dialog says *Days kept: 20, Days late: 6, Late fee: 12.00 EGP*,
   and the item goes back to **Available** (green).
4. Click **Borrow**, type a member name, and press OK. The item turns red, and the dialog shows the
   borrow date and the due date for that item type.
5. Click **Add Book** or **Add Magazine**, fill the form and press OK. The new item appears in the
   list and in the details panel. Bad input (empty title, negative pages, letters in the year field)
   is refused with a clear message instead of crashing.

## 4. Loan rules

| Item type | Loan period | Late fee | Where the rule lives |
|-----------|-------------|----------|----------------------|
| Book      | 14 days     | 2.00 EGP per late day | `Book.LOAN_PERIOD_DAYS`, `Book.calculateLateFee` |
| Magazine  | 7 days      | 1.00 EGP per late day | `Magazine.LOAN_PERIOD_DAYS`, `Magazine.calculateLateFee` |

The same rules are printed at the top of the window, so the marker can see them while you demo.
A day is counted from the borrow date to the return date; anything inside the loan period costs
nothing.

---

## 5. Where each OOP concept is (for the discussion)

| Concept | Where it is in the code |
|---------|-------------------------|
| **Abstraction** | `LibraryItem` is an `abstract class`. It declares `getDetails()`, `calculateLateFee(int daysLate)`, `getLoanPeriodDays()` and `getType()` with **no body**, so `new LibraryItem(...)` is impossible: only `Book` and `Magazine` can be created. The rest of the program (the `Library` class and the whole GUI) only ever talks to `LibraryItem`. |
| **Inheritance** | `Book extends LibraryItem` and `Magazine extends LibraryItem`. Both call `super(id, title, author, year)` in their constructor, and both inherit `id`, `title`, `author`, `year` plus the whole borrow/return state and the `daysLate()` / `getDueDate()` logic. `Book` adds `isbn` and `pages`; `Magazine` adds `publisher` and `issueNumber`. |
| **Encapsulation** | Every field in `LibraryItem`, `Book` and `Magazine` is `private`; the only way in or out is a getter or a setter. The setters validate: `setTitle` rejects empty text, `setPages` rejects 0 or negative, `setYear` rejects impossible years, `setIssueNumber` rejects 0 or negative. The loan state can only be changed through `borrow()` and `clearLoan()`, which enforce their own rules. `Library.getItems()` returns an **unmodifiable** list so no outside code can add or remove items behind the library's back. |
| **Polymorphism** | `Library` stores everything in one `List<LibraryItem>`, and the GUI fills the `JList` from it. When the code calls `item.calculateLateFee(daysLate)` or `item.getDetails()`, Java runs the `Book` version for a book and the `Magazine` version for a magazine, without a single `if`. `ItemCellRenderer` does the same: it draws each row by calling `getDetails()` through a `LibraryItem` reference, so book rows and magazine rows look different with no type check. Swing itself is used polymorphically too: `JFrame`, `JList`, `JButton`, `JOptionPane`. |
| Bonus: template method | `LibraryItem.daysLate()` and `getDueDate()` are written once in the parent, and they call `getLoanPeriodDays()`, which each subclass defines. So the 14-day and 7-day rules both come out of the same shared code. |

## 6. The classes

| File | What it does |
|------|--------------|
| `LibraryItem.java` | Abstract parent: shared fields, encapsulation, `daysLate()`, `getDueDate()`, `borrow()`, `clearLoan()`, and the abstract methods. |
| `Book.java` | `extends LibraryItem`. Adds `isbn` and `pages`, 14-day loan, 2.00 EGP per late day. |
| `Magazine.java` | `extends LibraryItem`. Adds `publisher` and `issueNumber`, 7-day loan, 1.00 EGP per late day. |
| `Library.java` | The service class: `List<LibraryItem>`, `addBook()`, `addMagazine()`, `borrowItem()`, `returnItem()`, `countBorrowed()`. No GUI code inside. |
| `ReturnResult.java` | Small value object carrying the outcome of one return (days kept, days late, fee) back to the window. |
| `LibraryFrame.java` | The window: `JFrame` + `JSplitPane` + `JList` + `JButton`s + `JOptionPane` dialogs. |
| `ItemCellRenderer.java` | Draws each row of the `JList` by calling `getDetails()` on a `LibraryItem`. |
| `Main.java` | Entry point. Sets the look and feel, then opens the window on the Event Dispatch Thread. |
| `tests/LibraryLogicTest.java` | Optional self-check of the rules with no GUI (see below). Not part of the assignment; delete the `tests` folder if you do not want it. |

## 7. Optional: check the logic without opening the window

```bash
javac -d out *.java
javac -cp out -d out tests/LibraryLogicTest.java
java -cp out LibraryLogicTest
```

It prints 17 `PASS` lines covering the fee arithmetic, on-time returns, the two different fee
rules for the same call, and the errors the classes refuse (double borrow, empty member name,
negative page count, changing the item list from outside).

## 8. Questions a marker may ask

**Why is `calculateLateFee` abstract instead of one method with a rate field?**
Because the exercise is about polymorphism: each item type owns its own rule. A single method
with a rate field would work, but then `Book` and `Magazine` would not need their own behaviour.
`Book` charges 2.00 per day, `Magazine` 1.00, and the caller does not care which one it holds.

**How does the program stop a member borrowing an item twice?**
`LibraryItem.borrow()` throws `IllegalStateException` if the item is already out, and the GUI
checks first and shows a warning dialog instead of letting it happen.

**Where is the input validated?**
In the setters of the model classes (that is the encapsulation), and in the dialog loops in
`LibraryFrame`, which show the message from the exception and let the user fix the form.

**Is the data saved when the program closes?**
No. Items live in an `ArrayList` in memory, which is what the assignment asks for. Adding
persistence (a text file or a database) would be the natural next step and needs no change to
the OOP structure: only `Library` would change.

**Why does the list keep working when a new type is added?**
The `JList` and the `Library` only know `LibraryItem`. Adding, say, a `DVD` class that extends
`LibraryItem` and implements the four abstract methods would appear in the list and get fees
with no change to the GUI code.
