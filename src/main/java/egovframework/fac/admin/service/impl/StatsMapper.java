package egovframework.fac.admin.service.impl;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.fac.admin.service.FacilityStatVO;
import egovframework.fac.admin.service.MonthlyStatVO;

@Mapper("statsMapper")
public interface StatsMapper {

    List<FacilityStatVO> selectFacilityStats(@Param("fromDate") String fromDate, @Param("toDate") String toDate);

    List<MonthlyStatVO> selectMonthlyStats(@Param("fromDate") String fromDate, @Param("toDate") String toDate);
}
