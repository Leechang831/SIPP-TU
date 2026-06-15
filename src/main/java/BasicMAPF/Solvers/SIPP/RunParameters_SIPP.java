package BasicMAPF.Solvers.SIPP;

import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.AStar.RunParameters_AStar;
import BasicMAPF.Solvers.RunParameters;

import java.util.List;
import java.util.Map;

public class RunParameters_SIPP extends RunParameters_AStar {

    public Map<I_Location, List<SIPP.Interval>> safeIntervalsByLocation;

    public RunParameters_SIPP(RunParameters parameters) {
        super(parameters);
    }
}
