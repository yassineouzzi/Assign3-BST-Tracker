package appDomain;

import java.util.ArrayList;

/**
 * One error code found in the log files along with everything tracked about it.
 * <p>
 * An error code follows the {@code XXX-1234} pattern (three letters, a hyphen,
 * four digits). Each instance keeps the code itself, how many times it was
 * seen, and the file name and line number of every place it appeared.
 * </p>
 *
 * <p>
 * The tree supplied by the group stores {@link String} elements only, so an
 * instance is written into the tree as a single record string by
 * {@link #toRecord()} and read back out again by {@link #fromRecord(String)}.
 * Because every record begins with the fixed width code, the lexicographic
 * ordering of the records is the same as the ordering of the codes.
 * </p>
 */
public class ErrorCode
{
    /** Separates the code, the frequency and the occurrence list in a record. */
    private static final String FIELD_SEPARATOR = "|";

    /** Separates one occurrence from the next inside a record. */
    private static final String OCCURRENCE_SEPARATOR = ";";

    /** The error code in {@code XXX-1234} form. */
    private String code;

    /** How many times this code has been found. */
    private int frequency;

    /** Every place the code was found, as {@code fileName:lineNumber}. */
    private ArrayList<String> occurrences;

    /**
     * Creates a new entry for the given code with no occurrences recorded yet.
     *
     * @param code the error code in {@code XXX-1234} form
     */
    public ErrorCode( String code )
    {
        // I start a fresh entry with nothing counted yet.
        this.code = code;
        this.frequency = 0;
        this.occurrences = new ArrayList<String>();
    }

    /**
     * Returns the error code.
     *
     * @return the code in {@code XXX-1234} form
     */
    public String getCode()
    {
        return code;
    }

    /**
     * Returns how many times this code has been found.
     *
     * @return the frequency count
     */
    public int getFrequency()
    {
        return frequency;
    }

    /**
     * Returns the places this code was found.
     *
     * @return a list of {@code fileName:lineNumber} entries
     */
    public ArrayList<String> getOccurrences()
    {
        return occurrences;
    }

    /**
     * Records one more sighting of this code and adds where it was found.
     *
     * @param fileName   the name of the log file the code was found in
     * @param lineNumber the line of that file the code was found on
     */
    public void addOccurrence( String fileName, int lineNumber )
    {
        // I count this sighting and remember exactly where it came from.
        frequency++;
        occurrences.add( fileName + ":" + lineNumber );
    }

    /**
     * Packs this entry into the single string the tree stores in a node.
     *
     * @return the record string for this entry
     */
    public String toRecord()
    {
        // I start the record with the code so the tree stays ordered by code.
        StringBuilder record = new StringBuilder();
        record.append( code );
        record.append( FIELD_SEPARATOR );
        record.append( frequency );
        record.append( FIELD_SEPARATOR );

        // I glue the occurrences together one after another.
        for ( int i = 0; i < occurrences.size(); i++ )
        {
            if ( i > 0 )
            {
                record.append( OCCURRENCE_SEPARATOR );
            }
            record.append( occurrences.get( i ) );
        }

        return record.toString();
    }

    /**
     * Rebuilds an entry from a record string previously made by
     * {@link #toRecord()}.
     *
     * @param record the record string held by a tree node
     * @return the entry the record describes
     */
    public static ErrorCode fromRecord( String record )
    {
        // I split the record back into its three fields.
        String[] fields = record.split( "\\" + FIELD_SEPARATOR, -1 );

        // I rebuild the entry from the code and the saved count.
        ErrorCode errorCode = new ErrorCode( fields[0] );
        errorCode.frequency = Integer.parseInt( fields[1] );

        // I put every saved occurrence back on the list.
        if ( fields[2].length() > 0 )
        {
            String[] places = fields[2].split( OCCURRENCE_SEPARATOR );
            for ( String place : places )
            {
                errorCode.occurrences.add( place );
            }
        }

        return errorCode;
    }

    /**
     * Returns the code, its frequency and all of its occurrences as text for
     * the report.
     *
     * @return a readable description of this entry
     */
    @Override
    public String toString()
    {
        // I lead with the code and how often it showed up.
        StringBuilder text = new StringBuilder();
        text.append( code );
        text.append( " found " );
        text.append( frequency );
        text.append( " time(s)" );

        // I then list every file and line it was found on.
        for ( String place : occurrences )
        {
            text.append( System.lineSeparator() );
            text.append( "    " );
            text.append( place );
        }

        return text.toString();
    }
}
