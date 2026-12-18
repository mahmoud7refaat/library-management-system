import java.awt.Color;
import java.awt.Component;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

/**
 * Draws one row of the JList.
 *
 * POLYMORPHISM IN THE UI: the renderer only knows LibraryItem. It calls getDetails()
 * and isBorrowed() through the abstract type, and each row automatically looks
 * different depending on which subclass is behind it. No if/else on the type needed.
 */
public class ItemCellRenderer extends DefaultListCellRenderer {

    private static final long serialVersionUID = 1L;

    private static final Color BORROWED_COLOR = new Color(0xB0, 0x2A, 0x2A);
    private static final Color AVAILABLE_COLOR = new Color(0x1B, 0x5E, 0x20);

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof LibraryItem) {
            LibraryItem item = (LibraryItem) value;
            setText(item.getDetails());
            if (!isSelected) {
                setForeground(item.isBorrowed() ? BORROWED_COLOR : AVAILABLE_COLOR);
            }
        }
        return this;
    }
}
