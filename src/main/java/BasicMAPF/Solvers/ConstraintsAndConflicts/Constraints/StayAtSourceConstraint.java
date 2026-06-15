package BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.Enum_ConflictsType;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;

/**
 * 区间版起点约束：占用整个 Pair 时间段，但允许同源且也在原地等待的 agent 共存（sharedSources=true 时生效）。
 */
public class StayAtSourceConstraint extends RangeConstraint {

    public StayAtSourceConstraint(Agent agent, Pair pair, I_Location location) {
        super(agent, pair.getLowerBound(), pair, location, Enum_ConflictsType.STANDARD);
    }

    public StayAtSourceConstraint(Pair pair, I_Location location) {
        this(null, pair, location);
    }

    @Override
    public boolean accepts(Move move) {
        return acceptsWithSharedStarts(move);
    }

    @Override
    public boolean rejects(Move move) {
        return rejectsWithSharedStarts(move);
    }

    public boolean acceptsWithSharedStarts(Move move) {
        boolean sameSourceAgents = super.location.getCoordinate().equals(move.agent.source);
        boolean otherIsAlsoStayingAtSource = move.isStayAtSource;
        return super.accepts(move) || (sameSourceAgents && otherIsAlsoStayingAtSource);
    }

    public boolean rejectsWithSharedStarts(Move move) {
        return !acceptsWithSharedStarts(move);
    }
}
