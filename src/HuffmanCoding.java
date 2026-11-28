import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;

public class HuffmanCoding {
    private HuffmanNode root;
    private final Map<Character, String> charToCode = new HashMap<>();

    /** Build the tree silently. */
    public void buildTree(String text) {
        buildTree(text, false);
    }

    /**
     * Build the Huffman tree from the text.
     * @param text the (already case-normalized) input text
     * @param verbose if true, print the forest of prefix trees after every iteration
     */
    public void buildTree(String text, boolean verbose) {
        if (text == null || text.isEmpty()) {
            throw new IllegalArgumentException("Input text cannot be null or empty");
        }

        root = null;
        charToCode.clear();

        // Frequency table (TreeMap gives a deterministic leaf order)
        Map<Character, Integer> frequencyMap = new TreeMap<>();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            Integer f = frequencyMap.get(c);
            frequencyMap.put(c, f == null ? 1 : f + 1);
        }

        int order = 0;
        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>();
        for (Map.Entry<Character, Integer> e : frequencyMap.entrySet()) {
            pq.add(new HuffmanNode(e.getKey(), e.getValue(), order++));
        }

        if (verbose) {
            System.out.println("Initial forest (" + pq.size() + " trees):");
            printForest(pq);
        }

        // Special case: only one distinct character -> give it the code "0"
        if (pq.size() == 1) {
            HuffmanNode only = pq.poll();
            root = new HuffmanNode(only.getFrequency(), only, null, order++);
            if (verbose) {
                System.out.println("\nOnly one distinct character; no merges needed.");
            }
            generateCodes(root, new StringBuilder());
            return;
        }

        int iteration = 1;
        while (pq.size() > 1) {
            HuffmanNode left = pq.poll();
            HuffmanNode right = pq.poll();
            HuffmanNode parent = new HuffmanNode(left.getFrequency() + right.getFrequency(),
                                                 left, right, order++);
            pq.add(parent);

            if (verbose) {
                System.out.println("\nIteration " + iteration + ": merged "
                        + left.toTreeString() + " and " + right.toTreeString()
                        + " -> " + parent.getFrequency());
                System.out.println("Forest (" + pq.size() + " tree" + (pq.size() == 1 ? "" : "s") + "):");
                printForest(pq);
            }
            iteration++;
        }

        root = pq.poll();
        generateCodes(root, new StringBuilder());
    }

    private void printForest(PriorityQueue<HuffmanNode> pq) {
        List<HuffmanNode> trees = new ArrayList<>(pq);
        Collections.sort(trees);
        for (HuffmanNode t : trees) {
            System.out.println("  " + t.toTreeString());
        }
    }

    private void generateCodes(HuffmanNode node, StringBuilder prefix) {
        if (node == null) {
            return;
        }
        if (node.isLeaf()) {
            charToCode.put(node.getCharacter(), prefix.toString());
            return;
        }
        prefix.append('0');
        generateCodes(node.getLeft(), prefix);
        prefix.deleteCharAt(prefix.length() - 1);

        prefix.append('1');
        generateCodes(node.getRight(), prefix);
        prefix.deleteCharAt(prefix.length() - 1);
    }

    /** Print the complete prefix tree sideways (right subtree on top, edges labeled 0/1). */
    public void printTree() {
        if (root == null) {
            throw new IllegalStateException("The tree has not been built yet. Call buildTree() first.");
        }
        printSideways(root, 0, "");
    }

    private void printSideways(HuffmanNode node, int depth, String edge) {
        if (node == null) {
            return;
        }
        printSideways(node.getRight(), depth + 1, "1");

        StringBuilder line = new StringBuilder();
        for (int i = 0; i < depth; i++) {
            line.append("      ");
        }
        if (!edge.isEmpty()) {
            line.append('[').append(edge).append("]-");
        }
        if (node.isLeaf()) {
            line.append("'").append(HuffmanNode.display(node.getCharacter())).append("' (freq=")
                .append(node.getFrequency()).append(", code=").append(charToCode.get(node.getCharacter())).append(")");
        } else {
            line.append("* (freq=").append(node.getFrequency()).append(")");
        }
        System.out.println(line);

        printSideways(node.getLeft(), depth + 1, "0");
    }

    /** Encode text into a string of '0'/'1' characters. */
    public String encode(String text) {
        if (root == null) {
            throw new IllegalStateException("The tree has not been built yet. Call buildTree() first.");
        }
        StringBuilder encoded = new StringBuilder(text.length() * 4);
        for (int i = 0; i < text.length(); i++) {
            String code = charToCode.get(text.charAt(i));
            if (code == null) {
                throw new IllegalArgumentException("Character '" + text.charAt(i) + "' not found in codebook.");
            }
            encoded.append(code);
        }
        return encoded.toString();
    }

    /** @return total number of bits the encoding of text needs (no big string is built). */
    public long encodedLength(String text) {
        if (root == null) {
            throw new IllegalStateException("The tree has not been built yet. Call buildTree() first.");
        }
        long total = 0;
        for (int i = 0; i < text.length(); i++) {
            String code = charToCode.get(text.charAt(i));
            if (code == null) {
                throw new IllegalArgumentException("Character '" + text.charAt(i) + "' not found in codebook.");
            }
            total += code.length();
        }
        return total;
    }

    /** Stream the encoding of text to out, one code at a time (memory-friendly for large inputs). */
    public void encodeTo(String text, PrintStream out) {
        if (root == null) {
            throw new IllegalStateException("The tree has not been built yet. Call buildTree() first.");
        }
        for (int i = 0; i < text.length(); i++) {
            String code = charToCode.get(text.charAt(i));
            if (code == null) {
                throw new IllegalArgumentException("Character '" + text.charAt(i) + "' not found in codebook.");
            }
            out.print(code);
        }
    }

    /**
     * Round-trip check without building the bit string: walks each character's code through the
     * tree and confirms it lands on the right leaf.
     */
    public boolean verifyRoundTrip(String text) {
        if (root == null) {
            throw new IllegalStateException("The tree has not been built yet. Call buildTree() first.");
        }
        for (int i = 0; i < text.length(); i++) {
            String code = charToCode.get(text.charAt(i));
            if (code == null) {
                return false;
            }
            HuffmanNode cur = root;
            for (int j = 0; j < code.length() && cur != null; j++) {
                cur = (code.charAt(j) == '0') ? cur.getLeft() : cur.getRight();
            }
            if (cur == null || !cur.isLeaf() || cur.getCharacter() != text.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    /** Decode a bit string by walking the tree. */
    public String decode(String bitString) {
        if (root == null) {
            throw new IllegalStateException("The tree has not been built yet. Call buildTree() first.");
        }
        StringBuilder decoded = new StringBuilder();
        HuffmanNode current = root;

        for (int i = 0; i < bitString.length(); i++) {
            char bit = bitString.charAt(i);
            if (bit == '0') {
                current = current.getLeft();
            } else if (bit == '1') {
                current = current.getRight();
            } else {
                throw new IllegalArgumentException("Invalid bit: " + bit + " at index " + i);
            }
            if (current == null) {
                throw new IllegalArgumentException("Bit string does not match the tree (at index " + i + ").");
            }
            if (current.isLeaf()) {
                decoded.append(current.getCharacter());
                current = root;
            }
        }
        if (current != root) {
            throw new IllegalStateException("Bit string ended mid-character sequence (incomplete code).");
        }
        return decoded.toString();
    }

    /** @return the character-to-code table, sorted by character. */
    public Map<Character, String> getCodeTable() {
        return new TreeMap<>(charToCode);
    }
}
