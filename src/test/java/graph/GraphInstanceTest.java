/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 * 
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {

    // Testing strategy for each operation of Graph:
    // only test Graph<String> for now
    // add():
    //     vertex in graph, vertex already in graph
    //     length of vertex label: 0, 1, many
    // set():
    //     edge not in graph, edge already in graph
    //     weight: 0 and edge in graph, 0 and edge not in graph, positive
    //     source vertex not in graph, source vertex already in graph
    //     target vertex not in graph, target vertex already in graph
    //     number of edges in graph: 0, 1, many
    //     set a reverse edge (if (A->B) exists, set (B->A))
    //     set self-loop edge (A->A)
    // remove():
    //     vertex in graph, vertex not in graph
    //     the incident edges of the removed vertex: 0, 1, many
    //     number of vertices in graph: 1, many
    //     number of edges in graph: 0, 1, many
    //     remove vertex that is source of an edge
    //     remove vertex that is target of an edge
    //     remove vertex that is source and target of multiple edges
    //     remove vertex that has a self-loop edge
    //     remove vertex that is double connected to another vertex (A->B and B->A)
    // test vertices(), sources(), targets():
    //     on empty graph, on non-empty graph
    //     vertices with: 0, 1, many incident edges
    //     sources(), targets(): label not in the graph
    //     also test those methods among the test of add(), set(), remove()
    //     test there is no rep exposure of the returned collections

    /**
     * Overridden by implementation-specific test classes.
     * 
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testInitialVerticesEmpty() {
        // you may use, change, or remove this test
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    // other tests for instance methods of Graph

    // test for add()
    @Test
    public void testAddInEmptyGraph() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertEquals(Collections.singleton("A"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));
    }

    @Test
    public void testAddInOneVertexGraph() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.add("B"));
        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("B"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
    }

    @Test
    public void testAddInManyVertexGraph() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        g.add("C");
        assertTrue(g.add("D"));
        assertEquals(Set.of("A", "B", "C", "D"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("B"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
        assertEquals(Collections.emptyMap(), g.sources("C"));
        assertEquals(Collections.emptyMap(), g.targets("C"));
        assertEquals(Collections.emptyMap(), g.sources("D"));
        assertEquals(Collections.emptyMap(), g.targets("D"));
    }

    @Test
    public void testAddExistingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");

        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));

        assertFalse(g.add("A"));

        assertEquals(Collections.singleton("A"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));
    }

    // test set()
    @Test
    public void testSetNewEdge() {
        // source and target vertices not in graph
        Graph<String> g = emptyInstance();
        int prevWeight = g.set("A", "B", 5);
        assertEquals(0, prevWeight);
        assertEquals(Set.of("A", "B"), g.vertices());
        // test that the edge is added with correct weight and direction use sources() and targets()
        assertEquals(Collections.singletonMap("A", 5), g.sources("B"));
        assertEquals(Collections.singletonMap("B", 5), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
    }

    @Test
    public void testSetSourceInGraphTargetNotInGraph() {
        Graph<String> g = emptyInstance();
        g.add("A");
        int prevWeight = g.set("A", "B", 3);
        assertEquals(0, prevWeight);
        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Collections.singletonMap("A", 3), g.sources("B"));
        assertEquals(Collections.singletonMap("B", 3), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
    }

    @Test
    public void testSetTargetInGraphSourceNotInGraph() {
        Graph<String> g = emptyInstance();
        g.add("B");
        int prevWeight = g.set("A", "B", 4);
        assertEquals(0, prevWeight);
        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Collections.singletonMap("A", 4), g.sources("B"));
        assertEquals(Collections.singletonMap("B", 4), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
    }

    @Test
    public void testSetExistingEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 2);
        int prevWeight = g.set("A", "B", 6);
        assertEquals(2, prevWeight);
        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Collections.singletonMap("A", 6), g.sources("B"));
        assertEquals(Collections.singletonMap("B", 6), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
    }

    @Test
    public void testSetRemoveEdgeInGraph() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 7);

        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Collections.singletonMap("A", 7), g.sources("B"));
        assertEquals(Collections.singletonMap("B", 7), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("B"));

        int prevWeight = g.set("A", "B", 0);

        assertEquals(7, prevWeight);
        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Collections.emptyMap(), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
        assertEquals(Collections.emptyMap(), g.sources("B"));
    }

    @Test
    public void testSetRemoveEdgeNotInGraph() {
        Graph<String> g = emptyInstance();
        g.set("C", "D", 5);

        assertEquals(Set.of("C", "D"), g.vertices());
        assertEquals(Collections.singletonMap("C", 5), g.sources("D"));
        assertEquals(Collections.singletonMap("D", 5), g.targets("C"));
        assertEquals(Collections.emptyMap(), g.sources("C"));
        assertEquals(Collections.emptyMap(), g.targets("D"));   

        int prevWeight = g.set("A", "B", 0);
        assertEquals(0, prevWeight);

        assertEquals(Set.of("C", "D"), g.vertices());
        assertEquals(Collections.singletonMap("C", 5), g.sources("D"));
        assertEquals(Collections.singletonMap("D", 5), g.targets("C"));
        assertEquals(Collections.emptyMap(), g.sources("C"));
        assertEquals(Collections.emptyMap(), g.targets("D"));   
    }

    @Test
    public void testSetManyEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "C", 2);
        g.set("C", "A", 3);
        assertEquals(Set.of("A", "B", "C"), g.vertices());
        assertEquals(Collections.singletonMap("A", 1), g.sources("B"));
        assertEquals(Collections.singletonMap("B", 2), g.sources("C"));
        assertEquals(Collections.singletonMap("C", 3), g.sources("A"));
        assertEquals(Collections.singletonMap("B", 1), g.targets("A"));
        assertEquals(Collections.singletonMap("C", 2), g.targets("B"));
        assertEquals(Collections.singletonMap("A", 3), g.targets("C"));
    }

    @Test
    public void testSetReverseEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        g.set("B", "A", 5);
        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Collections.singletonMap("A", 4), g.sources("B"));
        assertEquals(Collections.singletonMap("B", 5), g.sources("A"));
        assertEquals(Collections.singletonMap("B", 4), g.targets("A"));
        assertEquals(Collections.singletonMap("A", 5), g.targets("B"));
    }

    @Test
    public void testSetSelfLoopEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "A", 8);
        assertEquals(Collections.singleton("A"), g.vertices());
        assertEquals(Collections.singletonMap("A", 8), g.sources("A"));
        assertEquals(Collections.singletonMap("A", 8), g.targets("A"));
    }

    // test remove()
    @Test
    public void testRemoveExistingVertexNoIncidentEdges() {
        Graph<String> g = emptyInstance();
        g.add("A");

        assertEquals(Collections.singleton("A"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));

        boolean removed = g.remove("A");
        assertTrue(removed);

        assertEquals(Collections.emptySet(), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));
    }

    @Test
    public void testRemoveExistingVertexWithSingleIncidentEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);

        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Collections.singletonMap("A", 5), g.sources("B"));
        assertEquals(Collections.singletonMap("B", 5), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("B"));

        boolean removed = g.remove("A");
        assertTrue(removed);

        assertEquals(Collections.singleton("B"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("B"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
    }

    @Test
    public void testRemoveExistingVertexWithManyIncidentEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("C", "A", 2);
        g.set("A", "D", 3);

        assertEquals(Set.of("A", "B", "C", "D"), g.vertices());
        assertEquals(Collections.singletonMap("C", 2), g.sources("A"));
        assertEquals(Collections.singletonMap("A", 1), g.sources("B"));
        assertEquals(Collections.emptyMap(), g.sources("C"));
        assertEquals(Collections.singletonMap("A", 3), g.sources("D"));
        assertEquals(Map.of("B", 1, "D", 3), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.targets("B")); 
        assertEquals(Collections.singletonMap("A", 2), g.targets("C"));
        assertEquals(Collections.emptyMap(), g.targets("D"));

        boolean removed = g.remove("A");
        assertTrue(removed);

        assertEquals(Set.of("B", "C", "D"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("B"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
        assertEquals(Collections.emptyMap(), g.sources("C"));
        assertEquals(Collections.emptyMap(), g.targets("C"));
        assertEquals(Collections.emptyMap(), g.sources("D"));
        assertEquals(Collections.emptyMap(), g.targets("D"));
    }

    @Test
    public void testRemoveNonExistingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertEquals(Collections.singleton("A"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));

        boolean removed = g.remove("B");
        assertFalse(removed);

        assertEquals(Collections.singleton("A"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));
    }

    @Test
    public void testRemoveVertexInManyVertexManyEdgeGraph() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "C", 2);
        g.set("C", "A", 3);
        g.set("A", "D", 4);
        g.set("C", "D", 5);

        assertEquals(Set.of("A", "B", "C", "D"), g.vertices());
        assertEquals(Collections.singletonMap("C", 3), g.sources("A"));
        assertEquals(Collections.singletonMap("A", 1), g.sources("B"));
        assertEquals(Collections.singletonMap("B", 2), g.sources("C"));
        assertEquals(Map.of("A", 4, "C", 5), g.sources("D"));
        assertEquals(Map.of("B", 1, "D", 4), g.targets("A"));
        assertEquals(Collections.singletonMap("C", 2), g.targets("B"));
        assertEquals(Map.of("A", 3, "D", 5), g.targets("C"));
        assertEquals(Collections.emptyMap(), g.targets("D"));   

        boolean removed = g.remove("A");
        assertTrue(removed);

        assertEquals(Set.of("B", "C", "D"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("B"));
        assertEquals(Collections.singletonMap("C", 2), g.targets("B"));
        assertEquals(Collections.singletonMap("B", 2), g.sources("C"));
        assertEquals(Collections.singletonMap("D", 5), g.targets("C"));
        assertEquals(Collections.singletonMap("C", 5), g.sources("D"));
        assertEquals(Collections.emptyMap(), g.targets("D"));
    }

    @Test
    public void testRemoveVertexThatIsSourceOfAnEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.singletonMap("A", 3), g.sources("B"));
        assertEquals(Collections.singletonMap("B", 3), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.targets("B"));

        boolean removed = g.remove("A");
        assertTrue(removed);

        assertEquals(Collections.singleton("B"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("B"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
    }

    @Test
    public void testRemoveVertexThatIsTargetOfAnEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);

        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Collections.singletonMap("A", 4), g.sources("B"));
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.singletonMap("B", 4), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.targets("B"));

        boolean removed = g.remove("B");
        assertTrue(removed);

        assertEquals(Collections.singleton("A"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));
    }

    @Test
    public void testRemoveVertexThatIsSourceAndTargetOfMultipleEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("C", "A", 2);
        g.set("A", "D", 3);

        assertEquals(Set.of("A", "B", "C", "D"), g.vertices());
        assertEquals(Collections.singletonMap("C", 2), g.sources("A"));
        assertEquals(Collections.singletonMap("A", 1), g.sources("B"));
        assertEquals(Collections.emptyMap(), g.sources("C"));
        assertEquals(Collections.singletonMap("A", 3), g.sources("D"));
        assertEquals(Map.of("B", 1, "D", 3), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
        assertEquals(Collections.singletonMap("A", 2), g.targets("C"));
        assertEquals(Collections.emptyMap(), g.targets("D"));

        boolean removed = g.remove("A");
        assertTrue(removed);

        assertEquals(Set.of("B", "C", "D"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("B"));
        assertEquals(Collections.emptyMap(), g.targets("B"));
        assertEquals(Collections.emptyMap(), g.sources("C"));
        assertEquals(Collections.emptyMap(), g.targets("C"));
        assertEquals(Collections.emptyMap(), g.sources("D"));
        assertEquals(Collections.emptyMap(), g.targets("D"));
    }

    @Test
    public void testRemoveVertexThatHasSelfLoopEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "A", 5);

        assertEquals(Collections.singleton("A"), g.vertices());
        assertEquals(Collections.singletonMap("A", 5), g.sources("A"));
        assertEquals(Collections.singletonMap("A", 5), g.targets("A")); 

        boolean removed = g.remove("A");
        assertTrue(removed);
        assertEquals(Collections.emptySet(), g.vertices());
    }

    @Test
    public void testRemoveVertexThatIsDoubleConnectedToAnotherVertex() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 2);
        g.set("B", "A", 3);
        
        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Collections.singletonMap("B", 3), g.sources("A"));
        assertEquals(Collections.singletonMap("A", 2), g.sources("B"));
        assertEquals(Collections.singletonMap("A", 3), g.targets("B"));
        assertEquals(Collections.singletonMap("B", 2), g.targets("A"));

        boolean removed = g.remove("A");
        assertTrue(removed);

        assertEquals(Collections.singleton("B"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("B"));   
        assertEquals(Collections.emptyMap(), g.targets("B"));
    }

    // test vertices(), sources(), targets()
    @Test
    public void testVerticesSourcesTargetsOnEmptyGraph() {
        Graph<String> g = emptyInstance();
        assertEquals(Collections.emptySet(), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));
    }

    @Test
    public void testSourcesTargetsLabelNotInGraph() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("C"));
        assertEquals(Collections.emptyMap(), g.targets("C"));
    }

    @Test
    public void testVerticesNoRepExposure() {
        Graph<String> g = emptyInstance();
        g.add("a");
        g.add("b");
        g.add("c");
        Set<String> vertices = g.vertices();
        vertices.add("d"); // attempt to modify the returned set
        assertFalse(g.vertices().contains("d")); // original graph should not be affected
        vertices.remove("a"); // attempt to modify the returned set
        assertTrue(g.vertices().contains("a")); // original graph should not be affected
    }

    @Test
    public void testSourcesNoRepExposure() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 1);
        g.set("c", "b", 2);
        Map<String, Integer> sources = g.sources("b");
        sources.put("d", 3); // attempt to modify the returned map
        assertFalse(g.sources("b").containsKey("d")); // original graph should not be affected
        sources.remove("a"); // attempt to modify the returned map
        assertTrue(g.sources("b").containsKey("a")); // original graph should not be affected
    }

    @Test
    public void testTargetsNoRepExposure() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 1);
        g.set("a", "c", 2);
        Map<String, Integer> targets = g.targets("a");
        targets.put("d", 3); // attempt to modify the returned map
        assertFalse(g.targets("a").containsKey("d")); // original graph should not be affected
        targets.remove("b"); // attempt to modify the returned map
        assertTrue(g.targets("a").containsKey("b")); // original graph should not be affected
    }


    // Other tests for vertices(), sources(), targets() are included in the tests for add(), set(), and remove()
}