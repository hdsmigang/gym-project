package com.gym.dto.reservation;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "某日各时段可用情况")
public class AvailabilityVO {

    private LocalDate date;
    private int maxPerSlot;
    private List<SlotAvailability> slots;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "单个时段")
    public static class SlotAvailability {
        private String slot;
        private int booked;
        private int remaining;
    }
}
