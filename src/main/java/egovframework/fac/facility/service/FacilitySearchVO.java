package egovframework.fac.facility.service;

import egovframework.fac.cmm.GwangjuRegion;
import egovframework.fac.cmm.SearchVO;

/** 사용자 시설 목록 검색 : 동 선택 + 페이징 */
public class FacilitySearchVO extends SearchVO {

    private static final long serialVersionUID = 1L;

    private String district;
    private String dong;

    public FacilitySearchVO() {
        setPageUnit(12); // 카드 4칸 x 3줄
    }

    /** "구 동" (예: 서구 풍암동). 목록에 없는 값이면 전체로 본다 */
    public void setRegion(String region) {
        String[] p = region == null ? new String[0] : region.trim().split(" ");
        boolean valid = p.length == 2 && GwangjuRegion.isValid(p[0], p[1]);
        this.district = valid ? p[0] : null;
        this.dong = valid ? p[1] : null;
    }

    public String getRegion() { return district == null ? null : district + " " + dong; }
    public String getDistrict() { return district; }
    public String getDong() { return dong; }
}
