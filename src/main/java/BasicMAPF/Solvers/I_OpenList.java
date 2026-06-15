package BasicMAPF.Solvers;

import java.util.Comparator;
import java.util.Queue;

/**
 * 旨在管理算法的open表
 */
public interface I_OpenList<E> extends Queue<E> {

    /**
     *
     * @param e 要搜索和检索的元素
     * @return open表中包含的元素，该元素等于给定的元素。如果不存在这样的元素，返回Null
     */
    E get(E e);

    /**
     * 保留由给定{@link Comparator}确定的“较小”元素。意思是，如果
     * criteria.compare（e1，e2）<=0，则保留e1，否则保留e2。
     * @param e1 一个元素
     * @param e2 一个元素
     * @param criteria 保留哪个元素的条件
     * @return
     */
    E keepOne(E e1, E e2, Comparator<E> criteria);
}
