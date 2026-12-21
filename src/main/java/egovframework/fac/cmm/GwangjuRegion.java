package egovframework.fac.cmm;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 광주 5개 구의 행정동 96개.
 *  - 출처 : 공공데이터포털 "주민센터 현황" (2025-07-29 기준, https://www.data.go.kr/data/3082663/fileData.do)
 *  - 우산동은 북구·광산구에 모두 있으므로 항상 "구 동" (예: 서구 풍암동) 으로 구분한다.
 */
public final class GwangjuRegion {

    private static final Map<String, List<String>> GROUPS;

    static {
        Map<String, List<String>> m = new LinkedHashMap<>();
        m.put("동구", dongs("충장동 동명동 계림1동 계림2동 산수1동 산수2동 지산1동 지산2동 서남동 학동 학운동 지원1동 지원2동"));
        m.put("서구", dongs("양동 양3동 농성1동 농성2동 광천동 유덕동 치평동 상무1동 상무2동 화정1동 화정2동 화정3동 화정4동 "
                + "서창동 금호1동 금호2동 풍암동 동천동"));
        m.put("남구", dongs("양림동 방림1동 방림2동 봉선1동 봉선2동 사직동 월산동 월산4동 월산5동 백운1동 백운2동 "
                + "주월1동 주월2동 진월동 효덕동 송암동 대촌동"));
        m.put("북구", dongs("중흥1동 중흥동 중앙동 임동 신안동 용봉동 운암1동 운암2동 운암3동 동림동 우산동 풍향동 문화동 "
                + "문흥1동 문흥2동 두암1동 두암2동 두암3동 삼각동 일곡동 매곡동 오치1동 오치2동 석곡동 건국동 양산동 신용동"));
        m.put("광산구", dongs("송정1동 송정2동 도산동 신흥동 어룡동 우산동 월곡1동 월곡2동 비아동 첨단1동 첨단2동 신가동 "
                + "운남동 신창동 수완동 하남동 임곡동 동곡동 평동 삼도동 본량동"));
        GROUPS = Collections.unmodifiableMap(m);
    }

    private GwangjuRegion() { }

    private static List<String> dongs(String names) {
        return Collections.unmodifiableList(Arrays.asList(names.split(" ")));
    }

    /** 구 → 동 목록 (드롭다운 표시 순서) */
    public static Map<String, List<String>> groups() {
        return GROUPS;
    }

    public static boolean isValid(String district, String dong) {
        return district != null && dong != null && GROUPS.containsKey(district) && GROUPS.get(district).contains(dong);
    }
}
