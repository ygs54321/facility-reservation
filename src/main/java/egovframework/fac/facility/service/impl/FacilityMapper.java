package egovframework.fac.facility.service.impl;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.fac.facility.service.FacilityVO;

@Mapper("facilityMapper")
public interface FacilityMapper {

    List<FacilityVO> selectFacilityList(@Param("activeOnly") boolean activeOnly);

    FacilityVO selectFacility(Long facilityId);

    /** 예약 신청 시 같은 시설에 대한 동시 신청을 줄 세우기 위한 행 잠금 (SELECT ... FOR UPDATE) */
    FacilityVO selectFacilityForUpdate(Long facilityId);

    int insertFacility(FacilityVO facility);

    int updateFacility(FacilityVO facility);

    int deleteFacility(Long facilityId);

    int disableFacility(Long facilityId);

    int countReservationByFacility(Long facilityId);
}
