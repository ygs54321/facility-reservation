package egovframework.fac.facility.service;

import java.io.Serializable;

public class FacilityVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long facilityId;
    private String name;
    /** 구 (예: 서구) */
    private String district;
    /** 행정동 (예: 풍암동) */
    private String dong;
    private String location;
    private Integer capacity;
    private String description;
    private String imagePath;
    private String useYn = "Y";

    public boolean isActive() {
        return "Y".equals(useYn);
    }

    /** 화면의 동 선택값 "구 동" (예: 서구 풍암동) */
    public String getRegion() {
        return district == null || dong == null ? null : district + " " + dong;
    }

    public void setRegion(String region) {
        String[] p = region == null ? new String[0] : region.trim().split(" ");
        this.district = p.length == 2 ? p[0] : null;
        this.dong = p.length == 2 ? p[1] : null;
    }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getDong() { return dong; }
    public void setDong(String dong) { this.dong = dong; }
    public Long getFacilityId() { return facilityId; }
    public void setFacilityId(Long facilityId) { this.facilityId = facilityId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
}
