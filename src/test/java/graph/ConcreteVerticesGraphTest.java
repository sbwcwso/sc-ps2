/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 * 
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 * 
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {
    
    /*
     * Provide a ConcreteVerticesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }
    
    /*
     * Testing ConcreteVerticesGraph...
     */
    
    // Testing strategy for ConcreteVerticesGraph.toString()
    //   - Empty graph
    //   - Graph with vertices, no edges
    //   - Graph with vertices and edges
    //   - Consistency: repeated calls should return same result
    //   - Consistency after modifications (add, set, remove)
    
    @Test
    public void testToStringEmptyGraph() {
        Graph<String> graph = new ConcreteVerticesGraph();
        String expected = "Graph: 0 vertices\n";
        assertEquals("expected specific string for empty graph", expected, graph.toString());
    }
    
    @Test
    public void testToStringVerticesNoEdges() {
        Graph<String> graph = new ConcreteVerticesGraph();
        graph.add("B");
        graph.add("A");
        String expected = "Graph: 2 vertices\n"
                        + "Vertex [A]:\n"
                        + "  Incoming edges: (none)\n"
                        + "  Outgoing edges: (none)\n"
                        + "Vertex [B]:\n"
                        + "  Incoming edges: (none)\n"
                        + "  Outgoing edges: (none)\n";
        assertEquals("expected specific string for graph with only vertices", expected, graph.toString());
    }
    
    @Test
    public void testToStringWithEdges() {
        Graph<String> graph = new ConcreteVerticesGraph();
        graph.set("C", "A", 3);
        graph.set("B", "A", 2);
        graph.set("C", "B", 1);

        String expected = "Graph: 3 vertices\n"
                        + "Vertex [A]:\n"
                        + "  Incoming edges: B --(2)--> A, C --(3)--> A\n"
                        + "  Outgoing edges: (none)\n"
                        + "Vertex [B]:\n"
                        + "  Incoming edges: C --(1)--> B\n"
                        + "  Outgoing edges: B --(2)--> A\n"
                        + "Vertex [C]:\n"
                        + "  Incoming edges: (none)\n"
                        + "  Outgoing edges: C --(3)--> A, C --(1)--> B\n";
        
        // Test consistency with multiple calls
        for (int i = 0; i < 3; i++) {
            assertEquals("expected specific string for graph with edges", expected, graph.toString());
        }
    }
    
    @Test
    public void testToStringConsistency() {
        Graph<String> graph = new ConcreteVerticesGraph();
        graph.set("C", "A", 3);
        graph.set("B", "A", 2);
        graph.set("C", "B", 1);
        
        String expected = "Graph: 3 vertices\n"
                        + "Vertex [A]:\n"
                        + "  Incoming edges: B --(2)--> A, C --(3)--> A\n"
                        + "  Outgoing edges: (none)\n"
                        + "Vertex [B]:\n"
                        + "  Incoming edges: C --(1)--> B\n"
                        + "  Outgoing edges: B --(2)--> A\n"
                        + "Vertex [C]:\n"
                        + "  Incoming edges: (none)\n"
                        + "  Outgoing edges: C --(3)--> A, C --(1)--> B\n";
        
        // Test consistency with multiple calls
        for (int i = 0; i < 3; i++) {
            assertEquals("toString should be consistent", expected, graph.toString());
        }
        
        // Add vertex and edge, then check consistency again
        graph.add("D");
        graph.set("A", "D", 4);
        String expectedAfterModification = "Graph: 4 vertices\n"
                        + "Vertex [A]:\n"
                        + "  Incoming edges: B --(2)--> A, C --(3)--> A\n"
                        + "  Outgoing edges: A --(4)--> D\n"
                        + "Vertex [B]:\n"
                        + "  Incoming edges: C --(1)--> B\n"
                        + "  Outgoing edges: B --(2)--> A\n"
                        + "Vertex [C]:\n"
                        + "  Incoming edges: (none)\n"
                        + "  Outgoing edges: C --(3)--> A, C --(1)--> B\n"
                        + "Vertex [D]:\n"
                        + "  Incoming edges: A --(4)--> D\n"
                        + "  Outgoing edges: (none)\n";
        for (int i = 0; i < 3; i++) {
            assertEquals("toString should be consistent after modification", 
                         expectedAfterModification, graph.toString());
        }
        
        // Remove edge and check consistency again
        graph.set("C", "B", 0);
        String expectedAfterEdgeRemoval = "Graph: 4 vertices\n"
                        + "Vertex [A]:\n"
                        + "  Incoming edges: B --(2)--> A, C --(3)--> A\n"
                        + "  Outgoing edges: A --(4)--> D\n"
                        + "Vertex [B]:\n"
                        + "  Incoming edges: (none)\n"
                        + "  Outgoing edges: B --(2)--> A\n"
                        + "Vertex [C]:\n"
                        + "  Incoming edges: (none)\n"
                        + "  Outgoing edges: C --(3)--> A\n"
                        + "Vertex [D]:\n"
                        + "  Incoming edges: A --(4)--> D\n"
                        + "  Outgoing edges: (none)\n";
        for (int i = 0; i < 3; i++) {
            assertEquals("toString should be consistent after edge removal", 
                         expectedAfterEdgeRemoval, graph.toString());
        }
        
        // Remove vertex and check consistency again
        graph.remove("A");
        String expectedAfterVertexRemoval = "Graph: 3 vertices\n"
                        + "Vertex [B]:\n"
                        + "  Incoming edges: (none)\n"
                        + "  Outgoing edges: (none)\n"
                        + "Vertex [C]:\n"
                        + "  Incoming edges: (none)\n"
                        + "  Outgoing edges: (none)\n"
                        + "Vertex [D]:\n"
                        + "  Incoming edges: (none)\n"
                        + "  Outgoing edges: (none)\n";
        for (int i = 0; i < 3; i++) {
            assertEquals("toString should be consistent after vertex removal", 
                         expectedAfterVertexRemoval, graph.toString());
        }
    }
    
    /*
     * Testing Vertex...
     */
    
    // Testing strategy for Vertex
    //   Constructor:
    //     - Valid label
    //   
    //   getLabel():
    //     - Returns correct label
    //   
    //   addSource() and addTarget():
    //     - Add new edge (returns 0)
    //     - Update existing edge (returns previous weight)
    //   
    //   removeSource() and removeTarget():
    //     - Remove existing edge (returns previous weight)
    //     - Remove non-existent edge (returns 0)
    //   
    //   sources() and targets():
    //     - Empty maps
    //     - Non-empty maps
    //     - Defensive copy (mutations don't affect internal state)
    //   
    //   toString():
    //     - Vertex with no edges
    //     - Vertex with incoming edges only
    //     - Vertex with outgoing edges only
    //     - Vertex with both incoming and outgoing edges
    //     - Alphabetical ordering of edges
    
    @Test
    public void testVertexConstructorAndGetLabel() {
        Vertex vertex = new Vertex("A");
        assertEquals("expected correct label", "A", vertex.getLabel());
    }
    
    @Test
    public void testVertexAddSource() {
        Vertex vertex = new Vertex("A");
        
        // Add new source edge
        int prev1 = vertex.addSource("B", 5);
        assertEquals("expected 0 for new edge", 0, prev1);
        assertTrue("expected B in sources", vertex.sources().containsKey("B"));
        assertEquals("expected weight 5", 5, (int) vertex.sources().get("B"));
        
        // Update existing source edge
        int prev2 = vertex.addSource("B", 10);
        assertEquals("expected previous weight 5", 5, prev2);
        assertEquals("expected updated weight 10", 10, (int) vertex.sources().get("B"));
    }
    
    @Test
    public void testVertexAddTarget() {
        Vertex vertex = new Vertex("A");
        
        // Add new target edge
        int prev1 = vertex.addTarget("C", 7);
        assertEquals("expected 0 for new edge", 0, prev1);
        assertTrue("expected C in targets", vertex.targets().containsKey("C"));
        assertEquals("expected weight 7", 7, (int) vertex.targets().get("C"));
        
        // Update existing target edge
        int prev2 = vertex.addTarget("C", 15);
        assertEquals("expected previous weight 7", 7, prev2);
        assertEquals("expected updated weight 15", 15, (int) vertex.targets().get("C"));
    }
    
    @Test
    public void testVertexRemoveSource() {
        Vertex vertex = new Vertex("A");
        vertex.addSource("B", 5);
        
        // Remove existing source edge
        int prev1 = vertex.removeSource("B");
        assertEquals("expected previous weight 5", 5, prev1);
        assertFalse("expected B not in sources", vertex.sources().containsKey("B"));
        
        // Remove non-existent source edge
        int prev2 = vertex.removeSource("X");
        assertEquals("expected 0 for non-existent edge", 0, prev2);
    }
    
    @Test
    public void testVertexRemoveTarget() {
        Vertex vertex = new Vertex("A");
        vertex.addTarget("C", 7);
        
        // Remove existing target edge
        int prev1 = vertex.removeTarget("C");
        assertEquals("expected previous weight 7", 7, prev1);
        assertFalse("expected C not in targets", vertex.targets().containsKey("C"));
        
        // Remove non-existent target edge
        int prev2 = vertex.removeTarget("Y");
        assertEquals("expected 0 for non-existent edge", 0, prev2);
    }
    
    @Test
    public void testVertexSourcesDefensiveCopy() {
        Vertex vertex = new Vertex("A");
        vertex.addSource("B", 5);
        
        // Get sources map
        var sources = vertex.sources();
        
        // Modify the returned map
        sources.put("X", 100);
        sources.remove("B");
        
        // Verify internal state is unchanged
        assertFalse("external modification should not affect internal state", 
                    vertex.sources().containsKey("X"));
        assertTrue("internal state should preserve original edge", 
                   vertex.sources().containsKey("B"));
    }
    
    @Test
    public void testVertexTargetsDefensiveCopy() {
        Vertex vertex = new Vertex("A");
        vertex.addTarget("C", 7);
        
        // Get targets map
        var targets = vertex.targets();
        
        // Modify the returned map
        targets.put("Y", 200);
        targets.remove("C");
        
        // Verify internal state is unchanged
        assertFalse("external modification should not affect internal state", 
                    vertex.targets().containsKey("Y"));
        assertTrue("internal state should preserve original edge", 
                   vertex.targets().containsKey("C"));
    }
    
    @Test
    public void testVertexToStringNoEdges() {
        Vertex vertex = new Vertex("A");
        String expected = "Vertex [A]:\n"
                        + "  Incoming edges: (none)\n"
                        + "  Outgoing edges: (none)\n";
        assertEquals("expected correct format for vertex with no edges", expected, vertex.toString());
    }
    
    @Test
    public void testVertexToStringIncomingOnly() {
        Vertex vertex = new Vertex("A");
        vertex.addSource("B", 2);
        vertex.addSource("C", 3);
        
        String expected = "Vertex [A]:\n"
                        + "  Incoming edges: B --(2)--> A, C --(3)--> A\n"
                        + "  Outgoing edges: (none)\n";
        assertEquals("expected correct format for vertex with incoming edges", expected, vertex.toString());
    }
    
    @Test
    public void testVertexToStringOutgoingOnly() {
        Vertex vertex = new Vertex("A");
        vertex.addTarget("D", 4);
        vertex.addTarget("E", 5);
        
        String expected = "Vertex [A]:\n"
                        + "  Incoming edges: (none)\n"
                        + "  Outgoing edges: A --(4)--> D, A --(5)--> E\n";
        assertEquals("expected correct format for vertex with outgoing edges", expected, vertex.toString());
    }
    
    @Test
    public void testVertexToStringBothEdges() {
        Vertex vertex = new Vertex("B");
        vertex.addSource("A", 1);
        vertex.addSource("C", 3);
        vertex.addTarget("D", 4);
        vertex.addTarget("E", 5);
        
        String expected = "Vertex [B]:\n"
                        + "  Incoming edges: A --(1)--> B, C --(3)--> B\n"
                        + "  Outgoing edges: B --(4)--> D, B --(5)--> E\n";
        assertEquals("expected correct format for vertex with both edges", expected, vertex.toString());
    }
    
    @Test
    public void testVertexToStringAlphabeticalOrder() {
        Vertex vertex = new Vertex("M");
        // Add in non-alphabetical order
        vertex.addSource("Z", 1);
        vertex.addSource("A", 2);
        vertex.addSource("K", 3);
        vertex.addTarget("Y", 4);
        vertex.addTarget("B", 5);
        
        String result = vertex.toString();
        
        // Verify alphabetical ordering in output
        assertTrue("sources should be alphabetically ordered", 
                   result.indexOf("A --(2)-->") < result.indexOf("K --(3)-->"));
        assertTrue("sources should be alphabetically ordered", 
                   result.indexOf("K --(3)-->") < result.indexOf("Z --(1)-->"));
        assertTrue("targets should be alphabetically ordered", 
                   result.indexOf("M --(5)--> B") < result.indexOf("M --(4)--> Y"));
    }
    
}
