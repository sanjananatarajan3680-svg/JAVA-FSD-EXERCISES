package com.ridehailing.service;
import com.ridehailing.model.user.Captain;
import java.util.*;
import java.util.stream.Collectors;
public final class RatingService {
    public void rate(Captain captain,int stars) {
        if(captain==null)throw new IllegalArgumentException("Captain required");
        captain.receiveRating(stars);
    }
    public List<Captain> leaderboard(Collection<Captain> captains) {
        return captains.stream().filter(c->c.getRatingCount()>0)
            .sorted(Comparator.comparingDouble(Captain::getAverageRating).reversed()
                .thenComparing(Captain::getName)).collect(Collectors.toUnmodifiableList());
    }
    public List<Captain> flagged(Collection<Captain> captains) {
        return captains.stream().filter(c->c.getRatingCount()>=3&&c.getAverageRating()<3.0)
            .collect(Collectors.toUnmodifiableList());
    }
}
