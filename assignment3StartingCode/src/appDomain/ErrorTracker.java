package appDomain;

import java.io.IOException;

import implementations.BSTree;
import implementations.RepositoryManager;
import utilities.Iterator;

/**
 * The error code tracker application.
 * <p>
 * Restores the saved repository, reads the log files, records every error code
 * found in them, prints a report of the codes in order along with their
 * frequency and where they were found, and saves the repository again.
 * </p>
 */
public class ErrorTracker
{
    /** The log files the tracker reads. */
    private static final String[] LOG_FILES =
    {
        "res/log1.txt",
        "res/log2.txt",
        "res/log3.txt"
    };

    /**
     * Runs the tracker.
     *
     * @param args not used
     */
    public static void main( String[] args )
    {
        try
        {
            // I start from the saved repository so earlier runs are not lost.
            BSTree tree = RepositoryManager.load();

            // I hand the tree to the processor and read each log file into it.
            LogProcessor processor = new LogProcessor( tree );
            for ( String logFile : LOG_FILES )
            {
                processor.process( logFile );
            }

            // I show the results and then save the repository back to disk.
            report( tree );
            RepositoryManager.save( tree );
        }
        catch ( IOException e )
        {
            System.out.println( "Could not read or write a file: " + e.getMessage() );
        }
        catch ( ClassNotFoundException e )
        {
            System.out.println( "Could not restore the repository: " + e.getMessage() );
        }
    }

    /**
     * Prints every tracked error code in order, with its frequency and the
     * file name and line number of each occurrence.
     *
     * @param tree the tree holding the tracked error codes
     */
    private static void report( BSTree tree )
    {
        // I say how many different codes were tracked altogether.
        System.out.println( "Error codes tracked: " + tree.size() );

        // The in-order iterator hands me the codes already sorted.
        Iterator iterator = tree.inorderIterator();
        while ( iterator.hasNext() )
        {
            // I turn each stored record back into an entry so I can print it.
            ErrorCode errorCode = ErrorCode.fromRecord( iterator.next() );
            System.out.println( errorCode );
        }
    }
}
