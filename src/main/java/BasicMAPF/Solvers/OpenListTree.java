package BasicMAPF.Solvers;

import java.util.*;

/**
 * 实现{@link I_OpenList}以支持类似优先级队列的操作
 */
public class OpenListTree<E> implements I_OpenList<E>{

    private TreeSet<E> queue;
    private Map<E, E> map;

    public OpenListTree(){
        this.queue = new TreeSet<>();
        this.map = new HashMap<>();
    }

    public OpenListTree(Comparator<? super E> comparator) {
        this.queue = new TreeSet<>(comparator);
        this.map = new HashMap<>();
    }

    /*  = interface implementation =  */

    @Override
    public E get(E e) {
        return this.map.get(e);
    }

    private E replace(E e1, E e2){
        boolean removed = this.remove(e1);
        this.add(e2);
        return removed ? e1 : null;
    }

    @Override
    public E keepOne(E e1, E e2, Comparator<E> criteria) {
        int compared = criteria.compare(e1, e2);
        //如果两者相等
        if(compared == 0){
            boolean containsE1 = this.map.containsKey(e1);
            boolean containsE2 = this.map.containsKey(e2);
            if(containsE1 && !containsE2){
                return e2;
            }
            else if (containsE2 && !containsE1) {
                return e1;
            }
            else if (!containsE1){ //and !containsE2
                this.add(e1);
                return e2;
            }
        }
        //如果他们不相等或者都存在
        E keepElem = compared <= 0 ? e1 : e2;
        E discardElem = keepElem == e1 ? e2 : e1;
        return this.replace(discardElem, keepElem);
    }

    @Override
    public int size() {
        return this.queue.size();
    }

    @Override
    public boolean isEmpty() {
        return this.queue.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return this.map.containsKey(o);
    }

    /**
     * 不支持remove()
     */
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            Iterator<E> queueIter = queue.iterator();

            @Override
            public boolean hasNext() {
                return queueIter.hasNext();
            }

            @Override
            public E next() {
                return queueIter.next();
            }

        };
    }

    @Override
    public Object[] toArray() {
        return queue.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return queue.toArray(a);
    }

    @Override
    public boolean add(E e) {
        E removed = map.put(e, e);
        if(removed != null && !removed.equals(e)){ //已替换现有的相等元素
            queue.remove(removed);
        }
        return queue.add(e);
    }

    @Override
    public boolean remove(Object o) {
        //did the element even exist
        boolean existed = map.remove(o) != null;
        //if it didn't exist, there is no need for a somewhat expensive remove operation on #queue
        if(existed) {queue.remove(o);}
        return existed;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return queue.containsAll(c);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        for(E e : c){
            map.put(e, e);
        }
        return queue.addAll(c);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean result = false;
        for(Object o : c){
            result |= this.remove(o);
        }
        return result;
    }

    /**
     * 支持但避免使用
     */
    @Override
    public boolean retainAll(Collection<?> c) {
        if(c == null){return false;}
        Map<E, E> newMap = new HashMap<>();
        for(Object o : c){
            E e = ((E)o);
            if(this.map.containsKey(e)) {newMap.put(e, e);}
        }
        this.map = newMap;
        return queue.retainAll(c);
    }

    @Override
    public void clear() {
        this.queue.clear();
        this.map.clear();
    }

    @Override
    public boolean offer(E e) {
        return this.add(e);
    }

    /**
     * 这是一个出列方法
     * 返回由自然排序确定的“最小”元素
     */
    @Override
    public E remove() {
        E e = queue.pollFirst();
        map.remove(e);
        return e;
    }

    @Override
    public E poll() {
        E e = queue.pollFirst();
        map.remove(e);
        return e;
    }

    @Override
    public E element() {
        return queue.first();
    }

    @Override
    public E peek() {
        return queue.first();
    }
}
