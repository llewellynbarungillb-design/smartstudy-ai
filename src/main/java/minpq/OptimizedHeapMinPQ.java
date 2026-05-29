package minpq;

import java.util.*;

/**
 * Optimized binary heap implementation of the {@link MinPQ} interface.
 *
 * @param <E> the type of elements in this priority queue.
 * @see MinPQ
 */
public class OptimizedHeapMinPQ<E> implements MinPQ<E> {
    /**
     * {@link List} of {@link PriorityNode} objects representing the heap of element-priority pairs.
     */
    private final List<PriorityNode<E>> elements;
    /**
     * {@link Map} of each element to its associated index in the {@code elements} heap.
     */
    private final Map<E, Integer> elementsToIndex;

    /**
     * Constructs an empty instance.
     */
    public OptimizedHeapMinPQ() {
        elements = new ArrayList<>();
        elementsToIndex = new HashMap<>();
        elements.add(null);
    }

    /**
     * Constructs an instance containing all the given elements and their priority values.
     *
     * @param elementsAndPriorities each element and its corresponding priority.
     */
    public OptimizedHeapMinPQ(Map<E, Double> elementsAndPriorities) {
        elements = new ArrayList<>();
        elementsToIndex = new HashMap<>();
        elements.add(null);
        for (Map.Entry<E, Double> entry : elementsAndPriorities.entrySet()) {
            add(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void add(E element, double priority) {
        if (contains(element)) {
            throw new IllegalArgumentException("Already contains " + element);
        }
        elements.add(new PriorityNode<>(element, priority));
        int index = elements.size() - 1;
        elementsToIndex.put(element, index);
        swim(index);
    }

    @Override
    public boolean contains(E element) {
        return elementsToIndex.containsKey(element);
    }

    @Override
    public double getPriority(E element) {
        if (!contains(element)) {
            throw new NoSuchElementException("PQ does not contain " + element);
        }
        return elements.get(elementsToIndex.get(element)).getPriority();
    }

    @Override
    public E peekMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("PQ is empty");
        }
        return elements.get(1).getElement();
    }

    @Override
    public E removeMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("PQ is empty");
        }
        E min = elements.get(1).getElement();
        swap(1, size());
        elements.remove(size());
        elementsToIndex.remove(min);
        if (!isEmpty()) {
            sink(1);
        }
        return min;
    }

    @Override
    public void changePriority(E element, double priority) {
        if (!contains(element)) {
            throw new NoSuchElementException("PQ does not contain " + element);
        }
        int index = elementsToIndex.get(element);
        elements.get(index).setPriority(priority);
        swim(index);
        sink(elementsToIndex.get(element));
    }

    @Override
    public int size() {
        return elementsToIndex.size();
    }

    @Override
    public String toString() {
        return elements + ", " + elementsToIndex;
    }

    private void swim(int index) {
        while (index > 1) {
            int parent = index / 2;
            if (elements.get(index).getPriority() < elements.get(parent).getPriority()) {
                swap(index, parent);
                index = parent;
            } else {
                break;
            }
        }
    }
    
    private void sink(int index) {
        while (2 * index <= size()) {
            int child = 2 * index;
            if (child < size() && 
                elements.get(child + 1).getPriority() < elements.get(child).getPriority()) {
                child++;
            }
            if (elements.get(index).getPriority() <= elements.get(child).getPriority()) {
                break;
            }
            swap(index, child);
            index = child;
        }
    }
    
    private void swap(int i, int j) {
        PriorityNode<E> temp = elements.get(i);
        elements.set(i, elements.get(j));
        elements.set(j, temp);
        elementsToIndex.put(elements.get(i).getElement(), i);
        elementsToIndex.put(elements.get(j).getElement(), j);
    }
}
