import java.util.Collection;

// Source: CS303 Lectures 7, 9 and 14 MyList; collection methods completed.
public interface MyList<E> extends Collection<E> {
    public void add(int index, E e);
    public void clear();
    public E get(int index);
    public int indexOf(Object e);
    public int lastIndexOf(E e);
    public E remove(int index);
    public E set(int index, E e);
    public int size();

    //PRE: none
    //POST: returns whether this list has no elements
    @Override
    public default boolean isEmpty() {
        return size() == 0;
    }

    //PRE: accepts an object to remove
    //POST: removes its first occurrence and returns true, or false if absent
    @Override
    public default boolean remove(Object e) {
        int index = indexOf(e);
        if (index < 0) return false;
        remove(index);
        return true;
    }

    //PRE: accepts an element
    //POST: appends the element and returns true
    @Override
    public default boolean add(E e) {
        add(size(), e);
        return true;
    }

    //PRE: none
    //POST: returns an independent array in list order
    @Override
    public default Object[] toArray() {
        Object[] array = new Object[size()];
        int i = 0;
        for (E element : this) array[i++] = element;
        return array;
    }

    //PRE: array is non-null and its component type accepts the elements
    //POST: returns the elements in an array of the requested type
    @Override
    @SuppressWarnings("unchecked")
    public default <T> T[] toArray(T[] array) {
        T[] result = array.length >= size() ? array
                : (T[]) java.lang.reflect.Array.newInstance(array.getClass().getComponentType(), size());
        int i = 0;
        for (E element : this) result[i++] = (T) element;
        if (result.length > size()) result[size()] = null;
        return result;
    }

    //PRE: c is non-null
    //POST: appends a snapshot of c and returns whether the list changed
    @Override
    @SuppressWarnings("unchecked")
    public default boolean addAll(Collection<? extends E> c) {
        Object[] elements = c.toArray();
        for (Object element : elements) add((E) element);
        return elements.length > 0;
    }

    //PRE: c is non-null
    //POST: returns true if every element in c is in this list
    @Override
    public default boolean containsAll(Collection<?> c) {
        for (Object element : c) if (!contains(element)) return false;
        return true;
    }

    //PRE: c is non-null
    //POST: removes all elements in c and returns whether this list changed
    @Override
    public default boolean removeAll(Collection<?> c) {
        java.util.Objects.requireNonNull(c);
        boolean changed = false;
        for (int i = size() - 1; i >= 0; i--) {
            if (c.contains(get(i))) {
                remove(i);
                changed = true;
            }
        }
        return changed;
    }

    //PRE: c is non-null
    //POST: keeps only elements in c and returns whether this list changed
    @Override
    public default boolean retainAll(Collection<?> c) {
        java.util.Objects.requireNonNull(c);
        boolean changed = false;
        for (int i = size() - 1; i >= 0; i--) {
            if (!c.contains(get(i))) {
                remove(i);
                changed = true;
            }
        }
        return changed;
    }
}
