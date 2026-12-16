package egovframework.fac.reservation.web;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import egovframework.fac.cmm.BizException;
import egovframework.fac.reservation.service.ReservationPolicy;
import egovframework.fac.reservation.service.ReservationService;

/**
 * REST API : 예약 가능 시간 조회
 *
 * GET /api/facilities/3/slots?date=2026-12-20
 * {
 *   "facilityId": 3, "date": "2026-12-20", "maxHours": 4,
 *   "slots": [ {"start":"09:00","end":"10:00","available":true,"reason":null}, ... ]
 * }
 */
@RestController
public class ReservationApiController {

    @Resource(name = "reservationService")
    private ReservationService reservationService;

    @GetMapping(value = "/api/facilities/{facilityId}/slots", produces = "application/json;charset=UTF-8")
    public Map<String, Object> slots(@PathVariable Long facilityId, @RequestParam String date) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("facilityId", facilityId);
        body.put("date", date);
        body.put("maxHours", ReservationPolicy.MAX_HOURS);
        body.put("slots", reservationService.selectTimeSlots(facilityId, date));
        return body;
    }

    /** 업무 오류는 400 + JSON 메시지 (화면용 공통 오류 페이지 대신) */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<Map<String, String>> handleBiz(BizException e) {
        return ResponseEntity.badRequest().body(Collections.singletonMap("message", e.getMessage()));
    }
}
