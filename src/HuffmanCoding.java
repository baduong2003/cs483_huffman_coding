import java.util.PriorityQueue;
import java.util.Map;
import java.util.HashMap;

public class HuffmanCoding {
    private HuffmanNode root;
    private Map<Character, String> charToCode = new HashMap<>();
    private Map<String, Character> codeToChar = new HashMap<>();


    /**
     * Build the Huffman tree from the given frequency map
     * @param
     */
    public void buildTree(String text) {
        if (text == null || text.isEmpty()) {
            throw new IllegalArgumentException("Input text cannot be null or empty");
        }

        // Create a frequency map for the characters in the text
        Map<Character, Integer> frequencyMap = new HashMap<>();
        for (char c : text.toCharArray()) {
            frequencyMap.put(c, frequencyMap.getOrDefault(c, 0) + 1);
        }

        // Create a priority queue to build the Huffman tree
        PriorityQueue<HuffmanNode> priorityQueue = new PriorityQueue<>();
        for (Map.Entry<Character, Integer> entry : frequencyMap.entrySet()) {
            priorityQueue.add(new HuffmanNode(entry.getKey(), entry.getValue()));
        }

        if (priorityQueue.size() == 1) {
            HuffmanNode singleNode = priorityQueue.poll();
            root = new HuffmanNode(singleNode.getFrequency(), singleNode, null);
            charToCode.put(singleNode.getCharacter(), "0");
            codeToChar.put("0", singleNode.getCharacter());
            return;
        }

        while(priorityQueue.size() > 1) {
            HuffmanNode left = priorityQueue.poll();
            HuffmanNode right = priorityQueue.poll();
            int sumFreq = left.getFrequency() + right.getFrequency();
            HuffmanNode parent = new HuffmanNode(sumFreq, left, right);
            priorityQueue.add(parent);
        }

        root = priorityQueue.poll();

        charToCode.clear();
        codeToChar.clear();
        generateCodes(root, new StringBuilder());
    }

    // Private helper function
    private void generateCodes(HuffmanNode node, StringBuilder prefix) {
        if (node == null) {
            return;
        }

        if (node.isLeaf()) {
            String code = prefix.toString();
            charToCode.put(node.getCharacter(), code);
            codeToChar.put(code, node.getCharacter());
            return;
        }

        prefix.append('0');
        generateCodes(node.getLeft(), prefix);
        prefix.deleteCharAt(prefix.length() - 1);

        prefix.append('1');
        generateCodes(node.getRight(), prefix);
        prefix.deleteCharAt(prefix.length() - 1);
    }

    /**
     * Encode Text to HuffmanCode
     * @param text Text
     * @return HuffmanCode
     */
    public String encode(String text) {
        if (root == null) {
            throw new IllegalStateException("The tree has not been built yet. Call buildTree() first.");
        }

        StringBuilder encoded = new StringBuilder();
        for (char c : text.toCharArray()) {
            String code = charToCode.get(c);
            if (code == null) {
                throw new IllegalArgumentException("Character '" + c + "' not found in codebook.");
            }
            encoded.append(code);
        }
        return encoded.toString();
    }

    /**
     * Decode HuffmanCode to String
     * @param bitString HuffmanCode
     * @return String
     */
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

            if (current != null && current.isLeaf()) {
                decoded.append(current.getCharacter());
                current = root;
            }
        }

        if (current != root) {
            throw new IllegalStateException("Bit string ended mid-character sequence (incomplete code).");
        }

        return decoded.toString();
    }

    /**
     * Get Code table of HuffmanNode
     * @return HashMap of HuffmanNode
     */
    public Map<Character, String> getCodeTable() {
        return new HashMap<>(charToCode);
    }
}