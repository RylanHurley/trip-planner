package com.rylanhurley.tripplanner;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class CostCalculator {

    public static BigDecimal perPerson(List<CostItem> costs, int people) {
        // YOU write this part
        if ( people<=0 ) {
            throw new IllegalArgumentException("people must be at least 1");
        }
        BigDecimal splitTotal = BigDecimal.ZERO;// start at 0
        BigDecimal eachTotal = BigDecimal.ZERO;


        for (CostItem cost : costs) {                // look at each cost, one at a time
            if(cost.getSplitType()==SplitType.SPLIT){
            splitTotal = splitTotal.add(cost.getAmount());           // add this cost's amount to the total
        }
            else if(cost.getSplitType()==SplitType.EACH){
            eachTotal = eachTotal.add(cost.getAmount());}
        }
BigDecimal b=BigDecimal.valueOf(people);

        BigDecimal total=eachTotal.add(splitTotal.divide(b,2, RoundingMode.HALF_UP));
        return total;
    }

    /** One cost item's share for one person. */
    public record Share(String name, BigDecimal amount, SplitType splitType) {}

    /**
     * Each item's share for one person. Shares always add up to perPerson():
     * any rounding cent is put on the last split item.
     */
    public static List<Share> shares(List<CostItem> costs, int people) {
        BigDecimal total = perPerson(costs, people);
        BigDecimal b = BigDecimal.valueOf(people);
        List<Share> out = new java.util.ArrayList<>();
        BigDecimal sum = BigDecimal.ZERO;
        int lastSplit = -1;
        for (CostItem cost : costs) {
            BigDecimal share;
            if (cost.getSplitType() == SplitType.SPLIT) {
                share = cost.getAmount().divide(b, 2, RoundingMode.HALF_UP);
                lastSplit = out.size();
            } else if (cost.getSplitType() == SplitType.EACH) {
                share = cost.getAmount();
            } else {
                continue;
            }
            sum = sum.add(share);
            out.add(new Share(cost.getName(), share, cost.getSplitType()));
        }
        BigDecimal diff = total.subtract(sum);
        if (diff.signum() != 0 && lastSplit >= 0) {
            Share l = out.get(lastSplit);
            out.set(lastSplit, new Share(l.name(), l.amount().add(diff), l.splitType()));
        }
        return out;
    }
}
