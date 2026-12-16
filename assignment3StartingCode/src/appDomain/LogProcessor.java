package appDomain;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import implementations.BSTree;
import implementations.BSTreeNode;

/**
 * Reads log files and stores every error code it finds in the group's binary
 * search tree.
 * <p>
 * Each line of a log file is searched for codes in the {@code XXX-1234} form.
 * A code that has not been seen before is added to the tree as a new entry,
 * and a code that is already in the tree has its frequency incremented and the
 * new file name and line number appended. Repeats are therefore handled the
 * same way whether they happen inside one file or across several files: the
 * tree always holds exactly one entry per unique code.
 * </p>
 */
public class LogProcessor
{
    /** Three letters, a hyphen, then four digits. */
    private static final Pattern ERROR_CODE_PATTERN =
        Pattern.compile( "[A-Za-z]{3}-[0-9]{4}" );

    /** Number of characters in a code, used when comparing records. */
    private static final int CODE_LENGTH = 8;

    /** The tree the error code entries are stored in. */
    private BSTree tree;

    /**
     * Creates a processor that fills the given tree.
     *
     * @param tree the tree to store the error code entries in
     */
    public LogProcessor( BSTree tree )
    {
        // I keep hold of the tree I am filling up.
        this.tree = tree;
    }

    /**
     * Reads one log file line by line and records every error code in it.
     *
     * @param path the path of the log file to read
     * @throws IOException if the file cannot be read
     */
    public void process( String path ) throws IOException
    {
        // I only report the file name in the results, not the whole path.
        String fileName = new File( path ).getName();

        try ( BufferedReader reader = new BufferedReader( new FileReader( path ) ) )
        {
            String line = reader.readLine();
            int lineNumber = 1;

            // I walk the file one line at a time, counting as I go.
            while ( line != null )
            {
                // I pull out every code on this line, as a line can hold more than one.
                Matcher matcher = ERROR_CODE_PATTERN.matcher( line );
                while ( matcher.find() )
                {
                    record( matcher.group(), fileName, lineNumber );
                }

                line = reader.readLine();
                lineNumber++;
            }
        }
    }

    /**
     * Stores one sighting of a code, adding a new entry to the tree or
     * updating the entry that is already there.
     *
     * @param code       the error code that was found
     * @param fileName   the log file it was found in
     * @param lineNumber the line it was found on
     */
    private void record( String code, String fileName, int lineNumber )
    {
        // I look for an entry the tree may already hold for this code.
        BSTreeNode node = findNode( code );

        if ( node == null )
        {
            // This code is new to me, so I add a fresh entry to the tree.
            ErrorCode errorCode = new ErrorCode( code );
            errorCode.addOccurrence( fileName, lineNumber );
            tree.add( errorCode.toRecord() );
        }
        else
        {
            // I already have this code, so I bump the count and add the new place.
            ErrorCode errorCode = ErrorCode.fromRecord( node.getElement() );
            errorCode.addOccurrence( fileName, lineNumber );
            node.setElement( errorCode.toRecord() );
        }
    }

    /**
     * Finds the node holding the entry for the given code.
     * <p>
     * The tree is searched by code only, because the rest of the record changes
     * every time a code is seen again.
     * </p>
     *
     * @param code the error code to look for
     * @return the node holding that code, or {@code null} if the tree has none
     */
    private BSTreeNode findNode( String code )
    {
        // An empty tree has no root to start from, so there is nothing to find.
        if ( tree.isEmpty() )
        {
            return null;
        }

        BSTreeNode current = tree.getRoot();

        // I walk down the tree the same way the codes were ordered going in.
        while ( current != null )
        {
            String element = current.getElement();
            int comparison = code.compareTo( element.substring( 0, CODE_LENGTH ) );

            if ( comparison == 0 )
            {
                return current;
            }

            current = ( comparison < 0 ) ? current.getLeft() : current.getRight();
        }

        return null;
    }
}
