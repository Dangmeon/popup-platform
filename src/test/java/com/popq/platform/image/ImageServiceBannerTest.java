package com.popq.platform.image;

import com.popq.platform.image.dto.ImageResponse;
import com.popq.platform.image.exception.ImageErrorCode;
import com.popq.platform.image.exception.ImageException;
import com.popq.platform.image.service.ImageService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImageServiceBannerTest {

    @TempDir
    Path tempDir;

    private MockMultipartFile webp(String content) {
        return new MockMultipartFile("file", "banner.webp", "image/webp", content.getBytes());
    }

    @Test
    @DisplayName("대표 이미지 이름 기준으로 가로 배너가 저장된다")
    void uploadBanner_success() throws Exception {
        ImageService service = new ImageService(tempDir.toString());

        ImageResponse response = service.uploadBanner(webp("A"), "/uploads/abc-123.png", "h");

        assertThat(response.getUrl()).isEqualTo("/uploads/banner-abc-123-h.webp");
        assertThat(Files.readString(tempDir.resolve("banner-abc-123-h.webp"))).isEqualTo("A");
    }

    @Test
    @DisplayName("같은 배너를 다시 올리면 덮어쓴다")
    void uploadBanner_overwrite() throws Exception {
        ImageService service = new ImageService(tempDir.toString());

        service.uploadBanner(webp("OLD"), "/uploads/abc.webp", "v");
        service.uploadBanner(webp("NEW"), "/uploads/abc.webp", "v");

        assertThat(Files.readString(tempDir.resolve("banner-abc-v.webp"))).isEqualTo("NEW");
    }

    @Test
    @DisplayName("webp가 아니면 업로드할 수 없다")
    void uploadBanner_fail_notWebp() {
        ImageService service = new ImageService(tempDir.toString());
        MockMultipartFile png = new MockMultipartFile("file", "banner.png", "image/png", "A".getBytes());

        assertThatThrownBy(() -> service.uploadBanner(png, "/uploads/abc.png", "h"))
                .isInstanceOf(ImageException.class)
                .extracting("errorCode").isEqualTo(ImageErrorCode.INVALID_BANNER_FORMAT);
    }

    @Test
    @DisplayName("배너 종류가 h, v가 아니면 업로드할 수 없다")
    void uploadBanner_fail_type() {
        ImageService service = new ImageService(tempDir.toString());

        assertThatThrownBy(() -> service.uploadBanner(webp("A"), "/uploads/abc.png", "x"))
                .isInstanceOf(ImageException.class)
                .extracting("errorCode").isEqualTo(ImageErrorCode.INVALID_BANNER_TYPE);
    }

    @Test
    @DisplayName("대표 이미지 경로가 올바르지 않으면 업로드할 수 없다")
    void uploadBanner_fail_posterUrl() {
        ImageService service = new ImageService(tempDir.toString());

        assertThatThrownBy(() -> service.uploadBanner(webp("A"), "/uploads/../etc.png", "h"))
                .isInstanceOf(ImageException.class)
                .extracting("errorCode").isEqualTo(ImageErrorCode.INVALID_POSTER_URL);
        assertThatThrownBy(() -> service.uploadBanner(webp("A"), "/images/abc.png", "h"))
                .isInstanceOf(ImageException.class)
                .extracting("errorCode").isEqualTo(ImageErrorCode.INVALID_POSTER_URL);
        assertThatThrownBy(() -> service.uploadBanner(webp("A"), null, "h"))
                .isInstanceOf(ImageException.class)
                .extracting("errorCode").isEqualTo(ImageErrorCode.INVALID_POSTER_URL);
    }
}