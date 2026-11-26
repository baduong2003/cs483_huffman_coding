public class Main {
    public static void main(String[] args) {
        HuffmanCoding huffman = new HuffmanCoding();
        String source = "John is him";

        huffman.buildTree(source);

        System.out.println("Code Table:");
        huffman.getCodeTable().forEach((k, v) -> System.out.println("'" + k + "' -> " + v));

        String encoded = huffman.encode(source);
        System.out.println("\nEncoded: " + encoded);

        String decoded = huffman.decode(encoded);
        System.out.println("Decoded: " + decoded);
        System.out.println("Matches: " + source.equals(decoded));
    }
}