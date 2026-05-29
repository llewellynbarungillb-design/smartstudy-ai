package autocomplete;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Ternary search tree (TST) implementation of the {@link Autocomplete} interface.
 *
 * @see Autocomplete
 */
public class TernarySearchTreeAutocomplete implements Autocomplete {
    /**
     * The overall root of the tree: the first character of the first autocompletion term added to this tree.
     */
    private Node overallRoot;

    /**
     * Constructs an empty instance.
     */
    public TernarySearchTreeAutocomplete() {
        overallRoot = null;
    }

    /**
     * Constructs an instance containing the given terms.
     */
    public TernarySearchTreeAutocomplete(Collection<? extends CharSequence> terms) {
        this();
        addAll(terms);
    }

    @Override
    public void addAll(Collection<? extends CharSequence> terms) {
        for(CharSequence term : terms) {
            overallRoot = put(overallRoot, term, 0);
        }
    }
    

    @Override
    public List<CharSequence> allMatches(CharSequence prefix) {
        List<CharSequence> result = new ArrayList<>();
        if (prefix == null || prefix.length() == 0) {
            return result;
        }
        Node prefixEnd = get(overallRoot, prefix, 0);
        if (prefixEnd == null) {
            return result;
        }
        if (prefixEnd.isTerm) {
            result.add(prefix.toString());
        }
        collect(prefixEnd.mid, new StringBuilder(prefix), result);
        return result;
    }

    private Node put(Node node, CharSequence term, int charIndex) {
        char currentChar = term.charAt(charIndex);
        if (node == null) {
            node = new Node(currentChar);
        }
        if (currentChar < node.data) {
            node.left = put(node.left, term, charIndex);
        } else if (currentChar > node.data) {
            node.right = put(node.right, term, charIndex);
        } else if (charIndex < term.length() - 1) {
            node.mid = put(node.mid, term, charIndex + 1);
        } else {
            node.isTerm = true;
        }
        return node;
    }

    private Node get(Node node, CharSequence prefix, int charIndex) {
        if (node == null) {
            return null;
        }
        char currentChar = prefix.charAt(charIndex);
        if (currentChar < node.data) {
            return get(node.left, prefix, charIndex);
        } else if (currentChar > node.data) {
            return get(node.right, prefix, charIndex);
        } else if (charIndex < prefix.length() - 1) {
            return get(node.mid, prefix, charIndex + 1);
        } else {
            return node;
        }
    }

    private void collect(Node node, StringBuilder path, List<CharSequence> result) {
        if (node == null) {
            return;
        }
        collect(node.left, path, result);
        path.append(node.data);
        if (node.isTerm) {
            result.add(path.toString());
        }
        collect(node.mid, path, result);
        path.deleteCharAt(path.length() - 1);
        collect(node.right, path, result);
    }

    /**
     * A search tree node representing a single character in an autocompletion term.
     */
    private static class Node {
        private final char data;
        private boolean isTerm;
        private Node left;
        private Node mid;
        private Node right;

        public Node(char data) {
            this.data = data;
            this.isTerm = false;
            this.left = null;
            this.mid = null;
            this.right = null;
        }
    }
}
