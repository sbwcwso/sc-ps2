/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 * 
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 * 
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {
    
    /*
     * Provide a ConcreteEdgesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }
    
    /*
     * Testing ConcreteEdgesGraph...
     */
    
    // Testing strategy for ConcreteEdgesGraph.toString()
    //   - Empty graph
    //   - Graph with vertices, no edges
    //   - Graph with vertices and edges (ensures sorting of vertices and edges)
    //   - Repeated calls to toString() to ensure consistency
    //   - Consistency after graph modifications (add, set, remove)
    @Test
    public void testToStringEmptyGraph() {
        Graph<String> graph = new ConcreteEdgesGraph();
        String expected = "Graph: 0 vertices, 0 edges\n"
                        + "Vertices: []\n"
                        + "Edges:\n";
        assertEquals("expected specific string for empty graph", expected, graph.toString());
    }

    @Test
    public void testToStringVerticesNoEdges() {
        Graph<String> graph = new ConcreteEdgesGraph();
        graph.add("B");
        graph.add("A");
        String expected = "Graph: 2 vertices, 0 edges\n"
                        + "Vertices: [A, B]\n" // Note: sorted
                        + "Edges:\n";
        assertEquals("expected specific string for graph with only vertices", expected, graph.toString());
    }

    @Test
    public void testToStringConsistency() {
        Graph<String> graph = new ConcreteEdgesGraph();
        graph.set("C", "A", 3);
        graph.set("B", "A", 2);
        graph.set("C", "B", 1);

        // Expected output must match the defined format, with sorted vertices and edges
        String expected = "Graph: 3 vertices, 3 edges\n"
                        + "Vertices: [A, B, C]\n"
                        + "Edges:\n"
                        + "  B --(2)--> A\n"   // Sorted alphabetically
                        + "  C --(1)--> B\n"   // Corrected order
                        + "  C --(3)--> A\n";  // Corrected order
        for (int i = 0; i < 3; i++) {
            assertEquals("expected specific string for graph with vertices and edges",
                 expected, graph.toString());
        }

        // add vertex and edge then check again
        graph.add("D");
        graph.set("A", "D", 4);
        String expectedAfterModification = "Graph: 4 vertices, 4 edges\n"
                        + "Vertices: [A, B, C, D]\n"
                        + "Edges:\n"
                        + "  A --(4)--> D\n"
                        + "  B --(2)--> A\n"
                        + "  C --(1)--> B\n"
                        + "  C --(3)--> A\n";
        for (int i = 0; i < 3; i++) {
            assertEquals("expected specific string after graph modification",
                 expectedAfterModification, graph.toString());
        }

        // remove edge and check again
        graph.set("C", "B", 0);
        String expectedAfterEdgeRemoval = "Graph: 4 vertices, 3 edges\n"
                        + "Vertices: [A, B, C, D]\n"
                        + "Edges:\n"
                        + "  A --(4)--> D\n"
                        + "  B --(2)--> A\n"
                        + "  C --(3)--> A\n";
        for (int i = 0; i < 3; i++) {
            assertEquals("expected specific string after edge removal",
                 expectedAfterEdgeRemoval, graph.toString());
        }

        // remove vertex and check again
        graph.remove("A");
        String expectedAfterVertexRemoval = "Graph: 3 vertices, 0 edges\n"
                        + "Vertices: [B, C, D]\n"
                        + "Edges:\n";
        for (int i = 0; i < 3; i++) {
            assertEquals("expected specific string after vertex removal",
                 expectedAfterVertexRemoval, graph.toString());
        }
    }
    
    //
    // Tests for Edge class
    //
    /*
     * Testing strategy for Edge:
     *
     * Constructor:
     *   - weight > 0 (valid)
     *   - weight = 0 (invalid, expects IllegalArgumentException)
     *   - weight < 0 (invalid, expects IllegalArgumentException)
     *
     * Observers (getters):
     *   - getSource()
     *   - getTarget()
     *   - getWeight()
     *
     * toString():
     *   - Check for exact string format.
     *
     * equals():
     *   - Reflexive: an edge equals itself.
     *   - Symmetric: two equal edges equal each other.
     *   - Transitive: if e1.equals(e2) and e2.equals(e3), then e1.equals(e3).
     *   - Edges are equal if and only if they have the same source, target, AND weight.
     *   - Unequal cases:
     *     - Different source
     *     - Different target
     *     - Different weight (same source/target)
     *     - Different object type
     *     - vs. null
     *
     * hashCode():
     *   - Equal objects must have equal hash codes.
     *   - Based on source, target, AND weight.
     */

    @Test
    public void testEdgeGetters() {
        Edge edge = new Edge("A", "B", 10);
        assertEquals("expected correct source", "A", edge.getSource());
        assertEquals("expected correct target", "B", edge.getTarget());
        assertEquals("expected correct weight", 10, edge.getWeight());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeConstructorZeroWeight() {
        new Edge("A", "B", 0); // weight must be positive
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeConstructorNegativeWeight() {
        new Edge("A", "B", -5); // weight must be positive
    }

    @Test
    public void testEdgeToString() {
        Edge edge = new Edge("Src", "Dst", 5);
        String expected = "Src --(5)--> Dst";
        assertEquals("toString format should match expected", expected, edge.toString());
    }

    @Test
    public void testEdgeEquals() {
        Edge edge1 = new Edge("A", "B", 10);
        Edge edge2 = new Edge("A", "B", 10); // Identical to edge1
        Edge edge3 = new Edge("B", "A", 10); // Different source/target
        Edge edge4 = new Edge("A", "B", 20); // Same source/target, different weight
        Edge edge5 = new Edge("X", "Y", 10); // Different source and target

        // Reflexive
        assertTrue("edge should be equal to itself", edge1.equals(edge1));
        
        // Symmetric
        assertTrue("two identical edges should be equal", edge1.equals(edge2));
        assertTrue("symmetry: edge2 should equal edge1", edge2.equals(edge1));
        
        // Transitive
        Edge edge6 = new Edge("A", "B", 10);
        assertTrue("edge1 equals edge2", edge1.equals(edge2));
        assertTrue("edge2 equals edge6", edge2.equals(edge6));
        assertTrue("transitivity: edge1 should equal edge6", edge1.equals(edge6));
        
        // Different source/target
        assertFalse("edges with different source/target should not be equal", edge1.equals(edge3));
        
        // Different weight (same source/target) - NOW SHOULD BE UNEQUAL
        assertFalse("edges with same source/target but different weight should not be equal", 
                    edge1.equals(edge4));
        
        // Different source and target
        assertFalse("edges with different source and target should not be equal", edge1.equals(edge5));
        
        // null and different types
        assertFalse("edge should not be equal to null", edge1.equals(null));
        assertFalse("edge should not be equal to a different object type", edge1.equals("A"));
    }

    @Test
    public void testEdgeHashCode() {
        Edge edge1 = new Edge("A", "B", 10);
        Edge edge2 = new Edge("A", "B", 10);
        Edge edge3 = new Edge("A", "B", 20); // Same source/target, different weight

        // Equal objects must have equal hash codes
        assertEquals("equal objects must have equal hash codes", 
                     edge1.hashCode(), edge2.hashCode());
        
        // Different weight means different objects, so hash codes may differ
        // (but we don't assert they must be different, as hash collisions are allowed)
        assertFalse("edges with different weights are not equal", edge1.equals(edge3));
    }
}
