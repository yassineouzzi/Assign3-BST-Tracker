package implementations;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.NoSuchElementException;
import java.util.Stack;
import utilities.*;

/**
 * A concrete Binary Search Tree (BST) implementation for use in CPRG 304
 * at SAIT.
 * <p>
 * This class implements {@link BSTreeADT} and provides full functionality
 * for all standard BST operations, including insertion, search, removal of
 * minimum and maximum nodes, and three styles of tree traversal via
 * iterators. Elements are ordered using the natural lexicographic ordering
 * of {@link String} via {@link String#compareTo(String)}.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code BSTree<E extends Comparable<? super E>>}), allowing any
 * {@link Comparable} type to be stored in the tree. Generic programming is
 * outside the scope of CPRG 304 and has therefore been omitted. All element
 * fields, parameters, and return types are fixed as {@link String} throughout
 * this class and its implementations.
 * </p>
 */
public class BSTree implements BSTreeADT, Serializable
{
    /** Class version for serialization compatibility with saved repositories. */
    private static final long serialVersionUID = 1L;

    /** Root of the tree, or {@code null} when the tree is empty. */
    private BSTreeNode root;

    /** Number of elements currently stored. */
    private int size;

    /** Creates an empty tree. */
    public BSTree()
    {
        root = null;
        size = 0;
    }

    @Override
    public BSTreeNode getRoot() throws NullPointerException
    {
        if ( root == null )
        {
            throw new NullPointerException( "The tree is empty: no root exists." );
        }
        return root;
    }

    @Override
    public int getHeight()
    {
        return height( root );
    }

    /** Height in nodes: empty = 0, single node = 1. */
    private int height( BSTreeNode node )
    {
        if ( node == null )
        {
            return 0;
        }
        return 1 + Math.max( height( node.getLeft() ), height( node.getRight() ) );
    }

    @Override
    public int size()
    {
        return size;
    }

    @Override
    public boolean isEmpty()
    {
        return size == 0;
    }

    @Override
    public void clear()
    {
        root = null;
        size = 0;
    }

    @Override
    public boolean contains( String entry ) throws NullPointerException
    {
        return search( entry ) != null;
    }

    @Override
    public BSTreeNode search( String entry ) throws NullPointerException
    {
        if ( entry == null )
        {
            throw new NullPointerException( "entry must not be null." );
        }

        BSTreeNode current = root;
        while ( current != null )
        {
            int cmp = entry.compareTo( current.getElement() );
            if ( cmp == 0 )
            {
                return current;
            }
            current = ( cmp < 0 ) ? current.getLeft() : current.getRight();
        }
        return null;
    }

    @Override
    public boolean add( String newEntry ) throws NullPointerException
    {
        if ( newEntry == null )
        {
            throw new NullPointerException( "newEntry must not be null." );
        }

        if ( root == null )
        {
            root = new BSTreeNode( newEntry );
            size++;
            return true;
        }

        BSTreeNode current = root;
        while ( true )
        {
            int cmp = newEntry.compareTo( current.getElement() );
            if ( cmp == 0 )
            {
                return false; // duplicates are not permitted
            }
            if ( cmp < 0 )
            {
                if ( current.getLeft() == null )
                {
                    current.setLeft( new BSTreeNode( newEntry ) );
                    size++;
                    return true;
                }
                current = current.getLeft();
            }
            else
            {
                if ( current.getRight() == null )
                {
                    current.setRight( new BSTreeNode( newEntry ) );
                    size++;
                    return true;
                }
                current = current.getRight();
            }
        }
    }

    @Override
    public BSTreeNode findMin()
    {
        if ( root == null )
        {
            return null;
        }
        BSTreeNode current = root;
        while ( current.getLeft() != null )
        {
            current = current.getLeft();
        }
        return current;
    }

    @Override
    public BSTreeNode findMax()
    {
        if ( root == null )
        {
            return null;
        }
        BSTreeNode current = root;
        while ( current.getRight() != null )
        {
            current = current.getRight();
        }
        return current;
    }

    @Override
    public BSTreeNode removeMin()
    {
        if ( root == null )
        {
            return null;
        }

        BSTreeNode removed;
        if ( root.getLeft() == null )
        {
            // The root is the minimum: its right subtree becomes the tree.
            removed = root;
            root = root.getRight();
        }
        else
        {
            BSTreeNode parent = root;
            while ( parent.getLeft().getLeft() != null )
            {
                parent = parent.getLeft();
            }
            removed = parent.getLeft();
            parent.setLeft( removed.getRight() );
        }
        removed.setRight( null );
        size--;
        return removed;
    }

    @Override
    public BSTreeNode removeMax()
    {
        if ( root == null )
        {
            return null;
        }

        BSTreeNode removed;
        if ( root.getRight() == null )
        {
            // The root is the maximum: its left subtree becomes the tree.
            removed = root;
            root = root.getLeft();
        }
        else
        {
            BSTreeNode parent = root;
            while ( parent.getRight().getRight() != null )
            {
                parent = parent.getRight();
            }
            removed = parent.getRight();
            parent.setRight( removed.getLeft() );
        }
        removed.setLeft( null );
        size--;
        return removed;
    }

    // -----------------------------------------------------------------------
    // Iterators: implemented by Person 2 (in-order, pre-order, post-order).
    // -----------------------------------------------------------------------

    /**
     * Returns an iterator in ascending order.
     *
     * @return the in-order iterator
     */
    @Override
    public Iterator inorderIterator()
    {
        return new BSTIterator(
            root,
            BSTIterator.TraversalOrder.INORDER
        );
    }

    /**
     * Returns an iterator that visits the root first.
     *
     * @return the pre-order iterator
     */
    @Override
    public Iterator preorderIterator()
    {
        return new BSTIterator(
            root,
            BSTIterator.TraversalOrder.PREORDER
        );
    }

    /**
     * Returns an iterator that visits the root last.
     *
     * @return the post-order iterator
     */
    @Override
    public Iterator postorderIterator()
    {
        return new BSTIterator(
            root,
            BSTIterator.TraversalOrder.POSTORDER
        );
    }
}