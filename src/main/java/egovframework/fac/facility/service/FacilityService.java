package egovframework.fac.facility.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public interface FacilityService {

    /** @param activeOnly true 면 사용(Y) 시설만 */
    List<FacilityVO> selectFacilityList(boolean activeOnly);

    /** 없으면 BizException */
    FacilityVO selectFacility(Long facilityId);

    Long insertFacility(FacilityVO facility, MultipartFile image);

    void updateFacility(FacilityVO facility, MultipartFile image, boolean removeImage);

    /**
     * 예약 이력이 없으면 삭제, 있으면 FK 때문에 지울 수 없으므로 사용 안 함(N) 처리.
     * @return true = 삭제됨, false = 비활성 처리됨
     */
    boolean deleteFacility(Long facilityId);
}
