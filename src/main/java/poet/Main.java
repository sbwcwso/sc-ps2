/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package poet;

import java.io.File;
import java.io.IOException;

/**
 * Example program using GraphPoet.
 * 
 * <p>
 * PS2 instructions: you are free to change this example class.
 */
public class Main {

    /**
     * Generate example poetry.
     * 
     * @param args unused
     * @throws IOException if a poet corpus file cannot be found or read
     */
    public static void main(String[] args) throws IOException {
        // Star Trek opening monologue as corpus
        final GraphPoet trekPoet = new GraphPoet(new File("src/main/resources/poet/startrek.txt"));

        // corpus: "Explore strange new worlds. Seek out new life..."
        // "explore" -> "strange" -> "new", so "explore new" => "explore strange new"
        final String input = "Explore new life.";
        System.out.println("Ordinary input: \"" + input + "\"");
        System.out.println("Poetic output:  \"" + trekPoet.poem(input) + "\"");
    }
}
