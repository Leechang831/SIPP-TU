package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

import java.util.Collection;

public interface ConflictSelectionStrategy {

    A_Conflict selectConflict(Collection<? extends A_Conflict> conflicts);

}
