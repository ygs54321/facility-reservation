package egovframework.fac.cmm;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * 업로드 파일 저장소.
 *  - 웹 루트 밖(Globals.fileStorePath)에 UUID 이름으로 저장 → URL 직접 접근·덮어쓰기 방지
 *  - 확장자 검사로 실행 가능한 파일(jsp 등) 업로드 차단
 */
@Component("fileStore")
public class FileStore {

    public static final String DIR_BOARD = "board";
    public static final String DIR_FACILITY = "facility";

    public static final Set<String> IMAGE_EXT =
            new HashSet<>(Arrays.asList("jpg", "jpeg", "png", "gif", "webp"));

    private static final Set<String> BLOCKED_EXT = new HashSet<>(Arrays.asList(
            "jsp", "jspx", "php", "asp", "aspx", "html", "htm", "js", "exe", "bat", "cmd", "sh", "jar", "war", "class"));

    /** UUID.확장자 형태만 허용 (경로 조작 방지) */
    private static final Pattern SAVED_NAME = Pattern.compile("^[0-9a-f\\-]{36}(\\.[a-z0-9]{1,10})?$");

    @Value("${Globals.fileStorePath}")
    private String rootPath;

    /**
     * @param allowedExt null 이면 차단 목록만 검사, 값이 있으면 해당 확장자만 허용
     * @return 저장된 파일명
     */
    public String save(MultipartFile file, String dir, Set<String> allowedExt) {
        String ext = extension(file.getOriginalFilename());
        if (allowedExt != null ? !allowedExt.contains(ext) : BLOCKED_EXT.contains(ext)) {
            throw new BizException("업로드할 수 없는 파일 형식입니다: " + file.getOriginalFilename());
        }
        String savedName = UUID.randomUUID() + (ext.isEmpty() ? "" : "." + ext);
        File target = new File(directory(dir), savedName);
        try {
            file.transferTo(target);
        } catch (IOException e) {
            throw new IllegalStateException("파일 저장 실패", e);
        }
        return savedName;
    }

    public File get(String dir, String savedName) {
        if (savedName == null || !SAVED_NAME.matcher(savedName).matches()) {
            return null;
        }
        File f = new File(directory(dir), savedName);
        return f.isFile() ? f : null;
    }

    public void delete(String dir, String savedName) {
        File f = get(dir, savedName);
        if (f != null && !f.delete()) {
            f.deleteOnExit();
        }
    }

    private File directory(String dir) {
        File d = new File(rootPath, dir);
        if (!d.exists() && !d.mkdirs()) {
            throw new IllegalStateException("업로드 폴더를 만들 수 없습니다: " + d.getAbsolutePath());
        }
        return d;
    }

    private static String extension(String filename) {
        String ext = StringUtils.getFilenameExtension(filename);
        return ext == null ? "" : ext.toLowerCase(Locale.ROOT);
    }
}
