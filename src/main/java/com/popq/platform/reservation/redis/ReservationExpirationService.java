package com.popq.platform.reservation.redis;

import com.popq.platform.timeslot.dto.TimeSlotChangedEvent;
import com.popq.platform.reservation.entity.Reservation;
import com.popq.platform.reservation.entity.ReservationStatus;
import com.popq.platform.timeslot.entity.TimeSlot;
import com.popq.platform.reservation.exception.ReservationErrorCode;
import com.popq.platform.reservation.exception.ReservationException;
import com.popq.platform.reservation.repository.ReservationRepository;
import com.popq.platform.timeslot.exception.TimeSlotErrorCode;
import com.popq.platform.timeslot.exception.TimeSlotException;
import com.popq.platform.timeslot.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReservationExpirationService {

    private final ReservationRepository reservationRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void expireReservation(Long reservationId) {

        // 예약의 현재 회차 ID 조회
        Long timeSlotId = reservationRepository.findTimeSlotIdByReservationId(reservationId)
                .orElseThrow(() -> new ReservationException(ReservationErrorCode.RESERVATION_NOT_FOUND));

        // 회차 비관적 락 획득
        TimeSlot timeSlot = timeSlotRepository.findByIdForUpdate(timeSlotId)
                .orElseThrow(() -> new TimeSlotException(TimeSlotErrorCode.TIMESLOT_NOT_FOUND));

        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new ReservationException(ReservationErrorCode.RESERVATION_NOT_FOUND));

        // 회차 변경 여부 확인
        if (!reservation.getTimeSlot().getTimeSlotId().equals(timeSlotId)) {
            throw new ReservationException(ReservationErrorCode.RESERVATION_CONFLICT);
        }

        if(reservation.getReservationStatus() != ReservationStatus.HOLD){
            return;
        }

        if(reservation.getExpiresAt().isAfter(LocalDateTime.now())){
            return;
        }

        timeSlot.decreaseReservedCount(reservation.getPeopleCount());

        reservation.expire();

        eventPublisher.publishEvent(
                new TimeSlotChangedEvent(timeSlotId)
        );
    }

}
