package vn.rikkei.jobmatch.job;

import java.util.List;

public record JobStatsResponse(List<LevelStat> byLevel) {

    public record LevelStat(String level, long openJobs, long applications) {
    }
}
