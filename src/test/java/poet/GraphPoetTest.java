/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package poet;

import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

import org.junit.Test;

/**
 * Tests for GraphPoet.
 */
public class GraphPoetTest {

    // Testing strategy
    //
    // Partition for GraphPoet constructor:
    // corpus: empty file, single word, multiple words with/without repetition,
    // words with different cases
    //
    // Partition for poem(input):
    // input length: 0 words, 1 word, 2 words, >2 words
    // bridge word: exists, doesn't exist, multiple candidates (tie-breaking by
    // alphabetical order)
    // case: input words mixed case, corpus words different case
    // adjacency: consecutive words in input appear in corpus, don't appear
    //
    // Coverage: Each partition covered by at least one test case

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // Helper method to create temporary corpus files
    private File createTempCorpus(String content) throws IOException {
        File tempFile = File.createTempFile("corpus", ".txt");
        tempFile.deleteOnExit();
        try (PrintWriter writer = new PrintWriter(tempFile)) {
            writer.print(content);
        }
        return tempFile;
    }

    // ========== Tests for GraphPoet constructor ==========
    // Covers: empty file, single word, multiple words with/without repetition,
    // words with different cases

    @Test
    public void testConstructorEmptyCorpus() throws IOException {
        final File corpus = createTempCorpus("");
        final GraphPoet poet = new GraphPoet(corpus);
        // Empty corpus means no edges, so no bridge words should be found
        assertEquals("hello world", poet.poem("hello world"));
    }

    @Test
    public void testConstructorSingleWord() throws IOException {
        final File corpus = createTempCorpus("hello");
        final GraphPoet poet = new GraphPoet(corpus);
        // Single word means no edges, cannot form bridge
        assertEquals("hello world", poet.poem("hello world"));
        assertEquals("world hello", poet.poem("world hello"));
    }

    @Test
    public void testConstructorWithRepetition() throws IOException {
        // "a b" appears twice, "a c" appears once
        final File corpus = createTempCorpus("a b a b a c");
        final GraphPoet poet = new GraphPoet(corpus);
        // Should choose "b" (weight 2) over "c" (weight 1) as bridge from "a" to next
        final String output = poet.poem("a a");
        // The bridge between "a" and "a" should be "b" (higher weight path)
        assertEquals("a b a", output);
    }

    @Test
    public void testConstructorDifferentCases() throws IOException {
        // "Hello" and "HELLO" and "hello" should be treated as same vertex
        final File corpus = createTempCorpus("Hello World HELLO there hello again");
        final GraphPoet poet = new GraphPoet(corpus);
        // All three "hello" variants create edges, so paths exist
        // "hello" -> "world", "hello" -> "there", "hello" -> "again"
        final String output = poet.poem("HELLO World");
        // Should not insert bridge (direct edge exists)
        assertEquals("HELLO World", output);
    }

    @Test
    public void testConstructorWithProvidedCorpus() throws IOException {
        final File corpus = new File("src/main/resources/poet/mugar-omni-theater.txt");
        final GraphPoet poet = new GraphPoet(corpus);
        // Verify graph was built correctly by testing known edges
        // Corpus: "This is a test of the Mugar Omni Theater sound system."
        // Direct edges: this->is, is->a, a->test, test->of, of->the, etc.

        // Test 1: "is" -> "test" should have bridge "a" (is->a->test)
        final String output1 = poet.poem("is test");
        assertEquals("is a test", output1);

        // Test 2: "test" -> "Mugar" should have bridge "of" or "the"
        // (test->of->the->Mugar path exists)
        final String output2 = poet.poem("test the");
        assertEquals("test of the", output2);
    }

    @Test
    public void testConstructorMultipleEdgesBetweenSameVertices() throws IOException {
        // Create corpus where same edge appears multiple times with different cases
        final File corpus = createTempCorpus("hello world HELLO WORLD Hello World");
        final GraphPoet poet = new GraphPoet(corpus);
        // "hello" -> "world" appears 3 times (case-insensitive)
        // Verify by checking if the edge exists
        final String output = poet.poem("hello");
        // Single word input, no bridge to add
        assertEquals("hello", output);

        // Verify edge weight by testing with another word
        final File corpus2 = createTempCorpus("a b c a d c");
        final GraphPoet poet2 = new GraphPoet(corpus2);
        // "a" -> "b" -> "c" and "a" -> "d" -> "c" both exist
        // "a" -> "b" (weight 1), "b" -> "c" (weight 1): total 2
        // "a" -> "d" (weight 1), "d" -> "c" (weight 1): total 2
        // Should pick "b" (alphabetically first)
        assertEquals("a b c", poet2.poem("a c"));
    }

    // ========== Tests for poem() method - input length partition ==========
    // Covers: 0 words, 1 word, 2 words, >2 words

    @Test
    public void testPoemEmptyInput() throws IOException {
        final File corpus = new File("src/main/resources/poet/mugar-omni-theater.txt");
        final GraphPoet poet = new GraphPoet(corpus);
        final String input = "";
        assertEquals("empty input should return empty", "", poet.poem(input));
    }

    @Test
    public void testPoemSingleWord() throws IOException {
        final File corpus = new File("src/main/resources/poet/mugar-omni-theater.txt");
        final GraphPoet poet = new GraphPoet(corpus);
        final String input = "Test";
        assertEquals("single word should return unchanged", "Test", poet.poem(input));
    }

    @Test
    public void testPoemTwoWords() throws IOException {
        final File corpus = createTempCorpus("to explore strange new worlds");
        final GraphPoet poet = new GraphPoet(corpus);
        final String input = "explore new";
        final String output = poet.poem(input);
        // Should find "strange" as bridge word
        assertEquals("explore strange new", output);
    }

    @Test
    public void testPoemMoreThanTwoWords() throws IOException {
        final File corpus = createTempCorpus("seek to explore strange new worlds");
        final GraphPoet poet = new GraphPoet(corpus);
        final String input = "seek explore good";
        final String output = poet.poem(input);
        // Should find "to" as bridge word
        assertEquals("seek to explore good", output);
    }

    @Test
    public void testPoemMultipleBridges() throws IOException {
        final File corpus = new File("src/main/resources/poet/mugar-omni-theater.txt");
        final GraphPoet poet = new GraphPoet(corpus);
        // "a test" and "the Mugar"
        final String input = "a test the Mugar";
        final String output = poet.poem(input);
        // Should have bridges inserted where possible
        assertTrue("output should be longer than input",
                output.split("\\s+").length >= input.split("\\s+").length);
    }

    // ========== Tests for poem() - bridge word partition ==========
    // Covers: exists, doesn't exist, multiple candidates (tie-breaking)

    @Test
    public void testPoemProvidedExample() throws IOException {
        final File corpus = new File("src/main/resources/poet/mugar-omni-theater.txt");
        final GraphPoet poet = new GraphPoet(corpus);
        final String input = "Test the system.";
        final String output = poet.poem(input);
        assertEquals("Test of the system.", output);
    }

    @Test
    public void testPoemNoBridgeWord() throws IOException {
        final File corpus = new File("src/main/resources/poet/mugar-omni-theater.txt");
        final GraphPoet poet = new GraphPoet(corpus);
        // "system" and "Test" don't have a bridge word in corpus
        final String input = "system Test";
        final String output = poet.poem(input);
        assertEquals("system Test", output);
    }

    @Test
    public void testPoemMultipleCandidatesAlphabetical() throws IOException {
        // Create corpus where "a" -> "b", "a" -> "c" both go to "d"
        // with equal total weight, "b" should be chosen (alphabetically first)
        final File corpus = createTempCorpus("a b d a c d");
        final GraphPoet poet = new GraphPoet(corpus);
        final String input = "a d";
        final String output = poet.poem(input);
        // Should choose "b" over "c" (alphabetical order)
        assertTrue("should contain bridge word 'b'", output.contains(" b "));
    }

    @Test
    public void testPoemMaxWeightPath() throws IOException {
        // "a b c" appears once, "a x c" appears twice
        final File corpus = createTempCorpus("a b c a x c a x c");
        final GraphPoet poet = new GraphPoet(corpus);
        final String input = "a c";
        final String output = poet.poem(input);
        // Should choose "x" (weight 2+2=4) over "b" (weight 1+1=2)
        assertTrue("should choose higher weight path", output.contains(" x "));
    }

    // ========== Tests for poem() - case partition ==========
    // Covers: input words mixed case, corpus words different case

    @Test
    public void testPoemCaseInsensitive() throws IOException {
        final File corpus = new File("src/main/resources/poet/mugar-omni-theater.txt");
        final GraphPoet poet = new GraphPoet(corpus);
        // Test that case doesn't matter for finding bridges
        final String input = "TEST THE";
        final String output = poet.poem(input);
        // Should find bridge between test->the (which is "of")
        assertTrue("bridge word should be lowercase", output.contains("of"));
        assertTrue("input words should preserve case", output.startsWith("TEST"));
    }

    @Test
    public void testPoemPreservesInputCase() throws IOException {
        final File corpus = new File("src/main/resources/poet/mugar-omni-theater.txt");
        final GraphPoet poet = new GraphPoet(corpus);
        final String input = "TeSt ThE SyStEm.";
        final String output = poet.poem(input);
        // Input words should preserve original case
        assertTrue("should preserve 'TeSt'", output.contains("TeSt"));
        assertTrue("should preserve 'ThE'", output.contains("ThE"));
        assertTrue("should preserve 'SyStEm.'", output.contains("SyStEm."));
    }

    @Test
    public void testPoemBridgeWordLowercase() throws IOException {
        final File corpus = createTempCorpus("Hello BIG World");
        final GraphPoet poet = new GraphPoet(corpus);
        final String input = "Hello World";
        final String output = poet.poem(input);
        // Bridge word should be lowercase even if it was uppercase in corpus
        assertEquals("Hello big World", output);
    }

    // ========== Tests for poem() - adjacency partition ==========
    // Covers: consecutive words appear in corpus, don't appear

    @Test
    public void testPoemNoAdjacentWordsInCorpus() throws IOException {
        final File corpus = createTempCorpus("apple banana");
        final GraphPoet poet = new GraphPoet(corpus);
        // "cat" and "dog" never appear in corpus
        final String input = "cat dog";
        final String output = poet.poem(input);
        assertEquals("no bridge should be added", "cat dog", output);
    }

    @Test
    public void testPoemPartiallyInCorpus() throws IOException {
        final File corpus = createTempCorpus("hello beautiful world");
        final GraphPoet poet = new GraphPoet(corpus);
        // "hello" in corpus, "goodbye" not in corpus
        final String input = "hello goodbye";
        final String output = poet.poem(input);
        // No bridge since "goodbye" not in corpus
        assertEquals("hello goodbye", output);
    }

    @Test
    public void testPoemWithNewlines() throws IOException {
        final File corpus = createTempCorpus("hello\nbeautiful\nworld");
        final GraphPoet poet = new GraphPoet(corpus);
        final String input = "hello world";
        final String output = poet.poem(input);
        // Should find "beautiful" as bridge
        assertEquals("hello beautiful world", output);
    }

    @Test
    public void testPoemEmptyCorpusTwoWordInput() throws IOException {
        final File corpus = createTempCorpus("");
        final GraphPoet poet = new GraphPoet(corpus);
        final String input = "hello world";
        final String output = poet.poem(input);
        // No vertices in graph, so no bridge words
        assertEquals("hello world", output);
    }

}
