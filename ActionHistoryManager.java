package ua.kpi.comsys.collections;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Історія дій з обмеженою ємністю.
 *
 * <p>Голова черги — найновіша дія, хвіст — найстаріша.
 */
public class ActionHistoryManager {

    private final int maxCapacity;
    private final Deque<String> history = new ArrayDeque<>();

    public ActionHistoryManager(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("maxCapacity must be greater than 0");
        }
        this.maxCapacity = maxCapacity;
    }

    public void performAction(String action) {
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("Action cannot be null or blank");
        }
        history.addFirst(action);
        if (history.size() > maxCapacity) {
            history.removeLast();
        }
    }

    /** Видаляє та повертає найновішу дію або {@code null}, якщо історія порожня. */
    public String undo() {
        return history.pollFirst();
    }

    /** Повертає найновішу дію без видалення або {@code null}, якщо історія порожня. */
    public String peekRecentAction() {
        return history.peekFirst();
    }

    /** Копія історії: індекс 0 — найновіша дія. */
    public List<String> getHistory() {
        return new ArrayList<>(history);
    }

    public int getHistorySize() {
        return history.size();
    }

    public void clear() {
        history.clear();
    }
}
