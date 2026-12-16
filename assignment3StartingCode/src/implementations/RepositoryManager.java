package implementations;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;

/**
 * Manages saving and restoring the Binary Search Tree.
 */
public class RepositoryManager
{
    private static final String FILE_NAME = "repository.ser";

    /**
     * Saves the Binary Search Tree to a binary file.
     *
     * @param tree the tree to save
     * @throws IOException if saving fails
     */
    public static void save(BSTree tree) throws IOException
    {
        try (ObjectOutputStream output =
                new ObjectOutputStream(
                    new FileOutputStream(FILE_NAME)))
        {
            output.writeObject(tree);
        }
    }

    /**
     * Restores the previously saved Binary Search Tree.
     * Creates an empty tree if no repository exists.
     *
     * @return the restored or newly created tree
     * @throws IOException if reading fails
     * @throws ClassNotFoundException if the class cannot be loaded
     */
    public static BSTree load()
            throws IOException, ClassNotFoundException
    {
        File file = new File(FILE_NAME);

        if (!file.exists())
        {
            return new BSTree();
        }

        try (ObjectInputStream input =
                new ObjectInputStream(
                    new FileInputStream(file)))
        {
            return (BSTree) input.readObject();
        }
    }
}