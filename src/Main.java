import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;

/**
 * Usage: java Main <input_file> <case_mode>
 *   case_mode: "sensitive" (or "s", "true", "yes")  -> 'A' and 'a' are different symbols
 *              "insensitive" (or "i", "false", "no") -> input is converted to lowercase
 */
public class Main {
    private static final int SMALL_INPUT_LIMIT = 1_000_000;

    private static void usage() {
        System.err.println("Usage: java Main <input_file> <case_mode>");
        System.err.println("  case_mode: sensitive | insensitive");
    }

    public static void main(String[] args) {
        if (args.length != 2) {
            usage();
            System.exit(1);
        }

        String fileName = args[0];
        String mode = args[1].toLowerCase(Locale.ROOT);
        boolean caseSensitive;
        if (mode.equals("sensitive") || mode.equals("s") || mode.equals("true") || mode.equals("yes")) {
            caseSensitive = true;
        } else if (mode.equals("insensitive") || mode.equals("i") || mode.equals("false") || mode.equals("no")) {
            caseSensitive = false;
        } else {
            System.err.println("Unrecognized case mode: " + args[1]);
            usage();
            System.exit(1);
            return;
        }

        String text;
        try {
            text = new String(Files.readAllBytes(Paths.get(fileName)), "UTF-8");
        } catch (IOException e) {
            System.err.println("Could not read file '" + fileName + "': " + e.getMessage());
            System.exit(1);
            return;
        }
        if (!caseSensitive) {
            text = text.toLowerCase(Locale.ROOT);
        }

        // Buffered output so large inputs print quickly
        PrintStream out = new PrintStream(new BufferedOutputStream(System.out, 1 << 16), false);
        System.setOut(out);

        try {
            HuffmanCoding huffman = new HuffmanCoding();

            System.out.println("Input file: " + fileName);
            System.out.println("Case sensitive: " + caseSensitive);
            System.out.println("Characters read: " + text.length());
            System.out.println();
            System.out.println("=== Construction (forest after each iteration) ===");
            huffman.buildTree(text, true);

            System.out.println();
            System.out.println("=== Complete Prefix Tree (right = 1 on top, left = 0 below) ===");
            huffman.printTree();

            System.out.println();
            System.out.println("=== Code Table ===");
            for (Map.Entry<Character, String> e : huffman.getCodeTable().entrySet()) {
                System.out.println("'" + HuffmanNode.display(e.getKey()) + "' -> " + e.getValue());
            }

            long encodedBits = huffman.encodedLength(text);
            System.out.println();
            System.out.println("=== Encoding ===");
            System.out.println("Original size: " + (long) text.length() * 8 + " bits");
            System.out.println("Encoded size:  " + encodedBits + " bits");
            System.out.print("Encoded: ");
            huffman.encodeTo(text, out);
            System.out.println();

            // Small inputs: real encode -> decode round trip. Large inputs: streaming check (saves memory).
            boolean ok;
            if (text.length() <= SMALL_INPUT_LIMIT) {
                ok = text.equals(huffman.decode(huffman.encode(text)));
            } else {
                ok = huffman.verifyRoundTrip(text);
            }
            System.out.println();
            System.out.println("Decode matches original: " + ok);
        } catch (IllegalArgumentException | IllegalStateException e) {
            out.flush();
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        } finally {
            out.flush();
        }
    }
}
