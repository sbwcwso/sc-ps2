/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package poet;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

import graph.Graph;

/**
 * A graph-based poetry generator.
 * 
 * <p>
 * GraphPoet is initialized with a corpus of text, which it uses to derive a
 * word affinity graph.
 * Vertices in the graph are words. Words are defined as non-empty
 * case-insensitive strings of non-space non-newline characters. They are
 * delimited in the corpus by spaces, newlines, or the ends of the file.
 * Edges in the graph count adjacencies: the number of times "w1" is followed by
 * "w2" in the corpus is the weight of the edge from w1 to w2.
 * 
 * <p>
 * For example, given this corpus:
 * 
 * <pre>
 *     Hello, HELLO, hello, goodbye!
 * </pre>
 * <p>
 * the graph would contain two edges:
 * <ul>
 * <li>("hello,") -> ("hello,") with weight 2
 * <li>("hello,") -> ("goodbye!") with weight 1
 * </ul>
 * <p>
 * where the vertices represent case-insensitive {@code "hello,"} and
 * {@code "goodbye!"}.
 * 
 * <p>
 * Given an input string, GraphPoet generates a poem by attempting to
 * insert a bridge word between every adjacent pair of words in the input.
 * The bridge word between input words "w1" and "w2" will be some "b" such that
 * w1 -> b -> w2 is a two-edge-long path with maximum-weight weight among all
 * the two-edge-long paths from w1 to w2 in the affinity graph.
 * If there are no such paths, no bridge word is inserted.
 * In the output poem, input words retain their original case, while bridge
 * words are lower case. The whitespace between every word in the poem is a
 * single space.
 * 
 * <p>
 * For example, given this corpus:
 * 
 * <pre>
 *     This is a test of the Mugar Omni Theater sound system.
 * </pre>
 * <p>
 * on this input:
 * 
 * <pre>
 *     Test the system.
 * </pre>
 * <p>
 * the output poem would be:
 * 
 * <pre>
 *     Test of the system.
 * </pre>
 * 
 * <p>
 * PS2 instructions: this is a required ADT class, and you MUST NOT weaken
 * the required specifications. However, you MAY strengthen the specifications
 * and you MAY add additional methods.
 * You MUST use Graph in your rep, but otherwise the implementation of this
 * class is up to you.
 */
public class GraphPoet {

    private final Graph<String> graph = Graph.empty();
    // Snapshot of graph state after construction, used to verify immutability
    private final Set<String> initialVertices;
    private final Map<String, Map<String, Integer>> initialEdges;

    // Abstraction function:
    // AF(graph) = a poet that generates poems based on the word affinity
    // graph 'graph', where vertices are words and edge weights
    // are counts of adjacencies in the corpus

    // Representation invariant:
    // - graph != null
    // - all vertices in graph are non-empty lowercase strings
    // - graph state equals initial state (vertices and edges unchanged after
    // construction)

    // Safety from rep exposure:
    // all fields are private and final, graph is not exposed to clients

    /**
     * Create a new poet with the graph from corpus (as described above).
     * 
     * @param corpus text file from which to derive the poet's affinity graph
     * @throws IOException if the corpus file cannot be found or read
     */
    public GraphPoet(File corpus) throws IOException {
        try (Scanner scanner = new Scanner(new FileReader(corpus))) {
            var words = scanner.useDelimiter("\\s+")
                    .tokens()
                    .map(String::toLowerCase)
                    .collect(Collectors.toList());

            for (int i = 0; i < words.size() - 1; i++) {
                String source = words.get(i);
                String target = words.get(i + 1);
                int weight = graph.set(source, target, 0);
                graph.set(source, target, weight + 1);
            }
        }

        // Save snapshot of graph state for immutability checking
        initialVertices = Set.copyOf(graph.vertices());
        initialEdges = new HashMap<>();
        for (String source : graph.vertices()) {
            Map<String, Integer> targets = graph.targets(source);
            initialEdges.put(source, Map.copyOf(targets));
        }

        checkRep();
    }

    // checkRep
    private void checkRep() {
        assert graph != null : "graph is null";

        // Check all vertices are non-empty lowercase strings
        for (String vertex : graph.vertices()) {
            assert vertex != null : "vertex is null";
            assert !vertex.isEmpty() : "vertex is empty";
            assert vertex.equals(vertex.toLowerCase()) : "vertex '" + vertex + "' is not lowercase";
        }

        // Check graph has not been modified after construction (immutability)
        if (initialVertices != null && initialEdges != null) {
            Set<String> currentVertices = graph.vertices();
            assert currentVertices.equals(initialVertices)
                    : "vertices changed: expected " + initialVertices + " but got " + currentVertices;

            // Check all edges remain unchanged
            for (String source : initialVertices) {
                Map<String, Integer> currentTargets = graph.targets(source);
                Map<String, Integer> expectedTargets = initialEdges.get(source);
                assert currentTargets.equals(expectedTargets)
                        : "edges from '" + source + "' changed: expected " + expectedTargets
                                + " but got " + currentTargets;
            }
        }
    }

    /**
     * Generate a poem.
     * if the weight is equal, use the one that is first in alphabetical order.
     * 
     * @param input string from which to create the poem
     * @return poem (as described above)
     */
    public String poem(String input) {
        checkRep();

        String[] inputWords = input.split("\\s+");
        if (inputWords.length < 2) {
            checkRep();
            return input;
        }
        StringBuilder poemBuilder = new StringBuilder();

        for (int i = 0; i < inputWords.length - 1; i++) {
            String word = inputWords[i];
            poemBuilder.append(word).append(" ");

            String lowerWord1 = word.toLowerCase();
            String lowerWord2 = inputWords[i + 1].toLowerCase();

            // Find the best bridge word
            String bridgeWord = null;
            int maxWeight = 0;

            for (String candidate : graph.vertices()) {
                // Use targets() to query edges without modifying graph
                Map<String, Integer> targetsFromWord1 = graph.targets(lowerWord1);
                Map<String, Integer> targetsFromCandidate = graph.targets(candidate);

                int weight1 = targetsFromWord1.getOrDefault(candidate, 0);
                int weight2 = targetsFromCandidate.getOrDefault(lowerWord2, 0);

                if (weight1 == 0 || weight2 == 0) {
                    continue; // no valid path through this candidate
                }

                int totalWeight = weight1 + weight2;
                if (totalWeight > maxWeight) {
                    maxWeight = totalWeight;
                    bridgeWord = candidate;
                } else if (totalWeight == maxWeight && bridgeWord != null && candidate.compareTo(bridgeWord) < 0) {
                    bridgeWord = candidate;
                }
            }

            // Insert the bridge word if found
            if (bridgeWord != null) {
                poemBuilder.append(bridgeWord).append(" ");
            }
        }

        poemBuilder.append(inputWords[inputWords.length - 1]);

        checkRep();
        return poemBuilder.toString();
    }

    /**
     * Return a string representation of this poet.
     * 
     * @return string representation of this poet
     */
    @Override
    public String toString() {
        return "GraphPoet with graph: \n" + graph.toString();
    }
}
