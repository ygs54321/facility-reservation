package egovframework.fac.reservation.service.impl;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.fac.reservation.service.ReservationSearchVO;
import egovframework.fac.reservation.service.ReservationVO;

@Mapper("reservationMapper")
public interface ReservationMapper {

    /** 해당 날짜에 시간을 차지하고 있는(대기·승인) 예약들 */
    List<ReservationVO> selectOccupiedTimes(@Param("facilityId") Long facilityId, @Param("useDate") String useDate);

    /** 기간 안의 대기·승인 예약 (달력용) */
    List<ReservationVO> selectOccupiedInRange(@Param("facilityId") Long facilityId,
                                              @Param("fromDate") String fromDate,
                                              @Param("toDate") String toDate);

    /** [startTime, endTime) 와 겹치는 대기·승인 예약 수 */
    int countOverlap(ReservationVO reservation);

    int insertReservation(ReservationVO reservation);

    ReservationVO selectReservation(Long reservationId);

    /** 알림용 : 예약 + 회원 이메일 */
    ReservationVO selectReservationForNotice(Long reservationId);

    /** 상태 변경 전 행 잠금 (관리자 두 명이 동시에 승인/반려하는 경우 대비) */
    ReservationVO selectReservationForUpdate(Long reservationId);

    List<ReservationVO> selectReservationList(ReservationSearchVO search);

    int selectReservationCount(ReservationSearchVO search);

    int updateStatus(@Param("reservationId") Long reservationId,
                     @Param("status") String status,
                     @Param("rejectReason") String rejectReason,
                     @Param("processed") boolean processed);

    /** 아직 시작하지 않은 대기·승인 예약 수 (회원 탈퇴 안내) */
    int countUpcomingByMember(Long memberId);

    /** 아직 시작하지 않은 대기·승인 예약을 모두 취소하고 연락처를 지운다 (회원 탈퇴) */
    int cancelUpcomingByMember(Long memberId);

    void selectReservationListForExcel(ReservationSearchVO search, ResultHandler<ReservationVO> handler);
}
