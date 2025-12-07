/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph.
 * 
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph implements Graph<String> {
    
    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();
    
    // Abstraction function:
    //   AF(vertices, edges) = a directed graph where the set of vertices is the
    //                         set of strings in `vertices`, and the set of edges
    //                         is represented by the list of `Edge` objects in `edges`.
    //                         Each `Edge(source, target, weight)` represents a directed
    //                         edge from `source` to `target` with a given `weight`.
    //
    // Representation invariant:
    //   - `vertices` and `edges` are non-null.
    //   - Every edge in `edges` is non-null.
    //   - No two edges in `edges` have the same source and target vertices.
    //   - Every source and target vertex of an edge in `edges` must be present
    //     in the `vertices` set.
    //   - The weight of every edge is positive (enforced by Edge's RI).
    //
    // Safety from rep exposure:
    //   - All fields (`vertices`, `edges`) are private and final.
    //   - `vertices()` returns a defensive copy of the `vertices` set.
    //   - `sources()` and `targets()` return new Map instances, not exposing any
    //     internal representation.
    //   - The `Edge` class is immutable, so returning Edge objects is safe.
    

    public ConcreteEdgesGraph() {
        checkRep();
    }
    
    private void checkRep() {
        assert vertices != null : "vertices cannot be null";
        assert edges != null : "edges cannot be null";

        // the vertex set contains all sources and targets of edges
        for (Edge edge : edges) {
            assert edge != null : "edge cannot be null";
            assert vertices.contains(edge.getSource()) : "source vertex must be in vertices";
            assert vertices.contains(edge.getTarget()) : "target vertex must be in vertices";
        }

        // no two edges have the same source and target
        long uniqueSourceTargetPairs = edges.stream()
                                            .map(e -> java.util.Map.entry(e.getSource(), e.getTarget()))
                                            .distinct()
                                            .count();
        assert edges.size() == uniqueSourceTargetPairs : "duplicate edge with same source and target found";

    }
    
    @Override
    public boolean add(String vertex) {
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }
    
    @Override
    public int set(String source, String target, int weight) {
        // fail fast on negative weight
        if (weight < 0) {
            throw new IllegalArgumentException("weight cannot be negative");
        }
        
        int index = findEdgeIndex(source, target);
        if (index == -1) {
            // edge not in graph
            if (weight > 0) {
                // add new edge
                edges.add(new Edge(source, target, weight));
                vertices.add(source);
                vertices.add(target);
            }
            checkRep();
            return 0;
        } else {
            // edge already in graph
            Edge existingEdge = edges.get(index);
            int oldWeight = existingEdge.getWeight();
            if (weight == 0) {
                // remove edge
                edges.remove(index);
            } else {
                // update edge weight
                edges.set(index, new Edge(source, target, weight));
            }
            checkRep();
            return oldWeight;
        }

    }
    
    /**
     * Find the first index of an edge with the given source and target vertices.
     * 
     * @param source the source vertex
     * @param target the target vertex
     * @return the first index of the edge in the edges list, or -1 if not found
     */
    private int findEdgeIndex(String source, String target) {
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public boolean remove(String vertex) {
        boolean removed = vertices.remove(vertex);
        if (removed) {
            // remove all edges to or from the vertex
            edges.removeIf(edge -> edge.getSource().equals(vertex)
                    || edge.getTarget().equals(vertex));
        }
        checkRep();
        return removed;
    }
    
    @Override
    public Set<String> vertices() {
        return new HashSet<>(vertices);
    }
    
    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getTarget().equals(target)) {
                result.put(edge.getSource(), edge.getWeight());
            }
        }
        checkRep();
        return result;
    }
    
    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getSource().equals(source)) {
                result.put(edge.getTarget(), edge.getWeight());
            }
        }
        checkRep();
        return result;
    }

        /**
     * Returns a string representation of the graph.
     * The string format is:
     * "Graph: [V] vertices, [E] edges
     *  Vertices: [v1, v2, ..., vn]
     *  Edges:
     *    edge1.toString()
     *    edge2.toString()
     *    ..."
     * where vertices are sorted alphabetically and edges are represented by their
     * own toString() format, also sorted alphabetically.
     *
     * @return a string representation of the graph
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Graph: %d vertices, %d edges\n", vertices.size(), edges.size()));

        List<String> sortedVertices = new ArrayList<>(vertices);
        sortedVertices.sort(String::compareTo);
        sb.append("Vertices: ").append(sortedVertices.toString()).append("\n");

        sb.append("Edges:\n");
        List<String> edgeStrings = new ArrayList<>();
        for (Edge e : edges) {
            edgeStrings.add(e.toString());
        }
        edgeStrings.sort(String::compareTo);
        for (String edgeString : edgeStrings) {
            sb.append("  ").append(edgeString).append("\n");
        }

        return sb.toString();
    }
    
}

/**
 * An implementation of a directed edge in a graph.
 * The edge is from source to target with a positive weight.
 * Immutable.
 * if weight <= 0, throws an IllegalArgumentException.
 * This class is internal to the rep of ConcreteEdgesGraph.
 * 
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Edge {
    
    // fields
    private final String source;
    private final String target;
    private final int weight;
    
    // Abstraction function:
    //   Distance(`source`, `target`) = `weight` (`weight` > 0)
    // Representation invariant:
    //   `source` != null
    //   `target` != null
    //   `weight` > 0
    // Safety from rep exposure:
    //   All fields are private and final. String is immutable. int is primitive.
    
    public Edge(String source, String target, int weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("weight must be positive");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }
    
    private void checkRep() {
        assert source != null : "source cannot be null";
        assert target != null : "target cannot be null";
        assert weight > 0 : "weight must be positive";
    }
    
    public String getSource() {
        return source;
    }
    
    public String getTarget() {
        return target;
    }
    
    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return String.format("%s --(%d)--> %s", source, weight, target);
    }

    // Edges are equal if they have the same source, target, and weight
    @Override
    public boolean equals(Object thatObject) {
        if (this == thatObject) {
            return true;
        }
        if (!(thatObject instanceof Edge)) {
            return false;
        }
        Edge that = (Edge) thatObject;
        return this.source.equals(that.source)
                && this.target.equals(that.target)
                && this.weight == that.weight;
    }

    @Override
    public int hashCode() {
        return source.hashCode() + target.hashCode() + Integer.hashCode(weight);
    }
}
