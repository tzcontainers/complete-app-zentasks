package com.zentasks.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor; /**
 * CONCEPT 39: Specialized DTOs
 *
 * Different DTOs for different purposes
 * This one represents aggregated statistics
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeeklyStatsDTO {
    private long totalTasks;
    private long completedTasks;
    private double completionRate;  // Percentage

    public String getFormattedCompletionRate() {
        return String.format("%.1f%%", completionRate);
    }
}
