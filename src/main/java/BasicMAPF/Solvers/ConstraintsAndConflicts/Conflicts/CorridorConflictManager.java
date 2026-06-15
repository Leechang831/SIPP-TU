//package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;
//
//import BasicMAPF.Instance.Agent;
//import BasicMAPF.Instance.MAPF_Instance;
//import BasicMAPF.Instance.Maps.I_Location;
//import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.Constraint;
//import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.ConstraintSet;
//import BasicMAPF.Solvers.Move;
//
//import java.util.HashSet;
//import java.util.Objects;
//import java.util.Set;
//
///**
// * Implements Corridor conflicts from:
// * Li, Jiaoyang, et al. "New techniques for pairwise symmetry breaking in multi-agent path finding."
// * Proceedings of the International Conference on Automated Planning and Scheduling. Vol. 30. 2020.
// */
//public class CorridorConflictManager extends ConflictManager{
//
//    private final ConstraintSet constraints;
//    private final MAPF_Instance instance;
//    private final Set<CorridorConflict> corridorConflicts = new HashSet<>();
//
//
//    public CorridorConflictManager(ConflictSelectionStrategy conflictSelectionStrategy, ConstraintSet constraints, MAPF_Instance instance) {
//        super(conflictSelectionStrategy);
//        this.constraints = constraints;
//        this.instance = instance;
//    }
//
//    public CorridorConflictManager(ConstraintSet constraints, MAPF_Instance instance) {
//        this.constraints = constraints;
//        this.instance = instance;
//    }
//
//    public CorridorConflictManager(ConflictManager other, ConstraintSet constraints, MAPF_Instance instance) {
//        super(other);
//        this.constraints = constraints;
//        this.instance = instance;
//    }
//
//    @Override
//    protected boolean addConflict(A_Conflict conflict) {
//        boolean changed = super.addConflict(conflict);
//        if(conflict instanceof CorridorConflict){
//            return this.corridorConflicts.add((CorridorConflict) conflict);
//        }
//
//        CorridorConflict corridorConflict = getCorridorConflict(conflict);
//        if(corridorConflict != null){
//            changed |= corridorConflicts.add(corridorConflict);
//        }
//
//        //返回一个bool，指示冲突集是否已更改
//        return changed;
//    }
//
//    private CorridorConflict getCorridorConflict(A_Conflict conflict){
//        //agent必须来自相反方向
//        //如果他们来自相同方向或者其中一个已经到达了目标点，返回null
//        Move agent1Move = super.agentPlans.get(conflict.agent1).moveAt(conflict.time);
//        Move agent2Move = super.agentPlans.get(conflict.agent2).moveAt(conflict.time);
//        if((agent1Move == null || agent2Move == null) ||
//                (Objects.equals(agent1Move.preLocation, agent2Move.preLocation)
//                && agent1Move.curLocation.equals(agent2Move.curLocation))){
//            return null;
//        }
//
//        I_Location conflictLocation = null;
//        if(isDegree2(conflict.location)){
//            conflictLocation = conflict.location;
//        }
//        else if(conflict instanceof EdgeConflict && isDegree2(((EdgeConflict) conflict).agent2_destination)){
//            conflictLocation = ((EdgeConflict)conflict).agent2_destination;
//        }
//        else{
//            return null;
//        }
//        //我们需要收集道路的顶点以将其从地图中删除，并在稍后进行旁路检查（在道路冲突中）
//        HashSet<I_Location> corridorVertices = new HashSet<>();
//        corridorVertices.add(conflictLocation);
//
//        //到走廊的两端去。如果顶点的阶数为2，则它们属于道路。
//        I_Location dir1anchor= super.agentPlans.get(conflict.agent1).moveAt(conflict.time).curLocation;
//        I_Location dir1neighbor = super.agentPlans.get(conflict.agent1).moveAt(conflict.time).preLocation;
//        I_Location beginning = exploreCorridorOneDirection(corridorVertices, dir1anchor, dir1neighbor, conflict.agent1, conflict.agent2);
//
//        I_Location dir2anchor = super.agentPlans.get(conflict.agent2).moveAt(conflict.time).curLocation;
//        I_Location dir2neighbor = super.agentPlans.get(conflict.agent2).moveAt(conflict.time).preLocation;
//        I_Location end = exploreCorridorOneDirection(corridorVertices, dir2anchor, dir2neighbor, conflict.agent1, conflict.agent2);
//
//        if(equalsSourceOrTarget(dir1anchor, conflict.agent1) || equalsSourceOrTarget(dir2anchor, conflict.agent2)){
//            //agent可能已经离开其起点，然后返回，在这种情况下，它们可能会在起点上发生冲突，因此不能将其视为走廊冲突
//            return null;
//        }
//        if (corridorVertices.size() == 2){
//            return null;
//        }
//        return new CorridorConflict(conflict.agent1, conflict.agent2, conflict.time, beginning, end, corridorVertices,
//                constraints, instance, this.agentPlans.get(conflict.agent1), this.agentPlans.get(conflict.agent2));
//    }
//
//    private I_Location exploreCorridorOneDirection(HashSet<I_Location> corridorVertices, I_Location anchor, I_Location someDirNeighbor,
//                                                   Agent agent1, Agent agent2) {
//        // 运行，直到我们找到一个不是度的顶点，或者其中一个agent的起点或目标
//        while(isDegree2(someDirNeighbor) && ! equalsSourceOrTarget(someDirNeighbor, agent1)
//                && ! equalsSourceOrTarget(someDirNeighbor, agent2)){
//            // 可能会添加一个现有的顶点，因为这是一个集合。
//            corridorVertices.add(someDirNeighbor);
//            I_Location newNeighbour = someDirNeighbor.outgoingEdges().get(0).equals(anchor) ? someDirNeighbor.outgoingEdges().get(1)
//                    : someDirNeighbor.outgoingEdges().get(0);
//            anchor = someDirNeighbor;
//            someDirNeighbor = newNeighbour;
//        }
//        corridorVertices.add(someDirNeighbor);
//        return someDirNeighbor;
//    }
//
//    private boolean equalsSourceOrTarget(I_Location location, Agent agent){
//        return location.getCoordinate().equals(agent.source) || location.getCoordinate().equals(agent.target);
//    }
//
//    /**
//     * 只有两个出口说明是corridor
//     * @param location
//     * @return
//     */
//    private boolean isDegree2(I_Location location){
//        return location.outgoingEdges().size() == 2;
//    }
//
//    @Override
//    public A_Conflict selectConflict() {
//        // 首选道路冲突（如果存在）
//        while(!this.corridorConflicts.isEmpty()){
//            CorridorConflict corridorConflict = (CorridorConflict) super.conflictSelectionStrategy.selectConflict(this.corridorConflicts);
//            //检查两个代理的当前路径是否违反了从冲突派生的范围约束
//            //这保证了两个子CT节点中的路径将不同于当前CT节点的路径
//            Constraint[] preventingConstraints = corridorConflict.getPreventingConstraints();
//            if(preventingConstraints[0].rejects(super.agentPlans.get(corridorConflict.agent1))
//                    && preventingConstraints[1].rejects(super.agentPlans.get(corridorConflict.agent2))){
//                return corridorConflict;
//            }
//            // 没用了就移除
//            this.corridorConflicts.remove(corridorConflict);
//        }
//        return super.selectConflict();
//    }
//
//}
