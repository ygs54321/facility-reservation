package egovframework.fac.admin.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.fac.cmm.BizException;
import egovframework.fac.facility.service.FacilityService;
import egovframework.fac.reservation.service.ReservationSearchVO;
import egovframework.fac.reservation.service.ReservationService;
import egovframework.fac.reservation.service.ReservationStatus;
import egovframework.fac.reservation.service.ReservationVO;

/** 관리자 : 예약 목록 / 승인 / 반려 / 엑셀 다운로드 */
@Controller
public class AdminReservationController {

    private static final String[] EXCEL_HEADERS = {
        "예약번호", "시설명", "신청자", "아이디", "연락처", "이용일", "시작", "종료",
        "단체명", "이용 인원", "사용 목적", "상태", "반려 사유", "신청 일시", "처리 일시"
    };
    private static final int[] EXCEL_WIDTHS = {10, 20, 10, 12, 15, 12, 8, 8, 22, 10, 40, 8, 30, 18, 18};

    @Resource(name = "reservationService")
    private ReservationService reservationService;

    @Resource(name = "facilityService")
    private FacilityService facilityService;

    @GetMapping("/admin/reservation/list.do")
    public String list(@ModelAttribute("searchVO") ReservationSearchVO searchVO, Model model) {
        searchVO.setMemberId(null);
        // 관리자는 곧 처리해야 할 예약을 먼저 보도록 기본 정렬을 '이용일 가까운 순'으로
        if (!"recent".equals(searchVO.getSortOrder())) {
            searchVO.setSortOrder("upcoming");
        }
        PaginationInfo paginationInfo = searchVO.buildPagination(reservationService.selectReservationCount(searchVO));
        model.addAttribute("reservationList", reservationService.selectReservationList(searchVO));
        model.addAttribute("paginationInfo", paginationInfo);
        model.addAttribute("facilityList", facilityService.selectFacilityList(false));
        model.addAttribute("statusList", ReservationStatus.values());
        return "admin/reservation/list";
    }

    @PostMapping("/admin/reservation/approve.do")
    public String approve(@RequestParam Long reservationId,
                          @RequestParam(defaultValue = "") String returnQuery, RedirectAttributes ra) {
        try {
            reservationService.approveReservation(reservationId);
            ra.addFlashAttribute("msg", "예약 #" + reservationId + " 을(를) 승인했습니다.");
        } catch (BizException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return redirectList(returnQuery);
    }

    @PostMapping("/admin/reservation/reject.do")
    public String reject(@RequestParam Long reservationId, @RequestParam String rejectReason,
                         @RequestParam(defaultValue = "") String returnQuery, RedirectAttributes ra) {
        try {
            reservationService.rejectReservation(reservationId, rejectReason);
            ra.addFlashAttribute("msg", "예약 #" + reservationId + " 을(를) 반려했습니다.");
        } catch (BizException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return redirectList(returnQuery);
    }

    /**
     * 엑셀 다운로드 (현재 검색 조건 그대로).
     * SXSSFWorkbook : 메모리에는 최근 500행만 두고 나머지는 임시 파일로 내림
     * + MyBatis ResultHandler 스트리밍 → 10만 건도 OOM 없이 생성
     */
    @GetMapping("/admin/reservation/excel.do")
    public void excel(@ModelAttribute ReservationSearchVO searchVO, HttpServletResponse response) throws IOException {
        searchVO.setMemberId(null);
        String fileName = "예약목록_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".xlsx";

        SXSSFWorkbook wb = new SXSSFWorkbook(500);
        try {
            Sheet sheet = wb.createSheet("예약목록");
            CellStyle headerStyle = headerStyle(wb);

            Row header = sheet.createRow(0);
            for (int i = 0; i < EXCEL_HEADERS.length; i++) {
                header.createCell(i).setCellValue(EXCEL_HEADERS[i]);
                header.getCell(i).setCellStyle(headerStyle);
                sheet.setColumnWidth(i, EXCEL_WIDTHS[i] * 256);
            }
            sheet.createFreezePane(0, 1);

            int[] rowNum = {1};
            reservationService.selectReservationListForExcel(searchVO, ctx -> {
                ReservationVO r = ctx.getResultObject();
                Row row = sheet.createRow(rowNum[0]++);
                int c = 0;
                row.createCell(c++).setCellValue(r.getReservationId());
                row.createCell(c++).setCellValue(r.getFacilityName());
                row.createCell(c++).setCellValue(r.getMemberName());
                row.createCell(c++).setCellValue(r.getLoginId());
                // 신청서에 적은 연락처 우선, 예전 데이터(연락처 없음)는 회원 연락처
                row.createCell(c++).setCellValue(nvl(r.getContactPhone() != null ? r.getContactPhone() : r.getPhone()));
                row.createCell(c++).setCellValue(r.getUseDate());
                row.createCell(c++).setCellValue(r.getStartTime());
                row.createCell(c++).setCellValue(r.getEndTime());
                row.createCell(c++).setCellValue(nvl(r.getGroupName()));
                if (r.getHeadCount() != null) {
                    row.createCell(c).setCellValue(r.getHeadCount());
                }
                c++;
                row.createCell(c++).setCellValue(r.getPurpose());
                row.createCell(c++).setCellValue(r.getStatusLabel());
                row.createCell(c++).setCellValue(nvl(r.getRejectReason()));
                row.createCell(c++).setCellValue(nvl(r.getCreatedAt()));
                row.createCell(c).setCellValue(nvl(r.getApprovedAt()));
            });

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                    .filename(fileName, StandardCharsets.UTF_8).build().toString());
            wb.write(response.getOutputStream());
        } finally {
            wb.dispose(); // 임시 파일 삭제
            wb.close();
        }
    }

    private static CellStyle headerStyle(SXSSFWorkbook wb) {
        CellStyle s = wb.createCellStyle();
        Font f = wb.createFont();
        f.setBold(true);
        s.setFont(f);
        s.setAlignment(HorizontalAlignment.CENTER);
        s.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        s.setBorderBottom(BorderStyle.THIN);
        return s;
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    /** 승인/반려 후 보던 검색 조건·페이지로 복귀 (쿼리스트링만 허용) */
    private static String redirectList(String returnQuery) {
        if (returnQuery == null || returnQuery.isEmpty() || !returnQuery.matches("[\\w=&%.\\-+]*")) {
            return "redirect:/admin/reservation/list.do";
        }
        return "redirect:/admin/reservation/list.do?" + returnQuery;
    }
}
