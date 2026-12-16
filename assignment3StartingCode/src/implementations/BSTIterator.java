package implementations;

import java.util.ArrayList;
import java.util.NoSuchElementException;
import utilities.Iterator;

/**
 * Provides independent iterators for binary search tree traversals.
 */
public class BSTIterator implements Iterator
{
    public enum TraversalOrder
    {
        INORDER,
        PREORDER,
        POSTORDER
    }

    private final ArrayList<String> elements;
    private int index;

    /**
     * Creates a snapshot of the tree in the selected traversal order.
     *
     * @param root the root node
     * @param order the traversal order
     */
    public BSTIterator(BSTreeNode root, TraversalOrder order)
    {
        elements = new ArrayList<>();
        index = 0;

        traverse(root, order);
    }

    /**
     * Visits nodes in the selected traversal order.
     *
     * @param node the current node
     * @param order the traversal order
     */
    private void traverse(BSTreeNode node, TraversalOrder order)
    {
        if (node == null)
        {
            return;
        }

        if (order == TraversalOrder.PREORDER)
        {
            elements.add(node.getElement());
        }

        traverse(node.getLeft(), order);

        if (order == TraversalOrder.INORDER)
        {
            elements.add(node.getElement());
        }

        traverse(node.getRight(), order);

        if (order == TraversalOrder.POSTORDER)
        {
            elements.add(node.getElement());
        }
    }

    /**
     * Checks whether more elements are available.
     *
     * @return true if more elements remain
     */
    @Override
    public boolean hasNext()
    {
        return index < elements.size();
    }

    /**
     * Returns the next element in the traversal.
     *
     * @return the next element
     * @throws NoSuchElementException if no elements remain
     */
    @Override
    public String next()
    {
        if (!hasNext())
        {
            throw new NoSuchElementException(
                "No more elements in the iterator."
            );
        }

        return elements.get(index++);
    }
}