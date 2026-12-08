package Code;

/**
 * Anything that can be shown as one row of a report table.
 * The report window only knows "Reportable" - it does not care
 * whether the row is about a student or about a class (polymorphism).
 */
public interface Reportable {

    /** Column titles of the table, in the same order as toRow(). */
    String[] columns();

    /** The values of this object for one table row. */
    Object[] toRow();
}
