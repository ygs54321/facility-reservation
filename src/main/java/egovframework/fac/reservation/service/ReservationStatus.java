package egovframework.fac.reservation.service;

public enum ReservationStatus {

    PENDING("대기"),
    APPROVED("승인"),
    REJECTED("반려"),
    CANCELED("취소");

    private final String label;

    ReservationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static String labelOf(String code) {
        for (ReservationStatus s : values()) {
            if (s.name().equals(code)) {
                return s.label;
            }
        }
        return code;
    }

    public static boolean isValid(String code) {
        for (ReservationStatus s : values()) {
            if (s.name().equals(code)) {
                return true;
            }
        }
        return false;
    }
}
