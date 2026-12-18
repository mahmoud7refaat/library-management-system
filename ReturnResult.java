/**
 * Small value object that carries the outcome of returning one item back to the GUI.
 * Keeping it in its own class keeps Library free of any user-interface code.
 */
public class ReturnResult {

    private final String itemTitle;
    private final int daysHeld;
    private final int daysLate;
    private final double fee;

    public ReturnResult(String itemTitle, int daysHeld, int daysLate, double fee) {
        this.itemTitle = itemTitle;
        this.daysHeld = daysHeld;
        this.daysLate = daysLate;
        this.fee = fee;
    }

    public String getItemTitle() {
        return itemTitle;
    }

    public int getDaysHeld() {
        return daysHeld;
    }

    public int getDaysLate() {
        return daysLate;
    }

    public double getFee() {
        return fee;
    }

    /** Text for the JOptionPane shown after a return. */
    public String describe() {
        StringBuilder text = new StringBuilder();
        text.append("Item: ").append(itemTitle).append('\n');
        text.append("Days kept: ").append(daysHeld).append('\n');
        if (daysLate == 0) {
            text.append("Returned within the loan period - no late fee.");
        } else {
            text.append("Days late: ").append(daysLate).append('\n');
            text.append(String.format("Late fee: %.2f EGP", fee));
        }
        return text.toString();
    }
}
