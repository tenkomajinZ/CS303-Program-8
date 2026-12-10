public class MyLinkedList<E> implements MyList<E> {
  private Node<E> head, tail;
  private int size = 0; // Number of elements in the list
  
  //PRE: none
  //POST: creates an empty linked list
  public MyLinkedList() {
  }

  //PRE: objects is a non-null array
  //POST: creates a list containing the objects in array order
  @SuppressWarnings("this-escape")
  public MyLinkedList(E[] objects) {
    for (int i = 0; i < objects.length; i++)
      add(objects[i]); 
  }

  //Retrieve the element at the head
  //PRE: none
  //POST:verify the list is not empty
  //     return the head element 
  public E getFirst() {
    if (size == 0) {
      return null;
    }
    else {
      return head.element;
    }
  }

  //Retrieve the element at the head
  //PRE: none
  //POST:verify the list is not empty
  //     return the tail element 
  public E getLast() {
    if (size == 0) {
      return null;
    }
    else {
      return tail.element;
    }
  }

  //Add the element to the head of the list
  //PRE: accepts the element to add
  //POST:creates the new node
  //     adds the element as the new 'head' element
  //     adjusts tail if the list was empty
  //     increases the size of the list
  public void addFirst(E e) {
    Node<E> newNode = new Node<>(e);  // Create a new node
    newNode.next = head;              // link the new node with the head
    head = newNode;                   // head points to the new node
    size++;                           // Increase list size

    if (tail == null)                 // the new node is the only node in list
      tail = head;
  }

  //Add an element to the end of the list
  //PRE: accepts the element to add
  //POST:creates the new node
  //     adds the element as the tail element
  //     adjusts head if the list was empty 
  //     increases the size of the list

  public void addLast(E e) {
    Node<E> newNode = new Node<>(e);  // Create a new for element e

    if (tail == null) {
      head = tail = newNode;          // The new node is the only node in list
    }
    else {
      tail.next = newNode;            // Link the new with the last node
      tail = newNode;                 // tail now points to the last node
    }

    size++;                           // Increase size
  }

  @Override 
  //TASK 1: ADD METHOD
  //Add a new element at the specified index in this list
  //PRE: accepts the element to add & index from 0 through size
  //POST:if index is 0 - addfirst
  //     if index equals size - addlast; reject an invalid index
  //     create node, get to index position
  //     adjust pointers, increase size

  public void add(int index, E e) {
    if (index < 0 || index > size)
      throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
    if (index == 0) {
      addFirst(e);
    }
    else if (index >= size) {
      addLast(e);
    }
    else {
      Node<E> current = head;
      for (int i = 1; i < index; i++) {
        current = current.next;
      }
      Node<E> temp = current.next;
      current.next = new Node<>(e);
      (current.next).next = temp;
      size++;
    }
  }


  //TASK 2: ADD BEFORE
  //PRE:  Accepts 2 values: the Prior value & the value to add 
  //POST: New node is added prior to the location of insertion

  public void addBefore(E prior, E data) {

    Node<E> newNode = new Node<>(data); 

    //if list is empty, add node 
    if (head == null){
      head = tail = newNode;
      size++;
      return;
    }
 
    //add node prior to head
    if (java.util.Objects.equals(head.element, prior)){
      newNode.next = head;
      head = newNode;
      size++;
      return;
    }
    else {
      Node<E> current = head;
      while (current != null && current.next != null 
        && !java.util.Objects.equals(current.next.element, prior))
          current = current.next;
      if (current.next != null && 
          java.util.Objects.equals(current.next.element, prior)){
        newNode.next = current.next;
        current.next = newNode;
        size++;
      }
      else
        addLast(data);
    }
  }

  // Remove the head node and return the object
  //PRE:  None 
  //POST: Check if list is empty (return null if so)
  //      save head element, remove head value & adjust pointers
  //      return saved element 

  public E removeFirst() {
    if (size == 0) {
      return null;
    }
    else if (size == 1) {
      E temp = head.element;
      head = tail = null;
      size = 0;
      return temp;
    }
    else {
      E temp = head.element;
      head = head.next;
      size--;

      return temp;
    }
  }

  //PRE: none
  //POST: removes and returns the tail element, or null if empty
  public E removeLast() {
    if (size == 0) 
      return null;

    else if (size == 1) {
      E temp = head.element;
      head = tail = null;
      size = 0;
      return temp;
    }
    else {
      Node<E> current = head;

      for (int i = 0; i < size - 2; i++) {
        current = current.next;
      }

      E temp = tail.element;
      tail = current;
      tail.next = null;
      size--;
      return temp;
    }
  }

  //TASK 3: DELETE BEFORE
  //PRE:   Function accepts the element value immediately AFTER node to be deleted
  //POST:  The node prior to the value given is deleted 

  public E deleteBefore(E prior) {

    if (!contains(prior)){
      System.out.println("\nUnable to find item: " + prior);
      return null;
    }

    if (size == 0 || size == 1){
      System.out.println("\nUnable to delete from an empty list or one with 1 item: " + prior);
      return null;
    }

    if (java.util.Objects.equals(head.element, prior)){
      System.out.println("\nUnable to delete an item before head: " + prior);
      return null;
    }

    if (head.next != null && java.util.Objects.equals(head.next.element, prior)){
      E temp = head.element;
      head = head.next;
      if (head == null)
        tail = null;
      size --;
      return temp;
    }

    Node<E> current = head;
    while (current != null && 
           current.next != null &&
           current.next.next != null){
          if (java.util.Objects.equals(current.next.next.element, prior)){
            E temp = current.next.element;
            current.next = current.next.next;
            size --;
            return temp;
          }
          current = current.next;
    }

    return null;
  }

 
  @Override  
  //Remove the element at the specified position in this list
  //PRE: accepts the index value
  //POST:verifies the value (return null if so)
  //     use remove first & last if applicable
  //     else find index position & adjust pointers  
  //     decrement size
  //     return value
  public E remove(int index) {   
    if (index < 0 || index >= size) {
      return null;
    }
    else if (index == 0) {
      return removeFirst();
    }
    else if (index == size - 1) {
      return removeLast();
    }
    else {
      Node<E> previous = head;

      for (int i = 1; i < index; i++) {
        previous = previous.next;
      }

      Node<E> current = previous.next;
      previous.next = current.next;
      size--;
      return current.element;
    }
  }

  @Override 
  //Create a string that holds values in the array
  //PRE: none
  //POST:creates a string with array values & returns string
  public String toString() {
    if (size == 0) return "[]";
    StringBuilder result = new StringBuilder("[");

    Node<E> current = head;
    for (int i = 0; i < size; i++) {
      result.append(current.element);
      current = current.next;
      if (current != null) {
        result.append(", "); // Separate two elements with a comma
      }
      else {
        result.append("]"); // Insert the closing ] in the string
      }
    }
    return result.toString();
  }

  @Override 
  //Clear the list
  //PRE: none
  //POST:set head & tail to null & size to 0
  public void clear() {
    size = 0;
    head = tail = null;
  }

  @Override 
  //Return true if this list contains the element 
  //PRE: accepts the object
  //POST:checks data elements if found, returns true
  //     else returns false
  public boolean contains(Object e) {
    Node<E> current = head;

    for (int i = 0; i < size; i++) {
      if (java.util.Objects.equals(current.element, e))
          return true;
      current = current.next;
    }

    return false;
  }

  @Override 
  //Retrieve the element at the index position
  //PRE: accepts the index
  //POST:verify the index & return null if invalid
  //     return the element 
  public E get(int index) {
    if (size == 0 || index < 0 || index >= size) {
      return null;
    }
    Node<E> current = head;
    for (int i = 0; i < index; i++) 
        current = current.next;
    return current.element;
  }

  @Override 
  //Return the index of the first matching object or -1 if not found
  //PRE: accepts an object
  //POST:returns the index if found or -1 if not 

  public int indexOf(Object e) {
    int position = 0;
    Node<E> current = head;

    while (current != null) {
        if (java.util.Objects.equals(current.element, e))
            return position;
        current = current.next;
        position++;
    }

    return -1;
  }

  @Override 
  //Returns the last index of the matching object or -1 if not found
  //PRE: accepts an object
  //POST:returns the last index if found or -1 if not 
  public int lastIndexOf(E e) {
    int position = 0, holdPosition = -1;
    Node<E> current = head;

    while (current != null) {
        if (java.util.Objects.equals(current.element, e))
            holdPosition = position;
        current = current.next;
        position++;
    }
    return holdPosition;
  }

  @Override 
  //Replace the element at the specified position with new element
  //PRE: accepts the index value & new element
  //POST:returns null if the index is invalid
  //     saves old value at the index
  //     sets index value to new element  
  //     returns element

  public E set(int index, E e) {
    if (size == 0 || index < 0 || index >= size) {
      return null;
    }
    Node<E> current = head;
    for (int i = 0; i < index; i++) 
        current = current.next;

    //replace current position with new data
    E currentValue = current.element;
    current.element = e;
    return currentValue;
  }

  @Override 
  //Override iterator() defined in Iterable 
  //PRE: none
  //POST: returns a new linked list iterator
  public java.util.Iterator<E> iterator() {
    return new LinkedListIterator();
  }
  
  //PRE: none
  //POST: returns the number of elements in this list
  @Override
  public int size() {
    return size;
  }


  private class LinkedListIterator 
      implements java.util.Iterator<E> {
    private Node<E> current = head; // Current index 
    private int nextIndex = 0;
    private boolean canRemove = false;
    
    @Override
    //PRE: none
    //POST: returns whether another element is available
    public boolean hasNext() {
      return (current != null);
    }

    @Override
    //PRE: another element is available
    //POST: returns that element and advances, or throws if exhausted
    public E next() {
      if (current == null) throw new java.util.NoSuchElementException();
      E e = current.element;
      current = current.next;
      nextIndex++;
      canRemove = true;
      return e;
    }

    @Override
    //PRE: next() was called without a following remove()
    //POST: removes the last returned element; rejects repeated removes
    public void remove() {
      if (!canRemove) throw new IllegalStateException("Call next before remove.");
      MyLinkedList.this.remove(--nextIndex);
      canRemove = false;
    }
  }
  
  private static class Node<E> {
    E element;
    Node<E> next;

    //PRE: accepts the node's element
    //POST: stores the element with no next node
    public Node(E element) {
      this.element = element;
    }
  }
  

}

