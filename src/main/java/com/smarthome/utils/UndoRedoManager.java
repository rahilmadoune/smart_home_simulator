package com.smarthome.utils;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Manages undo/redo using Command pattern.
 */
public class UndoRedoManager {

    @FunctionalInterface
    public interface Action {
        void execute();
    }

    private final Deque<Runnable[]> undoStack = new ArrayDeque<>();
    private final Deque<Runnable[]> redoStack = new ArrayDeque<>();
    private static final int MAX_HISTORY = 50;

    /**
     * Record an undoable action.
     * @param doAction   - what to redo
     * @param undoAction - what to undo
     */
    public void record(Runnable doAction, Runnable undoAction) {
        undoStack.push(new Runnable[]{ doAction, undoAction });
        redoStack.clear();
        if (undoStack.size() > MAX_HISTORY) {
            // Remove oldest
            ArrayDeque<Runnable[]> temp = new ArrayDeque<>(undoStack);
            temp.removeLast();
            undoStack.clear();
            undoStack.addAll(temp);
        }
    }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }

    public void undo() {
        if (!undoStack.isEmpty()) {
            Runnable[] actions = undoStack.pop();
            actions[1].run(); // run undo
            redoStack.push(actions);
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            Runnable[] actions = redoStack.pop();
            actions[0].run(); // run redo
            undoStack.push(actions);
        }
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
