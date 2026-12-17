
package appDomain;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import implementations.BSTree;
import implementations.RepositoryManager;
import utilities.Iterator;

/**
 * Runs the error tracker application.
 * Processes log files, generates reports and saves
 * the binary search tree for future executions.
 *
 * @author Carl Ibarlin
 */
public class ErrorTracker
{
    /**
     * Main entry point of the tracker application.
     *
     * @param args Input file, report option and optional output file.
     */
    public static void main(String[] args)
    {
        // Validate command-line arguments.
        if (!validateArguments(args))
        {
            printUsage();
            return;
        }

        String inputFile = args[0];
        String option = args[1];
        String outputFile = null;

        // Get the optional output filename.
        if (args.length == 3)
        {
            outputFile = args[2].substring(2);
        }

        try
        {
            // Restore the existing repository.
            BSTree tree = RepositoryManager.load();

            // Process the specified log file.
            LogProcessor processor = new LogProcessor(tree);
            processor.process(inputFile);

            // Generate the requested report.
            String report = generateReport(tree, option);

            // Display or save the report.
            if (outputFile == null)
            {
                System.out.print(report);
            }
            else
            {
                writeReport(report, outputFile);
                System.out.println("Report saved to: " + outputFile);
            }

            // Save the updated repository.
            RepositoryManager.save(tree);
        }
        catch (IOException e)
        {
            System.err.println("File error: " + e.getMessage());
        }
        catch (ClassNotFoundException e)
        {
            System.err.println("Repository error: " + e.getMessage());
        }
    }

    /**
     * Checks whether the command-line arguments are valid.
     *
     * @param args Arguments entered by the user.
     * @return True if the arguments are valid.
     */
    private static boolean validateArguments(String[] args)
    {
        if (args.length < 2 || args.length > 3)
        {
            return false;
        }

        String option = args[1];

        if (!option.equals("-pf")
                && !option.equals("-pl")
                && !option.equals("-po"))
        {
            return false;
        }

        if (args.length == 3)
        {
            if (!args[2].startsWith("-f")
                    || args[2].length() <= 2)
            {
                return false;
            }
        }

        return !args[0].isBlank();
    }

    /**
     * Displays the correct command-line usage.
     */
    private static void printUsage()
    {
        System.out.println(
            "Usage: java -jar Tracker.jar "
            + "<input.txt> -pf/-pl/-po [-f<output.txt>]"
        );
    }

    /**
     * Generates a report using the requested tree traversal.
     *
     * @param tree The binary search tree containing error codes.
     * @param option The selected reporting option.
     * @return The formatted report.
     */
    private static String generateReport(BSTree tree, String option)
    {
        Iterator iterator;

        // Select the appropriate iterator.
        switch (option)
        {
            case "-pf":
                iterator = tree.inorderIterator();
                break;

            case "-pl":
                iterator = tree.preorderIterator();
                break;

            case "-po":
                iterator = tree.postorderIterator();
                break;

            default:
                throw new IllegalArgumentException("Invalid report option.");
        }

        StringBuilder report = new StringBuilder();

        // Traverse the tree and format each error code.
        while (iterator.hasNext())
        {
            ErrorCode errorCode =
                ErrorCode.fromRecord(iterator.next());

            report.append(formatError(errorCode, option));
            report.append(System.lineSeparator());
        }

        return report.toString();
    }

    /**
     * Formats an error code based on the reporting option.
     *
     * @param errorCode The error code and its metadata.
     * @param option The selected reporting option.
     * @return The formatted error information.
     */
    private static String formatError(ErrorCode errorCode, String option)
    {
        StringBuilder result = new StringBuilder();

        result.append(errorCode.getCode());
        result.append(" -> ");

        // Group line numbers by filename.
        Map<String, ArrayList<String>> files =
            new LinkedHashMap<>();

        for (String occurrence : errorCode.getOccurrences())
        {
            int separator = occurrence.lastIndexOf(':');

            String fileName = occurrence.substring(0, separator);
            String lineNumber = occurrence.substring(separator + 1);

            if (!files.containsKey(fileName))
            {
                files.put(fileName, new ArrayList<>());
            }

            files.get(fileName).add(lineNumber);
        }

        // Display filenames and line numbers when required.
        for (Map.Entry<String, ArrayList<String>> entry
                : files.entrySet())
        {
            result.append("[");
            result.append(entry.getKey());

            if (!option.equals("-pf"))
            {
                result.append(": ");
                result.append(String.join(", ", entry.getValue()));
            }

            result.append("] ");
        }

        // Include frequency only for post-order reports.
        if (option.equals("-po"))
        {
            result.append("(Frequency: ");
            result.append(errorCode.getFrequency());
            result.append(")");
        }

        return result.toString().trim();
    }

    /**
     * Writes the generated report to a text file.
     *
     * @param report The report to write.
     * @param outputFile The destination filename.
     * @throws IOException If the report cannot be written.
     */
    private static void writeReport(String report, String outputFile)
            throws IOException
    {
        try (PrintWriter writer = new PrintWriter(outputFile))
        {
            writer.print(report);

            if (writer.checkError())
            {
                throw new IOException("Could not write report.");
            }
        }
    }
}
