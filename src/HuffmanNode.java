public class HuffmanNode implements Comparable<HuffmanNode> {
    public char character;
    public int frequency;
    public HuffmanNode left;
    public HuffmanNode right;


    /**
     * Constructor for leaf nodes
     * @param character store character
     * @param frequency store frequency of character
     */
    public HuffmanNode(char character, int frequency) {
        this.character = character;
        this.frequency = frequency;
        this.left = null;
        this.right = null;
    }

    /**
     * Constructor for internal nodes
     * @param frequency store character
     * @param left store left Node
     * @param right store Right Node
     */
    public HuffmanNode(int frequency, HuffmanNode left, HuffmanNode right) {
        this.character = '\0';
        this.frequency = frequency;
        this.left = left;
        this.right = right;
    }

    /**
     * Check if the node is a leaf node
     * @return true if the node is a leaf, false otherwise
     */
    public boolean isLeaf() {
        return this.left == null && this.right == null;
    }

    /**
     * Compare two HuffmanNode objects based on their frequency and character
     * @param other the other HuffmanNode to compare to
     * @return a negative integer, zero, or a positive integer as this object is less than, equal to, or greater than the specified object
     */
    @Override
    public int compareTo(HuffmanNode other) {
        int frequencyComparison = Integer.compare(this.frequency, other.frequency);
        if (frequencyComparison != 0) {
            return frequencyComparison;
        }
        return Character.compare(this.character, other.character);
    }

    /**
     * Get the character of the node
     * @return the character of the node
     */
    public char getCharacter() {
        return character;
    }

    /**
     * Get the frequency of the node
     * @return the frequency of the node
     */
    public int getFrequency() {
        return frequency;
    }

    /**
     * Get the left child of the node
     * @return the left child of the node
     */
    public HuffmanNode getLeft() {
        return left;
    }

    /**
     * Get the right child of the node
     * @return the right child of the node
     */
    public HuffmanNode getRight() {
        return right;
    }

    /**
     * Set the left child of the node
     * @param left the left child to set
     */
    public void setLeft(HuffmanNode left) {
        this.left = left;
    }

    /**
     * Set the right child of the node
     * @param right the right child to set
     */
    public void setRight(HuffmanNode right) {
        this.right = right;
    }

    /**
     * Return a string representation of the HuffmanNode
     * @return a string representation of the HuffmanNode
     */
    @Override
    public String toString() {
        return isLeaf()? "Leaf Node [character=" + character + ", frequency=" + frequency + "]" :
            "Internal Node [frequency=" + frequency + "]";
    }
}