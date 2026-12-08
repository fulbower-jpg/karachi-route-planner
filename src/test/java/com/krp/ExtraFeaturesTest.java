package com.krp;

import com.krp.ds.BST;
import com.krp.ds.MyLinkedList;
import com.krp.ds.Trie;
import com.krp.model.Area;
import com.krp.util.SearchHistory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ExtraFeaturesTest {

    private Trie trie;
    private BST bst;
    private SearchHistory history;

    @BeforeEach
    public void setUp() {
        trie = new Trie();
        bst = new BST();
        history = new SearchHistory();
    }

    @Test
    public void testTriePrefixSearch() {
        trie.insert("Gulshan-e-Iqbal");
        trie.insert("Gulshan Chowrangi");
        trie.insert("Gulistan-e-Johar");
        trie.insert("Karachi Port");
        trie.insert("Kemari");
        trie.insert("Saddar");

        // Prefix "Gul" should return 3 areas
        MyLinkedList<String> gulMatches = trie.getWordsWithPrefix("gul");
        assertEquals(3, gulMatches.size());

        // Check case insensitivity
        MyLinkedList<String> karMatches = trie.getWordsWithPrefix("KAR");
        assertEquals(1, karMatches.size());
        assertEquals("Karachi Port", karMatches.get(0));

        // Prefix with no match
        MyLinkedList<String> noMatches = trie.getWordsWithPrefix("Z");
        assertEquals(0, noMatches.size());
    }

    @Test
    public void testBSTSortedOutput() {
        bst.insert("Saddar", new Area(7, "Saddar", 0, 0));
        bst.insert("Clifton", new Area(3, "Clifton", 0, 0));
        bst.insert("Airport", new Area(21, "Airport", 0, 0));
        bst.insert("Nazimabad", new Area(12, "Nazimabad", 0, 0));
        bst.insert("Bahadurabad", new Area(10, "Bahadurabad", 0, 0));

        // Inorder traversal must return strictly alphabetical order:
        // Airport, Bahadurabad, Clifton, Nazimabad, Saddar
        MyLinkedList<Area> sorted = bst.inorderTraversal();
        assertEquals(5, sorted.size());
        assertEquals("Airport", sorted.get(0).getName());
        assertEquals("Bahadurabad", sorted.get(1).getName());
        assertEquals("Clifton", sorted.get(2).getName());
        assertEquals("Nazimabad", sorted.get(3).getName());
        assertEquals("Saddar", sorted.get(4).getName());

        // Test search
        assertNotNull(bst.search("Clifton"));
        assertNotNull(bst.search("clifton")); // case-insensitive
        assertNull(bst.search("NonExistent"));
    }

    @Test
    public void testSearchHistoryLimitOf10() {
        // Insert 15 searches
        for (int i = 1; i <= 15; i++) {
            history.recordSearch("Start" + i, "End" + i, "DIJKSTRA", i * 2.0, "Path" + i);
        }

        // History size must strictly not exceed 10
        assertEquals(10, history.size());

        // The newest search (Start15) must be first (index 0)
        assertEquals("Start15", history.getHistory().get(0).getStartName());
        // The oldest kept search should be Start6 (index 9)
        assertEquals("Start6", history.getHistory().get(9).getStartName());
    }

    @Test
    public void testSearchHistoryUndo() {
        history.recordSearch("Saddar", "Clifton", "DIJKSTRA", 4.0, "Saddar > Clifton");
        history.recordSearch("Clifton", "DHA", "BFS", 5.0, "Clifton > DHA");

        assertEquals(2, history.size());

        SearchHistory.SearchRecord undone = history.undoLastSearch();
        assertNotNull(undone);
        assertEquals("Clifton", undone.getStartName());
        assertEquals("DHA", undone.getEndName());

        assertEquals(1, history.size());
        assertEquals("Saddar", history.getHistory().get(0).getStartName());

        // Undo remaining search
        SearchHistory.SearchRecord secondUndone = history.undoLastSearch();
        assertEquals("Saddar", secondUndone.getStartName());
        assertEquals(0, history.size());

        // Undo on empty history
        assertNull(history.undoLastSearch());
    }
}
