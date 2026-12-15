package implementations;

import java.io.Serializable;

/**
 * A single node in a Binary Search Tree (BST), used as the building block
 * for BST implementations in CPRG 304 at SAIT.
 * <p>
 * Each node stores a {@link String} element and maintains references to its
 * left and right child nodes. The left child holds a value that is
 * lexicographically less than this node's element, and the right child holds
 * a value that is lexicographically greater, consistent with BST ordering
 * via {@link String#compareTo(String)}.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code BSTreeNode<E extends Comparable<? super E>>}), allowing any
 * {@link Comparable} type to be stored in the node. Generic programming is
 * outside the scope of CPRG 304 and has therefore been omitted. All element
 * fields, parameters, and return types are fixed as {@link String} throughout
 * this class and its usages.
 * </p>
 */
public class BSTreeNode implements Serializable
{
    /** Class version for serialization compatibility with saved repositories. */
    private static final long serialVersionUID = 1L;

    /** The {@link String} element held by this node. */
    private String element;

    /** Left child: holds an element lexicographically less than this one. */
    private BSTreeNode left;

    /** Right child: holds an element lexicographically greater than this one. */
    private BSTreeNode right;

    /**
     * Creates a leaf node holding the given element.
     *
     * @param element the {@link String} to store in this node
     */
    public BSTreeNode( String element )
    {
        this.element = element;
        this.left = null;
        this.right = null;
    }

    /**
     * Returns the element stored in this node.
     *
     * @return the element
     */
    public String getElement()
    {
        return element;
    }

    /**
     * Replaces the element stored in this node.
     *
     * @param element the new element
     */
    public void setElement( String element )
    {
        this.element = element;
    }

    /**
     * Returns the left child.
     *
     * @return the left child, or {@code null} if there is none
     */
    public BSTreeNode getLeft()
    {
        return left;
    }

    /**
     * Sets the left child.
     *
     * @param left the new left child, or {@code null}
     */
    public void setLeft( BSTreeNode left )
    {
        this.left = left;
    }

    /**
     * Returns the right child.
     *
     * @return the right child, or {@code null} if there is none
     */
    public BSTreeNode getRight()
    {
        return right;
    }

    /**
     * Sets the right child.
     *
     * @param right the new right child, or {@code null}
     */
    public void setRight( BSTreeNode right )
    {
        this.right = right;
    }
}
