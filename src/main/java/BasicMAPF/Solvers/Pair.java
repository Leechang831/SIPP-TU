package BasicMAPF.Solvers;

import BasicMAPF.Solvers.SIPP.SIPP;

import java.util.Objects;

public class Pair {

    private int lowerBound;

    private int upperBound;


    public Pair(int lowerBound, int upperBound) {
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
    }



    public int getLowerBound(){
        return lowerBound;
    }

    public int getUpperBound() {
        return upperBound;
    }




    public SIPP.Interval toInterval(){
        return new SIPP.Interval(lowerBound, upperBound);
    }


    public void setLowerBound(int lowerBound){
        this.lowerBound = lowerBound;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Pair pair)) return false;
        return lowerBound == pair.lowerBound && upperBound == pair.upperBound;
    }


    @Override
    public int hashCode() {
        int result = lowerBound;
        result = 31 * result + upperBound;
        return result;
    }

}
