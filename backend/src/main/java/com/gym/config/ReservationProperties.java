package com.gym.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "gym.reservation")
public class ReservationProperties {

    /** 每个 slot 在同一天可容纳的最大人数 */
    private int maxPerSlot = 30;

    /** 可预约的时段列表，必须严格匹配（建议 HH:mm-HH:mm） */
    private List<String> slots = List.of(
            "08:00-09:00", "09:00-10:00", "10:00-11:00", "11:00-12:00",
            "14:00-15:00", "15:00-16:00", "16:00-17:00", "17:00-18:00",
            "19:00-20:00", "20:00-21:00"
    );

    /** 最远可预约的天数（含今天） */
    private int aheadDays = 7;
}
