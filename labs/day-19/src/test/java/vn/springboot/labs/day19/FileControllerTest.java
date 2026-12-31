package vn.springboot.labs.day19;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

class FileControllerTest {
    @TempDir
    Path root;
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new FileController(root)).build();
    }

    @Test
    void uploadsAndDownloadsWithoutUsingTheClientFilename() throws Exception {
        var file = new MockMultipartFile("file", "../secret.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8));
        var upload = mvc.perform(multipart("/files").file(file)).andExpect(status().isCreated()).andReturn().getResponse();
        var id = JsonMapper.builder().build().readTree(upload.getContentAsString()).get("id").asString();
        assertThat(upload.getHeader("Location")).isEqualTo("/files/" + id);
        assertThat(root.resolve(id)).hasBinaryContent("hello".getBytes(StandardCharsets.UTF_8));
        var download = mvc.perform(get("/files/{id}", id)).andExpect(status().isOk()).andReturn().getResponse();
        assertThat(download.getContentAsByteArray()).isEqualTo("hello".getBytes(StandardCharsets.UTF_8));
        assertThat(download.getHeader("Content-Disposition")).isEqualTo("attachment; filename=download.bin");
        assertThat(download.getHeader("X-Content-Type-Options")).isEqualTo("nosniff");
    }

    @Test
    void rejectsEmptyOversizeAndInvalidIdentifiers() throws Exception {
        mvc.perform(multipart("/files").file(new MockMultipartFile("file", new byte[0])))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart("/files").file(new MockMultipartFile("file", new byte[1024 * 1024 + 1])))
                .andExpect(status().isPayloadTooLarge());
        mvc.perform(get("/files/not-a-uuid")).andExpect(status().isBadRequest());
    }
}
