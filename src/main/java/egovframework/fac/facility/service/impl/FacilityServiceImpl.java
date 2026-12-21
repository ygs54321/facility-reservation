package egovframework.fac.facility.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import egovframework.fac.cmm.BizException;
import egovframework.fac.cmm.FileStore;
import egovframework.fac.cmm.GwangjuRegion;
import egovframework.fac.facility.service.FacilitySearchVO;
import egovframework.fac.facility.service.FacilityService;
import egovframework.fac.facility.service.FacilityVO;

@Service("facilityService")
public class FacilityServiceImpl extends EgovAbstractServiceImpl implements FacilityService {

    @Resource(name = "facilityMapper")
    private FacilityMapper facilityMapper;

    @Resource(name = "fileStore")
    private FileStore fileStore;

    @Override
    public List<FacilityVO> selectFacilityList(boolean activeOnly) {
        return facilityMapper.selectFacilityList(activeOnly);
    }

    @Override
    public List<FacilityVO> selectActiveFacilityList(FacilitySearchVO search) {
        return facilityMapper.selectActiveFacilityList(search);
    }

    @Override
    public int selectActiveFacilityCount(FacilitySearchVO search) {
        return facilityMapper.selectActiveFacilityCount(search);
    }

    @Override
    public Map<String, Integer> selectRegionCounts() {
        Map<String, Integer> counts = new HashMap<>();
        for (String region : facilityMapper.selectActiveRegions()) {
            counts.merge(region, 1, Integer::sum);
        }
        return counts;
    }

    @Override
    public FacilityVO selectFacility(Long facilityId) {
        FacilityVO f = facilityId == null ? null : facilityMapper.selectFacility(facilityId);
        if (f == null) {
            throw new BizException("존재하지 않는 시설입니다.");
        }
        return f;
    }

    @Override
    @Transactional
    public Long insertFacility(FacilityVO facility, MultipartFile image) {
        validate(facility);
        if (image != null && !image.isEmpty()) {
            facility.setImagePath(fileStore.save(image, FileStore.DIR_FACILITY, FileStore.IMAGE_EXT));
        }
        facilityMapper.insertFacility(facility);
        return facility.getFacilityId();
    }

    @Override
    @Transactional
    public void updateFacility(FacilityVO facility, MultipartFile image, boolean removeImage) {
        validate(facility);
        FacilityVO old = selectFacility(facility.getFacilityId());
        String oldImage = old.getImagePath();
        facility.setImagePath(removeImage ? null : oldImage);

        if (image != null && !image.isEmpty()) {
            facility.setImagePath(fileStore.save(image, FileStore.DIR_FACILITY, FileStore.IMAGE_EXT));
        }
        facilityMapper.updateFacility(facility);

        if (oldImage != null && !oldImage.equals(facility.getImagePath())) {
            deleteUnusedImage(oldImage);
        }
    }

    @Override
    @Transactional
    public boolean deleteFacility(Long facilityId) {
        FacilityVO f = selectFacility(facilityId);
        if (facilityMapper.countReservationByFacility(facilityId) > 0) {
            facilityMapper.disableFacility(facilityId);
            return false;
        }
        facilityMapper.deleteFacility(facilityId);
        if (f.getImagePath() != null) {
            deleteUnusedImage(f.getImagePath());
        }
        return true;
    }

    /** 대표 사진은 여러 시설이 함께 쓰므로, 쓰는 시설이 하나도 없을 때만 파일을 지운다 */
    private void deleteUnusedImage(String imagePath) {
        if (facilityMapper.countFacilityByImage(imagePath) == 0) {
            fileStore.delete(FileStore.DIR_FACILITY, imagePath);
        }
    }

    private void validate(FacilityVO f) {
        if (!StringUtils.hasText(f.getName()) || f.getName().length() > 100) {
            throw new BizException("시설명을 100자 이내로 입력해 주세요.");
        }
        if (!GwangjuRegion.isValid(f.getDistrict(), f.getDong())) {
            throw new BizException("시설이 있는 동을 선택해 주세요.");
        }
        if (!StringUtils.hasText(f.getLocation()) || f.getLocation().length() > 200) {
            throw new BizException("위치를 200자 이내로 입력해 주세요.");
        }
        if (f.getCapacity() == null || f.getCapacity() < 1 || f.getCapacity() > 10000) {
            throw new BizException("수용 인원은 1 ~ 10,000 사이로 입력해 주세요.");
        }
        if (!"Y".equals(f.getUseYn()) && !"N".equals(f.getUseYn())) {
            f.setUseYn("Y");
        }
    }
}
