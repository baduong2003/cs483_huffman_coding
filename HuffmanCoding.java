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
    }
}