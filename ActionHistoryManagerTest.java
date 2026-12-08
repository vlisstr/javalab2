package ua.kpi.comsys.collections;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActionHistoryManagerTest {

    @Nested
    @DisplayName("Конструктор")
    class Constructor {

        @ParameterizedTest
        @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
        void nonPositiveCapacityThrows(int capacity) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> new ActionHistoryManager(capacity));
            assertEquals("maxCapacity must be greater than 0", ex.getMessage());
        }

        @Test
        void newManagerIsEmpty() {
            ActionHistoryManager m = new ActionHistoryManager(3);
            assertEquals(0, m.getHistorySize());
            assertEquals(List.of(), m.getHistory());
            assertNull(m.peekRecentAction());
            assertNull(m.undo());
        }
    }

    @Nested
    @DisplayName("performAction()")
    class PerformAction {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n"})
        void invalidActionThrows(String action) {
            ActionHistoryManager m = new ActionHistoryManager(3);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> m.performAction(action));
            assertEquals("Action cannot be null or blank", ex.getMessage());
            assertEquals(0, m.getHistorySize());
        }

        @Test
        void newestActionGoesOnTop() {
            ActionHistoryManager m = new ActionHistoryManager(5);
            m.performAction("open");
            m.performAction("edit");
            m.performAction("save");
            assertEquals(List.of("save", "edit", "open"), m.getHistory());
            assertEquals("save", m.peekRecentAction());
            assertEquals(3, m.getHistorySize());
        }

        @Test
        void oldestActionEvictedWhenCapacityExceeded() {
            ActionHistoryManager m = new ActionHistoryManager(3);
            m.performAction("a1");
            m.performAction("a2");
            m.performAction("a3");
            m.performAction("a4");
            assertEquals(List.of("a4", "a3", "a2"), m.getHistory());
            assertEquals(3, m.getHistorySize());
            m.performAction("a5");
            assertEquals(List.of("a5", "a4", "a3"), m.getHistory());
        }

        @Test
        void capacityOfOneKeepsOnlyLatest() {
            ActionHistoryManager m = new ActionHistoryManager(1);
            m.performAction("first");
            m.performAction("second");
            assertEquals(List.of("second"), m.getHistory());
        }

        @Test
        void duplicatesAreAllowed() {
            ActionHistoryManager m = new ActionHistoryManager(3);
            m.performAction("x");
            m.performAction("x");
            assertEquals(List.of("x", "x"), m.getHistory());
        }
    }

    @Nested
    @DisplayName("undo() / peekRecentAction()")
    class UndoAndPeek {

        @Test
        void undoIsLifo() {
            ActionHistoryManager m = new ActionHistoryManager(5);
            m.performAction("a");
            m.performAction("b");
            m.performAction("c");
            assertEquals("c", m.undo());
            assertEquals("b", m.undo());
            assertEquals(1, m.getHistorySize());
            assertEquals("a", m.undo());
            assertNull(m.undo());
            assertEquals(0, m.getHistorySize());
        }

        @Test
        void peekDoesNotRemove() {
            ActionHistoryManager m = new ActionHistoryManager(5);
            m.performAction("a");
            assertEquals("a", m.peekRecentAction());
            assertEquals("a", m.peekRecentAction());
            assertEquals(1, m.getHistorySize());
        }

        @Test
        void undoAfterEvictionReturnsKeptActionsOnly() {
            ActionHistoryManager m = new ActionHistoryManager(2);
            m.performAction("a");
            m.performAction("b");
            m.performAction("c");
            assertEquals("c", m.undo());
            assertEquals("b", m.undo());
            assertNull(m.undo());
        }
    }

    @Nested
    @DisplayName("getHistory() / clear()")
    class HistoryAndClear {

        @Test
        void returnedListIsDefensiveCopy() {
            ActionHistoryManager m = new ActionHistoryManager(5);
            m.performAction("a");
            m.performAction("b");
            List<String> snapshot = m.getHistory();
            snapshot.clear();
            snapshot.add("hacked");
            assertEquals(List.of("b", "a"), m.getHistory());
            assertEquals(2, m.getHistorySize());
        }

        @Test
        void emptyHistoryGivesEmptyList() {
            assertTrue(new ActionHistoryManager(2).getHistory().isEmpty());
        }

        @Test
        void clearRemovesEverything() {
            ActionHistoryManager m = new ActionHistoryManager(3);
            m.performAction("a");
            m.performAction("b");
            m.clear();
            assertEquals(0, m.getHistorySize());
            assertEquals(List.of(), m.getHistory());
            assertNull(m.peekRecentAction());
            assertNull(m.undo());
        }

        @Test
        void managerUsableAfterClear() {
            ActionHistoryManager m = new ActionHistoryManager(2);
            m.performAction("a");
            m.clear();
            m.performAction("b");
            assertEquals(List.of("b"), m.getHistory());
        }
    }
}
