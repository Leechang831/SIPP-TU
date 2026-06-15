package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

//import BasicMAPF.Instance.Agent;
//import BasicMAPF.Instance.MAPF_Instance;
//import BasicMAPF.Instance.Maps.I_Location;
//import BasicMAPF.Solvers.AStar.RunParameters_AStar;
//import BasicMAPF.Solvers.AStar.SpaceTimeAstar;
//import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.Constraint;
//import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.ConstraintSet;
//import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.RangeConstraint;
//import BasicMAPF.Solvers.Move;
//import BasicMAPF.Solvers.NoStateTimeSearches;
//import BasicMAPF.Solvers.SingleAgentPlan;
//import BasicMAPF.Solvers.Solution;
//import Environment.Metrics.InstanceReport;
//
//import java.util.HashSet;
//
//public class CorridorConflict extends A_Conflict{
//
//    private static final SpaceTimeAstar aStar = new SpaceTimeAstar();
//
//    private final I_Location end;
//
//    private final ConstraintSet constraints;
//
//    private MAPF_Instance instance;
//
//    private final HashSet<I_Location> corridorVertices;
//
//    private final int agent1MinTimeToEnd;
//
//    private final int agent2MinTimeToBeginning;
//
//    //由于找到预防约束是昂贵的，一旦找到它们，就应该保留下来以备将来使用。
//
//    private Constraint[] preventingConstraints = null;
//
//    public CorridorConflict(Agent agent1, Agent agent2, int time, I_Location begin, I_Location end,
//                            HashSet<I_Location> corridorVertices, ConstraintSet constraints, MAPF_Instance instance,
//                            SingleAgentPlan agent1CurrentPlan, SingleAgentPlan agent2CurrentPlan) {
//        super(agent1, agent2, begin, time);
//        this.end = end;
//        this.constraints = constraints;
//        this.instance = instance;
//        this.corridorVertices = corridorVertices;
//        corridorVertices.remove(begin);
//        corridorVertices.remove(end);
//        this.agent1MinTimeToEnd = getTimeOfMoveTo(end, agent1CurrentPlan);
//        this.agent2MinTimeToBeginning = getTimeOfMoveTo(begin, agent2CurrentPlan);
//    }
//
//    private int getTimeOfMoveTo(I_Location fartherSide, SingleAgentPlan plan){
//        for(Move move : plan){
//            //必须比较坐标，因为这些位置可能来自地图的不同副本，因此不会相等
//            if(move.curLocation.getCoordinate().equals(fartherSide.getCoordinate())){
//                return move.timeNow;
//            }
//        }
//        return Integer.MAX_VALUE;
//    }
//
//    @Override
//    public Constraint[] getPreventingConstraints() {
//        if(this.preventingConstraints != null){
//            return this.preventingConstraints;
//        }
//
//        //创建不包含道路的实例（起点和终点将保留）
//        MAPF_Instance trimmedInstance = instance.getSubproblemWithout(corridorVertices);
//        int corridorLength = this.corridorVertices.size() + 1;
//
//        int agent1MinTimeToEndBypass = getMinTimeToCorridorFartherSideBypass(agent1, end, trimmedInstance);
//        int agent2MinTimeToBeginningBypass = getMinTimeToCorridorFartherSideBypass(agent2, location, trimmedInstance);
//
//        // derive constraints
//        // see the cited article, under "Resolving Corridor Conflicts"
//        return new Constraint[]{
//                new RangeConstraint(agent1, 0, Math.min(getBypassCase(agent1MinTimeToEndBypass), agent2MinTimeToBeginning + corridorLength), end),
//                new RangeConstraint(agent2, 0, Math.min(getBypassCase(agent2MinTimeToBeginningBypass), agent1MinTimeToEnd + corridorLength), this.location)
//        };
//    }
//
//    protected int getBypassCase(int agentMinTimeWithBypass) {
//        return agentMinTimeWithBypass == Integer.MAX_VALUE ? Integer.MAX_VALUE : agentMinTimeWithBypass - 1;
//    }
//
//    private int getMinTimeToCorridorFartherSideBypass(Agent agent, I_Location fartherSide, MAPF_Instance trimmedInstance) {
//        // must make sure that it is reachable first. if unreachable, state-time A Star will not halt.
//        if(!reachableFrom(fartherSide, trimmedInstance.map.getMapLocation(agent.source))){
//            return Integer.MAX_VALUE;
//        }
//        else{
//            // get time to farther side with bypass with state-time A Star
//            RunParameters_AStar runParameters = new RunParameters_AStar(constraints, new InstanceReport(),null, null);
//            runParameters.targetCoor = fartherSide.getCoordinate();
//            Solution solution = aStar.solve(trimmedInstance.getSubproblemFor(agent), runParameters, aStar.chooseHeuristic);
//            return getTimeOfMoveTo(fartherSide, solution.getPlanFor(agent));
//        }
//    }
//
//    private boolean reachableFrom(I_Location fartherSide, I_Location source) {
//        return NoStateTimeSearches.PHSReachableFrom(fartherSide, source);
//    }
//
//    @Override
//    public boolean equals(Object o) {
//        if (this == o) return true;
//        if (!(o instanceof CorridorConflict)) return false;
//        if (!super.equals(o)) return false;
//
//        CorridorConflict that = (CorridorConflict) o;
//
//        if (agent1MinTimeToEnd != that.agent1MinTimeToEnd) return false;
//        if (agent2MinTimeToBeginning != that.agent2MinTimeToBeginning) return false;
//        return end != null ? end.equals(that.end) : that.end == null;
//
//    }
//
//    @Override
//    public int hashCode() {
//        int result = super.hashCode();
//        result = 31 * result + (end != null ? end.hashCode() : 0);
//        result = 31 * result + agent1MinTimeToEnd;
//        result = 31 * result + agent2MinTimeToBeginning;
//        return result;
//    }
//}
