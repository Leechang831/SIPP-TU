package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

import java.util.Collection;
import java.util.Iterator;
import java.util.PriorityQueue;
import java.util.SortedSet;

//按照时间最短的方式选择策略
public class MinTimeConflictSelectionStrategy implements ConflictSelectionStrategy{
    @Override
    public A_Conflict selectConflict(Collection<? extends A_Conflict> conflicts) {
        if(conflicts == null || conflicts.isEmpty()) {return null;}

        //if a sorted Collection, assume it is sorted by time, and select the first
        if(conflicts instanceof SortedSet){
            SortedSet<A_Conflict> sortedConflicts = ((SortedSet<A_Conflict>)conflicts);
            return sortedConflicts.first();
        }
        if(conflicts instanceof PriorityQueue){
            PriorityQueue<A_Conflict> sortedConflicts = ((PriorityQueue<A_Conflict>)conflicts);
            return sortedConflicts.peek();
        }

        Iterator<? extends A_Conflict> iter = conflicts.iterator();
        if(!iter.hasNext()){return null;} //might be empty (no conflicts)
        else{
            // find minimum
            A_Conflict minTimeConflict = iter.next();
            while(iter.hasNext()){
                A_Conflict candidate = iter.next();
                if(minTimeConflict.pair.getLowerBound() > candidate.pair.getLowerBound()) {minTimeConflict = candidate;}
            //     //随机选择冲突范围中的t解决冲突
            //    if(minTimeConflict.time > candidate.time){minTimeConflict = candidate;}
            }
            return minTimeConflict;
        }
    }
}
