package com.gym.service;

import com.gym.common.PageVO;
import com.gym.dto.reservation.AvailabilityVO;
import com.gym.dto.reservation.ReservationCreateRequest;
import com.gym.dto.reservation.ReservationQuery;
import com.gym.entity.Reservation;

import java.time.LocalDate;

public interface ReservationService {

    AvailabilityVO availability(LocalDate date);

    Reservation book(ReservationCreateRequest req);

    void cancelByMember(Long id);

    PageVO<Reservation> myReservations(ReservationQuery q);

    PageVO<Reservation> adminPage(ReservationQuery q);

    void markUsed(Long id);

    void deleteByAdmin(Long id);
}
