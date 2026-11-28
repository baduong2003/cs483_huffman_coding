public class HuffmanNode implements Comparable<HuffmanNode> {
    private final char character;
    private final int frequency;
    private final int order; // creation order, used as a deterministic tie-breaker
    private final HuffmanNode left;
    private final HuffmanNode right;

    /** Leaf node constructor. */
    public HuffmanNode(char character, int frequency, int order) {
        this.character = character;
        this.frequency = frequency;
        this.order = order;
        this.left = null;
        this.right = null;
    }

    /** Internal node constructor. */
    public HuffmanNode(int frequency, HuffmanNode left, HuffmanNode right, int order) {
        this.character = '\0';
        this.frequency = frequency;
        this.order = order;
        this.left = left;
        this.right = right;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }

    /** Order by frequency; ties go to the node created first. */
    @Override
    public int compareTo(HuffmanNode other) {
        int c = Integer.compare(this.frequency, other.frequency);
        if (c != 0) {
            return c;
        }
        return Integer.compare(this.order, other.order);
    }

    public char getCharacter() { return character; }
    public int getFrequency() { return frequency; }
    public HuffmanNode getLeft() { return left; }
    public HuffmanNode getRight() { return right; }

    /** Printable form of a character (space, newline, etc. are made visible). */
    public static String display(char c) {
        switch (c) {
            case ' ':  return "<space>";
            case '\n': return "\\n";
            case '\r': return "\\r";
            case '\t': return "\\t";
            default:   return String.valueOf(c);
        }
    }

    /** Nested one-line form of the subtree, e.g. ((a:1, b:1):2, c:3):5 */
    public String toTreeString() {
        if (isLeaf()) {
            return "'" + display(character) + "':" + frequency;
        }
        String l = (left == null) ? "-" : left.toTreeString();
        String r = (right == null) ? "-" : right.toTreeString();
        return "(" + l + ", " + r + "):" + frequency;
    }

    @Override
    public String toString() {
        return isLeaf() ? "Leaf Node [character=" + display(character) + ", frequency=" + frequency + "]"
                        : "Internal Node [frequency=" + frequency + "]";
    }
}
