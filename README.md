# Graph Poetry: MIT 6.005 Problem Set 2

A Java implementation of a graph-based poetry generator that discovers hidden linguistic patterns in text corpora and weaves them into new poetic compositions.

## Project Overview

This project implements **GraphPoet**, an algorithm that analyzes word adjacency patterns in a text corpus to generate poetry by inserting semantically meaningful bridge words. Based on [MIT 6.005 Software Construction Problem Set 2](https://ocw.mit.edu/ans7870/6/6.005/s16/psets/ps2/).

### How It Works

1. **Build Word Affinity Graph**: Parse a text corpus and create a directed weighted graph where:
   - **Vertices** = unique words (case-insensitive, lowercase)
   - **Edges** = word adjacencies with weights representing occurrence frequency

2. **Generate Poetry**: Given an input phrase, find optimal two-hop bridge words:
   - For each adjacent word pair `(w1, w2)` in input
   - Find candidate `b` where `w1 → b → w2` exists in the graph
   - Select bridge with maximum total edge weight `weight(w1→b) + weight(b→w2)`
   - Ties broken alphabetically

3. **Output**: Insert bridge words between input words, preserving original case for input words while bridge words are lowercase.

### Example

**Corpus**: Star Trek opening monologue
```
Explore strange new worlds. Seek out new life and new civilizations...
```

**Input**: `"Explore new life."`  
**Output**: `"Explore strange new life."` 🚀

The algorithm discovers that "strange" bridges "explore" and "new" based on the corpus pattern.

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   ├── graph/
│   │   │   ├── Graph.java              # Graph ADT interface
│   │   │   ├── ConcreteEdgesGraph.java # Edge-list implementation
│   │   │   └── ConcreteVerticesGraph.java # Adjacency-list implementation
│   │   └── poet/
│   │       ├── GraphPoet.java          # Poetry generator
│   │       └── Main.java               # Demo program
│   └── resources/
│       └── poet/
│           ├── mugar-omni-theater.txt  # MIT corpus
│           ├── shakespeare.txt         # Hamlet's soliloquy
│           └── startrek.txt           # Star Trek monologue
└── test/
    └── java/
        ├── graph/                      # Graph implementation tests
        └── poet/
            └── GraphPoetTest.java      # GraphPoet tests
```

## Implementation Highlights

### Graph ADT
Two implementations provided:
- **ConcreteEdgesGraph**: Edge-list representation with explicit `Edge` objects
- **ConcreteVerticesGraph**: Adjacency-list representation with `Vertex` objects

Both support:
- `set(source, target, weight)`: Add/modify/remove edges
- `vertices()`: Get all vertices
- `sources(target)` / `targets(source)`: Query edges

### GraphPoet Features

**Immutability Enforcement**:
- Graph state snapshot saved after construction
- `checkRep()` verifies graph remains unchanged after `poem()` calls
- Uses defensive copying and Java Stream API

**Query-Only Edge Access**:
- Uses `graph.targets()` instead of `graph.set()` for edge weight queries
- Ensures `poem()` is a pure observer method with no side effects

**Representation Invariant**:
- Graph is non-null
- All vertices are non-empty lowercase strings
- Graph structure is immutable after construction

**Enhanced `checkRep()`**:
```java
// Validates:
1. Graph not null
2. All vertices are non-empty and lowercase
3. Graph state matches initial snapshot (immutability)
```

## Testing Strategy

Comprehensive test partitioning following MIT 6.005 principles:

### Constructor Tests
- Empty corpus
- Single word
- Multiple words with repetition (edge weight accumulation)
- Different case variations (case-insensitive handling)
- Complex corpus with known patterns

### `poem()` Method Tests

**Input Length Partition**:
- 0 words (empty string)
- 1 word (no bridges possible)
- 2 words (single bridge opportunity)
- \>2 words (multiple bridges)

**Bridge Word Partition**:
- Bridge exists
- No bridge (no two-hop path)
- Multiple candidates (weight comparison)
- Tied weights (alphabetical tie-breaking)

**Case Handling**:
- Mixed case input (preserved)
- Corpus case variations (normalized)
- Bridge words (forced lowercase)

**Adjacency Partition**:
- Words appear consecutively in corpus
- Words don't appear in corpus
- Partial appearance
- Newline-separated words

All tests use temporary files to create custom corpora for precise verification.

## Building and Running

### Prerequisites
- Java 11 or higher
- Maven 3.6+

### Compile
```bash
mvn clean compile
```

### Run Tests
```bash
mvn test
```

### Run Demo
```bash
mvn exec:java -Dexec.mainClass="poet.Main"
```

Expected output:
```
Ordinary input: "Explore new life."
Poetic output:  "Explore strange new life."

🚀 The graph poet boldly goes where no word has gone before!
```

## Design Decisions

1. **Stream API for Corpus Parsing**: Uses Java Streams for cleaner word extraction and lowercase conversion
2. **Immutability Verification**: Saves graph snapshots to detect accidental mutations
3. **Defensive Programming**: Comprehensive `checkRep()` catches representation invariant violations
4. **Query-Based Edge Access**: Avoids mutating operations during poem generation
5. **Test-Driven Development**: Extensive partitioning ensures correctness across edge cases

## Key Concepts Demonstrated

- **Abstract Data Types (ADTs)**: Well-specified Graph interface with multiple implementations
- **Representation Invariants**: Rigorous checking with assertions
- **Immutability**: Defensive copying and mutation detection
- **Testing**: Systematic input partitioning and boundary testing
- **Specification**: Clear pre/postconditions and observer/mutator distinction

## License

Copyright (c) 2015-2016 MIT 6.005 course staff. All rights reserved.  
Redistribution requires permission of course staff.
