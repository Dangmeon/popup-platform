package com.popq.platform.image.service;

import com.popq.platform.image.dto.ImageResponse;
import com.popq.platform.image.exception.ImageErrorCode;
import com.popq.platform.image.exception.ImageException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class ImageService {

    // 허용 확장자
    private static final List<String> ALLOWED_EXTENSIONS = List.of("jpg", "jpeg", "png", "webp", "gif");

    // 이미지 조회 URL 앞부분 (WebConfig의 경로와 같아야 함)
    public static final String URL_PREFIX = "/uploads/";

    String uploadDir;

    @Autowired
    public ImageService(@Value("${file.upload-dir:uploads}") String uploadDir) {
        this.uploadDir = uploadDir;
    }

    // 이미지 업로드
    public ImageResponse uploadImage(MultipartFile file) {
        // 1. 파일이 비어 있는지 확인
        if (file == null || file.isEmpty()) {
            throw new ImageException(ImageErrorCode.IMAGE_EMPTY);
        }

        // 2. 확장자 · 형식 확인
        String extension = getExtension(file.getOriginalFilename());
        String contentType = file.getContentType();
        if (!ALLOWED_EXTENSIONS.contains(extension)
                || contentType == null || !contentType.startsWith("image/")) {
            throw new ImageException(ImageErrorCode.INVALID_IMAGE_TYPE);
        }

        // 3. 저장할 파일명 : UUID + 확장자 (이름 겹침 · 한글 파일명 문제 방지)
        String saveName = UUID.randomUUID() + "." + extension;

        // 4. 폴더에 저장
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir); // 폴더가 없으면 생성
            file.transferTo(dir.resolve(saveName));
        } catch (IOException e) {
            throw new ImageException(ImageErrorCode.IMAGE_UPLOAD_FAILED);
        }

        // 5. 조회 경로 반환
        return new ImageResponse(URL_PREFIX + saveName);
    }

    // 배너 업로드
    // 대표 이미지(/uploads/이름.확장자) 기준으로 banner-이름-h.webp / banner-이름-v.webp 로 저장
    // 같은 이름이 있으면 덮어씀 (배너 교체)
    public ImageResponse uploadBanner(MultipartFile file, String posterUrl, String type) {
        // 1. 파일이 비어 있는지 확인
        if (file == null || file.isEmpty()) {
            throw new ImageException(ImageErrorCode.IMAGE_EMPTY);
        }

        // 2. 배너 종류 확인 (h: 가로, v: 세로)
        if (!"h".equals(type) && !"v".equals(type)) {
            throw new ImageException(ImageErrorCode.INVALID_BANNER_TYPE);
        }

        // 3. 배너는 webp만 허용 (프론트가 .webp 이름으로 찾음)
        String contentType = file.getContentType();
        if (!"webp".equals(getExtension(file.getOriginalFilename()))
                || contentType == null || !contentType.startsWith("image/")) {
            throw new ImageException(ImageErrorCode.INVALID_BANNER_FORMAT);
        }

        // 4. 대표 이미지 경로에서 이름만 꺼내기 (/uploads/abc.png -> abc)
        String posterName = getPosterName(posterUrl);

        // 5. 폴더에 저장 (같은 이름이면 덮어쓰기)
        String saveName = "banner-" + posterName + "-" + type + ".webp";
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            Files.copy(file.getInputStream(), dir.resolve(saveName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ImageException(ImageErrorCode.IMAGE_UPLOAD_FAILED);
        }

        return new ImageResponse(URL_PREFIX + saveName);
    }

    // 대표 이미지 경로 확인 후 확장자를 뺀 이름 반환
    // 영문 · 숫자 · - · _ 만 허용 (../ 같은 경로 조작 방지)
    private String getPosterName(String posterUrl) {
        if (posterUrl == null || !posterUrl.startsWith(URL_PREFIX)) {
            throw new ImageException(ImageErrorCode.INVALID_POSTER_URL);
        }
        String fileName = posterUrl.substring(URL_PREFIX.length());
        if (!fileName.contains(".")) {
            throw new ImageException(ImageErrorCode.INVALID_POSTER_URL);
        }
        String name = fileName.substring(0, fileName.lastIndexOf("."));
        if (!name.matches("[A-Za-z0-9_-]+") || name.startsWith("banner-")) {
            throw new ImageException(ImageErrorCode.INVALID_POSTER_URL);
        }
        return name;
    }

    // 파일명에서 확장자만 꺼내기 (소문자로)
    private String getExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }
}